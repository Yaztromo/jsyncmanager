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

package org.jSyncManager.API.Protocol.Util.ExtApps.Plucker.Paragraph;

import org.jSyncManager.API.Tools.UnsignedByte;

// ==========================================================================

public class TableCellDataFunction extends AbstractTextFunction {
   protected static final byte TABLE_CELL_DATA = (byte)0x97; 	//Table cell data 	7 	8-bit alignment, 16-bit image record ID, 8-bit columns, 8-bit rows, 16-bit text length
   protected static final int SIZE_TABLE_CELL_DATA = 9;

   protected byte alignment;
   protected char imageRecordID;
   protected byte columns;
   protected byte rows;
   protected char textLength;

// ==========================================================================

public TableCellDataFunction(byte alignment, char imageRecordID, byte columns, byte rows, char textLength) {
   super(TABLE_CELL_DATA);
   this.alignment = alignment;
   this.imageRecordID = imageRecordID;
   this.columns = columns;
   this.rows = rows;
   this.textLength = textLength;
} // end-constructor

// --------------------------------------------------------------------------

TableCellDataFunction(byte[] buffer, int offset) throws InvalidFunctionException {
   super(TABLE_CELL_DATA);
   int i=offset;

   if (buffer[i]!=TABLE_CELL_DATA) throw new InvalidFunctionException("FID: "+buffer[i]+" != "+TABLE_CELL_DATA);
   i++;

   alignment = buffer[i++];
   imageRecordID = UnsignedByte.unsignedBytes2Char(buffer[i++], buffer[i++]);
   columns = buffer[i++];
   rows = buffer[i++];
   textLength = UnsignedByte.unsignedBytes2Char(buffer[i++], buffer[i++]);
} // end-constructor

// ==========================================================================

public char getTextLength() {
   return textLength;
} // end-method

// --------------------------------------------------------------------------

public byte getRows() {
   return rows;
} // end-method

// --------------------------------------------------------------------------

public byte getColumns() {
   return columns;
} // end-method

// --------------------------------------------------------------------------

public char getImageRecordID() {
   return imageRecordID;
} // end-method

// --------------------------------------------------------------------------

public byte getAlignment() {
   return alignment;
} // end-method

// --------------------------------------------------------------------------

public void setImageRecordID(char recID) {
   imageRecordID = recID;
} // end-method

// --------------------------------------------------------------------------

public void setTextLength(char len) {
   textLength = len;
} // end-method

// --------------------------------------------------------------------------

public void setAlignment(byte alignment) {
   this.alignment = alignment;
} // end-method

// --------------------------------------------------------------------------

public void setRows(byte rows) {
   this.rows = rows;
} // end-method

// --------------------------------------------------------------------------

public void setColumns(byte columns) {
   this.columns = columns;
} // end-method

// --------------------------------------------------------------------------

public void writeAsBytes(byte[] buffer, int offset) {
   int i=offset;
   buffer[i++] = 0;
   buffer[i++] = functionCode;
   
   //8-bit alignment, 16-bit image record ID, 8-bit columns, 8-bit rows, 16-bit text length
   buffer[i++] = alignment;
   i = UnsignedByte.copyCharToByteArray(imageRecordID, buffer, i);
   buffer[i++] = columns;
   buffer[i++] = rows;
   i = UnsignedByte.copyCharToByteArray(textLength, buffer, i);
} // end-method

// --------------------------------------------------------------------------

public int getLength() {
   return SIZE_TABLE_CELL_DATA;
} // end-method

// ==========================================================================

} // end-class
