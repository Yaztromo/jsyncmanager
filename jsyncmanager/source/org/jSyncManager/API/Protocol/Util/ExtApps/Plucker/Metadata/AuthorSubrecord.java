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
// $Id: AuthorSubrecord.java,v 1.2 2005/01/02 10:08:29 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util.ExtApps.Plucker.Metadata;

// ==========================================================================

/** A class to hold the Plucker metadata author sub-record.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2005/01/02 10:08:29 $.
  * @version $Revision: 1.2 $
  */  
public class AuthorSubrecord extends AbstractMetadataSubrecord {

   /** The field to store the author for this sub-record.   */
   protected String author = null;

// ==========================================================================

/** The default constructor.
  */
public AuthorSubrecord() {
   typeCode = AbstractMetadataSubrecord.AUTHOR_SUBTYPE;
} // end-method

// ==========================================================================

/** Retrieves the author from this sub-record.
  * @return the author from this sub-record.
  */
public String getAuthor() {
   return author;
} // end-method

// --------------------------------------------------------------------------

/** Sets the author for this sub-record.
  * @param t the new author.
  */
public void setTitle(String t) {
   author = t;
} // end-method

// --------------------------------------------------------------------------

/** A method for parsing the sub-records data.
  * @param data the byte array to parse from.
  * @param index the index of the start of this sub-record data.
  * @return the index of the next byte in the data array.
  */
protected int parseSubrecordData(byte[] data, int index) {
   byte[] temp = new byte[length];
   System.arraycopy(data, index, temp, 0, length);

   author = new String(temp);
   return index+length;
} // end-method

// --------------------------------------------------------------------------

/** Gets the length of the data in this sub record.
  * @return the length of the data in this sub record, expressed in words.
  */
public char getDataLength() {
   return (char)((author.length()/2)+1+(author.length()%2==0?1:0));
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
   byte[] temp = author.getBytes();
   System.arraycopy(temp, 0, ret, i, temp.length);
   i+=temp.length;
   ret[i++] = 0;
   
   if (i<temp.length) ret[i]=0;
   
   return ret;
} // end-method

// --------------------------------------------------------------------------

/** Expresses this object as a human-readable String.
  * @return this object as a human-readable String.
  */
public String toString() {
   StringBuffer sb = new StringBuffer();
   sb.append(super.toString());

   sb.append("Document Author:      ").append(author).append('\n');

   return sb.toString();
} // end-method
   
// ==========================================================================

} // end-class
