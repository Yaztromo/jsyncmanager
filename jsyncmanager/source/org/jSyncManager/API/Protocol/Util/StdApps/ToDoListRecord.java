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
// $Id: ToDoListRecord.java,v 3.5 2004/10/29 15:54:42 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util.StdApps;

import org.jSyncManager.API.Protocol.Util.DLPRecord;
import org.jSyncManager.API.Protocol.Util.DLP_Date;
import org.jSyncManager.API.Protocol.Util.ParseException;
import org.jSyncManager.API.Tools.*;
import java.util.*;

// ==========================================================================

/** This class represents a ToDoList record.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2004/10/29 15:54:42 $.
  * @version $Revision: 3.5 $
  */
public class ToDoListRecord extends DLPRecord {
   private Calendar dueDate;
   private byte priority;
   private String description;
   private String note;
   private boolean dueDateFlag=false;
   protected static ResourceBundle rb=ResourceBundle.getBundle("org.jSyncManager.API.Resources.Text.JSyncManAPIResources");

// ==========================================================================

/** ToDoListRecord default constructor.
 */
public ToDoListRecord() {
   dueDateFlag = true;
   noDueDate();
   priority = 0;
   description = "";
   note = "";
} // end-constructor

// --------------------------------------------------------------------------

/** Construct a new ToDoList record using the specified DLPRecord object.
  * @param record a DLPRecord object containing a record read from the ToDo handheld database.
  */
public ToDoListRecord(DLPRecord record) throws ParseException {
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
   data = new byte[5 + description.length() + note.length()];
   int k = 0;
   int l = 65535;
   if(hasDueDate()) l = DLP_Date.calendar2DateType(dueDate);
   k = UnsignedByte.copyCharToByteArray((char)l, data, k);
   data[k++] = priority;
   
   byte temp[] = description.getBytes();
   System.arraycopy(temp, 0, data, k, temp.length);
   k+=temp.length;

   data[k++] = 0;
   temp = note.getBytes();
   System.arraycopy(temp, 0, data, k, temp.length);
   k+=temp.length;

   data[k++] = 0;
} // end-method

// --------------------------------------------------------------------------

/** Get the description of this ToDoListRecord.
  * @return the description of this ToDoListRecord.
  */
public String getDescription() {
   return description;
} // end-method

// --------------------------------------------------------------------------

/** Get the Calendar value of the DueDate field.
  * @return the Calendar value of the DueDate field.
  */
public Calendar getDueDate() {
   return dueDate;
} // end-method

// --------------------------------------------------------------------------

/** Get the associated note field of this record.
 * @return the associated note field of this record.
 */
public String getNote() {
   return note;
} // end-method

// --------------------------------------------------------------------------

/** Get the Priority byte value for this record.
 * @return the Priority byte value for this record.
 */
public byte getPriority() {
   return priority;
} // end-method

// --------------------------------------------------------------------------

/** Get a boolean value denoting whether this record has a due date.
  * @return <b>true</b> if this record has a due date, <b>false</b> otherwise.
  */
public boolean hasDueDate() {
   return dueDateFlag;
} // end-method

// --------------------------------------------------------------------------

/** Get a boolean value denoting whether this ToDoList record item is completed.
  * @return <b>true</b> if this record has been flagged as completed, <b>false</b> otherwise.
  */
public boolean isCompleted() {
   return (priority & 0x80) > 0;
} // end-method

// --------------------------------------------------------------------------

/** Set the duedate flag to show no due date for this record.
  */
public void noDueDate() {
   dueDateFlag = false;
} // end-method

// --------------------------------------------------------------------------

/** Parse the data fields.
  * @throws ParseException if the data cannot be parsed correctly.
  */
protected void parseFields() throws ParseException {
   int j = 2;

   // Check to ensure there is something to parse first.
   // There should be at least a 3-byte header.
   if (data==null || data.length<3
       || checkAttribute(DLPRecord.DELETED)) return;

   if(data[0] == -1 && data[1] == -1) dueDateFlag=false;
   else {
      dueDate=DLP_Date.dateType2Calendar(data, 0);
      dueDateFlag=true;
   }

   priority=data[j++];
   
   int i = j;
   byte temp[] = new byte[128];
   for(; data[i] != 0; i++) temp[i - j] = data[i];
   j = i + 1;
   description=StringManipulator.strip(new String(temp));
   i = j;
   temp = new byte[data.length - j];
   for(; data[i] != 0; i++) temp[i - j] = data[i];
   j = i + 1;
   note=StringManipulator.strip(new String(temp));
} // end-method

// --------------------------------------------------------------------------

/** Set the boolean flag to denote this records completion state.
  * @param flag <b>true</b> if this record should be flagged as complete, <b>false</b> otherwise.
  */
public void setCompletionState(boolean flag) {
   if(flag) {
      priority |= 0x80;
   } else {
      if ((priority & 0x80)!=0) priority ^= 0x80;
   }
} // end-method

// --------------------------------------------------------------------------

/** Set the description field for this record.
 * @param s the description field for this record.
 */
public void setDescription(String s) {
   description = s;
} // end-method

// --------------------------------------------------------------------------

/** Set the due date value from a Calendar object,
  * @param calendar the due date value as a Calendar object,
  */
public void setDueDate(Calendar calendar) {
   dueDate = calendar;
   dueDateFlag = true;
} // end-method

// --------------------------------------------------------------------------

/** Set the associated note for this record.
  * @param s the associated note for this record.
  */
public void setNote(String s) {
   note = s;
} // end-method

// --------------------------------------------------------------------------

/** Set the priority field of this record.
  * @param prio the priority field of this record.
  */
public void setPriority(byte prio) {
   priority = (byte)(prio |(isCompleted()?0x80:0));
} // end-method

// --------------------------------------------------------------------------

/** Return a human-readable String representation of this record.
  * @return java.lang.String
  */
public String toString() {
   if (checkAttribute(DLPRecord.DELETED)) return rb.getString("Deleted")+"\n";

   StringBuffer buf=new StringBuffer();
   buf.append("Item Description:   "+getDescription()+"\n");
   if (hasDueDate()) buf.append("Due Date:           "+getDueDate().getTime().toString()+"\n");
   buf.append("Priority:           "+getPriority()+"\n");
   if (getNote()!=null && getNote().length()!=0) buf.append("Note:               "+getNote()+"\n");
   buf.append("Completion State:   "+(isCompleted()?"Complete":"Incomplete")+"\n");
   buf.append("\n\n");
   
   return buf.toString();
} // end-method

// ==========================================================================

} // end-class

