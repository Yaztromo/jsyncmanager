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

/** A class to hold a volumes information.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2004/08/12 02:14:39 $.
  * @version $Revision: 1.1 $
  */
public class VolumeInfo {
   /** A field to hold the volumes attributes.                             */
   private int attributes;
   
   /** A field to hold this volumes filesystem type.                       */
   private int fsType;
   
   /** A field to hold this volumes filesystem creator.                    */
   private int fsCreator;
   
   /** A field to hold the mount class for this volume.                    */
   private int mountClass;
   
   /** A field to hold the slot library reference number for this volume.  */
   private char slotLibRef;
   
   /** A field to hold the slot reference number for this volume.          */
   private char slotRef;
   
   /** A field to store the type of slot media for this volume.            */
   private int slotMediaType;

// ==========================================================================

/** Constructs a new VolumeInfo object from the provided argument packet.
  * @param data the argument data to be parsed.
  */
public VolumeInfo(byte[] data) {
   int i = 0;
   attributes = UnsignedByte.unsignedBytes2Int(data[i++], data[i++], data[i++], data[i++]);
   fsType = UnsignedByte.unsignedBytes2Int(data[i++], data[i++], data[i++], data[i++]);
   fsCreator = UnsignedByte.unsignedBytes2Int(data[i++], data[i++], data[i++], data[i++]);
   mountClass = UnsignedByte.unsignedBytes2Int(data[i++], data[i++], data[i++], data[i++]);
   slotLibRef = UnsignedByte.unsignedBytes2Char(data[i++], data[i++]);
   slotRef = UnsignedByte.unsignedBytes2Char(data[i++], data[i++]);
   slotMediaType = UnsignedByte.unsignedBytes2Int(data[i++], data[i++], data[i++], data[i++]);
} // end-constructor

// ==========================================================================

/** Retrieves the attributes for this volume information object.
  * @return the attributes for this volume information object.
  */
public int getAttributes() {
   return attributes;
} // end-method

// --------------------------------------------------------------------------

/** Retrieves the file system type for this volume information object.
  * @return the file system type for this volume information object.
  */
public int getFilesystemType() {
   return fsType;
} // end-method

// --------------------------------------------------------------------------

/** Retrieves the filesystem creator for this volume information object.
  * @return the filesystem creator for this volume information object.
  */
public int getFilesystemCreator() {
   return fsCreator;
} // end-method

// --------------------------------------------------------------------------

/** Retrieves the mount class for this volume information object.
  * @return the mount class for this volume information object.
  */
public int getMountClass() {
   return mountClass;
} // end-method

// --------------------------------------------------------------------------

/** Retrieves the slot library reference number for this volume information object.
  * @return the slot library reference number for this volume information object.
  */
public char getSlotLibReferenceNum() {
   return slotLibRef;
} // end-method

// --------------------------------------------------------------------------

/** Retrieves the slot reference number for this volume information object.
  * @return the slot reference number for this volume information object.
  */
public char getSlotReferenceNum() {
   return slotRef;
} // end-method

// --------------------------------------------------------------------------

/** Retrieves the slot media type for this volume information object.
  * @return the slot media type for this volume information object.
  */
public int getSlotMediaType() {
   return attributes;
} // end-method

// ==========================================================================

} // end-class
