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
// $Id: PluckerTableDataRecord.java,v 1.2 2005/01/02 10:08:37 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util.ExtApps.Plucker;

import org.jSyncManager.API.Protocol.Util.DLPRecord;
import org.jSyncManager.API.Protocol.Util.ParseException;
import org.jSyncManager.API.Tools.UnsignedByte;
import org.jSyncManager.API.Protocol.Util.ExtApps.Plucker.Paragraph.*;

import java.util.*;

// ==========================================================================

/** 
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2005/01/02 10:08:37 $.
  * @version $Revision: 1.2 $
  */

public class PluckerTableDataRecord extends PluckerAbstractDataRecord implements FunctionAcceptorInterface  {

//size 	Numeric 	2 	Size of the following data
//   protected char size;

//columns 	Numeric 	2 	Number of columns the table contains
   protected char columns;
   
//rows 	Numeric 	2 	Number of rows the table contains
   protected char rows;

//depth 	Numeric 	1 	Bits per pixel (BPP) needed to render the table
   protected byte bitsPerPixel;

//border 	Numeric 	1 	Draw table borders (0 = no, any other value = yes, 1 pixel wide)
   protected boolean drawBorder;

//border color 	Numeric 	4 	RGB value of border color
   protected int borderColour;

//link color 	Numeric 	4 	RGB value of link color
   protected int linkColour;
   
   protected Vector functions = new Vector();

// ==========================================================================

/** PluckerTableDataRecord default constructor.
 */
public PluckerTableDataRecord() {
   super();
} // end-constructor

// --------------------------------------------------------------------------

/** Construct a new PluckerAbstractDataRecord object with the specified Index Record.
  * @param indexRec the Index Record associated with this record.
  */
public PluckerTableDataRecord(PluckerIndexRecord indexRec) {
   super(indexRec);
} // end-constructor

// --------------------------------------------------------------------------

/** Construct a new Table Data Record object from the contents of the specified DLPBlock object.
  * @param record a DLPBlock object as read from a Plucker database.
  * @param indexRec the Index Record associated with this record.
  */
public PluckerTableDataRecord(DLPRecord record, PluckerIndexRecord indexRec) throws ParseException {
   super(record, indexRec);
} // end-constructor

// ==========================================================================

/** Parse the data fields.
  * @throws ParseException if the data cannot be parsed correctly.
  */
protected void parseFields() throws ParseException {
   // Parse the header first
   int decompressedDataSize = parseHeaderFields();

   // Start parsing this object.
   int i=PluckerAbstractDataRecord.PACKET_HEADER_SIZE;

   char size = UnsignedByte.unsignedBytes2Char(data[i++], data[i++]);
   columns = UnsignedByte.unsignedBytes2Char(data[i++], data[i++]);
   rows = UnsignedByte.unsignedBytes2Char(data[i++], data[i++]);
   bitsPerPixel = data[i++];
   drawBorder = data[i++]!=0;
   borderColour = UnsignedByte.unsignedBytes2Int(data[i++], data[i++], data[i++], data[i++]);
   linkColour = UnsignedByte.unsignedBytes2Int(data[i++], data[i++], data[i++], data[i++]);
   
   int startOfData = PluckerAbstractDataRecord.PACKET_HEADER_SIZE+16;
   byte[] workingData = new byte[data.length - startOfData];
   System.arraycopy(data, startOfData, workingData, 0, workingData.length);

   // If the data is compressed, decompress it.
   if (getRecordType()==PluckerAbstractDataRecord.DATATYPE_TABLE_COMPRESSED) {
      try {
         if (getIndexRecord().getCompressionType() == PluckerIndexRecord.ZLIB_COMPRESSION) {
            workingData = PluckerAbstractDataRecord.zlibDecompress(workingData, decompressedDataSize-startOfData);
         } else if (getIndexRecord().getCompressionType() == PluckerIndexRecord.DOC_COMPRESSION) {
            workingData = PluckerAbstractDataRecord.docDecompress(workingData);
         } // end-if
      } catch (java.util.zip.DataFormatException e) {
         throw new ParseException(e.toString());
      } // end-catch
   } // end-if

   // Start parsing this object.
   parseCellData(workingData, 0, (int)size);
} // end-method

// --------------------------------------------------------------------------

/** Return a human-readable String representation of this memo record object.
  * @return a String representation of this memo record object.
  */
public String toString() {
   StringBuffer sb = new StringBuffer();
   sb.append(super.toString());

   sb.append("Table Data Element\n");
   sb.append("==================\n");
   sb.append("Size:          ").append(getSize()).append('\n');
   sb.append("# Columns:     ").append((int)columns).append('\n');
   sb.append("# Rows:        ").append((int)rows).append('\n');
   sb.append("Depth:         ").append(getBitsPerPixel()).append('\n');
   sb.append("Border:        ").append(drawBorder()).append('\n');
   sb.append("Border Colour: ").append(getBorderColour().toString()).append('\n');
   sb.append("Link Colour:   ").append(getLinkColour().toString()).append("\n\n");
   
   for(Enumeration e=functions.elements();e.hasMoreElements();) {
      AbstractTextFunction func = (AbstractTextFunction)e.nextElement();
      sb.append(func.toString());
   } // end-for
   
   sb.append("\n--------------------------------------------------------------------------\n\n");
   sb.append(UnsignedByte.toString(getData()));
   
   return sb.toString();
} // end-method

// --------------------------------------------------------------------------

/** Causes the sub-class to generate its data.
  * @return the data block for the subclass's data.
  */
protected byte[] generateDataBlock() {
   // Calculate the size of the return array
   byte[] ret = new byte[getSize()];

   int i=0;
   
   for(Enumeration e=functions.elements();e.hasMoreElements();) {
      i = ((AbstractTextFunction)e.nextElement()).writeAsBytes(ret, i);
   } // end-for

   return ret;
} // end-method

// --------------------------------------------------------------------------

/** Causes the sub-class to generate its header.
  * @return the header block for the subclass.
  */
protected byte[] generateHeaderBlock() {
   // Calculate the size of the return array
   int size = 16;  
   byte[] ret = new byte[size];
   int i=0;
   
   i = UnsignedByte.copyCharToByteArray((char)getSize(), ret, i);
   i = UnsignedByte.copyCharToByteArray(columns, ret, i);
   i = UnsignedByte.copyCharToByteArray(rows, ret, i);
   ret[i++] = bitsPerPixel;
   ret[i++] = (drawBorder?(byte)1:(byte)0);
   i = UnsignedByte.copyIntToByteArray(borderColour, ret, i);
   i = UnsignedByte.copyIntToByteArray(linkColour, ret, i);

   return ret;
} // end-method

// --------------------------------------------------------------------------

/** Tests to see if this record type can be compressed.
  * This implementation always returns <B>true</B>.
  * @return <B>true</B> if this type is permitted to be compressed, <B>false</B> otherwise.
  */

protected boolean supportsCompression() {
   return true;
} // end-method

// --------------------------------------------------------------------------

/** Retrieves the record type identifier for this record.
  * @param compressed set to <B>true</B> if this record is compressed, <B>false</B> otherwise.
  * @return the record ID for this record.
  */
protected byte getRecordType(boolean compressed) {
   if (compressed) return PluckerAbstractDataRecord.DATATYPE_TABLE_COMPRESSED;
   else return PluckerAbstractDataRecord.DATATYPE_TABLE;
} // end-if

// --------------------------------------------------------------------------

public int parseCellData(byte[] buffer, int offset, int size) {
   int i = offset;
   this.attributes = attributes;
   
   while (i - offset < size) {
      AbstractTextFunction next = null;
      if (buffer[i]==0) {
         // Start of a function -- determine which one and parse
         i++;
         try {
            switch (buffer[i]) {
               case AdjustCustomFontGlyphPositionFunction.FUNCTION_ID:
                  next = new AdjustCustomFontGlyphPositionFunction(buffer, i);
                  break;
               case BeginCustomFontSpanFunction.FUNCTION_ID:
                  next = new BeginCustomFontSpanFunction(buffer, i);
                  break;
               case BeginItalicsFunction.FUNCTION_ID:
                  next = new BeginItalicsFunction(buffer, i);
                  break;
               case BeginPageLinkFunction.FUNCTION_ID:
                  next = new BeginPageLinkFunction(buffer, i);
                  break;
               case BeginParagraphLinkFunction.FUNCTION_ID:
                  next = new BeginParagraphLinkFunction(buffer, i);
                  break;
               case BeginStrikethroughFunction.FUNCTION_ID:
                  next = new BeginStrikethroughFunction(buffer, i);
                  break;
               case BeginTableRowFunction.FUNCTION_ID:
                  next = new BeginTableRowFunction(buffer, i);
                  break;
               case BeginUnderlineFunction.FUNCTION_ID:
                  next = new BeginUnderlineFunction(buffer, i);
                  break;
               case ChangeFontPageFunction.FUNCTION_ID:
                  next = new ChangeFontPageFunction(buffer, i);
                  break;
               case EmbedImageFunction.FUNCTION_ID:
                  next = new EmbedImageFunction(buffer, i);
                  break;
               case EndCustomFontSpanFunction.FUNCTION_ID:
                  next = new EndCustomFontSpanFunction(buffer, i);
                  break;
               case EndItalicsFunction.FUNCTION_ID:
                  next = new EndItalicsFunction(buffer, i);
                  break;
               case EndLinkFunction.FUNCTION_ID:
                  next = new EndLinkFunction(buffer, i);
                  break;
               case EndStrikethroughFunction.FUNCTION_ID:
                  next = new EndStrikethroughFunction(buffer, i);
                  break;
               case EndUnderlineFunction.FUNCTION_ID:
                  next = new EndUnderlineFunction(buffer, i);
                  break;
               case HorizontalRuleFunction.FUNCTION_ID:
                  next = new HorizontalRuleFunction(buffer, i);
                  break;
               case InsertTableFunction.FUNCTION_ID:
                  next = new InsertTableFunction(buffer, i);
                  break;
               case MultiEmbedImageFunction.FUNCTION_ID:
                  next = new MultiEmbedImageFunction(buffer, i);
                  break;
               case NewLineFunction.FUNCTION_ID:
                  next = new NewLineFunction(buffer, i);
                  break;
               case SetFontFunction.FUNCTION_ID:
                  next = new SetFontFunction(buffer, i);
                  break;
               case SetMarginFunction.FUNCTION_ID:
                  next = new SetMarginFunction(buffer, i);
                  break;
               case SetTextColourFunction.FUNCTION_ID:
                  next = new SetTextColourFunction(buffer, i);
                  break;
               case TableCellDataFunction.FUNCTION_ID:
                  next = new TableCellDataFunction(buffer, i);
                  break;
               case TextAlignmentFunction.FUNCTION_ID:
                  next = new TextAlignmentFunction(buffer, i);
                  break;
               case UnicodeChar16Function.FUNCTION_ID:
                  next = new UnicodeChar16Function(buffer, i);
                  break;
               case UnicodeChar32Function.FUNCTION_ID:
                  next = new UnicodeChar32Function(buffer, i);
                  break;
            } // end-switch
         } catch (InvalidFunctionException e) {
            System.err.println("PluckerTableData attempted to mis-parse a text function:\n"+e.toString());
            e.printStackTrace(System.err);
            continue;
         } // end-catch
      } else {
         // Start of a text block.  Parse away...
         next = new TextString(buffer, i);
      } // end-if
      
      i+=next.getLength();
      functions.addElement(next);
   } // end-while
   
   return i;
} // end-method

// --------------------------------------------------------------------------

public int getSize() {
   int size = 0;
   for(Enumeration e=functions.elements();e.hasMoreElements();) {
      size+=((AbstractTextFunction)e.nextElement()).getLength();
   } // end-for
   
   return size;
} // end-method

// --------------------------------------------------------------------------

public AbstractTextFunction getFunctionByIndex(int i) {
   return (AbstractTextFunction)functions.elementAt(i);
} // end-method

// --------------------------------------------------------------------------

public int getFunctionCount() {
   return functions.size();
} // end-method

// --------------------------------------------------------------------------

public Enumeration getFunctions() {
   return functions.elements();
} // end-method

// --------------------------------------------------------------------------

public void addFunction(AbstractTextFunction function) {
   functions.addElement(function);
} // end-method

// --------------------------------------------------------------------------

public void removeFunction(AbstractTextFunction function) {
   functions.removeElement(function);
} // end-method

// --------------------------------------------------------------------------

public void removeFunctionByIndex(int index) {
   functions.removeElementAt(index);
} // end-method

// --------------------------------------------------------------------------

public void setColumns(char c) {
   columns = c;
} // end-method

// --------------------------------------------------------------------------

public char getColumns() {
   return columns;
} // end-method

// --------------------------------------------------------------------------

public void setRows(char r) {
   rows = r;
} // end-method

// --------------------------------------------------------------------------

public char getRows() {
   return rows;
} // end-method

// --------------------------------------------------------------------------

public void setBitsPerPixel(byte bpp) {
   bitsPerPixel = bpp;
} // end-method

// --------------------------------------------------------------------------

public byte getBitsPerPixel() {
   return bitsPerPixel;
} // end-method

// --------------------------------------------------------------------------

public void setDrawBorder(boolean b) {
   drawBorder = b;
} // end-method

// --------------------------------------------------------------------------

public boolean drawBorder() {
   return drawBorder;
} // end-method

// --------------------------------------------------------------------------

public void setBorderColour(int c) {
   borderColour = c;
} // end-method

// --------------------------------------------------------------------------

public void setBorderColour(java.awt.Color c) {
  borderColour = c.getRGB();
} // end-method

// --------------------------------------------------------------------------

public int getBorderColourAsInt() {
   return borderColour;
} // end-method

// --------------------------------------------------------------------------

public java.awt.Color getBorderColour() {
   return new java.awt.Color(borderColour);
} // end-method

// --------------------------------------------------------------------------

public void setLinkColour(int c) {
   linkColour = c;
} // end-method

// --------------------------------------------------------------------------

public void setLinkColour(java.awt.Color c) {
  linkColour = c.getRGB();
} // end-method

// --------------------------------------------------------------------------

public int getLinkColourAsInt() {
   return linkColour;
} // end-method

// --------------------------------------------------------------------------

public java.awt.Color getLinkColour() {
   return new java.awt.Color(linkColour);
} // end-method

// ==========================================================================

} // end-class
