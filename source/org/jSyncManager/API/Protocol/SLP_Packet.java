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
// $Id: SLP_Packet.java,v 1.4 2003/04/13 22:48:08 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol;

import org.jSyncManager.API.Tools.UnsignedByte;
import java.io.Serializable;

// ==========================================================================

/** SLP_Packet class.
  * This class provides the class representation of an SLP packet.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2003/04/13 22:48:08 $.
  * @version $Revision: 1.4 $
  */
  
public class SLP_Packet implements Serializable {
	public static final byte SYSTEM_PACKET = 0;
	public static final byte CMP_PACKET = 1;
	public static final byte PAD_PACKET = 2;
	public static final byte TEST_PACKET = 3;
	public static final byte PREAMBLE[] = {(byte)0xBE, (byte)0xEF, (byte)0xED};
	public byte destinationSocket;
	public byte sourceSocket;
	public byte packetType;
	public char bodySize;
	public byte transactionID;
	public byte checksum;
	public byte data[];
	public char CRC;

// ==========================================================================

public SLP_Packet() {
} // end-constructor

// ==========================================================================

char calcCRC() {
	byte abyte0[] = packet2Bytes(false);
	int i = 0;
	int k = abyte0.length;
	int l = 0;

	while(--k >= 0)  {
		i ^= abyte0[l++] << 8;
		for(int j = 0; j < 8; j++) {
			if((i & 0x8000) != 0) i = i << 1 ^ 0x1021;
			else i <<= 1;
		}
	}
	return (char)(i & 0xffff);
} // end-method

// --------------------------------------------------------------------------

byte calcHeaderChecksum() {
	int i = 0;
	for(int j = 0; j < 3; j++) i += UnsignedByte.intValue(PREAMBLE[j]);

	i += UnsignedByte.intValue(destinationSocket) + UnsignedByte.intValue(sourceSocket) + UnsignedByte.intValue(packetType) + UnsignedByte.intValue(transactionID);
	i += UnsignedByte.intValue((byte)(bodySize / 256)) + UnsignedByte.intValue((byte)(bodySize % 256));
	return (byte)(i % 256);
} // end-method

// --------------------------------------------------------------------------

boolean checkCRC() {
	return calcCRC() == CRC;
} // end-method

// --------------------------------------------------------------------------

boolean checkHeaderChecksum() {
	return checksum == calcHeaderChecksum();
} // end-method

// --------------------------------------------------------------------------

GenericPacket getGenericPacket() {
	return new GenericPacket(data, sourceSocket, destinationSocket, transactionID);
} // end-method

// --------------------------------------------------------------------------

byte[] packet2Bytes(boolean flag) {
	int i = 0;

	if(flag) i = data.length + 12;
	else i = data.length + 10;
	
	byte pkt[] = new byte[i];
	int j;
	for(j = 0; j < 3; j++) pkt[j] = PREAMBLE[j];
	//System.arraycopy(PREAMBLE, 0, pkt, 0, 3);

	pkt[j++] = destinationSocket;
	pkt[j++] = sourceSocket;
	pkt[j++] = packetType;
	pkt[j++] = (byte)(bodySize / 256);
	pkt[j++] = (byte)(bodySize & 0xff);
	pkt[j++] = transactionID;
	pkt[j++] = checksum;
	//for(int k = 0; k < data.length; k++) pkt[j++] = data[k];
	System.arraycopy(data, 0, pkt, j, data.length);
	j+=data.length;

	if(flag) {
		pkt[j++] = (byte)(CRC / 256);
		pkt[j++] = (byte)(CRC % 256);
	}

	return pkt;
} // end-method

// --------------------------------------------------------------------------

public String toString() {
	StringBuffer stringbuffer = new StringBuffer("");
	stringbuffer.append("SLP Packet - Begin: ----------------------------\n");
	stringbuffer.append("  SLP-PREAMBLE\n");
	stringbuffer.append("  Destination Socket: "+destinationSocket);
	stringbuffer.append("\n  Source Socket:      "+sourceSocket);
	stringbuffer.append("\n  Packet Type:        ");
	switch (packetType) {
		case SYSTEM_PACKET: stringbuffer.append("System Packet");
							break;
		case CMP_PACKET:	stringbuffer.append("CMP Packet (Depricated!!!)");
							break;
		case PAD_PACKET:	stringbuffer.append("PAD Packet");
							break;
		case TEST_PACKET:	stringbuffer.append("Test Packet");
							break;
		default:			stringbuffer.append("Error -- unknown packet type "+packetType);
	}
	stringbuffer.append("\n  Body Size:          "+(int)bodySize);
	stringbuffer.append("\n  Transaction ID:     "+UnsignedByte.intValue(transactionID));
	stringbuffer.append("\n  Checksum:           "+UnsignedByte.intValue(checksum));
	stringbuffer.append("\n  CRC Value:          "+(int)CRC);
	stringbuffer.append("\n  Data: \n    ");


	for(int i = 1; i <= data.length; i++) {
		stringbuffer.append(UnsignedByte.toString(data[i-1]) + "  ");
		if(i%8==0) stringbuffer.append("\n    ");
	}
	stringbuffer.append("\n");
	stringbuffer.append("SLP Packet - End:   ----------------------------\n\n");
	return stringbuffer.toString();
} // end-method

// ==========================================================================

} // end-class

