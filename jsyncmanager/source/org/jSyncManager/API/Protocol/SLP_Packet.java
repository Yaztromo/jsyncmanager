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
// $Id: SLP_Packet.java,v 3.0001 2003/10/29 19:39:16 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol;

import org.jSyncManager.API.Tools.UnsignedByte;
import java.io.Serializable;

// ==========================================================================

/** SLP_Packet class.
  * This class provides the class representation of an SLP packet.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2003/10/29 19:39:16 $.
  * @version $Revision: 3.0001 $
  */
  
public class SLP_Packet implements Serializable {
   /** Denotes the initial transaction ID for the first packet.         */
   public static final byte FIRST_TRANSACTION_ID   = -1;

   /** Denotes that the packet type is System Packet.                   */
	public static final byte SYSTEM_PACKET = 0;

   /** Denotes that the packet type is CMP Packet.
     * NOTE:  After version 1 of the protocol stack, this packet type 
     * is no longer in use.  The jSyncManager doesn't handle receipt 
     * of this type of packet.  It is present here for the sae of completeness.
     */
	public static final byte CMP_PACKET = 1;

   /** Denotes that the packet type is a PAD Packet.                    */
	public static final byte PAD_PACKET = 2;

   /** Denotes that the packet type is a Test Packet.                   */
	public static final byte TEST_PACKET = 3;

   /** The SLP Packet Preamble.
     * The SLP Preamble is the three byte set that marks the beginning of
     * every SLP packet.
     */
	public static final byte PREAMBLE[] = {(byte)0xBE, (byte)0xEF, (byte)0xED};

   /** A field to hold the destination socket.                          */
	public byte destinationSocket;

   /** A field to hold the source socket.                               */
	public byte sourceSocket;

   /** A field to hold the packet type.                                 */
	public byte packetType;

   /** A field to hold the size of tha encapsulated data packet.        */
	public char bodySize;

   /** A field to hold the packet transaction ID number.                */
	public byte transactionID;

   /** A field to hold the packet header checksum.
     * The packet header has a checksum in it to help ensure that the 
     * header data was received correctly before attempting to read the
     * data portion of the packet.  This checksum includes the preamble,
     * the destination socket, source socket, packet type, body size,
     * and the transaction ID.
     */
	public byte checksum;

   /** A fiold to hold the encapsulated packet data.                    */
	public byte data[];

   /** A field to hold the packet CRC value.
     * The packet CRC value is calculated using every byte of data from the 
     * packet preamble up to, but not including, the CRC value itself.
     */
	public char CRC;

// ==========================================================================

/** Constructs a new SLP packet.
  */
public SLP_Packet() {
} // end-constructor

// ==========================================================================

/** Calculate the CRC value for this packet.
  */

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

/** Calculate the header checksum for this packet.
  */
byte calcHeaderChecksum() {
	int i = 0;
	for(int j = 0; j < 3; j++) i += UnsignedByte.intValue(PREAMBLE[j]);

	i += UnsignedByte.intValue(destinationSocket) + UnsignedByte.intValue(sourceSocket) + UnsignedByte.intValue(packetType) + UnsignedByte.intValue(transactionID);
	i += UnsignedByte.intValue((byte)(bodySize >> 8)) + UnsignedByte.intValue((byte)(bodySize & 0x00FF));
	return (byte)(i & 0x00FF);
} // end-method

// --------------------------------------------------------------------------

/** Tests to see if the CRC value is correct.
  * This method will check to see whether the calculated CRC value of this packet matches
  * the CRC value reported by the packet.
  * @see SLP_Packet#calcCRC
  * @return <b>true</b> if the packet is good (ie: CRCs match), <b>false</b> otherwise.
  */
boolean checkCRC() {
	return calcCRC() == CRC;
} // end-method

// --------------------------------------------------------------------------

/** Tests to see if the header checksum is valid.
  * This method will check to see if the calculated header checksum of this packet
  * matchs the reported header checksum contained within a received packet.
  * @see SLP_Packet#calcHeaderChecksum
  * @return <b>true</b> if the packet header is good (ie: checksums match), <b>false</b> otherwise.
  */
boolean checkHeaderChecksum() {
	return checksum == calcHeaderChecksum();
} // end-method

// --------------------------------------------------------------------------

/** Retreives the GenericPacket containing the data within this packet.
  * @return the GenericPacket containing the data within this packet.
  */
GenericPacket getGenericPacket() {
	return new GenericPacket(data, sourceSocket, destinationSocket, transactionID);
} // end-method

// --------------------------------------------------------------------------

/** Converts this packet to a byte array suitable for transmission.
  * @return a byte array representing this packet object.
  */
byte[] packet2Bytes(boolean flag) {
	int i = 0;

	if(flag) i = data.length + 12;
	else i = data.length + 10;
	
	byte pkt[] = new byte[i];
	int j=3;
	System.arraycopy(PREAMBLE, 0, pkt, 0, 3);

	pkt[j++] = destinationSocket;
	pkt[j++] = sourceSocket;
	pkt[j++] = packetType;
	pkt[j++] = (byte)(bodySize >> 8);
	pkt[j++] = (byte)(bodySize & 0xff);
	pkt[j++] = transactionID;
	pkt[j++] = checksum;
	System.arraycopy(data, 0, pkt, j, data.length);
	j+=data.length;

	if(flag) {
		pkt[j++] = (byte)(CRC >> 8);
		pkt[j++] = (byte)(CRC & 0x00FF);
	} /* endif */

	return pkt;
} // end-method

// --------------------------------------------------------------------------

/** Converts this packet to a human-readable segment of text.
  * @return a String representation of this packet, suitable for use as a trace/debug aid.
  */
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

   stringbuffer.append(UnsignedByte.toString(data, data.length));

	stringbuffer.append("\n");
	stringbuffer.append("SLP Packet - End:   ----------------------------\n\n");
	return stringbuffer.toString();
} // end-method

// ==========================================================================

} // end-class

