// --------------------------------------------------------------------------
// The jSyncManager Project -- Source File.
// Copyright (c) 1998 - 2003 Brad BARCLAY <bbarclay@jsyncmanager.org>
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
// $Id: JUSBTransport.java,v 1.11 2003/04/13 22:48:11 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.Transport;

import java.io.*;
import java.util.*;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

import usb.core.*;
import usb.devices.*;
import usb.remote.*;
import usb.util.*;

import org.jSyncManager.Client.GUIParts.DetailedErrorMessageDialog;
import org.jSyncManager.API.Transport.*;

import org.jSyncManager.API.Protocol.USB_Packet;
import org.jSyncManager.API.Tools.UnsignedByte;

// ==========================================================================

/**
 * JUSBTransport.java
 * USB Transport Class.
 * This class provides a bridge between the Java USB API
 * and the SLP Protocol class.
 * For information on the jUSB API or to download it or its sources, please see:
 * <A HREF="http://jusb.sourceforge.net">http://jusb.sourceforge.net</A>
 * @author David Bartmess &lt;dingodave@edingo.net&gt;
 * <br>Last modified by: $Author: yaztromo $ on $Date: 2003/04/13 22:48:11 $.
 * @version $Revision: 1.11 $
 */

public class JUSBTransport extends USBTransportInterface implements USBListener {
   private boolean USBdebug = true;
   
   private transient Host    host = null;
   private transient Bus     busses [];
   private transient Hub     hubs [];
   
   private transient Device      dev = null;
   private transient usb.core.Configuration conf = null;
   
   private transient DataInputStream dis = null;
   private transient DataOutputStream dos = null;
   
   private transient boolean initialized = false;
   
// ==========================================================================

/** Creates a new instance of JUSBTransport */
public JUSBTransport() throws TransportException {
   super();
   try {
      Class.forName("usb.core.Hub");
   } /* endtry */
   catch (ClassNotFoundException e) {
      throw new TransportException(e);
   } /* endcatch */
} // end-constructor
   
// ==========================================================================

/** Returns the fully-qualified classname for the resources package to use for this transport.
 * Your Transport implementation should return a String containing the name of your ResourceBundle
 * class here.
 * @return a String object containing the fully qualified classname for a ResoureBundle
 * class to use for this transport.
 */
public String getResourceBundleName() {
   return "org.jSyncManager.Transport.Resources.Text.JUSBTransportResources";
} // end-method
   
// --------------------------------------------------------------------------

/** Retrieves error information for a given TransportInitException.
 * To ensure that we can keep code that uses the transport subclasses as generic as possible,
 * this method should take a TransportInitException instance, inspect it, and provide a plaintext
 * explaination for the error that can be shown to the user.
 * @param ex the TransportInitException to be inspected.
 * @return a String object containing a text explaination for the exception.
 */
public String getTransportExceptionText(TransportException ex)  {
   return null;
} // end-method
   
// --------------------------------------------------------------------------

/** Returns the name of this Transport Interface. This method will return a string containing the name of
 * this transport interface. This is used when searching for and selecting from one of many available
 * transport interfaces that are installed on the system.
 * @return the name of this transport interface.
 */
public String getTransportName() {
   return getResourceBundle().getString("transport.usb.name");
} // end-method
   
// --------------------------------------------------------------------------

/** Initialize the port.
 * This method is called to initialize this transport using the objects stored settings.
 * You should perform whatever setup you require here.  These objects may be serialized,
 * however it isn't guaranteed that the underlying API classes are also serializable.
 * As such you should store any user settings as non-transient fields, and setup the transport
 * based on those settings here.  This method will be called whenever the port requires initialization.
 * Note you may also call this method in your event handlers for when the user changes the
 * transport settings.
 * Your implementation should throw a TransportInitException if there isn't sufficient information
 * to setup the transport.  Applications can catch this exception and use it to display the necessary
 * settings dialog to the use.
 * @exception TransportException thrown if there isn't sufficient info to setup the transport,
 * or if another exception has occurred.
 */
public void initialize() throws TransportException {
   if (initialized) return;
   try {
      if ((host = HostFactory.getHost()) == null) {
         throw new RuntimeException("transport.usb.usbunavailable");
      }
      host.addUSBListener(this);
      initialized=true;      
   } catch (Throwable e) {
      throw (new TransportException(e));
   }
} // end-method
   
// --------------------------------------------------------------------------

/** Checks to see wether or not the newly attached device is a recognised PDA.
  * @return <b>true</b> if we recognise this device as a PDA, <b>false</b> otherwise.
  */
public boolean checkPDAType(Device dev1) {
   boolean test = false;
      
   if (dev1.getDeviceDescriptor().getVendorId() == PALM_VENDOR_ID ||
   dev1.getDeviceDescriptor().getVendorId() == HANDSPRING_VENDOR_ID ||
   dev1.getDeviceDescriptor().getVendorId() == CLIE_VENDOR_ID ) {
      test = true;
   }
   return test;
} // end-method
   
// --------------------------------------------------------------------------

/** Initialize the port.
 * This initializer is called when the port needs to be configured from a properties
 * file.  This is necessary for when the jConduit is constructed in a text-only or daemon application,
 * which is unable to display the GUI configuration panel.  The method accepts a transport ID number 'id',
 * which should be used to differentiate the different ports defined in the properties file by using keys
 * of the form "header.property.<id>".  This is necessary as such a property file may contain
 * multiple sets of properties for different ports.
 * Once the properties have been loaded, it is acceptable to call the initialize() method from within
 * this method to initialize the connection, so long as the initialize() method contains no GUI code.
 * @param properties a reference to the properties file containing configuration information.
 * @param id the transport ID number to load data for.
 * @exception TransportException if there is a problem initializing the transport.
 */
public void initialize(Properties properties, int id) throws TransportException {
   initialize();
} // end-method
   
// --------------------------------------------------------------------------

/** Opens a read/write connection to the implemented transport. This method should open the transport
 * device being implemented using default parameters.
 * @exception TransportException any exception the underlying code may throw.
 */
public void open() throws TransportException {
	if(connected) {
		return;
	} else {
    initialize();
	}
} // end-method
   
// --------------------------------------------------------------------------

/** Completed on garbage removal of the implemented transport. This method should call close() on the
 * transport device being implemented.
 * @exception TransportException throws any required exception.
 */
public void finalize() throws TransportException {
   if (isConnected()) close();
} // end-method
   
// --------------------------------------------------------------------------

/** Closes the implemented transport. This method should close the transport device being implemented.
 * @exception TransportException throws any required exception.
 */
public void close() throws TransportException {
   if (isConnected()) {
      flush();
      try {
         dis.close();
         dos.close();
         dis = null; dos = null;
         connected = false;
      } catch (java.io.IOException exc) {
         throw(new TransportException(exc));
      }
   }
} // end-method
   
// --------------------------------------------------------------------------

/** Flushes the input buffer of any remaining data.
 * @exception thrown when a problem occurs with flushing the stream.
 */
public void flush() throws TransportException {
   if (!isConnected()) return;
   try {
      while (dis.available() > 0) dis.read();
      dos.flush();
   } catch (java.io.IOException exc) {
      throw(new TransportException(exc));
   }
} // end-method
   
// --------------------------------------------------------------------------

/** Read a single byte from the underlying data stream. This method call should abstract the underlying
 * data connection stream to allow the SLP protocol to read a single byte from the stream.
 */
public byte readByte() {
   if (!isConnected()) {
      synchronized(this) {
         try {
            wait();
         } /* endtry */
         catch (InterruptedException e) {
            // Ignore
         } /* endcatch */
      } // end-synchronized
   } /* endif */

   try {
      return dis.readByte();
   } catch(IOException exc) {
      System.err.println("USB > readByte > "+exc);
      return 0;
   }
} // end-method
   
// --------------------------------------------------------------------------

/** Write an array of bytes to the underlying data stream. This method call should abstract the underlying
 * data connection stream to allow the SLP protocol to write an array of bytes to the stream.
 * @param data the bytes to be written to the underlying stream.
 */
public void writeBytes(byte[] data) {
   if (!isConnected()) return;
   try {
      dos.write(data);
      dos.flush();
   } catch (IOException exc) {
      System.err.println("[USBTransport] - Failed to write data bytes!");
   }
} // end-method
   
// --------------------------------------------------------------------------

/** Called when a new USB bus is added to the system.
  * @exception IOException thrown if there is an IO error of any sort.
  */
public void busAdded(Bus bus) throws IOException {
   synchronized (busses) {
      Bus      newBusses [] = new Bus [busses.length + 1];
      Hub      newHubs [] = new Hub[newBusses.length];
         
      // old busses first
      System.arraycopy(busses, 0, newBusses, 0, busses.length);
      System.arraycopy(hubs, 0, newHubs, 0, busses.length);
         
      // new one always at the end (simpler)
      newBusses [busses.length] = bus;
      try {
         newHubs [busses.length] = new Hub(bus.getRootHub());
      } catch (IOException e) {
         // why?
         e.printStackTrace();
      }
         
      busses = newBusses;
      hubs = newHubs;
   }
} // end-method
   
// --------------------------------------------------------------------------

/** Called when a bus is removed from the system.
  * @exception IOException thrown if there is an IO error of any sort.
  */
public void busRemoved(Bus bus) throws IOException {
   synchronized (busses) {
      Bus      newBusses [] = new Bus[busses.length - 1];
      Hub      newHubs [] = new Hub[newBusses.length];
      int      index, nodeIndex = -1;
      Hub      node = null;
         
      // which one went?
      for (int i = index = 0; i < busses.length; i++) {
         if (busses [i] == bus) {
            nodeIndex = i;
            node = hubs [i];
         } else {
            newBusses [index] = busses [i];
            newHubs [index] = hubs [i];
            index++;
         }
      }
         
      busses = newBusses;
      hubs = newHubs;
   }
} // end-method
   
// --------------------------------------------------------------------------

/** New device added.
  * This method is called by JUSB when a new USB device is added to an existing bus.
  * @param dev the Device descriptor for the USB device that was added to the bus.
  */
public void deviceAdded(Device dev) {
   try {
      if (!isConnected()) {
         if (checkPDAType(dev)) {
            Configuration conf=dev.getConfiguration();
            int numInterfaces = conf.getNumInterfaces();
            Interface intf=conf.getInterface(0,0);
            for (int i = 0; i < intf.getNumEndpoints(); i++) {
               Endpoint end_tmp = conf.getInterface(0,0).getEndpoint(i);

               if (end_tmp.getType().equalsIgnoreCase("bulk") && end_tmp.getMaxPacketSize()==64) {
                  if (end_tmp.isInput()) {
                     BufferedInputStream bis=new BufferedInputStream(end_tmp.getInputStream(), 64);
                     dis = new DataInputStream(bis);
                  } else {
                     BufferedOutputStream bos=new BufferedOutputStream(end_tmp.getOutputStream(), 64);
                     dos = new DataOutputStream(bos);
                  }
               }
            }

            // Notify the readByte method to wake up.
            synchronized(this) {
               notifyAll();
            } // end-synchronized
            connected = true;
         } /* endif */
      }
   } catch (Throwable exc) {
      System.err.println(exc);
   }
} // end-method
   
// --------------------------------------------------------------------------

/** Device removed.
  * This method is called by JUSB when a new USB device is removed from an existing bus.
  * @param dev the Device descriptor for the USB device that was removed from the bus.
  */
public void deviceRemoved(Device dev) throws IOException {
} // end-method
   
// --------------------------------------------------------------------------

/** Constructs this transports configuration panel.
 * @return a javax.swing.JPanel containing the transports settings panel.
 */
   
protected JPanel constructConfigPanel() {
   JPanel ret=new JPanel();
      
   // Settings for this panel:   - None
   JLabel usbLabel = new JLabel(getResourceBundle().getString("transport.usb.usblabel"));
      
   // Layout the components into the JPanel
   ret.setLayout(new GridLayout(2, 1));
   ret.add(usbLabel);
      
   return ret;
} // end-method
   
// --------------------------------------------------------------------------

/** Returns the description for this Transport Interface. 
  * This method will return a string containing the description for
  * this transport interface.
  * @return the description for this transport interface.
  */
public String getTransportDescription() {
	return getResourceBundle().getString("transport.usb.description");
} // end-method

// ==========================================================================

} // end-class