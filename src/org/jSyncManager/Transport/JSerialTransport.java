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

import CA.BrockU.cosc.Serial.SerialInterface;
import java.io.*;

/** JSerial Transport implementation of the J-HotSync SLPTransport Interface. This class defines the transport
  * interface based on the J-HotSync Protocol stack's SLPTransportInterface Interface, providing hardware serial
  * port access through the Java Serial Handler, written by Brad BARCLAY. 
  * @author Brad BARCLAY &lt;bbarclay@acm.org&gt;
  * @author Lost modified by: $Author$ on $Date$.
  * @version $Revision$
  */
  
public class JSerialTransport extends SLPTransportInterface {
	private SerialInterface serial;
	private DataInputStream dis;
	private DataOutputStream dos;
	private boolean openState;
/** Construct a new instance of the JSerial Transport. This constructor initiates a new instance of the
  * JSerial Handler, for the requested port, at 9600bps, 8-N-1. 
  * @param portName - a String representing the port to use. 
  * @exception Exception This constructor just passes on any exception thrown by the JSerial constructor.
  */

public JSerialTransport(String portName) throws Exception {
	super(portName);
	openState = false;
	byte temp = Byte.valueOf(portName.substring(7)).byteValue();
	serial = new SerialInterface(temp);
	serial.setRTSCTS(true);
}
/** Closes the JSerial Transport. This method closes the JSerial Transport.
  * @exception Exception this just throws any exceptions that occur during closure.
  */

public void close() throws Exception {
	openState = false;
	dos.close();
	dis.skip(dis.available());
	dis.close();
}
/** Flushes the input buffer of any remaining data. 
  * @exception IOException thrown when a problem occurs with flushing the stream.
  */

public void flush() throws IOException {
	dis.skip(dis.available());
}
/** Returns the name of this J-Serial implementation. This method will return the platform name string for
  * the JSerial handler. 
  * @return the name of the local JSerial handler.
  */

public static String getName() {
	return SerialInterface.getPlatformName();
}
/** Returns an array of Strings representing the names of available ports. This method will return to the
  * caller an array of strings representing the serial ports available on this system. 
  * @return an array of String representing the names of the available ports.
  */

public static String[] getPortNames() {
	try {
		SerialInterface.getPlatformName();
	} catch(NoClassDefFoundError ex) {
		return null;
	}
	
	String as[] = new String[8];
	for(int i = 0; i < 8; i++) as[i] = new String("Serial " + i);
	return as;
}
/** Opens a read/write connection to the JSerial Transport. This method will open the serial port for
  * communications.
  * @exception Exception throws any exceptions encountered while opening the port.
  */

public void open() throws Exception {
	dis = new DataInputStream(serial.getInputStream());
	dos = new DataOutputStream(serial.getOutputStream());
	if(!openState) serial.grabPort();
	openState = true;
}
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
}
/** Changes the speed of the serial port. This method will tell the JSerial handler to change to the specified
  * speed. 
  * @param speed The speed to set the transport to.
  * @exception Exception any exception encountered while setting the speed is rethrown.
  */

public void setSpeed(int speed) throws Exception {
	flush();
	serial.setCurrentSpeed(speed);
}
/** Write an array of bytes to the underlying data stream. This method call will write an array of bytes to
  * the underlying serial data stream.
  * @param data the array of bytes to be written.
  */

public void writeBytes(byte data[]) {
	if(!openState) return;
	try {
		dos.write(data, 0, data.length);
	} catch(IOException ex) {}
}
}
