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
// $Id: ToDoListRecord.java,v 1.8 2002/12/21 19:07:20 dingodave Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util.StdApps;

import org.jSyncManager.API.Protocol.Util.DLPRecord;
import org.jSyncManager.API.Protocol.Util.DLP_XMLDTD_Interface;
import org.jSyncManager.API.Protocol.Util.DLP_Date;
import org.jSyncManager.API.Tools.*;
import java.util.*;

// ==========================================================================

/**
  * @author Brad BARCLAY &lt;bbarclay@acm.org&gt;
  * @author Lost modified by: $Author: dingodave $ on $Date: 2002/12/21 19:07:20 $.
  * @version $Revision: 1.8 $
  */

public class ToDoListRecord extends DLPRecord implements DLP_XMLDTD_Interface {
   private Calendar dueDate;
   private byte priority;
   private String description;
   private String note;
   private boolean dueDateFlag=false;
   protected static ResourceBundle rb=ResourceBundle.getBundle("org.jSyncManager.API.Resources.Text.JSyncManAPIResources");

// ==========================================================================

public ToDoListRecord() {
   dueDateFlag = true;
   noDueDate();
   priority = 0;
   description = "";
   note = "";
} // end-constructor

// --------------------------------------------------------------------------

/**
 * This method was created in VisualAge.
 * @param record org.jSyncManager.API.Protocol.Util.DLPRecord
 */

public ToDoListRecord(DLPRecord record) {
   this.recordID=record.getRecordID();
   this.index=record.getIndex();
   this.recordSize=record.getRecordSize();
   this.attributes=record.getAttributes();
   this.category=record.getCategory();
   this.data=record.getData();
   parseFields();
} // end-constructor

// ==========================================================================

private void generateData() {
   data = new byte[6 + description.length() + note.length()];
   int k = 0;
   int l = 65535;
   if(hasDueDate()) l = DLP_Date.calendar2DateType(dueDate);
   data[k++] = (byte)((l & 0xff00) / 256);
   data[k++] = (byte)(l & 0xff);
   data[k++] = (byte)((priority & 0xff00) / 256);
   data[k++] = (byte)(priority & 0xff);
   byte abyte0[] = description.getBytes();
   for(int i = 0; i < abyte0.length; i++) data[k++] = abyte0[i];

   data[k++] = 0;
   abyte0 = note.getBytes();
   for(int j = 0; j < abyte0.length; j++) data[k++] = abyte0[j];

   data[k++] = 0;
} // end-method

// --------------------------------------------------------------------------

/**
 * This method was created in VisualAge.
 * @return byte[]
 */
public byte[] getData() {
   generateData();
   return data;
} // end-method

// --------------------------------------------------------------------------

public String getDescription() {
   return description;
} // end-method

// --------------------------------------------------------------------------

public Calendar getDueDate() {
   return dueDate;
} // end-method

// --------------------------------------------------------------------------

public String getNote() {
   return note;
} // end-method

// --------------------------------------------------------------------------

public byte getPriority() {
   return (byte)(priority & 0xffffff7f);
} // end-method

// --------------------------------------------------------------------------

public boolean hasDueDate() {
   return dueDateFlag;
} // end-method

// --------------------------------------------------------------------------

public boolean isCompleted() {
   return (priority & 0x80) > 0;
} // end-method

// --------------------------------------------------------------------------

public void noDueDate() {
   dueDateFlag = false;
} // end-method

// --------------------------------------------------------------------------

private void parseFields() {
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

public void setCompletionState(boolean flag) {
   if(flag) {
      priority |= 0x80;
   } else {
      if ((priority & 0x80)!=0) priority ^= 0x80;
   }
} // end-method

// --------------------------------------------------------------------------

public void setDescription(String s) {
   description = s;
} // end-method

// --------------------------------------------------------------------------

public void setDueDate(Calendar calendar) {
   dueDate = calendar;
   dueDateFlag = true;
} // end-method

// --------------------------------------------------------------------------

public void setNote(String s) {
   note = s;
} // end-method

// --------------------------------------------------------------------------

public void setPriority(char c) {
   priority = (byte)(c |(isCompleted()?0x80:0));
} // end-method

// --------------------------------------------------------------------------

/**
 * This method was created in VisualAge.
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
