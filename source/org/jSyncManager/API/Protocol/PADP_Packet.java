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
// $Id: PADP_Packet.java,v 1.4 2003/04/13 22:48:08 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol;

import org.jSyncManager.API.Tools.UnsignedByte;
import java.io.Serializable;

// ==========================================================================

/** PADP_Packet class.
  * This class provides the class representation of a PADP packet.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2003/04/13 22:48:08 $.
  * @version $Revision: 1.4 $
  */

public class PADP_Packet implements Serializable {
	public static final byte DATA = 1;
	public static final byte ACK = 2;
	public static final byte NACK = 3;
	public static final byte TICKLE = 4;
	public static final byte ABORT = 8;
	public static final byte FIRST_FRAGMENT = -128;
	public static final byte LAST_FRAGMENT = 64;
	public static final byte OUT_OF_MEMORY = 32;
	public byte packetType;
	public byte flags;
	public char packetSize;
	public byte data[];
	public byte destinationSocket;
	public byte sourceSocket;
	public byte transactionID;
	public boolean sent;

// ==========================================================================

PADP_Packet() {
	flags = 0;
	sent = false;
} // end-constructor

// --------------------------------------------------------------------------

PADP_Packet(byte type, byte flags, byte data[], byte destSocket, byte srcSocket, byte transID) {
	flags = 0;
	sent = false;
	packetType = type;
	this.flags = flags;
	this.data = data;

	if(data != null) packetSize = (char)data.length;
	else packetSize = 0;
	
	destinationSocket = destSocket;
	sourceSocket = srcSocket;
	transactionID = transID;
} // end-constructor

// ==========================================================================

static PADP_Packet bytes2Packet(byte pkt[]) {
	PADP_Packet padp_packet = new PADP_Packet();
	int i = 0;
	padp_packet.packetType = pkt[i++];
	padp_packet.flags = pkt[i++];
	padp_packet.packetSize = UnsignedByte.unsignedBytes2Char(pkt[i++], pkt[i++]);
	if(pkt.length - 4 == 0) return padp_packet;
	byte data[] = new byte[pkt.length - 4];
	//for(int j = 4; j < pkt.length; j++) data[j - 4] = pkt[j];
	System.arraycopy(pkt, 4, data, 0, pkt.length-4);

	padp_packet.data = data;
	return padp_packet;
} // end-method

// --------------------------------------------------------------------------

byte[] packet2Bytes() {
	byte pktdata[];

	if(data != null) pktdata = new byte[4 + data.length];
	else pktdata = new byte[4];

	pktdata[0] = packetType;
	pktdata[1] = flags;
	pktdata[2] = (byte)(packetSize / 256);
	pktdata[3] = (byte)(packetSize & 0xff);

	if(data != null) {
		//for(int i = 4; i < data.length + 4; i++) pktdata[i] = data[i - 4];
		System.arraycopy(data, 0, pktdata, 4, data.length);
	}
	return pktdata;
} // end-method

// ==========================================================================

} // end-class

