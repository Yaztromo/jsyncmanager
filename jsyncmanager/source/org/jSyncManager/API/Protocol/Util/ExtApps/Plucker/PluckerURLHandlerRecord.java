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
// $Id: PluckerURLHandlerRecord.java,v 1.3 2004/11/28 04:49:13 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util.ExtApps.Plucker;

import org.jSyncManager.API.Protocol.Util.DLPRecord;
import org.jSyncManager.API.Protocol.Util.ParseException;
import org.jSyncManager.API.Tools.UnsignedByte;

import java.util.*;

// ==========================================================================

/** 
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2004/11/28 04:49:13 $.
  * @version $Revision: 1.3 $
  */

public class PluckerURLHandlerRecord extends PluckerAbstractDataRecord {

   /** An array used to store the offset/record ID pairs.         */
   protected char[][] recordData;

   /** A field used to denote the number of entries in the array. */
   protected int numEntries;

// ==========================================================================

/** PluckerURLHandlerRecord default constructor.
 */
public PluckerURLHandlerRecord() {
   super();
   numEntries = 0;
} // end-constructor

// --------------------------------------------------------------------------

/** Construct a new PluckerURLHandlerRecord object with the specified Index Record.
  * @param indexRec the Index Record associated with this record.
  */
public PluckerURLHandlerRecord(PluckerIndexRecord indexRec) {
   super(indexRec);
   numEntries = 0;
} // end-constructor

// --------------------------------------------------------------------------

/** Construct a new Metadata Record object from the contents of the specified DLPBlock object.
  * @param record a DLPBlock object as read from a Plucker database.
  * @param indexRec the Index Record associated with this record.
  */
public PluckerURLHandlerRecord(DLPRecord record, PluckerIndexRecord indexRec) throws ParseException {
   super(record, indexRec);
} // end-constructor

// ==========================================================================

/** Causes the sub-class to generate its data.
  * @return the data block for the subclass's data.
  */
protected byte[] generateDataBlock() {
   // Calculate the size of the return array
   int size = numEntries * 4;
   byte[] ret = new byte[size];
   int i=0;

   for(int j=0;j<numEntries;j++) {
      i = UnsignedByte.copyCharToByteArray(recordData[j][0], ret, i);
      i = UnsignedByte.copyCharToByteArray(recordData[j][1], ret, i);
   } // end-for

   return ret;
} // end-method

// --------------------------------------------------------------------------

/** Causes the sub-class to generate its header.
  * @return the header block for the subclass.
  */
protected byte[] generateHeaderBlock() {
   return null;
} // end-method

// --------------------------------------------------------------------------

/** Parse the data fields.
  * @throws ParseException if the data cannot be parsed correctly.
  */
protected void parseFields() throws ParseException {
   // Parse the header first
   int decompressedDataSize = parseHeaderFields();

   // Start parsing this object.
   numEntries = (data.length-PluckerAbstractDataRecord.PACKET_HEADER_SIZE)/4;

   recordData = new char[200][2];
   int i=PluckerAbstractDataRecord.PACKET_HEADER_SIZE;
   
   for(int j=0;j<numEntries;j++) {
      recordData[j][0] = UnsignedByte.unsignedBytes2Char(data[i++], data[i++]);
      recordData[j][1] = UnsignedByte.unsignedBytes2Char(data[i++], data[i++]);
   } // end-for
} // end-method

// --------------------------------------------------------------------------

/** Return a human-readable String representation of this memo record object.
  * @return a String representation of this memo record object.
  */
public String toString() {
   StringBuffer sb = new StringBuffer();

   for (int i=0;i<numEntries;i++) {
      sb.append("Last URL ID:   ").append((int)recordData[i][0]).append('\n');
      sb.append("Record ID:     ").append((int)recordData[i][1]).append('\n');
   } // end-for
   
   return sb.toString();
} // end-method

// --------------------------------------------------------------------------

/** Get the offset-ID pair at the specified index.
  * @param i the index to retrieve.
  * @return the pair at the index, or null if the index is out-of-bounds.
  */
public char[] getPairAtIndex(int i) {
   try {
      return recordData[i];
   } catch (ArrayIndexOutOfBoundsException e) {
      return null;
   } // end-catch
} // end-method

// --------------------------------------------------------------------------

/** Replaces the values at the specified index with the specified data.
  * @param index the index to replace.
  * @param offset the offset field.
  * @param id the ID field.
  */
public void replacePairAtIndex(int index, char offset, char id) {
   recordData[index][0]=offset;
   recordData[index][1]=id;
} // end-method

// --------------------------------------------------------------------------

/** Adds a new offset-ID pair to the end of the array.
  * @param offset the offset field.
  * @param id the ID field.
  * @return the index of the new record.
  */
public int appendPair(char offset, char id) {
   recordData[numEntries][0]=offset;
   recordData[numEntries++][1]=id;
   
   return numEntries-1;
} // end-method

// --------------------------------------------------------------------------

/** Retrieves the number of entries in this object.
  * @return the number of entries in this object.
  */
public int getEntryCount() {
   return numEntries;
} // end-method

// --------------------------------------------------------------------------

/** Retrieves the record type identifier for this record.
  * @param compressed set to <B>true</B> if this record is compressed, <B>false</B> otherwise.
  * @return the record ID for this record.
  */
protected byte getRecordType(boolean compressed) {
   return PluckerAbstractDataRecord.DATATYPE_LINK_INDEX;
} // end-if

// ==========================================================================

} // end-class
