// --------------------------------------------------------------------------
// The jSyncManager Project -- Source File.
// Copyright (c) 1998 - 2003 Brad BARCLAY <bbarclay@jsyncmanager.org>
// --------------------------------------------------------------------------
// $Id: jsync_usb_native.c,v 1.3 2003/11/12 06:18:46 yaztromo Exp $
// --------------------------------------------------------------------------

#define INCL_DOSERRORS
#define INCL_DOSMEMMGR
#define INCL_DOSSEMAPHORES
#define INCL_DOSDEVICES
#define INCL_DOSDEVIOCTL
#define INCL_DOSPROCESS

#include <os2.h>
#include <stdio.h>
#include <stdlib.h>
#include <jni.h>
#include <memory.h>
#include "usbcalls.h"
//#include "jsync_usb_native.h"
#include "org_jSyncManager_Transport_OS2UsbIOHandler.h"

// ==========================================================================

// Private global variables
HEV deviceConnectionSemaphore;
HEV deviceRemovalSemaphore;
TID connectionThreadID;
TID removalThreadID;
BOOL threadEnd = FALSE;
BOOL connected = FALSE;

#define INPUT_BUFFER_LEN 64
char inputBuffer[INPUT_BUFFER_LEN];
ULONG bytesInBuffer = 0;
int nextByteInBuffer = 0;

// ==========================================================================

// Event thread parameter block
typedef struct {
   JNIEnv *env;
   jobject obj;
   JavaVM *vm;
   jclass *cls;
   HEV semaphore;
   BOOL isConnectListener;
} EventThreadParams, *EventThreadParamsPtr;

// ==========================================================================

typedef struct USBDeviceDescriptor {
	UCHAR  bLength;
	UCHAR  bDescriptorType;
	USHORT bcdUSB;
	UCHAR  bDeviceClass;
	UCHAR  bDeviceSubClass;
	UCHAR  bDeviceProtocol;
	UCHAR  bMaxPacketSize0;
	USHORT idVendor;
	USHORT idProduct;
	USHORT bcdDevice;
	UCHAR  iManufacturer;
	UCHAR  iProduct;
	UCHAR  iSerialNumber;
	UCHAR  bNumConfigurations;
} USBDeviceDescriptor;

typedef struct USBDeviceDescriptor* USBDeviceDescriptorPtr;

// ==========================================================================

typedef struct USBDeviceConfiguration {
   UCHAR    bLength;
   UCHAR    bDescriptorType;
   USHORT   wTotalLength;
   UCHAR    bNumInterfaces;
   UCHAR    bConfigurationValue;
   UCHAR    iConfiguration;
   UCHAR    bmAttributes;
   UCHAR    MaxPower;         // I saw this on a hair drier...
} USBDeviceConfiguration;

typedef struct USBDeviceConfiguration* USBDeviceConfigurationPtr;

// ==========================================================================

typedef struct DeviceList;
typedef struct DeviceList* DeviceListPtr;

typedef struct DeviceList {
   USHORT vendorID;
   USHORT deviceID;
   BOOL flag;
   DeviceListPtr next;
} DeviceList;

DeviceListPtr first = NULL; 
DeviceListPtr last = NULL;

// ==========================================================================

void addDevToList(USHORT vendorID, USHORT deviceID) {
   // If there are no items in the list, add this one and return
   DeviceListPtr newElem, curr;

   // Create a new node
   newElem = malloc(sizeof(DeviceList));
   (*newElem).vendorID = vendorID;
   (*newElem).deviceID = deviceID;
   (*newElem).next = NULL;

   if (first==NULL) {
      first = newElem;
      return;
   } /* endif */

   // Insert it into the end of the list
   curr = first;
   while ((*curr).next !=NULL) curr=(*curr).next;

   // Assign the new node to the end
   (*curr).next = newElem;

   // Done!
} // end-function

// --------------------------------------------------------------------------

void remDevFromList(USHORT vendorID, USHORT deviceID) {
   DeviceListPtr prev, curr;
   // Find the described element
   if (first==NULL) return;

   curr = first;
   prev = NULL;

   while (curr!=NULL) {
      if ((*curr).vendorID==vendorID && (*curr).deviceID==deviceID) {
         // We found the element we're looking for
         if (prev!=NULL) (*prev).next=(*curr).next;
         if (curr == first) first = NULL;
         free(curr);
         break;
      } /* endif */
      prev = curr;
      curr = (*curr).next;
   } /* endwhile */
} // end-function

// --------------------------------------------------------------------------

BOOL isKnownDevice(USHORT vendorID, USHORT deviceID) {
   DeviceListPtr curr = first;

   while (curr!=NULL) {
      if ((*curr).deviceID == deviceID && (*curr).vendorID == vendorID) return TRUE;
      curr = (*curr).next;
   } /* endwhile */

   return FALSE;   
} // end-function

// --------------------------------------------------------------------------

void flagListElement(USHORT vendorID, USHORT deviceID) {
   DeviceListPtr curr = first;

   if (isKnownDevice(vendorID, deviceID)==FALSE) return;

   // This is a known device -- find and flag it.
   while (curr!=NULL) {
      if ((*curr).vendorID==vendorID && (*curr).deviceID==deviceID) {
         // We found the element we're looking for -- flag it
         (*curr).flag = TRUE;
         return;
      } /* endif */
      curr = (*curr).next;
   } /* endwhile */
} // end-function

// --------------------------------------------------------------------------

void removeUnflaggedFromList(void) {
   DeviceListPtr curr = first, next = NULL;

   while (curr!=NULL) {
      next=(*curr).next;
      if ((*curr).flag==FALSE) {
         remDevFromList((*curr).vendorID, (*curr).deviceID);
      }
      curr = next;
   } /* endwhile */
} // end-function

// --------------------------------------------------------------------------

void resetListFlags(void) {
   DeviceListPtr curr = first;

   while (curr!=NULL) {
      (*curr).flag=FALSE;
      curr = (*curr).next;
   } /* endwhile */
} // end-function

// --------------------------------------------------------------------------

DeviceListPtr getUnflaggedFromList(void) {
   DeviceListPtr curr = first;

   while (curr!=NULL) {
      if ((*curr).flag==FALSE) {
         //printf("USBJNI> Found removed device: %x, %x\n", (*curr).vendorID, (*curr).deviceID);
         return curr;
      } else {
         //printf("USBJNI> Found un-removed device: %x, %x\n", (*curr).vendorID, (*curr).deviceID);
      }
      curr = (*curr).next;
   } /* endwhile */

   return NULL;
} // end-function

// --------------------------------------------------------------------------

void alertListenersToAddition(USHORT vendorID, USHORT deviceID, EventThreadParamsPtr params) {
   jint rc = 0;
   JNIEnv *env;
   jfieldID fieldID;
   jclass cls;
   jmethodID methodID;
   JavaVM *vmPtr=(*params).vm;

   printf("USBJNI> Alerting Java to the attachment of device with VID = %x, DID = %x\n", vendorID, deviceID);

   if (vmPtr == NULL) printf("USBJNI> VM ptr is null!!!\n");
   //else printf("USBJNI> VM ptr is not null.\n");

   rc = (*vmPtr)->AttachCurrentThread(vmPtr, (void**)&env, NULL);
   if (rc!=0) {
      printf("USBJNI> Unable to attach current thread due to rc = %d\n", rc);
      return;
   } /* endif */

   //printf("USBJNI> Attached current thread!\n");

   cls = (*env)->FindClass(env, "org/jSyncManager/Transport/OS2UsbIOHandler");
   if (cls==0) {
      printf("USBJNI> Failed to get handle to class!\n");
      return;
   } /* endif */

   methodID = (*env)->GetMethodID(env, cls, "alertListenerToAddition", "(II)V");
   if (methodID==NULL || methodID == 0) {
      printf("USBJNI> Unable to get method ID!\n");
      return;
   } /* endif */

   //printf("USBJNI> Got method ID!\n");

   //printf("USBJNI> Calling method...\n");

   (*env)->CallVoidMethod(env, (*params).obj, methodID, (jint)vendorID, (jint)deviceID);

   //printf("done!\n");

} // end-function

// --------------------------------------------------------------------------

void alertListenersToRemoval(USHORT vendorID, USHORT deviceID, EventThreadParamsPtr params) {
   jint rc = 0;
   JNIEnv *env;
   jfieldID fieldID;
   jclass cls;
   jmethodID methodID;
   JavaVM *vmPtr=(*params).vm;

   printf("USBJNI> Alerting Java to the detachment of device with VID = %x, DID = %x\n", vendorID, deviceID);

   if (rc==0) return;

   rc = (*vmPtr)->AttachCurrentThread((*params).vm, (void**)&env, NULL);
   if (rc!=0) {
      printf("USBJNI> Unable to attach current thread due to rc = %d\n", rc);
      return;
   } /* endif */

   //printf("USBJNI> Attached current thread!\n");

   cls = (*env)->FindClass(env, "org/jSyncManager/Transport/OS2UsbIOHandler");
   if (cls==0) {
      printf("USBJNI> Failed to get handle to class!\n");
      return;
   } /* endif */

   methodID = (*env)->GetMethodID(env, cls, "alertListenerToRemoval", "(II)V");
   if (methodID==NULL || methodID == 0) {
      printf("USBJNI> Unable to get method ID!\n");
      return;
   } /* endif */

   //printf("USBJNI> Got method ID!\n");

   //printf("USBJNI> Calling method...\n");

   (*env)->CallVoidMethod(env, (*params).obj, methodID, (jint)vendorID, (jint)deviceID);

   //printf("done!\n");

} // end-function

// ==========================================================================

// Semaphore thread function definition
VOID _System eventWatchThread(ULONG paramsPtr) {
   APIRET rc;
   ULONG numDevs, postCount;
   int i;
   ULONG dataLen=4096;
   CHAR data[4096];
   USHORT vendorID, deviceID;
   DeviceListPtr tempListPtr;
   USBDeviceDescriptorPtr devDescriptor;

   EventThreadParams* paramsPtr2 = (EventThreadParams*)paramsPtr;
   EventThreadParams params = *paramsPtr2;

   do {
      rc = DosWaitEventSem(params.semaphore, -1);  // Wait forever
      if (rc!=0) {
         printf("USBJNI> Unable to wait upon event semaphore due to: %d!\n", rc);
         return;
      } /* endif */

      rc = DosResetEventSem(params.semaphore, &postCount);
      if (rc!=0) printf("USBJNI> Unable to reset event semaphore due to: %d!\n", rc);

      if (params.isConnectListener == FALSE) printf("USBJNI> A device was disconnected!\n");

      rc = UsbQueryNumberDevices(&numDevs);
      if (rc!=0) printf("USBJNI> Unable to query number of devices due to: %d!\n", rc);

      for (i=1;i<=numDevs;i++) {
         rc = UsbQueryDeviceReport((ULONG)i, &dataLen, data);
         if (rc!=0) {
            printf("USBJNI> Error during device report query: %d\n", rc);
            continue;
         }

         devDescriptor = (USBDeviceDescriptorPtr)data;

         vendorID = devDescriptor->idVendor;
         deviceID = devDescriptor->idProduct;

         if (isKnownDevice(vendorID, deviceID)==FALSE && params.isConnectListener==TRUE) {
            printf("USBJNI> A new device was plugged in:  VendorID = %x, DeviceID = %x\n", vendorID, deviceID);
            addDevToList(vendorID, deviceID);
            // Alert the Java layer that a new device was plugged in
            alertListenersToAddition(vendorID, deviceID, paramsPtr2);
            break;
         } /* endif */

         if (isKnownDevice(vendorID, deviceID)==TRUE && params.isConnectListener==FALSE) {
            flagListElement(vendorID, deviceID);
         } /* endif */
      } /* endfor */

      if (params.isConnectListener==FALSE) {
         tempListPtr = getUnflaggedFromList();
         if (tempListPtr!=NULL) printf("USBJNI> A device was removed:  VendorID = %x, DeviceID = %x\n", (*tempListPtr).vendorID, (*tempListPtr).deviceID);
         // Alert the Java layer of a device removal here.
         alertListenersToRemoval(vendorID, deviceID, paramsPtr2);
         removeUnflaggedFromList();
         resetListFlags();
      } /* endif */

   } while (!threadEnd); /* enddo */
} // end-function

// ==========================================================================

/*
 * Class:     org_jSyncManager_Transport_OS2UsbIOHandler
 * Method:    listenForDevices
 * Signature: ()V
 */
JNIEXPORT void JNICALL Java_org_jSyncManager_Transport_OS2UsbIOHandler_listenForDevices
  (JNIEnv *env, jobject obj) {
   // Setup the bus listener here.
   APIRET rc;
   USBNOTIFY notify;
   EventThreadParamsPtr threadParams1;
   EventThreadParamsPtr threadParams2;
   USBDeviceDescriptorPtr devDescriptor;

   ULONG numDevs;
   int i;
   ULONG dataLen=4096;
   CHAR data[4096];
   USHORT vendorID, deviceID;

   JavaVM *vm;
   jclass cls;
   jobject globalRef = (*env)->NewGlobalRef(env, obj);

   jint jrc;

   jrc = (*env)->GetJavaVM(env, &vm);

   cls = (*env)->GetObjectClass(env, obj);
   if (cls==NULL) {
      printf("USBJNI> Unable to get class!\n");
      return;
   } /* endif */

   // Test to see what devices are already connected
   rc = UsbQueryNumberDevices(&numDevs);
   if (rc!=0) printf("USBJNI> Unable to query number of devices due to: %d!\n", rc);

   for (i=1;i<=numDevs;i++) {
      rc = UsbQueryDeviceReport((ULONG)i, &dataLen, data);
      if (rc!=0) {
         printf("USBJNI> Error during device report query: %d\n", rc);
         continue;
      }

      devDescriptor = (USBDeviceDescriptorPtr)data;

      vendorID = devDescriptor->idVendor;
      deviceID = devDescriptor->idProduct;

      printf("USBJNI> Found device with vendor %x and device ID %x\n", vendorID, deviceID);

      addDevToList(vendorID, deviceID);
   } /* endfor */


   // Create a pair of event semaphores, one for connections and one for disconnections
   rc = DosCreateEventSem("\\sem32\\jsmusbc", &deviceConnectionSemaphore, 0, FALSE);
   rc = DosCreateEventSem("\\sem32\\jsmusbr", &deviceRemovalSemaphore, 0, FALSE);

   // Setup the event thread params
   threadParams1=malloc(sizeof(EventThreadParams));
   threadParams1->env=env;
   threadParams1->obj=globalRef;
   threadParams1->semaphore=deviceConnectionSemaphore;
   threadParams1->isConnectListener=TRUE;
   threadParams1->vm=vm;
   threadParams1->cls=&cls;

   threadParams2=malloc(sizeof(EventThreadParams));
   threadParams2->env=env;
   threadParams2->obj=globalRef;
   threadParams2->semaphore=deviceRemovalSemaphore;
   threadParams2->isConnectListener=FALSE;
   threadParams2->vm=vm;
   threadParams2->cls=&cls;

   // Create a thread that will monitor each semaphore
   rc = DosCreateThread(&connectionThreadID, &eventWatchThread, (ULONG)threadParams1, CREATE_READY, 32768);
   if (rc!=0) printf("\nUSBJNI> Error creating thread #1: %d", rc);

   rc = DosCreateThread(&removalThreadID, &eventWatchThread, (ULONG)threadParams2, CREATE_READY, 32768);
   if (rc!=0) printf("USBJNI> Error creating thread #2: %d", rc);

   // Setup the USB monitor
   rc = UsbRegisterChangeNotification(&notify, deviceConnectionSemaphore, deviceRemovalSemaphore);
   if (rc!=0) printf("\nUSBJNI> Error listening to USB changes: %d\n", rc);

   return;
} // end-function

// --------------------------------------------------------------------------

/*
 * Class:     org_jSyncManager_Transport_OS2UsbIOHandler
 * Method:    readByte
 * Signature: (J)I
 */
JNIEXPORT jint JNICALL Java_org_jSyncManager_Transport_OS2UsbIOHandler_readByte
  (JNIEnv *env, jobject obj, jint usbHandle) {
   USBHANDLE hnd = (USBHANDLE)usbHandle;
   APIRET rc = 0;
   char ret = 0;

   //printf("USBJNI> Attempting to read a byte using handle %x...\n", hnd);

   while (bytesInBuffer == 0) {
      bytesInBuffer = INPUT_BUFFER_LEN;
      nextByteInBuffer = 0;
      rc = UsbBulkRead(hnd, 0x82, 0x00, &bytesInBuffer, inputBuffer, 100000);
      if (bytesInBuffer!=0) printf("USBJNI> Bulk read read %d bytes.\n", bytesInBuffer);
   } /* endif */

   ret = inputBuffer[nextByteInBuffer++];
   --bytesInBuffer;

   //printf("USBJNI> Read byte: %x\n", ret);
   
   return (jint)ret;
} // end-function

// --------------------------------------------------------------------------

/*
 * Class:     org_jSyncManager_Transport_OS2UsbIOHandler
 * Method:    writeByte
 * Signature: (IJ)V
 */
JNIEXPORT void JNICALL Java_org_jSyncManager_Transport_OS2UsbIOHandler_writeByte
  (JNIEnv *env, jobject obj, jbyteArray data, jint usbHandle) {
   USBHANDLE hnd = (USBHANDLE)usbHandle;
   APIRET rc;
   UCHAR* writableBytes;
   UINT numBytes2;
   UINT USB_BUF_SIZE = 4096;
   jsize numBytes = (*env)->GetArrayLength(env, data);
   jbyte* dataBytes = (*env)->GetByteArrayElements(env, data, NULL);

   printf("USBJNI> Attempting to write %d bytes...\n", numBytes);

   if (numBytes==0) return;

   if (numBytes%64==0) numBytes2=numBytes;
   else numBytes2=((numBytes/64)+1)*64;

   writableBytes=malloc(USB_BUF_SIZE);
   memset(writableBytes, 0, USB_BUF_SIZE);
   memcpy(writableBytes, dataBytes, numBytes);

   rc = UsbBulkWrite(hnd, 0x02, 0x00, numBytes2, writableBytes, 0);
   if (rc!=0) printf("USBJNI> Bulk write failed with RC = %d\n", rc);

   (*env)->ReleaseByteArrayElements(env, data, dataBytes, JNI_ABORT);
   free(writableBytes);
} // end-function

// --------------------------------------------------------------------------

/*
 * Class:     org_jSyncManager_Transport_OS2UsbIOHandler
 * Method:    openNative
 * Signature: (II)J
 */
JNIEXPORT jint JNICALL Java_org_jSyncManager_Transport_OS2UsbIOHandler_openNative
  (JNIEnv *env, jobject obj, jint vendorID, jint productID) {

   USBDeviceConfigurationPtr devConfig = malloc(sizeof(USBDeviceConfiguration));
   USBHANDLE usbHandle = 0;
   APIRET rc;

   memset(devConfig, 0, sizeof(USBDeviceConfiguration));

   rc = UsbOpen(&usbHandle, (USHORT)vendorID, (USHORT)productID, USB_ANY_PRODUCTVERSION, USB_OPEN_FIRST_UNUSED);

   printf("USBJNI> Opened device with handle %x\n", usbHandle);

   rc = UsbDeviceSetConfiguration(usbHandle, 1);

   memset(inputBuffer, 0, INPUT_BUFFER_LEN);
   bytesInBuffer = 0;
   nextByteInBuffer = 0;

   return (jint)usbHandle;
} // end-function

// --------------------------------------------------------------------------

/*
 * Class:     org_jSyncManager_Transport_OS2UsbIOHandler
 * Method:    close
 * Signature: (J)V
 */
JNIEXPORT void JNICALL Java_org_jSyncManager_Transport_OS2UsbIOHandler_close
  (JNIEnv *env, jobject obj, jint usbHandle) {

   USBHANDLE hnd = (USBHANDLE)usbHandle;
   APIRET rc = UsbClose(hnd);
   if (rc!=0) printf("USBJNI> Error closing device: rc = %d\n", rc);

   return;
} // end-function

// ==========================================================================

