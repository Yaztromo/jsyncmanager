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
// $Id: PADP_Packet.java,v 3.5 2004/10/12 20:37:30 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol;

import org.jSyncManager.API.Tools.UnsignedByte;
import java.io.Serializable;

// ==========================================================================

/** PADP_Packet class.
  * This class provides the class representation of a PADP packet.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2004/10/12 20:37:30 $.
  * @version $Revision: 3.5 $
  */

public class PADP_Packet implements Serializable {
   /** Denotes that this packets type is Data Packet.                      */
   public static final byte DATA = 1;

   /** Denotes that this packets type is an Acknowledgement Parket.        */
   public static final byte ACK = 2;

   /** Denotes that this packets type is a Negative Acknowledgement Packet.
     * Note that since PADP 1.0, this packet type is no longer used or supported.
     * NACKs are inherently problematic.  This field is included purely for
     * the sake of completeness.
     */
   public static final byte NACK = 3;

   /** Denotes that this packets type is a Tickle Packet.
     * Tickle packets are used to prevent the connection from timing out.
     * They are, in effect, a "keep alive" packet.
     */
   public static final byte TICKLE = 4;


   /** Denotes that this packets type is an Abort Packet.
     * Abort packets are used to terminate the PADP connection.
     */
   public static final byte ABORT = 8;

   /** This flag identifies this packet as the first fragment of a series.
     * PADP breaks large packets into smaller fragments (of at most 1KB in size).
     * This flag is used to denote that the received packet is the first in a series.
     */
   public static final byte FIRST_FRAGMENT = (byte)0x80;

   /** This flag identifies this packet as being the last fragment in a series.
     * Note that it is required for a packet that can fit within 
     * a single fragment to sport both the first and last fragment flags.
     * @see PADP_Packet#FIRST_FRAGMENT
     */
   public static final byte LAST_FRAGMENT = (byte)0x40;

   /** This flag denotes an error condition on the handheld signifying that it is out of memory.
     * It is forseeable that on a handheld where nearly all of the available memory is used
     * that it won't have sufficient RAM to perform packetizing operations.  If this is the case,
     * an out of memory error occurs.  Note that this flag isn't intended be set for packets 
     * going <u>to</u> the handheld.
     */
   public static final byte OUT_OF_MEMORY = (byte)0x20;

   /** A flag to denote that this packet is in long packet format.
     * If this flag is set, this packet is using a 4-byte packet size field instead of
     * the default two byte size.
     */
   public static final byte LONG_PACKET = (byte)0x10;

   /** A field to hold the packet type for this packet.                    */
   public byte packetType;

   /** A field to hold the flags for this packet.                          */
   public byte flags=0;

   /** A field to hold the size of this packet.                            */
   public int packetSize;

   /** A field to hold the data encapsulated within this packet.           */
   public byte data[];

   /** A field to hold the destination socket for this packet.
     * Note that this field isn't actually a part of the packet itself.
     * This data is transmitted as a part of the SLP packet.  However, it may be needed
     * at various levels of the protocol stack, and is thus included here as a way of propogating
     * it between protocols.
     */
   public byte destinationSocket;

   /** A field to hold the source socket for this packet.
     * Note that this field isn't actually a part of the packet itself.
     * This data is transmitted as a part of the SLP packet.  However, it may be needed
     * at various levels of the protocol stack, and is thus included here as a way of propogating
     * it between protocols.
     */
   public byte sourceSocket;

   /** A field to hold the transaction ID for this packet.
     * Note that this field isn't actually a part of the packet itself.
     * This data is transmitted as a part of the SLP packet.  However, it may be needed
     * at various levels of the protocol stack, and is thus included here as a way of propogating
     * it between protocols.
     */
   public byte transactionID;

   /** A field to denote wether or not this packet has been sent.
     * This field is set to <b>true</b> if this packet has been transmitted, <b>false</b> otherwise.
     */
   public boolean sent=false;

// ==========================================================================

/** Construct a new, empty PAD Packet instance.
  */
PADP_Packet() {
} // end-constructor

// --------------------------------------------------------------------------

/** Construct a new PAD Packet instance with the specified information.
  * @param type of type for this packet.
  * @param flags the flags associated with this packet.
  * @param data the data to be encapsulated within this packet.
  * @param destSocket the destination socket for this packet.
  * @param srcSocket the source socket for this packet.
  * @param transID the Transaction ID for this packet.
  */
PADP_Packet(byte type, byte flags, byte data[], byte destSocket, byte srcSocket, byte transID) {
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

/** Converts a packet byte array into an instance of PADP_Packet.
  * @param pkt a byte array containing a valid PAD packet.
  * @return an instance of PADP_Packet repsesenting this packet.
  */
static PADP_Packet bytes2Packet(byte pkt[]) {
   PADP_Packet padp_packet = new PADP_Packet();
   int i = 0;
   padp_packet.packetType = pkt[i++];
   padp_packet.flags = pkt[i++];
   
   if (padp_packet.hasFlag(LONG_PACKET)) padp_packet.packetSize = UnsignedByte.unsignedBytes2Int(pkt[i++], pkt[i++], pkt[i++], pkt[i++]);
   else padp_packet.packetSize = UnsignedByte.unsignedBytes2Char(pkt[i++], pkt[i++]);

   int headerSize;
   if (padp_packet.hasFlag(LONG_PACKET)) headerSize = 6;
   else headerSize = 4;

   if (pkt.length == headerSize) return padp_packet;
   
   byte data[] = new byte[pkt.length - headerSize];
   System.arraycopy(pkt, headerSize, data, 0, pkt.length-headerSize);

   padp_packet.data = data;
   return padp_packet;
} // end-method

// --------------------------------------------------------------------------

/** Converts this packet object into a byte array suitable for transmission.
  * @return  a byte array suitable for transmission.
  */
byte[] packet2Bytes() {
   byte pktdata[];

   int headerSize;
   if (hasFlag(LONG_PACKET)) headerSize = 6;
   else headerSize = 4;

   if(data != null) pktdata = new byte[headerSize + data.length];
   else pktdata = new byte[headerSize];

   pktdata[0] = packetType;
   pktdata[1] = flags;
   
   if (hasFlag(LONG_PACKET)) UnsignedByte.copyIntToByteArray(packetSize, pktdata, 2);
   else UnsignedByte.copyCharToByteArray((char)packetSize, pktdata, 2);

   if(data != null) System.arraycopy(data, 0, pktdata, headerSize, data.length);
   return pktdata;
} // end-method

// --------------------------------------------------------------------------

/** Tests wether ot not this packet has the specified flag set.
  * @param flag the flag to be tested.
  * @return <B>true</B> if this packet has the specified flag, <B>false</B> otherwise.
  */
boolean hasFlag(byte flag) {
   return ((flags & flag) == flag);
} // end-method

// --------------------------------------------------------------------------

/** Converts this packet to a human-readable segment of text.
  * @return a String representation of this packet, suitable for use as a trace/debug aid.
  */
public String toString() {
	StringBuffer stringbuffer = new StringBuffer("");
	stringbuffer.append("PADP Packet - Begin: ---------------------------\n");
	stringbuffer.append("  Transaction ID:     "+UnsignedByte.intValue(transactionID));
	stringbuffer.append("\n  Destination Socket: "+destinationSocket);
	stringbuffer.append("\n  Source Socket:      "+sourceSocket);

	stringbuffer.append("\n  Flags:              ("+UnsignedByte.intValue(flags)+") ");   
   if (hasFlag(FIRST_FRAGMENT)) stringbuffer.append("FIRST_FRAGMENT ");
   if (hasFlag(LAST_FRAGMENT)) stringbuffer.append("LAST_FRAGMENT ");
   if (hasFlag(OUT_OF_MEMORY)) stringbuffer.append("OUT_OF_MEMORY ");   
   if (hasFlag(LONG_PACKET)) stringbuffer.append("LONG_PACKET");
   
	stringbuffer.append("\n  Packet Type:        ");
	switch (packetType) {
		case DATA:     stringbuffer.append("Data Packet");
							break;
		case ACK:      stringbuffer.append("Acknowledgement Packet");
							break;
		case NACK:     stringbuffer.append("Negative Acknowledgement Packet (deprecated!)");
							break;
		case TICKLE:	stringbuffer.append("Tickle Packet");
							break;
		case ABORT:    stringbuffer.append("Abort Packet");
							break;
		default:			stringbuffer.append("Error -- unknown packet type "+packetType);
	} // end-switch
	stringbuffer.append("\n  Body Size:          "+(int)packetSize).append("\n\n");

   if (data==null || data.length == 0) stringbuffer.append("Data is NULL!");
   else stringbuffer.append(UnsignedByte.toString(data, data.length));

	stringbuffer.append("\n");
	stringbuffer.append("PADP Packet - End:   ---------------------------\n\n");
	return stringbuffer.toString();
} // end-method

// ==========================================================================

} // end-class
