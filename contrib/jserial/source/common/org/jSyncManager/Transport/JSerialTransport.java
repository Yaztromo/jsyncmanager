// --------------------------------------------------------------------------
// The jSyncManager Project -- Source File.
// Copyright (c) 1998 - 2002 Brad BARCLAY <bbarclay@acm.org>
// --------------------------------------------------------------------------
// OSI Certified Open Source Software
// This file is licensed under the GNU General Public License, version 2.
// http://www.opensource.org/licenses/gpl-license.php
// --------------------------------------------------------------------------
// $Id: JSerialTransport.java,v 1.2 2002/11/02 08:27:01 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.Transport;

import org.jSyncManager.JSerial.SerialInterface;
import org.jSyncManager.API.Transport.*;
import java.io.*;
import java.util.Properties;
import javax.swing.*;

// ==========================================================================

/** JSerial Transport implementation of the J-HotSync SLPTransport Interface. This class defines the transport
  * interface based on the J-HotSync Protocol stack's SLPTransportInterface Interface, providing hardware serial
  * port access through the Java Serial Handler, written by Brad BARCLAY. 
  * @author Brad BARCLAY &lt;bbarclay@acm.org&gt;
  * @author Last modified by: $Author$ on $Date$.
  * @version $Revision$
  */
  
public class JSerialTransport extends SerialTransportInterface {
	private transient SerialInterface serial;
	private transient DataInputStream dis;
	private transient DataOutputStream dos;
	private transient boolean openState;

// ==========================================================================

/** Construct a new instance of the JSerial Transport. This constructor initiates a new instance of the
  * JSerial Handler, for the requested port, at 9600bps, 8-N-1. 
  * @param portName - a String representing the port to use. 
  * @exception Exception This constructor just passes on any exception thrown by the JSerial constructor.
  */

public JSerialTransport() throws TransportException {
	super();
	openState = false;
	//byte temp = Byte.valueOf(portName.substring(7)).byteValue();
	//serial = new SerialInterface(temp);
	//serial.setRTSCTS(true);
} // end-constructor

// ==========================================================================

/** Closes the JSerial Transport. This method closes the JSerial Transport.
  * @exception Exception this just throws any exceptions that occur during closure.
  */

public void close() throws TransportException {
	openState = false;
	dos.close();
	dis.skip(dis.available());
	dis.close();
} // end-method

// --------------------------------------------------------------------------

/** Flushes the input buffer of any remaining data. 
  * @exception IOException thrown when a problem occurs with flushing the stream.
  */

public void flush() throws TransportException {
	dis.skip(dis.available());
} // end-method

// --------------------------------------------------------------------------

/** Returns the name of this J-Serial implementation. This method will return the platform name string for
  * the JSerial handler. 
  * @return the name of the local JSerial handler.
  */

public String getTransportName() {
	return SerialInterface.getPlatformName();
} // end-method

// --------------------------------------------------------------------------

/** Opens a read/write connection to the JSerial Transport. This method will open the serial port for
  * communications.
  * @exception Exception throws any exceptions encountered while opening the port.
  */

public void open() throws TransportException {
	dis = new DataInputStream(serial.getInputStream());
	dos = new DataOutputStream(serial.getOutputStream());
	if(!openState) serial.grabPort();
	openState = true;
} // end-method

// --------------------------------------------------------------------------

/** Read a single byte from the underlying data stream. This method will read and return the next available
  * byte in the stream.
  * @return the next byte from the underlying serial buffer/port.
  */

public byte readByte() {
	if(!openState) return 0;
	try {
		byte byte0 = dis.readByte();
		return byte0;
	} catch(IOException ex) {
		return 0;
	}
} // end-method

// --------------------------------------------------------------------------

/** Changes the speed of the serial port. This method will tell the JSerial handler to change to the specified
  * speed. 
  * @param speed The speed to set the transport to.
  * @exception Exception any exception encountered while setting the speed is rethrown.
  */

protected void setSpeed(int speed) throws TransportException {
	flush();
	serial.setCurrentSpeed(speed);
} // end-method

// --------------------------------------------------------------------------

/** Write an array of bytes to the underlying data stream. This method call will write an array of bytes to
  * the underlying serial data stream.
  * @param data the array of bytes to be written.
  */

public void writeBytes(byte data[]) {
	if(!openState) return;
	try {
		dos.write(data, 0, data.length);
	} catch(IOException ex) {}
} // end-method

// --------------------------------------------------------------------------

protected JPanel constructConfigPanel() {

} // end-method

// --------------------------------------------------------------------------

public void initialize() throws TransportException {

} // end-method

// --------------------------------------------------------------------------

public void initialize(Properties properties, int id) throws TransportException {

} // end-method

// --------------------------------------------------------------------------

public String getTransportExceptionText(TransportException ex) {

} // end-method

// --------------------------------------------------------------------------

public java.lang.String getResourceBundleName() {

} // end-method

// --------------------------------------------------------------------------

public java.lang.String getTransportDescription() {

} // end-method

// --------------------------------------------------------------------------

public int getPreferredSyncSpeed() {

} // end-method

// ==========================================================================

} // end-class

