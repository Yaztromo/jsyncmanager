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
// $Id: ExceptionCharSetsSubrecord.java,v 1.3 2005/01/02 10:08:29 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util.ExtApps.Plucker.Metadata;

import org.jSyncManager.API.Tools.UnsignedByte;

import java.util.*;

// ==========================================================================

/** A class to hold the Plucker metadata exception character set sub-record.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2005/01/02 10:08:29 $.
  * @version $Revision: 1.3 $
  */  
public class ExceptionCharSetsSubrecord extends AbstractMetadataSubrecord {

   /** An array used to hold all of the exception character sets.    */
   protected HashMap exceptionMap = new HashMap();

// ==========================================================================

/** The default constructor.
  */
public ExceptionCharSetsSubrecord() {
   typeCode = AbstractMetadataSubrecord.EXCEPTION_CHARSETS_SUBTYPE;
} // end-method

// ==========================================================================

/** Gets the exception char set for the specified record ID.
  * This method returns '0xFFFF' if the specified record doesn't have an exception char set
  * (ie: it uses the default character set).
  * @param recordID the ID number of the record to query.
  * @return the MIBenum ID of the character set in use by the record.
  */
public char getExceptionCharSet(char recordID) {
   Character ret = (Character)exceptionMap.get(new Character(recordID));
   if (ret==null) return (char)0xFFFF;
   else return ret.charValue();
} // end-method

// --------------------------------------------------------------------------

/** Adds the specified exception character set for the specified record.
  * @param recID the record ID to set the exception for.
  * @param setID the character set ID.
  */
public void setExceptionCharSet(char recID, char setID) {
   exceptionMap.put(new Character(recID), new Character(setID));
} // end-method

// --------------------------------------------------------------------------

/** Removes the exception character set for the specified record ID.
  * @param recID the ID of the record to remove the exception for.
  */
public void removeExceptionCharSet(char recID) {
   exceptionMap.remove(new Character(recID));
} // end-method

// --------------------------------------------------------------------------

/** A method for parsing the sub-records data.
  * @param data the byte array to parse from.
  * @param index the index of the start of this sub-record data.
  * @return the index of the next byte in the data array.
  */
protected int parseSubrecordData(byte[] data, int index) {
   int i=index;
   
   for(int k=0;k<length/2;k++) {
      // Parse out the record ID
      char tempRecID = UnsignedByte.unsignedBytes2Char(data[i++], data[i++]);
      char tempSetID = UnsignedByte.unsignedBytes2Char(data[i++], data[i++]);
      setExceptionCharSet(tempRecID, tempSetID);
   } // end-for
   
   return i;
} // end-method

// --------------------------------------------------------------------------

/** Gets the length of the data in this sub record.
  * @return the length of the data in this sub record, expressed in words.
  */
public char getDataLength() {
   return (char)(exceptionMap.size()*2);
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
   
   for(Iterator keys = exceptionMap.keySet().iterator();keys.hasNext();) {
      char nextKey = ((Character)keys.next()).charValue();
      char nextID = getExceptionCharSet(nextKey);
      
      // Add these two elements to the array
      
      i = UnsignedByte.copyCharToByteArray(nextKey, ret, i);
      i = UnsignedByte.copyCharToByteArray(nextID, ret, i);
   } // end-for
   
   return ret;
} // end-method

// --------------------------------------------------------------------------

/** Expresses this object as a human-readable String.
  * @return this object as a human-readable String.
  */
public String toString() {
   StringBuffer sb = new StringBuffer();
   sb.append(super.toString());

   for(Iterator keys = exceptionMap.keySet().iterator();keys.hasNext();) {
      char nextKey = ((Character)keys.next()).charValue();
      char nextID = getExceptionCharSet(nextKey);

      sb.append("Record ID:               ").append((int)nextKey).append('\n');
      sb.append("Exception Set MIBenum:   ").append((int)nextID).append('\n');
   } // end-for

   return sb.toString();
} // end-method
   
// ==========================================================================

} // end-class
