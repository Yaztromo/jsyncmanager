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
// $Id: AddressRecord.java,v 3.10 2004/10/29 15:54:42 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util.StdApps;

import org.jSyncManager.API.Protocol.Util.DLPRecord;
import org.jSyncManager.API.Protocol.Util.ParseException;

import org.jSyncManager.API.Tools.*;

// ==========================================================================

/** A class to represent the structure and data of a record from the Address handheld application.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2004/10/29 15:54:42 $.
  * @version $Revision: 3.10 $
  */
public class AddressRecord extends DLPRecord {
   /** The maximum number of phone/fax/mobile/e-mail fields.               */
   public static final int MAX_PHONES = 5;

   /** The maximum number of custom fields allowed.                        */
   public static final int MAX_CUSTOMFIELDS = 4;

   /** The maximum number of data flags allowed.                           */
   public static final int MAX_DATAFLAGS = 32;

   /** The maximum number of phone labels allowed.                         */
   public static final int MAX_PHONELABELS = 8;
   
   private static java.util.ResourceBundle resJSyncManResources = java.util.ResourceBundle.getBundle("org.jSyncManager.API.Resources.Text.JSyncManAPIResources");
   private String surname = null;
   private String givenName = null;
   private String title = null;
   private String company = null;
   private java.lang.String[] phones = new String[MAX_PHONES];
   private String address = null;
   private String city = null;
   private String province = null;
   private String postalCode = null;
   private String country = null;
   private java.lang.String[] customFields = new String[MAX_CUSTOMFIELDS];
   private String note = null;
   //private boolean[] dataFlags = new boolean[MAX_DATAFLAGS];
   private int contentFlags = 0;
   private int displayForList = 0;
   private int[] phoneFieldOrders = new int[MAX_PHONES];

   // Record flags
   // Note:  the first 13 bits are currently unused.

   /** A flag to denote that a note is present in this record.                */
   public static final int NOTE_FLAG         =   0x00040000;

   /** A flag to denote that the 1st Custom field is present in this record.  */
   public static final int CUSTOM1_FLAG      =   0x00004000;

   /** A flag to denote that the 2nd Custom field is present in this record.  */
   public static final int CUSTOM2_FLAG      =   0x00008000;

   /** A flag to denote that the 3rd Custom field is present in this record.  */
   public static final int CUSTOM3_FLAG      =   0x00010000;

   /** A flag to denote that the 4th Custom field is present in this record.  */
   public static final int CUSTOM4_FLAG      =   0x00020000;

   /** A flag to denote that a title (honourific) is present in this record.  */
   public static final int TITLE_FLAG        =   0x00002000;

   /** A flag to denote that a country is present in this record.             */
   public static final int COUNTRY_FLAG      =   0x00001000;

   /** A flag to denote that a postal code is present in this record.         */
   public static final int POSTALCODE_FLAG   =   0x00000800;

   /** A flag to denote that a province/state is present is this record.      */
   public static final int PROVINCE_FLAG     =   0x00000400;

   /** A flag to denote that a cite is present is this record.                */
   public static final int CITY_FLAG         =   0x00000200;

   /** A flag to denote that an address is present in this record.            */
   public static final int ADDRESS_FLAG      =   0x00000100;

   /** A flag to denote that phone entry #1 is present in this record.        */
   public static final int PHONE1_FLAG       =   0x00000008;

   /** A flag to denote that phone entry #2 is present in this record.        */
   public static final int PHONE2_FLAG       =   0x00000010;

   /** A flag to denote that phone entry #3 is present in this record.        */
   public static final int PHONE3_FLAG       =   0x00000020;

   /** A flag to denote that phone entry #4 is present in this record.        */
   public static final int PHONE4_FLAG       =   0x00000040;

   /** A flag to denote that phone entry #5 is present in this record.        */
   public static final int PHONE5_FLAG       =   0x00000080;

   /** A flag to denote that a company name is present in this record.        */
   public static final int COMPANY_FLAG      =   0x00000004;

   /** A flag to denote that a given name is present in this record.          */
   public static final int GIVENNAME_FLAG    =   0x00000002;

   /** A flag to denote that a sur/family name is present in this record.     */
   public static final int SURNAME_FLAG      =   0x00000001;

   // Phone field label entry values

   /** Denotes that this phone field is a work telephone number.              */
   public static final int WORK_LABEL     = 0;

   /** Denotes that this phone field is a home telephone number.              */
   public static final int HOME_LABEL     = 1;

   /** Denotes that this phone field is a facsimilie (fax) telephone number.  */
   public static final int FAX_LABEL      = 2;

   /** Denotes that this phone field is an "other" phone number.              */
   public static final int OTHER_LABEL    = 3;

   /** Denotes that this phone field is an e-mail address.                    */
   public static final int EMAIL_LABEL    = 4;

   /** Denotes that this phone field is a "main" telephone number.            */
   public static final int MAIN_LABEL     = 5;

   /** Denotes that this phone field is a pager telephone number.             */
   public static final int PAGER_LABEL    = 6;

   /** Denotes that this phone field is a mobile/cellular telephone number.   */
   public static final int MOBILE_LABEL   = 7;

// ==========================================================================

/** Construct a new, empty address record with null/default values.
  */
public AddressRecord() {
} // end-constructor

// --------------------------------------------------------------------------

/** Construct a new Address Record object based on the provided record input from the handheld.
  * @param record a DLPRecord object containing an Address record byte array.
  */
public AddressRecord(DLPRecord record) throws ParseException {
   this.recordID=record.getRecordID();
   this.index=record.getIndex();
   this.recordSize=record.getRecordSize();
   this.attributes=record.getAttributes();
   this.category=record.getCategory();
   this.data=record.getData();
   parseFields();
} // end-constructor

// --------------------------------------------------------------------------

/** Check flags input integer and return whether the flags are set or not.
  * @param flags the flag to test.
  * @return <b>true</b> if this flag is set, <b>false</b> otherwise.
  */
public boolean checkFlags(int flags) {
   return (contentFlags&flags) > 0;
} // end-method

// --------------------------------------------------------------------------

/** This method allows for the manual setting of the contents bitmap for this address record.
  * The content bitmap is used to flag which elements of an address record are present in this
  * record.  When converting this object to a PalmOS-compatible buffer, elements flagged in the
  * bitmap will be included, while those not flagged are ignored.
  * If value == <B>true</B>, all flags are set to 1 (<B>true</B>) in contentFlags, otherwise 
  * they are are set to 0 (<B>false</B>).
  * @param flags the flags which should be set / reset
  * @param value Boolean value of flags to be set / reset. (<B>true</B> -> set, <B>false</B> -> reset).
  */
public void setFlags(int flags, boolean value) {
   if (value) { 
      contentFlags |= flags;
   } else {
      contentFlags &= ~flags;
   }
} // end-method

// --------------------------------------------------------------------------

/** Generates a byte array representation of this object, storing it in this objects
  * data byte array.
  * @see AddressRecord#data
  */
protected synchronized void generateData() {
   // Generate the byte data array from the data contained within this class
   // First, determine the size of the byte array
   int size=9;      // 9 bytes for the header data
   int i=0;

   if (checkFlags(SURNAME_FLAG)) size+=surname.length()+1;
   if (checkFlags(GIVENNAME_FLAG)) size+=givenName.length()+1;
   if (checkFlags(COMPANY_FLAG)) size+=company.length()+1;
   if (checkFlags(PHONE1_FLAG)) size+=phones[0].length()+1;
   if (checkFlags(PHONE2_FLAG)) size+=phones[1].length()+1;
   if (checkFlags(PHONE3_FLAG)) size+=phones[2].length()+1;
   if (checkFlags(PHONE4_FLAG)) size+=phones[3].length()+1;
   if (checkFlags(PHONE5_FLAG)) size+=phones[4].length()+1;
   if (checkFlags(ADDRESS_FLAG)) size+=address.length()+1;
   if (checkFlags(CITY_FLAG)) size+=city.length()+1;
   if (checkFlags(PROVINCE_FLAG)) size+=province.length()+1;
   if (checkFlags(POSTALCODE_FLAG)) size+=postalCode.length()+1;
   if (checkFlags(COUNTRY_FLAG)) size+=country.length()+1;
   if (checkFlags(TITLE_FLAG)) size+=title.length()+1;
   if (checkFlags(CUSTOM1_FLAG)) size+=customFields[0].length()+1;
   if (checkFlags(CUSTOM2_FLAG)) size+=customFields[1].length()+1;
   if (checkFlags(CUSTOM3_FLAG)) size+=customFields[2].length()+1;
   if (checkFlags(CUSTOM4_FLAG)) size+=customFields[3].length()+1;
   if (checkFlags(NOTE_FLAG)) size+=note.length()+1;

   data=new byte[size];
   
   // Next, add in the two bitmapped fields
   data[i++]=0;
   data[i++]=(byte)((displayForList << 4) | (byte)phoneFieldOrders[4]);
   data[i++]=(byte)((phoneFieldOrders[3] << 4) | (byte)phoneFieldOrders[2]);
   data[i++]=(byte)((phoneFieldOrders[1] << 4) | (byte)phoneFieldOrders[0]);

   i = UnsignedByte.copyIntToByteArray(contentFlags, data, i);

   // Add in a null (for byte alignment)
   data[i++]=0;
   
   // Finally, add in the fields
   if (checkFlags(SURNAME_FLAG)) {
      byte[] temp=surname.getBytes();
      System.arraycopy(temp, 0, data, i, temp.length);
      i+=temp.length;
      data[i++]=0;
   }
      
   if (checkFlags(GIVENNAME_FLAG)) {
      byte[] temp=givenName.getBytes();
      System.arraycopy(temp, 0, data, i, temp.length);
      i+=temp.length;
      data[i++]=0;
   }

   if (checkFlags(COMPANY_FLAG)) {
      data[8]=(byte)i;         // Offset to the company field
      byte[] temp=company.getBytes();
      System.arraycopy(temp, 0, data, i, temp.length);
      i+=temp.length;
      data[i++]=0;
   }

   if (checkFlags(PHONE1_FLAG)) {
      byte[] temp=phones[0].getBytes();
      System.arraycopy(temp, 0, data, i, temp.length);
      i+=temp.length;
      data[i++]=0;
   }

   if (checkFlags(PHONE2_FLAG)) {
      byte[] temp=phones[1].getBytes();
      System.arraycopy(temp, 0, data, i, temp.length);
      i+=temp.length;
      data[i++]=0;
   }

   if (checkFlags(PHONE3_FLAG)) {
      byte[] temp=phones[2].getBytes();
      System.arraycopy(temp, 0, data, i, temp.length);
      i+=temp.length;
      data[i++]=0;
   }

   if (checkFlags(PHONE4_FLAG)) {
      byte[] temp=phones[3].getBytes();
      System.arraycopy(temp, 0, data, i, temp.length);
      i+=temp.length;
      data[i++]=0;
   }

   if (checkFlags(PHONE5_FLAG)) {
      byte[] temp=phones[4].getBytes();
      System.arraycopy(temp, 0, data, i, temp.length);
      i+=temp.length;
      data[i++]=0;
   }

   if (checkFlags(ADDRESS_FLAG)) {
      byte[] temp=address.getBytes();
      System.arraycopy(temp, 0, data, i, temp.length);
      i+=temp.length;
      data[i++]=0;
   }

   if (checkFlags(CITY_FLAG)) {
      byte[] temp=city.getBytes();
      System.arraycopy(temp, 0, data, i, temp.length);
      i+=temp.length;
      data[i++]=0;
   }

   if (checkFlags(PROVINCE_FLAG)) {
      byte[] temp=province.getBytes();
      System.arraycopy(temp, 0, data, i, temp.length);
      i+=temp.length;
      data[i++]=0;
   }

   if (checkFlags(POSTALCODE_FLAG)) {
      byte[] temp=postalCode.getBytes();
      System.arraycopy(temp, 0, data, i, temp.length);
      i+=temp.length;
      data[i++]=0;
   }

   if (checkFlags(COUNTRY_FLAG)) {
      byte[] temp=country.getBytes();
      System.arraycopy(temp, 0, data, i, temp.length);
      i+=temp.length;
      data[i++]=0;
   }

   if (checkFlags(TITLE_FLAG)) {
      byte[] temp=title.getBytes();
      System.arraycopy(temp, 0, data, i, temp.length);
      i+=temp.length;
      data[i++]=0;
   }

   if (checkFlags(CUSTOM1_FLAG)) {
      byte[] temp=customFields[0].getBytes();
      System.arraycopy(temp, 0, data, i, temp.length);
      i+=temp.length;
      data[i++]=0;
   }

   if (checkFlags(CUSTOM2_FLAG)) {
      byte[] temp=customFields[1].getBytes();
      System.arraycopy(temp, 0, data, i, temp.length);
      i+=temp.length;
      data[i++]=0;
   }

   if (checkFlags(CUSTOM3_FLAG)) {
      byte[] temp=customFields[2].getBytes();
      System.arraycopy(temp, 0, data, i, temp.length);
      i+=temp.length;
      data[i++]=0;
   }

   if (checkFlags(CUSTOM4_FLAG)) {
      byte[] temp=customFields[3].getBytes();
      System.arraycopy(temp, 0, data, i, temp.length);
      i+=temp.length;
      data[i++]=0;
   }

   if (checkFlags(NOTE_FLAG)) {
      byte[] temp=note.getBytes();
      System.arraycopy(temp, 0, data, i, temp.length);
      i+=temp.length;
      data[i++]=0;
   }
   
} // end-method

// --------------------------------------------------------------------------

/** Gets the address information from this record, if present.
  * If address data is not present, null will be returned.
  * @return the information from the address field, or null if it's not present.
  */
public String getAddress() {
   return address;
} // end-method

// --------------------------------------------------------------------------

/** Gets the city information from this record, if present.
  * If city data is not present, null will be returned.
  * @return the information from the city field, or null if it's not present.
  */
public String getCity() {
   return city;
} // end-method

// --------------------------------------------------------------------------

/** Gets the company information from this record, if present.
  * If company data is not present, null will be returned.
  * @return the information from the company field, or null if it's not present.
  */
public String getCompany() {
   return company;
} // end-method

// --------------------------------------------------------------------------

/** Gets the country information from this record, if present.
  * If country data is not present, null will be returned.
  * @return the information from the country field, or null if it's not present.
  */
public String getCountry() {
   return country;
} // end-method

// --------------------------------------------------------------------------

/** Gets the specified custom field information from this record, if present.
  * If the specified custom field data is not present, null will be returned.
  * @param i the custom field to retreive data from.
  * @return the information from the specified custom field, or null if it's not present.
  */
public java.lang.String getCustomField(int i) {
   return customFields[i];
} // end-method

// --------------------------------------------------------------------------

/** Gets the custom field information from this record, if present.
  * @return the custom field information from this record, if present.
  */
public java.lang.String[] getCustomFields() {
   return customFields;
} // end-method

// --------------------------------------------------------------------------

/** Returns the value of the "Display For List" flagset.
  * This flagset is used to determine which fields should be displayed as a part of the phone list.
  * @return the value of the "Display For List" flagset.
  */
public int getDisplayForList() {
   return displayForList;
} // end-method

// --------------------------------------------------------------------------

/** Gets the given (first) name information from this record, if present.
  * If given name data is not present, null will be returned.
  * @return the information from the given name field, or null if it's not present.
  */
public String getGivenName() {
   return givenName;
} // end-method

// --------------------------------------------------------------------------

/** Gets the note information from this record, if present.
  * If note data is not present, null will be returned.
  * @return the information from the note, or null if it's not present.
  */
public String getNote() {
   return note;
} // end-method

// --------------------------------------------------------------------------

/** Gets the phone field type information.
  * This method returns an array listing the phone fields in use for this record, in order.
  * @return the phone field information.
  */
public int[] getPhoneFields() {
   return phoneFieldOrders;
} // end-method

// --------------------------------------------------------------------------

/** Gets the specified phone field type.
  * @param i the index of the phone field tyte to query.
  * @return the phone field type indentifier.
  */
public int getPhoneField(int i) {
   return phoneFieldOrders[i%MAX_PHONES];
} // end-method

// --------------------------------------------------------------------------

/** Gets the title for the specified phone field.
  * This method will check the phone field type for the selected field ID, and will return the
  * name of this field.
  * @param fieldID the ID of the field to retreive the name for.
  * @return the title for the specified phone field.
  */
public String getPhoneFieldTitle(int fieldID) {
   switch(fieldID % MAX_PHONELABELS) {
      case 0:  return resJSyncManResources.getString("Work_Phone"); 
      case 1:  return resJSyncManResources.getString("Home_Phone"); 
      case 2:  return resJSyncManResources.getString("Fax"); 
      case 3:  return resJSyncManResources.getString("Other"); 
      case 4:  return resJSyncManResources.getString("E-Mail"); 
      case 5:  return resJSyncManResources.getString("Main_Phone"); 
      case 6:  return resJSyncManResources.getString("Pager"); 
      case 7:  return resJSyncManResources.getString("Mobile_Phone"); 
      default: return resJSyncManResources.getString("Unknown")+" ("+fieldID+"):"; 
   }
} // end-method

// --------------------------------------------------------------------------

/** Gets all telephone data in this record, as Strings.
  * @return all telephone data in this record, as Strings.
  */
public java.lang.String[] getPhones() {
   return phones;
} // end-method

// --------------------------------------------------------------------------

/** Get the phone information for the specified field.
  * @param i the index of the phone field to query.
  * @return the phone information for the specified field.
  */
public java.lang.String getPhones(int i) {
   return phones[i%5];
} // end-method

// --------------------------------------------------------------------------

/** Gets the postal (zip) code information from this record, if present.
  * If postal code data is not present, null will be returned.
  * @return the information from the postal code field, or null if it's not present.
  */
public String getPostalCode() {
   return postalCode;
} // end-method

// --------------------------------------------------------------------------

/** Gets the province information from this record, if present.
  * If province data is not present, null will be returned.
  * @return the information from the province field, or null if it's not present.
  */
public String getProvince() {
   return province;
} // end-method

// --------------------------------------------------------------------------

/** Gets the state information from this record, if present.
  * If state data is not present, null will be returned.
  * Note that this method is identical to calling getProvince().
  * @return the information from the state field, or null if it's not present.
  * @see AddressRecord#getProvince
  */
public String getState() {
   return province;
} // end-method

// --------------------------------------------------------------------------

/** Gets the surname (family name) information from this record, if present.
  * If surname data is not present, null will be returned.
  * @return the information from the surname field, or null if it's not present.
  */
public String getSurname() {
   return surname;
} // end-method

// --------------------------------------------------------------------------

/** Gets the title (honourific) information from this record, if present.
  * If title data is not present, null will be returned.
  * @return the information from the title field, or null if it's not present.
  */
public String getTitle() {
   return title;
} // end-method

// --------------------------------------------------------------------------

/** Parses the data array into a series of fields.
  * @throws ParseException if the data cannot be parsed correctly.
  */
protected void parseFields() throws ParseException {
   // Parse out the record data from an array of bytes
   int i=0;
   byte[] temp;

   // The first 4 bytes define the phone entries order list
   i+=1;                  // Skip the first byte
   
   if (data == null || data.length <= 1)
   {
      return;
   }
   
   displayForList=(byte)((data[i]&0xF0)/0x10);

   phoneFieldOrders[4]=data[i++]&0x0F;
   phoneFieldOrders[3]=(byte)((data[i]&0xF0) >> 4);
   phoneFieldOrders[2]=data[i++]&0x0F;
   phoneFieldOrders[1]=(byte)((data[i]&0xF0) >> 4);
   phoneFieldOrders[0]=data[i++]&0x0F;

   // Next 4 bytes denote which entries are present
   contentFlags=UnsignedByte.unsignedBytes2Int(data[i++], data[i++], data[i++], data[i++]);

   // Now we get into the nitty-gritty - the records.
   // Read a record, figure out what it is, then set it.

   i++;               // Skip alignment byte
   
   if (checkFlags(SURNAME_FLAG)) {
      // Parse out the surname
      temp=new byte[256];
      int j=0;
      while(data[i]!=0) {
         temp[j++]=data[i++];
      }
      i++;
      surname=StringManipulator.strip(new String(temp));
   }
   else surname = null;
      
   if (checkFlags(GIVENNAME_FLAG)) {
      // Parse out the surname
      temp=new byte[256];
      int j=0;
      while(data[i]!=0) {
         temp[j++]=data[i++];
      }
      i++;
      givenName=StringManipulator.strip(new String(temp));
   }
   else givenName = null;

   if (checkFlags(COMPANY_FLAG)) {
      // Parse out the surname
      temp=new byte[256];
      int j=0;
      while(data[i]!=0) {
         temp[j++]=data[i++];
      }
      i++;
      company=StringManipulator.strip(new String(temp));
   }
   else company = null;

   if (checkFlags(PHONE1_FLAG)) {
      // Parse out the surname
      temp=new byte[256];
      int j=0;
      while(data[i]!=0) {
         temp[j++]=data[i++];
      }
      i++;
      phones[0]=StringManipulator.strip(new String(temp));
   }
   else phones[0] = null;

   if (checkFlags(PHONE2_FLAG)) {
      // Parse out the surname
      temp=new byte[256];
      int j=0;
      while(data[i]!=0) {
         temp[j++]=data[i++];
      }
      i++;
      phones[1]=StringManipulator.strip(new String(temp));
   }
   else phones[1] = null;

   if (checkFlags(PHONE3_FLAG)) {
      // Parse out the surname
      temp=new byte[256];
      int j=0;
      while(data[i]!=0) {
         temp[j++]=data[i++];
      }
      i++;
      phones[2]=StringManipulator.strip(new String(temp));
   }
   else phones[2] = null;

   if (checkFlags(PHONE4_FLAG)) {
      // Parse out the surname
      temp=new byte[256];
      int j=0;
      while(data[i]!=0) {
         temp[j++]=data[i++];
      }
      i++;
      phones[3]=StringManipulator.strip(new String(temp));
   }
   else phones[3] = null;

   if (checkFlags(PHONE5_FLAG)) {
      // Parse out the surname
      temp=new byte[256];
      int j=0;
      while(data[i]!=0) {
         temp[j++]=data[i++];
      }
      i++;
      phones[4]=StringManipulator.strip(new String(temp));
   }
   else phones[4] = null;
   

   if (checkFlags(ADDRESS_FLAG)) {
      // Parse out the surname
      temp=new byte[256];
      int j=0;
      while(data[i]!=0) {
         temp[j++]=data[i++];
      }
      i++;
      address=StringManipulator.strip(new String(temp));
   }
   else address = null;
   
   if (checkFlags(CITY_FLAG)) {
      // Parse out the surname
      temp=new byte[256];
      int j=0;
      while(data[i]!=0) {
         temp[j++]=data[i++];
      }
      i++;
      city=StringManipulator.strip(new String(temp));
   }
   else city = null;

   if (checkFlags(PROVINCE_FLAG)) {
      // Parse out the surname
      temp=new byte[256];
      int j=0;
      while(data[i]!=0) {
         temp[j++]=data[i++];
      }
      i++;
      province=StringManipulator.strip(new String(temp));
   }
   else province = null;

   if (checkFlags(POSTALCODE_FLAG)) {
      // Parse out the surname
      temp=new byte[256];
      int j=0;
      while(data[i]!=0) {
         temp[j++]=data[i++];
      }
      i++;
      postalCode=StringManipulator.strip(new String(temp));
   }
   else postalCode = null;
      
   if (checkFlags(COUNTRY_FLAG)) {
      // Parse out the surname
      temp=new byte[256];
      int j=0;
      while(data[i]!=0) {
         temp[j++]=data[i++];
      }
      i++;
      country=StringManipulator.strip(new String(temp));
   }
   else country = null;

   if (checkFlags(TITLE_FLAG)) {
      // Parse out the surname
      temp=new byte[256];
      int j=0;
      while(data[i]!=0) {
         temp[j++]=data[i++];
      }
      i++;
      title=StringManipulator.strip(new String(temp));
   }
   else title = null;
   
   if (checkFlags(CUSTOM1_FLAG)) {
      // Parse out the surname
      temp=new byte[256];
      int j=0;
      while(data[i]!=0) {
         temp[j++]=data[i++];
      }
      i++;
      customFields[0]=StringManipulator.strip(new String(temp));
   }
   else customFields[0] = null;

   if (checkFlags(CUSTOM2_FLAG)) {
      // Parse out the surname
      temp=new byte[256];
      int j=0;
      while(data[i]!=0) {
         temp[j++]=data[i++];
      }
      i++;
      customFields[1]=StringManipulator.strip(new String(temp));
   }
   else customFields[1] = null;
      
   if (checkFlags(CUSTOM3_FLAG)) {
      // Parse out the surname
      temp=new byte[256];
      int j=0;
      while(data[i]!=0) {
         temp[j++]=data[i++];
      }
      i++;
      customFields[2]=StringManipulator.strip(new String(temp));
   }
   else customFields[2] = null;

   if (checkFlags(CUSTOM4_FLAG)) {
      // Parse out the surname
      temp=new byte[256];
      int j=0;
      while(data[i]!=0) {
         temp[j++]=data[i++];
      }
      i++;
      customFields[3]=StringManipulator.strip(new String(temp));
   }
   else customFields[3] = null;

   if (checkFlags(NOTE_FLAG)) {
      // Parse out the surname
      temp=new byte[4096];
      int j=0;
      while(data[i]!=0) {
         temp[j++]=data[i++];
      }
      i++;
      note=StringManipulator.strip(new String(temp));
   }
   else note = null;
} // end-method

// --------------------------------------------------------------------------

/** Sets the address line for this record.
  * @param newValue the address line for this record.
  */
public void setAddress(String newValue) {
   setFlags(ADDRESS_FLAG, newValue!=null);
   this.address = newValue;
} // end-method

// --------------------------------------------------------------------------

/** Sets the city line for this record.
  * @param newValue the city line for this record.
  */
public void setCity(String newValue) {
   setFlags(CITY_FLAG, newValue!=null);
   this.city = newValue;
} // end-method

// --------------------------------------------------------------------------

/** Sets the company line for this record.
  * @param newValue the company line for this record.
  */
public void setCompany(String newValue) {
   setFlags(COMPANY_FLAG, newValue!=null);
   this.company = newValue;
} // end-method

// --------------------------------------------------------------------------

/** Sets the country line for this record.
  * @param newValue the country line for this record.
  */
public void setCountry(String newValue) {
   setFlags(COUNTRY_FLAG, newValue!=null);
   this.country = newValue;
} // end-method

// --------------------------------------------------------------------------

/** Sets the custom fields for this record.
  * @param newValue an array containing the data for the custom fields.
  */
public void setCustomFields(java.lang.String newValue[]) {
    customFields = newValue;
} // end-method

// --------------------------------------------------------------------------

/** Sets the specified custom field to the specified data.
  * @param newValue the data to set in the specified custom field.
  * @param num the custom field index to write the data to.
  */
public void setCustomField(java.lang.String newValue, int num) {
   if (num < 0 || num > MAX_CUSTOMFIELDS) return;
   int FLAG;

   switch (num) {
      case 0:      FLAG=CUSTOM1_FLAG;
               break;
      case 1:      FLAG=CUSTOM2_FLAG;
               break;
      case 2:      FLAG=CUSTOM3_FLAG;
               break;
      default:      FLAG=CUSTOM4_FLAG;
   }
            
   setFlags(FLAG, newValue!=null);
   this.customFields[num % MAX_CUSTOMFIELDS] = newValue;
} // end-method

// --------------------------------------------------------------------------

/** Sets the display for list bitmap to the specified value.
  * @param newValue the new value for the display for list bitmap.
  */
public void setDisplayForList(int newValue) {
   this.displayForList = newValue;
} // end-method

// --------------------------------------------------------------------------

/** Sets the given name field for this record.
  * @param newValue the given name field for this record.
  */
public void setGivenName(String newValue) {
   setFlags(GIVENNAME_FLAG, newValue!=null);
   this.givenName = newValue;
} // end-method

// --------------------------------------------------------------------------

/** Sets the note for this record.
  * @param newValue the note for this record.
  */
public void setNote(String newValue) {
   setFlags(NOTE_FLAG, newValue!=null);
   this.note = newValue;
} // end-method

// --------------------------------------------------------------------------

/** Sets the telephone fields for this record.
  * @param tmpOrders the new phone field orders for this object.
  */
public void setPhoneFields(int tmpOrders[]) {
    phoneFieldOrders = tmpOrders;
} // end-method

// --------------------------------------------------------------------------

/** Sets the type of a phone.
  * @param num the phone entry index to set.
  * @param newValue the new type for the given phone entry.
  * @deprecated use setPhoneType (changed parameter sequence matching setPhone to avoid confusion).
  */
public void setPhoneField(int num, int newValue) {
   if (num < 0 || num > MAX_PHONES) return;
   phoneFieldOrders[num % MAX_PHONES]=newValue;
} // end-method

//--------------------------------------------------------------------------

/** Sets the type of a phone field.
  * @param newValue the new type for the given phone entry. 
  * @param num the index number for the phone type to set.
  */
public void setPhoneType(int newValue, int num) {
   if (num < 0 || num > MAX_PHONES) return;
   phoneFieldOrders[num % MAX_PHONES]=newValue;
} // end-method

// --------------------------------------------------------------------------

/** Set the phone data array to the specified value.
  * @param newValue a new array containing phone data.
  */
public void setPhones(java.lang.String newValue[]) {
   int FLAG;
   for (int i = 0; i < MAX_PHONES; i++) {
      String tmpstr = null;
      if (i >= newValue.length) {
         tmpstr = null;
      }
      else {
         tmpstr = newValue[i];
      }
      switch (i) {
         case 0:     FLAG=PHONE1_FLAG;
                     break;
         case 1:     FLAG=PHONE2_FLAG;
                     break;
         case 2:     FLAG=PHONE3_FLAG;
                     break;
         case 3:     FLAG=PHONE4_FLAG;
                     break;
         default:    FLAG=PHONE5_FLAG;
       }

      setFlags(FLAG, tmpstr!=null);
      this.phones[i] = tmpstr;
   }
} // end-method

// --------------------------------------------------------------------------

/** Sets the specified phone field to the specified value.
  * @param newValue the data to write to the specified phone entry.
  * @param num the index of the phone entry to write the specified data to.
  */
public void setPhone(java.lang.String newValue, int num) {
    if (num<0 || num > MAX_PHONES) return;
    int FLAG;

    switch (num) {
        case 0:     FLAG=PHONE1_FLAG;
                    break;
        case 1:     FLAG=PHONE2_FLAG;
                    break;
        case 2:     FLAG=PHONE3_FLAG;
                    break;
        case 3:     FLAG=PHONE4_FLAG;
                    break;
        default:    FLAG=PHONE5_FLAG;
    }

   setFlags(FLAG, newValue!=null);
   this.phones[num % MAX_PHONES] = newValue;
} // end-method

// --------------------------------------------------------------------------

/** Sets the postal (zip) code line for this record.
  * @param newValue the postal code line for this record.
  */
public void setPostalCode(String newValue) {
   setFlags(POSTALCODE_FLAG, newValue!=null);
   this.postalCode = newValue;
} // end-method

// --------------------------------------------------------------------------

/** Sets the province line for this record.
  * @param newValue the province line for this record.
  */
public void setProvince(String newValue) {
   setFlags(PROVINCE_FLAG, newValue!=null);
   this.province = newValue;
} // end-method

// --------------------------------------------------------------------------

/** Sets the state line for this record.
  * Note that this method is functionally identical to setProvince().
  * @see AddressRecord#setProvince
  * @param newValue the state line for this record.
  */
public void setState(String newValue) {
   setProvince(newValue);
} // end-method

// --------------------------------------------------------------------------

/** Sets the surname (family name) line for this record.
  * @param newValue the surname line for this record.
  */
public void setSurname(String newValue) {
   setFlags(SURNAME_FLAG, newValue!=null);
   this.surname = newValue;
} // end-method

// --------------------------------------------------------------------------

/** Sets the title (honourific) line for this record.
  * @param newValue the title line for this record.
  */
public void setTitle(String newValue) {
   setFlags(TITLE_FLAG, newValue!=null);
   this.title = newValue;
} // end-method

// --------------------------------------------------------------------------

/** Converts this address record to a human-readable String.
  * @return this address record as a human-readable String.
  */
public String toString() {
   if (checkAttribute(DLPRecord.DELETED)) return resJSyncManResources.getString("Deleted")+"\n";

   StringBuffer buf=new StringBuffer();

   if(getTitle()!=null)       buf.append("Title:                   "+getTitle()+"\n");
   if(getGivenName()!=null)   buf.append("First Name:              "+getGivenName()+"\n");
   if(getSurname()!=null)     buf.append("Surname:                 "+getSurname()+"\n");
   if(getCompany()!=null)     buf.append("Company:                 "+getCompany()+"\n");
   if(getAddress()!=null)     buf.append("Address:                 "+getAddress()+"\n");
   if(getCity()!=null)        buf.append("City:                    "+getCity()+"\n");
   if(getProvince()!=null)    buf.append("Province:                "+getProvince()+"\n");
   if(getPostalCode()!=null)  buf.append("Postal Code:             "+getPostalCode()+"\n");

   for(int i=0;i<5;i++) {
      if(getPhones(i)!=null) {
         String temp=getPhoneFieldTitle(getPhoneField(i));
         buf.append(temp+":");
         for (int j=temp.length();j<24;j++) buf.append(" ");
         buf.append(getPhones(i)+"\n");
      }
   }
   
   for(int i=0;i<4;i++) if(getCustomField(i)!=null) buf.append("Custom "+i+":                "+getCustomField(i)+"\n");

   if(getNote()!=null) buf.append("Note:                    "+getNote()+"\n");
   
   return buf.toString();
} // end-method

// --------------------------------------------------------------------------

/** Converts this address record to a human-readable String, 
  * using the specified Address Application Block object.
  * Calls to this toString method, with a valid Address App Block object are more specific,
  * as we are able to retreive custom field titles, and other database-global information.
  * @return this address record as a human-readable String.
  */
public String toString(AddressAppBlock appBlock) {
   if (checkAttribute(DLPRecord.DELETED)) return resJSyncManResources.getString("Deleted")+"\n";
   if (appBlock==null) return toString();
   
   StringBuffer buf=new StringBuffer();

   if(getTitle()!=null)       buf.append("Title:                   "+getTitle()+"\n");
   if(getGivenName()!=null)   buf.append("First Name:              "+getGivenName()+"\n");
   if(getSurname()!=null)     buf.append("Surname:                 "+getSurname()+"\n");
   if(getCompany()!=null)     buf.append("Company:                 "+getCompany()+"\n");
   if(getAddress()!=null)     buf.append("Address:                 "+getAddress()+"\n");
   if(getCity()!=null)        buf.append("City:                    "+getCity()+"\n");
   if(getProvince()!=null)    buf.append("Province:                "+getProvince()+"\n");
   if(getPostalCode()!=null)  buf.append("Postal Code:             "+getPostalCode()+"\n");

   for(int i=0;i<MAX_PHONES;i++) {
      if(getPhones(i)!=null) {
         String temp=getPhoneFieldTitle(getPhoneField(i));
         buf.append(temp+":");
         for (int j=temp.length();j<24;j++) buf.append(" ");
         buf.append(getPhones(i)+"\n");
      }
   }
   
   for(int i=0;i<MAX_CUSTOMFIELDS;i++) {
      if(getCustomField(i)!=null){
         String temp=new String(appBlock.getFieldLabel(i+14).trim()+":");
         buf.append(temp);
         for(int k=temp.length();k<25;k++) buf.append(" ");
         buf.append(getCustomField(i)+"\n");
      }
   }

   if(getNote()!=null) buf.append("Note:                    "+getNote()+"\n");
   
   return buf.toString();
} // end-method

// ==========================================================================

} // end-class
