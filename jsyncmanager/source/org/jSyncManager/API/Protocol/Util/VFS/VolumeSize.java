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
// $Id$
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util.VFS;

import org.jSyncManager.API.Tools.UnsignedByte;

// ==========================================================================

/** A class to hold a volumes size information.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2004/08/12 02:14:39 $.
  * @version $Revision: 1.1 $
  */
public class VolumeSize {
   /** A field to store the number of used bytes on the volume.      */
   private long usedBytes;
   
   /** A field to store the total number of bytes on the volume.     */
   private long totalBytes;

// ==========================================================================

/** Constructs a new Volume Size object from the specified argument data.
  * @param data the argument data to be parsed.
  */
public VolumeSize(byte[] data) {
   int i=0;
   usedBytes = UnsignedByte.unsignedBytes2Long4(data[i++], data[i++], data[i++], data[i++]);
   totalBytes = UnsignedByte.unsignedBytes2Long4(data[i++], data[i++], data[i++], data[i++]);
} // end-method

// ==========================================================================

/** Retrieves the total number of bytes available on the volume.
  * @return the total number of bytes available on the volume.
  */
public long getTotalSize() {
   return totalBytes;
} // end-method

// --------------------------------------------------------------------------

/** Retrieves the used number of bytes available on the volume.
  * @return the used number of bytes available on the volume.
  */
public long getUsedSize() {
   return usedBytes;
} // end-method

// --------------------------------------------------------------------------

/** Retrieves the free number of bytes available on the volume.
  * @return the free number of bytes available on the volume.
  */
public long getFreeSize() {
   return totalBytes - usedBytes;
} // end-method

// ==========================================================================

} // end-class
