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
// $Id: VolumeReference.java,v 1.1 2004/08/11 05:21:52 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util.VFS;

import org.jSyncManager.API.Tools.UnsignedByte;

// ==========================================================================

/** A representation of a list of directory entries from a VFS volume.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2004/08/11 05:21:52 $.
  * @version $Revision: 1.1 $
  */

public class DirectoryEntryEnumeration {
   /** The directory entry iterator.            */
   private int iterator = 0;
   
   /** An array of directory entries.           */
   DirectoryEntry[] dirEntries = null;

// ==========================================================================

/** Constructs a new directory entry enumerator.
  * @param data the argument data from the VFS Directory Entry DLP function.
  */
public DirectoryEntryEnumeration(byte[] data) {
   int i=0;
   iterator = UnsignedByte.unsignedBytes2Int(data[i++], data[i++], data[i++], data[i++]);
   int numEntries = UnsignedByte.unsignedBytes2Int(data[i++], data[i++], data[i++], data[i++]);
   dirEntries = new DirectoryEntry[numEntries];

   for (int j=0;j<numEntries;j++) {
      dirEntries[j] = new DirectoryEntry(data, i);
      i = dirEntries[j].nextPtr();
   } // endfor
} // end-method

// ==========================================================================

/** Retrieves the enumerator for this object.
  * @return the enumerator for this object.
  */
public int getIterator() {
   return iterator;
} // end-method

// --------------------------------------------------------------------------

/** Retrieves the number of entries retrieved.
  * @return the number of entries retrieved.
  */
public int getNumEntries() {
   return dirEntries.length;
} // end-method

// --------------------------------------------------------------------------

/** Retrieves the directory entry at the specified index.
  * @param index the index to retrieve from.
  * @return the directory entry at the specified index.
  */
public DirectoryEntry getEntry(int index) {
   return dirEntries[index];
} // end-method

// ==========================================================================

} // end-class
