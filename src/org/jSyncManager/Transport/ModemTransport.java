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

import java.io.*;
import java.util.Enumeration;
import java.util.EventObject;
import javax.comm.*;
import jSyncManager.Tools.UnsignedByte;

/**
  * Modem Communications Transport.
  * This transport, based on the Sun Communications API provides additional
  * connection and configuration methods required for synchronizing through
  * a modem connection.  It assumes a modem with a standard response set.
  * @author Brad BARCLAY &lt;bbarclay@acm.org&gt;
  * @author Lost modified by: $Author$ on $Date$.
  * @version $Revision$
  */

public class ModemTransport extends SLPTransportInterface {
	protected CommPortIdentifier port;
	protected SerialPort ser;
	protected DataInputStream dis;
	protected DataOutputStream dos;
	protected boolean connected;
		
	protected boolean modemConnected = false;
	protected String initString = new String("ATZ");
	protected static int fixedSpeed = 57600;
/**
 * Creates a new instance of the ModemTransport class.
 * @param portName the name of the port to open.
 * @param init the modem initialization string.  If null, this string defaults to "ATZ".
 * @exception java.lang.Exception any exception thrown by the underlying serial handler.
 */

public ModemTransport(String portName, String init) throws Exception {
	super(portName);
	connected = false;
	port = CommPortIdentifier.getPortIdentifier(portName);
	ser = (SerialPort)port.open("SLP_Transport", 100);
	ser.setSerialPortParams(fixedSpeed, 8, 1, 0);
	ser.setFlowControlMode(3);
	dis = new DataInputStream(ser.getInputStream());
	dos = new DataOutputStream(ser.getOutputStream());
	connected = true;
		
	if(init!=null) setInitString(init);

	//Send the modem INIT string
	dos.writeBytes(getInitString()+"\n\r");
}
/** Closes the Java COMM API port.
  * @exception Exception any exception encountered is rethrown.
  */

public void close() throws Exception {
	disconnect();
	dis.skip(dis.available());
	dis.close();
	dos.close();
	ser.close();
	connected = false;
}
/**
 * This method is used to flag that the modem is disconnected.
 * NOTE:  this method does not actually cause the modem to hang up.
 * It is currently assumed that the Palm will drop the connection, and
 * that the modem hardware will automatically hangup in response.
 */

public void disconnect() {
	modemConnected=false;
}
/**
 * Finalizes this ModemTransport object by closing it's connection.
 */

protected void finalize() throws Throwable {
	close();
}
/** Flushes the input buffer of any remaining data. 
  * @exception IOException thrown when a problem occurs with flushing the stream.
  */

public void flush() throws IOException {
	while (dis.available() > 0) { 
		dis.read();
	}
}
/**
 * Returns the fixed serial port speed being used to interface between the
 * host and the modem.
 * @return the serial speed used between the host and the modem.
 */

public int getFixedSpeed() {
	return fixedSpeed;
}
/**
 * Returns the initialization string being used by this transport.
 * @return The init string being used by this transport.
 */

public String getInitString() {
	return initString;
}
/** Returns the name of this Transport Interface. This method will return a string containing the name of
  * this transport interface. This is used when searching for and selecting from one of many available
  * transport interfaces that are installed on the system. 
  * @return the name of this transport interface.
  */

public static String getName() {
	return "Sun Java Communications API Bridge for Modems Class by Brad Barclay";
}
/** Returns an array of Strings representing the names of available ports. This method will return to the
  * caller an array of strings representing the serial ports available on this system. 
  * @return an array of String representing the names of the available ports.
  */

public static String[] getPortNames() {
	String as[] = new String[64];
	int i = 0;
	Enumeration enumeration = null;

	try {
		enumeration = CommPortIdentifier.getPortIdentifiers();
	} catch(NoClassDefFoundError ex) {
		return null;
	}
	
	while(enumeration.hasMoreElements()) {
		as[i++] = ((CommPortIdentifier)enumeration.nextElement()).getName();
	}

	String as1[] = new String[i];
	for(int j = 0; j < i; j++) 	as1[j] = as[j];
	return as1;
}
/** Opens a read/write connection to the implemented transport. This method should open the transport
  * device being implemented using default parameters.
  * @exception IOException thrown when a problem occurs with flushing the stream.
  */

public void open() throws Exception {
	if(connected) return;
	else {
		ser = (SerialPort)port.open("SLP_Transport", 100);
		ser.setSerialPortParams(fixedSpeed, 8, 1, 0);
		ser.setFlowControlMode(3);
		dis = new DataInputStream(ser.getInputStream());
		dos = new DataOutputStream(ser.getOutputStream());		
		
		// Send the modem INIT string
		dos.writeBytes(getInitString()+"\n");
		
		connected = true;
		return;
	}
}
/** Read a single byte from the Java COMM API port.
  */

public byte readByte() {
	waitForModemConnection();
	
	try {
		byte data = dis.readByte();
		return data;
	} catch(IOException ex) {
		return 0;
	}
}
/**
 * Sets the fixed serial speed.
 * @param newValue the serial speed to fix the port to.
 */

public static void setFixedSpeed(int newValue) {
	fixedSpeed = newValue;
}
/**
 * Sets the modem init string to use with this transport.
 * @param newValue the init string to use with this transport object.
 */

public void setInitString(String newValue) {
	this.initString = newValue;
}
/** Sets the speed of the underlying Java COMM API port.
  * @param speed The speed to set the transport to.
  * @exception IOException thrown when a problem occurs with flushing the stream.
  */

public void setSpeed(int speed) throws Exception {
	return;
}
/**
 * Waits for the modem to connect.
 */

private void waitForModemConnection() {
	int stage=0;
	char data=0;
	
	if(modemConnected) return;
	
	// Wait for the modem to connect
	while(true) {
		// Try to get the string "CONNECT"
		try {
			data=(char)dis.readByte();
		} catch (Exception e) {}

		switch(stage) {
			case 0:		if(data=='C') stage++;
						break;
			case 1:		if(data=='O') stage++;
						else stage=0;
						break;
			case 2:		if(data=='N') stage++;
						else stage=0;
						break;
			case 3:		if(data=='N') stage++;
						else stage=0;
						break;
			case 4:		if(data=='E') stage++;
						else stage=0;
						break;
			case 5:		if(data=='C') stage++;
						else stage=0;
						break;
			case 6:		if(data=='T') stage++;
						else stage=0;
						break;
			default:	stage=0;
		}

		if (stage==7) break;
	}

	modemConnected=true;
}
/** Writes an array of bytes to the Java COMM API port.
  * @param data the bytes to be written to the serial port.
  */

public void writeBytes(byte data[]) {
	try {
		dos.write(data, 0, data.length);
	} catch(IOException ex) {}
}
}
