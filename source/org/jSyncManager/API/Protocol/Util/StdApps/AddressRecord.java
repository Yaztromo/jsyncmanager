// --------------------------------------------------------------------------
// The jSyncManager Project -- Source File.
// Copyright (c) 1998 - 2002 Brad BARCLAY <bbarclay@acm.org>
// --------------------------------------------------------------------------
// OSI Certified Open Source Software
// --------------------------------------------------------------------------
//
// This program is free software; you can redistribute it and/or modify it 
// under the terms of the GNU General Public License as published by the Free 
// Software Foundation; either version 2 of the License, or (at your option) 
// any later version.
//
// This program is distributed in the hope that it will be useful, but WITHOUT
// ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or 
// FITNESS FOR A PARTICULAR PURPOSE. See the GNU General Public License for 
// more details.
//
// You should have received a copy of the GNU General Public License along 
// with this program; if not, write to the Free Software Foundation, Inc., 
// 59 Temple Place, Suite 330, Boston, MA 02111-1307 USA
//
// --------------------------------------------------------------------------
// $Id: AddressRecord.java,v 1.10 2002/12/21 19:07:20 dingodave Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util.StdApps;

import org.jSyncManager.API.Protocol.DLPFunctionCallException;
import org.jSyncManager.API.Protocol.Util.DLP_XMLDTD_Interface;
import org.jSyncManager.API.Protocol.Util.DLPRecord;
import org.jSyncManager.API.Tools.*;

// ==========================================================================

/**
  * @author Brad BARCLAY &lt;bbarclay@acm.org&gt;
  * @author Lost modified by: $Author: dingodave $ on $Date: 2002/12/21 19:07:20 $.
  * @version $Revision: 1.10 $
  */

public class AddressRecord extends DLPRecord implements DLP_XMLDTD_Interface {
	// MAX NUMBER of ARRAY FIELDS
	public static final int MAX_PHONES = 5;
	public static final int MAX_CUSTOMFIELDS = 4;
	public static final int MAX_DATAFLAGS = 32;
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
	private boolean[] dataFlags = new boolean[MAX_DATAFLAGS];
	private int contentFlags = 0;
	private int displayForList = 0;
	private int[] phoneFieldOrders = new int[MAX_PHONES];

	// Record flags
	// Note:  the first 13 bits are currently unused.
	public static final int NOTE_FLAG		=	0x00040000;
	public static final int CUSTOM4_FLAG	=	0x00020000;
	public static final int CUSTOM3_FLAG	=	0x00010000;
	public static final int CUSTOM2_FLAG	=	0x00008000;
	public static final int CUSTOM1_FLAG	=	0x00004000;
	public static final int TITLE_FLAG		=	0x00002000;
	public static final int COUNTRY_FLAG	=	0x00001000;
	public static final int POSTALCODE_FLAG	=	0x00000800;
	public static final int PROVINCE_FLAG	=	0x00000400;
	public static final int CITY_FLAG		=	0x00000200;
	public static final int ADDRESS_FLAG	=	0x00000100;
	public static final int PHONE5_FLAG		=	0x00000080;
	public static final int PHONE4_FLAG		=	0x00000040;
	public static final int PHONE3_FLAG		=	0x00000020;
	public static final int PHONE2_FLAG		=	0x00000010;
	public static final int PHONE1_FLAG		=	0x00000008;
	public static final int COMPANY_FLAG	=	0x00000004;
	public static final int GIVENNAME_FLAG	=	0x00000002;
	public static final int SURNAME_FLAG	=	0x00000001;

	// Phone field label entry values
	public static final int WORK_LABEL		=	0;
	public static final int HOME_LABEL		=	1;
	public static final int FAX_LABEL		=	2;
	public static final int OTHER_LABEL		=	3;
	public static final int EMAIL_LABEL		=	4;
	public static final int MAIN_LABEL		=	5;
	public static final int PAGER_LABEL		=	6;
	public static final int MOBILE_LABEL	=	7;

// ==========================================================================

/**
 * This method was created in VisualAge.
 */
public AddressRecord() {
} //end-method

// --------------------------------------------------------------------------

/**
 * This method was created in VisualAge.
 * @param record org.jSyncManager.API.Protocol.Util.DLPRecord
 */

public AddressRecord(DLPRecord record) {
    this.recordID=record.getRecordID();
	this.index=record.getIndex();
	this.recordSize=record.getRecordSize();
	this.attributes=record.getAttributes();
	this.category=record.getCategory();
	this.data=record.getData();
	parseFields();
} //end-method

// --------------------------------------------------------------------------

/**
 * This method was created in VisualAge.
 * @return boolean
 * @param flags int
 */
public boolean checkFlags(int flags) {
	return (contentFlags&flags) > 0;
} //end-method

// --------------------------------------------------------------------------

private void generateData() {
	// Generate the byte data array from the data contained within this class
	// First, determine the size of the byte array
	int size=9;		// 9 bytes for the header data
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
	data[i++]=0;
	data[i++]=(byte)(displayForList*0x0100+phoneFieldOrders[4]);
	data[i++]=(byte)(phoneFieldOrders[3]*0x0100+phoneFieldOrders[2]);
	data[i++]=(byte)(phoneFieldOrders[1]*0x0100+phoneFieldOrders[0]);

	data[i++]=(byte)((contentFlags&0xFF000000)/0x01000000);
	data[i++]=(byte)((contentFlags&0x00FF0000)/0x00010000);
	data[i++]=(byte)((contentFlags&0x0000FF00)/0x00000100);
	data[i++]=(byte)((contentFlags&0x000000FF)/0x00000001);

	// Add in a null (for byte alignment)
	data[i++]=0;
	
	// Finally, add in the fields
	if (checkFlags(SURNAME_FLAG)) {
		byte[] temp=surname.getBytes();
		for (int j=0;j<temp.length;j++) data[i++]=temp[j];
		data[i++]=0;
	}
		
	if (checkFlags(GIVENNAME_FLAG)) {
		byte[] temp=givenName.getBytes();
		for (int j=0;j<temp.length;j++) data[i++]=temp[j];
		data[i++]=0;
	}

	if (checkFlags(COMPANY_FLAG)) {
		data[8]=(byte)i;			// Offset to the company field
		byte[] temp=company.getBytes();
		for (int j=0;j<temp.length;j++) data[i++]=temp[j];
		data[i++]=0;
	}

	if (checkFlags(PHONE1_FLAG)) {
		byte[] temp=phones[0].getBytes();
		for (int j=0;j<temp.length;j++) data[i++]=temp[j];
		data[i++]=0;
	}

	if (checkFlags(PHONE2_FLAG)) {
		byte[] temp=phones[1].getBytes();
		for (int j=0;j<temp.length;j++) data[i++]=temp[j];
		data[i++]=0;
	}

	if (checkFlags(PHONE3_FLAG)) {
		byte[] temp=phones[2].getBytes();
		for (int j=0;j<temp.length;j++) data[i++]=temp[j];
		data[i++]=0;
	}

	if (checkFlags(PHONE4_FLAG)) {
		byte[] temp=phones[3].getBytes();
		for (int j=0;j<temp.length;j++) data[i++]=temp[j];
		data[i++]=0;
	}

	if (checkFlags(PHONE5_FLAG)) {
		byte[] temp=phones[4].getBytes();
		for (int j=0;j<temp.length;j++) data[i++]=temp[j];
		data[i++]=0;
	}

	if (checkFlags(ADDRESS_FLAG)) {
		byte[] temp=address.getBytes();
		for (int j=0;j<temp.length;j++) data[i++]=temp[j];
		data[i++]=0;
	}

	if (checkFlags(CITY_FLAG)) {
		byte[] temp=city.getBytes();
		for (int j=0;j<temp.length;j++) data[i++]=temp[j];
		data[i++]=0;
	}

	if (checkFlags(PROVINCE_FLAG)) {
		byte[] temp=province.getBytes();
		for (int j=0;j<temp.length;j++) data[i++]=temp[j];
		data[i++]=0;
	}

	if (checkFlags(POSTALCODE_FLAG)) {
		byte[] temp=postalCode.getBytes();
		for (int j=0;j<temp.length;j++) data[i++]=temp[j];
		data[i++]=0;
	}

	if (checkFlags(COUNTRY_FLAG)) {
		byte[] temp=country.getBytes();
		for (int j=0;j<temp.length;j++) data[i++]=temp[j];
		data[i++]=0;
	}

	if (checkFlags(TITLE_FLAG)) {
		byte[] temp=title.getBytes();
		for (int j=0;j<temp.length;j++) data[i++]=temp[j];
		data[i++]=0;
	}

	if (checkFlags(CUSTOM1_FLAG)) {
		byte[] temp=customFields[0].getBytes();
		for (int j=0;j<temp.length;j++) data[i++]=temp[j];
		data[i++]=0;
	}

	if (checkFlags(CUSTOM2_FLAG)) {
		byte[] temp=customFields[1].getBytes();
		for (int j=0;j<temp.length;j++) data[i++]=temp[j];
		data[i++]=0;
	}

	if (checkFlags(CUSTOM3_FLAG)) {
		byte[] temp=customFields[2].getBytes();
		for (int j=0;j<temp.length;j++) data[i++]=temp[j];
		data[i++]=0;
	}

	if (checkFlags(CUSTOM4_FLAG)) {
		byte[] temp=customFields[3].getBytes();
		for (int j=0;j<temp.length;j++) data[i++]=temp[j];
		data[i++]=0;
	}

	if (checkFlags(NOTE_FLAG)) {
		byte[] temp=note.getBytes();
		for (int j=0;j<temp.length;j++) data[i++]=temp[j];
		data[i++]=0;
	}
	
} //end-method

// --------------------------------------------------------------------------

/**
 * This method was created in VisualAge.
 * @return java.lang.String
 */
public String getAddress() {
	return address;
} //end-method

// --------------------------------------------------------------------------

/**
 * This method was created in VisualAge.
 * @return java.lang.String
 */
public String getCity() {
	return city;
} //end-method

// --------------------------------------------------------------------------

/**
 * This method was created in VisualAge.
 * @return java.lang.String
 */
public String getCompany() {
	return company;
} //end-method

// --------------------------------------------------------------------------

/**
 * This method was created in VisualAge.
 * @return java.lang.String
 */
public String getCountry() {
	return country;
} //end-method

// --------------------------------------------------------------------------

/**
 * This method was created in VisualAge.
 * @return java.lang.String[]
 */
public java.lang.String getCustomField(int i) {
	return customFields[i];
} //end-method

// --------------------------------------------------------------------------

/**
 * This method was created in VisualAge.
 * @return java.lang.String[]
 */
public java.lang.String[] getCustomFields() {
	return customFields;
} //end-method

// --------------------------------------------------------------------------

/**
 * This method was created in VisualAge.
 * @return byte[]
 */
public byte[] getData() {
	generateData();
	return data;
} //end-method

// --------------------------------------------------------------------------

/**
 * This method was created in VisualAge.
 * @return int
 */
public int getDisplayForList() {
	return displayForList;
} //end-method

// --------------------------------------------------------------------------

/**
 * This method was created in VisualAge.
 * @return java.lang.String
 */
public String getGivenName() {
	return givenName;
} //end-method

// --------------------------------------------------------------------------

/**
 * This method was created in VisualAge.
 * @return java.lang.String
 */
public String getNote() {
	return note;
} //end-method

// --------------------------------------------------------------------------

/**
 * This method was created in VisualAge.
 * @return int
 * @param i int
 */
public int[] getPhoneFields() {
	return phoneFieldOrders;
} //end-method

// --------------------------------------------------------------------------

/**
 * This method was created in VisualAge.
 * @return int
 * @param i int
 */
public int getPhoneField(int i) {
	return phoneFieldOrders[i%5];
} //end-method

// --------------------------------------------------------------------------

/**
 * This method was created in VisualAge.
 * @return java.lang.String
 * @param fieldID int
 */
public String getPhoneFieldTitle(int fieldID) {
	switch(fieldID % MAX_PHONELABELS) {
		case 0:		return resJSyncManResources.getString("Work_Phone"); //$NON-NLS-1$
		case 1: 	return resJSyncManResources.getString("Home_Phone"); //$NON-NLS-1$
		case 2:		return resJSyncManResources.getString("Fax"); //$NON-NLS-1$
		case 3: 	return resJSyncManResources.getString("Other"); //$NON-NLS-1$
		case 4: 	return resJSyncManResources.getString("E-Mail"); //$NON-NLS-1$
		case 5: 	return resJSyncManResources.getString("Main_Phone"); //$NON-NLS-1$
		case 6: 	return resJSyncManResources.getString("Pager"); //$NON-NLS-1$
		case 7: 	return resJSyncManResources.getString("Mobile_Phone"); //$NON-NLS-1$
		default:	return resJSyncManResources.getString("Unknown")+" ("+fieldID+"):";//$NON-NLS-3$//$NON-NLS-2$ //$NON-NLS-1$
	}
} //end-method

// --------------------------------------------------------------------------

/**
 * This method was created in VisualAge.
 * @return java.lang.String[]
 */
public java.lang.String[] getPhones() {
	return phones;
} //end-method

// --------------------------------------------------------------------------

/**
 * This method was created in VisualAge.
 * @return java.lang.String[]
 */
public java.lang.String getPhones(int i) {
	return phones[i%5];
} //end-method

// --------------------------------------------------------------------------

/**
 * This method was created in VisualAge.
 * @return java.lang.String
 */
public String getPostalCode() {
	return postalCode;
} //end-method

// --------------------------------------------------------------------------

/**
 * This method was created in VisualAge.
 * @return java.lang.String
 */
public String getProvince() {
	return province;
} //end-method

// --------------------------------------------------------------------------

/**
 * This method was created in VisualAge.
 * @return java.lang.String
 */
public String getState() {
	return province;
} //end-method

// --------------------------------------------------------------------------

/**
 * This method was created in VisualAge.
 * @return java.lang.String
 */
public String getSurname() {
	return surname;
} //end-method

// --------------------------------------------------------------------------

/**
 * This method was created in VisualAge.
 * @return java.lang.String
 */
public String getTitle() {
	return title;
} //end-method

// --------------------------------------------------------------------------

private void parseFields() {
	// Parse out the record data from an array of bytes
	int i=0;
	byte[] temp;

	// The first 4 bytes define the phone entries order list
	i+=1;						// Skip the first byte
	
	if (data == null || data.length <= 1)
	{
		return;
	}
	
	displayForList=(byte)((data[i]&0xF0)/0x10);

	phoneFieldOrders[4]=data[i++]&0x0F;
	phoneFieldOrders[3]=(byte)((data[i]&0xF0)/0x10);
	phoneFieldOrders[2]=data[i++]&0x0F;
	phoneFieldOrders[1]=(byte)((data[i]&0xF0)/0x10);
	phoneFieldOrders[0]=data[i++]&0x0F;

	// Next 4 bytes denote which entries are present
	contentFlags=UnsignedByte.unsignedBytes2Int(data[i++], data[i++], data[i++], data[i++]);

	// Now we get into the nitty-gritty - the records.
	// Read a record, figure out what it is, then set it.

	i++;					// Skip alignment byte
	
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
} //end-method

// --------------------------------------------------------------------------

/**
 * This method was created in VisualAge.
 * @param newValue java.lang.String
 */
public void setAddress(String newValue) {
	if (!checkFlags(ADDRESS_FLAG) & newValue!=null) contentFlags|=ADDRESS_FLAG;
	if (newValue==null & checkFlags(ADDRESS_FLAG)) contentFlags^=ADDRESS_FLAG;
	this.address = newValue;
} //end-method

// --------------------------------------------------------------------------

/**
 * This method was created in VisualAge.
 * @param newValue java.lang.String
 */
public void setCity(String newValue) {
	if (!checkFlags(CITY_FLAG) & newValue!=null) contentFlags|=CITY_FLAG;
	if (newValue==null & checkFlags(CITY_FLAG)) contentFlags^=CITY_FLAG;
	this.city = newValue;
} //end-method

// --------------------------------------------------------------------------

/**
 * This method was created in VisualAge.
 * @param newValue java.lang.String
 */
public void setCompany(String newValue) {
	if (!checkFlags(COMPANY_FLAG) & newValue!=null) contentFlags|=COMPANY_FLAG;
	if (newValue==null & checkFlags(COMPANY_FLAG)) contentFlags^=COMPANY_FLAG;
	this.company = newValue;
} //end-method

// --------------------------------------------------------------------------

/**
 * This method was created in VisualAge.
 * @param newValue java.lang.String
 */
public void setCountry(String newValue) {
	if (!checkFlags(COUNTRY_FLAG) & newValue!=null) contentFlags|=COUNTRY_FLAG;
	if (newValue==null & checkFlags(COUNTRY_FLAG)) contentFlags^=COUNTRY_FLAG;
	this.country = newValue;
} //end-method

// --------------------------------------------------------------------------

/**
 * This method was created in VisualAge.
 * @param newValue java.lang.String[]
 */
public void setCustomFields(java.lang.String newValue[]) {
    customFields = newValue;
}

// --------------------------------------------------------------------------

/**
 * This method was created getCustomFin VisualAge.
 * @param newValue java.lang.String[]
 */
public void setCustomField(java.lang.String newValue, int i) {
	int FLAG;

	switch (i) {
		case 1:		FLAG=CUSTOM1_FLAG;
					break;
		case 2:		FLAG=CUSTOM2_FLAG;
					break;
		case 3:		FLAG=CUSTOM3_FLAG;
					break;
		default:	FLAG=CUSTOM4_FLAG;
	}
				
	
	if (!checkFlags(FLAG) & newValue!=null) contentFlags|=FLAG;
	if (newValue==null & checkFlags(FLAG)) contentFlags^=FLAG;
	this.customFields[(i-1) % MAX_CUSTOMFIELDS] = newValue;
} //end-method

// --------------------------------------------------------------------------

/**
 * This method was created in VisualAge.
 * @param newValue int
 */
public void setDisplayForList(int newValue) {
	this.displayForList = newValue;
} //end-method

// --------------------------------------------------------------------------

/**
 * This method was created in VisualAge.
 * @param newValue java.lang.String
 */
public void setGivenName(String newValue) {
	if (!checkFlags(GIVENNAME_FLAG) & newValue!=null) contentFlags|=GIVENNAME_FLAG;
	if (newValue==null & checkFlags(GIVENNAME_FLAG)) contentFlags^=GIVENNAME_FLAG;
	this.givenName = newValue;
} //end-method

// --------------------------------------------------------------------------

/**
 * This method was created in VisualAge.
 * @param newValue java.lang.String
 */
public void setNote(String newValue) {
	if (!checkFlags(NOTE_FLAG) & newValue!=null) contentFlags|=NOTE_FLAG;
	if (newValue==null & checkFlags(NOTE_FLAG)) contentFlags^=NOTE_FLAG;
	this.note = newValue;
} //end-method

// --------------------------------------------------------------------------

/**
 * This method was created in VisualAge.
 * @param num int[]
 */
public void setPhoneFields(int tmpOrders[]) {
    phoneFieldOrders = tmpOrders;
}

// --------------------------------------------------------------------------

/**
 * This method was created in VisualAge.
 * @param num int
 * @param type int
 */
public void setPhoneField(int num, int newValue) {
	if (num<0 | num > 5) return;
	int FLAG;

	switch (num) {
		case 1:		FLAG=PHONE1_FLAG;
					break;
		case 2:		FLAG=PHONE2_FLAG;
					break;
		case 3:		FLAG=PHONE3_FLAG;
					break;
		case 4:		FLAG=PHONE4_FLAG;
					break;
		default:	FLAG=PHONE5_FLAG;
	}
				
	
	if (!checkFlags(FLAG)) contentFlags|=FLAG;
	phoneFieldOrders[num%5]=newValue;
}

// --------------------------------------------------------------------------

/**
 * This method was created in VisualAge.
 * @param newValue java.lang.String[]
 */
public void setPhones(java.lang.String newValue[]) {
    this.phones = newValue;
}

// --------------------------------------------------------------------------

/**
 * This method was created in VisualAge.
 * @param newValue java.lang.String[]
 */
public void setPhone(java.lang.String newValue, int i) {
	this.phones[i] = newValue;
} //end-method

// --------------------------------------------------------------------------

/**
 * This method was created in VisualAge.
 * @param newValue java.lang.String
 */
public void setPostalCode(String newValue) {
	if (!checkFlags(POSTALCODE_FLAG) & newValue!=null) contentFlags|=POSTALCODE_FLAG;
	if (newValue==null & checkFlags(POSTALCODE_FLAG)) contentFlags^=POSTALCODE_FLAG;
	this.postalCode = newValue;
} //end-method

// --------------------------------------------------------------------------

/**
 * This method was created in VisualAge.
 * @param newValue java.lang.String
 */
public void setProvince(String newValue) {
	if (!checkFlags(PROVINCE_FLAG) & newValue!=null) contentFlags|=PROVINCE_FLAG;
	if (newValue==null & checkFlags(PROVINCE_FLAG)) contentFlags^=PROVINCE_FLAG;
	this.province = newValue;
} //end-method

// --------------------------------------------------------------------------

/**
 * This method was created in VisualAge.
 * @param newValue java.lang.String
 */
public void setState(String newValue) {
	if (!checkFlags(PROVINCE_FLAG) & newValue!=null) contentFlags|=PROVINCE_FLAG;
	if (newValue==null & checkFlags(PROVINCE_FLAG)) contentFlags^=PROVINCE_FLAG;
	this.province = newValue;
} //end-method

// --------------------------------------------------------------------------

/**
 * This method was created in VisualAge.
 * @param newValue java.lang.String
 */
public void setSurname(String newValue) {
	if (!checkFlags(SURNAME_FLAG) & newValue!=null) contentFlags|=SURNAME_FLAG;
	if (newValue==null & checkFlags(SURNAME_FLAG)) contentFlags^=SURNAME_FLAG;
	this.surname = newValue;
} //end-method

// --------------------------------------------------------------------------

/**
 * This method was created in VisualAge.
 * @param newValue java.lang.String
 */
public void setTitle(String newValue) {
	if (!checkFlags(TITLE_FLAG) & newValue!=null) contentFlags|=TITLE_FLAG;
	if (newValue==null & checkFlags(TITLE_FLAG)) contentFlags^=TITLE_FLAG;
	this.title = newValue;
} //end-method

// --------------------------------------------------------------------------

/**
 * This method was created in VisualAge.
 * @return java.lang.String
 */
public String toString() {
   if (checkAttribute(DLPRecord.DELETED)) return resJSyncManResources.getString("Deleted")+"\n";

	StringBuffer buf=new StringBuffer();

	if(getTitle()!=null) buf.append("Title:                   "+getTitle()+"\n");//$NON-NLS-2$//$NON-NLS-1$
	if(getGivenName()!=null) buf.append("First Name:              "+getGivenName()+"\n");//$NON-NLS-2$//$NON-NLS-1$
	if(getSurname()!=null) buf.append("Surname:                 "+getSurname()+"\n");//$NON-NLS-2$//$NON-NLS-1$
	if(getCompany()!=null) buf.append("Company:                 "+getCompany()+"\n");//$NON-NLS-2$//$NON-NLS-1$
	if(getAddress()!=null) buf.append("Address:                 "+getAddress()+"\n");//$NON-NLS-2$//$NON-NLS-1$
	if(getCity()!=null) buf.append("City:                    "+getCity()+"\n");//$NON-NLS-2$//$NON-NLS-1$
	if(getProvince()!=null) buf.append("Province:                "+getProvince()+"\n");//$NON-NLS-2$//$NON-NLS-1$
	if(getPostalCode()!=null) buf.append("Postal Code:             "+getPostalCode()+"\n");//$NON-NLS-2$//$NON-NLS-1$

	for(int i=0;i<5;i++) {
		if(getPhones(i)!=null) {
			String temp=getPhoneFieldTitle(getPhoneField(i));
			buf.append(temp+":");//$NON-NLS-1$
			for (int j=temp.length();j<25;j++) buf.append(" ");//$NON-NLS-1$
			buf.append(temp+getPhones(i)+"\n");//$NON-NLS-1$
		}
	}
	
	for(int i=0;i<4;i++) if(getCustomField(i)!=null) buf.append("Custom "+i+":                "+getCustomField(i)+"\n");//$NON-NLS-3$//$NON-NLS-2$//$NON-NLS-1$

	if(getNote()!=null) buf.append("Note:                    "+getNote()+"\n");//$NON-NLS-2$//$NON-NLS-1$
	
	return buf.toString();
} //end-method

// --------------------------------------------------------------------------

/**
 * This method was created in VisualAge.
 * @return java.lang.String
 * @param appBlock jSyncManager.Protocol.Util.StdApps.AddressAppBlock
 */
public String toString(AddressAppBlock appBlock) {
	if (appBlock==null) return toString();
	
	StringBuffer buf=new StringBuffer();

	if(getTitle()!=null) buf.append("Title:                   "+getTitle()+"\n");//$NON-NLS-2$//$NON-NLS-1$
	if(getGivenName()!=null) buf.append("First Name:              "+getGivenName()+"\n");//$NON-NLS-2$//$NON-NLS-1$
	if(getSurname()!=null) buf.append("Surname:                 "+getSurname()+"\n");//$NON-NLS-2$//$NON-NLS-1$
	if(getCompany()!=null) buf.append("Company:                 "+getCompany()+"\n");//$NON-NLS-2$//$NON-NLS-1$
	if(getAddress()!=null) buf.append("Address:                 "+getAddress()+"\n");//$NON-NLS-2$//$NON-NLS-1$
	if(getCity()!=null) buf.append("City:                    "+getCity()+"\n");//$NON-NLS-2$//$NON-NLS-1$
	if(getProvince()!=null) buf.append("Province:                "+getProvince()+"\n");//$NON-NLS-2$//$NON-NLS-1$
	if(getPostalCode()!=null) buf.append("Postal Code:             "+getPostalCode()+"\n");//$NON-NLS-2$//$NON-NLS-1$

	for(int i=0;i<MAX_PHONES;i++) {
		if(getPhones(i)!=null) {
			String temp=getPhoneFieldTitle(getPhoneField(i));
			buf.append(temp+":");//$NON-NLS-1$
			for (int j=temp.length();j<25;j++) buf.append(" ");//$NON-NLS-1$
			buf.append(temp+getPhones(i)+"\n");//$NON-NLS-1$
		}
	}
	
	for(int i=0;i<MAX_CUSTOMFIELDS;i++) {
		if(getCustomField(i)!=null){
			String temp=new String(appBlock.getFieldLabel(i+14).trim()+":");//$NON-NLS-1$
			buf.append(temp);
			for(int k=temp.length();k<25;k++) buf.append(" ");//$NON-NLS-1$
			buf.append(getCustomField(i)+"\n");//$NON-NLS-1$
		}
	}

	if(getNote()!=null) buf.append("Note:                    "+getNote()+"\n");//$NON-NLS-2$//$NON-NLS-1$
	
	return buf.toString();
} //end-method

// --------------------------------------------------------------------------

/** Get DTD String to embed in the XML file from fields in class
 *
 * @return DTD code String
 */
public StringBuffer getDTD() {
	return getDTD(0, true);
} //end-method

// --------------------------------------------------------------------------

/** Get DTD String to embed in the XML file from fields in class
 * @param needHeader Whether the DOCTYPE header needs to be generated. If a standalone call to
 * getXML(), then no, if called from another class, yes
 * @return DTD code String
 */
public StringBuffer getDTD(int indent, boolean needHeader) {
	StringBuffer xmlstr = new StringBuffer();
	
	//Set up the DTD code embedded in the XML output
	if (needHeader) {
        xmlstr.append("<?xml version='1.0' encoding='ISO-8859-1'?>\n");
		xmlstr.append("<!DOCTYPE jSyncManagerAddressDB [\n");
	}

	xmlstr.append(getIndent(indent)).append("<!ELEMENT jSyncManagerAddressDB (jSyncManagerAddressRecord*)>\n");
	
	xmlstr.append(getIndent(indent + 1)).append("<!ELEMENT jSyncManagerAddressRecord");
	xmlstr.append(" (jSyncManagerDLPRecord, name, title, company, address, phonefieldtitle*, phone*, customfield*,displayforlist)>\n");

	xmlstr.append(super.getDTD(indent + 1, false));

    xmlstr.append(getIndent(indent + 2)).append("<!ELEMENT name (surname, givenname)>\n");
	xmlstr.append(getIndent(indent + 3)).append("<!ELEMENT surname (#PCDATA)>\n");
	xmlstr.append(getIndent(indent + 3)).append("<!ELEMENT givenname (#PCDATA)>\n");
    xmlstr.append(getIndent(indent + 2)).append("<!ELEMENT title (#PCDATA)>\n");
    xmlstr.append(getIndent(indent + 2)).append("<!ELEMENT company (#PCDATA)>\n");
    xmlstr.append(getIndent(indent + 2)).append("<!ELEMENT address (street, city, province, postalCode, country)>\n");
	xmlstr.append(getIndent(indent + 3)).append("<!ELEMENT street (#PCDATA)>\n");
	xmlstr.append(getIndent(indent + 3)).append("<!ELEMENT city (#PCDATA)>\n");
	xmlstr.append(getIndent(indent + 3)).append("<!ELEMENT province (#PCDATA)>\n");
	xmlstr.append(getIndent(indent + 3)).append("<!ELEMENT postalCode (#PCDATA)>\n");
	xmlstr.append(getIndent(indent + 3)).append("<!ELEMENT country (#PCDATA)>\n");
	xmlstr.append(getIndent(indent + 2)).append("<!ELEMENT phone (phonefieldtitle, phonefield)>\n");
	xmlstr.append(getIndent(indent + 3)).append("<!ELEMENT phonefieldtitle (#PCDATA)>\n");
	xmlstr.append(getIndent(indent + 3)).append("<!ELEMENT phonefield (#PCDATA)>\n");
    xmlstr.append(getIndent(indent + 2)).append("<!ELEMENT customfield (#PCDATA)>\n");
    xmlstr.append(getIndent(indent + 2)).append("<!ELEMENT note (#PCDATA)>\n");
    xmlstr.append(getIndent(indent + 2)).append("<!ELEMENT displayforlist (#PCDATA)>\n");
	if (needHeader) {
		xmlstr.append("]>\n");
	}
	
	return xmlstr;
} //end-method

// --------------------------------------------------------------------------

/** Get XML String to create XML file from fields in class
 * @return XML code String
 */
public StringBuffer getXML() {
    return getXML(1);
} //end-method

// --------------------------------------------------------------------------

public StringBuffer getXMLHeader() {
    return getDTD().append("<jSyncManagerAddressDB>\n");
} //end-method

// --------------------------------------------------------------------------

public StringBuffer getXMLTrailer() {
    return new StringBuffer("</jSyncManagerAddressDB>\n");
} //end-method

// --------------------------------------------------------------------------

/** Get XML String to create XML file from fields in class
 * @param needHeader Whether the DOCTYPE header needs to be generated. If a standalone call to
 * getXML(), then no, if called from another class, yes
 * @return XML code String
 */
public StringBuffer getXML(int indent) {
	StringBuffer xmlstr = new StringBuffer();
	
	if (getRecordSize() <= 1)
	{
		return xmlstr;
	}
	xmlstr.append(getIndent(indent)).append("<jSyncManagerAddressRecord>\n");
	
	xmlstr.append(super.getXML(indent + 1));

	if (getSurname() != null || getGivenName() != null) {
		xmlstr.append(getIndent(indent + 1)).append("<name>\n");
		if (getSurname() != null) {
			xmlstr.append(getIndent(indent + 2)).append("<surname>").append(escape(getSurname())).append("</surname>\n");
		}
		if (getGivenName() != null) {
			xmlstr.append(getIndent(indent + 2)).append("<givenname>").append(escape(getGivenName())).append("</givenname>\n");
		}
		xmlstr.append(getIndent(indent + 1)).append("</name>\n");
	}
	if (getTitle() != null)
		xmlstr.append(getIndent(indent + 1)).append("<title>").append(escape(getTitle())).append("</title>\n");
	if (getCompany() != null)
		xmlstr.append(getIndent(indent + 1)).append("<company>").append(escape(getCompany())).append("</company>\n");
	if (getAddress() != null || getCity() != null || getProvince() != null || 
		getPostalCode() != null || getCountry() != null)
	{
		xmlstr.append(getIndent(indent + 1)).append("<address>\n");
		if (getAddress() != null)
			xmlstr.append(getIndent(indent + 2)).append("<street>").append(escape(getAddress())).append("</street>\n");
		if (getCity() != null)
			xmlstr.append(getIndent(indent + 2)).append("<city>").append(escape(getCity())).append("</city>\n");
		if (getProvince() != null)
			xmlstr.append(getIndent(indent + 2)).append("<province>").append(escape(getProvince())).append("</province>\n");
		if (getPostalCode() != null)
			xmlstr.append(getIndent(indent + 2)).append("<postalcode>").append(escape(getPostalCode())).append("</postalcode>\n");
		if (getCountry() != null)
			xmlstr.append(getIndent(indent + 2)).append("<country>").append(escape(getCountry())).append("</country>\n");
		xmlstr.append(getIndent(indent + 1)).append("</address>\n");
	}
	if (getPhones().length > 0)
	{
		for(int i=0;i<MAX_PHONES;i++) {
			if(getPhones(i) != null) {
				xmlstr.append(getIndent(indent + 1)).append("<phone>\n");
				xmlstr.append(getIndent(indent + 2)).append("<phonefieldtitle>").append(escape(getPhoneFieldTitle(i))).append("</phonefieldtitle>\n");
				xmlstr.append(getIndent(indent + 2)).append("<phonefield>").append(escape(getPhones(i))).append("</phonefield>\n");
				xmlstr.append(getIndent(indent + 1)).append("</phone>\n");
			}
		}
	}
	for (int i = 0; i < MAX_CUSTOMFIELDS; i++) {
		if (getCustomField(i) != null)
			xmlstr.append(getIndent(indent + 1)).append("<customfield>").append(escape(getCustomField(i))).append("</customfield>\n");
	}
    if (getNote() != null && getNote().length() > 0) {
        xmlstr.append(getIndent(indent + 1)).append("<note>").append(escape(getNote())).append("</note>\n");
    }
	xmlstr.append(getIndent(indent + 1)).append("<displayforlist>").append(getDisplayForList()).append("</displayforlist>\n");
	
	xmlstr.append(getIndent(indent)).append("</jSyncManagerAddressRecord>\n");
	return xmlstr;
} //end-method

// ==========================================================================

}
