// --------------------------------------------------------------------------
// The jSyncManager Project -- Source File.
// Copyright (c) 1998 - 2004 Brad BARCLAY <bbarclay@jsyncmanager.org>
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
// $Id: SLPTransportInterface.java,v 3.2 2004/07/14 04:31:15 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Transport;

import javax.swing.JPanel;
import java.io.Serializable;
import java.util.*;

// ==========================================================================

/** SLP Transport Abstract Class. 
  * This abstract class provides a standardized manner in which to define
  * the possible transport mechanisms for a SLP packet, including various
  * serial interfaces, and potentially through the embedding of SLP into
  * other protocols.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2004/07/14 04:31:15 $.
  * @version $Revision: 3.2 $
  */

public abstract class SLPTransportInterface implements Serializable {

   /** A handle to the transports configuration panel.            */
   protected transient JPanel configPanel = null;

   /** A handle to the transport resources file.                  */
   private transient ResourceBundle resBundle=null;
   
   /** Boolean flag to determine if connection has been established    */
   protected transient boolean connected = false;

// ==========================================================================

/** Creates a new SLPTransportInterface.
  * Subclasses should throw a TransportException if the underlying communications API is not available,
  * or can't be properly constructed.  It is suggested that transport developers attempt to dynamically 
  * load one of the core underlying API classes, and throw a TransportException if it isn't available,
  * or isn't setup/configured correctly by the user.
  * @exception TransportException thrown if there is any error during construction of the transport.
  */

public SLPTransportInterface() throws TransportException {
   super();
   loadResourceBundle();
} // end-constructor

// ==========================================================================

/** Closes the implemented transport. This method should close the transport device being implemented.
  * @exception TransportException throws any required exception.
  */

public abstract void close() throws TransportException;

// --------------------------------------------------------------------------

/** Flushes the input buffer of any remaining data. 
  * @exception thrown when a problem occurs with flushing the stream.
  */

public abstract void flush() throws TransportException;

// --------------------------------------------------------------------------

/** Returns the name of this Transport Interface. This method will return a string containing the name of
  * this transport interface. This is used when searching for and selecting from one of many available
  * transport interfaces that are installed on the system.
  * @return the name of this transport interface.
  */

public abstract String getTransportName();

// --------------------------------------------------------------------------

/** Opens a read/write connection to the implemented transport. This method should open the transport
  * device being implemented using default parameters.
  * @exception TransportException any exception the underlying code may throw.
  */

public abstract void open() throws TransportException;

// --------------------------------------------------------------------------

/** Read a single byte from the underlying data stream. This method call should abstract the underlying
  * data connection stream to allow the SLP protocol to read a single byte from the stream.
  * A note for transports intended for use with the serial protocol stack.  Typically if an I/O error
  * occurs, implementations of this method should return 0 as opposed to throwing an exception.
  * This is because the serial protocol stack can handle I/O errors of this type itself, through CRC
  * checks and discarded packets.  TCP or USB implementations should (re)throw exceptions.
  * @exception TransportException thrown if a serious I/O error occurs.
  */

public abstract byte readByte() throws TransportException; 

// --------------------------------------------------------------------------

/** Write an array of bytes to the underlying data stream. This method call should abstract the underlying
  * data connection stream to allow the SLP protocol to write an array of bytes to the stream.
  * This method shouldn't throw any exceptions.  If the data cannot be written, it should be discarded.
  * The protocol stack will eventually detect that its transmissions are no longer acknowledged,
  * and will time out automatically.
  * @param data the bytes to be written to the underlying stream.
  * @exception TransportException thrown if a serious I/O error occurs.
  */

public abstract void writeBytes(byte data[]) throws TransportException;

// --------------------------------------------------------------------------

/** Gets a handle to this transports configuration panel.
  * This method is final.  Do not override this.  If you wish to provide a configurating JPanel,
  * implement <i>constructConfigPanel</i> instead.
  * @return a javax.swing.JPanel containing the transports settings panel.
  */

public final JPanel getConfigPanel() {
   if (configPanel==null) configPanel=constructConfigPanel();
   return configPanel;
} // end-method

// --------------------------------------------------------------------------

/** Constructs this transports configuration panel.
  * This method will be called the first time a transports configuration panel is requested.
  * It is up to the specific transport implementation to handle its own configuration via
  * a configuration JPanel.  This JPanel may contain whatever controls you require.
  * @return a javax.swing.JPanel containing the transports settings panel.
  */

protected abstract JPanel constructConfigPanel();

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

public abstract void initialize() throws TransportException;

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

public abstract void initialize(Properties properties, int id) throws TransportException;

// --------------------------------------------------------------------------

/** Retrieves error information for a given TransportInitException.
  * To ensure that we can keep code that uses the transport subclasses as generic as possible,
  * this method should take a TransportInitException instance, inspect it, and provide a plaintext
  * explaination for the error that can be shown to the user.
  * @param ex the TransportInitException to be inspected.
  * @return a String object containing a text explaination for the exception.
  */

public abstract String getTransportExceptionText(TransportException ex);

// --------------------------------------------------------------------------

/** Returns the fully-qualified classname for the resources package to use for this transport.
  * Your Transport implementation should return a String containing the name of your ResourceBundle
  * class here.
  * @return a String object containing the fully qualified classname for a ResoureBundle 
  * class to use for this transport.
  */

public abstract String getResourceBundleName();

// --------------------------------------------------------------------------

/** Loads the resources class returned by getResourceBundleName().
  * @see SLPTransportInterface#getResourceBundleName
  */

public final void loadResourceBundle() throws TransportException {
   try {
      if (resBundle==null) {
		  String tmpname = getResourceBundleName();
		  resBundle=ResourceBundle.getBundle(tmpname);
	  }
   } /* endtry */
   catch (MissingResourceException e) {
      throw new TransportException(e);
   } /* endcatch */
} // end-method

// --------------------------------------------------------------------------

/** Getter for connected property.
  * @return <b>true</b> if this transport is connected to the remote device, <b>false</b> otherwise.
  */

public final boolean isConnected() {
	return connected;
} // end-method

// --------------------------------------------------------------------------

/** Setter for the connected property.
  * @param connected <b>true</b> if this transport is now connected, <b>false</b> otherwise.
  */

protected final void setConnected(boolean connected) {
	this.connected = connected;
} // end-method

// --------------------------------------------------------------------------

/** Returns the description for this Transport Interface. 
  * This method will return a string containing the description for
  * this transport interface.
  * @return the description for this transport interface.
  */

public abstract String getTransportDescription();

// --------------------------------------------------------------------------

/** Returns the handle to the current resource bundle.
  * @return the ResourceBundle for use with this transport.
  */

protected final ResourceBundle getResourceBundle() {
   if (resBundle==null) {
      try {
         loadResourceBundle();
      } /* endtry */
      catch (TransportException e) {
         // This shouldn't happen...
         e.printStackTrace(System.err);
      } /* endcatch */
   } /* endif */
   return resBundle;
} // end-method

// ==========================================================================

} // end-class

