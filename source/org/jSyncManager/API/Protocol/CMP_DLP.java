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
// $Id: CMP_DLP.java,v 1.4 2003/02/12 23:12:28 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol;

import org.jSyncManager.API.Tools.UnsignedByte;
import java.io.PrintStream;

// ==========================================================================

/** CMP_DLP class.
  * This class provides the black-box for handling CMP and DLP packets.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2003/02/12 23:12:28 $.
  * @version $Revision: 1.4 $
  */

public class CMP_DLP {
	protected CMPDLPTransferInterface padpHandler=null;
	protected boolean connected=false;
	protected int speed = 9600;

// ==========================================================================

/**
 * Insert the method's description here.
 * Creation date: (09/04/00 4:55:37 PM)
 */

protected CMP_DLP() {
	// Do nothing
} // end-constructor

// --------------------------------------------------------------------------

public CMP_DLP(CMPDLPTransferInterface padp) {
	padpHandler = padp;
	padpHandler.connect();
} // end-constructor

// ==========================================================================

public void connect() throws NotConnectedException {
   byte speedFlag = 0;

   if (padpHandler instanceof PADP) {
      GenericPacket genericpacket = padpHandler.readPacket();
      if(determinePacketType(genericpacket)) return;
      if(speed!=9600) speedFlag = -128;

      try {
         padpHandler.transmitPacket(new CMP_Packet((byte)2, speedFlag, (byte)0, (byte)0, speed).packet2Bytes(), (byte)3, (byte)3);
      } catch(PADP_PacketTooBigException ex) {} 
   } /* endif */

   if (padpHandler instanceof USB) {
      try {
         rxHandshake();
      } /* endtry */
      catch (Exception e) {
         System.out.println("[CMP-DLP] - Caught Exception "+e);
      } /* endcatch */
   } /* endif */
	
	connected = true;
} // end-method

// --------------------------------------------------------------------------

protected boolean determinePacketType(GenericPacket genericpacket) {
	return genericpacket.data[0] >= 16;
} // end-method

// --------------------------------------------------------------------------

public void disconnect() {
	disconnect((char)0);
} // end-method

// --------------------------------------------------------------------------

public void disconnect(char c) {
	byte data[][] = new byte[1][2];
	data[0][0] = (byte)(c / 256);
	data[0][1] = (byte)(c % 256);

	if(connected) {
		DLP_Packet dlp_packet = new DLP_Packet((byte)47, data);
		dlp_packet.hostSocket = 3;
		dlp_packet.serverSocket = 3;

		try {
			getDLPPacket(dlp_packet);
		} catch(NotConnectedException ex) {
		} catch(DLPError ex) {}
	}

	padpHandler.disconnect();
	connected = false;
} // end-method

// --------------------------------------------------------------------------

public DLP_Packet getDLPPacket(DLP_Packet dlp_packet) throws NotConnectedException, DLPError {
	if(!connected) throw new NotConnectedException("Not connected.");

	try {
		padpHandler.transmitPacket(dlp_packet.packet2Bytes(), dlp_packet.hostSocket, dlp_packet.serverSocket);
	} catch(PADP_PacketTooBigException ex) {
		System.out.println("## Packet too big.");
		throw new NotConnectedException();
	}
	
	GenericPacket genericpacket = padpHandler.readPacket();

	if(genericpacket == null) {
		System.out.println("[CMP]  > Received a null packet!");
		throw new NotConnectedException();
	}

	if(genericpacket.data == null) {
		System.out.println("[CMP]  > Received a packet with null data!");
		throw new NotConnectedException();
	}

	if((genericpacket.data[0] < 16) & (genericpacket.data[0] >= 0)) {
		System.out.println("[CMP] - First byte is less than 0x10: " + UnsignedByte.toString(genericpacket.data[0]));
		return null;
	}
	
	DLP_Packet pkt = DLP_Packet.bytes2Packet(genericpacket.data);

	if(pkt.getErrorCode() != 0) {
			throw new DLPError(pkt);
	} else {
		return pkt;
	}
} // end-method

// --------------------------------------------------------------------------

/**
 * This method was created in VisualAge.
 * @return int
 */
public int getSpeed() {
	return speed;
} // end-method

// --------------------------------------------------------------------------

public boolean isConnected() {
	return connected;
} // end-method

// --------------------------------------------------------------------------

/**
 * This method was created in VisualAge.
 * @param newValue int
 */
public void setSpeed(int newValue) {
	this.speed = newValue;
} // end-method

// --------------------------------------------------------------------------

public void suspend() throws NotConnectedException {
	byte data[][] = {{0, 0}};

	if(!connected) throw new NotConnectedException("Not connected.");
	DLP_Packet dlp_packet = new DLP_Packet((byte)DLP_Packet.END_OF_SYNC, data);
	dlp_packet.hostSocket = 3;
	dlp_packet.serverSocket = 3;

	try {
		getDLPPacket(dlp_packet);
	} catch(DLPError ex) {}
	
	connected = false;
	padpHandler.suspendConnection();
} // end-method

// --------------------------------------------------------------------------
	
/**
 * USB Receive Handshake
 */
protected void rxHandshake() throws Exception {
   byte[] msg1 = {
      (byte)0x12,(byte)0x01,(byte)0x00,(byte)0x00,(byte)0x00,(byte)0x00,
      (byte)0x00,(byte)0x00,(byte)0x00,(byte)0x20,(byte)0x00,(byte)0x00,
      (byte)0x00,(byte)0x24,(byte)0xff,(byte)0xff,(byte)0xff,(byte)0xff,
      (byte)0x3c,(byte)0x00,(byte)0x3c,(byte)0x00,(byte)0x00,(byte)0x00,
      (byte)0x00,(byte)0x00,(byte)0x00,(byte)0x00,(byte)0x00,(byte)0x00,
      (byte)0xc0,(byte)0xa8,(byte)0xa5,(byte)0x1f,(byte)0x04,(byte)0x27,
      (byte)0x00,(byte)0x00,(byte)0x00,(byte)0x00,(byte)0x00,(byte)0x00,
      (byte)0x00,(byte)0x00,(byte)0x00,(byte)0x00,(byte)0x00,(byte)0x00,
      (byte)0x00,(byte)0x00
   };

   byte[] msg2 = {
      (byte)0x13,(byte)0x01,(byte)0x00,(byte)0x00,(byte)0x00,(byte)0x00,
      (byte)0x00,(byte)0x00,(byte)0x00,(byte)0x20,(byte)0x00,(byte)0x00,
      (byte)0x00,(byte)0x20,(byte)0xff,(byte)0xff,(byte)0xff,(byte)0xff,
      (byte)0x00,(byte)0x3c,(byte)0x00,(byte)0x3c,(byte)0x00,(byte)0x00,
      (byte)0x00,(byte)0x00,(byte)0x00,(byte)0x00,(byte)0x00,(byte)0x01,
      (byte)0x00,(byte)0x00,(byte)0x00,(byte)0x00,(byte)0x00,(byte)0x00,
      (byte)0x00,(byte)0x00,(byte)0x00,(byte)0x00,(byte)0x00,(byte)0x00,
      (byte)0x00,(byte)0x00,(byte)0x00,(byte)0x00 };

   GenericPacket pkt;

   // Dump 22 Bytes
   pkt=padpHandler.readPacket();

   padpHandler.transmitPacket(msg1, (byte)0, (byte)0);
   
   // Dump 50 Bytes
   pkt=padpHandler.readPacket();

   padpHandler.transmitPacket(msg2, (byte)0, (byte)0);

   // Dump 8 Bytes
   pkt=padpHandler.readPacket();
} // end-method

// ==========================================================================

} // end-class
