// --------------------------------------------------------------------------
// The jSyncManager Project -- Source File.
// Copyright (c) 2005 Brad BARCLAY <bbarclay@jsyncmanager.org>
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
// $Id: OSXUsbTransport.java,v 1.1 2005/06/27 03:34:22 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.Transport;

import org.jSyncManager.API.Transport.*;
import java.util.*;
import javax.swing.*;
import java.awt.GridLayout;

public class OSXUsbTransport extends USBTransportInterface implements Runnable {

    static {
        // Ensure native JNI library is loaded
        System.loadLibrary("OSX_USB_Transport");
    } // end-static

   protected transient Thread listenerThread = null;
   protected transient boolean initialized = false;
   
// ==========================================================================
   
   /** Constructor for the USBTransportInterface class.
   * @exception TransportException any exception thrown by the parent classes constructor
   * is rethrown by this constructor.
   */
   
   public OSXUsbTransport() throws TransportException { 
      super();
   } // end-constructor
   
// ==========================================================================
   
   
   /** Closes the implemented transport. This method should close the transport device being implemented.
   * @exception TransportException throws any required exception.
   */
   
   public native void close() throws TransportException;
   
// --------------------------------------------------------------------------
   
   /** Flushes the input buffer of any remaining data. 
   * @exception thrown when a problem occurs with flushing the stream.
   */
   
   public void flush() throws TransportException {
      // Flushing not supported or required in this transport.
      return;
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
   
   /** Opens a read/write connection to the implemented transport. This method should open the transport
      * device being implemented using default parameters.
   * @exception TransportException any exception the underlying code may throw.
      */
   
   public void open() throws TransportException {
      if(connected) {
         return;
      } else {
         initialize();
      } // end-if
   } // end-method
   
// --------------------------------------------------------------------------
   
   /** Read a single byte from the underlying data stream. This method call should abstract the underlying
      * data connection stream to allow the SLP protocol to read a single byte from the stream.
      * A note for transports intended for use with the serial protocol stack.  Typically if an I/O error
      * occurs, implementations of this method should return 0 as opposed to throwing an exception.
      * This is because the serial protocol stack can handle I/O errors of this type itself, through CRC
      * checks and discarded packets.  TCP or USB implementations should (re)throw exceptions.
      * @exception TransportException thrown if a serious I/O error occurs.
      */
   
   public byte readByte() throws TransportException {
      if (!isConnected()) {
         synchronized(this) {
            try {
               wait();
            } /* endtry */
            catch (InterruptedException e) {
               // Ignore
            } /* endcatch */
         } // end-synchronized
         connected=true;
      } // end-if

      byte b = readByteNative();
      //System.out.println(">>> "+b);
      return b;
   } // end-method
   
// --------------------------------------------------------------------------
   
   /** Write an array of bytes to the underlying data stream. This method call should abstract the underlying
      * data connection stream to allow the SLP protocol to write an array of bytes to the stream.
      * This method shouldn't throw any exceptions.  If the data cannot be written, it should be discarded.
      * The protocol stack will eventually detect that its transmissions are no longer acknowledged,
      * and will time out automatically.
      * @param data the bytes to be written to the underlying stream.
      * @exception TransportException thrown if a serious I/O error occurs.
      */
   
   public native void writeBytes(byte data[]) throws TransportException;
   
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
      JLabel usbLabel = new JLabel(getResourceBundle().getString("transport.usb.usblabel"));
      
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
      listenerThread = new Thread(this);
      listenerThread.start();
      initialized = true;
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
      return ex.toString();
   } // end-method
   
// --------------------------------------------------------------------------
   
   /** Returns the fully-qualified classname for the resources package to use for this transport.
      * Your Transport implementation should return a String containing the name of your ResourceBundle
      * class here.
      * @return a String object containing the fully qualified classname for a ResoureBundle 
      * class to use for this transport.
      */
   
   public String getResourceBundleName() {
      return "OSXUsbTransportResources";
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

// --------------------------------------------------------------------------

   /** Starts the device listener thread.
     */
   public native void run();
   
// --------------------------------------------------------------------------

   /** Reads a byte from the underlying native layer.
     * @return the next byte from the underlying USB subsystem.
     * @throws TransportException thrown in the event an I/O error occurs.
     */
   protected native byte readByteNative() throws TransportException ;
   
// ==========================================================================
   
} // end-class
