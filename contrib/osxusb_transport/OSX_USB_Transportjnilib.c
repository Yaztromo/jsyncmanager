// --------------------------------------------------------------------------
// The jSyncManager Project -- Source File.
// Copyright (c) 2005 Brad BARCLAY <bbarclay@jsyncmanager.org>
// Portions Copyright (c) 2004-2005, Florent Pillet.
// Portions Copyright (c) 2003 Apple Computer, Inc. All rights reserved.
// --------------------------------------------------------------------------
// OSI Certified Open Source Software
// --------------------------------------------------------------------------
//
// This library is free software; you can redistribute it and/or modify it
// under the terms of the GNU Lesser General Public License as published 
// by the Free Software Foundation; either version 2.1 of the License, or 
// (at your option) any later version.
//
// This library is distributed in the hope that it will be useful, but
// WITHOUT ANY WARRANTY; without even the implied warranty of 
// MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU 
// Lesser General Public License for more details.
//
// You should have received a copy of the GNU Lesser General Public 
// License along with this library; if not, write to the Free Software
// Foundation, Inc., 59 Temple Place, Suite 330, Boston, MA 02111-1307 USA
//
// --------------------------------------------------------------------------
// $Id: OSX_USB_Transportjnilib.c,v 1.2 2005/06/27 22:35:50 yaztromo Exp $
// --------------------------------------------------------------------------


#include "org_jSyncManager_Transport_OSXUsbTransport.h"

#include <CoreFoundation/CoreFoundation.h>

#include <IOKit/IOKitLib.h>
#include <IOKit/IOMessage.h>
#include <IOKit/IOCFPlugIn.h>
#include <IOKit/usb/IOUSBLib.h>
#include <unistd.h>
#include <string.h>

#include <mach/mach.h>

// ==========================================================================

static IONotificationPortRef	gNotifyPort;
static io_iterator_t		gAddedIter;
static CFRunLoopRef		gRunLoop;

// ==========================================================================

typedef struct MyPrivateData {
   io_object_t			notification;
   IOUSBDeviceInterface *	*deviceInterface;
} MyPrivateData;

typedef struct JavaEnvData {
   JNIEnv *env;
   jobject *obj;
} JavaEnvData;

char readBuffer[64]; // A buffer to use for reading bytes from the USB interface.
UInt32 nextByte;        // The next byte in the buffer to return.
UInt32 lastByte;        // The last available byte in the buffer.

IOUSBInterfaceInterface **interface = NULL;     // The input pipe to read from
CFRunLoopSourceRef runLoopSource;

// ==========================================================================

typedef struct
{
	UInt8 num_ports;
	UInt8 endpoint_numbers_different;
	UInt16 reserved1;
 	struct
	{
		UInt32 port_function_id;
		UInt8 port;
		UInt8 endpoint_info;
		UInt16 reserved;
	} connections[8];
} palm_ext_connection_info;

// ==========================================================================

void ReadCompletion(void *refCon, IOReturn result, void *arg0) {
   IOUSBInterfaceInterface **interface = (IOUSBInterfaceInterface **) refCon;
   UInt32      numBytesRead = (UInt32) arg0;
   //UInt32      i;
   printf("Asynchronous bulk read complete\n");
   if (result != kIOReturnSuccess) {
      printf("error from async bulk read (%08x)\n", result);
      (void) (*interface)->USBInterfaceClose(interface);
      (void) (*interface)->Release(interface);
      return;
   }
   printf("Read (%ld bytes) from bulk endpoint\n", numBytesRead);
   
   nextByte = 0;
   lastByte = numBytesRead;
}

// ==========================================================================

IOReturn FindInterfaces(IOUSBDeviceInterface **device) {
   IOReturn                    kr;
   IOUSBFindInterfaceRequest   request;
   io_iterator_t               iterator;
   io_service_t                usbInterface;
   IOCFPlugInInterface         **plugInInterface = NULL;
   HRESULT                     result;
   SInt32                      score;
   //UInt8                       numEndpoints;
   int i;
   //CFRunLoopSourceRef          runLoopSource;

   //Placing the constant kIOUSBFindInterfaceDontCare into the following
   //fields of the IOUSBFindInterfaceRequest structure will allow you
   //to find all the interfaces
   request.bInterfaceClass = kIOUSBFindInterfaceDontCare;
   request.bInterfaceSubClass = kIOUSBFindInterfaceDontCare;
   request.bInterfaceProtocol = kIOUSBFindInterfaceDontCare;
   request.bAlternateSetting = kIOUSBFindInterfaceDontCare;

   //Get an iterator for the interfaces on the device
   kr = (*device)->CreateInterfaceIterator(device, &request, &iterator);
   while (usbInterface = IOIteratorNext(iterator)) {
      //Create an intermediate plug-in
      kr = IOCreatePlugInInterfaceForService(usbInterface,
                                             kIOUSBInterfaceUserClientTypeID,
                                             kIOCFPlugInInterfaceID,
                                             &plugInInterface, &score);
      //Release the usbInterface object after getting the plug-in
      kr = IOObjectRelease(usbInterface);
      if ((kr != kIOReturnSuccess) || !plugInInterface) {
         printf("Unable to create a plug-in (%x)\n", kr);
         break;
      }
      
      //Now create the device interface for the interface
      result = (*plugInInterface)->QueryInterface(plugInInterface,
                                                  CFUUIDGetUUIDBytes(kIOUSBInterfaceInterfaceID),
                                                  (LPVOID) &interface);
      //No longer need the intermediate plug-in
      (*plugInInterface)->Release(plugInInterface);
      if (result || !interface) {
         printf("Couldn’t create a device interface for the interface (%08x)\n", (int) result);
         break;
      }
      
      //Now open the interface. This will cause the pipes associated with
      //the endpoints in the interface descriptor to be instantiated
      kr = ((IOUSBInterfaceInterface190*)(*interface))->USBInterfaceOpenSeize(interface);
      if (kr != kIOReturnSuccess) {
         printf("Unable to open interface (%08x)\n", kr);
         (void) (*interface)->Release(interface);
         break;
      }
      
      /*
      kr = (*interface)->GetNumEndpoints(interface, &numEndpoints);
		if (kr != kIOReturnSuccess) {
         printf("Unable to query number of endpoints (%08x)\n", kr);
      } // end-if
      printf("Found %d endpoints.\n", numEndpoints);

      for(i=0;i<numEndpoints;i++) {
         UInt8 direction, number, transferType, interval;
         UInt16 maxPktSize;
         kr = (*interface)->GetPipeProperties(interface, i, &direction, &number, &transferType, &maxPktSize, &interval);
         if (kr!=kIOReturnSuccess) {
            printf("*** We were unable to get the pipe properties for pipe %d!\n", i);
         } else {
            printf("Pipe %d has direction %d, number %d, transferType %d, maxPktSize %d, and interval %d.\n", i, direction, number, transferType, maxPktSize, interval);
         } // end-if
      } // end-for
      */

      /*
      //As with service matching notifications, to receive asynchronous
      //I/O completion notifications, you must create an event source and
      //add it to the run loop
      kr = (*interface)->CreateInterfaceAsyncEventSource(interface, &runLoopSource);
      if (kr != kIOReturnSuccess) {
         printf("Unable to create asynchronous event source (%08x)\n", kr);
         (void) (*interface)->USBInterfaceClose(interface);
         (void) (*interface)->Release(interface);
         break;
      }
      CFRunLoopAddSource(CFRunLoopGetCurrent(), runLoopSource, kCFRunLoopDefaultMode);
      printf("Asynchronous event source added to run loop\n");
      
      // Try to fill the read buffer
      kr = (*interface)->ReadPipeAsync(interface, 3, readBuffer, 64, ReadCompletion, (void *) interface);
      if (kr != kIOReturnSuccess) {
         printf("Unable to perform asynchronous bulk read (%08x)\n", kr);
         (void) (*interface)->USBInterfaceClose(interface);
         (void) (*interface)->Release(interface);
         break;
      } // end-if
       */
       
      // Try to pre-fill the read buffer...
      UInt32 numBytesRead;
      numBytesRead = 64;
      kr = ((IOUSBInterfaceInterface190*)(*interface))->ReadPipeTO(interface, 3, readBuffer, &numBytesRead, 5000, 5000);
      if (kr != kIOReturnSuccess) {
         printf("Unable to perform bulk read (%08x)!\n", kr);
         kr = kIOReturnSuccess;
      } // end-if
      
      printf("FindInterfaces() got %d bytes.\n", (int)numBytesRead);

      if (!numBytesRead>0 || numBytesRead <=64) {
         for(i=0;i<numBytesRead;i++) {
            printf("%X ", readBuffer[i]);
         } // end-for
         printf("\n");
      } else {
         numBytesRead=0;
      } // end-if
      
      lastByte = numBytesRead;
      nextByte = 0;
      
      // Break after the first interface
      break;
   } // end-while
   return kr;
} // end-procedure

// ==========================================================================

IOReturn ConfigureDevice(IOUSBDeviceInterface **dev) {
   UInt8                           numConfig;
   IOReturn                        kr;
   IOUSBConfigurationDescriptorPtr configDesc;
   IOUSBDevRequest request;
   unsigned char temp[2];
   
   //Get the number of configurations. The sample code always chooses
   //the first configuration (at index 0) but your code may need a
   //different one
   if (FALSE) {
      kr = (*dev)->GetNumberOfConfigurations(dev, &numConfig);
      if (!numConfig)
         return -1;
      
      printf("Got %d configurations.\n", numConfig);
      //Get the configuration descriptor for index 0
      kr = (*dev)->GetConfigurationDescriptorPtr(dev, 0, &configDesc);
      if (kr)
      {
         printf("Couldn’t get configuration descriptor for index %d (err = %08x)\n", 0, kr);
         return -1;
      }
      
      //Set the device’s configuration. The configuration value is found in
      //the bConfigurationValue field of the configuration descriptor
      printf("Configuration Value = %d\n", configDesc->bConfigurationValue);
      kr = (*dev)->SetConfiguration(dev, configDesc->bConfigurationValue);
      if (kr) {
         printf("Couldn’t set configuration to value %d (err = %08x)\n", 0, kr);
         return -1;
      }
   }

   /*
   int portNum = 0;
   int inputPipeNum = 0;
   int outputPipeNum = 0;
   kr = read_generic_connection_information (dev, &portNum, &inputPipeNum, &outputPipeNum);
   if (kr != kIOReturnSuccess) {
      printf("Read Generic Connection Information failed with kr = %d.\n", kr);
   } else {
      printf("PortNum = %d, input pipe num = %d, output pipe num = %d.\n", portNum, inputPipeNum, outputPipeNum);
   } // end-if
   */
   
   //kr = control_request (di, 0xc2, GENERIC_REQUEST_BYTES_AVAILABLE, 0, 0, &ba[0] , 2);
   //control_request(IOUSBDeviceInterface **dev, UInt8 requestType, UInt8 request, UInt16 value, UInt16 index, void *pData, UInt16 maxReplyLength)   
   // requestType = 0xC2
   // request = 0x01
   // value = 0
   // index = 0
   // pData = unsigned char ba[2]; (temp)
   // maxReplyLength = 2

   request.bmRequestType = 0xC2;
	request.bRequest = 0x01;
	request.wValue = 0;
	request.wIndex = 0;
	request.wLength = 2;
	request.pData = &temp;
	request.wLenDone = 0;

   kr = (*dev)->DeviceRequest(dev, &request);
   printf("Length reply is: 0x%02x%02x.\n", temp[0], temp[1]);

   if (kr) {
      printf("Error sending configuration request (err = %08x)\n", kr);
      return -1;
   } // end-if
   
   return kIOReturnSuccess;
} // end-procedure

// ==========================================================================
//
//	DeviceNotification
//
//	This routine will get called whenever any kIOGeneralInterest notification happens.  We are
//	interested in the kIOMessageServiceIsTerminated message so that's what we look for.  Other
//	messages are defined in IOMessage.h.
//
// ==========================================================================

void DeviceNotification( void *		refCon,
                         io_service_t 	service,
                         natural_t 	messageType,
                         void *		messageArgument ) {
   kern_return_t	kr;
   MyPrivateData	*privateDataRef = (MyPrivateData *) refCon;
   
   if (messageType == kIOMessageServiceIsTerminated)
   {
      printf("Device 0x%08x removed.\n", service);

      (void) (*interface)->USBInterfaceClose(interface);
      (void) (*interface)->Release(interface);
      
      if ( privateDataRef->deviceInterface ) 
         kr = (*privateDataRef->deviceInterface)->Release (privateDataRef->deviceInterface);
      
      kr = IOObjectRelease(privateDataRef->notification);
      free(privateDataRef);
   }
} // end-procedure

// ==========================================================================
//
//	DeviceAdded
//
//	This routine is the callback for our IOServiceAddMatchingNotification.  When we get called
//	we will look at all the devices that were added and we will:
//
//	1.  Create some private data to relate to each device (in this case we use the service's name
//	    and the location ID of the device
//	2.  Submit an IOServiceAddInterestNotification of type kIOGeneralInterest for this device,
//	    using the refCon field to store a pointer to our private data.  When we get called with
//	    this interest notification, we can grab the refCon and access our private data.
//
// ==========================================================================

void DeviceAdded(void *refCon, io_iterator_t iterator) {
   MyPrivateData		*privateDataRef = NULL;
   kern_return_t		kr;
   io_service_t		usbDevice;
   IOCFPlugInInterface 	**plugInInterface=NULL;
   SInt32 			score;
   HRESULT 			res;
   UInt16         vendor;
   UInt16         product;
   JavaEnvData *jenv = NULL;
   JNIEnv *env = NULL;
   jobject *obj = NULL;
   //jint rc;
   
   if (refCon!=NULL) {
      jenv = (JavaEnvData*)refCon;
      env = jenv->env;
      obj = jenv->obj;
   } // end-if
   
   while ( (usbDevice = IOIteratorNext(iterator)) ) {
      printf("Device 0x%08x added.\n", usbDevice);
      
      // Add some app-specific information about this device.
      // Create a buffer to hold the data.
      
      privateDataRef = malloc(sizeof(MyPrivateData));
      bzero( privateDataRef, sizeof(MyPrivateData));
      
      // We need to create an IOUSBDeviceInterface for
      // our device.  This will create the necessary connections between our user land application and the kernel object
      // for the USB Device.
      //
      kr = IOCreatePlugInInterfaceForService(usbDevice, kIOUSBDeviceUserClientTypeID, kIOCFPlugInInterfaceID, &plugInInterface, &score);
      
      if ((kIOReturnSuccess != kr) || !plugInInterface) {
         printf("unable to create a plugin (%08x)\n", kr);
         continue;
      }
      
      // I have the device plugin, I need the device interface
      //
      res = (*plugInInterface)->QueryInterface(plugInInterface, CFUUIDGetUUIDBytes(kIOUSBDeviceInterfaceID), (LPVOID)&privateDataRef->deviceInterface);
      IODestroyPlugInInterface(plugInInterface);			// done with this
		
      if (res || !privateDataRef->deviceInterface) {
         printf("couldn't create a device interface (%08x)\n", (int) res);
         continue;
      }
      
      // Get vendor and product IDs to see if we're interested in this device
      kr = (*privateDataRef->deviceInterface)->GetDeviceVendor((privateDataRef->deviceInterface), &vendor);
      kr = (*privateDataRef->deviceInterface)->GetDeviceProduct((privateDataRef->deviceInterface), &product);

      // Find out if the vendor ID/device ID is allowed to synchronize.
      if (refCon==NULL) {
         continue;
      } else {
         jclass cls = (*env)->FindClass(env, "org/jSyncManager/Transport/OSXUsbTransport");
         jmethodID mid = (*env)->GetMethodID(env, cls, "isKnownPDA", "(II)Z"); 
         jboolean knownDevice = (*env)->CallBooleanMethod(env, *obj, mid, (jint)vendor, (jint)product);
         
         if (!knownDevice) {
            (void) (*privateDataRef->deviceInterface)->Release(privateDataRef->deviceInterface);
            continue;
         } // end-if
      } // end-if

         
      // Register for an interest notification for this device. Pass the reference to our
      // private data as the refCon for the notification.
      //
      kr = IOServiceAddInterestNotification(	gNotifyPort,			// notifyPort
                                             usbDevice,			// service
                                             kIOGeneralInterest,		// interestType
                                             DeviceNotification,		// callback
                                             privateDataRef,			// refCon
                                             &(privateDataRef->notification)	// notification
                                             );
      
      if (KERN_SUCCESS != kr) {
         printf("IOServiceAddInterestNotification returned 0x%08x\n", kr);
      }
      
      // Done with this io_service_t
      //
      kr = IOObjectRelease(usbDevice);
      
      // Open and configure the device.
      //Open the device to change its state
      kr = (*privateDataRef->deviceInterface)->USBDeviceOpen(privateDataRef->deviceInterface);
      if (kr != kIOReturnSuccess) {
         printf("Unable to open device: %08x\n", kr);
         (void) (*privateDataRef->deviceInterface)->Release(privateDataRef->deviceInterface);
         continue;
      }
      //Configure device
      printf("Configuring device....\n");
      kr = ConfigureDevice(privateDataRef->deviceInterface);
      if (kr != kIOReturnSuccess) {
         printf("Unable to configure device: %08x\n", kr);
         (void) (*privateDataRef->deviceInterface)->USBDeviceClose(privateDataRef->deviceInterface);
         (void) (*privateDataRef->deviceInterface)->Release(privateDataRef->deviceInterface);
         continue;
      } // end-if

      // Find the I/O pipes
      printf("Finding Pipes...\n");
      kr = FindInterfaces(privateDataRef->deviceInterface);
      if (kr != kIOReturnSuccess) {
         printf("Unable to find interfaces on device: %08x\n", kr);
         (void) (*privateDataRef->deviceInterface)->USBDeviceClose(privateDataRef->deviceInterface);
         (void) (*privateDataRef->deviceInterface)->Release(privateDataRef->deviceInterface);
         continue;
      } // end-if

      if (refCon!=NULL) {
         // Inform sleeping monitors to awaken.
         printf("Awaking monitors....\n");
         
         //jclass cls = (*env)->FindClass(env, "org/jSyncManager/Transport/OSXUsbTransport");
         //jmethodID mid = (*env)->GetMethodID(env, cls, "setConnected", "()V"); 
         //(*env)->CallVoidMethod(env, *obj, mid);

         jint rc = (*env)->MonitorEnter(env, *obj);
         if (rc!=0) printf("Failed to enter monitor!\n");
         
         jclass cls = (*env)->FindClass(env, "org/jSyncManager/Transport/OSXUsbTransport");
         jmethodID mid = (*env)->GetMethodID(env, cls, "notifyAll", "()V"); 
         (*env)->CallVoidMethod(env, *obj, mid);
         rc = (*env)->MonitorExit(env, *obj);
         if (rc!=0) printf("Failed to exit monitor!\n");
      } // end-if
      
   } // end-while
} // end-procedure

// ==========================================================================

/*
 * Class:     org_jSyncManager_Transport_OSXUsbTransport
 * Method:    close
 * Signature: ()V
 */
JNIEXPORT void JNICALL Java_org_jSyncManager_Transport_OSXUsbTransport_close(JNIEnv *env, jobject obj) {
   // Do nothing (FIXME?)
} // end-function

// ==========================================================================

/*
 * Class:     org_jSyncManager_Transport_OSXUsbTransport
 * Method:    readByte
 * Signature: ()B
 */
JNIEXPORT jbyte JNICALL Java_org_jSyncManager_Transport_OSXUsbTransport_readByteNative(JNIEnv *env, jobject obj) {
   kern_return_t		kr;
   UInt32 numBytesRead;
   int i;
   
   //printf("readByteNative() called.\n");

   if (nextByte==lastByte) {
      memset(readBuffer, 0, 64);
      /*
      kr = (*interface)->ReadPipeAsync(interface, 3, readBuffer, 64, ReadCompletion, (void *) interface);
      if (kr != kIOReturnSuccess) {
         printf("Unable to perform asynchronous bulk read (%08x)\n", kr);
         (void) (*interface)->USBInterfaceClose(interface);
         (void) (*interface)->Release(interface);
      } // end-if

      // Wait for the buffer to refill
       */
      
      printf("Refilling the input buffer...\n");
      numBytesRead = sizeof(readBuffer);

      kr = ((IOUSBInterfaceInterface190*)(*interface))->ReadPipeTO(interface, 3, readBuffer, &numBytesRead, 5000, 5000);
      if (kr != kIOReturnSuccess) {
         printf("Unable to perform bulk read (%08x): ", kr);
      } // end-if
      
      printf("readByteNative() got %d bytes.\n", (int)numBytesRead);
      
      for(i=0;i<numBytesRead;i++) {
         printf("%X ", readBuffer[i]);
      } // end-for
      printf("\n");
      
      lastByte = numBytesRead;
      nextByte = 0;
   } // end-if
   
   return (jbyte)readBuffer[nextByte++];
} // end-function

// ==========================================================================

/*
 * Class:     org_jSyncManager_Transport_OSXUsbTransport
 * Method:    writeBytes
 * Signature: ([B)V
*/
JNIEXPORT void JNICALL Java_org_jSyncManager_Transport_OSXUsbTransport_writeBytes(JNIEnv *env, jobject obj, jbyteArray data) {
   kern_return_t		kr;
   int i;

   jsize numBytes = (*env)->GetArrayLength(env, data);
   jbyte* dataBytes = (*env)->GetByteArrayElements(env, data, NULL);

   if(dataBytes==NULL) {
      printf("Call to GetByteArrayElements failed!");
      return;
   } // end-if

   printf("writeBytes() called to write %d bytes.\n", (int)numBytes);

   kr = (*interface)->GetPipeStatus(interface, 2);
   if (kr==kIOUSBPipeStalled) {
      printf("The output pipe is stalled.  Resetting...\n");
      kr = (*interface)->ClearPipeStall(interface, 2);
      if (kr != kIOReturnSuccess) {
         printf("Unable to clear write pipe stall (%08x)\n", kr);
      } // end-if
   } // end-if
   printf("Pipe status returned (%08x)\n", kr);

   kr = ((IOUSBInterfaceInterface190*)(*interface))->WritePipeTO(interface, 2, dataBytes, numBytes, 5000, 5000);
   if (kr != kIOReturnSuccess) {
      if (kr==kIOUSBPipeStalled) {
         printf("Pipe stalled -- retrying.\n");
         kr = (*interface)->ClearPipeStall(interface, 2);
         kr = ((IOUSBInterfaceInterface190*)(*interface))->WritePipeTO(interface, 2, dataBytes, numBytes, 5000, 5000);
      } else {
      printf("Unable to perform bulk write (%08x)\n", kr);
      } // end-if
   } // end-if
   printf("writeBytes wrote %d bytes.\n", (int)numBytes);

/*
   kr = ((IOUSBInterfaceInterface190*)(*interface))->ClearPipeStallBothEnds(interface, 3);
   if (kr != kIOReturnSuccess) {
      printf("Unable to clear read pipe stall (%08x)\n", kr);
   } // end-if
*/
    
   // Try to pre-fill the read buffer...
   printf("Getting pipe status...\n");
   kr = (*interface)->GetPipeStatus(interface, 3);
   if (kr==kIOUSBPipeStalled) {
      printf("The input pipe is stalled.  Resetting...\n");
      kr = (*interface)->ClearPipeStall(interface, 3);
      if (kr != kIOReturnSuccess) {
         printf("Unable to clear read pipe stall (%08x)\n", kr);
      } // end-if
   } // end-if
   printf("Pipe status returned (%08x)\n", kr);
   
   UInt32 numBytesRead = 6;
   memset(readBuffer, 0, numBytesRead);
   printf("writeBytes is trying to fill the read buffer...\n");
   kr = ((IOUSBInterfaceInterface190*)(*interface))->ReadPipeTO(interface, 3, readBuffer, &numBytesRead, 5000, 5000);
   if (kr != kIOReturnSuccess) {
      if (kr==kIOUSBPipeStalled) {
         printf("Pipe stalled -- retrying.\n");
         kr = (*interface)->ClearPipeStall(interface, 3);
         kr = ((IOUSBInterfaceInterface190*)(*interface))->ReadPipeTO(interface, 3, readBuffer, &numBytesRead, 5000, 5000);
      } else {
         printf("Unable to perform bulk read (%08x)!\n", kr);
      } // end-if
   } // end-if
   
   printf("writeBytes() read %d bytes.\n", (int)numBytesRead);
   
   if (!numBytesRead>0 || numBytesRead <=64) {
      for(i=0;i<numBytesRead;i++) {
         printf("%X ", readBuffer[i]);
      } // end-for
      printf("\n");
   } else {
      numBytesRead=0;
   } // end-if
   
   lastByte = numBytesRead;
   nextByte = 0;
   
   (*env)->ReleaseByteArrayElements(env, data, dataBytes, JNI_ABORT);
} // end-function

// ==========================================================================

/*
 * Class:     org_jSyncManager_Transport_OSXUsbTransport
 * Method:    run
 * Signature: ()V
 */
JNIEXPORT void JNICALL Java_org_jSyncManager_Transport_OSXUsbTransport_run(JNIEnv *env, jobject obj) {
   CFRunLoopSourceRef		runLoopSource;
   kern_return_t		kr;
   JavaEnvData *jenv;
   
   nextByte = 0;
   lastByte = 0;
   
   // Set up the matching dictionary
   CFMutableDictionaryRef myUSBMatchDictionary = NULL;
   
   myUSBMatchDictionary = IOServiceMatching("IOUSBDevice");

   // Set up the environment struct
   jenv = malloc(sizeof(JavaEnvData));
   jenv->env = env;
   jenv->obj = &obj;
   
   // Setup the notifications
   gNotifyPort = IONotificationPortCreate(kIOMasterPortDefault);
   runLoopSource = IONotificationPortGetRunLoopSource(gNotifyPort);
   
   gRunLoop = CFRunLoopGetCurrent();
   CFRunLoopAddSource(gRunLoop, runLoopSource, kCFRunLoopDefaultMode);
   
   kr = IOServiceAddMatchingNotification(gNotifyPort, kIOFirstMatchNotification, myUSBMatchDictionary, DeviceAdded, jenv, &gAddedIter);
   
   DeviceAdded(NULL, gAddedIter);
   
   printf("Starting run loop.\n");
   CFRunLoopRun();
   
} // end-function

// ==========================================================================
