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
// $Id: ExpenseRecord.java,v 3.3 2004/08/03 02:35:10 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util.StdApps;

import org.jSyncManager.API.Protocol.Util.DLPRecord;
import org.jSyncManager.API.Protocol.Util.DLP_Date;
import org.jSyncManager.API.Protocol.Util.ParseException;
import org.jSyncManager.API.Tools.*;

import java.util.Calendar;
import java.util.GregorianCalendar;

// ==========================================================================

/** Expense Record for the Palm Expense database.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2004/08/03 02:35:10 $.
  * @version $Revision: 3.3 $
  */

public class ExpenseRecord extends DLPRecord {
   private static java.util.ResourceBundle resJSyncManResources = java.util.ResourceBundle.getBundle("org.jSyncManager.API.Resources.Text.JSyncManAPIResources");
   private Calendar expenseDate  = new GregorianCalendar();
   private byte expenseType = 0;
   private byte paymentType = 0;
   private byte currencyType = 0;
   private String expenseAmount = "0.00";
   private String expenseVendor = "null";
   private String expenseCity = "null";
   private String expenseAttendees = "null";
   private String expenseNote = "";

   // Payment type codes

   /** The American Express payment type.                               */
   public static final byte AMEX = 0;

   /** The Cash payment type.                                           */
   public static final byte CASH = 1;

   /** The Cheque payment type.                                         */
   public static final byte CHEQUE = 2;

   /** The generic Credit Card payment type.                            */
   public static final byte CREDIT_CARD = 3;

   /** The Mastercard payment type.                                     */
   public static final byte MASTERCARD = 4;

   /** The prepaid payment type.                                        */
   public static final byte PREPAID = 5;

   /** The Visa payment type.                                           */
   public static final byte VISA = 6;

   /** The unspecified/unfiled payment type.                            */
   public static final byte UNFILED = 7;

   // Expense type codes

   /** The Airfare expense type.                                        */
   public static final byte AIRFARE = 0;

   /** The Breakfast expense type.                                      */
   public static final byte BREAKFAST = 1;

   /** The Bus expense type.                                            */
   public static final byte BUS = 2;

   /** The Business Meal expense type.                                  */
   public static final byte BUSINESS_MEALS = 3;

   /** The Car Rental expense type.                                     */
   public static final byte CAR_RENTAL = 4;

   /** The Dinner expense type.                                         */
   public static final byte DINNER = 5;

   /** The Entertainment expense type.                                  */
   public static final byte ENTERTAINMENT = 6;

   /** The fascimilie (fax) expense type.                               */
   public static final byte FAX = 7;

   /** The Gasoline expense type.                                       */
   public static final byte GAS = 8;

   /** The Gifts expense type.                                          */
   public static final byte GIFTS = 9;

   /** The Hotel expense type.                                          */
   public static final byte HOTEL = 10;

   /** The Incedentals expense type.                                    */
   public static final byte INCIDENTALS = 11;

   /** The Laundry expense type.                                        */
   public static final byte LAUNDRY = 12;

   /** The Limosine expense type.                                       */
   public static final byte LIMO = 13;

   /** The Lodging expense type.                                        */
   public static final byte LODGING = 14;

   /** The Lunch expense type.                                          */
   public static final byte LUNCH = 15;

   /** The Milage expense type.                                         */
   public static final byte MILEAGE = 16;

   /** The Other expense type.                                          */
   public static final byte OTHER = 17;

   /** The Parking expense type.                                        */
   public static final byte PARKING = 18;

   /** The Postage expense type.                                        */
   public static final byte POSTAGE = 19;

   /** The Snack expense type.                                          */
   public static final byte SNACK = 20;

   /** The Subway expense type.                                         */
   public static final byte SUBWAY = 21;

   /** The Supplies expense type.                                       */
   public static final byte SUPPLIES = 22;

   /** The Taxi expense type.                                           */
   public static final byte TAXI = 23;

   /** The Telephone expense type.                                      */
   public static final byte TELEPHONE = 24;

   /** The Tips expense type.                                           */
   public static final byte TIPS = 25;

   /** The Tolls expense type.                                          */
   public static final byte TOLLS = 26;

   /** The Train expense type.                                          */
   public static final byte TRAIN = 27;

// ==========================================================================

/** ExpenseRecord default constructor.
 */
public ExpenseRecord() {
} // end-constructor

// --------------------------------------------------------------------------

/** Construct a new Expense Record using the specified DLPRecord read form the expense database.
  * @param record the DLPRecord containing an expense record.
  */
public ExpenseRecord(DLPRecord record) throws ParseException {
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

   j = UnsignedByte.copyCharToByteArray(c, data, j);
   data[j++] = getExpenseType();
   data[j++] = getPaymentType();
   data[j++] = getCurrencyType();

   byte temp[] = getExpenseAmount().getBytes();
   System.arraycopy(temp, 0, data, j, temp.length);
   j+=temp.length;
   data[j++] = 0;
   
   temp = getExpenseVendor().getBytes();
   System.arraycopy(temp, 0, data, j, temp.length);
   j+=temp.length;
   data[j++] = 0;
   
   temp = getExpenseCity().getBytes();
   System.arraycopy(temp, 0, data, j, temp.length);
   j+=temp.length;
   data[j++] = 0;
   
   temp = getExpenseAttendees().getBytes();
   System.arraycopy(temp, 0, data, j, temp.length);
   j+=temp.length;
   data[j++] = 0;
   
   temp = getExpenseNote().getBytes();
   System.arraycopy(temp, 0, data, j, temp.length);
   j+=temp.length;
   data[j] = 0;
} // end-method

// --------------------------------------------------------------------------

/** Return the currency type byte data value.
  * @return the currency type used by this record.
  */
public byte getCurrencyType() {
   return currencyType;
} // end-method

// --------------------------------------------------------------------------

/** Return the currency type as a String representation.
  * @return the currency type as a String representation.
  */
public String getCurrencyTypeAsString() {
   switch(getCurrencyType()) {
      case 0:      return resJSyncManResources.getString("Australia"); 
      case 1:      return resJSyncManResources.getString("Austria"); 
      case 2:      return resJSyncManResources.getString("Belgium"); 
      case 3:      return resJSyncManResources.getString("Brazil"); 
      case 4:      return resJSyncManResources.getString("Canada"); 
      case 5:      return resJSyncManResources.getString("Denmark"); 
      case 6:      return resJSyncManResources.getString("Finland"); 
      case 7:      return resJSyncManResources.getString("France"); 
      case 8:      return resJSyncManResources.getString("Germany"); 
      case 9:      return resJSyncManResources.getString("Hong_Kong"); 
      case 10:   return resJSyncManResources.getString("Iceland"); 
      case 11:   return resJSyncManResources.getString("Ireland"); 
      case 12:   return resJSyncManResources.getString("Italy"); 
      case 13:   return resJSyncManResources.getString("Japan"); 
      case 14:   return resJSyncManResources.getString("Luxembourg"); 
      case 15:   return resJSyncManResources.getString("Mexico"); 
      case 16:   return resJSyncManResources.getString("Netherlands"); 
      case 17:   return resJSyncManResources.getString("New_Zealand"); 
      case 18:   return resJSyncManResources.getString("Norway"); 
      case 19:   return resJSyncManResources.getString("Spain"); 
      case 20:   return resJSyncManResources.getString("Sweden"); 
      case 21:   return resJSyncManResources.getString("Switzerland"); 
      case 22:   return resJSyncManResources.getString("United_Kingdom"); 
      case 23:   return resJSyncManResources.getString("United_States"); 
      case 24:   return resJSyncManResources.getString("None"); 
      default:   return resJSyncManResources.getString("Unknown"); 
   }
} // end-method

// --------------------------------------------------------------------------

/** Get the expense amount value.
  * @return expense amount value.
  */
public String getExpenseAmount() {
   return expenseAmount;
} // end-method

// --------------------------------------------------------------------------

/** Get the expense amount as a float value.
  * @return the expense amount as a float value.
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
  * @return the String representation of the attendees.
  */
public String getExpenseAttendees() {
   return expenseAttendees;
} // end-method

// --------------------------------------------------------------------------

/** Get the city for this expense record.
  * @return the city for this expense record.
  */
public String getExpenseCity() {
   return expenseCity;
} // end-method

// --------------------------------------------------------------------------

/** Get the date of this expense record as a Calendar type.
  * @return the date of this expense record as a Calendar type.
  */
public Calendar getExpenseDate() {
   return expenseDate;
} // end-method

// --------------------------------------------------------------------------

/** Get the note associated with this expense record.
  * @return the note associated with this expense record.
  */
public String getExpenseNote() {
   return expenseNote;
} // end-method

// --------------------------------------------------------------------------

/** Get the expense type of this expense record.
  * @return the expense type of this expense record.
  */
public byte getExpenseType() {
   return expenseType;
} // end-method

// --------------------------------------------------------------------------

/** Get the expense type as a String representation.
  * @return the expense type as a String representation.
  */
public String getExpenseTypeAsString() {
   switch(getExpenseType()) {
      case 0:      return resJSyncManResources.getString("Airfare"); 
      case 1:      return resJSyncManResources.getString("Breakfast"); 
      case 2:      return resJSyncManResources.getString("Bus_Fare"); 
      case 3:      return resJSyncManResources.getString("Business_Meal"); 
      case 4:      return resJSyncManResources.getString("Car_Rental"); 
      case 5:      return resJSyncManResources.getString("Dinner"); 
      case 6:      return resJSyncManResources.getString("Entertainment"); 
      case 7:      return resJSyncManResources.getString("Fax"); 
      case 8:      return resJSyncManResources.getString("Gas"); 
      case 9:      return resJSyncManResources.getString("Gifts"); 
      case 10:   return resJSyncManResources.getString("Hotel"); 
      case 11:   return resJSyncManResources.getString("Incidentals"); 
      case 12:   return resJSyncManResources.getString("Laundry"); 
      case 13:   return resJSyncManResources.getString("Limo"); 
      case 14:   return resJSyncManResources.getString("Lodging"); 
      case 15:   return resJSyncManResources.getString("Lunch"); 
      case 16:   return resJSyncManResources.getString("Milage"); 
      case 17:   return resJSyncManResources.getString("Other"); 
      case 18:   return resJSyncManResources.getString("Parking"); 
      case 19:   return resJSyncManResources.getString("Postage"); 
      case 20:   return resJSyncManResources.getString("Snack"); 
      case 21:   return resJSyncManResources.getString("Subway"); 
      case 22:   return resJSyncManResources.getString("Supplies"); 
      case 23:   return resJSyncManResources.getString("Taxi"); 
      case 24:   return resJSyncManResources.getString("Telephone"); 
      case 25:   return resJSyncManResources.getString("Tips"); 
      case 26:   return resJSyncManResources.getString("Tolls"); 
      case 27:   return resJSyncManResources.getString("Train"); 
      default:   return resJSyncManResources.getString("Unknown"); 
   }
} // end-method

// --------------------------------------------------------------------------

/** Get the vendor associated with this expense record as a String value.
  * @return the vendor associated with this expense record as a String value.
  */
public String getExpenseVendor() {
   return expenseVendor;
} // end-method

// --------------------------------------------------------------------------

/** Get the payment type for this expense reocrd.
  * @return the payment type for this expense reocrd.
  */
public byte getPaymentType() {
   return paymentType;
} // end-method

// --------------------------------------------------------------------------

/** Get the payment type of this expense record as a String representation.
  * @return the payment type of this expense record as a String representation.
  */
public String getPaymentTypeAsString() {
   switch(getPaymentType()) {
      case 0:      return resJSyncManResources.getString("American_Express"); 
      case 1:      return resJSyncManResources.getString("Cash"); 
      case 2:      return resJSyncManResources.getString("Cheque"); 
      case 3:      return resJSyncManResources.getString("Credit_Card"); 
      case 4:      return resJSyncManResources.getString("MasterCard"); 
      case 5:      return resJSyncManResources.getString("Prepaid"); 
      case 6:      return resJSyncManResources.getString("Visa"); 
      case 7:      return resJSyncManResources.getString("Unfiled"); 
      default:   return resJSyncManResources.getString("Unknown"); 
   }   
} // end-method

// --------------------------------------------------------------------------

/** Parse the data fields.
  * @throws ParseException if the data cannot be parsed correctly.
  */
protected void parseFields() throws ParseException {
   int i = 2;
   expenseDate=DLP_Date.dateType2Calendar(data, 0);
   expenseType=data[i++];
   paymentType=data[i++];
   currencyType=data[i++];

   i++;
   
   int j = StringManipulator.getCharArrayLength(data, i);
   expenseAmount=StringManipulator.strip(new String(data, i, j));

   i += j;
   j = StringManipulator.getCharArrayLength(data, i);
   expenseVendor=StringManipulator.strip(new String(data, i, j));

   i += j;
   j = StringManipulator.getCharArrayLength(data, i);
   expenseCity=StringManipulator.strip(new String(data, i, j));

   i += j;
   j = StringManipulator.getCharArrayLength(data, i);
   expenseAttendees=StringManipulator.strip(new String(data, i, j));

   i += j;
   j = StringManipulator.getCharArrayLength(data, i);
   expenseNote=StringManipulator.strip(new String(data, i, j));
} // end-method

// --------------------------------------------------------------------------

/** Set the currency type for this record as a byte value.
  * @param type byte value for the currency type.
  */
public void setCurrencyType(byte type) {
   currencyType = type;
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
  * @param s String value representation of expense amount.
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
  * @param s the city for this expense record.
  */
public void setExpenseCity(String s) {
   expenseCity = s;
} // end-method

// --------------------------------------------------------------------------

/** Set the date for this expense record from a Calendar value.
  * @param calendar the date for this expense record from a Calendar value.
  */
public void setExpenseDate(Calendar calendar) {
   expenseDate = calendar;
} // end-method

// --------------------------------------------------------------------------

/** Set the note value for this expense record.
  * @param s the note value for this expense record.
  */
public void setExpenseNote(String s) {
   expenseNote = s;
} // end-method

// --------------------------------------------------------------------------

/** Set the type of this expense record from a byte value.
  * @param type byte value of the expense type.
  */
public void setExpenseType(byte type) {
   expenseType = type;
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
  * @param type byte value of payment type.
  */
public void setPaymentType(byte type) {
   paymentType = type;
} // end-method

// --------------------------------------------------------------------------

/** Return a human-readable String representation of this expense record.
  * @return a String representation of this expense record.
  */
public String toString() {
   if (checkAttribute(DLPRecord.DELETED)) return resJSyncManResources.getString("Deleted")+"\n";

   StringBuffer buf=new StringBuffer();
   if (getExpenseDate()!=null) buf.append("Expense Date:   "+getExpenseDate().getTime().toString()+"\n");
   if (getExpenseType()>=0) buf.append("Expense Type:   "+getExpenseTypeAsString()+"\n");
   if (getPaymentType()>=0) buf.append("Payment Type:   "+getPaymentTypeAsString()+"\n");
   buf.append("Currency Type:  "+getCurrencyTypeAsString()+"\n");
   buf.append("Expense Amount: "+getExpenseAmount()+"\n");
   if(getExpenseCity().length()!=0) buf.append("City:           "+getExpenseCity()+"\n");
   if(getExpenseVendor().length()!=0) buf.append("Vendor:         "+getExpenseVendor()+"\n");
   if(getExpenseAttendees().length()!=0) buf.append("Attendees:      "+getExpenseAttendees()+"\n");
   if(getExpenseNote().length()!=0) buf.append("Note:           "+getExpenseNote()+"\n");
   buf.append("\n\n");
   
   return buf.toString();
} // end-method

// ==========================================================================

} // end-class

