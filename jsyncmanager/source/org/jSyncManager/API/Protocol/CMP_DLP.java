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
// $Id: CMP_DLP.java,v 3.16 2004/11/08 14:25:18 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol;

import org.jSyncManager.API.Tools.UnsignedByte;

// ==========================================================================

/** CMP_DLP class.
  * This class provides the black-box for handling CMP and DLP packets.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2004/11/08 14:25:18 $.
  * @version $Revision: 3.16 $
  */

public class CMP_DLP {
   /** The underlying CMPDLPTransferInterface object to use for packet I/O.   */
	protected CMPDLPTransferInterface padpHandler=null;

   /** The connection state.
     * Set to <b>true</b> if the protocol stack is connected to the remote end,
     * otherwise set to <b>false</b>.
     */
	protected boolean connected=false;

   /** The speed to use for serial synchronization.
     * This field is ignored for non-serial synchronizations.
     * The default is 9600bps.
     */
	protected int speed = 9600;

// ==========================================================================

/** Construct an instance of the CMP_DLP class with no parameters.
  * This method is protected for use by subclasses.
  */

protected CMP_DLP() {
	// Do nothing
} // end-constructor

// --------------------------------------------------------------------------

/** Construct an instance of the CMP_DLP class using the specified underlying
  * CMPDLPTransferInterface protocol handler.
  * @param padp the underlying CMPDLPTransferInterface protocol handler to use for I/O.
  */

public CMP_DLP(CMPDLPTransferInterface padp) {
	padpHandler = padp;
} // end-constructor

// ==========================================================================

/** Attempt to listen for a connection to the remote CMP/DLP enabled device.
  * This method will block until a connection is initiated, so it's safe to call and
  * wait until a connection occurs.  Interactive applications should call this method in
  * a seperate thread to allow the user to continue interacting with the application.
  * @exception NotConnectedException thrown if the connection is lost during connection initialization.
  */

public void connect() throws NotConnectedException {
   byte flags = 0;

	if (!padpHandler.isConnected()) padpHandler.connect();
   
   if (padpHandler instanceof PADP) {
      GenericPacket pkt;
      CMP_Packet cmpPkt;
      while(true) {
         pkt = padpHandler.readPacket();
         if(determinePacketType(pkt)) {
            System.err.println("CMP > Received a PADP Packet when we were expecting a CMP Packet.  Retrying...");
            continue;
         } /* endif */
      
         CMPPacketInterface cmpPktI = CMP_Packet.bytes2Packet(pkt.data);
         if (cmpPktI instanceof CMP_Packet) { 
            cmpPkt = (CMP_Packet) cmpPktI;
            break;
         } else {
            // We weren't expecting a CMP Extended packet here.  Report the eror and return.
            System.err.println("CMP > Received a CMP Extended Packet when we were expecting a CMP Basic Packet.");
            System.err.println(cmpPktI.toString());
            continue;
         } /* endif */
      } /* endwhile */
      
      if(speed!=9600) flags = CMP_Packet.CHANGE_BAUD_RATE;
      
      if(cmpPkt.testFlag(CMP_Packet.LONG_PACKET_SUPPORT)) {
         flags |= CMP_Packet.LONG_PACKET_SUPPORT;
         padpHandler.useLongPackets(true);
      } else {
         padpHandler.useLongPackets(false);
      } // end-if
      
      try {
         padpHandler.transmitPacket(new CMP_Packet(CMP_Packet.CMP_INIT, flags, (byte)0, (byte)0, speed).packet2Bytes(), (byte)3, (byte)3);
      } catch(PADP_PacketTooBigException ex) {
         System.out.println("[CMP-DLP] - Caught Exception "+ex);
         ex.printStackTrace(System.err);
      } /* endcatch */
   } /* endif */

   if (padpHandler instanceof USB) {
      try {
         rxHandshake();
      } /* endtry */
      catch (PADP_PacketTooBigException e) {
         System.out.println("[CMP-DLP] - Caught Exception "+e);
         e.printStackTrace(System.err);
      } /* endcatch */
   } /* endif */
	
	connected = true;
} // end-method

// --------------------------------------------------------------------------

/** A method to determine the type of incoming packet.
  * @return <b>true</b> if this packet is a PADP packet, <b>false</b> otherwise.
  */

protected boolean determinePacketType(GenericPacket genericpacket) {
	return genericpacket.data[0] >= 16;
} // end-method

// --------------------------------------------------------------------------

/** A method to cause the protocol stack issue a disconnect request.
  * This method simply calls <i>disconnect(char)</i> 
  * with a disconnect reason code of 0.
  */

public void disconnect() {
	disconnect((char)0);
} // end-method

// --------------------------------------------------------------------------

/** A method to cause the protocol stack issue a disconnect request 
  * with the specified disconnect reason code.
  * @param c the reason code for the disconnect.
  */

public void disconnect(char c) {
	byte data[][] = new byte[1][2];
   UnsignedByte.copyCharToByteArray(c, data[0], 0);

	if(connected) {
		DLP_Packet dlp_packet = new DLP_Packet((byte)DLP_Packet.END_OF_SYNC, data);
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

/** Retreives a DLP packet from the underlying protocol in the stack.
  * This method uses a request/response format, so in order to get a packet of data, you have to
  * request the packet via a DLP Request packet.
  * @param dlp_packet the packet containing the DLP request.
  * @return the DLP_Packet containing the response from the remote end.
  * @exception NotConnectedException thrown if the connection is lost during 
  * request/responce processing, or if this method was called prior to a connection 
  * being initialized via connect().
  * @exception DLPError if the request resulted in an error on the remote end, a DLPError is thrown.
  */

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
		throw new DLPError(null);
	}

	if(genericpacket.data == null) {
		System.out.println("[CMP]  > Received a packet with null data!");
		throw new DLPError(null);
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

/** Retreives the speed of the connection.
  * This value is only valid for serial based connections.  Other connections
  * will return the default speed value of 9600bps, and should be ignored.
  * @return the speed of the serial connection.
  */

public int getSpeed() {
	return speed;
} // end-method

// --------------------------------------------------------------------------

/** Returns the connection status of this protocol layer.
  * @return <b>true</b> if we're connected to the remote device still, <b>false</b> otherwise.
  */

public boolean isConnected() {
	return connected;
} // end-method

// --------------------------------------------------------------------------

/** Sets the speed that this protocol should attempt to use for serial synchronization sessions.
  * This method has no effect for non-serial synchronization.
  * @param newValue the speed that the synchronization should be attempted at.
  */
public void setSpeed(int newValue) {
	this.speed = newValue;
} // end-method

// --------------------------------------------------------------------------

/** Suspends the synchronization.
  * Calling this method closes down the current synchronization session, while leaving the
  * protocol stack in tact so it can begin another synchronization session as 
  * soon as this method returns.  This method will alsa attempt to suspend the 
  * protocol layer beneath it.
  * @exception NotConnectedException thrown if the connection to the remote end is lost.
  */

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
 * USB Receive Handshake.
 */
protected void rxHandshake() throws PADP_PacketTooBigException, NotConnectedException {
   GenericPacket pkt;
   USBMagicPacket magicPkt;

   // Read the wakeup packet.
   pkt = padpHandler.readPacket();
   magicPkt = new USBMagicPacket(pkt.data);
   
   if(magicPkt.getRequestID()!=USBMagicPacket.WAKEUP_REQUEST_ID) {
      System.err.println("[CMP DLP] - Initial USB packet wasn't a wakeup packet!");
      System.err.println(magicPkt.toString());
      System.err.println("\n[CMP DLP] - Actual Packet Data:\n");
      System.err.println(UnsignedByte.toString(pkt.data));
      System.err.println("[CMP DLP] - Continuing...");
   } // end-if

   // Send the first packet
   magicPkt = new USBMagicPacket(USBMagicPacket.FIRST_REQUEST_ID, false, USBMagicPacket.FIRST_REQUEST_PKT);
   padpHandler.transmitPacket(magicPkt.packet2bytes(), (byte)0, (byte)0);
   
   // Read the first response packet
   pkt=padpHandler.readPacket();
   magicPkt = new USBMagicPacket(pkt.data);
   
   if (magicPkt.getRequestID()!=USBMagicPacket.FIRST_REQUEST_ID) {
      System.err.println("[CMP DLP] - First response packet ID didn't match the request ID!");
      System.err.println(magicPkt.toString());
      System.err.println("\n[CMP DLP] - Actual Packet Data:\n");
      System.err.println(UnsignedByte.toString(pkt.data));
      System.err.println("[CMP DLP] - Continuing...");
   } // end-if

   // Send the second packet
   magicPkt = new USBMagicPacket(USBMagicPacket.SECOND_REQUEST_ID, false, USBMagicPacket.SECOND_REQUEST_PKT);
   padpHandler.transmitPacket(magicPkt.packet2bytes(), (byte)0, (byte)0);

   // Read the second response packet
   pkt=padpHandler.readPacket();
   magicPkt = new USBMagicPacket(pkt.data);
   
   if (magicPkt.getRequestID()!=USBMagicPacket.SECOND_REQUEST_ID) {
      System.err.println("[CMP DLP] - Second response packet ID didn't match the request ID!");
      System.err.println(magicPkt.toString());
      System.err.println("\n[CMP DLP] - Actual Packet Data:\n");
      System.err.println(UnsignedByte.toString(pkt.data));
      System.err.println("[CMP DLP] - Continuing...");
   } // end-if
   
   // Done!
} // end-method

// --------------------------------------------------------------------------

/** Retreives a raw packet from the underlying protocol in the stack.
  * @return the GenericPacket containing the data from the remote end.
  * @exception NotConnectedException thrown if the connection is lost during 
  * request/responce processing, or if this method was called prior to a connection 
  * being initialized via connect().
  */

public byte[] readRawPacket() throws NotConnectedException {
	return padpHandler.readPacket().data;
} // end-method

// --------------------------------------------------------------------------

/** Write a raw packet to the underlying protocol in the stack.
  * @param data the byte array to be written to the handheld.
  * @param srcSocket the source socket (usually 3).
  * @param destSocket the destination socket (usually 3).
  * @exception NotConnectedException thrown if the connection is lost during 
  * request/responce processing, or if this method was called prior to a connection 
  * being initialized via connect().
  */
public void writeRawPacket(byte[] data, byte srcSocket, byte destSocket) throws NotConnectedException {
   final int S64K = 65536;
   try {
      if (padpHandler instanceof USB || data.length<S64K) padpHandler.transmitPacket(data, srcSocket, destSocket);
      else {
         int ptr = 0;
         byte[] temp=new byte[S64K];
         while(ptr+S64K < data.length) {
            System.arraycopy(data, ptr, temp, 0, S64K);
            padpHandler.transmitPacket(temp, srcSocket, destSocket);
            ptr+=S64K;
         } // end-while
         
         if (ptr <= data.length) {
            // Take care of the remaining data
            temp = new byte[data.length-ptr];
            System.arraycopy(data, ptr, temp, ptr, temp.length);
            padpHandler.transmitPacket(temp, srcSocket, destSocket);
         } /* endif */
      } /* endif */
	} catch(PADP_PacketTooBigException ex) {
		System.err.println("[CMP_DLP] Packet too big.");
		throw new NotConnectedException();
	}
} // end-method

// --------------------------------------------------------------------------

/** Retreives a DLP packet from the underlying protocol in the stack.
  * This method doesn't require a request to be sent.  It's intended for use with the
  * VFS File Write method in order to get the response after all the data has been written.
  * @return the DLP_Packet containing the response from the remote end.
  * @exception NotConnectedException thrown if the connection is lost during 
  * request/responce processing, or if this method was called prior to a connection 
  * being initialized via connect().
  * @exception DLPError if the request resulted in an error on the remote end, a DLPError is thrown.
  */

DLP_Packet getDLPPacket() throws NotConnectedException, DLPError {
	if(!connected) throw new NotConnectedException("Not connected.");

	GenericPacket genericpacket = padpHandler.readPacket();

	if(genericpacket == null) {
		System.out.println("[CMP]  > Received a null packet!");
		throw new DLPError(null);
	}

	if(genericpacket.data == null) {
		System.out.println("[CMP]  > Received a packet with null data!");
		throw new DLPError(null);
	}

	if((genericpacket.data[0] < 16) && (genericpacket.data[0] >= 0)) {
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

// ==========================================================================

} // end-class
