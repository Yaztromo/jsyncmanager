// --------------------------------------------------------------------------
// The jSyncManager Project -- Source File.
// Copyright (c) 1998 - 2004 Brad BARCLAY <bbarclay@jsyncmanager.org>
// Copyright (c) Laurens M. Fridael <fridael@users.sourceforge.net>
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
//
// Portions of this class are taken from the JPluck project (http://jpluck.sf.net),
// and are licensed under the BSD license as follows:
// Redistribution and use in source and binary forms, with or without modification,
// are permitted provided that the following conditions are met:
//
// - Redistributions of source code must retain the above copyright notice,
// this list of conditions and the following disclaimer.
//
// - Redistributions in binary form must reproduce the above copyright notice,
// this list of conditions and the following disclaimer in the documentation
// and/or other materials provided with the distribution.
//
// - Neither the name of the JPluck Development Group nor the names of its
// contributors may be used to endorse or promote products derived from this
// software without specific prior written permission.
//
// THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS"
// AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE
// IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE
// ARE DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT OWNER OR CONTRIBUTORS BE
// LIABLE FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR 
// CONSEQUENTIAL DAMAGES (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF 
// SUBSTITUTE GOODS OR SERVICES; LOSS OF USE, DATA, OR PROFITS; OR BUSINESS 
// INTERRUPTION) HOWEVER CAUSED AND ON ANY THEORY OF LIABILITY, WHETHER IN 
// CONTRACT, STRICT LIABILITY, OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE) 
// ARISING IN ANY WAY OUT OF THE USE OF THIS SOFTWARE, EVEN IF ADVISED OF THE
// POSSIBILITY OF SUCH DAMAGE.
//
// --------------------------------------------------------------------------
// $Id: PluckerAbstractDataRecord.java,v 1.11 2005/02/11 20:10:46 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util.ExtApps.Plucker;

import org.jSyncManager.API.Protocol.Util.DLPRecord;
import org.jSyncManager.API.Protocol.Util.ParseException;
import org.jSyncManager.API.Tools.UnsignedByte;

import java.io.*;
import java.util.*;
import java.util.zip.*;

// ==========================================================================

/** An abstract parent class for all Plucker data record types.
  * This abstract class contains all of the code common to Plucker Data records.
  * <B>NOTE:</B> Portions of this class are taken from the JPluck project (http://jpluck.sf.net),
  * and are licensed under the BSD license.  See source for details.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2005/02/11 20:10:46 $.
  * @version $Revision: 1.11 $
  */
public abstract class PluckerAbstractDataRecord extends DLPRecord {
 
   public static final byte DATATYPE_PHTML               = 0;
   public static final byte DATATYPE_PHTML_COMPRESSED 	= 1;
   public static final byte DATATYPE_TBMP                = 2;
   public static final byte DATATYPE_TBMP_COMPRESSED     = 3;
   public static final byte DATATYPE_MAILTO              = 4;
   public static final byte DATATYPE_LINK_INDEX          = 5;
   public static final byte DATATYPE_LINKS               = 6;
   public static final byte DATATYPE_LINKS_COMPRESSED    = 7;
   public static final byte DATATYPE_BOOKMARKS           = 8;
   public static final byte DATATYPE_CATEGORY            = 9;
   public static final byte DATATYPE_METADATA            = 10;
   public static final byte DATATYPE_STYLE_SHEET         = 11;
   public static final byte DATATYPE_FONT_PAGE           = 12;
   public static final byte DATATYPE_TABLE               = 13;
   public static final byte DATATYPE_TABLE_COMPRESSED 	= 14;

   public static final byte RECORD_CONTINUED_FLAG = 1;
   
   public static final int PACKET_HEADER_SIZE = 8;

   /** A field to store the unique ID for this record.            */
   private char uniqueID;
   
   /** A field to store the number of paragraphs in this record.  */
   private char numParagraphs = 0;
   
   /** A field to store the decompressed size of the data.        */
   //private char decompressedDataSize;
   
   /** A field to store the type of record represented.           */
   private byte recordType;
   
   /** A field to store the flags for this record.                */
   private byte flags;
   
   /** A field to store a handle to the Index Record for the database containing this record.   */
   private PluckerIndexRecord indexRecord;

// ==========================================================================

/** PluckerAbstractDataRecord default constructor.
  */
public PluckerAbstractDataRecord() {
   super();
} // end-constructor

// --------------------------------------------------------------------------

/** Construct a new PluckerAbstractDataRecord object with the specified Index Record.
  * @param indexRec the Index Record associated with this record.
  */
public PluckerAbstractDataRecord(PluckerIndexRecord indexRec) {
   super();
   indexRecord = indexRec;
} // end-constructor

// --------------------------------------------------------------------------

/** Construct a new Plucker Abstract Data Record object from the contents of the specified DLPBlock object.
  * @param record a DLPBlock object as read from a Plucker database.
  * @param indexRec the Index Record associated with this record.
  */
public PluckerAbstractDataRecord(DLPRecord record, PluckerIndexRecord indexRec) throws ParseException {
   this.recordID=record.getRecordID();
   this.index=record.getIndex();
   this.recordSize=record.getRecordSize();
   this.attributes=record.getAttributes();
   this.category=record.getCategory();
   this.data=record.getData();
   indexRecord = indexRec;
   parseFields();
} // end-constructor

// ==========================================================================

/** Generate the raw data block from the existing fields.
  * This method will call generateData(int) in the subclass to
  * permit it to generate its data block.
  */
protected final synchronized void generateData() {
   // Get the data from the subclass
   byte[] header = generateHeaderBlock();
   byte[] temp = generateDataBlock();
   
   // Store the uncompressed size of the data
   int uncompressedSize = 0;
   int compressedSize = 0;
   boolean needNull = false;
   
   if (temp!=null) {
      uncompressedSize = temp.length;
   
      // Compress the data if necessary
      if (supportsCompression()) {
         switch (indexRecord.getCompressionType()) {
            case PluckerIndexRecord.ZLIB_COMPRESSION:  temp = PluckerAbstractDataRecord.zlibCompress(temp);
                                                      break;
                                                   
            case PluckerIndexRecord.DOC_COMPRESSION:   temp = PluckerAbstractDataRecord.docCompress(temp);
                                                      break;
                                                   
            case PluckerIndexRecord.NO_COMPRESSION:   //Do nothing
                                                      break;
                                                   
            default:                                  throw new RuntimeException("Unknown compression type: "+indexRecord.getCompressionType());
         } // end-switch
      } // end-if

      // Store the compressed size.
      compressedSize = temp.length;
      needNull = (compressedSize%2) == 1;
   } // end-if
      
   data = new byte[PACKET_HEADER_SIZE+(header==null?0:header.length)+compressedSize+(needNull?1:0)];
   int i=0;
   
   i = UnsignedByte.copyCharToByteArray(uniqueID, data, i);
   i = UnsignedByte.copyCharToByteArray(numParagraphs, data, i);
   i = UnsignedByte.copyCharToByteArray((char)uncompressedSize, data, i);
   data[i++] = getRecordType(indexRecord.getCompressionType()!=PluckerIndexRecord.NO_COMPRESSION);
   data[i++] = flags;

   // Copy in the header
   if (header!=null) {
      System.arraycopy(header, 0, data, i, header.length);
      i+=header.length;
   } // end-if
   
   // Copy in the data, if any.
   if (temp!=null) System.arraycopy(temp, 0, data, i, temp.length);

   // Ensure we end on an even offset, and add a byte if necessary.
   if (needNull) data[data.length-1]=0;
   
   // Done!
} // end-method

// --------------------------------------------------------------------------

/** Causes the sub-class to generate its data.
  * The subclass should <B>not</B> compress the data prior to returning it.
  * This will be done automatically by this parent class.
  * @return the data block for the subclass's data.
  */
protected abstract byte[] generateDataBlock();

// --------------------------------------------------------------------------

/** Causes the sub-class to generate its header.
  * @return the header block for the subclass.
  */
protected abstract byte[] generateHeaderBlock();

// --------------------------------------------------------------------------

/** Parse the data fields.
  * @return the reported decompressed size of the data.
  * @throws ParseException if the data cannot be parsed correctly.
  */
protected int parseHeaderFields() throws ParseException {
   int i = 0;
   uniqueID = UnsignedByte.unsignedBytes2Char(data[i++], data[i++]);
   numParagraphs = UnsignedByte.unsignedBytes2Char(data[i++], data[i++]);
   int recordSize = UnsignedByte.unsignedBytes2Char(data[i++], data[i++]);
   recordType = data[i++];
   flags = data[i++];
   
   return recordSize;
} // end-method

// --------------------------------------------------------------------------

/** Return a human-readable String representation of this memo record object.
  * @return a String representation of this memo record object.
  */
public String toString() {
   StringBuffer sb = new StringBuffer();
   String[] typeNames = {  "DATATYPE_PHTML", "DATATYPE_PHTML_COMPRESSED", "DATATYPE_TBMP",
                           "DATATYPE_TBMP_COMPRESSED", "DATATYPE_MAILTO", "DATATYPE_LINK_INDEX",
                           "DATATYPE_LINKS", "DATATYPE_LINKS_COMPRESSED", "DATATYPE_BOOKMARKS",
                           "DATATYPE_CATEGORY", "DATATYPE_METADATA", "DATATYPE_STYLE_SHEET",
                           "DATATYPE_FONT_PAGE", "DATATYPE_TABLE", "DATATYPE_TABLE_COMPRESSED" };
   
   sb.append("Unique ID:      ").append((int)uniqueID).append('\n');
   sb.append("Number of Paragraphs: ").append((int)numParagraphs).append('\n');
   sb.append("Type:                 ").append(typeNames[(int)getRecordType(indexRecord.getCompressionType()!=PluckerIndexRecord.NO_COMPRESSION)]).append('\n');
   
   sb.append("Flags:         ");
   
   if ((flags & RECORD_CONTINUED_FLAG) == RECORD_CONTINUED_FLAG) sb.append("RECORD_CONTINUED_FLAG ");
   
   sb.append('\n');
   return sb.toString();
} // end-method

// --------------------------------------------------------------------------

/** Retrieves the unique ID for this record.
  * @return the unique ID for this record.
  */
public char getUniqueID() {
   return uniqueID;
} // end-method

// --------------------------------------------------------------------------

/** Sets the unique ID for this record.
  * @param id the unique ID number for this record.
  */
public void setUniqueID(char id) {
   uniqueID = id;
} // end-method

// --------------------------------------------------------------------------

/** Retrieves the number of paragraphs for this record.
  * @return the number of paragraphs for this record.
  */
public char getNumParagraphs() {
   return numParagraphs;
} // end-method

// --------------------------------------------------------------------------

/** Sets the number of paragraphs for this record.
  * @param num the number of paragraphs for this record.
  */
protected void setNumParagraphs(char num) {
   numParagraphs = num;
} // end-method

// --------------------------------------------------------------------------

/** Retrieves the type of data in this record.
  * @return the type of data in this record.
  */
protected byte getRecordType() {
   return recordType;
} // end-method

// --------------------------------------------------------------------------

/** Tests to see whether or not the specified flag is set.
  * @param flag the flag to be tested.
  * @return <B>true</B> if the flag is set, <b>false</B> otherwise.
  */
public boolean testFlag(byte flag) {
   return (flags & flag) == flag;
} // end-method 

// --------------------------------------------------------------------------

/** Sets the specified flag.
  * @param flag the flag to be set.
  */
public void setFlag(byte flag) {
   flags|=flag;
} // end-method

// --------------------------------------------------------------------------

/** Clear (unset) the specified flag.
  * @param flag the flag to unset.
  */
public void clearFlag(byte flag) {
   if ((flags & flag) == flag) flags^=flag;
} // end-method

// --------------------------------------------------------------------------

/** Sets the index record associated with this record.
  * @param indexRec the index record to associate with this record.
  */
public void setIndexRecord(PluckerIndexRecord indexRec) {
   indexRecord = indexRec;
} // end-method

// --------------------------------------------------------------------------

/** Gets the index record associated with this record.
  * @return the index record associated with this record.
  */
public PluckerIndexRecord getIndexRecord() {
   return indexRecord;
} // end-method

// --------------------------------------------------------------------------

/** Tests to see if this record type can be compressed.
  * The default implementation simply returns <B>false</B>.
  * @return <B>true</B> if this type is permitted to be compressed, <B>false</B> otherwise.
  */

protected boolean supportsCompression() {
   return false;
} // end-method

// --------------------------------------------------------------------------

/** Retrieves the record type identifier for this record.
  * @param compressed set to <B>true</B> if this record is compressed, <B>false</B> otherwise.
  * @return the record ID for this record.
  */
protected abstract byte getRecordType(boolean compressed);

// --------------------------------------------------------------------------

/** Zlib compress the specified byte array.
  * @param data the byte arrray to Zlib compress.
  * @return the data in a Zlib compressed format.
  */
static byte[] zlibCompress(byte[] data) {
   Deflater def = new Deflater();
   def.setInput(data);
   def.finish();
   
   // Create a buffer of equal size to the input data for holding the compressed data.
   byte[] buffer = new byte[data.length];
   int compressedLength = def.deflate(buffer);
   
   // Narrow the buffer and return.
   byte[] ret = new byte[compressedLength];
   System.arraycopy(buffer, 0, ret, 0, compressedLength);
   
   return ret;
} // end-method

// --------------------------------------------------------------------------

/** Doc compress the specified byte array.
  * @param data the byte arrray to Doc compress.
  * @return the data in a Doc compressed format.
  */
static byte[] docCompress(byte[] data) {
   return compressDOC(data);
} // end-method

// --------------------------------------------------------------------------

/** Zlib decompress the specified byte array.
  * @param data the byte arrray to Zlib decompress.
  * @param uncompressedSize the number of bytes this data will be uncompressed.
  * @return the data in uncompressed format.
  */
static byte[] zlibDecompress(byte[] data, int uncompressedSize) throws DataFormatException {
   Inflater inf = new Inflater();
   
   inf.setInput(data, 0, data.length);
   byte[] buffer = new byte[uncompressedSize];
   int resultLength = inf.inflate(buffer);
   inf.end();
   
   if (resultLength<uncompressedSize) {
      // Narrow the array if necessary.
      byte[] ret = new byte[resultLength];
      System.arraycopy(buffer, 0, ret, 0, resultLength);
      buffer = ret;
   } // end-if
   
   return buffer;
} // end-method

// --------------------------------------------------------------------------

/** Doc decompress the specified byte array.
  * @param data the byte arrray to Doc decompress.
  * @return the data in uncompressed format.
  */
static byte[] docDecompress(byte[] data) {
   return decompressDOC(data);
} // end-method

// --------------------------------------------------------------------------

/** Compresses data using DOC compression.
  * @param data the data to be compressed.
  * @return the compressed data.
  */
private static byte[] compressDOC(byte[] data) {
   try {
      int remaining = data.length;
      int chunkCount = remaining / 4096 + (remaining % 4096 > 0 ? 1 : 0);
      ByteArrayOutputStream baos = new ByteArrayOutputStream();
      for (int i = 0; i < chunkCount; i++) {
         int length = (remaining < 4096 ? remaining : 4096);
         byte[] chunk = new byte[length];
         System.arraycopy(data, i * 4096, chunk, 0, length);
         baos.write(compressDOCChunk(chunk));
         remaining -= length;
      }
      return baos.toByteArray();
   } catch (IOException e) {
      // Should not occur
      throw new RuntimeException(e.getClass() + ": " + e.getMessage());
   } // end-catch
} // end-method

// --------------------------------------------------------------------------

private static byte[] compressDOCChunk(byte[] data) {
   ByteArrayOutputStream out = new ByteArrayOutputStream();
   for (int i = 0; i < data.length; i++) {
      int c = 0xff & data[i];
      int n = 0;
      if (i < data.length - 1) n = 0xff & data[i + 1];

      if (i > 2 && i < data.length - 3) {
         // First search for a pattern of 3 bytes
         int start = (i > 2047 ? i - 2047 : 0);
         int pos = findPattern(data, start, i - start);
         if (pos >= 0) {
            // We have pattern match here of at least 3 bytes
            int length = 3;
            while (  i + length < data.length 
                     && data[i + length] == data[pos + length] 
                     && pos + length < i 
                     && length < 10) length++;
            int distance = i - pos;
            int distanceLength = (distance << 3) | (length - 3);
            out.write(0x80 | (distanceLength >>> 8));
            out.write(distanceLength & 0xff);
            i += length - 1; // Skip bytes
            continue;
         } // end-if
      } // end-if
      
      // Collapse spaces into following characters
      if (c == ' ' && n >= 0x40 && n <= 0x7f) {
         out.write(n | 0x80);
         i += 1; // Skip next char
      } else if (c > 0x7f || (c >= 1 && c <= 8)) {
         // Start copy sequence
         int length = 1;
         // Find out how long the sequence should be
         for (int j = i + 1; j < data.length && j < i + 8; j++) {
            c = 0xff & data[j];
            if (c > 0x7f || (c >= 1 && c <= 8)) {
               length++;
            } else {
               break;
            } // end-if
         } // end-for
         
         out.write(length);
         out.write(data, i, length);
         i += length - 1; // Skip chars
      } else {
         // If we get here, we write the raw character
         out.write(c);
      } // end-if
   } // end-for
   
   return out.toByteArray();
} // end-method

// --------------------------------------------------------------------------

private static int findPattern(byte[] data, int offset, int length) {
   int end = offset + length - 3;
   int patternStart = offset + length;
   for (int i = end - 1; i >= offset; i--) {
      if (  data[i] == data[patternStart] 
            && data[i + 1] == data[patternStart + 1] 
            && data[i + 2] == data[patternStart + 2]) return i;
   } // end-for
        
   return -1;
} // end-method

// --------------------------------------------------------------------------

private static byte[] decompressDOC(byte[] data) {
   ByteArrayOutputStream baos = new ByteArrayOutputStream();
   for (int i = 0; i < data.length; i++) {
      int c = 0xFF & data[i];
      if (c > 0 && c < 9) {
         // Copy bytes
         baos.write(data, i + 1, c);
         i += c;
      } else if (c < 128) {
         // Raw byte
         baos.write(c);
      } else if (c >= 0xc0) {
         // Collapsed space-character sequence
         baos.write(32);
         baos.write(c & 0x7f);
      } else {
         // Copy sequence
         int d = 0xff & data[i + 1];
         int distanceLength = (c << 8) | d;
         int distance = (distanceLength & 0x3fff) >>> 3;
         int length = (distanceLength & 7) + 3;
         byte[] buf = baos.toByteArray();
         baos.write(buf, buf.length - distance, length);
         i += 1; // Skip  next char
      } // end-if
   } // end-for
   
   return baos.toByteArray();
} // end-method

// ==========================================================================

} // end-class
