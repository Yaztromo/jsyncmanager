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
// $Id: CharSetSubrecord.java,v 1.2 2005/01/02 10:08:29 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util.ExtApps.Plucker.Metadata;

import org.jSyncManager.API.Tools.UnsignedByte;

// ==========================================================================

/** A class to hold the Plucker metadata character set sub-record.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2005/01/02 10:08:29 $.
  * @version $Revision: 1.2 $
  */  
public class CharSetSubrecord extends AbstractMetadataSubrecord {

   /** A field to store the two-byte character set ID.
     * Defaults to ASCII.                                   */
   protected char charsetID = (char)0x03;

// ==========================================================================

/** The default constructor.
  */
public CharSetSubrecord() {
   typeCode = AbstractMetadataSubrecord.CHARACTER_SET_SUBTYPE;
} // end-method

// ==========================================================================

/** Retrieves the character set ID.
  * @return the character set ID.
  */
public char getCharsetID() {
   return charsetID;
} // end-method

// --------------------------------------------------------------------------

/** Sets the character set ID.
  * @param id the character set MIBenum.
  */
public void setCharsetID(char id) {
   charsetID = id;
} // end-method

// --------------------------------------------------------------------------

/** A method for parsing the sub-records data.
  * @param data the byte array to parse from.
  * @param index the index of the start of this sub-record data.
  * @return the index of the next byte in the data array.
  */
protected int parseSubrecordData(byte[] data, int index) {
   int i=index;
   charsetID = UnsignedByte.unsignedBytes2Char(data[i++], data[i++]);
   return i;
} // end-method

// --------------------------------------------------------------------------

/** Gets the length of the data in this sub record.
  * @return the length of the data in this sub record, expressed in words.
  */
public char getDataLength() {
   return (char)1;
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
   i = UnsignedByte.copyCharToByteArray(charsetID, ret, i);
   
   return ret;
} // end-method

// --------------------------------------------------------------------------

/** Expresses this object as a human-readable String.
  * @return this object as a human-readable String.
  */
public String toString() {
   StringBuffer sb = new StringBuffer();
   sb.append(super.toString());

   sb.append("Default Character Set MIBenum:    ").append((int)charsetID).append('\n');

   return sb.toString();
} // end-method
   
// ==========================================================================

} // end-class
