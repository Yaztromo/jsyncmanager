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
// $Id: PluckerTextRecord.java,v 1.9 2005/02/11 20:10:46 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util.ExtApps.Plucker;

import org.jSyncManager.API.Protocol.Util.DLPRecord;
import org.jSyncManager.API.Protocol.Util.ParseException;
import org.jSyncManager.API.Tools.UnsignedByte;
import org.jSyncManager.API.Protocol.Util.ExtApps.Plucker.Paragraph.ParagraphData;

import java.util.*;

// ==========================================================================

/** 
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2005/02/11 20:10:46 $.
  * @version $Revision: 1.9 $
  */

public class PluckerTextRecord extends PluckerAbstractDataRecord {

   protected Vector paragraphs;

// ==========================================================================

/** PluckerTextRecord default constructor.
 */
public PluckerTextRecord() {
   super();
   paragraphs = new Vector();
} // end-constructor

// --------------------------------------------------------------------------

/** Construct a new PluckerTextRecord object with the specified Index Record.
  * @param indexRec the Index Record associated with this record.
  */
public PluckerTextRecord(PluckerIndexRecord indexRec) {
   super(indexRec);
   paragraphs = new Vector();
} // end-constructor

// --------------------------------------------------------------------------

/** Construct a new Metadata Record object from the contents of the specified DLPBlock object.
  * @param record a DLPBlock object as read from a Plucker database.
  * @param indexRec the Index Record associated with this record.
  */
public PluckerTextRecord(DLPRecord record, PluckerIndexRecord indexRec) throws ParseException {
   super(record, indexRec);
} // end-constructor

// ==========================================================================

/** Causes the sub-class to generate its data.
  * @return the data block for the subclass's data.
  */
protected byte[] generateDataBlock() {
   // Calculate the size of the return array
   int size = 0;  
   
   for(int j=0;j<paragraphs.size();j++) {
      size+=((ParagraphData)paragraphs.elementAt(j)).getSize();
   } // end-for
   
   byte[] ret = new byte[size];
   int i=0;
   
   for(int j=0;j<paragraphs.size();j++) {
      ParagraphData p = (ParagraphData)paragraphs.elementAt(j);
      i = p.writeAsBytes(ret, i);
   } // end-for

   return ret;
} // end-method

// --------------------------------------------------------------------------

/** Causes the sub-class to generate its header.
  * @return the header block for the subclass.
  */
protected byte[] generateHeaderBlock() {
   // Calculate the size of the return array
   int size = paragraphs.size()*4;
   
   setNumParagraphs((char)paragraphs.size());
   
   byte[] ret = new byte[size];
   int i=0;

   for(int j=0;j<paragraphs.size();j++) {
      ParagraphData p = (ParagraphData)paragraphs.elementAt(j);
      i = UnsignedByte.copyCharToByteArray((char)p.getSize(), ret, i);
      i = UnsignedByte.copyCharToByteArray(p.getAttributes(), ret, i);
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

   int nextOffset = PluckerAbstractDataRecord.PACKET_HEADER_SIZE;
   int startOfData = 4*super.getNumParagraphs()+PluckerAbstractDataRecord.PACKET_HEADER_SIZE;
   
   if (paragraphs==null) paragraphs = new Vector();
   
   for(int i=0;i<super.getNumParagraphs();i++) {
      paragraphs.addElement(new ParagraphData(UnsignedByte.unsignedBytes2Char(data[nextOffset++], data[nextOffset++]), UnsignedByte.unsignedBytes2Char(data[nextOffset++], data[nextOffset++])));
   } // end-for

   byte[] workingData = new byte[data.length - startOfData];
   System.arraycopy(data, startOfData, workingData, 0, workingData.length);
   
   // If the data is compressed, decompress it.
   if (getRecordType()==PluckerAbstractDataRecord.DATATYPE_PHTML_COMPRESSED) {
      try {
         if (getIndexRecord().getCompressionType() == PluckerIndexRecord.ZLIB_COMPRESSION) {
            workingData = PluckerAbstractDataRecord.zlibDecompress(workingData, decompressedDataSize);
         } else if (getIndexRecord().getCompressionType() == PluckerIndexRecord.DOC_COMPRESSION) {
            workingData = PluckerAbstractDataRecord.docDecompress(workingData);
         } // end-if
      } catch (java.util.zip.DataFormatException e) {
         throw new ParseException(e.toString());
      } // end-catch
   } // end-if

   // Start parsing this object.
   int i=0;
   
   for(int j=0;j<getNumParagraphs();j++) {
      ParagraphData p = (ParagraphData)paragraphs.elementAt(j);
      i = p.parseParagraphData(workingData, i);
   } // end-for
} // end-method

// --------------------------------------------------------------------------

/** Return a human-readable String representation of this memo record object.
  * @return a String representation of this memo record object.
  */
public String toString() {
   StringBuffer sb = new StringBuffer();

   setNumParagraphs((char)paragraphs.size());
   sb.append(super.toString());
   sb.append("Text Record contains "+paragraphs.size()+" paragraphs.");

   for (Enumeration e = paragraphs.elements();e.hasMoreElements();) {
      ParagraphData p = (ParagraphData)e.nextElement();
      sb.append(p.toString());
   } // end-for
   
   return sb.toString();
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
   if (compressed) return PluckerAbstractDataRecord.DATATYPE_PHTML_COMPRESSED;
   else return PluckerAbstractDataRecord.DATATYPE_PHTML;
} // end-if

// --------------------------------------------------------------------------

public ParagraphData getParagraphByIndex(int i) {
   return (ParagraphData)paragraphs.elementAt(i);
} // end-method

// --------------------------------------------------------------------------

public Enumeration getParagraphs() {
   return paragraphs.elements();
} // end-method

// --------------------------------------------------------------------------

public void addParagraph(ParagraphData paragraph) {
   paragraphs.addElement(paragraph);
} // end-method

// --------------------------------------------------------------------------

public void removeParagraph(ParagraphData paragraph) {
   paragraphs.removeElement(paragraph);
} // end-method

// --------------------------------------------------------------------------

public void removeParagraphByIndex(int index) {
   paragraphs.removeElementAt(index);
} // end-method

// --------------------------------------------------------------------------

/** Retrieves the number of paragraphs for this record.
  * @return the number of paragraphs for this record.
  */
public char getNumParagraphs() {
   return (char)paragraphs.size();
} // end-method

// --------------------------------------------------------------------------

/** Retrieves the total size of all paragraphs.
  * This method will return a total of the getSize() methods of all contained ParagraphData elements.
  * This is primarily useful to determine if the record requires splitting or not.
  * @return the total size of all paragraphs.
  */
public int getTotalParagraphSize() {
   int ret = 0;
   for(int i=0;i<paragraphs.size();i++) ret+=((ParagraphData)paragraphs.elementAt(i)).getSize();
   return ret;
} // end-method

// ==========================================================================

} // end-class
