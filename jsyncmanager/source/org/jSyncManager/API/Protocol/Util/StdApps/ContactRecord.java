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
// $Id: ContactRecord.java,v 3.3 2005/04/23 23:42:07 wareagle Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util.StdApps;

import java.util.Calendar;
import java.util.Date;

import org.jSyncManager.API.Protocol.Util.DLPRecord;
import org.jSyncManager.API.Protocol.Util.ParseException;
import org.jSyncManager.API.Tools.StringManipulator;
import org.jSyncManager.API.Tools.UnsignedByte;

// ==========================================================================

/**
 * A class to represent the structure and data of a record from the Contact handheld application
 * only for Palm T5
 * 
 * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt; <br>
 *         Last modified by: $Author: wareagle $ on $Date: 2005/04/23 23:42:07 $.
 * @version $Revision: 3.3 $
 */

/*
 * Notes: Fotos don't have a flag.
 * 
 */

// TODO birthday-reminder-support is missing
public class ContactRecord extends DLPRecord {

	private static final long serialVersionUID = -5857868209727593491L;

	/** The maximum number of phone/fax/mobile/e-mail fields. */
	public static final int MAX_PHONES = 7;

	/** The maximum number of address fields. */
	public static final int MAX_ADDRESSES = 3;

	/** The maximum number of custom fields allowed. */
	public static final int MAX_CUSTOMFIELDS = 9;

	/** The maximum number of phone labels allowed. */
	public static final int MAX_PHONELABELS = 8;

	/** The maximum number of instantmessangers allowed. */
	public static final int MAX_INSTANTMESSENGERS = 2;

	private static java.util.ResourceBundle resJSyncManResources = java.util.ResourceBundle
			.getBundle("org.jSyncManager.API.Resources.Text.JSyncManAPIResources");

	private String surname = null;

	private String givenName = null;

	private String title = null;

	private byte[] photo = null;

	private Date birthday = null;

	private boolean birthday_reminder = false;

	private String company = null;

	private java.lang.String[] addresses = new String[MAX_ADDRESSES];

	private java.lang.String[] phones = new String[MAX_PHONES];

	private java.lang.String[] instantmessengers = new String[MAX_INSTANTMESSENGERS];

	private String website = null;

	private String private_address = null;

	private String private_city = null;

	private String private_province = null;

	private String private_postalCode = null;

	private String private_country = null;

	private String company_address = null;

	private String company_city = null;

	private String company_province = null;

	private String company_postalCode = null;

	private String company_country = null;

	private String other_address = null;

	private String other_city = null;

	private String other_province = null;

	private String other_postalCode = null;

	private String other_country = null;

	private java.lang.String[] customFields = new String[MAX_CUSTOMFIELDS];

	private String note = null;

	// private boolean[] dataFlags = new boolean[MAX_DATAFLAGS];
	private long contentFlags = 0;

	private int displayForList = 0;

	private int[] phoneFieldOrders = new int[MAX_PHONES];

	private int[] instantmessengerFieldOrders = new int[MAX_INSTANTMESSENGERS];

	private int[] addressFieldOrders = new int[MAX_ADDRESSES];

	// Record flags
	// Note: the first 13 bits are currently unused.

	/** A flag to denote that a birthday is present in this record. */
	public static final long BIRTHDAY_FLAG_1 = 0x00000800;// TODO why 2 times?

	public static final long BIRTHDAY_FLAG_2 = 0x00001000;// TODO why 2 times?

	/** A flag to denote that a birthday-reminder is present in this record. */
	public static final long BIRTHDAY_REMEMBER_FLAG = 0x00002000;

	/** A flag to denote that a note is present in this record. */
	public static final long NOTE_FLAG = 0x00000400;

	/** A flag to denote that the 1st Custom field is present in this record. */
	public static final long CUSTOM1_FLAG = ((long) 0x00004000) << 32;

	/** A flag to denote that the 2nd Custom field is present in this record. */
	public static final long CUSTOM2_FLAG = ((long) 0x00008000) << 32;

	/** A flag to denote that the 3rd Custom field is present in this record. */
	public static final long CUSTOM3_FLAG = ((long) 0x00010000) << 32;

	/** A flag to denote that the 4th Custom field is present in this record. */
	public static final long CUSTOM4_FLAG = ((long) 0x00020000) << 32;

	/** A flag to denote that the 5th Custom field is present in this record. */
	public static final long CUSTOM5_FLAG = ((long) 0x00040000) << 32;

	/** A flag to denote that the 6th Custom field is present in this record. */
	public static final long CUSTOM6_FLAG = ((long) 0x00080000) << 32;

	/** A flag to denote that the 7th Custom field is present in this record. */
	public static final long CUSTOM7_FLAG = ((long) 0x00100000) << 32;

	/** A flag to denote that the 8th Custom field is present in this record. */
	public static final long CUSTOM8_FLAG = ((long) 0x00200000) << 32;

	/** A flag to denote that the 9th Custom field is present in this record. */
	public static final long CUSTOM9_FLAG = ((long) 0x00400000) << 32;

	/** A flag to denote that a title (honourific) is present in this record. */
	public static final long TITLE_FLAG = ((long) 0x00000008) << 32;

	/** A flag to denote that a country is present in this record. */
	public static final long PRIVATE_COUNTRY_FLAG = 0x00000010;

	/** A flag to denote that a postal code is present in this record. */
	public static final long PRIVATE_POSTALCODE_FLAG = 0x00000008;

	/** A flag to denote that a province/state is present is this record. */
	public static final long PRIVATE_PROVINCE_FLAG = 0x00000004;

	/** A flag to denote that a cite is present is this record. */
	public static final long PRIVATE_CITY_FLAG = 0x00000002;

	/** A flag to denote that an address is present in this record. */
	public static final long PRIVATE_ADDRESS_FLAG = 0x00000001;

	/** A flag to denote that a country is present in this record. */
	public static final long COMPANY_COUNTRY_FLAG = ((long) 0x08000000) << 32;

	/** A flag to denote that a postal code is present in this record. */
	public static final long COMPANY_POSTALCODE_FLAG = ((long) 0x04000000) << 32;

	/** A flag to denote that a province/state is present is this record. */
	public static final long COMPANY_PROVINCE_FLAG = ((long) 0x02000000) << 32;

	/** A flag to denote that a cite is present is this record. */
	public static final long COMPANY_CITY_FLAG = ((long) 0x01000000) << 32;

	/** A flag to denote that an address is present in this record. */
	public static final long COMPANY_ADDRESS_FLAG = ((long) 0x00800000) << 32;

	/** A flag to denote that a country is present in this record. */
	public static final long OTHER_COUNTRY_FLAG = 0x00000200;

	/** A flag to denote that a postal code is present in this record. */
	public static final long OTHER_POSTALCODE_FLAG = 0x00000100;

	/** A flag to denote that a province/state is present is this record. */
	public static final long OTHER_PROVINCE_FLAG = 0x00000080;

	/** A flag to denote that a cite is present is this record. */
	public static final long OTHER_CITY_FLAG = 0x00000040;

	/** A flag to denote that an address is present in this record. */
	public static final long OTHER_ADDRESS_FLAG = 0x00000020;

	/** A flag to denote that phone entry #1 is present in this record. */
	public static final long PHONE1_FLAG = ((long) 0x000000010) << 32;

	/** A flag to denote that phone entry #2 is present in this record. */
	public static final long PHONE2_FLAG = ((long) 0x000000020) << 32;

	/** A flag to denote that phone entry #3 is present in this record. */
	public static final long PHONE3_FLAG = ((long) 0x000000040) << 32;

	/** A flag to denote that phone entry #4 is present in this record. */
	public static final long PHONE4_FLAG = ((long) 0x000000080) << 32;

	/** A flag to denote that phone entry #5 is present in this record. */
	public static final long PHONE5_FLAG = ((long) 0x00000100) << 32;

	/** A flag to denote that phone entry #6 is present in this record. */
	public static final long PHONE6_FLAG = ((long) 0x00000200) << 32;

	/** A flag to denote that phone entry #7 is present in this record. */
	public static final long PHONE7_FLAG = ((long) 0x00000400) << 32;

	/**
	 * A flag to denote that instantmessangernumber #1 is present in this record.
	 */
	public static final long IM1_FLAG = ((long) 0x00000800) << 32;

	/**
	 * A flag to denote that instantmessangernumber #2 is present in this record.
	 */
	public static final long IM2_FLAG = ((long) 0x00001000) << 32;

	/** A flag to denote that a bensite is present in this record. */
	public static final long WEBSITE_FLAG = ((long) 0x00002000) << 32;

	/** A flag to denote that a birthday is present in this record. */
	public static final long BIRTHDAY_FLAG = 0x00000000;

	/** A flag to denote that a company name is present in this record. */
	public static final long COMPANY_FLAG = ((long) 0x000000004) << 32;

	/** A flag to denote that a given name is present in this record. */
	public static final long GIVENNAME_FLAG = ((long) 0x00000002) << 32;

	/** A flag to denote that a sur/family name is present in this record. */
	public static final long SURNAME_FLAG = ((long) 0x00000001) << 32;

	// Phone field label entry values

	/** Denotes that this phone field is a work telephone number. */
	public static final long WORK_LABEL = 0;

	/** Denotes that this phone field is a home telephone number. */
	public static final long HOME_LABEL = 1;

	/** Denotes that this phone field is a facsimilie (fax) telephone number. */
	public static final long FAX_LABEL = 2;

	/** Denotes that this phone field is an "other" phone number. */
	public static final long OTHER_LABEL = 3;

	/** Denotes that this phone field is an e-mail address. */
	public static final long EMAIL_LABEL = 4;

	/** Denotes that this phone field is a "main" telephone number. */
	public static final long MAIN_LABEL = 5;

	/** Denotes that this phone field is a pager telephone number. */
	public static final long PAGER_LABEL = 6;

	/** Denotes that this phone field is a mobile/cellular telephone number. */
	public static final long MOBILE_LABEL = 7;

	// ==========================================================================

	/**
	 * Construct a new, empty contact record with null/default values.
	 */
	public ContactRecord() {
	} // end-constructor

	// --------------------------------------------------------------------------

	/**
	 * Construct a new Contact Record object based on the provided record input from the handheld.
	 * 
	 * @param record
	 *            a DLPRecord object containing an Contact record byte array.
	 */
	public ContactRecord(DLPRecord record) throws ParseException {
		this.recordID = record.getRecordID();
		this.index = record.getIndex();
		this.recordSize = record.getRecordSize();
		this.attributes = record.getAttributes();
		this.category = record.getCategory();
		this.data = record.getData();
		parseFields();
	} // end-method

	// --------------------------------------------------------------------------

	/**
	 * Check flags input long and return whether the flags are set or not.
	 * 
	 * @param flags
	 *            the flag to test.
	 * @return <b>true </b> if this flag is set, <b>false </b> otherwise.
	 */
	public boolean checkFlags(long flags) {
		return (contentFlags & flags) > 0;

	} // end-method

	// --------------------------------------------------------------------------

	/**
	 * This method allows for the manual setting of the contents bitmap for this contact record. The
	 * content bitmap is used to flag which elements of an contact record are present in this
	 * record. When converting this object to a PalmOS-compatible buffer, elements flagged in the
	 * bitmap will be included, while those not flagged are ignored. If value == <B>true </B>, all
	 * flags are set to 1 ( <B>true </B>) in contentFlags, otherwise they are are set to 0 (
	 * <B>false </B>).
	 * 
	 * @param flags
	 *            the flags which should be set / reset
	 * @param value
	 *            Boolean value of flags to be set / reset. ( <B>true </B>-> set, <B>false </B>->
	 *            reset).
	 */
	public void setFlags(long flags, boolean value) {
		if (value) {
			contentFlags |= flags;
		} else {
			contentFlags &= ~flags;
		}
	} // end-method

	// --------------------------------------------------------------------------

	/**
	 * Generates a byte array representation of this object, storing it in this objects data byte
	 * array.
	 * 
	 * @see CopyOfContactRecord#data
	 */
	public synchronized void generateData() {
		// protected synchronized void generateData() {//XXX
		// Generate the byte data array from the data contained within this
		// class
		// First, determine the size of the byte array
		// old int size=9; // 9 bytes for the header data
		int size = 9 + 4 + 1 + 3; // 17 bytes for the header data
		// 9 (old)
		// + 4 (new flags)
		// + 1 (phonefield-orders)
		// + 3 (unknown)

		int i = 0;

		if (checkFlags(SURNAME_FLAG))
			size += surname.length() + 1;
		if (checkFlags(GIVENNAME_FLAG))
			size += givenName.length() + 1;
		if (checkFlags(COMPANY_FLAG))
			size += company.length() + 1;
		if (checkFlags(TITLE_FLAG))
			size += title.length() + 1;

		if (checkFlags(IM1_FLAG))
			size += instantmessengers[0].length() + 1;
		if (checkFlags(IM2_FLAG))
			size += instantmessengers[1].length() + 1;
		if (checkFlags(WEBSITE_FLAG))
			size += website.length() + 1;

		if (checkFlags(PHONE1_FLAG))
			size += phones[0].length() + 1;
		if (checkFlags(PHONE2_FLAG))
			size += phones[1].length() + 1;
		if (checkFlags(PHONE3_FLAG))
			size += phones[2].length() + 1;
		if (checkFlags(PHONE4_FLAG))
			size += phones[3].length() + 1;
		if (checkFlags(PHONE5_FLAG))
			size += phones[4].length() + 1;
		if (checkFlags(PHONE6_FLAG))
			size += phones[5].length() + 1;
		if (checkFlags(PHONE7_FLAG))
			size += phones[6].length() + 1;

		if (checkFlags(PRIVATE_ADDRESS_FLAG))
			size += private_address.length() + 1;
		if (checkFlags(PRIVATE_CITY_FLAG))
			size += private_city.length() + 1;
		if (checkFlags(PRIVATE_PROVINCE_FLAG))
			size += private_province.length() + 1;
		if (checkFlags(PRIVATE_POSTALCODE_FLAG))
			size += private_postalCode.length() + 1;
		if (checkFlags(PRIVATE_COUNTRY_FLAG))
			size += private_country.length() + 1;

		if (checkFlags(COMPANY_ADDRESS_FLAG))
			size += company_address.length() + 1;
		if (checkFlags(COMPANY_CITY_FLAG))
			size += company_city.length() + 1;
		if (checkFlags(COMPANY_PROVINCE_FLAG))
			size += company_province.length() + 1;
		if (checkFlags(COMPANY_POSTALCODE_FLAG))
			size += company_postalCode.length() + 1;
		if (checkFlags(COMPANY_COUNTRY_FLAG))
			size += company_country.length() + 1;

		if (checkFlags(OTHER_ADDRESS_FLAG))
			size += other_address.length() + 1;
		if (checkFlags(OTHER_CITY_FLAG))
			size += other_city.length() + 1;
		if (checkFlags(OTHER_PROVINCE_FLAG))
			size += other_province.length() + 1;
		if (checkFlags(OTHER_POSTALCODE_FLAG))
			size += other_postalCode.length() + 1;
		if (checkFlags(OTHER_COUNTRY_FLAG))
			size += other_country.length() + 1;

		if (checkFlags(CUSTOM1_FLAG))
			size += customFields[0].length() + 1;
		if (checkFlags(CUSTOM2_FLAG))
			size += customFields[1].length() + 1;
		if (checkFlags(CUSTOM3_FLAG))
			size += customFields[2].length() + 1;
		if (checkFlags(CUSTOM4_FLAG))
			size += customFields[3].length() + 1;
		if (checkFlags(CUSTOM5_FLAG))
			size += customFields[4].length() + 1;
		if (checkFlags(CUSTOM6_FLAG))
			size += customFields[5].length() + 1;
		if (checkFlags(CUSTOM7_FLAG))
			size += customFields[6].length() + 1;
		if (checkFlags(CUSTOM8_FLAG))
			size += customFields[7].length() + 1;
		if (checkFlags(CUSTOM9_FLAG))
			size += customFields[8].length() + 1;

		if (checkFlags(NOTE_FLAG))
			size += note.length() + 1;
		// if (checkFlags(PHOTO_FLAG)) size+=photo.length()+1;

		if (checkFlags(BIRTHDAY_FLAG)) {
			size += 2 + 1;
			// System.out.println("DEBUG");
		} else {
			if (checkFlags(BIRTHDAY_FLAG_1) && checkFlags(BIRTHDAY_FLAG_2)) {
				size += 2 + 1;
				// System.out.println("DEBUG");
			}
		}

		// TODO if (checkFlags(BIRTHDAY_REMEMBER_FLAG)) size+=1; //XXX correct?

		data = new byte[size];

		// Next, add in the two bitmapped fields
		data[i++] = 0;

		data[i++] = (byte) ((phoneFieldOrders[5] << 4) | (byte) phoneFieldOrders[4]);
		data[i++] = (byte) ((phoneFieldOrders[3] << 4) | (byte) phoneFieldOrders[2]);
		data[i++] = (byte) ((phoneFieldOrders[1] << 4) | (byte) phoneFieldOrders[0]);
		data[i++] = (byte) ((phoneFieldOrders[6] << 4) | (byte) addressFieldOrders[2]);

		data[i++] = (byte) ((addressFieldOrders[1] << 4) | (byte) addressFieldOrders[0]);
		data[i++] = 0;
		data[i++] = (byte) ((instantmessengerFieldOrders[1] << 4) | (byte) instantmessengerFieldOrders[0]);

		i = UnsignedByte.copyLongToByteArray(contentFlags, data, i);

		// System.out.println(contentFlags);

		// Add in a null (for byte alignment)
		data[i++] = 0;

		// Finally, add in the fields
		if (checkFlags(SURNAME_FLAG)) {
			byte[] temp = surname.getBytes();
			System.arraycopy(temp, 0, data, i, temp.length);
			i += temp.length;
			data[i++] = 0;
		}

		if (checkFlags(GIVENNAME_FLAG)) {
			byte[] temp = givenName.getBytes();
			System.arraycopy(temp, 0, data, i, temp.length);
			i += temp.length;
			data[i++] = 0;
		}

		if (checkFlags(COMPANY_FLAG)) {
			byte[] temp = company.getBytes();
			System.arraycopy(temp, 0, data, i, temp.length);
			i += temp.length;
			data[i++] = 0;
		}

		if (checkFlags(TITLE_FLAG)) {
			byte[] temp = title.getBytes();
			System.arraycopy(temp, 0, data, i, temp.length);
			i += temp.length;
			data[i++] = 0;
		}

		if (checkFlags(PHONE1_FLAG)) {
			byte[] temp = phones[0].getBytes();
			System.arraycopy(temp, 0, data, i, temp.length);
			i += temp.length;
			data[i++] = 0;
		}

		if (checkFlags(PHONE2_FLAG)) {
			byte[] temp = phones[1].getBytes();
			System.arraycopy(temp, 0, data, i, temp.length);
			i += temp.length;
			data[i++] = 0;
		}

		if (checkFlags(PHONE3_FLAG)) {
			byte[] temp = phones[2].getBytes();
			System.arraycopy(temp, 0, data, i, temp.length);
			i += temp.length;
			data[i++] = 0;
		}

		if (checkFlags(PHONE4_FLAG)) {
			byte[] temp = phones[3].getBytes();
			System.arraycopy(temp, 0, data, i, temp.length);
			i += temp.length;
			data[i++] = 0;
		}

		if (checkFlags(PHONE5_FLAG)) {
			byte[] temp = phones[4].getBytes();
			System.arraycopy(temp, 0, data, i, temp.length);
			i += temp.length;
			data[i++] = 0;
		}

		if (checkFlags(PHONE6_FLAG)) {
			byte[] temp = phones[5].getBytes();
			System.arraycopy(temp, 0, data, i, temp.length);
			i += temp.length;
			data[i++] = 0;
		}

		if (checkFlags(PHONE7_FLAG)) {
			byte[] temp = phones[6].getBytes();
			System.arraycopy(temp, 0, data, i, temp.length);
			i += temp.length;
			data[i++] = 0;
		}

		if (checkFlags(IM1_FLAG)) {
			byte[] temp = instantmessengers[0].getBytes();
			System.arraycopy(temp, 0, data, i, temp.length);
			i += temp.length;
			data[i++] = 0;
		}

		if (checkFlags(IM2_FLAG)) {
			byte[] temp = instantmessengers[1].getBytes();
			System.arraycopy(temp, 0, data, i, temp.length);
			i += temp.length;
			data[i++] = 0;
		}
		if (checkFlags(WEBSITE_FLAG)) {
			byte[] temp = website.getBytes();
			System.arraycopy(temp, 0, data, i, temp.length);
			i += temp.length;
			data[i++] = 0;
		}

		if (checkFlags(CUSTOM1_FLAG)) {
			byte[] temp = customFields[0].getBytes();
			System.arraycopy(temp, 0, data, i, temp.length);
			i += temp.length;
			data[i++] = 0;
		}

		if (checkFlags(CUSTOM2_FLAG)) {
			byte[] temp = customFields[1].getBytes();
			System.arraycopy(temp, 0, data, i, temp.length);
			i += temp.length;
			data[i++] = 0;
		}

		if (checkFlags(CUSTOM3_FLAG)) {
			byte[] temp = customFields[2].getBytes();
			System.arraycopy(temp, 0, data, i, temp.length);
			i += temp.length;
			data[i++] = 0;
		}

		if (checkFlags(CUSTOM4_FLAG)) {
			byte[] temp = customFields[3].getBytes();
			System.arraycopy(temp, 0, data, i, temp.length);
			i += temp.length;
			data[i++] = 0;
		}

		if (checkFlags(CUSTOM5_FLAG)) {
			byte[] temp = customFields[4].getBytes();
			System.arraycopy(temp, 0, data, i, temp.length);
			i += temp.length;
			data[i++] = 0;
		}

		if (checkFlags(CUSTOM6_FLAG)) {
			byte[] temp = customFields[5].getBytes();
			System.arraycopy(temp, 0, data, i, temp.length);
			i += temp.length;
			data[i++] = 0;
		}

		if (checkFlags(CUSTOM7_FLAG)) {
			byte[] temp = customFields[6].getBytes();
			System.arraycopy(temp, 0, data, i, temp.length);
			i += temp.length;
			data[i++] = 0;
		}

		if (checkFlags(CUSTOM8_FLAG)) {
			byte[] temp = customFields[7].getBytes();
			System.arraycopy(temp, 0, data, i, temp.length);
			i += temp.length;
			data[i++] = 0;
		}

		if (checkFlags(CUSTOM9_FLAG)) {
			byte[] temp = customFields[8].getBytes();
			System.arraycopy(temp, 0, data, i, temp.length);
			i += temp.length;
			data[i++] = 0;
		}

		if (checkFlags(COMPANY_ADDRESS_FLAG)) {
			byte[] temp = company_address.getBytes();
			System.arraycopy(temp, 0, data, i, temp.length);
			i += temp.length;
			data[i++] = 0;
		}

		if (checkFlags(COMPANY_CITY_FLAG)) {
			byte[] temp = company_city.getBytes();
			System.arraycopy(temp, 0, data, i, temp.length);
			i += temp.length;
			data[i++] = 0;
		}

		if (checkFlags(COMPANY_PROVINCE_FLAG)) {
			byte[] temp = company_province.getBytes();
			System.arraycopy(temp, 0, data, i, temp.length);
			i += temp.length;
			data[i++] = 0;
		}

		if (checkFlags(COMPANY_POSTALCODE_FLAG)) {
			byte[] temp = company_postalCode.getBytes();
			System.arraycopy(temp, 0, data, i, temp.length);
			i += temp.length;
			data[i++] = 0;
		}

		if (checkFlags(COMPANY_COUNTRY_FLAG)) {
			byte[] temp = company_country.getBytes();
			System.arraycopy(temp, 0, data, i, temp.length);
			i += temp.length;
			data[i++] = 0;
		}

		if (checkFlags(PRIVATE_ADDRESS_FLAG)) {
			byte[] temp = private_address.getBytes();
			System.arraycopy(temp, 0, data, i, temp.length);
			i += temp.length;
			data[i++] = 0;
		}

		if (checkFlags(PRIVATE_CITY_FLAG)) {
			byte[] temp = private_city.getBytes();
			System.arraycopy(temp, 0, data, i, temp.length);
			i += temp.length;
			data[i++] = 0;
		}

		if (checkFlags(PRIVATE_PROVINCE_FLAG)) {
			byte[] temp = private_province.getBytes();
			System.arraycopy(temp, 0, data, i, temp.length);
			i += temp.length;
			data[i++] = 0;
		}

		if (checkFlags(PRIVATE_POSTALCODE_FLAG)) {
			byte[] temp = private_postalCode.getBytes();
			System.arraycopy(temp, 0, data, i, temp.length);
			i += temp.length;
			data[i++] = 0;
		}

		if (checkFlags(PRIVATE_COUNTRY_FLAG)) {
			byte[] temp = private_country.getBytes();
			System.arraycopy(temp, 0, data, i, temp.length);
			i += temp.length;
			data[i++] = 0;
		}

		if (checkFlags(OTHER_ADDRESS_FLAG)) {
			byte[] temp = other_address.getBytes();
			System.arraycopy(temp, 0, data, i, temp.length);
			i += temp.length;
			data[i++] = 0;
		}

		if (checkFlags(OTHER_CITY_FLAG)) {
			byte[] temp = other_city.getBytes();
			System.arraycopy(temp, 0, data, i, temp.length);
			i += temp.length;
			data[i++] = 0;
		}

		if (checkFlags(OTHER_PROVINCE_FLAG)) {
			byte[] temp = other_province.getBytes();
			System.arraycopy(temp, 0, data, i, temp.length);
			i += temp.length;
			data[i++] = 0;
		}

		if (checkFlags(OTHER_POSTALCODE_FLAG)) {
			byte[] temp = other_postalCode.getBytes();
			System.arraycopy(temp, 0, data, i, temp.length);
			i += temp.length;
			data[i++] = 0;
		}

		if (checkFlags(OTHER_COUNTRY_FLAG)) {
			byte[] temp = other_country.getBytes();
			System.arraycopy(temp, 0, data, i, temp.length);
			i += temp.length;
			data[i++] = 0;
		}

		if (checkFlags(NOTE_FLAG)) {
			byte[] temp = note.getBytes();
			System.arraycopy(temp, 0, data, i, temp.length);
			i += temp.length;
			data[i++] = 0;
		}

		// if (checkFlags(BIRTHDAY_FLAG)) {
		if (checkFlags(BIRTHDAY_FLAG_1) && checkFlags(BIRTHDAY_FLAG_2)) {

			Calendar calendar = Calendar.getInstance();
			calendar.setTime(birthday);

			long day = calendar.get(Calendar.DAY_OF_MONTH);
			long month = calendar.get(Calendar.MONTH);
			long year = calendar.get(Calendar.YEAR);
			month++;// in java january=0 on palm january=1
			year = year - 1904;// the palm-year begins with 1904

			// the year are bits 1-7 of the first byte
			// so shift 9 bit to left
			year = year << 9;
			// the month is the last bit of the first byte and the first 3 bit
			// of the second byte
			// so shift 5 byte to left
			month = month << 5;

			// the day is the bit 2-8 of the second byte
			// so do nothing;
			// day = day;
			long sum = year + month + day;

			byte byte1 = (byte) ((sum & 0xFF00) >> 8);
			byte byte2 = (byte) (sum & 0x00FF);

			byte[] temp = { byte1, byte2 };

			System.arraycopy(temp, 0, data, i, temp.length);
			i += temp.length;
			data[i++] = 0;
		}

		// add Photo start
		if (photo != null) {
			// TODO These values look like they are working, but are they alwways correct?

			byte byte1 = 66;
			byte byte2 = 100;
			byte byte3 = 48;
			byte byte4 = 48;

			byte byte5;
			byte byte6;
			byte5 = (byte) (((photo.length + 2) & 0xff00) >> 8);
			byte6 = (byte) ((photo.length + 2) & 0x00ff);

			byte byte7 = 0;
			byte byte8 = 1;

			byte[] temp;

			temp = new byte[8];
			temp[0] = byte1;
			temp[1] = byte2;
			temp[2] = byte3;
			temp[3] = byte4;
			temp[4] = byte5;
			temp[5] = byte6;
			temp[6] = byte7;
			temp[7] = byte8;

			byte[] newData = new byte[data.length + temp.length + photo.length];

			int a = 0;
			for (int counter = 0; counter < data.length; counter++) {
				newData[a++] = data[counter];
			}
			for (int counter = 0; counter < data.length; counter++) {
				newData[a++] = data[counter];
			}
			for (int counter = 0; counter < data.length; counter++) {
				newData[a++] = data[counter];
			}

			data = newData;
			size = newData.length;
		}
		// add Photo end

	} // end-method

	// --------------------------------------------------------------------------

	/**
	 * Gets the address information from this record, if present. If address data is not present,
	 * null will be returned.
	 * 
	 * @return the information from the address field, or null if it's not present.
	 */
	public String getPrivateAddress() {
		return private_address;
	} // end-method

	public String getCompanyAddress() {
		return company_address;
	} // end-method

	public String getOtherAddress() {
		return other_address;
	} // end-method

	// --------------------------------------------------------------------------

	/**
	 * Gets the private-city information from this record, if present. If city data is not present,
	 * null will be returned.
	 * 
	 * @return the information from the private-city field, or null if it's not present.
	 */
	public String getPrivateCity() {
		return private_city;
	} // end-method

	/**
	 * Gets the company-city information from this record, if present. If city data is not present,
	 * null will be returned.
	 * 
	 * @return the information from the company-city field, or null if it's not present.
	 */
	public String getCompanyCity() {
		return company_city;
	} // end-method

	/**
	 * Gets the other-city information from this record, if present. If city data is not present,
	 * null will be returned.
	 * 
	 * @return the information from the other-city field, or null if it's not present.
	 */
	public String getOtherCity() {
		return other_city;
	} // end-method

	// --------------------------------------------------------------------------

	/**
	 * Gets the company information from this record, if present. If company data is not present,
	 * null will be returned.
	 * 
	 * @return the information from the company field, or null if it's not present.
	 */
	public String getCompany() {
		return company;
	} // end-method

	// --------------------------------------------------------------------------

	/**
	 * Gets the country information from this record, if present. If country data is not present,
	 * null will be returned.
	 * 
	 * @return the information from the country field, or null if it's not present.
	 */
	public String getPrivateCountry() {
		return private_country;
	} // end-method

	public String getCompanyCountry() {
		return company_country;
	} // end-method

	public String getOtherCountry() {
		return other_country;
	} // end-method

	// --------------------------------------------------------------------------

	/**
	 * Gets the specified custom field information from this record, if present. If the specified
	 * custom field data is not present, null will be returned.
	 * 
	 * @param i
	 *            the custom field to retreive data from.
	 * @return the information from the specified custom field, or null if it's not present.
	 */
	public java.lang.String getCustomField(int i) {
		return customFields[i];
	} // end-method

	// --------------------------------------------------------------------------

	/**
	 * Gets the custom field information from this record, if present.
	 * 
	 * @return the custom field information from this record, if present.
	 */
	public java.lang.String[] getCustomFields() {
		return customFields;
	} // end-method

	// --------------------------------------------------------------------------

	/**
	 * Returns the value of the "Display For List" flagset. This flagset is used to determine which
	 * fields should be displayed as a part of the phone list.
	 * 
	 * @return the value of the "Display For List" flagset.
	 */
	public int getDisplayForList() {
		return displayForList;
	} // end-method

	// --------------------------------------------------------------------------

	/**
	 * Gets the given (first) name information from this record, if present. If given name data is
	 * not present, null will be returned.
	 * 
	 * @return the information from the given name field, or null if it's not present.
	 */
	public String getGivenName() {
		return givenName;
	} // end-method

	// --------------------------------------------------------------------------

	/**
	 * Gets the note information from this record, if present. If note data is not present, null
	 * will be returned.
	 * 
	 * @return the information from the note, or null if it's not present.
	 */
	public String getNote() {
		return note;
	} // end-method

	// --------------------------------------------------------------------------

	/**
	 * Gets the phone field type information. This method returns an array listing the phone fields
	 * in use for this record, in order.
	 * 
	 * @return the phone field information.
	 */
	public int[] getPhoneFields() {
		return phoneFieldOrders;
	} // end-method

	// --------------------------------------------------------------------------

	/**
	 * Gets the specified phone field type.
	 * 
	 * @param i
	 *            the index of the phone field type to query.
	 * @return the phone field type indentifier.
	 */
	public int getPhoneField(int i) {
		return phoneFieldOrders[i % MAX_PHONES];
	} // end-method

	// --------------------------------------------------------------------------

	/**
	 * Gets the specified instantmessenger field type.
	 * 
	 * @param i
	 *            the index of the instantmessenger field type to query.
	 * @return the instantmassenger field type indentifier.
	 */
	public int getInstantmessengerField(int i) {
		return instantmessengerFieldOrders[i % MAX_INSTANTMESSENGERS];
	} // end-method

	// --------------------------------------------------------------------------

	/**
	 * Gets the specified address field type.
	 * 
	 * @param i
	 *            the index of the address field type to query.
	 * @return the address field type indentifier.
	 */
	public int getAddressField(int i) {
		return addressFieldOrders[i % MAX_ADDRESSES];
	} // end-method

	// --------------------------------------------------------------------------

	/**
	 * Gets the title for the specified address field. This method will check the address field type
	 * for the selected field ID, and will return the name of this field.
	 * 
	 * @param fieldID
	 *            the ID of the field to retreive the name for.
	 * @return the title for the specified address field.
	 */

	public String getAddressFieldTitle(int fieldID) {
		switch (fieldID % MAX_ADDRESSES) {
		case 0:
			return resJSyncManResources.getString("Address_Private");
		case 1:
			return resJSyncManResources.getString("Address_Work");
		case 2:
			return resJSyncManResources.getString("Address_Other");
		default:
			return resJSyncManResources.getString("Address_Unknown") + " (" + fieldID + "):";
		}
	} // end-method

	// --------------------------------------------------------------------------

	/**
	 * Gets the title for the specified instantmessenger field. This method will check the
	 * instantmessenger field type for the selected field ID, and will return the name of this
	 * field.
	 * 
	 * @param fieldID
	 *            the ID of the field to retreive the name for.
	 * @return the title for the specified instantmessenger field.
	 */

	public String getInstantmessangerFieldTitle(int fieldID) {
		switch ((fieldID + 1) % MAX_INSTANTMESSENGERS) {
		case 1:
			return resJSyncManResources.getString("AIM");
		case 2:
			return resJSyncManResources.getString("MSN");
		case 3:
			return resJSyncManResources.getString("Yahoo");
		case 4:
			return resJSyncManResources.getString("AOL_ICQ");
		case 5:
			return resJSyncManResources.getString("IM");
		default:
			return resJSyncManResources.getString("Unknown") + " (" + fieldID + "):";
		}
	} // end-method

	// --------------------------------------------------------------------------

	/**
	 * Gets the title for the specified phone field. This method will check the phone field type for
	 * the selected field ID, and will return the name of this field.
	 * 
	 * @param fieldID
	 *            the ID of the field to retreive the name for.
	 * @return the title for the specified phone field.
	 */
	public String getPhoneFieldTitle(int fieldID) {
		switch (fieldID % MAX_PHONELABELS) {
		case 0:
			return resJSyncManResources.getString("Work_Phone");
		case 1:
			return resJSyncManResources.getString("Home_Phone");
		case 2:
			return resJSyncManResources.getString("Fax");
		case 3:
			return resJSyncManResources.getString("Other");
		case 4:
			return resJSyncManResources.getString("E-Mail");
		case 5:
			return resJSyncManResources.getString("Main_Phone");
		case 6:
			return resJSyncManResources.getString("Pager");
		case 7:
			return resJSyncManResources.getString("Mobile_Phone");
		default:
			return resJSyncManResources.getString("Unknown") + " (" + fieldID + "):";
		}
	} // end-method

	// --------------------------------------------------------------------------

	/**
	 * Gets all telephone data in this record, as Strings.
	 * 
	 * @return all telephone data in this record, as Strings.
	 */
	public java.lang.String[] getPhones() {
		return phones;
	} // end-method

	// --------------------------------------------------------------------------

	/**
	 * Get the phone information for the specified field.
	 * 
	 * @param i
	 *            the index of the phone field to query.
	 * @return the phone information for the specified field.
	 */
	public java.lang.String getPhones(int i) {
		return phones[i % MAX_PHONES];
	} // end-method

	// --------------------------------------------------------------------------
	public java.lang.String getInstantmessanger(int i) {
		return instantmessengers[i % MAX_INSTANTMESSENGERS];
	} // end-method

	// --------------------------------------------------------------------------
	public String getWebsite() {
		return website;
	} // end-method

	// --------------------------------------------------------------------------

	/**
	 * Gets the postal (zip) code information from this record, if present. If postal code data is
	 * not present, null will be returned.
	 * 
	 * @return the information from the postal code field, or null if it's not present.
	 */
	public String getPrivatePostalCode() {
		return private_postalCode;
	} // end-method

	public String getCompanyPostalCode() {
		return company_postalCode;
	} // end-method

	public String getOtherPostalCode() {
		return other_postalCode;
	} // end-method

	// --------------------------------------------------------------------------

	/**
	 * Gets the province information from this record, if present. If province data is not present,
	 * null will be returned.
	 * 
	 * @return the information from the province field, or null if it's not present.
	 */
	public String getPrivateProvince() {
		return private_province;
	} // end-method

	public String getCompanyProvince() {
		return company_province;
	} // end-method

	public String getOtherProvince() {
		return other_province;
	} // end-method

	// --------------------------------------------------------------------------

	/**
	 * Gets the state information from this record, if present. If state data is not present, null
	 * will be returned. Note that this method is identical to calling getProvince().
	 * 
	 * @return the information from the state field, or null if it's not present.
	 * @see CopyOfContactRecord#getProvince
	 */
	public String getPrivateState() {
		return private_province;
	} // end-method

	public String getCompanyState() {
		return company_province;
	} // end-method

	public String getOtherState() {
		return other_province;
	} // end-method

	// --------------------------------------------------------------------------

	/**
	 * Gets the surname (family name) information from this record, if present. If surname data is
	 * not present, null will be returned.
	 * 
	 * @return the information from the surname field, or null if it's not present.
	 */
	public String getSurname() {
		return surname;
	} // end-method

	// --------------------------------------------------------------------------

	/**
	 * Gets the title (honourific) information from this record, if present. If title data is not
	 * present, null will be returned.
	 * 
	 * @return the information from the title field, or null if it's not present.
	 */
	public String getTitle() {
		return title;
	} // end-method

	// --------------------------------------------------------------------------

	/**
	 * Gets the photo information from this record, if present. If photo data is not present, null
	 * will be returned.<br>
	 * The foto is a jpg-Image.
	 * 
	 * @return the information from the photo field, or null if it's not present.
	 */
	public byte[] getPhoto() {
		return photo;
	} // end-method

	// --------------------------------------------------------------------------

	/**
	 * Gets the birthday information from this record, if present. If birthday data is not present,
	 * null will be returned.
	 * 
	 * @return the information from the birthday field, or null if it's not present.
	 */
	public Date getBirthday() {
		return birthday;
	} // end-method

	/**
	 * Gets the birthday-reminder information from this record, if present. If birthday-reminder
	 * data is not present, null will be returned.
	 * 
	 * @return the information from the birthday-reminder field, or false if it's not present.
	 */
	public boolean getBirthdayReminder() {
		return birthday_reminder;
	} // end-method

	// --------------------------------------------------------------------------

	/**
	 * Parses the data array into a series of fields.
	 * 
	 * @throws ParseException
	 *             if the data cannot be parsed correctly.
	 */
	protected void parseFields() throws ParseException {
		// Parse out the record data from an array of bytes
		int i = 0;
		byte[] temp;

		i += 1; // Skip the first byte

		if (data == null || data.length <= 15) {
			return;
		}

		phoneFieldOrders[5] = (byte) ((data[i] & 0xF0) / 0x10);

		phoneFieldOrders[4] = data[i++] & 0x0F;
		phoneFieldOrders[3] = (byte) ((data[i] & 0xF0) >> 4);
		phoneFieldOrders[2] = data[i++] & 0x0F;
		phoneFieldOrders[1] = (byte) ((data[i] & 0xF0) >> 4);
		phoneFieldOrders[0] = data[i++] & 0x0F;

		phoneFieldOrders[6] = (byte) ((data[i] & 0xF0) >> 4);
		addressFieldOrders[2] = data[i++] & 0x0F;

		addressFieldOrders[1] = (byte) ((data[i] & 0xF0) >> 4);
		addressFieldOrders[0] = (data[i++] & 0x0F);

		int dummy1 = (byte) ((data[i] & 0xF0) >> 4);

		int dummy2 = (data[i++] & 0x0F);
		instantmessengerFieldOrders[1] = (byte) ((data[i] & 0xF0) >> 4);
		instantmessengerFieldOrders[0] = (data[i++] & 0x0F);

		// i+=3;

		// Next 8 bytes denote which entries are present
		contentFlags = UnsignedByte.unsignedBytes2Long(data[i++], data[i++], data[i++], data[i++], data[i++],
				data[i++], data[i++], data[i++]);
		// Now we get into the nitty-gritty - the records.
		// Read a record, figure out what it is, then set it.

		i++; // Skip alignment byte

		if (checkFlags(SURNAME_FLAG)) {
			// Parse out the surname
			temp = new byte[256];
			int j = 0;
			while (data[i] != 0) {
				temp[j++] = data[i++];
			}
			i++;
			surname = StringManipulator.strip(new String(temp));

		} else
			surname = null;

		if (checkFlags(GIVENNAME_FLAG)) {
			// Parse out the given name
			temp = new byte[256];
			int j = 0;
			while (data[i] != 0) {
				temp[j++] = data[i++];
			}
			i++;
			givenName = StringManipulator.strip(new String(temp));
		} else
			givenName = null;

		if (checkFlags(COMPANY_FLAG)) {
			// Parse out the company
			temp = new byte[256];
			int j = 0;
			while (data[i] != 0) {
				temp[j++] = data[i++];
			}
			i++;
			company = StringManipulator.strip(new String(temp));
		} else
			company = null;

		if (checkFlags(TITLE_FLAG)) {
			// Parse out the title
			temp = new byte[256];
			int j = 0;
			while (data[i] != 0) {
				temp[j++] = data[i++];
			}
			i++;
			title = StringManipulator.strip(new String(temp));
		} else
			title = null;

		if (checkFlags(PHONE1_FLAG)) {
			// Parse out the phone 1
			temp = new byte[256];
			int j = 0;
			while (data[i] != 0) {
				temp[j++] = data[i++];
			}
			i++;
			phones[0] = StringManipulator.strip(new String(temp));
		} else
			phones[0] = null;

		if (checkFlags(PHONE2_FLAG)) {
			// Parse out the phone 2
			temp = new byte[256];
			int j = 0;
			while (data[i] != 0) {
				temp[j++] = data[i++];
			}
			i++;
			phones[1] = StringManipulator.strip(new String(temp));
		} else
			phones[1] = null;

		if (checkFlags(PHONE3_FLAG)) {
			// Parse out the phone 3rd phone field
			temp = new byte[256];
			int j = 0;
			while (data[i] != 0) {
				temp[j++] = data[i++];
			}
			i++;
			phones[2] = StringManipulator.strip(new String(temp));
		} else
			phones[2] = null;

		if (checkFlags(PHONE4_FLAG)) {
			// Parse out the phone 4th phone field
			temp = new byte[256];
			int j = 0;
			while (data[i] != 0) {
				temp[j++] = data[i++];
			}
			i++;
			phones[3] = StringManipulator.strip(new String(temp));
		} else
			phones[3] = null;

		if (checkFlags(PHONE5_FLAG)) {
			// Parse out the 5th phone field
			temp = new byte[256];
			int j = 0;
			while (data[i] != 0) {
				temp[j++] = data[i++];
			}
			i++;
			phones[4] = StringManipulator.strip(new String(temp));
		} else
			phones[4] = null;

		if (checkFlags(PHONE6_FLAG)) {
			// Parse out the 6th phone field
			temp = new byte[256];
			int j = 0;
			while (data[i] != 0) {
				temp[j++] = data[i++];
			}
			i++;
			phones[5] = StringManipulator.strip(new String(temp));
		} else
			phones[5] = null;

		if (checkFlags(PHONE7_FLAG)) {
			// Parse out the 7th phone field
			temp = new byte[256];
			int j = 0;
			while (data[i] != 0) {
				temp[j++] = data[i++];
			}
			i++;
			phones[6] = StringManipulator.strip(new String(temp));
		} else
			phones[6] = null;

		// InstantMessanger-Anfang
		if (checkFlags(IM1_FLAG)) {
			temp = new byte[256];
			int j = 0;
			while (data[i] != 0) {
				temp[j++] = data[i++];
			}
			i++;
			instantmessengers[0] = StringManipulator.strip(new String(temp));
		} else
			instantmessengers[0] = null;

		if (checkFlags(IM2_FLAG)) {
			temp = new byte[256];
			int j = 0;
			while (data[i] != 0) {
				temp[j++] = data[i++];
			}
			i++;
			instantmessengers[1] = StringManipulator.strip(new String(temp));
		} else
			instantmessengers[1] = null;
		// InstantMessanger-Ende

		// Website - Anfang
		if (checkFlags(WEBSITE_FLAG)) {
			// Parse out the website
			temp = new byte[256];
			int j = 0;
			while (data[i] != 0) {
				temp[j++] = data[i++];
			}
			i++;
			website = StringManipulator.strip(new String(temp));
		} else
			website = null;
		// Website - Ende

		if (checkFlags(CUSTOM1_FLAG)) {
			// Parse out the 1. custom field
			temp = new byte[256];
			int j = 0;
			while (data[i] != 0) {
				temp[j++] = data[i++];
			}
			i++;
			customFields[0] = StringManipulator.strip(new String(temp));
		} else
			customFields[0] = null;

		if (checkFlags(CUSTOM2_FLAG)) {
			// Parse out the 2. custom field
			temp = new byte[256];
			int j = 0;
			while (data[i] != 0) {
				temp[j++] = data[i++];
			}
			i++;
			customFields[1] = StringManipulator.strip(new String(temp));
		} else
			customFields[1] = null;

		if (checkFlags(CUSTOM3_FLAG)) {
			// Parse out the 3. custom field
			temp = new byte[256];
			int j = 0;
			while (data[i] != 0) {
				temp[j++] = data[i++];
			}
			i++;
			customFields[2] = StringManipulator.strip(new String(temp));
		} else
			customFields[2] = null;

		if (checkFlags(CUSTOM4_FLAG)) {
			// Parse out the 4. custom field
			temp = new byte[256];
			int j = 0;
			while (data[i] != 0) {
				temp[j++] = data[i++];
			}
			i++;
			customFields[3] = StringManipulator.strip(new String(temp));
		} else
			customFields[3] = null;

		if (checkFlags(CUSTOM5_FLAG)) {
			// Parse out the 5. custom field
			temp = new byte[256];
			int j = 0;
			while (data[i] != 0) {
				temp[j++] = data[i++];
			}
			i++;
			customFields[4] = StringManipulator.strip(new String(temp));
		} else
			customFields[4] = null;

		if (checkFlags(CUSTOM6_FLAG)) {
			// Parse out the 6. custom field
			temp = new byte[256];
			int j = 0;
			while (data[i] != 0) {
				temp[j++] = data[i++];
			}
			i++;
			customFields[5] = StringManipulator.strip(new String(temp));
		} else
			customFields[5] = null;

		if (checkFlags(CUSTOM7_FLAG)) {
			// Parse out the 7. custom field
			temp = new byte[256];
			int j = 0;
			while (data[i] != 0) {
				temp[j++] = data[i++];
			}
			i++;
			customFields[6] = StringManipulator.strip(new String(temp));
		} else
			customFields[6] = null;

		if (checkFlags(CUSTOM8_FLAG)) {
			// Parse out the 8. custom field
			temp = new byte[256];
			int j = 0;
			while (data[i] != 0) {
				temp[j++] = data[i++];
			}
			i++;
			customFields[7] = StringManipulator.strip(new String(temp));
		} else
			customFields[7] = null;

		if (checkFlags(CUSTOM9_FLAG)) {
			// Parse out the 9. custom field
			temp = new byte[256];
			int j = 0;
			while (data[i] != 0) {
				temp[j++] = data[i++];
			}
			i++;
			customFields[8] = StringManipulator.strip(new String(temp));
		} else
			customFields[8] = null;

		if (checkFlags(COMPANY_ADDRESS_FLAG)) {
			// Parse out the company adress
			temp = new byte[256];
			int j = 0;
			while (data[i] != 0) {
				temp[j++] = data[i++];
			}
			i++;
			company_address = StringManipulator.strip(new String(temp));
		} else
			company_address = null;

		if (checkFlags(COMPANY_CITY_FLAG)) {
			// Parse out the company city
			temp = new byte[256];
			int j = 0;
			while (data[i] != 0) {
				temp[j++] = data[i++];
			}
			i++;
			company_city = StringManipulator.strip(new String(temp));
		} else
			company_city = null;

		if (checkFlags(COMPANY_PROVINCE_FLAG)) {
			// Parse out the company province
			temp = new byte[256];
			int j = 0;
			while (data[i] != 0) {
				temp[j++] = data[i++];
			}
			i++;
			company_province = StringManipulator.strip(new String(temp));
		} else
			company_province = null;

		if (checkFlags(COMPANY_POSTALCODE_FLAG)) {
			// Parse out the company postale code
			temp = new byte[256];
			int j = 0;
			while (data[i] != 0) {
				temp[j++] = data[i++];
			}
			i++;
			company_postalCode = StringManipulator.strip(new String(temp));
		} else
			company_postalCode = null;

		if (checkFlags(COMPANY_COUNTRY_FLAG)) {
			// Parse out the company country
			temp = new byte[256];
			int j = 0;
			while (data[i] != 0) {
				temp[j++] = data[i++];
			}
			i++;
			company_country = StringManipulator.strip(new String(temp));
		} else
			company_country = null;

		//
		if (checkFlags(PRIVATE_ADDRESS_FLAG)) {
			// Parse out the private adress
			temp = new byte[256];
			int j = 0;
			while (data[i] != 0) {
				temp[j++] = data[i++];
			}
			i++;
			private_address = StringManipulator.strip(new String(temp));
		} else
			private_address = null;

		if (checkFlags(PRIVATE_CITY_FLAG)) {
			// Parse out the private city
			temp = new byte[256];
			int j = 0;
			while (data[i] != 0) {
				temp[j++] = data[i++];
			}
			i++;
			private_city = StringManipulator.strip(new String(temp));
		} else
			private_city = null;

		if (checkFlags(PRIVATE_PROVINCE_FLAG)) {
			// Parse out the private provice
			temp = new byte[256];
			int j = 0;
			while (data[i] != 0) {
				temp[j++] = data[i++];
			}
			i++;
			private_province = StringManipulator.strip(new String(temp));
		} else
			private_province = null;

		if (checkFlags(PRIVATE_POSTALCODE_FLAG)) {
			// Parse out the private postale code
			temp = new byte[256];
			int j = 0;
			while (data[i] != 0) {
				temp[j++] = data[i++];
			}
			i++;
			private_postalCode = StringManipulator.strip(new String(temp));
		} else
			private_postalCode = null;

		if (checkFlags(PRIVATE_COUNTRY_FLAG)) {
			// Parse out the private country
			temp = new byte[256];
			int j = 0;
			while (data[i] != 0) {
				temp[j++] = data[i++];
			}
			i++;
			private_country = StringManipulator.strip(new String(temp));
		} else
			private_country = null;

		if (checkFlags(OTHER_ADDRESS_FLAG)) {
			// Parse out the other address
			temp = new byte[256];
			int j = 0;
			while (data[i] != 0) {
				temp[j++] = data[i++];
			}
			i++;
			other_address = StringManipulator.strip(new String(temp));
		} else
			other_address = null;

		if (checkFlags(OTHER_CITY_FLAG)) {
			// Parse out the other city
			temp = new byte[256];
			int j = 0;
			while (data[i] != 0) {
				temp[j++] = data[i++];
			}
			i++;
			other_city = StringManipulator.strip(new String(temp));
		} else
			other_city = null;

		if (checkFlags(OTHER_PROVINCE_FLAG)) {
			// Parse out the other province
			temp = new byte[256];
			int j = 0;
			while (data[i] != 0) {
				temp[j++] = data[i++];
			}
			i++;
			other_province = StringManipulator.strip(new String(temp));
		} else
			other_province = null;

		if (checkFlags(OTHER_POSTALCODE_FLAG)) {
			// Parse out the other postale code
			temp = new byte[256];
			int j = 0;
			while (data[i] != 0) {
				temp[j++] = data[i++];
			}
			i++;
			other_postalCode = StringManipulator.strip(new String(temp));
		} else
			other_postalCode = null;

		if (checkFlags(OTHER_COUNTRY_FLAG)) {
			// Parse out the other country
			temp = new byte[256];
			int j = 0;
			while (data[i] != 0) {
				temp[j++] = data[i++];
			}
			i++;
			other_country = StringManipulator.strip(new String(temp));
		} else
			other_country = null;

		if (checkFlags(NOTE_FLAG)) {
			// Parse out the note
			temp = new byte[4096];
			int j = 0;
			while (data[i] != 0) {
				temp[j++] = data[i++];
			}
			i++;
			note = StringManipulator.strip(new String(temp));
		} else
			note = null;

		// // if (checkFlags(PHOTO_FLAG)) {//XXX
		// if (checkFlags(NOTE_FLAG)) {
		// // Parse out the photo
		// temp=new byte[4096];
		// int j=0;
		// while(data[i]!=0) {
		// temp[j++]=data[i++];
		// }
		// i++;
		// photo=StringManipulator.strip(new String(temp));
		// }
		// else photo = null;
		// System.out.println(surname+"\n"+photo+"----\n");

		if (checkFlags(BIRTHDAY_FLAG_1) && checkFlags(BIRTHDAY_FLAG_2)) {
			int month = 0;
			int year = 0;
			int day = 0;
			int byte1 = data[i++];
			int byte2 = data[i++];

			// the year are bits 1-7 of the first byte
			year = (byte1 & (128 + 64 + 32 + 16 + 8 + 4 + 2)) >> 1;

			// the month is the last bit of the first byte and the first 3 bit
			// of the second byte
			month = ((byte1 & 1) << 3) + ((byte2 & (128 + 64 + 32)) >> 5);
			month--;// the palm-month is 1..12 the java-month 0.11, so subtract
			// one

			// the day is the bit 2-8 of the second byte
			day = ((byte2 & (16 + 8 + 4 + 2 + 1)));
			Calendar cal = Calendar.getInstance();
			cal.set(year + 1904, month, day); // the palm saves the year-1904
			// (please don't ask why)

			birthday = cal.getTime();

			i++;
		} else
			birthday = null;

		// If there are any futher data-fields, then a foto has been added,
		// so first check if there are more byte!
		if (i < data.length) {

			byte tmp1 = 0;
			byte tmp2 = 0;
			byte tmp3 = 0;

			byte tmp4 = 0;
			byte tmp5 = 0;
			byte tmp6 = 0;
			byte tmp7 = 0;
			byte tmp8 = 0;

			tmp1 = data[i++];

			tmp2 = data[i++];// =100 (Auflösung?)
			tmp3 = data[i++];// Hoehe?
			tmp4 = data[i++];// Breite?
			tmp5 = data[i++];// =Anzahl Bytes 1/2
			tmp6 = data[i++];// =Anzahl Bytes 2/2
			tmp7 = data[i++];// =0
			tmp8 = data[i++];// =1

			photo = new byte[((tmp7 << 8) + tmp8) - 2];
			for (int n = 0; n < photo.length; n++) {
				photo[n] = data[i++];
			}

		}

	} // end-method

	// --------------------------------------------------------------------------

	/**
	 * Sets the address line for this record.
	 * 
	 * @param newValue
	 *            the address line for this record.
	 */
	public void setPrivateAddress(String newValue) {
		setFlags(PRIVATE_ADDRESS_FLAG, newValue != null);
		this.private_address = newValue;
	} // end-method

	public void setCompanyAddress(String newValue) {
		setFlags(COMPANY_ADDRESS_FLAG, newValue != null);
		this.company_address = newValue;
	} // end-method

	public void setOtherAddress(String newValue) {
		setFlags(OTHER_ADDRESS_FLAG, newValue != null);
		this.other_address = newValue;
	} // end-method

	// --------------------------------------------------------------------------

	/**
	 * Sets the city line for this record.
	 * 
	 * @param newValue
	 *            the city line for this record.
	 */
	public void setPrivateCity(String newValue) {
		setFlags(PRIVATE_CITY_FLAG, newValue != null);
		this.private_city = newValue;
	} // end-method

	public void setCompanyCity(String newValue) {
		setFlags(COMPANY_CITY_FLAG, newValue != null);
		this.company_city = newValue;
	} // end-method

	public void setOtherCity(String newValue) {
		setFlags(OTHER_CITY_FLAG, newValue != null);
		this.other_city = newValue;
	} // end-method

	// --------------------------------------------------------------------------

	/**
	 * Sets the company line for this record.
	 * 
	 * @param newValue
	 *            the company line for this record.
	 */
	public void setCompany(String newValue) {
		setFlags(COMPANY_FLAG, newValue != null);
		this.company = newValue;
	} // end-method

	// --------------------------------------------------------------------------

	/**
	 * Sets the country line for this record.
	 * 
	 * @param newValue
	 *            the country line for this record.
	 */
	public void setPrivateCountry(String newValue) {
		setFlags(PRIVATE_COUNTRY_FLAG, newValue != null);
		this.private_country = newValue;
	} // end-method

	public void setCompanyCountry(String newValue) {
		setFlags(COMPANY_COUNTRY_FLAG, newValue != null);
		this.company_country = newValue;
	} // end-method

	public void setOtherCountry(String newValue) {
		setFlags(OTHER_COUNTRY_FLAG, newValue != null);
		this.other_country = newValue;
	} // end-method

	// --------------------------------------------------------------------------

	/**
	 * Sets the custom fields for this record.
	 * 
	 * @param newValue
	 *            an array containing the data for the custom fields.
	 */
	public void setCustomFields(java.lang.String newValue[]) {
		customFields = newValue;
	} // end-method

	// --------------------------------------------------------------------------

	/**
	 * Sets the specified custom field to the specified data.
	 * 
	 * @param newValue
	 *            the data to set in the specified custom field.
	 * @param num
	 *            the custom field index to write the data to.
	 */
	public void setCustomField(java.lang.String newValue, int num) {
		if (num < 0 || num > MAX_CUSTOMFIELDS)
			return;
		long FLAG;

		switch (num) {
		case 0:
			FLAG = CUSTOM1_FLAG;
			break;
		case 1:
			FLAG = CUSTOM2_FLAG;
			break;
		case 2:
			FLAG = CUSTOM3_FLAG;
			break;
		case 3:
			FLAG = CUSTOM4_FLAG;
			break;
		case 4:
			FLAG = CUSTOM5_FLAG;
			break;
		case 5:
			FLAG = CUSTOM6_FLAG;
			break;
		case 6:
			FLAG = CUSTOM7_FLAG;
			break;
		case 7:
			FLAG = CUSTOM8_FLAG;
			break;
		default:
			FLAG = CUSTOM9_FLAG;
		}

		setFlags(FLAG, newValue != null);
		this.customFields[num % MAX_CUSTOMFIELDS] = newValue;
	} // end-method

	// --------------------------------------------------------------------------

	/**
	 * Sets the display for list bitmap to the specified value.
	 * 
	 * @param newValue
	 *            the new value for the display for list bitmap.
	 */
	public void setDisplayForList(int newValue) {
		this.displayForList = newValue;
	} // end-method

	// --------------------------------------------------------------------------

	/**
	 * Sets the given name field for this record.
	 * 
	 * @param newValue
	 *            the given name field for this record.
	 */
	public void setGivenName(String newValue) {
		setFlags(GIVENNAME_FLAG, newValue != null);
		this.givenName = newValue;
	} // end-method

	// --------------------------------------------------------------------------

	/**
	 * Sets the note for this record.
	 * 
	 * @param newValue
	 *            the note for this record.
	 */
	public void setNote(String newValue) {
		setFlags(NOTE_FLAG, newValue != null);
		this.note = newValue;
	} // end-method

	// --------------------------------------------------------------------------

	/**
	 * Sets the photo for this record.
	 * 
	 * @param newValue
	 *            the note for this record.
	 */
	public void setPhoto(byte[] newValue) {
		this.photo = newValue;
	} // end-method

	// --------------------------------------------------------------------------

	/**
	 * Sets the telephone fields for this record.
	 * 
	 * @param tmpOrders
	 *            the new phone field orders for this object.
	 */
	public void setPhoneFields(int tmpOrders[]) {
		phoneFieldOrders = tmpOrders;
	} // end-method

	// --------------------------------------------------------------------------

	/**
	 * Sets the type of a phone.
	 * 
	 * @param num
	 *            the phone entry index to set.
	 * @param newValue
	 *            the new type for the given phone entry.
	 * @deprecated use setPhoneType (changed parameter sequence matching setPhone to avoid
	 *             confusion).
	 */
	public void setPhoneField(int num, int newValue) {
		if (num < 0 || num > MAX_PHONES)
			return;
		phoneFieldOrders[num % MAX_PHONES] = newValue;
	} // end-method

	// --------------------------------------------------------------------------

	/**
	 * Sets the type of a phone field.
	 * 
	 * @param newValue
	 *            the new type for the given phone entry.
	 * @param num
	 *            the index number for the phone type to set.
	 */
	public void setPhoneType(int newValue, int num) {
		if (num < 0 || num > MAX_PHONES)
			return;
		phoneFieldOrders[num % MAX_PHONES] = newValue;
	} // end-method

	// --------------------------------------------------------------------------

	/**
	 * Set the phone data array to the specified value.
	 * 
	 * @param newValue
	 *            a new array containing phone data.
	 */
	public void setPhones(java.lang.String newValue[]) {
		long FLAG;
		for (int i = 0; i < MAX_PHONES; i++) {
			String tmpstr = null;
			if (i >= newValue.length) {
				tmpstr = null;
			} else {
				tmpstr = newValue[i];
			}
			switch (i) {
			case 0:
				FLAG = PHONE1_FLAG;
				break;
			case 1:
				FLAG = PHONE2_FLAG;
				break;
			case 2:
				FLAG = PHONE3_FLAG;
				break;
			case 3:
				FLAG = PHONE4_FLAG;
				break;
			case 4:
				FLAG = PHONE5_FLAG;
				break;
			case 5:
				FLAG = PHONE6_FLAG;
				break;
			default:
				FLAG = PHONE7_FLAG;
			}

			setFlags(FLAG, tmpstr != null);
			this.phones[i] = tmpstr;
		}
	} // end-method

	// --------------------------------------------------------------------------

	/**
	 * Sets the specified phone field to the specified value.
	 * 
	 * @param newValue
	 *            the data to write to the specified phone entry.
	 * @param num
	 *            the index of the phone entry to write the specified data to.
	 */
	public void setPhone(java.lang.String newValue, int num) {
		if (num < 0 || num > MAX_PHONES)
			return;
		long FLAG;

		switch (num) {
		case 0:
			FLAG = PHONE1_FLAG;
			break;
		case 1:
			FLAG = PHONE2_FLAG;
			break;
		case 2:
			FLAG = PHONE3_FLAG;
			break;
		case 3:
			FLAG = PHONE4_FLAG;
			break;
		case 4:
			FLAG = PHONE5_FLAG;
			break;
		case 5:
			FLAG = PHONE6_FLAG;
			break;
		default:
			FLAG = PHONE7_FLAG;
		}

		setFlags(FLAG, newValue != null);
		this.phones[num % MAX_PHONES] = newValue;
	} // end-method

	// --------------------------------------------------------------------------

	/**
	 * Sets the instantmassenger fields for this record.
	 * 
	 * @param tmpOrders
	 *            the new instantmassenger field orders for this object.
	 */
	public void setInstantmassengerFields(int tmpOrders[]) {
		instantmessengerFieldOrders = tmpOrders;
	} // end-method

	// --------------------------------------------------------------------------

	/**
	 * Sets the type of a instantmassenger.
	 * 
	 * @param num
	 *            the instantmassenger entry index to set.
	 * @param newValue
	 *            the new type for the given instantmassenger entry.
	 * @deprecated use setInstantmassengerType (changed parameter sequence matching
	 *             setInstantmassenger to avoid confusion).
	 */
	public void setInstantmassengerField(int num, int newValue) {
		if (num < 0 || num > MAX_INSTANTMESSENGERS)
			return;
		instantmessengerFieldOrders[num % MAX_INSTANTMESSENGERS] = newValue;
	} // end-method

	// --------------------------------------------------------------------------

	/**
	 * Sets the type of a instantmassenger field.
	 * 
	 * @param newValue
	 *            the new type for the given instantmassenger entry.
	 * @param num
	 *            the index number for the instantmassenger type to set.
	 */
	public void setInstantmassengerType(int newValue, int num) {
		if (num < 0 || num > MAX_INSTANTMESSENGERS)
			return;
		instantmessengerFieldOrders[num % MAX_INSTANTMESSENGERS] = newValue;
	} // end-method

	// --------------------------------------------------------------------------

	/**
	 * Set the instantmassenger data array to the specified value.
	 * 
	 * @param newValue
	 *            a new array containing instantmassenger data.
	 */
	public void setInstantmassengers(java.lang.String newValue[]) {
		long FLAG;
		for (int i = 0; i < MAX_INSTANTMESSENGERS; i++) {
			String tmpstr = null;
			if (i >= newValue.length) {
				tmpstr = null;
			} else {
				tmpstr = newValue[i];
			}
			switch (i) {
			case 0:
				FLAG = IM1_FLAG;
				break;
			case 1:
				FLAG = IM2_FLAG;
				break;
			default:
				FLAG = IM1_FLAG;
			}

			setFlags(FLAG, tmpstr != null);
			this.instantmessengers[i] = tmpstr;
		}
	} // end-method

	// --------------------------------------------------------------------------

	/**
	 * Sets the specified instantmassenger field to the specified value.
	 * 
	 * @param newValue
	 *            the data to write to the specified instantmassenger entry.
	 * @param num
	 *            the index of the instantmassenger entry to write the specified data to.
	 */
	public void setInstantmassenger(java.lang.String newValue, int num) {
		if (num < 0 || num > MAX_INSTANTMESSENGERS)
			return;
		long FLAG;

		switch (num) {
		case 0:
			FLAG = IM1_FLAG;
			break;
		case 1:
			FLAG = IM2_FLAG;
			break;
		default:
			FLAG = IM1_FLAG;
		}

		setFlags(FLAG, newValue != null);
		this.instantmessengers[num % MAX_INSTANTMESSENGERS] = newValue;
	} // end-method

	// --------------------------------------------------------------------------

	/**
	 * Sets the address fields for this record.
	 * 
	 * @param tmpOrders
	 *            the new address field orders for this object.
	 */
	public void setAddressFields(int tmpOrders[]) {
		addressFieldOrders = tmpOrders;
	} // end-method

	// --------------------------------------------------------------------------

	/**
	 * Sets the type of a address.
	 * 
	 * @param num
	 *            the address entry index to set.
	 * @param newValue
	 *            the new type for the given address entry.
	 * @deprecated use setAddressType (changed parameter sequence matching setAddress to avoid
	 *             confusion).
	 */
	public void setAddressField(int num, int newValue) {
		if (num < 0 || num > MAX_ADDRESSES)
			return;
		addressFieldOrders[num % MAX_ADDRESSES] = newValue;
	} // end-method

	// --------------------------------------------------------------------------

	/**
	 * Sets the type of a address field.
	 * 
	 * @param newValue
	 *            the new type for the given address entry.
	 * @param num
	 *            the index number for the address type to set.
	 */
	public void setAddressType(int newValue, int num) {
		if (num < 0 || num > MAX_ADDRESSES)
			return;
		addressFieldOrders[num % MAX_ADDRESSES] = newValue;
	} // end-method

	// --------------------------------------------------------------------------

	/**
	 * Sets the postal (zip) code line for this record.
	 * 
	 * @param newValue
	 *            the postal code line for this record.
	 */
	public void setPrivatePostalCode(String newValue) {
		setFlags(PRIVATE_POSTALCODE_FLAG, newValue != null);
		this.private_postalCode = newValue;
	} // end-method

	public void setCompanyPostalCode(String newValue) {
		setFlags(COMPANY_POSTALCODE_FLAG, newValue != null);
		this.company_postalCode = newValue;
	} // end-method

	public void setOtherPostalCode(String newValue) {
		setFlags(OTHER_POSTALCODE_FLAG, newValue != null);
		this.other_postalCode = newValue;
	} // end-method

	// --------------------------------------------------------------------------

	/**
	 * Sets the province line for this record.
	 * 
	 * @param newValue
	 *            the province line for this record.
	 */
	public void setPrivateProvince(String newValue) {
		setFlags(PRIVATE_PROVINCE_FLAG, newValue != null);
		this.private_province = newValue;
	} // end-method

	public void setCompanyProvince(String newValue) {
		setFlags(COMPANY_PROVINCE_FLAG, newValue != null);
		this.company_province = newValue;
	} // end-method

	public void setOtherProvince(String newValue) {
		setFlags(OTHER_PROVINCE_FLAG, newValue != null);
		this.other_province = newValue;
	} // end-method

	// --------------------------------------------------------------------------

	/**
	 * Sets the state line for this record. Note that this method is functionally identical to
	 * setProvince().
	 * 
	 * @see CopyOfContactRecord#setProvince
	 * @param newValue
	 *            the state line for this record.
	 */
	public void setPrivateState(String newValue) {
		setPrivateProvince(newValue);
	} // end-method

	public void setCompanyState(String newValue) {
		setCompanyProvince(newValue);
	} // end-method

	public void setOtherState(String newValue) {
		setOtherProvince(newValue);
	} // end-method

	// --------------------------------------------------------------------------

	/**
	 * Sets the surname (family name) line for this record.
	 * 
	 * @param newValue
	 *            the surname line for this record.
	 */
	public void setSurname(String newValue) {
		setFlags(SURNAME_FLAG, newValue != null);
		this.surname = newValue;
	} // end-method

	// --------------------------------------------------------------------------

	/**
	 * Sets the title (honourific) line for this record.
	 * 
	 * @param newValue
	 *            the title line for this record.
	 */
	public void setTitle(String newValue) {
		setFlags(TITLE_FLAG, newValue != null);
		this.title = newValue;
	} // end-method

	// --------------------------------------------------------------------------

	/**
	 * Sets the birthday line for this record.
	 * 
	 * @param newValue
	 *            the birthday line for this record.
	 */
	public void setBirthday(Date newValue) {
		setFlags(BIRTHDAY_FLAG, newValue != null); // TODO why 3 flags?
		setFlags(BIRTHDAY_FLAG_1, newValue != null); // TODO why 3 flags?
		setFlags(BIRTHDAY_FLAG_2, newValue != null); // TODO why 3 flags?

		this.birthday = newValue;
	} // end-method

	// --------------------------------------------------------------------------

	/**
	 * Converts this contact record to a human-readable String.
	 * 
	 * @return this contact record as a human-readable String.
	 */
	public String toString() {
		if (checkAttribute(DLPRecord.DELETED))
			return resJSyncManResources.getString("Deleted") + "\n";

		StringBuffer buf = new StringBuffer();

		if (getTitle() != null)
			buf.append("Title:                   " + getTitle() + "\n");
		if (getGivenName() != null)
			buf.append("First Name:              " + getGivenName() + "\n");
		if (getSurname() != null)
			buf.append("Surname:                 " + getSurname() + "\n");
		if (getCompany() != null)
			buf.append("Company:                 " + getCompany() + "\n");
		if (getPrivateAddress() != null)
			buf.append("Private - Address:       " + getPrivateAddress() + "\n");
		if (getPrivateCity() != null)
			buf.append("Private - City:          " + getPrivateCity() + "\n");
		if (getPrivateProvince() != null)
			buf.append("Private - Province:      " + getPrivateProvince() + "\n");
		if (getPrivatePostalCode() != null)
			buf.append("Private - Postal Code:   " + getPrivatePostalCode() + "\n");
		if (getPrivateCountry() != null)
			buf.append("Private - Country:       " + getPrivateCountry() + "\n");
		if (getCompanyAddress() != null)
			buf.append("Company - Address:       " + getCompanyAddress() + "\n");
		if (getCompanyCity() != null)
			buf.append("Company - City:          " + getCompanyCity() + "\n");
		if (getCompanyProvince() != null)
			buf.append("Company - Province:      " + getCompanyProvince() + "\n");
		if (getCompanyPostalCode() != null)
			buf.append("Company - Postal Code:   " + getCompanyPostalCode() + "\n");
		if (getCompanyCountry() != null)
			buf.append("Company - Country:       " + getCompanyCountry() + "\n");
		if (getOtherAddress() != null)
			buf.append("Other - Address:         " + getOtherAddress() + "\n");
		if (getOtherCity() != null)
			buf.append("Other - City:            " + getOtherCity() + "\n");
		if (getOtherProvince() != null)
			buf.append("Other - Province:        " + getOtherProvince() + "\n");
		if (getOtherPostalCode() != null)
			buf.append("Other - Postal Code:     " + getOtherPostalCode() + "\n");
		if (getOtherCountry() != null)
			buf.append("Other - Country:         " + getOtherCountry() + "\n");

		if (getPhoto() != null)
			buf.append("Photo:                   present\n");

		for (int i = 0; i < MAX_PHONES; i++) {
			if (getPhones(i) != null) {
				String temp = getPhoneFieldTitle(getPhoneField(i));
				buf.append(temp + ":");
				for (int j = temp.length(); j < 24; j++)
					buf.append(" ");
				buf.append(getPhones(i) + "\n");
			}
		}

		for (int i = 0; i < MAX_INSTANTMESSENGERS; i++)
			if (getInstantmessanger(i) != null)
				buf.append("IM " + i + ":                    " + getInstantmessanger(i) + "\n");

		if (getWebsite() != null)
			buf.append("Website:                 " + getWebsite() + "\n");

		for (int i = 0; i < MAX_CUSTOMFIELDS; i++)
			if (getCustomField(i) != null)
				buf.append("Custom " + i + ":                " + getCustomField(i) + "\n");

		if (getNote() != null)
			buf.append("Note:                    " + getNote() + "\n");

		return buf.toString();
	} // end-method

	// --------------------------------------------------------------------------

	/**
	 * Converts this contact record to a human-readable String, using the specified contact
	 * Application Block object. Calls to this toString method, with a valid Contact App Block
	 * object are more specific, as we are able to retreive custom field titles, and other
	 * database-global information.
	 * 
	 * @return this contact record as a human-readable String.
	 */
	public String toString(AddressAppBlock appBlock) {
		if (checkAttribute(DLPRecord.DELETED))
			return resJSyncManResources.getString("Deleted") + "\n";
		if (appBlock == null)
			return toString();

		StringBuffer buf = new StringBuffer();

		if (getTitle() != null)
			buf.append("Title:                   " + getTitle() + "\n");
		if (getGivenName() != null)
			buf.append("First Name:              " + getGivenName() + "\n");
		if (getSurname() != null)
			buf.append("Surname:                 " + getSurname() + "\n");
		if (getCompany() != null)
			buf.append("Company:                 " + getCompany() + "\n");
		if (getPrivateAddress() != null)
			buf.append("Private - Address:       " + getPrivateAddress() + "\n");
		if (getPrivateCity() != null)
			buf.append("Private - City:          " + getPrivateCity() + "\n");
		if (getPrivateProvince() != null)
			buf.append("Private - Province:      " + getPrivateProvince() + "\n");
		if (getPrivatePostalCode() != null)
			buf.append("Private - Postal Code:   " + getPrivatePostalCode() + "\n");
		if (getPrivateCountry() != null)
			buf.append("Private - Country:       " + getPrivateCountry() + "\n");
		if (getCompanyAddress() != null)
			buf.append("Company - Address:       " + getCompanyAddress() + "\n");
		if (getCompanyCity() != null)
			buf.append("Company - City:          " + getCompanyCity() + "\n");
		if (getCompanyProvince() != null)
			buf.append("Company - Province:      " + getCompanyProvince() + "\n");
		if (getCompanyPostalCode() != null)
			buf.append("Company - Postal Code:   " + getCompanyPostalCode() + "\n");
		if (getCompanyCountry() != null)
			buf.append("Company - Country:       " + getCompanyCountry() + "\n");
		if (getOtherCity() != null)
			buf.append("Other - City:            " + getOtherCity() + "\n");
		if (getOtherProvince() != null)
			buf.append("Other - Province:        " + getOtherProvince() + "\n");
		if (getOtherPostalCode() != null)
			buf.append("Other - Postal Code:     " + getOtherPostalCode() + "\n");
		if (getOtherCountry() != null)
			buf.append("Other - Country:         " + getOtherCountry() + "\n");

		for (int i = 0; i < MAX_PHONES; i++) {
			if (getPhones(i) != null) {
				String temp = getPhoneFieldTitle(getPhoneField(i));
				buf.append(temp + ":");
				for (int j = temp.length(); j < 24; j++)
					buf.append(" ");
				buf.append(getPhones(i) + "\n");
			}
		}

		for (int i = 0; i < MAX_INSTANTMESSENGERS; i++)
			if (getInstantmessanger(i) != null)
				buf.append("IM " + i + ":                    " + getInstantmessanger(i) + "\n");

		if (getWebsite() != null)
			buf.append("Website:                 " + getWebsite() + "\n");

		for (int i = 0; i < MAX_CUSTOMFIELDS; i++) {
			if (getCustomField(i) != null) {
				String temp = new String(appBlock.getFieldLabel(i + 14).trim() + ":");
				buf.append(temp);
				for (int k = temp.length(); k < 25; k++)
					buf.append(" ");
				buf.append(getCustomField(i) + "\n");
			}
		}

		if (getNote() != null)
			buf.append("Note:                    " + getNote() + "\n");

		return buf.toString();
	} // end-method

	// ==========================================================================

	// XXX Debugmethod
	public static void bytesToArray(String name, byte[] bytes) {
		System.out.println();
		System.out.println();
		System.out.println();
		System.out.println("private static byte[] bytes_" + name + ";");
		System.out.println("private static void m_" + name + "(){");
		int x = 0;
		System.out.println("bytes_" + name + "=new byte[]{");
		for (int i = 0; i < bytes.length; i++) {
			System.out.print(bytes[i] + ", ");
			if (x > 19) {
				x = 0;
				System.out.println();
			}
			x++;
		}
		System.out.println("};");
		System.out.println("}");
		System.out.println();
		System.out.println();
		System.out.println();

	}
} // end-class
