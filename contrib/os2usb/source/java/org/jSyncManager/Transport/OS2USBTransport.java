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
// $Id: OS2USBTransport.java,v 1.2 2003/11/11 12:01:30 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.Transport;

import org.jSyncManager.API.Transport.*;
import java.io.*;
import javax.swing.*;
import java.util.*;
import java.awt.GridLayout;

// ==========================================================================

/** OS/2 USB Transport.
  * This class provides the transport code for OS/2 USB port access.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2003/11/11 12:01:30 $.
  * @version $Revision: 1.2 $
  */

public final class OS2USBTransport extends USBTransportInterface implements OS2USBListenerInterface {

   private transient OS2UsbIOHandler usbHandler = null;
   private transient DataInputStream dis = null;
   private transient boolean initialized = false;

// ==========================================================================

public OS2USBTransport() throws TransportException {
   super();
} // end-constructor

// ==========================================================================

/** Closes the implemented transport. This method should close the transport device being implemented.
  * @exception TransportException throws any required exception.
  */

public void close() throws TransportException {
   try {
      usbHandler.close();
   } /* endtry */
   catch (Throwable t) {
      throw new TransportException(t);
   } /* endcatch */
} // end-method

// --------------------------------------------------------------------------

/** Flushes the input buffer of any remaining data. 
  * @exception thrown when a problem occurs with flushing the stream.
  */

public void flush() throws TransportException {
   // Do nothing
} // end-method

// --------------------------------------------------------------------------

/** Returns the name of this Transport Interface. This method will return a string containing the name of
  * this transport interface. This is used when searching for and selecting from one of many available
  * transport interfaces that are installed on the system.
  * @return the name of this transport interface.
  */

public String getTransportName() {
   return getResourceBundle().getString("transport.os2usb.name");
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

/** Read a single byte from the underlying data stream. This method call should abstract the underlying
  * data connection stream to allow the SLP protocol to read a single byte from the stream.
  * This method shouldn't throw any exceptions.  Instead, if you can't read data, return 0.  The protocol
  * stack will eventually detect that no valid data is being transmitted and will time-out automatically.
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
      System.err.println("OS2USB > readByte > "+exc);
      return 0;
   }
} // end-method

// --------------------------------------------------------------------------

/** Write an array of bytes to the underlying data stream. This method call should abstract the underlying
  * data connection stream to allow the SLP protocol to write an array of bytes to the stream.
  * This method shouldn't throw any exceptions.  If the data cannot be written, it should be discarded.
  * The protocol stack will eventually detect that its transmissions are no longer acknowledged,
  * and will time out automatically.
  * @param data the bytes to be written to the underlying stream.
  */

public void writeBytes(byte data[]) {
   if (!isConnected()) return;
   System.out.println("OS2USB> Attempting to write "+data.length+" bytes...");

   synchronized(this) {
      try {
         System.out.println("OS2USB> Waiting for 0.256 seconds...");
         wait(512);
         System.out.println("OS2USB> Wait complete.");
      } /* endtry */
      catch (InterruptedException e) {
         // Blah
      } /* endcatch */
   } // end-synchronized
   usbHandler.writeBytes(data);
} // end-method

// --------------------------------------------------------------------------

/** Constructs this transports configuration panel.
  * This method will be called the first time a transports configuration panel is requested.
  * It is up to the specific transport implementation to handle its own configuration via
  * a configuration JPanel.  This JPanel may contain whatever controls you require.
  * @return a javax.swing.JPanel containing the transports settings panel.
  */

protected JPanel constructConfigPanel() {
   JPanel ret=new JPanel();
      
   // Settings for this panel:   - None
   JLabel usbLabel = new JLabel(getResourceBundle().getString("transport.os2usb.usblabel"));

   // Layout the components into the JPanel
   ret.setLayout(new GridLayout(2, 1));
   ret.add(usbLabel);
      
   return ret;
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
      usbHandler = new OS2UsbIOHandler(this);
      usbHandler.listenForDevices();
      initialized=true;
   } catch (Throwable e) {
      throw (new TransportException(e));
   }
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

/** Retrieves error information for a given TransportInitException.
  * To ensure that we can keep code that uses the transport subclasses as generic as possible,
  * this method should take a TransportInitException instance, inspect it, and provide a plaintext
  * explaination for the error that can be shown to the user.
  * @param ex the TransportInitException to be inspected.
  * @return a String object containing a text explaination for the exception.
  */

public String getTransportExceptionText(TransportException ex) {
   return null;
} // end-method

// --------------------------------------------------------------------------

/** Returns the fully-qualified classname for the resources package to use for this transport.
  * Your Transport implementation should return a String containing the name of your ResourceBundle
  * class here.
  * @return a String object containing the fully qualified classname for a ResoureBundle 
  * class to use for this transport.
  */

public String getResourceBundleName() {
   return "org.jSyncManager.Transport.Resources.Text.OS2USBTransportResources";
} // end-method

// --------------------------------------------------------------------------

/** Returns the description for this Transport Interface. 
  * This method will return a string containing the description for
  * this transport interface.
  * @return the description for this transport interface.
  */

public String getTransportDescription() {
   return getResourceBundle().getString("transport.os2usb.description");
} // end-method

// --------------------------------------------------------------------------

public void usbDeviceAdded(int vendorID, int product) {
   System.out.println("USBTrans> Alerted to device addition: "+vendorID+", "+product);
   try {
      if (!isConnected()) {
         if (isKnownPDA(vendorID, product)) {
            System.out.println("USBTrans> Found a known device!!!");
            usbHandler.open(vendorID, product);
            //BufferedInputStream bis = new BufferedInputStream(usbHandler.getInputStream());
            //dis = new DataInputStream(bis);
            dis = new DataInputStream(usbHandler.getInputStream());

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

public void usbDeviceRemoved(int vendorID, int product) {
   try {
      if (isKnownPDA(vendorID, product)) close();
   } /* endtry */
   catch (TransportException e) {
      System.err.println(e);
      e.printStackTrace(System.err);
   } /* endcatch */
} // end-method

// ==========================================================================

} // end-class

