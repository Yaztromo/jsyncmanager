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

package jSyncManager.Protocol;

import java.io.Serializable;
import jSyncManager.Tools.UnsignedByte;

/** CMP_Packet class.
  * This class provides the class representation of a CMP packet.
  * @author Brad BARCLAY &lt;bbarclay@acm.org&gt;
  * @author Lost modified by: $Author$ on $Date$.
  * @version $Revision$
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
CMP_Packet() {
}
CMP_Packet(byte pktType, byte flgs, byte majorVer, byte minorVer, int baud) {
	packetType = pktType;
	flags = flgs;
	majorVersion = majorVer;
	minorVersion = minorVer;
	baudRate = baud;
}
static CMP_Packet bytes2Packet(byte pkt[]) {
	CMP_Packet cmpPkt = new CMP_Packet();
	cmpPkt.packetType = pkt[0];
	cmpPkt.flags = pkt[1];
	cmpPkt.majorVersion = pkt[2];
	cmpPkt.minorVersion = pkt[3];
	cmpPkt.baudRate = UnsignedByte.unsignedBytes2Int(pkt[6], pkt[7], pkt[8], pkt[9]);
	return cmpPkt;
}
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
}
}
