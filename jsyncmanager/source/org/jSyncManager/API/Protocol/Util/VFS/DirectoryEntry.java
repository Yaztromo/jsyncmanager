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

/** A representation of a single directory entry from a VFS volume.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2004/08/11 05:21:52 $.
  * @version $Revision: 1.1 $
  */
public class DirectoryEntry {
   /** The entries file attributes.                            */
   private int attributes = 0;
   
   /** The name of the file this entry represents.             */
   private String fileName;
   
   /** The index of the next byte in the input buffer.         */
   private int nextPtr;

// ==========================================================================

/** Constructs a new Directory Entry object.
  * @param buffer the buffer to retrieve the data from.
  * @param index the index to start reading the information from.
  */
public DirectoryEntry(byte[] buffer, int index) {
   int i = index, j;
   attributes = UnsignedByte.unsignedBytes2Int(buffer[i++], buffer[i++], buffer[i++], buffer[i++]);
   j = i;
   while(buffer[j++]!=0);
   byte[] temp = new byte[j-i];
   System.arraycopy(buffer, i, temp, 0, temp.length);
   fileName = new String(temp);
   nextPtr = j + ((temp.length % 2 == 0)?2:1);
} // end-constructor

// ==========================================================================

/** Retrieves the files attributes.
  * @return the files attributes.
  */
public int getAttributes() {
   return attributes;
} // end-method

// --------------------------------------------------------------------------

/** Retrieves the files name.
  * @return the files name.
  */
public String getFilename() {
   return fileName;
} // end-method

// --------------------------------------------------------------------------

/** Retrieves the next pointer in the buffer.
  * @return the next pointer in the buffer.
  */
int nextPtr() {
   return nextPtr;
} // end-method

// ==========================================================================

} // end-method
