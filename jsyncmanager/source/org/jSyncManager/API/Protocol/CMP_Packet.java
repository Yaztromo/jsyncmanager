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
// $Id: CMP_Packet.java,v 3.4 2004/07/14 04:31:14 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol;

import java.io.Serializable;
import org.jSyncManager.API.Tools.UnsignedByte;

// ==========================================================================

/** CMP_Packet class.
  * This class provides the class representation of a CMP packet.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2004/07/14 04:31:14 $.
  * @version $Revision: 3.4 $
  */

public class CMP_Packet implements Serializable {

   /** A flag to denote a change of baud rate is requested.
     * All serial dock based HotSyncs start off at 9600bps.  This flag is
     * passed to signal that a change of baud rate is requested to a different speed.
     * @see CMP_Packet#baudRate
     */
	public static final byte CHANGE_BAUD_RATE = (byte)0x80;

   /** A flag to tell the handheld that it should use a one-minute timeout before assuming
     * that communications have been lost.
     */
	public static final byte ONE_MINUTE_TIMEOUT = (byte)0x40;

   /** A flag to tell the handheld that it should use a two-minute timeout before assuming
     * that communications have been lost.
     */
	public static final byte TWO_MINUTE_TIMEOUT = (byte)0x20;
   
   /** A flag to tell the desktop/handheld that we support long packet format.
     */
   public static final byte LONG_PACKET_SUPPORT = (byte)0x10;
   

   /** The CMP packet type value for a wakeup packet.                */
	public static final byte CMP_WAKEUP = 1;

   /** The CMP packet type value for a initialization packet.        */
	public static final byte CMP_INIT = 2;

   /** The CMP packet type value for an abort packet.                */
	public static final byte CMP_ABORT = 3;

   /** The CMP packet type value for a extended CMP packet.          */
	public static final byte CMP_EXTENDED = 4;

   /** The transactiod ID used for the CMP Wakeup packet.            */
	public static final byte WAKEUP_TID = -1;

   /** An error flag denoting a version mismatch in the 
     * protocol stacks on either end of the synchronization.         */
	public static final byte VERSION_MISMATCH = (byte)0x80;

   /** The default speed to use for serial synchronization.  The default is 9600bps.   */
	public static final int DEFAULT_SPEED = 9600;

   /** A field to contain the packet type value.
     * @see CMP_Packet#CMP_WAKEUP
     * @see CMP_Packet#CMP_INIT
     * @see CMP_Packet#CMP_ABORT
     * @see CMP_Packet#CMP_EXTENDED
     */
	public byte packetType;

   /** A field to contain the packet flags.
     * @see CMP_Packet#CHANGE_BAUD_RATE
     * @see CMP_Packet#ONE_MINUTE_TIMEOUT
     * @see CMP_Packet#TWO_MINUTE_TIMEOUT
     * @see CMP_Packet#LONG_PACKET_SUPPORT
     */     
	public byte flags;

   /** The major revision of the CMP protocol in use.          */
	public byte majorVersion;

   /** The minor revision of the CMP protocol in use.          */
	public byte minorVersion;

   /** The baud rate to use for serial communication.
     * The default is 9600bps.
     */
	public int baudRate=DEFAULT_SPEED;

// ==========================================================================

/** Constructs a new CMP_Packet using the default settings.
  */
CMP_Packet() {
} // end-constructor

// --------------------------------------------------------------------------

/** Constructs a new CMP_Packet with the specified packet type, flags, major version,
  * minor version, and serial baud rate.
  * @param pktType the CMP packets type.
  * @param flgs the flags to attach to this packet.
  * @param majorVer the major protocol version.
  * @param minorVer the minor protocol version.
  * @param baud the serial rate to use for serial synchronization.
  */
CMP_Packet(byte pktType, byte flgs, byte majorVer, byte minorVer, int baud) {
	packetType = pktType;
	flags = flgs;
	majorVersion = majorVer;
	minorVersion = minorVer;
	baudRate = baud;
} // end-constructor

// ==========================================================================

/** Convert an array of bytes containing a valid CMP packet into an instance of CMP_Packet.
  * @param pkt the byte array containing a CMP packet to convert.
  * @return the CMP_Packet object containing the data from the byte array.
  */
static CMP_Packet bytes2Packet(byte pkt[]) throws CMPWrongPacketTypeException {
   if (pkt[0]==CMP_EXTENDED) throw new CMPWrongPacketTypeException();
	CMP_Packet cmpPkt = new CMP_Packet();
	cmpPkt.packetType = pkt[0];
	cmpPkt.flags = pkt[1];
	cmpPkt.majorVersion = pkt[2];
	cmpPkt.minorVersion = pkt[3];
	cmpPkt.baudRate = UnsignedByte.unsignedBytes2Int(pkt[6], pkt[7], pkt[8], pkt[9]);
	return cmpPkt;
} // end-static-method

// --------------------------------------------------------------------------

/** Converts this packet to a byte array, suitable for transmission.
  * @return an array of bytes containing the byte representation of this packet object.
  */

byte[] packet2Bytes() {
	byte data[] = new byte[10];
	data[0] = packetType;
	data[1] = flags;
	data[2] = majorVersion;
	data[3] = minorVersion;
	data[4] = 0;
	data[5] = 0;
	data[6] = (byte)((baudRate & 0xff000000) >> 24);
	data[7] = (byte)((baudRate & 0xff0000) >> 16);
	data[8] = (byte)((baudRate & 0xff00) >> 8);
	data[9] = (byte)(baudRate & 0xff);
	return data;
} // end-method

// --------------------------------------------------------------------------

/** Tests to see if the packet flags contain the specified flag.
  * @param flag the flag to test.
  * @return <B>true</B> if this flag is present in this packet, <B>false</B> otherwise.
  */

public boolean testFlag(byte flag) {
   return (byte)(flags & flag) == flag;
} // end-method

// ==========================================================================

} // end-class

