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
// $Id: SlotMountParameters.java,v 1.1 2004/08/05 15:50:13 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util.VFS;

import org.jSyncManager.API.Tools.UnsignedByte;

// ==========================================================================

/** VFS Slot Volume Mount Parameters class.
  * This class represents the mount parameters for a VFS Slot card volume.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2004/08/05 15:50:13 $.
  * @version $Revision: 1.1 $
  */

public class SlotMountParameters extends MountParameters {
   /** Holds the slot library reference number.                   */
   private char slotLibraryReferenceNumber;
   
   /** Holds the slot reference number to use.                    */
   private char slotReferenceNumber;

   /** A constant to force the device to lookup the correct slot library reference
     * number itself.
     */
   public static char FIND_SLOT_LIB_REFERENCE = (char)0;
   
// ==========================================================================

/** Constructs a new slot mount parameters object from the specified array of bytes.
  * @param data an array of bytes containing basic mount parameters.
  */
public SlotMountParameters(byte[] data) {
   super(data);
   slotLibraryReferenceNumber = UnsignedByte.unsignedBytes2Char(data[8], data[9]);
   slotReferenceNumber = UnsignedByte.unsignedBytes2Char(data[10], data[11]);
} // end-constructor

// --------------------------------------------------------------------------

/** Constructs a new slot mount parameters object from the specified mount information.
  * @param volRef the volume reference to be created.
  * @param mntCls the mount class value to use.
  * @param slotLibRef the slot library reference number to use.
  * @param slotRef the slot reference to run the command on.
  */
public SlotMountParameters(char volRef, int mntCls, char slotLibRef, char slotRef) {
   super(volRef, mntCls);
   slotLibraryReferenceNumber = slotLibRef;
   slotReferenceNumber = slotRef;
} // end-constructor

// ==========================================================================

/** Puts the slot mount parameters reference into an array of bytes.
  * @param buffer the byte array to write the mount parameters to.
  * @param position the location to write to in the array.
  */
public void putToByteArray(byte[] buffer, int position) {
   super.putToByteArray(buffer, position);
   UnsignedByte.copyCharToByteArray(slotLibraryReferenceNumber, buffer, position+8);
   UnsignedByte.copyCharToByteArray(slotReferenceNumber, buffer, position+10);
} // end-method

// --------------------------------------------------------------------------

/** Retrieves the length of this strructure when converted to bytes.
  * @return the length of this strructure when converted to bytes.
  */
public int getSize() {
   return 12;
} // end-method

// ==========================================================================

} // end-class
