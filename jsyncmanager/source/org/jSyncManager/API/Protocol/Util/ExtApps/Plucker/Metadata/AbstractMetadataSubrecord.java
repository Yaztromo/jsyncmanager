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
// $Id: AbstractMetadataSubrecord.java,v 1.3 2004/11/27 03:54:42 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util.ExtApps.Plucker.Metadata;

import org.jSyncManager.API.Tools.UnsignedByte;

import java.util.*;

// ==========================================================================

/** The Abstract Metadata Sub-record class.
  * This class is the abstract parent for all metadata subrecords.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2004/11/27 03:54:42 $.
  * @version $Revision: 1.3 $
  */  

public abstract class AbstractMetadataSubrecord {

   /** A constant denoting the character set subrecord type.               */
   public static final char CHARACTER_SET_SUBTYPE = 1;
   
   /** A constant denoting the exception character sets subtype.           */
   public static final char EXCEPTION_CHARSETS_SUBTYPE = 2;
   
   /** A constant denoting the owner ID subtype.                           */
   public static final char OWNER_ID_SUBTYPE = 3;
   
   /** A constant denoting the author subtype.                             */
   public static final char AUTHOR_SUBTYPE = 4;
   
   /** A constant denoting the title subtype.                              */
   public static final char TITLE_SUBTYPE = 5;
   
   /** A constant denoting the publication date subtype.                   */
   public static final char PUBLICATION_DATE_SUBTYPE = 6;
   
   /** A constrant denoting the size of the header block.                  */
   public static final int HEADER_SIZE = 4;

   /** A field used to store the type code for this sub-record.            */
   protected char typeCode;
   
   /** A field used to store the length (in words) of the data for this subrecord.
     */
   protected char length;
   
// ..........................................................................

   /** An inner class to permit returning an AbstratMetadataSubrecord and an index.
     */
   private static class ParserReturnType {
      AbstractMetadataSubrecord rec;
      int index;
      
      ParserReturnType(AbstractMetadataSubrecord r, int i) {
         rec = r;
         index = i;
      } // end-constructor
   } // end-inner-class
   
// ==========================================================================

/** The default constructor.
  */
protected AbstractMetadataSubrecord() {
   // Do nothing.
} // end-constructor

// ==========================================================================

/** A method for parsing the sub-record header.
  * @param data the byte array to parse from.
  * @param index the index of the start of this sub-record header.
  * @return the index of the next byte in the data array.
  */
protected final int parseSubrecordHeader(byte[] data, int index) {
   int i=index;
   typeCode = UnsignedByte.unsignedBytes2Char(data[i++], data[i++]);
   length = UnsignedByte.unsignedBytes2Char(data[i++], data[i++]);

   return i;
} // end-method

// --------------------------------------------------------------------------

/** A method for parsing the sub-records data.
  * @param data the byte array to parse from.
  * @param index the index of the start of this sub-record data.
  * @return the index of the next byte in the data array.
  */
protected abstract int parseSubrecordData(byte[] data, int index);

// --------------------------------------------------------------------------

/** Parses a set of metadata into a sub record type.
  * @param data the byte array to parse from.
  * @param index the index of the start of this sub-record data.
  * @return the index of the next byte in the data array.
  */
protected final int parseSubrecord(byte[] data, int index) {
   int i = parseSubrecordHeader(data, index);
   return parseSubrecordData(data, i);
} // end-method

// --------------------------------------------------------------------------

/** A method to retrieve the subrecord type at the specified index without parsing.
  * @param data the byte array to parse from.
  * @param index the index of the start of this sub-record data.
  * @return the sub-record type identifier.
  */  
private static final char getSubrecordType(byte[] data, int index) {
   return UnsignedByte.unsignedBytes2Char(data[index], data[index+1]);
} // end-method

// --------------------------------------------------------------------------

/** A method to parse the next sub-record from the supplied data array.
  * @param data the byte array to parse from.
  * @param index the index of the start of this sub-record data.
  * @return the sub-record instance parsed.
  */  
private static ParserReturnType parseSubrecordInstance(byte[] data, int index) {
   int i = index;
   char type = getSubrecordType(data, i);
   AbstractMetadataSubrecord ret;
   
   switch (type) {
      case CHARACTER_SET_SUBTYPE:         ret = new CharSetSubrecord();
                                          break;
      case EXCEPTION_CHARSETS_SUBTYPE:    ret = new ExceptionCharSetsSubrecord();
                                          break;
      case OWNER_ID_SUBTYPE:              ret = new OwnerIDSubrecord();
                                          break;
      case AUTHOR_SUBTYPE:                ret = new AuthorSubrecord();
                                          break;
      case TITLE_SUBTYPE:                 ret = new TitleSubrecord();
                                          break;
      case PUBLICATION_DATE_SUBTYPE:      ret = new PublicationDateSubrecord();
                                          break;
      default:                            throw new RuntimeException("An unknown Plucker Metadata type was encountered: "+type);
   } // end-switch

   i = ret.parseSubrecord(data, i);

   return new ParserReturnType(ret, i);
} // end-method

// --------------------------------------------------------------------------

/** A method to parse all of the sub-records in the supplied data array.
  * @param data the data byte array to be parsed.
  * @param numRecs the number of records to be parsed.
  * @return an array of AbstractMetadataSubrecords.
  */
public static AbstractMetadataSubrecord[] parseSubRecords(byte data[]) {
   int i=0;
   int parsed = 0;
   int numRecs = UnsignedByte.unsignedBytes2Char(data[i++], data[i++]);

   AbstractMetadataSubrecord[] ret = new AbstractMetadataSubrecord[numRecs];
   
   while(i<data.length && parsed < numRecs) {
      ParserReturnType r = parseSubrecordInstance(data, i);
      i=r.index;
      ret[parsed++] = r.rec;
   } // end-while
   
   return ret;
} // end-method

// --------------------------------------------------------------------------

/** A method to retrieve the sub-records in a Map.
  * @param data the data byte array to be parsed.
  * @return an Map of AbstractMetadataSubrecords.
  */
public static Map parseSubRecordsAsMap(byte data[]) {
   int i=0;
   int parsed = 0;
   HashMap ret = new HashMap();

   int numRecs = UnsignedByte.unsignedBytes2Char(data[i++], data[i++]);
   
   while(i<data.length && parsed < numRecs) {
      ParserReturnType r = parseSubrecordInstance(data, i);
      i=r.index;
      ret.put(new Integer(r.rec.typeCode), r.rec);
   } // end-while
   
   return ret;
} // end-method

// --------------------------------------------------------------------------

/** Gets the length of the data in this sub record.
  * @return the length of the data in this sub record, expressed in words.
  */
public abstract char getDataLength();

// --------------------------------------------------------------------------

/** Converts this sub-records header data to bytes.
  * @param data the array to insert the data into.
  * @param index the index to start writing into.
  * @return the next index in the byte array.
  */
protected final int generateHeaderBlock(byte[] data, int index) {
   int i = index;
   i = UnsignedByte.copyCharToByteArray(typeCode, data, i);
   i = UnsignedByte.copyCharToByteArray(getDataLength(), data, i);
   return i;
} // end-method

// --------------------------------------------------------------------------

/** Converts this sub-record to an array of bytes.
  * @return this sub-record as a byte array.
  */
public abstract byte[] generateSubrecordBlock();

// --------------------------------------------------------------------------

/** Expresses this object as a human-readable String.
  * @return this object as a human-readable String.
  */
public String toString() {
   StringBuffer sb = new StringBuffer();
   
   sb.append("Sub-Record Type:      ");
   
   switch (typeCode) {
      case CHARACTER_SET_SUBTYPE:         sb.append("CHARACTER_SET_SUBTYPE\n");
                                          break;
      case EXCEPTION_CHARSETS_SUBTYPE:    sb.append("EXCEPTION_CHARSETS_SUBTYPE\n");
                                          break;
      case OWNER_ID_SUBTYPE:              sb.append("OWNER_ID_SUBTYPE\n");
                                          break;
      case AUTHOR_SUBTYPE:                sb.append("AUTHOR_SUBTYPE\n");
                                          break;
      case TITLE_SUBTYPE:                 sb.append("TITLE_SUBTYPE\n");
                                          break;
      case PUBLICATION_DATE_SUBTYPE:      sb.append("PUBLICATION_DATE_SUBTYPE\n");
                                          break;
      default:                            sb.append("UNKNOWN\n");
   } // end-switch

   sb.append("Length:               ").append(getDataLength());
   
   return sb.toString();   
} // end-method

// --------------------------------------------------------------------------

/** Retrieves the type code for this sub record type.
  * @return the type code for this sub record type.
  */
public char getTypeCode() {
   return typeCode;
} // end-method

// ==========================================================================

} // end-abstract-class
