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
// $Id: slotreference.java,v 1.6 2004/08/05 15:50:13 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util.VFS;

import org.jSyncManager.API.Tools.UnsignedByte;

// ==========================================================================

/** A representation of a slot reference for use with devices with an expansion slot.
  * This class is used by nearly all expansion manager functions.
  * It provides a mechanism for identifying the slot being worked on.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2004/08/05 15:50:13 $.
  * @version $Revision: 1.6 $
  */

public class SlotReference {
   /** The slot reference handle itself.  */
   private char slotref = 0;

   /** A type to denote the wildcard media matching type ('wild').            */
   public static final int MEDIA_TYPE_WILDCARD = UnsignedByte.unsignedBytes2Int((byte)'w', (byte)'i', (byte)'l', (byte)'d'); 
   
   /** A type to denote the Memory Stick media matching type ('mstk').        */
   public static final int MEDIA_TYPE_MEMORY_STICK = UnsignedByte.unsignedBytes2Int((byte)'m', (byte)'s', (byte)'t', (byte)'k');

   /** A type to denote the Conpact Flash media matching type ('mstk').       */
   public static final int MEDIA_TYPE_COMPACT_FLASH = UnsignedByte.unsignedBytes2Int((byte)'c', (byte)'f', (byte)'s', (byte)'h');

   /** A type to denote the Secure Digital (SD) media matching type ('sdig'). */
   public static final int MEDIA_TYPE_SECURE_DIGITAL = UnsignedByte.unsignedBytes2Int((byte)'s', (byte)'d', (byte)'i', (byte)'g');

   /** A type to denote the MultiMedia Card media matching type ('mmcd').     */
   public static final int MEDIA_TYPE_MULTIMEDIA_CARD = UnsignedByte.unsignedBytes2Int((byte)'m', (byte)'m', (byte)'c', (byte)'d');

   /** A type to denote the Smart Media media matching type ('smed').         */
   public static final int MEDIA_TYPE_SMART_MEDIA = UnsignedByte.unsignedBytes2Int((byte)'s', (byte)'m', (byte)'e', (byte)'d');

   /** A type to denote the RAM Disk media matching type ('ramd').            */
   public static final int MEDIA_TYPE_RAM_DISK = UnsignedByte.unsignedBytes2Int((byte)'r', (byte)'a', (byte)'m', (byte)'d');

   /** A type to denote the POSE Emulator media matching type ('pose').       */
   public static final int MEDIA_TYPE_POSE_HOST = UnsignedByte.unsignedBytes2Int((byte)'p', (byte)'o', (byte)'s', (byte)'e');

   /** A type to denote the Plug and Play connector media matching type ('pnps').   */
   public static final int MEDIA_TYPE_PLUG_AND_PLAY = UnsignedByte.unsignedBytes2Int((byte)'p', (byte)'n', (byte)'p', (byte)'s');

// ==========================================================================

/** Constructs a new slot reference object.
  * @param i the slot reference number.
  */
public SlotReference(char i) {
   slotref=i;
} // end-constructor

// ==========================================================================

/** Retreives the integer representing this slot reference.
  * @return the integer representing this slot reference.
  */
public char getSlotReferenceAsChar() {
   return slotref;
} // end-method

// --------------------------------------------------------------------------

/** Puts the slot reference into an array of bytes.
  * @param buffer the byte array to write the slot reference to.
  * @param position the location to write to in the array.
  */
public void putToByteArray(byte[] buffer, int position) {
   UnsignedByte.copyCharToByteArray(slotref, buffer, position);
} // end-method

// --------------------------------------------------------------------------

/** Puts the slot reference into an array of bytes.
  * This method puts the slot reference into the specified array starting at index 0.
  * @param buffer the byte array to write the slot reference to.
  */
public void putToByteArray(byte[] buffer) {
   putToByteArray(buffer, 0);
} // end-method

// ==========================================================================

} // end-class
