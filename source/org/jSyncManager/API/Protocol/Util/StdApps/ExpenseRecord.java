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
// $Id: ExpenseRecord.java,v 1.6 2002/12/18 14:25:42 dingodave Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util.StdApps;

import org.jSyncManager.API.Protocol.Util.DLPRecord;
import org.jSyncManager.API.Protocol.Util.DLP_Date;
import org.jSyncManager.API.Protocol.Util.DLP_XMLDTD_Interface;
import java.util.Calendar;
import java.util.GregorianCalendar;
import org.jSyncManager.API.Tools.StringManipulator;

/** 
  * @author Brad BARCLAY &lt;bbarclay@acm.org&gt;
  * @author Lost modified by: $Author: dingodave $ on $Date: 2002/12/18 14:25:42 $.
  * @version $Revision: 1.6 $
  */

public class ExpenseRecord extends DLPRecord implements DLP_XMLDTD_Interface {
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
}
/**
 * This method was created in VisualAge.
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
}
private void generateData() {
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
}
public byte getCurrencyType() {
	return currencyType;
}
/**
 * This method was created in VisualAge.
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
}
/**
 * This method was created in VisualAge.
 * @return byte[]
 */
public byte[] getData() {
	generateData();
	return data;
}
public String getExpenseAmount() {
	return expenseAmount;
}
public float getExpenseAmountAsFloat() {
	try {
		return Float.valueOf(expenseAmount).floatValue();
	} catch(NumberFormatException ex) {
		return 0.0F;
	}
}
public String getExpenseAttendees() {
	return expenseAttendees;
}
public String getExpenseCity() {
	return expenseCity;
}
public Calendar getExpenseDate() {
	return expenseDate;
}
public String getExpenseNote() {
	return expenseNote;
}
public byte getExpenseType() {
	return expenseType;
}
/**
 * This method was created in VisualAge.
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
}
public String getExpenseVendor() {
	return expenseVendor;
}
public byte getPaymentType() {
	return paymentType;
}
/**
 * This method was created in VisualAge.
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
}
private void parseFields() {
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
}
public void setCurrencyType(byte byte0) {
	currencyType = byte0;
}
public void setExpenseAmount(float f) {
	expenseAmount = Float.toString(f);
}
public void setExpenseAmount(String s) {
	expenseAmount = s;
}
public void setExpenseAttendees(String s) {
	expenseAttendees = s;
}
public void setExpenseCity(String s) {
	expenseCity = s;
}
public void setExpenseDate(Calendar calendar) {
	expenseDate = calendar;
}
public void setExpenseNote(String s) {
	expenseNote = s;
}
public void setExpenseType(byte byte0) {
	expenseType = byte0;
}
public void setExpenseVendor(String s) {
	expenseVendor = s;
}
public void setPaymentType(byte byte0) {
	paymentType = byte0;
}
/**
 * This method was created in VisualAge.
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
}

/** Get DTD String to embed in the XML file from fields in class
 * @return DTD code String
 */
public StringBuffer getDTD() {
    return getDTD(0, true);
}

/** Get DTD String to embed in the XML file from fields in class
 * @param needHeader Whether the DOCTYPE header needs to be generated. If a standalone call to
 * getXML(), then no, if called from another class, yes
 * @return DTD code String
 */
public StringBuffer getDTD(int indent, boolean needHeader) {
	StringBuffer xmlstr = new StringBuffer();
	
	//Set up the DTD code embedded in the XML output
	if (needHeader) {
		xmlstr.append("<!DOCTYPE jSyncManagerExpenseRecord [\n");
	}
	
	xmlstr.append(getIndent(indent)).append("<!ELEMENT jSyncManagerExpenseRecord");
	xmlstr.append(" (expensedate, expensetype, paymenttype, currencytype, expenseAmount, ");
	xmlstr.append("expenseVendor, expenseCity, expenseAttendees, expenseNote)>\n");
	
	xmlstr.append(super.getDTD(indent + 1, false));
	
    xmlstr.append(getIndent(indent + 1)).append("<!ELEMENT expensedate (month, dayofmonth, year, hour, minute, second, timezone)>\n");
	xmlstr.append(getIndent(indent + 2)).append("<!ATTLIST expensedate dst (false|true) 'false'>\n");
	xmlstr.append(getIndent(indent + 2)).append("<!ELEMENT month (#PCDATA)>\n");
	xmlstr.append(getIndent(indent + 2)).append("<!ELEMENT dayofmonth (#PCDATA)>\n");
	xmlstr.append(getIndent(indent + 2)).append("<!ELEMENT year (#PCDATA)>\n");
	xmlstr.append(getIndent(indent + 2)).append("<!ELEMENT hour (#PCDATA)>\n");
	xmlstr.append(getIndent(indent + 2)).append("<!ELEMENT minute (#PCDATA)>\n");
	xmlstr.append(getIndent(indent + 2)).append("<!ELEMENT second (#PCDATA)>\n");
	xmlstr.append(getIndent(indent + 2)).append("<!ELEMENT timezone (direction, tzhours, tzminutes)>\n");
	xmlstr.append(getIndent(indent + 3)).append("<!ELEMENT direction (plus|minus)>\n");
	xmlstr.append(getIndent(indent + 3)).append("<!ELEMENT tzhours (#PCDATA)>\n");
	xmlstr.append(getIndent(indent + 3)).append("<!ELEMENT tzminutes (#PCDATA)>\n");
	xmlstr.append(getIndent(indent + 1)).append("<!ELEMENT expensetype (AIRFARE|BREAKFAST|BUS|BUSINESS_MEALS|CAR_RENTAL|DINNER|ENTERTAINMENT|FAX|GAS|GIFTS|HOTEL|INCIDENTALS|LAUNDRY|LIMO|LODGING|LUNCH|MILEAGE|OTHER|PARKING|POSTAGE|SNACK|SUBWAY|SUPPLIES|TAXI|TELEPHONE|TIPS|TOLLS|TRAIN)>\n");
	xmlstr.append(getIndent(indent + 1)).append("<!ELEMENT paymenttype (AMEX|CASH|CHEQUE|CREDIT_CARD|MASTERCARD|PREPAID|VISA|UNFILED)>\n");
	xmlstr.append(getIndent(indent + 1)).append("<!ELEMENT currencytype (Australia|Austria|Belgium|Brazil|Canada|Denmark|Finland|France|Germany|Hong_Kong|Iceland|Ireland|Italy|Japan|Luxembourg|Mexico|Netherlands|New_Zealand|Norway|Spain|Sweden|Switzerland|United_Kingdom|United_States|None|Unknown)>\n");
	xmlstr.append(getIndent(indent + 1)).append("<!ELEMENT expenseamount (#PCDATA)>\n");
	xmlstr.append(getIndent(indent + 1)).append("<!ELEMENT expensevendor (#PCDATA)>\n");
	xmlstr.append(getIndent(indent + 1)).append("<!ELEMENT expensecity (#PCDATA)>\n");
	xmlstr.append(getIndent(indent + 1)).append("<!ELEMENT expenseattendees (#PCDATA)>\n");
	xmlstr.append(getIndent(indent + 1)).append("<!ELEMENT expensenote (#PCDATA)>\n");

	if (needHeader) {
		xmlstr.append("]>\n");
	}
	
	return xmlstr;
}

/** Get XML String to create XML file from fields in class
 * @return XML code String
 */
public StringBuffer getXML() {
	return getXML(1);
}

/** Get XML String to create XML file from fields in class
 * @param needHeader Whether the DOCTYPE header needs to be generated. If a standalone call to
 * getXML(), then no, if called from another class, yes
 * @return XML code String
 */
public StringBuffer getXML(boolean headerNeeded) {
	StringBuffer xmlstr = new StringBuffer();
	
    if (headerNeeded)
    {
        xmlstr.append(getDTD(0, true));
        xmlstr.append("<jSyncManagerExpenseDB>\n");
    }
	xmlstr.append(getXML(1));
	
	return xmlstr;
}

public StringBuffer getXMLHeader() {
    StringBuffer xmlstr = getDTD();
    xmlstr.append("<jSyncManagerExpenseDB>\n");
    return xmlstr;
}

public StringBuffer getXMLTrailer() {
    return new StringBuffer("</jSyncManagerExpenseDB>\n");
}
// --------------------------------------------------------------------------

public StringBuffer getXML(int indent)
{
	StringBuffer xmlstr = new StringBuffer();
	
	xmlstr.append(getIndent(indent)).append("<jSyncManagerExpenseRecord>\n");
	
	xmlstr.append(super.getXML(indent + 1));

	xmlstr.append(getIndent(indent + 1)).append("<expensedate>\n");
	xmlstr.append(getDateXML(indent + 2, getExpenseDate())).append("\n");
	xmlstr.append(getIndent(indent + 1)).append("</expensedate>\n");
	xmlstr.append(getIndent(indent + 1)).append("<expensetype>" + getExpenseTypeAsString()).append("</expensetype>\n");
	xmlstr.append(getIndent(indent + 1)).append("<paymenttype>" + getPaymentTypeAsString()).append("</paymenttype>\n");
	xmlstr.append(getIndent(indent + 1)).append("<currencytype>" + getCurrencyTypeAsString()).append("</currencytype>\n");
	xmlstr.append(getIndent(indent + 1)).append("<expenseamount>" + getExpenseAmount()).append("</expenseamount>\n");
	xmlstr.append(getIndent(indent + 1)).append("<expensevendor>" + getExpenseVendor()).append("</expensevendor>\n");
	xmlstr.append(getIndent(indent + 1)).append("<expensecity>" + getExpenseCity()).append("</expensecity>\n");
	xmlstr.append(getIndent(indent + 1)).append("<expenseattendees>" + getExpenseAttendees()).append("</expenseattendees>\n");
	xmlstr.append(getIndent(indent + 1)).append("<expensenote>" + getExpenseNote()).append("</expensenote>\n");
	xmlstr.append(getIndent(indent)).append("</jSyncManagerExpenseRecord>\n");
	
	return xmlstr;
}

protected StringBuffer getDateXML(int indent, Calendar newdate)
{
	StringBuffer tmpstr = new StringBuffer();
	
	tmpstr.append(getIndent(indent)).append("<Date dst=");
	tmpstr.append((newdate.getTimeZone().useDaylightTime() ? "true" : "false"));
	tmpstr.append(">\n");
	tmpstr.append(getIndent(indent + 1)).append("<month>" + newdate.get(Calendar.MONTH)).append("</month>\n");
	tmpstr.append(getIndent(indent + 1)).append("<dayofmonth>" + newdate.get(Calendar.DAY_OF_MONTH)).append("</dayofmonth>\n");
	tmpstr.append(getIndent(indent + 1)).append("<year>" + newdate.get(Calendar.YEAR)).append("</year>\n");
	tmpstr.append(getIndent(indent + 1)).append("<hour>" + newdate.get(Calendar.HOUR)).append("</hour>\n");
	tmpstr.append(getIndent(indent + 1)).append("<minute>" + newdate.get(Calendar.MINUTE)).append("</minute>\n");
	tmpstr.append(getIndent(indent + 1)).append("<second>" + newdate.get(Calendar.SECOND)).append("</second>\n");
	tmpstr.append(getIndent(indent + 1)).append("<timezone>\n");
	tmpstr.append(getIndent(indent + 2) + newdate.getTimeZone().getDisplayName()).append("\n");
	tmpstr.append(getIndent(indent + 1)).append("</timezone>\n");
	tmpstr.append(getIndent(indent)).append("</Date>\n");

	return tmpstr;
}

}
