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
// $Id: PluckerMultiImageRecord.java,v 1.2 2004/11/28 04:49:13 yaztromo Exp $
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
  * @version $Revision: 1.2 $
  */

public class PluckerMultiImageRecord extends PluckerAbstractDataRecord {

   /** The number of columns in this image record.                         */
   protected char columns;
   
   /** The number of rows in this image record.                            */
   protected char rows;
   
   /** An array of references to the images referred to by this record.    */
   protected char[][] references;

// ==========================================================================

/** PluckerMultiImageRecord default constructor.
 */
public PluckerMultiImageRecord() {
   super();
} // end-constructor

// --------------------------------------------------------------------------

/** Construct a new PluckerMultiImageRecord object with the specified Index Record.
  * @param indexRec the Index Record associated with this record.
  */
public PluckerMultiImageRecord(PluckerIndexRecord indexRec) {
   super(indexRec);
} // end-constructor

// --------------------------------------------------------------------------

/** Construct a new Metadata Record object from the contents of the specified DLPBlock object.
  * @param record a DLPBlock object as read from a Plucker database.
  * @param indexRec the Index Record associated with this record.
  */
public PluckerMultiImageRecord(DLPRecord record, PluckerIndexRecord indexRec) throws ParseException {
   super(record, indexRec);
} // end-constructor

// ==========================================================================

/** Causes the sub-class to generate its data.
  * @return the data block for the subclass's data.
  */
protected byte[] generateDataBlock() {
   return null;
} // end-method

// --------------------------------------------------------------------------

/** Causes the sub-class to generate its header.
  * @return the header block for the subclass.
  */
protected byte[] generateHeaderBlock() {
   // Calculate the size of the return array
   int size = rows*columns*2+4;  
   byte[] ret = new byte[size];

   int i=0;
   i=UnsignedByte.copyCharToByteArray(columns, ret, i);
   i=UnsignedByte.copyCharToByteArray(rows, ret, i);
   
   // Copy in the data
   for(int j=0;j<rows;j++) {
      for(int k=0;k<columns;k++) {
         i=UnsignedByte.copyCharToByteArray(references[j][k], ret, i);
      } // end-for
   } // end-for

   return ret;
} // end-method

// --------------------------------------------------------------------------

/** Parse the data fields.
  * @throws ParseException if the data cannot be parsed correctly.
  */
protected void parseFields() throws ParseException {
   // Parse the header first
   int decompressedDataSize = parseHeaderFields();

   // Start parsing this object.
   int i=PluckerAbstractDataRecord.PACKET_HEADER_SIZE;

   columns = UnsignedByte.unsignedBytes2Char(data[i++], data[i++]);
   rows = UnsignedByte.unsignedBytes2Char(data[i++], data[i++]);

   for(int j=0;j<rows;j++) {
      for(int k=0;k<columns;k++) {
         references[j][k] = UnsignedByte.unsignedBytes2Char(data[i++], data[i++]);
      } // end-for
   } // end-for
} // end-method

// --------------------------------------------------------------------------

/** Return a human-readable String representation of this memo record object.
  * @return a String representation of this memo record object.
  */
public String toString() {
   StringBuffer sb = new StringBuffer();

   sb.append("Columns:      ").append(columns).append('\n');
   sb.append("Rows:         ").append(columns).append('\n');
   
   for(int j=0;j<rows;j++) {
      for(int k=0;k<columns;k++) {
         sb.append((int)references[j][k]).append(' ');
      } // end-for
      sb.append('\n');
   } // end-for   
   
   return sb.toString();
} // end-method

// --------------------------------------------------------------------------

/** Retrieves the record type identifier for this record.
  * @param compressed set to <B>true</B> if this record is compressed, <B>false</B> otherwise.
  * @return the record ID for this record.
  */
protected byte getRecordType(boolean compressed) {
   return PluckerAbstractDataRecord.DATATYPE_TBMP;
} // end-if

// --------------------------------------------------------------------------

/** Gets the number of rows.
  * @return the number of rows.
  */
public int getRows() {
   return (int)rows;
} // end-method

// --------------------------------------------------------------------------

/** Gets the number of columns.
  * @return the number of columns.
  */
public int getColumns() {
   return (int)columns;
} // end-method

// --------------------------------------------------------------------------

/** Gets the record index at the specified row and column.
  * @param row the row the record index is in.
  * @param column the column the record index is in.
  * @return the index at the specified row and column.
  */
public char getRecordIndex(int row, int column) {
   return references[row][column];
} // end-method

// --------------------------------------------------------------------------

/** Sets the record index for the specified row and colums.
  * @param row the row the record index is in.
  * @param column the column the record index is in.
  * @param index the index to set the specified cell to.
  */
public void setRecordIndex(int row, int column, char index) {
   references[row][column] = index;
} // end-method

// --------------------------------------------------------------------------

/** Initializes a new references array with the specified dimensions.
  * @param rows the number of rows for the new array.
  * @param columns the number of columns for the new array.
  */
public void initializeReferencesArray(char rows, char columns) {
   this.rows = rows;
   this.columns=columns;
   references = new char[rows][columns];
} // end-method 

// ==========================================================================

} // end-class
