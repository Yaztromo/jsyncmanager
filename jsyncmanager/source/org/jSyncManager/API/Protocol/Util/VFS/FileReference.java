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
// $Id: FileReference.java,v 1.6 2004/08/05 15:50:13 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util.VFS;

import org.jSyncManager.API.Tools.UnsignedByte;

// ==========================================================================

/** A representation of a file reference for use with VFS on a device.
  * This class is used by nearly all VFS functions that do any sort of file I/O.
  * It provides a mechanism for identifying the file being worked on.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2004/08/05 15:50:13 $.
  * @version $Revision: 1.6 $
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

   /** A flag to denote that the file is read only (or a directory).          */
   public static final int VFS_FILE_READ_ONLY = 0x00000001;

   /** A flag to denote that the file is hidden.                              */
   public static final int VFS_FILE_HIDDEN = 0x00000002;

   /** A flag to denote that the file has the system attribute.               */
   public static final int VFS_FILE_SYSTEM = 0x00000004;

   /** A flag to denote that the file is a volume label.                      */
   public static final int VFS_FILE_VOLUME_LABEL = 0x00000008;

   /** A flag to denote that the file is a directory.                         */
   public static final int VFS_FILE_IS_DIRECTORY = 0x00000010;

   /** A flag to denote that the file has the archive attribute set.          */
   public static final int VFS_FILE_ARCHIVE = 0x00000020;

   /** A flag to denote that the file is a link.                              */
   public static final int VFS_FILE_IS_LINK = 0x00000040;

   /** A flag to denote we wish to seek from the beginning of the file.       */
   public static final char SEEK_ORIGIN_BEGINNING = 0;
   
   /** A flag to denote we wish to seek from the current position in the file.*/
   public static final char SEEK_ORIGIN_CURRENT_POSITION = 1;

   /** A flag to denote we wish to seek from the end of the file.             */
   public static final char SEEK_ORIGIN_END = 2;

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
   UnsignedByte.copyIntToByteArray(fileref, buffer, position);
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
