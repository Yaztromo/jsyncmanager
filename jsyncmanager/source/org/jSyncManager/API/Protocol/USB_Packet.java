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
// $Id: USB_Packet.java,v 3.5 2004/08/22 23:34:00 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol;

import java.io.Serializable;
import org.jSyncManager.API.Tools.UnsignedByte;

// ==========================================================================

/** USB_Packet class.
  * This class holds a USB packet.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * @author Last modified by: $Author: yaztromo $ on $Date: 2004/08/22 23:34:00 $.
  * @version $Revision: 3.5 $
  */

public class USB_Packet implements Serializable {

   /** The packet type of the USB packet.       
     * @see USB_Packet#DATA
     * @see USB_Packet#ACK
     * @see USB_Packet#NACK
     * @see USB_Packet#TICKLE
     * @see USB_Packet#ABORT
     */
   public byte packetType;

   /** This packets transaction ID.                                     */
   public byte transactionID;

   /** The size of this packet, in bytes.                               */
   public int packetSize;

   /** A value to denote that this packet is a data packet.             */
	public static final byte DATA = 1;

   /** A value to denote that this packet is an ACKnowledgement packet. */
	public static final byte ACK = 2;

   /** A value to denote that this packet is a Negative ACKnowledgement packet.
     * Note that this type should not be used, as NACKs are unreliable,
     * and are not used by any handheld devices.  It is provided here merely for the
     * sake of completeness.
     */
	public static final byte NACK = 3;

   /** A value to denote that this packet is a tickle packet.
     * Tickle packets are used to keep the synchronization connection alive during
     * lengthy periods of processing.  When received, the inter-packet timer is reset
     * and the tickle packet is discarded.
     */
	public static final byte TICKLE = 4;

   /** A value to denote that this packet is an abort packet.
     * Abort packets are used to terminate the synchronization operation.
     */
	public static final byte ABORT = 8;

   /** A byte array to hold this packets data portion.                              */
   public byte[] data;

   /** A flag to denote wether or not this packet has been sent to the remote end.  */
	public boolean sent;

// ==========================================================================

/** Create a new, empty USB_Packet instance.
  * This method is only intended to be called from within this class 
  * by the bytes2Packet method.
  */
private USB_Packet() {
   // Do nothing
} // end-constructor

// --------------------------------------------------------------------------

/** Create a new USB_Packet instance with the specified packet type, transaction ID, and data.
  * @param type the packet type.
  * @param transID the transaction ID for this packet.
  * @param data the data to be encapsulated within this packet.
  */
public USB_Packet(byte type, byte transID, byte[] data) {
   packetType=type;
   transactionID=transID;
   this.data=data;
   packetSize=data.length;
} // end-constructor

// ==========================================================================

/** Convert an array of bytes representing a USB packet to a USB_Packet instance.
  * @param pkt an array of bytes representing a USB packet.
  * @return a USB_Packet representing the packet passed.
  */
public static USB_Packet bytes2Packet(byte pkt[]) {
	USB_Packet usb_packet = new USB_Packet();
	int i = 0;
	usb_packet.packetType = pkt[i++];
	usb_packet.transactionID = pkt[i++];
	usb_packet.packetSize = UnsignedByte.unsignedBytes2Int(pkt[i++], pkt[i++], pkt[i++], pkt[i++]);
	if(pkt.length == 6) return usb_packet;
	byte data[] = new byte[pkt.length-6];
	System.arraycopy(pkt, 6, data, 0, pkt.length-6);

	usb_packet.data = data;
	return usb_packet;
} // end-static-method

// --------------------------------------------------------------------------

/** Convert two arrays of bytes representing a USB packet header 
  * and data to a USB_Packet instance.
  * @param headerPkt the byte array containing the packet header.
  * @param dataPkt the data that is encapsulated inside this packet.
  * @return a USB_Packet representing the packet passed.
  */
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

/** Converts this USB_Packet instance into a byte array suitable 
  * for transmission to a handheld device.
  * @return an array of bytes containing this packet instances data.
  */
public byte[] packet2Bytes() {
	byte pktdata[];

	if(data != null) pktdata = new byte[6 + data.length];
	else pktdata = new byte[6];

	pktdata[0] = packetType;
	pktdata[1] = transactionID;
   UnsignedByte.copyIntToByteArray(packetSize, pktdata, 2);

	if(data != null) System.arraycopy(data, 0, pktdata, 6, data.length);
	return pktdata;
} // end-method

// --------------------------------------------------------------------------

/** Converts this object to a human-readable String.
  * @return this object to a human-readable String.
  */
public String toString() {
   StringBuffer sb = new StringBuffer();
	sb.append("USB Packet - Begin: ----------------------------\n");
   
   sb.append("  Packet Type:             ");
   switch (packetType) {
      case DATA:     sb.append("DATA\n");
                     break;
      case ACK:      sb.append("ACK\n");
                     break;
      case NACK:     sb.append("NACK\n");
                     break;
      case TICKLE:   sb.append("TICKLE\n");
                     break;
      case ABORT:    sb.append("ABORT\n");
                     break;
      default:       sb.append("Unknown packet type!\n");
   } // end-switch
   
   sb.append("  Transaction ID:          ");
   sb.append(transactionID);
   sb.append("\n");
   
   sb.append("  Packet Size:             ");
   sb.append(packetSize);
   sb.append("\n");

  sb.append("  Packet Data:\n");
  sb.append(UnsignedByte.toString(data));

	sb.append("USB Packet - End: ------------------------------\n\n");
  
   return sb.toString();
} // end-method

// ==========================================================================

} // end-class

