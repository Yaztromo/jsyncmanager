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
// $Id: FileReference.java,v 1.3 2004/07/20 01:22:49 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util.VFS;

// ==========================================================================

/** A representation of a file reference for use with VFS on a device.
  * This class is used by nearly all VFS functions that do any sort of file I/O.
  * It provides a mechanism for identifying the file being worked on.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2004/07/20 01:22:49 $.
  * @version $Revision: 1.3 $
  */

public class FileReference {
   /** The file reference handle itself.  */
   private int fileref = 0;

   /** A flag to denote that the file should be opened in Exclusive mode.     */
   public static final char OPEN_EXCLUSIVE_MODE_FLAG = 0x0001;

   /** A flag to denote that the file should be opened for Read access.       */
   public static final char OPEN_READ_MODE_FLAG = 0x0002;

   /** A flag to denote that the file should be opened for Write access.      */
   public static final char OPEN_WRITE_MODE_FLAG = 0x0004 | OPEN_EXCLUSIVE_MODE_FLAG;

   /** A flag to denote that the file should be opened for Read/Write access. */
   public static final char OPEN_READ_WRITE_MODE_FLAG = OPEN_READ_MODE_FLAG | OPEN_WRITE_MODE_FLAG;

// ==========================================================================

/** Constructs a new file reference object.
  * @param i the file reference number.
  */
public FileReference(int i) {
   fileref=i;
} // end-constructor

// ==========================================================================

/** Retreives the integer representing this file reference.
  * @return the integer representing this file reference.
  */
public int getFileReferenceAsInt() {
   return fileref;
} // end-method

// --------------------------------------------------------------------------

/** Puts the file reference into an array of bytes.
  * @param buffer the byte array to write the file reference to.
  * @param position the location to write to in the array.
  */
public void putToByteArray(byte[] buffer, int position) {
   buffer[0]=(byte)((fileref & 0xFF000000)>>24);
   buffer[1]=(byte)((fileref & 0x00FF0000)>>16);
   buffer[2]=(byte)((fileref & 0x0000FF00)>>8);
   buffer[3]=(byte)((fileref & 0x000000FF));
} // end-method

// --------------------------------------------------------------------------

/** Puts the file reference into an array of bytes.
  * This method puts the file reference into the specified array starting at index 0.
  * @param buffer the byte array to write the file reference to.
  */
public void putToByteArray(byte[] buffer) {
   putToByteArray(buffer, 0);
} // end-method

// ==========================================================================

} // end-class
