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
// $Id: MountParameters.java,v 1.2 2004/08/05 15:52:45 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util.VFS;

import org.jSyncManager.API.Tools.UnsignedByte;

// ==========================================================================

/** VFS Volume Mount Parameters class.
  * This class represents the basic mount parameters for a VFS volume.
  * If you need a set of Mount Parameters for the VFS Volume Format method,
  * use the SlotMountParameters class instead.
  * @see SlotMountParameters
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2004/08/05 15:52:45 $.
  * @version $Revision: 1.2 $
  */

public class MountParameters {
   /** Holds the volume reference number.                               */
   protected char volumeReference;
   
   /** Holds the mount class to use.                                    */
   protected int mountClass;

   /** A mount class constant for slot driver libraries ("libs").       */
   public static int SLOT_DRIVER = 'l'<<24 | 'i'<<16 | 'b' << 8 | 's';
   
   /** A mount class constant for the simulator libraries ("????").     */
   public static int SIMULATOR_DRIVER = '?'<<24 | '?'<<16 | '?' << 8 | '?';
   
   /** A mount class constant for the POSE/emulator libraries ("pose"). */
   public static int EMULATOR_DRIVER = 'p'<<24 | 'o'<<16 | 's' << 8 | 'e';

   /** A volume reference constant for use when formatting a new (never formatted) volume.
     */
   public static char INVALID_VOLUME_REFERENCE = (char)0;

// ==========================================================================

/** Constructs a new mount parameters object from the specified array of bytes.
  * @param data an array of bytes containing basic mount parameters.
  */
protected MountParameters(byte[] data) {
   volumeReference = UnsignedByte.unsignedBytes2Char(data[0], data[1]);
   // Skip two unused bytes
   mountClass = UnsignedByte.unsignedBytes2Int(data[4], data[5], data[6], data[7]);
} // end-constructor

// --------------------------------------------------------------------------

/** Constructs a new mount parameters object from the specified mount information.
  * @param volRef the volume reference to be created.
  * @param mntCls the mount class value to use.
  */
protected MountParameters(char volRef, int mntCls) {
   volumeReference = volRef;
   mountClass = mntCls;
} // end-constructor

// ==========================================================================

/** Puts the mount parameters reference into an array of bytes.
  * @param buffer the byte array to write the mount parameters to.
  * @param position the location to write to in the array.
  */
public void putToByteArray(byte[] buffer, int position) {
   UnsignedByte.copyCharToByteArray(volumeReference, buffer, position);
   UnsignedByte.copyIntToByteArray(mountClass, buffer, position+4);
} // end-method

// --------------------------------------------------------------------------

/** Puts the file reference into an array of bytes.
  * This method puts the file reference into the specified array starting at index 0.
  * @param buffer the byte array to write the file reference to.
  */
public void putToByteArray(byte[] buffer) {
   putToByteArray(buffer, 0);
} // end-method

// --------------------------------------------------------------------------

/** Retrieves the length of this strructure when converted to bytes.
  * @return the length of this strructure when converted to bytes.
  */
public int getSize() {
   return 8;
} // end-method

// ==========================================================================

} // end-class
