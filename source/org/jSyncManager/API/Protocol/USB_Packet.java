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
// $Id: USB_Packet.java,v 1.4 2003/04/13 22:48:08 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol;

import java.io.Serializable;
import org.jSyncManager.API.Tools.UnsignedByte;

// ==========================================================================

/** USB_Packet class.
  * This class holds a USB packet.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * @author Last modified by: $Author: yaztromo $ on $Date: 2003/04/13 22:48:08 $.
  * @version $Revision: 1.4 $
  */

public class USB_Packet implements Serializable {
   public byte packetType;
   public byte transactionID;
   public int packetSize;

	public static final byte DATA = 1;
	public static final byte ACK = 2;
	public static final byte NACK = 3;
	public static final byte TICKLE = 4;
	public static final byte ABORT = 8;

   public byte[] data;

	public boolean sent;

// ==========================================================================

private USB_Packet() {
   // Do nothing
} // end-constructor

// --------------------------------------------------------------------------

public USB_Packet(byte type, byte transID, byte[] data) {
   packetType=type;
   transactionID=transID;
   this.data=data;
   packetSize=data.length;
} // end-constructor

// ==========================================================================

public static USB_Packet bytes2Packet(byte pkt[]) {
	USB_Packet usb_packet = new USB_Packet();
	int i = 0;
	usb_packet.packetType = pkt[i++];
	usb_packet.transactionID = pkt[i++];
	usb_packet.packetSize = UnsignedByte.unsignedBytes2Int(pkt[i++], pkt[i++], pkt[i++], pkt[i++]);
	if(pkt.length-6 == 0) return usb_packet;
	byte data[] = new byte[pkt.length-6];
	System.arraycopy(pkt, 6, data, 0, pkt.length-6);

	usb_packet.data = data;
	return usb_packet;
} // end-static-method

// --------------------------------------------------------------------------

public static USB_Packet bytes2Packet(byte headerPkt[], byte dataPkt[]) {
	USB_Packet usb_packet = new USB_Packet();
	int i = 0;
	usb_packet.packetType = headerPkt[i++];
	usb_packet.transactionID = headerPkt[i++];
	usb_packet.packetSize = UnsignedByte.unsignedBytes2Int(headerPkt[i++], headerPkt[i++], headerPkt[i++], headerPkt[i++]);
	if(dataPkt==null || dataPkt.length == 0) return usb_packet;
	usb_packet.data = dataPkt;
	return usb_packet;
} // end-static-method

// --------------------------------------------------------------------------

public byte[] packet2Bytes() {
	byte pktdata[];

	if(data != null) pktdata = new byte[6 + data.length];
	else pktdata = new byte[6];

	pktdata[0] = packetType;
	pktdata[1] = transactionID;
	pktdata[2] = (byte)((packetSize & 0xFF000000) / 0x01000000);
	pktdata[3] = (byte)((packetSize & 0x00FF0000) / 0x00010000);
	pktdata[4] = (byte)((packetSize & 0x0000FF00) / 0x00000100);
	pktdata[5] = (byte)(packetSize & 0x000000FF);

	if(data != null) System.arraycopy(data, 0, pktdata, 6, data.length);
	return pktdata;
} // end-method

// ==========================================================================

} // end-class

