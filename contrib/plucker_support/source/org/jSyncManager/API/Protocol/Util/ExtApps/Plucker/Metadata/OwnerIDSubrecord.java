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
// $Id: OwnerIDSubrecord.java,v 1.3 2005/01/10 20:29:12 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util.ExtApps.Plucker.Metadata;

import org.jSyncManager.API.Tools.UnsignedByte;

// ==========================================================================

/** A class to hold the Plucker metadata owner ID sub-record.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2005/01/10 20:29:12 $.
  * @version $Revision: 1.3 $
  */  
public class OwnerIDSubrecord extends AbstractMetadataSubrecord {

   /** A field to store the owner ID number.                */
   protected int ownerID = 0;

// ==========================================================================

/** The default constructor.
  */
public OwnerIDSubrecord() {
   typeCode = AbstractMetadataSubrecord.OWNER_ID_SUBTYPE;
} // end-method

// ==========================================================================

/** Retrieves the owner ID from this object.
  * @return the owner ID.
  */
public int getOwnerID() {
   return ownerID;
} // end-method

// --------------------------------------------------------------------------

/** Sets the owner ID for this object.
  * @param id the owner ID.
  */
public void setOwnerID(int id) {
   ownerID = id;
} // end-method

// --------------------------------------------------------------------------

/** A method for parsing the sub-records data.
  * @param data the byte array to parse from.
  * @param index the index of the start of this sub-record data.
  * @return the index of the next byte in the data array.
  */
protected int parseSubrecordData(byte[] data, int index) {
   int i=index;
   ownerID = UnsignedByte.unsignedBytes2Int(data[i++], data[i++], data[i++], data[i++]);
   return i;
} // end-method

// --------------------------------------------------------------------------

/** Gets the length of the data in this sub record.
  * @return the length of the data in this sub record, expressed in words.
  */
public char getDataLength() {
   return 2;
} // end-method

// --------------------------------------------------------------------------

/** Converts this sub-record to an array of bytes.
  * @return this sub-record as a byte array.
  */
public byte[] generateSubrecordBlock() {
   int size = getDataLength()*2+AbstractMetadataSubrecord.HEADER_SIZE;
   byte[] ret = new byte[size];
   int i=0;

   i = generateHeaderBlock(ret, i);
   
   // Add in the data block
   i = UnsignedByte.copyIntToByteArray(ownerID, ret, i);
   
   return ret;
} // end-method

// --------------------------------------------------------------------------

/** Expresses this object as a human-readable String.
  * @return this object as a human-readable String.
  */
public String toString() {
   StringBuffer sb = new StringBuffer();
   sb.append(super.toString());

   sb.append("Owner ID:             ").append(ownerID).append('\n');

   return sb.toString();
} // end-method
   
// ==========================================================================

} // end-class
