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
// $Id: PluckerMetadataRecord.java,v 1.4 2005/01/05 22:19:18 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util.ExtApps.Plucker;

import org.jSyncManager.API.Protocol.Util.DLPRecord;
import org.jSyncManager.API.Protocol.Util.ParseException;
import org.jSyncManager.API.Protocol.Util.ExtApps.Plucker.Metadata.*;
import org.jSyncManager.API.Tools.UnsignedByte;

import java.util.*;

// ==========================================================================

/** 
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2005/01/05 22:19:18 $.
  * @version $Revision: 1.4 $
  */

public class PluckerMetadataRecord extends PluckerAbstractDataRecord {

   /** A map containing all of the Plucker document metadata.     */
   protected Map metadataMap;

// ==========================================================================

/** PluckerMetadataRecord default constructor.
 */
public PluckerMetadataRecord() {
   super();
   metadataMap = new HashMap();
} // end-constructor

// --------------------------------------------------------------------------

/** Construct a new PluckerMetadataRecord object with the specified Index Record.
  * @param indexRec the Index Record associated with this record.
  */
public PluckerMetadataRecord(PluckerIndexRecord indexRec) {
   super(indexRec);
   metadataMap = new HashMap();
} // end-constructor

// --------------------------------------------------------------------------

/** Construct a new Metadata Record object from the contents of the specified DLPBlock object.
  * @param record a DLPBlock object as read from a Plucker database.
  * @param indexRec the Index Record associated with this record.
  */
public PluckerMetadataRecord(DLPRecord record, PluckerIndexRecord indexRec) throws ParseException {
   super(record, indexRec);
} // end-constructor

// ==========================================================================

/** Causes the sub-class to generate its data.
  * @return the data block for the subclass's data.
  */
protected byte[] generateDataBlock() {
   // Calculate the size of the return array
   int size = 0;  
   int numRecs = metadataMap.size();
   
   for(Iterator keys = metadataMap.keySet().iterator();keys.hasNext();) {
      Character nextKey = (Character)keys.next();
      size+=((AbstractMetadataSubrecord)metadataMap.get(nextKey)).getDataLength()*2+AbstractMetadataSubrecord.HEADER_SIZE;
   } // end-for
   
   int i=0;
   size+=2;
   byte[] ret = new byte[size];

   i = UnsignedByte.copyCharToByteArray((char)numRecs, ret, i);

   for(Iterator keys = metadataMap.keySet().iterator();keys.hasNext();) {
      Character nextKey = (Character)keys.next();
      byte[] temp = ((AbstractMetadataSubrecord)metadataMap.get(nextKey)).generateSubrecordBlock();
      System.arraycopy(temp, 0, ret, i, temp.length);
      i+=temp.length;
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
   byte[] temp = new byte[data.length-PluckerAbstractDataRecord.PACKET_HEADER_SIZE];
   System.arraycopy(data, PluckerAbstractDataRecord.PACKET_HEADER_SIZE, temp, 0, temp.length);
   
   metadataMap = AbstractMetadataSubrecord.parseSubRecordsAsMap(temp);
   if(metadataMap == null) System.out.println("Metadata Map is null!");
} // end-method

// --------------------------------------------------------------------------

/** Return a human-readable String representation of this memo record object.
  * @return a String representation of this memo record object.
  */
public String toString() {
   StringBuffer sb = new StringBuffer();

   for(Iterator keys = metadataMap.keySet().iterator();keys.hasNext();) {
      Character nextKey = (Character)keys.next();
      sb.append(metadataMap.get(nextKey).toString());
   } // end-for
   
   sb.append('\n');
   
   return sb.toString();
} // end-method

// --------------------------------------------------------------------------

/** Retrieves the record type identifier for this record.
  * @param compressed set to <B>true</B> if this record is compressed, <B>false</B> otherwise.
  * @return the record ID for this record.
  */
protected byte getRecordType(boolean compressed) {
   return PluckerAbstractDataRecord.DATATYPE_METADATA;
} // end-if

// --------------------------------------------------------------------------

/** Retrieves the specified sub-record object by type.
  * For a list of types, see the AbstractMetadataSubrecord class.
  * @see org.jSyncManager.API.Protocol.Util.ExtApps.Plucker.Metadata.AbstractMetadataSubrecord
  * @param type the type of the sub-record.
  * @return the AbstractMetadataSubrecord requested, or null if the requested type isn't available.
  */
public AbstractMetadataSubrecord getSubRecord(char type) {
   return (AbstractMetadataSubrecord)metadataMap.get(new Character(type));
} // end-method

// --------------------------------------------------------------------------

/** Adds the specified metadata sub-record to the metadata.
  * @param subrec the sub-record to be added.
  */
public void addSubRecord(AbstractMetadataSubrecord subrec) {
   char type = subrec.getTypeCode();
   metadataMap.put(new Character(type), subrec);
} // end-method

// --------------------------------------------------------------------------

/** Removes the specified sub-record type from this metadata instance.
  * @param type the sub record type to be removed.
  */
public void removeSubRecord(char type) {
   metadataMap.remove(new Character(type));
} // end-method

// ==========================================================================

} // end-class
