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
// $Id$
// --------------------------------------------------------------------------

package org.jSyncManager.Transport;

import org.jSyncManager.API.Transport.*;
import java.io.*;
import javax.swing.*;
import java.util.*;
import java.net.*;
import java.awt.GridLayout;

// ==========================================================================

/** TCP Socket-based Transport for the jSyncManager MultiPort Server.
  * This class provides the transport code for TCP Socket access through the MultiPort Server.
  * This transport differs from the TCPSocketTransport in that this one won't construct a ServerSocket.
  * Instead, it allows the MultiPort Server to do this, and just acccepts a Socket object from the server.
  * In this way, a single ServerSocket can be used to initialize create multiple instances of this class
  * as necessary to provide a multi-user TCP/IP synchronization service.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author$.
  * @version $Revision$
  */
public final class ServerTCPSocketTransport extends USBTransportInterface {
   private transient Socket socket = null;
   private transient DataInputStream dis = null;
   private transient DataOutputStream dos = null;

// ==========================================================================

public ServerTCPSocketTransport() throws TransportException {
   super();
} // end-constructor

// ==========================================================================

/** Closes the implemented transport. This method should close the transport device being implemented.
  * @exception TransportException throws any required exception.
  */

public void close() throws TransportException {
   try {
      socket.close();
      connected=false;
   } /* endtry */
   catch (Throwable t) {
      t.printStackTrace(System.err);
      throw new TransportException(t);
   } /* endcatch */
} // end-method

// --------------------------------------------------------------------------

/** Flushes the input buffer of any remaining data. 
  * @exception thrown when a problem occurs with flushing the stream.
  */

public void flush() throws TransportException {
   if (dos==null) return;
   try {
      dos.flush();
   } /* endtry */
   catch (Exception e) {
      e.printStackTrace(System.err);
      throw new TransportException(e);
   } /* endcatch */
} // end-method

// --------------------------------------------------------------------------

/** Returns the name of this Transport Interface. This method will return a string containing the name of
  * this transport interface. This is used when searching for and selecting from one of many available
  * transport interfaces that are installed on the system.
  * @return the name of this transport interface.
  */

public String getTransportName() {
   return getResourceBundle().getString("transport.servertcpsocket.name");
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
   if (socket==null) {
      return 0;
   } /* endif */

   try {
      return dis.readByte();
   } catch(IOException exc) {
      System.err.println("TCPSocket > readByte > "+exc);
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
	try {
		dos.write(data, 0, data.length);
	} catch(IOException ex) {
      ex.printStackTrace(System.err);
   }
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
   JLabel usbLabel = new JLabel(getResourceBundle().getString("transport.servertcpsocket.tcplabel"));

   // Layout the components into the JPanel
   ret.setLayout(new GridLayout(2, 1));
   ret.add(usbLabel);
      
   return ret;
} // end-method

// --------------------------------------------------------------------------

/** Initialize the port.
  * This method doesn't do anything.  It's here because it's a requirement of the grandparent class.
  * @exception TransportException thrown if there isn't sufficient info to setup the transport,
  * or if another exception has occurred.
  */

public void initialize() throws TransportException {
	// Naught to do...
} // end-method

// --------------------------------------------------------------------------

/** Initialize the port.
  * This method doesn't do anything.  It's here because it's a requirement of the grandparent class.
  * @param properties a reference to the properties file containing configuration information.
  * @param id the transport ID number to load data for.
  * @exception TransportException if there is a problem initializing the transport.
  */

public void initialize(Properties properties, int id) throws TransportException {
	// Do nothing
} // end-method

// --------------------------------------------------------------------------

/** Retrieves error information for a given TransportInitException.
  * This method doesn't do anything.  It's here because it's a requirement of the grandparent class.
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
   return "org.jSyncManager.Transport.Resources.Text.ServerTCPSocketTransportResources";
} // end-method

// --------------------------------------------------------------------------

/** Returns the description for this Transport Interface. 
  * This method will return a string containing the description for
  * this transport interface.
  * @return the description for this transport interface.
  */

public String getTransportDescription() {
   return getResourceBundle().getString("transport.servertcpsocket.description");
} // end-method

// --------------------------------------------------------------------------

/** Sets the socket object to be used for synchronization.
  * @param s the Socket object to use for this synchronization.
  */
  
public void setSocket(Socket s) {
   socket=s;
   try {
      dis = new DataInputStream(socket.getInputStream());
      dos = new DataOutputStream(socket.getOutputStream());
      connected=true;
   } /* endtry */
   catch (Exception e) {
      e.printStackTrace(System.err);
   } /* endcatch */
} // end-method

// ==========================================================================

} // end-class
