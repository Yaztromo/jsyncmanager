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
import java.util.*;
import javax.comm.*;

/** Sun Communications API Transport. This class provides a bridge between Sun Microsystem's Java
  * Communications API and the SLP Protocol class. 
  * @author Brad BARCLAY &lt;bbarclay@acm.org&gt;
  * @author Lost modified by: $Author$ on $Date$.
  * @version $Revision$
  */

public class CommAPITransport extends SLPTransportInterface {
	protected CommPortIdentifier port;
	protected SerialPort ser;
	protected DataInputStream dis;
	protected DataOutputStream dos;
	protected boolean connected;
	//private int count = 0;
/** Create a new instance of the Comm API Transport. This constructor creates a new instance of the
  * Comm API Transport. 
  * @param portName A string representing the Comm Port to be used. 
  * @exception Exception used to pass any exceptions thrown during initialization.
  */

public CommAPITransport(String portName) throws Exception {
	super(portName);
	connected = false;
	port = CommPortIdentifier.getPortIdentifier(portName);
	ser = (SerialPort)port.open("SLP_Transport", 100);
	ser.setSerialPortParams(9600, 8, 1, 0);
	ser.setFlowControlMode(3);
	dis = new DataInputStream(ser.getInputStream());
	dos = new DataOutputStream(ser.getOutputStream());
	connected = true;
}
/** Closes the Java COMM API port.
  * @exception Exception any exception encountered is rethrown.
  */

public void close() throws Exception {
	dis.skip(dis.available());
	dis.close();
	dos.close();
	ser.close();
	connected = false;
}
/**
 * This method was created in VisualAge.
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
/** Returns the name of this Transport Interface. This method will return a string containing the name of
  * this transport interface. This is used when searching for and selecting from one of many available
  * transport interfaces that are installed on the system. 
  * @return the name of this transport interface.
  */

public static String getName() {
	return "Sun Java Communications API Bridge Class by Brad Barclay";
}
/** Returns an array of Strings representing the names of available ports. This method will return to the
  * caller an array of strings representing the serial ports available on this system. 
  * @return an array of String representing the names of the available ports.
  */

public static String[] getPortNames() {
	Vector v = new Vector();
	Enumeration enumeration = null;

	try {
		enumeration = CommPortIdentifier.getPortIdentifiers();
	} catch(NoClassDefFoundError ex) {
		System.out.println("Unable to find class \"CommPortIdentifier\"");
		return null;
	}
	
	while(enumeration.hasMoreElements()) {
		v.addElement(((CommPortIdentifier)enumeration.nextElement()).getName());
	}

	String ret[] = new String[v.size()];
	for(int j = 0; j < v.size(); j++) 	ret[j] = (String)v.elementAt(j);
	return ret;
}
/** Opens a read/write connection to the implemented transport. This method should open the transport
  * device being implemented using default parameters.
  * @exception IOException thrown when a problem occurs with flushing the stream.
  */

public void open() throws Exception {
	if(connected) {
		return;
	} else {
		ser = (SerialPort)port.open("SLP_Transport", 100);
		ser.setSerialPortParams(9600, 8, 1, 0);
		ser.setFlowControlMode(3);
		dis = new DataInputStream(ser.getInputStream());
		dos = new DataOutputStream(ser.getOutputStream());		
		connected = true;
		return;
	}
}
/** Read a single byte from the Java COMM API port.
  */

public byte readByte() {
	try {
		byte nextByte = dis.readByte();
		//System.out.print(jSyncManager.Tools.UnsignedByte.toString(nextByte));
		//count++;
		//if(count%8==0 && count%16!=0) System.out.print(" | ");
		//if(count%16==0) System.out.print("\n");
		return nextByte;
	} catch(IOException ex) {
		//System.out.println("\nIOException encountered: "+ex);
		//count=0;
		return 0;
	}
}
/** Sets the speed of the underlying Java COMM API port.
  * @param speed The speed to set the transport to.
  * @exception IOException thrown when a problem occurs with flushing the stream.
  */

public void setSpeed(int speed) throws Exception {
	flush();
	ser.setSerialPortParams(speed, 8, 1, 0);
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
