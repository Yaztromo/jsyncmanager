// --------------------------------------------------------------------------
// The jSyncManager Project -- Source File.
// Copyright (c) 1998 - 2003 Brad BARCLAY <bbarclay@jsyncmanager.org>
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
// $Id: AddressDBCSV.java,v 1.9 2003/04/23 00:22:51 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util.StdApps;

import java.io.*;
import org.jSyncManager.API.Protocol.Util.JSCSVCell;
import org.jSyncManager.API.Protocol.Util.DLPRecordCSV;
import org.jSyncManager.API.Protocol.Util.StdApps.*;

// ==========================================================================

/** This is a synchronization JConduit for the AddressDB database.
 * @see org.jSyncManager.API.Protocol.Util.JSCSVCell
 * @see org.jSyncManager.API.Protocol.Util.JSCSVDocument
 * @see org.jSyncManager.API.Protocol.Util.DLPRecordCSV
 */
public class AddressDBCSV extends DLPRecordCSV {
    /** Name of the CSV record type. */
   public static String CSVNAME = "jSyncManagerAddressDB";
   /** AddressRecord for this CSV conversion. */   
   public transient AddressRecord record = null;
   private transient int phone_title_ctr = 0;
   private transient int phone_ctr = 0;
   private transient int custom_ctr = 0;

   private final static int typelist[] = {
      JSCSVCell.STRING, 
      JSCSVCell.STRING, 
      JSCSVCell.STRING, 
      JSCSVCell.STRING, 
      JSCSVCell.STRING, 
      JSCSVCell.STRING, 
      JSCSVCell.STRING, 
      JSCSVCell.STRING, 
      JSCSVCell.STRING, 
      JSCSVCell.STRING, 
      JSCSVCell.STRING, 
      JSCSVCell.STRING, 
      JSCSVCell.STRING, 
      JSCSVCell.STRING, 
      JSCSVCell.INT, 
      JSCSVCell.INT, 
      JSCSVCell.INT, 
      JSCSVCell.INT, 
      JSCSVCell.INT, 
      JSCSVCell.STRING, 
      JSCSVCell.STRING, 
      JSCSVCell.STRING, 
      JSCSVCell.STRING, 
      JSCSVCell.STRING, 
      JSCSVCell.INT 
   };
    
   private static String titles[] = {
      "surname", 
      "givenname", 
      "title", 
      "address", 
      "city", 
      "province", 
      "country", 
      "postal", 
      "company", 
      "phone1", 
      "phone2", 
      "phone3", 
      "phone4", 
      "phone5", 
      "phoneField1", 
      "phoneField2", 
      "phoneField3", 
      "phoneField4", 
      "phoneField5", 
      "customfield1", 
      "customfield2", 
      "customfield3", 
      "customfield4", 
      "note", 
      "displayforlist", 
   };

// ==========================================================================
    
   /** Create new AddressDBScanner. */
public AddressDBCSV()  {
   super();
} // end-constructor

// --------------------------------------------------------------------------
    
/** Create new AddressDBScanner with AddressRecord given.
 * @param rec AddressRecord
 */
public AddressDBCSV(AddressRecord rec)  {
   this.record = rec;
} // end-constructor

// --------------------------------------------------------------------------
    
/** Create new AddressDBScanner from File.
 * @param document CSV Document file
 * @throws IOException IOException thrown
 */
public AddressDBCSV(File document) throws java.io.IOException {
   super(document);
} // end-constructor

// --------------------------------------------------------------------------
    
/** Create new AddressDBScanner with InputStreamReader stream.
 * @param inputfile InputStreamReader input
 * @throws IOException IOException thrown
 */
public AddressDBCSV(InputStreamReader inputfile) throws java.io.IOException {
   super(inputfile);
   readDocument(inputfile);
} // end-constructor

// ==========================================================================
    
/** Insert column types from AddressRecord for CSV conversion and output.
 * @param rec AddressRecord input
 * @return Number of columns in record
 */
public int insertTypes(AddressRecord rec) {
   record = rec;
   int col = 0;

   col = super.insertTypes(this.record);
       
   for (int i = 0; i < typelist.length; i++) {
      setElementAt(new JSCSVCell(typelist[i]), DATATYPE_ROW, col++);
   }
   return col;
} // end-method

// --------------------------------------------------------------------------
    
/** Insert titles
 * @param rec AddressRecord
 * @return Number of columns in titles
 */
public int insertTitles(AddressRecord rec) {
   record = rec;
   int col = 0;
        
   col = super.insertTitles(this.record);

   for (int i = 0; i < titles.length; i++) {
      setElementAt(new JSCSVCell(titles[i]), TITLE_ROW, col++);
   }
        
   return col;
} // end-method

// --------------------------------------------------------------------------
    
/** Insert record into database
 * @param rec AddressRecord
 */
public void insertRecord(AddressRecord rec) {
   this.record = rec;
   int col = 0;

   insertTitles(record);
   insertTypes(record);
        
   int row = getDocument().size();
        
   // Insert DLPRecord
   col = super.insertRecord(this.record);
        
   if (record.checkFlags(AddressRecord.SURNAME_FLAG)) {
      setElementAt(new JSCSVCell(record.getSurname()), row, col++);
   } else {
      setElementAt(new JSCSVCell(""), row, col++);
   }
   if (record.checkFlags(AddressRecord.GIVENNAME_FLAG)) {
      setElementAt(new JSCSVCell(record.getGivenName()), row, col++);
   } else {
      setElementAt(new JSCSVCell(""), row, col++);
   }
   if (record.checkFlags(AddressRecord.TITLE_FLAG)) {
      setElementAt(new JSCSVCell(record.getTitle()), row, col++);
   } else {
      setElementAt(new JSCSVCell(""), row, col++);
   }
   if (record.checkFlags(AddressRecord.ADDRESS_FLAG)) {
      setElementAt(new JSCSVCell(record.getAddress()), row, col++);
   } else {
      setElementAt(new JSCSVCell(""), row, col++);
   }
   if (record.checkFlags(AddressRecord.CITY_FLAG)) {
      setElementAt(new JSCSVCell(record.getCity()), row, col++);
   } else {
      setElementAt(new JSCSVCell(""), row, col++);
   }
   if (record.checkFlags(AddressRecord.PROVINCE_FLAG)) {
      setElementAt(new JSCSVCell(record.getProvince()), row, col++);
   } else {
      setElementAt(new JSCSVCell(""), row, col++);
   }
   if (record.checkFlags(AddressRecord.COUNTRY_FLAG)) {
      setElementAt(new JSCSVCell(record.getCountry()), row, col++);
   } else {
      setElementAt(new JSCSVCell(""), row, col++);
   }
   if (record.checkFlags(AddressRecord.POSTALCODE_FLAG)) {
      setElementAt(new JSCSVCell(record.getPostalCode()), row, col++);
   } else {
      setElementAt(new JSCSVCell(""), row, col++);
   }
   if (record.checkFlags(AddressRecord.COMPANY_FLAG)) {
      setElementAt(new JSCSVCell(record.getCompany()), row, col++);
   } else {
      setElementAt(new JSCSVCell(""), row, col++);
   }
   if (record.checkFlags(AddressRecord.PHONE1_FLAG)) {
      setElementAt(new JSCSVCell(record.getPhones(0)), row, col++);
   } else {
      setElementAt(new JSCSVCell(""), row, col++);
   }
   if (record.checkFlags(AddressRecord.PHONE2_FLAG)) {
      setElementAt(new JSCSVCell(record.getPhones(1)), row, col++);
   } else {
      setElementAt(new JSCSVCell(""), row, col++);
   }
   if (record.checkFlags(AddressRecord.PHONE3_FLAG)) {
      setElementAt(new JSCSVCell(record.getPhones(2)), row, col++);
   } else {
      setElementAt(new JSCSVCell(""), row, col++);
   }
   if (record.checkFlags(AddressRecord.PHONE4_FLAG)) {
      setElementAt(new JSCSVCell(record.getPhones(3)), row, col++);
   } else {
      setElementAt(new JSCSVCell(""), row, col++);
   }
   if (record.checkFlags(AddressRecord.PHONE5_FLAG)) {
      setElementAt(new JSCSVCell(record.getPhones(4)), row, col++);
   } else {
      setElementAt(new JSCSVCell(""), row, col++);
   }
   for (int i = 0; i < AddressRecord.MAX_PHONES; i++) {
      setElementAt(new JSCSVCell(record.getPhoneField(i)), row, col++);
   }
   if (record.checkFlags(AddressRecord.CUSTOM1_FLAG)) {
      setElementAt(new JSCSVCell(record.getCustomField(0)), row, col++);
   } else {
      setElementAt(new JSCSVCell(""), row, col++);
   }
   if (record.checkFlags(AddressRecord.CUSTOM2_FLAG)) {
      setElementAt(new JSCSVCell(record.getCustomField(1)), row, col++);
   } else {
      setElementAt(new JSCSVCell(""), row, col++);
   }
   if (record.checkFlags(AddressRecord.CUSTOM3_FLAG)) {
      setElementAt(new JSCSVCell(record.getCustomField(2)), row, col++);
   } else {
      setElementAt(new JSCSVCell(""), row, col++);
   }
   if (record.checkFlags(AddressRecord.CUSTOM4_FLAG)) {
      setElementAt(new JSCSVCell(record.getCustomField(3)), row, col++);
   } else {
      setElementAt(new JSCSVCell(""), row, col++);
   }
   if (record.checkFlags(AddressRecord.NOTE_FLAG)) {
      setElementAt(new JSCSVCell(record.getNote()), row, col++);
   } else {
      setElementAt(new JSCSVCell(""), row, col++);
   }
   setElementAt(new JSCSVCell(record.getDisplayForList()), row, col++);
} // end-method

// --------------------------------------------------------------------------
    
/** Scan through JSCSVDocument document.
 * @param inputfile InputStreamReader
 * @throws IOException IOException
 */
public void readDocument(InputStreamReader inputfile) throws java.io.IOException {
   super.readDocument(inputfile);
} // end-method

// ==========================================================================

} // end-class

