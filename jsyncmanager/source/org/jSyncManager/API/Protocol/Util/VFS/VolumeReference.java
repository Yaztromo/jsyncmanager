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

/** A representation of a volume reference for use with devices with an expansion slot.
  * This class is used by nearly all expansion manager functions.
  * It provides a mechanism for identifying the slot being worked on.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2004/08/05 15:50:13 $.
  * @version $Revision: 1.6 $
  */

public class VolumeReference {
   /** The volume reference handle itself.  */
   private char volref = 0;

   /** A flag to denote that the volume is slot-based.                        */
   public static final int VFS_VOLUME_SLOT_BASED = 0x00000001;

   /** A flag to denote that the volume is read-only.                         */
   public static final int VFS_VOLUME_READ_ONLY = 0x00000002;
   
   /** A flag to denote that the volume is hidden.                            */
   public static final int VFS_VOLUME_HIDDEN = 0x00000004;

// ==========================================================================

/** Constructs a new volume reference object.
  * @param i the volume reference number.
  */
public VolumeReference(char i) {
   volref=i;
} // end-constructor

// ==========================================================================

/** Retreives the integer representing this volume reference.
  * @return the integer representing this volume reference.
  */
public char getVolumeReferenceAsChar() {
   return volref;
} // end-method

// --------------------------------------------------------------------------

/** Puts the volume reference into an array of bytes.
  * @param buffer the byte array to write the volume reference to.
  * @param position the location to write to in the array.
  */
public void putToByteArray(byte[] buffer, int position) {
   UnsignedByte.copyCharToByteArray(volref, buffer, position);
} // end-method

// --------------------------------------------------------------------------

/** Puts the volume reference into an array of bytes.
  * This method puts the volume reference into the specified array starting at index 0.
  * @param buffer the byte array to write the volume reference to.
  */
public void putToByteArray(byte[] buffer) {
   putToByteArray(buffer, 0);
} // end-method

// ==========================================================================

} // end-class
