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
// $Id: ExpenseRecord.java,v 1.16 2003/04/23 00:22:52 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util.StdApps;

import org.jSyncManager.API.Protocol.Util.DLPRecord;
import org.jSyncManager.API.Protocol.Util.DLP_Date;
import java.util.Calendar;
import java.util.GregorianCalendar;
import org.jSyncManager.API.Tools.StringManipulator;

// ==========================================================================

/** Expense Record for the Palm Expense database.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2003/04/23 00:22:52 $.
  * @version $Revision: 1.16 $
  */

public class ExpenseRecord extends DLPRecord {
	private static java.util.ResourceBundle resJSyncManResources = java.util.ResourceBundle.getBundle("org.jSyncManager.API.Resources.Text.JSyncManAPIResources");
	private Calendar expenseDate;
	private byte expenseType;
	private byte paymentType;
	private byte currencyType;
	private String expenseAmount;
	private String expenseVendor;
	private String expenseCity;
	private String expenseAttendees;
	private String expenseNote;

	// Payment type codes
	public static final byte AMEX = 0;
	public static final byte CASH = 1;
	public static final byte CHEQUE = 2;
	public static final byte CREDIT_CARD = 3;
	public static final byte MASTERCARD = 4;
	public static final byte PREPAID = 5;
	public static final byte VISA = 6;
	public static final byte UNFILED = 7;

	// Expense type codes
	public static final byte AIRFARE = 0;
	public static final byte BREAKFAST = 1;
	public static final byte BUS = 2;
	public static final byte BUSINESS_MEALS = 3;
	public static final byte CAR_RENTAL = 4;
	public static final byte DINNER = 5;
	public static final byte ENTERTAINMENT = 6;
	public static final byte FAX = 7;
	public static final byte GAS = 8;
	public static final byte GIFTS = 9;
	public static final byte HOTEL = 10;
	public static final byte INCIDENTALS = 11;
	public static final byte LAUNDRY = 12;
	public static final byte LIMO = 13;
	public static final byte LODGING = 14;
	public static final byte LUNCH = 15;
	public static final byte MILEAGE = 16;
	public static final byte OTHER = 17;
	public static final byte PARKING = 18;
	public static final byte POSTAGE = 19;
	public static final byte SNACK = 20;
	public static final byte SUBWAY = 21;
	public static final byte SUPPLIES = 22;
	public static final byte TAXI = 23;
	public static final byte TELEPHONE = 24;
	public static final byte TIPS = 25;
	public static final byte TOLLS = 26;
	public static final byte TRAIN = 27;

// ==========================================================================
/** ExpenseRecord default constructor.
 */
public ExpenseRecord() {
	expenseDate = new GregorianCalendar();
	expenseType = 0;
	paymentType = 0;
	currencyType = 0;
	expenseAmount = "0.00";//$NON-NLS-1$
	expenseVendor = "null";//$NON-NLS-1$
	expenseCity = "null";//$NON-NLS-1$
	expenseAttendees = "null";//$NON-NLS-1$
	expenseNote = "";//$NON-NLS-1$
} // end-constructor

// --------------------------------------------------------------------------

/** ExpenseRecord constructor given the DLPRecord.
 * @param record org.jSyncManager.API.Protocol.Util.DLPRecord
 */

public ExpenseRecord(DLPRecord record) {
	this.recordID=record.getRecordID();
	this.index=record.getIndex();
	this.recordSize=record.getRecordSize();
	this.attributes=record.getAttributes();
	this.category=record.getCategory();
	this.data=record.getData();
	parseFields();
} // end-constructor

// ==========================================================================

/** Generate the raw data block from the existing fields.
 */
protected synchronized void generateData() {
	int i = 10 + getExpenseAmount().length() + getExpenseVendor().length() + getExpenseCity().length() + getExpenseAttendees().length() + getExpenseNote().length();
	data = new byte[i];
	char c = DLP_Date.calendar2DateType(getExpenseDate());
	int j = 0;
	data[j++] = (byte)((c & 0xff00) / 256);
	data[j++] = (byte)(c & 0xff);
	data[j++] = getExpenseType();
	data[j++] = getPaymentType();
	data[j++] = getCurrencyType();
	byte abyte0[] = getExpenseAmount().getBytes();
	for(int k = 0; k < abyte0.length; k++) data[j++] = abyte0[k];

	data[j++] = 0;
	abyte0 = getExpenseVendor().getBytes();
	for(int l = 0; l < abyte0.length; l++) data[j++] = abyte0[l];

	data[j++] = 0;
	abyte0 = getExpenseCity().getBytes();
	for(int i1 = 0; i1 < abyte0.length; i1++) data[j++] = abyte0[i1];

	data[j++] = 0;
	abyte0 = getExpenseAttendees().getBytes();
	for(int j1 = 0; j1 < abyte0.length; j1++) data[j++] = abyte0[j1];

	data[j++] = 0;
	abyte0 = getExpenseNote().getBytes();
	for(int k1 = 0; k1 < abyte0.length; k1++) data[j++] = abyte0[k1];

	data[j++] = 0;
} // end-method

// --------------------------------------------------------------------------

/** Return the currency type byte data value.
 * @return byte Data value for the currency type.
 */
public byte getCurrencyType() {
	return currencyType;
} // end-method

// --------------------------------------------------------------------------

/** Return the currency type as a String representation.
 * @return java.lang.String
 */
public String getCurrencyTypeAsString() {
	switch(getCurrencyType()) {
		case 0:		return resJSyncManResources.getString("Australia"); //$NON-NLS-1$
		case 1:		return resJSyncManResources.getString("Austria"); //$NON-NLS-1$
		case 2:		return resJSyncManResources.getString("Belgium"); //$NON-NLS-1$
		case 3:		return resJSyncManResources.getString("Brazil"); //$NON-NLS-1$
		case 4:		return resJSyncManResources.getString("Canada"); //$NON-NLS-1$
		case 5:		return resJSyncManResources.getString("Denmark"); //$NON-NLS-1$
		case 6:		return resJSyncManResources.getString("Finland"); //$NON-NLS-1$
		case 7:		return resJSyncManResources.getString("France"); //$NON-NLS-1$
		case 8:		return resJSyncManResources.getString("Germany"); //$NON-NLS-1$
		case 9:		return resJSyncManResources.getString("Hong_Kong"); //$NON-NLS-1$
		case 10:	return resJSyncManResources.getString("Iceland"); //$NON-NLS-1$
		case 11:	return resJSyncManResources.getString("Ireland"); //$NON-NLS-1$
		case 12:	return resJSyncManResources.getString("Italy"); //$NON-NLS-1$
		case 13:	return resJSyncManResources.getString("Japan"); //$NON-NLS-1$
		case 14:	return resJSyncManResources.getString("Luxembourg"); //$NON-NLS-1$
		case 15:	return resJSyncManResources.getString("Mexico"); //$NON-NLS-1$
		case 16:	return resJSyncManResources.getString("Netherlands"); //$NON-NLS-1$
		case 17:	return resJSyncManResources.getString("New_Zealand"); //$NON-NLS-1$
		case 18:	return resJSyncManResources.getString("Norway"); //$NON-NLS-1$
		case 19:	return resJSyncManResources.getString("Spain"); //$NON-NLS-1$
		case 20:	return resJSyncManResources.getString("Sweden"); //$NON-NLS-1$
		case 21:	return resJSyncManResources.getString("Switzerland"); //$NON-NLS-1$
		case 22:	return resJSyncManResources.getString("United_Kingdom"); //$NON-NLS-1$
		case 23:	return resJSyncManResources.getString("United_States"); //$NON-NLS-1$
		case 24:	return resJSyncManResources.getString("None"); //$NON-NLS-1$
		default:	return resJSyncManResources.getString("Unknown"); //$NON-NLS-1$
	}
} // end-method

// --------------------------------------------------------------------------
/** Get the expense amount value.
 * @return String Expense amount value.
 */
public String getExpenseAmount() {
	return expenseAmount;
} // end-method

// --------------------------------------------------------------------------

/** Get the expense amount as a float value.
 * @return float.
 */
public float getExpenseAmountAsFloat() {
	try {
		return Float.valueOf(expenseAmount).floatValue();
	} catch(NumberFormatException ex) {
		return 0.0F;
	}
} // end-method

// --------------------------------------------------------------------------

/** Get the String representation of the attendees.
 * @return String.
 */
public String getExpenseAttendees() {
	return expenseAttendees;
} // end-method

// --------------------------------------------------------------------------
/** Get the city for this expense record.
 * @return String.
 */
public String getExpenseCity() {
	return expenseCity;
} // end-method

// --------------------------------------------------------------------------

/** Get the date of this expense record as a Calendar type.
 * @return Calendar.
 */
public Calendar getExpenseDate() {
	return expenseDate;
} // end-method

// --------------------------------------------------------------------------
/** Get the note associated with this expense record.
 * @return String.
 */
public String getExpenseNote() {
	return expenseNote;
} // end-method

// --------------------------------------------------------------------------
/** Get the expense type of this expense record.
 * @return byte.
 */
public byte getExpenseType() {
	return expenseType;
} // end-method

// --------------------------------------------------------------------------

/** Get the expense type as a String representation.
 * @return java.lang.String
 */
public String getExpenseTypeAsString() {
	switch(getExpenseType()) {
		case 0:		return resJSyncManResources.getString("Airfare"); //$NON-NLS-1$
		case 1:		return resJSyncManResources.getString("Breakfast"); //$NON-NLS-1$
		case 2:		return resJSyncManResources.getString("Bus_Fare"); //$NON-NLS-1$
		case 3:		return resJSyncManResources.getString("Business_Meal"); //$NON-NLS-1$
		case 4:		return resJSyncManResources.getString("Car_Rental"); //$NON-NLS-1$
		case 5:		return resJSyncManResources.getString("Dinner"); //$NON-NLS-1$
		case 6:		return resJSyncManResources.getString("Entertainment"); //$NON-NLS-1$
		case 7:		return resJSyncManResources.getString("Fax"); //$NON-NLS-1$
		case 8:		return resJSyncManResources.getString("Gas"); //$NON-NLS-1$
		case 9:		return resJSyncManResources.getString("Gifts"); //$NON-NLS-1$
		case 10:	return resJSyncManResources.getString("Hotel"); //$NON-NLS-1$
		case 11:	return resJSyncManResources.getString("Incidentals"); //$NON-NLS-1$
		case 12:	return resJSyncManResources.getString("Laundry"); //$NON-NLS-1$
		case 13:	return resJSyncManResources.getString("Limo"); //$NON-NLS-1$
		case 14:	return resJSyncManResources.getString("Lodging"); //$NON-NLS-1$
		case 15:	return resJSyncManResources.getString("Lunch"); //$NON-NLS-1$
		case 16:	return resJSyncManResources.getString("Milage"); //$NON-NLS-1$
		case 17:	return resJSyncManResources.getString("Other"); //$NON-NLS-1$
		case 18:	return resJSyncManResources.getString("Parking"); //$NON-NLS-1$
		case 19:	return resJSyncManResources.getString("Postage"); //$NON-NLS-1$
		case 20:	return resJSyncManResources.getString("Snack"); //$NON-NLS-1$
		case 21:	return resJSyncManResources.getString("Subway"); //$NON-NLS-1$
		case 22:	return resJSyncManResources.getString("Supplies"); //$NON-NLS-1$
		case 23:	return resJSyncManResources.getString("Taxi"); //$NON-NLS-1$
		case 24:	return resJSyncManResources.getString("Telephone"); //$NON-NLS-1$
		case 25:	return resJSyncManResources.getString("Tips"); //$NON-NLS-1$
		case 26:	return resJSyncManResources.getString("Tolls"); //$NON-NLS-1$
		case 27:	return resJSyncManResources.getString("Train"); //$NON-NLS-1$
		default:	return resJSyncManResources.getString("Unknown"); //$NON-NLS-1$
	}
} // end-method

// --------------------------------------------------------------------------
/** Get the vendor associated with this expense record as a String value.
 * @return String.
 */
public String getExpenseVendor() {
	return expenseVendor;
} // end-method

// --------------------------------------------------------------------------
/** Get the payment type for this expense reocrd.
 * @return byte.
 */
public byte getPaymentType() {
	return paymentType;
} // end-method

// --------------------------------------------------------------------------

/** Get the payment type of this expense record as a String representation.
 * @return java.lang.String
 */
public String getPaymentTypeAsString() {
	switch(getPaymentType()) {
		case 0:		return resJSyncManResources.getString("American_Express"); //$NON-NLS-1$
		case 1:		return resJSyncManResources.getString("Cash"); //$NON-NLS-1$
		case 2:		return resJSyncManResources.getString("Cheque"); //$NON-NLS-1$
		case 3:		return resJSyncManResources.getString("Credit_Card"); //$NON-NLS-1$
		case 4:		return resJSyncManResources.getString("MasterCard"); //$NON-NLS-1$
		case 5:		return resJSyncManResources.getString("Prepaid"); //$NON-NLS-1$
		case 6:		return resJSyncManResources.getString("Visa"); //$NON-NLS-1$
		case 7:		return resJSyncManResources.getString("Unfiled"); //$NON-NLS-1$
		default:	return resJSyncManResources.getString("Unknown"); //$NON-NLS-1$
	}	
} // end-method

// --------------------------------------------------------------------------

/** Parse the data fields.
 */
protected void parseFields() {
	int i = 2;
	expenseDate=DLP_Date.dateType2Calendar(data, 0);
	expenseType=data[i++];
	paymentType=data[i++];
	currencyType=data[i++];

	i++;
	
	int j = DLPRecord.getLength(data, i);
	expenseAmount=StringManipulator.strip(new String(data, i, j));

	i += j;
	j = DLPRecord.getLength(data, i);
	expenseVendor=StringManipulator.strip(new String(data, i, j));

	i += j;
	j = DLPRecord.getLength(data, i);
	expenseCity=StringManipulator.strip(new String(data, i, j));

	i += j;
	j = DLPRecord.getLength(data, i);
	expenseAttendees=StringManipulator.strip(new String(data, i, j));

	i += j;
	j = DLPRecord.getLength(data, i);
	expenseNote=StringManipulator.strip(new String(data, i, j));
} // end-method

// --------------------------------------------------------------------------
/** Set the currency type for this record as a byte value.
 * @param byte0 byte value for the currency type.
 */
public void setCurrencyType(byte byte0) {
	currencyType = byte0;
} // end-method

// --------------------------------------------------------------------------
/** Set the expense amount from a float value.
 * @param f float value of expense amount.
 */
public void setExpenseAmount(float f) {
	expenseAmount = Float.toString(f);
} // end-method

// --------------------------------------------------------------------------

/** Set the expense amount from a String value.
 * @param f String value representation of expense amount.
 */
public void setExpenseAmount(String s) {
	expenseAmount = s;
} // end-method

// --------------------------------------------------------------------------
/** Set the attendees value from a String.
 * @param s String value of attendees.
 */
public void setExpenseAttendees(String s) {
	expenseAttendees = s;
} // end-method

// --------------------------------------------------------------------------
/** Set the city for this expense record.
 * @param s String city value.
 */
public void setExpenseCity(String s) {
	expenseCity = s;
} // end-method

// --------------------------------------------------------------------------
/** Set the date for this expense record from a Calendar value.
 * @param calendar Calendar date value.
 */
public void setExpenseDate(Calendar calendar) {
	expenseDate = calendar;
} // end-method

// --------------------------------------------------------------------------
/** Set the note value for this expense record.
 * @param s String value of the note.
 */
public void setExpenseNote(String s) {
	expenseNote = s;
} // end-method

// --------------------------------------------------------------------------
/** Set the type of this expense record from a byte value.
 * @param byte0 byte value of the expense type.
 */
public void setExpenseType(byte byte0) {
	expenseType = byte0;
} // end-method

// --------------------------------------------------------------------------
/** Set the vendor for this expense record.
 * @param s String value of vendor.
 */
public void setExpenseVendor(String s) {
	expenseVendor = s;
} // end-method

// --------------------------------------------------------------------------
/** Set the payment type of this expense record from a byte value.
 * @param byte0 byte value of payment type.
 */
public void setPaymentType(byte byte0) {
	paymentType = byte0;
} // end-method

// --------------------------------------------------------------------------

/** Return a String representation of this expense record.
 * @return java.lang.String
 */

public String toString() {
   if (checkAttribute(DLPRecord.DELETED)) return resJSyncManResources.getString("Deleted")+"\n";

	StringBuffer buf=new StringBuffer();
	if (getExpenseDate()!=null) buf.append("Expense Date:   "+getExpenseDate().getTime().toString()+"\n");//$NON-NLS-2$//$NON-NLS-1$
	if (getExpenseType()>=0) buf.append("Expense Type:   "+getExpenseTypeAsString()+"\n");//$NON-NLS-2$//$NON-NLS-1$
	if (getPaymentType()>=0) buf.append("Payment Type:   "+getPaymentTypeAsString()+"\n");//$NON-NLS-2$//$NON-NLS-1$
	buf.append("Currency Type:  "+getCurrencyTypeAsString()+"\n");//$NON-NLS-2$//$NON-NLS-1$
	buf.append("Expense Amount: "+getExpenseAmount()+"\n");//$NON-NLS-2$//$NON-NLS-1$
	if(getExpenseCity().length()!=0) buf.append("City:           "+getExpenseCity()+"\n");//$NON-NLS-2$//$NON-NLS-1$
	if(getExpenseVendor().length()!=0) buf.append("Vendor:         "+getExpenseVendor()+"\n");//$NON-NLS-2$//$NON-NLS-1$
	if(getExpenseAttendees().length()!=0) buf.append("Attendees:      "+getExpenseAttendees()+"\n");//$NON-NLS-2$//$NON-NLS-1$
	if(getExpenseNote().length()!=0) buf.append("Note:           "+getExpenseNote()+"\n");//$NON-NLS-2$//$NON-NLS-1$
	buf.append("\n\n");//$NON-NLS-1$
	
	return buf.toString();
} // end-method

// ==========================================================================

} // end-class

