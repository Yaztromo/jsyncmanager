// --------------------------------------------------------------------------
// The jSyncManager Project -- Source File.
// Copyright (c) 1998 - 2002 Brad BARCLAY <bbarclay@acm.org>
// --------------------------------------------------------------------------
// OSI Certified Open Source Software
// This file is licensed under the GNU General Public License, version 2.
// http://www.opensource.org/licenses/gpl-license.php
// --------------------------------------------------------------------------
// $Id$
// --------------------------------------------------------------------------

package jSyncManager.Transport;

import java.io.IOException;

/** SLP Transport Abstract Class. 
  * This abstract class provides a standardized manner in which to define
  * the possible transport mechanisms for a SLP packet, including various
  * serial interfaces, and potentially through the embedding of SLP into
  * other protocols.
  * @author Brad BARCLAY &lt;bbarclay@acm.org&gt;
  * @author Lost modified by: $Author$ on $Date$.
  * @version $Revision$
  */

public abstract class SLPTransportInterface {
	/** The name of the selected serial port, in device-dependent format. */
	protected String portName=null;
/** Creates a new SLPTransportInterface.
 * @param portName the device-dependent name of the port to open.
 */

public SLPTransportInterface(String portName) {
	this.portName = portName;
}
/** Closes the implemented transport. This method should close the transport device being implemented.
  * @exception Exception throws any required exception.
  */

public abstract void close() throws Exception;
/** Flushes the input buffer of any remaining data. 
  * @exception thrown when a problem occurs with flushing the stream.
  */

public abstract void flush() throws IOException;
/** Returns the name of this Transport Interface. This method will return a string containing the name of
  * this transport interface. This is used when searching for and selecting from one of many available
  * transport interfaces that are installed on the system.
  * @return the name of this transport interface.
  */

public static String getName() {
	return "Abstract port class.";
}
/** Returns an array of Strings representing the names of available ports. This method will return to the
  * caller an array of strings representing the serial ports available on this system. 
  * @return an array of String representing the names of the available ports. 
  */
  
public static String[] getPortNames() {
	return null;
}
/** Retrieves the port name for the active serial port. 
  * @return the port ID name of the active serial port.
  */

public String getSelectedPortName() {
	return portName;
}
/** Opens a read/write connection to the implemented transport. This method should open the transport
  * device being implemented using default parameters.
  * @exception Exception any exception the underlying code may throw.
  */

public abstract void open() throws Exception;
/** Read a single byte from the underlying data stream. This method call should abstract the underlying
  * data connection stream to allow the SLP protocol to read a single byte from the stream.
  */

public abstract byte readByte(); 
/** Changes the speed of the underlying transport mechanism. This method should allow the protocol stack
  * to set the speed for communications, if the underlying transport supports speed changing. This is
  * implemented for speed negotiation for serial line transports, other transports should present a null
  * implementation if speed negotiation is not supported (ie: for a TCP/IP based transport) 
  * @param speed - The speed to set the transport to.
  * @exception Exception any exception the underlying code may throw.
  */

public abstract void setSpeed(int speed) throws Exception;
/** Write an array of bytes to the underlying data stream. This method call should abstract the underlying
  * data connection stream to allow the SLP protocol to write an array of bytes to the stream.
  * @param data the bytes to be written to the underlying stream.
  */

public abstract void writeBytes(byte data[]);
}
