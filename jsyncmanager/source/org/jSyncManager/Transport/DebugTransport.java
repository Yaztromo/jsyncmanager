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
// $Id: DebugTransport.java,v 3.2 2004/07/14 04:31:15 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.Transport;

import org.jSyncManager.API.Transport.*;
import java.util.Properties;
import javax.swing.JPanel;

// ==========================================================================

/** A transport wrapper used for debugging purposes.
  * This wrapper can be used by the SLP protocol stack to wrap the data I/O
  * routines to dump the incoming and outgoing byte data to stdout.
  * Note that applications shouldn't try to instantiate this class -- it won't work.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2004/07/14 04:31:15 $.
  * @version $Revision: 3.2 $
  */

public class DebugTransport extends SLPTransportInterface {
   /** A handle to the transport class we're wrapping.            */
   protected SLPTransportInterface realTransport;

   /** A value to hold the incoming byte count.                   */
   protected int count=0;

// ==========================================================================

/** Constructs a new Debug Transport.
  * @exception TransportException thrown by the parent class if there is an initialization error.
  */
public DebugTransport(SLPTransportInterface transport) throws TransportException {
   realTransport=transport;
} // end-constructor

// ==========================================================================

/** Closes the implemented transport. This method should close the transport device being implemented.
  * @exception TransportException throws any required exception.
  */

public void close() throws TransportException {
   realTransport.close();
} // end-method

// --------------------------------------------------------------------------

/** Flushes the input buffer of any remaining data. 
  * @exception thrown when a problem occurs with flushing the stream.
  */

public void flush() throws TransportException {
   realTransport.flush();
} // end-method

// --------------------------------------------------------------------------

/** Returns the name of this Transport Interface. This method will return a string containing the name of
  * this transport interface. This is used when searching for and selecting from one of many available
  * transport interfaces that are installed on the system.
  * @return the name of this transport interface.
  */

public String getTransportName() {
   return realTransport.getTransportName();
} // end-method
     

// --------------------------------------------------------------------------

/** Opens a read/write connection to the implemented transport. This method should open the transport
  * device being implemented using default parameters.
  * @exception TransportException any exception the underlying code may throw.
  */

public void open() throws TransportException {
   realTransport.open();
} // end-method

// --------------------------------------------------------------------------

/** Read a single byte from the underlying data stream. This method call should abstract the underlying
  * data connection stream to allow the SLP protocol to read a single byte from the stream.
  * @return the byte that was read from the underlying transport.
  * @exception TransportException thrown if the underlying transport throws this exception.
  */

public byte readByte() throws TransportException {
	byte nextByte = 0;

   nextByte = realTransport.readByte();
   System.err.print(org.jSyncManager.API.Tools.UnsignedByte.toString(nextByte));
   System.err.print(" ");
   count++;
   if(count%8==0 && count%16!=0) System.err.print("| ");
   if(count%16==0) { 
      System.err.print("\n");
      System.err.flush();
   } // end-if
   return nextByte;
} // end-method

// --------------------------------------------------------------------------

/** Write an array of bytes to the underlying data stream. This method call should abstract the underlying
  * data connection stream to allow the SLP protocol to write an array of bytes to the stream.
  * @param data the bytes to be written to the underlying stream.
  * @exception TransportException thrown if the underlying transport throws this exception.
  */
public void writeBytes(byte data[]) throws TransportException {
   realTransport.writeBytes(data);
} // end-method

// --------------------------------------------------------------------------

/** Constructs this transports configuration panel.
  * @return a null object -- this class doesn't provide a configuration JPanel.
  */
protected JPanel constructConfigPanel() {
   return null;
} // end-method

// --------------------------------------------------------------------------

/** Initialize the port.
  * @exception TransportException thrown if there isn't sufficient info to setup the transport,
  * or if another exception has occurred.
  */
public void initialize() throws TransportException {
   realTransport.initialize();
} // end-method

// --------------------------------------------------------------------------

/** Initialize the port.
  * @param properties a reference to the properties file containing configuration information.
  * @param id the transport ID number to load data for.
  * @exception TransportException if there is a problem initializing the transport.
  */
public void initialize(Properties properties, int id) throws TransportException {
   realTransport.initialize(properties, id);
} // end-method

// --------------------------------------------------------------------------

/** Retrieves error information for a given TransportInitException.
  * @param ex the TransportInitException to be inspected.
  * @return a String object containing a text explaination for the exception.
  */
public String getTransportExceptionText(TransportException ex) {
   return realTransport.getTransportExceptionText(ex);
} // end-method

// --------------------------------------------------------------------------

/** Returns the fully-qualified classname for the resources package to use for this transport.
  * class here.
  * @return a String object containing the fully qualified classname for a ResoureBundle 
  * class to use for this transport.
  */
public String getResourceBundleName() {
   return "org.jSyncManager.Transport.Resources.Text.CommAPITransportResources";
} // end-method

// --------------------------------------------------------------------------

/** Returns the description for this Transport Interface. 
  * This method will return a string containing the description for
  * this transport interface.
  * @return the description for this transport interface.
  */
public String getTransportDescription() {
	return realTransport.getTransportDescription();
} // end-method

// ==========================================================================

} // end-class
