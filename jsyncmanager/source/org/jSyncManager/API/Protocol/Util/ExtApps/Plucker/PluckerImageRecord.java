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
// $Id: PluckerImageRecord.java,v 1.5 2004/12/16 03:21:01 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util.ExtApps.Plucker;

import org.jSyncManager.API.Protocol.Util.DLPRecord;
import org.jSyncManager.API.Protocol.Util.ParseException;
import org.jSyncManager.API.Tools.PalmDataTypes.AbstractBitmap;

import java.util.*;

// ==========================================================================

/** 
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2004/12/16 03:21:01 $.
  * @version $Revision: 1.5 $
  */

public class PluckerImageRecord extends PluckerAbstractDataRecord {

   /** A handle to the bitmap object.                       */
   protected AbstractBitmap bitmap = null;

// ==========================================================================

/** PluckerImageRecord default constructor.
 */
public PluckerImageRecord() {
   super();
} // end-constructor

// --------------------------------------------------------------------------

/** Construct a new PluckerImageRecord object with the specified Index Record.
  * @param indexRec the Index Record associated with this record.
  */
public PluckerImageRecord(PluckerIndexRecord indexRec) {
   super(indexRec);
} // end-constructor

// --------------------------------------------------------------------------

/** Construct a new Metadata Record object from the contents of the specified DLPBlock object.
  * @param record a DLPBlock object as read from a Plucker database.
  * @param indexRec the Index Record associated with this record.
  */
public PluckerImageRecord(DLPRecord record, PluckerIndexRecord indexRec) throws ParseException {
   super(record, indexRec);
} // end-constructor

// ==========================================================================

/** Causes the sub-class to generate its data.
  * @return the data block for the subclass's data.
  */
protected byte[] generateDataBlock() {
   return bitmap.getData();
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

   byte[] workingData = data;
   // If the data is compressed, decompress it.
   if (getRecordType()==PluckerAbstractDataRecord.DATATYPE_TBMP_COMPRESSED) {
      // The record data is compressed.  Decompress it first.
      byte[] temp = new byte[data.length - PluckerAbstractDataRecord.PACKET_HEADER_SIZE];
      System.arraycopy(data, PluckerAbstractDataRecord.PACKET_HEADER_SIZE, temp, 0, temp.length);
      
      try {
         if (getIndexRecord().getCompressionType() == PluckerIndexRecord.ZLIB_COMPRESSION) {
            workingData = PluckerAbstractDataRecord.zlibDecompress(temp, decompressedDataSize);
         } else if (getIndexRecord().getCompressionType() == PluckerIndexRecord.DOC_COMPRESSION) {
            workingData = PluckerAbstractDataRecord.docDecompress(temp);
         } // end-if
      } catch (java.util.zip.DataFormatException e) {
         throw new ParseException(e.toString());
      } // end-catch
   } // end-if

   // Start parsing this object.
   bitmap = AbstractBitmap.parseData(workingData);
} // end-method

// --------------------------------------------------------------------------

/** Return a human-readable String representation of this memo record object.
  * @return a String representation of this memo record object.
  */
public String toString() {
   return bitmap.toString();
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
   if (compressed) return PluckerAbstractDataRecord.DATATYPE_TBMP_COMPRESSED;
   else return PluckerAbstractDataRecord.DATATYPE_TBMP;
} // end-if

// --------------------------------------------------------------------------

/** Retrieves the bitmap contained within this record.
  * @return the bitmap contained within this record, as an AbstractBitmap instance.
  */
public AbstractBitmap getBitmap() {
   return bitmap;
} // end-method

// --------------------------------------------------------------------------

/** Sets the bitmapped data in this record.
  * @param img the bitmapped image for this record.
  */
public void setBitmap(AbstractBitmap img) {
   bitmap = img;
} // end-method
 
// ==========================================================================

} // end-class
