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
// $Id: Argument.java,v 3.2 2004/08/10 23:27:10 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol;

import java.io.Serializable;
import org.jSyncManager.API.Tools.UnsignedByte;

// ==========================================================================

/** The USB Magic Packet format.
  * This class is used to represent the packets transferred at the beginning of a USB or TCP/IP
  * synchronization connection.  We don't really know what most of these fields are, but through reverse
  * engineering we have figured out what <I>some</I> of them mean, and have guessed at others.
  * We make no promises that the format of these packets as represented in this class is correct,
  * however we have tested it with the very limited data set we have, and it works.  There may be
  * other handheld devices which report a different data set -- if you encounter one, let us know
  * via e-mail to <A HREF="mailto:support@jsyncmanager.org">support@jsyncmanager.org</A>.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2004/08/20 08:11:47 $.
  * @version $Revision: 3.4 $
  */
class USBMagicPacket implements Serializable {
   /** A flag used to mark response packets.                */
   public static final byte RESPONSE_FLAG = (byte)0x80;
   
   /** A mask used to remove the response flag.             */
   public static final byte RESPONSE_FLAG_MASK = (byte)0x7F;

   /** A constant to denote the wakeup request ID.          */
   public static final byte WAKEUP_REQUEST_ID = (byte)0x10;

   /** A constant to denote the first request ID.           */
   public static final byte FIRST_REQUEST_ID = (byte)0x12;

   /** A constant to denote the second request ID.          */
   public static final byte SECOND_REQUEST_ID = (byte)0x13;

   /** The data for the wakeup packet.                      */
   public static final byte[] WAKEUP_REQUEST_PKT = {
      (byte)0x00,(byte)0x00,(byte)0x00,(byte)0x02, (byte)0x00,(byte)0x00,(byte)0x00,(byte)0x00 
   };

   /** The data for the first request packet.               */
   public static final byte[] FIRST_REQUEST_PKT = {   
      (byte)0xff,(byte)0xff,(byte)0xff,(byte)0xff, (byte)0x3c,(byte)0x00,(byte)0x3c,(byte)0x00,
      (byte)0x00,(byte)0x00,(byte)0x00,(byte)0x00, (byte)0x00,(byte)0x00,(byte)0x00,(byte)0x00,
      (byte)0xc0,(byte)0xa8,(byte)0xa5,(byte)0x1f, (byte)0x04,(byte)0x27,(byte)0x00,(byte)0x00,
      (byte)0x00,(byte)0x00,(byte)0x00,(byte)0x00, (byte)0x00,(byte)0x00,(byte)0x00,(byte)0x00,
      (byte)0x00,(byte)0x00,(byte)0x00,(byte)0x00  
   };
      
   /** The data for the first response packet.              */
   public static final byte[] FIRST_RESPONSE_PKT = {
      (byte)0xFF,(byte)0xFF,(byte)0xFF,(byte)0xFF, (byte)0x00,(byte)0x3C,(byte)0x00,(byte)0x3C,
      (byte)0x00,(byte)0x00,(byte)0x00,(byte)0x00, (byte)0x00,(byte)0x00,(byte)0x00,(byte)0x02, 
      (byte)0xC0,(byte)0xA8,(byte)0x01,(byte)0x5F, (byte)0x04,(byte)0x40,(byte)0x00,(byte)0x00, 
      (byte)0x00,(byte)0x00,(byte)0x00,(byte)0x00, (byte)0x00,(byte)0x00,(byte)0x00,(byte)0x00, 
      (byte)0x00,(byte)0x00,(byte)0x00,(byte)0x00
   };
   
   /** The data for the second request packet.              */
   public static final byte[] SECOND_REQUEST_PKT = {
      (byte)0xff,(byte)0xff,(byte)0xff,(byte)0xff, (byte)0x00,(byte)0x3c,(byte)0x00,(byte)0x3c,
      (byte)0x00,(byte)0x00,(byte)0x00,(byte)0x00, (byte)0x00,(byte)0x00,(byte)0x00,(byte)0x01,
      (byte)0x00,(byte)0x00,(byte)0x00,(byte)0x00, (byte)0x00,(byte)0x00,(byte)0x00,(byte)0x00,
      (byte)0x00,(byte)0x00,(byte)0x00,(byte)0x00, (byte)0x00,(byte)0x00,(byte)0x00,(byte)0x00
   };
   
   /** A field to store the request/response ID.                        */
   private byte packetID;

   /** A field to denote wether or not this packet contains any data.   */
   private boolean packetHasData;
   
   // 6 null bytes
   
   // The following fields only occur if packetHasData is true (set to 0x01 in the data block).
   
   // The four bytes 0x00 0x20 0x00 0x00
   
   // private char dataLength;
   
   /** The data attached to this packet.                                */
   private byte[] data;

// ==========================================================================

/** Creates a new USB Magic Packet instance from the supplied data.
  * @param id the identification number for this request/response packet.
  * @param isResponsePkt wether or not this is a response packet.
  * @param data the data to attach to this packet.
  */
USBMagicPacket(byte id, boolean isResponsePkt, byte[] data) {
   packetID = id;
   if (isResponsePkt) packetID|=RESPONSE_FLAG;
   packetHasData = (data!=null && data.length>0);
   this.data = data;
} // end-constructor

// --------------------------------------------------------------------------

/** Creates a new USB Magic Packet instance from the suppllied data.
  * @param pktData the packet to be parsed.
  */
USBMagicPacket(byte[] pktData) {
   int i=0;
   packetID = pktData[i++];
   packetHasData = (pktData[i++]==1);
   
   // Skip 6 null bytes
   i+=6;
   
   // If the packet has data, parse the rest
   if(packetHasData) {
      // Skip 4 bytes
      i+=4;
      int pktLength = (int)UnsignedByte.unsignedBytes2Char(pktData[i++], pktData[i++]);
      data = new byte[pktLength];
      System.arraycopy(pktData, i, data, 0, pktLength);
   } // end-if
} // end-constructor

// ==========================================================================

/** Tests wether or not this is a response packet.
  * @return <B>true</B> if this is a response packet, <B>false</B> otherwise.
  */
boolean isResponsePacket() {
   return ((packetID & RESPONSE_FLAG) == RESPONSE_FLAG);
} // end-method

// --------------------------------------------------------------------------

/** Retrieves the request ID from this packet.
  * @return the request ID from this packet.
  */
byte getRequestID() {
   return (byte)(packetID & RESPONSE_FLAG_MASK);
} // end-method

// --------------------------------------------------------------------------

/** Tests to see if this packet contains data or not.
  * @return <B>true</B> if this packet contains data, <B>false</B> otherwise.
  */
boolean hasData() {
   return packetHasData;
} // end-method

// --------------------------------------------------------------------------

/** Retrieves the size of the packets data block.
  * @return the size of the packets data block.
  */
int getDataSize() {
   if (data==null || !packetHasData) return 0;
   else return data.length;
} // end-method

// --------------------------------------------------------------------------

/** Retrieves the data block associated with this packet.
  * If no data block is associated with this packet, this method will return null.
  * @return the data block associated with this packet, or null if no data is associated.
  */
byte[] getData() {
   if(!packetHasData) return null;
   else return data;
} // end-method

// --------------------------------------------------------------------------

/** Converts this packet object to a byte array.
  * @return this packet object to a byte array.
  */
byte[] packet2bytes() {
   // Setup the array to contain the data
   byte[] ret = new byte[14+(packetHasData?data.length:0)];
   int i=0;
   
   ret[i++] = packetID;
   ret[i++] = (byte)(packetHasData?1:0);
   
   // Add 6 null bytes
   i = UnsignedByte.copyIntToByteArray(0, ret, i);
   i = UnsignedByte.copyCharToByteArray((char)0, ret, i);
   
   if(packetHasData) {
      // Add four unknown, fixed bytes
      i = UnsignedByte.copyIntToByteArray(0x00200000, ret, i);
   
      // Add in the packet length, if it has any data
      i = UnsignedByte.copyCharToByteArray((char)data.length, ret, i);
      
      // Add in the packet data
      System.arraycopy(data, 0, ret, i, data.length);
      //i+=data.length;
   } // end-if
   
   // Done!
   return ret;
} // end-method

// --------------------------------------------------------------------------

/** Converts this packet to a human-readable String.
  * @return this packet to a human-readable String.
  */
public String toString() {
   StringBuffer sb = new StringBuffer();
   
   sb.append("--------------------------------------------------------------------------\n");
   sb.append("USB Magic Packet:\n\n");
   sb.append("  Packet ID:    ").append(getRequestID()).append('\n');

   sb.append("  Response?     ");
   if (isResponsePacket()) sb.append("YES");
   else sb.append("NO");
   sb.append('\n');
   
   sb.append("  Has Data:     ");
   if (hasData()) sb.append("YES");
   else sb.append("NO");
   sb.append('\n');
   
   if(hasData()) {
      sb.append("  Data Size:    ").append(data.length).append('\n');
      sb.append("  Data:\n").append(UnsignedByte.toString(data));
   } // end-if
   
   return sb.toString();
} // end-method

// ==========================================================================

} // end-class
