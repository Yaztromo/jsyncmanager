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
// $Id: CMP_Packet.java,v 1.4 2003/04/13 22:48:08 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol;

import java.io.Serializable;
import org.jSyncManager.API.Tools.UnsignedByte;

// ==========================================================================

/** CMP_Packet class.
  * This class provides the class representation of a CMP packet.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2003/04/13 22:48:08 $.
  * @version $Revision: 1.4 $
  */

public class CMP_Packet implements Serializable {
	public static final byte CHANGE_BAUD_RATE = -128;
	public static final byte ONE_MINUTE_TIMEOUT = 64;
	public static final byte TWO_MINUTE_TIMEOUT = 32;
	public static final byte CMP_WAKEUP = 1;
	public static final byte CMP_INIT = 2;
	public static final byte CMP_ABORT = 3;
	public static final byte CMP_EXTENDED = 4;
	public static final byte WAKEUP_TID = -1;
	public static final byte VERSION_MISMATCH = -128;
	public static final int DEFAULT_SPEED = 9600;
	public byte packetType;
	public byte flags;
	public byte majorVersion;
	public byte minorVersion;
	public int baudRate=9600;

// ==========================================================================

CMP_Packet() {
} // end-constructor

// --------------------------------------------------------------------------

CMP_Packet(byte pktType, byte flgs, byte majorVer, byte minorVer, int baud) {
	packetType = pktType;
	flags = flgs;
	majorVersion = majorVer;
	minorVersion = minorVer;
	baudRate = baud;
} // end-constructor

// ==========================================================================

static CMP_Packet bytes2Packet(byte pkt[]) {
	CMP_Packet cmpPkt = new CMP_Packet();
	cmpPkt.packetType = pkt[0];
	cmpPkt.flags = pkt[1];
	cmpPkt.majorVersion = pkt[2];
	cmpPkt.minorVersion = pkt[3];
	cmpPkt.baudRate = UnsignedByte.unsignedBytes2Int(pkt[6], pkt[7], pkt[8], pkt[9]);
	return cmpPkt;
} // end-static-method

// --------------------------------------------------------------------------

byte[] packet2Bytes() {
	byte data[] = new byte[10];
	data[0] = packetType;
	data[1] = flags;
	data[2] = majorVersion;
	data[3] = minorVersion;
	data[4] = 0;
	data[5] = 0;
	data[6] = (byte)((baudRate & 0xff000000) / 0x1000000);
	data[7] = (byte)((baudRate & 0xff0000) / 0x10000);
	data[8] = (byte)((baudRate & 0xff00) / 256);
	data[9] = (byte)(baudRate & 0xff);
	return data;
} // end-method

// ==========================================================================

} // end-class

