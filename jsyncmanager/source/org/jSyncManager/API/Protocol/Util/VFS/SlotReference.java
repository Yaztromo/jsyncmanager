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
// $Id: SlotReference.java,v 1.1 2004/08/11 05:21:52 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util.VFS;

import org.jSyncManager.API.Tools.UnsignedByte;

// ==========================================================================

/** A representation of a slot reference for use with devices with an expansion slot.
  * This class is used by nearly all expansion manager functions.
  * It provides a mechanism for identifying the slot being worked on.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2004/08/11 05:21:52 $.
  * @version $Revision: 1.1 $
  */

public class SlotReference {
   /** The slot reference handle itself.  */
   private char slotref = 0;

   /** A type to denote the wildcard media matching type ('wild').            */
   public static final int MEDIA_TYPE_WILDCARD = 'w' << 24 | 'i' << 16 | 'l' << 8 | 'd'; 
   
   /** A type to denote the Memory Stick media matching type ('mstk').        */
   public static final int MEDIA_TYPE_MEMORY_STICK = 'm' << 24 | 's' << 16 | 't' << 8 | 'k';

   /** A type to denote the Conpact Flash media matching type ('cfsh').       */
   public static final int MEDIA_TYPE_COMPACT_FLASH = 'c' << 24 | 'f' << 16 | 's' << 8 | 'h';

   /** A type to denote the Secure Digital (SD) media matching type ('sdig'). */
   public static final int MEDIA_TYPE_SECURE_DIGITAL = 's' << 24 | 'd' << 16 | 'i' << 8 | 'g';

   /** A type to denote the MultiMedia Card media matching type ('mmcd').     */
   public static final int MEDIA_TYPE_MULTIMEDIA_CARD = 'm' << 24 | 'm' << 16 | 't' << 8 | 'd';

   /** A type to denote the Smart Media media matching type ('smed').         */
   public static final int MEDIA_TYPE_SMART_MEDIA = 's' << 24 | 'm' << 16 | 'e' << 8 | 'd';

   /** A type to denote the RAM Disk media matching type ('ramd').            */
   public static final int MEDIA_TYPE_RAM_DISK = 'r' << 24 | 'a' << 16 | 'm' << 8 | 'd';

   /** A type to denote the POSE Emulator media matching type ('pose').       */
   public static final int MEDIA_TYPE_POSE_HOST = 'p' << 24 | 'o' << 16 | 's' << 8 | 'e';

   /** A type to denote the Plug and Play connector media matching type ('pnps').   */
   public static final int MEDIA_TYPE_PLUG_AND_PLAY = 'p' << 24 | 'n' << 16 | 'p' << 8 | 's';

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
