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
// $Id: ToDoListRecord.java,v 1.4 2002/12/16 01:56:40 dingodave Exp $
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
  * @author Lost modified by: $Author: dingodave $ on $Date: 2002/12/16 01:56:40 $.
  * @version $Revision: 1.4 $
  */

public class ToDoListRecord extends DLPRecord {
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

// --------------------------------------------------------------------------

/** Get DTD String to embed in the XML file from fields in class
 * @param needHeader Whether the DOCTYPE header needs to be generated. If a standalone call to
 * getXML(), then no, if called from another class, yes
 * @return DTD code String
 */
public String getDTD(int indent, boolean needHeader) {
   String xmlstr = new String();
   
   //Set up the DTD code embedded in the XML output
   if (needHeader) {
      xmlstr = "<!DOCTYPE jSyncManager" + this.getClass().getName() + "[\n";
   }
   
   xmlstr += getIndent(indent) + "<!ELEMENT jSyncManager" + this.getClass().getName();
   xmlstr += " (duedate, priority, description, note)>\n";
   xmlstr += getIndent(indent + 1) + "<!ATTLIST jSyncManager" + this.getClass().getName();
   xmlstr += " duedateflag (false|true) 'false'>\n";
   
   xmlstr += super.getDTD(indent + 1, false);

    xmlstr += getIndent(indent + 1) + "<!ELEMENT duedate (month, dayofmonth, year, hour, minute, second, timezone)>\n";
   xmlstr += getIndent(indent + 2) + "<!ATTLIST duedate dst (false|true) 'false'>\n";
   xmlstr += getIndent(indent + 2) + "<!ELEMENT month (#PCDATA)>\n";
   xmlstr += getIndent(indent + 2) + "<!ELEMENT dayofmonth (#PCDATA)>\n";
   xmlstr += getIndent(indent + 2) + "<!ELEMENT year (#PCDATA)>\n";
   xmlstr += getIndent(indent + 2) + "<!ELEMENT hour (#PCDATA)>\n";
   xmlstr += getIndent(indent + 2) + "<!ELEMENT minute (#PCDATA)>\n";
   xmlstr += getIndent(indent + 2) + "<!ELEMENT second (#PCDATA)>\n";
   xmlstr += getIndent(indent + 2) + "<!ELEMENT timezone (#PCDATA)>\n";
   xmlstr += getIndent(indent + 1) + "<!ELEMENT priority (#PCDATA)>\n";
   xmlstr += getIndent(indent + 1) + "<!ELEMENT description (#PCDATA)>\n";
   xmlstr += getIndent(indent + 1) + "<!ELEMENT note (#PCDATA)>\n";

   if (needHeader) {
      xmlstr += "]>\n";
   }
   
   return xmlstr;
} // end-method

// --------------------------------------------------------------------------

/** Get XML String to create XML file from fields in class
 * @return XML code String
 */
public String getXML() {
   String xmlstr = new String();
   
   xmlstr += getXML(true);
   
   return xmlstr;
} // end-method

// --------------------------------------------------------------------------

/** Get XML String to create XML file from fields in class
 * @param needHeader Whether the DOCTYPE header needs to be generated. If a standalone call to
 * getXML(), then no, if called from another class, yes
 * @return XML code String
 */
public String getXML(boolean headerNeeded) {
   String xmlstr = new String();
   
    if (headerNeeded)
    {
        xmlstr += getDTD(0, true);
        xmlstr += "<jSyncManagerAddressDB>\n";
    }
   xmlstr += getXML(1);
    if (headerNeeded)
    {
        xmlstr += "</jSyncManagerAddressDB>\n";
    }
   
   return xmlstr;
} // end-method

// --------------------------------------------------------------------------

public String getXML(int indent) {
   String xmlstr = new String();
   
   xmlstr += getIndent(indent) + "<jSyncManagerToDoListRecord>\n";
   
   xmlstr += super.getXML(indent + 1);

   xmlstr += getIndent(indent + 1) + "<duedate>\n";
   xmlstr += getDateXML(indent + 2, getDueDate()) + "\n";
   xmlstr += getIndent(indent + 1) + "</duedate>\n";
   xmlstr += getIndent(indent + 1) + "<priority>" + getPriority() + "</priority>\n";
   xmlstr += getIndent(indent + 1) + "<description>" + getDescription() + "</description>\n";
   xmlstr += getIndent(indent + 1) + "<note>" + getNote() + "</note>\n";
   xmlstr += getIndent(indent) + "</jSyncManagerToDoListRecord>\n";
   
   return xmlstr;
} // end-method

// --------------------------------------------------------------------------

protected String getDateXML(int indent, Calendar newdate) {
   String tmpstr = new String();
   
   tmpstr += getIndent(indent) + "<Date dst=";
   tmpstr += (newdate.getTimeZone().useDaylightTime() ? "true" : "false");
   tmpstr += ">\n";
   tmpstr += getIndent(indent + 1) + "<month>" + newdate.get(Calendar.MONTH) + "</month>\n";
   tmpstr += getIndent(indent + 1) + "<dayofmonth>" + newdate.get(Calendar.DAY_OF_MONTH) + "</dayofmonth>\n";
   tmpstr += getIndent(indent + 1) + "<year>" + newdate.get(Calendar.YEAR) + "</year>\n";
   tmpstr += getIndent(indent + 1) + "<hour>" + newdate.get(Calendar.HOUR) + "</hour>\n";
   tmpstr += getIndent(indent + 1) + "<minute>" + newdate.get(Calendar.MINUTE) + "</minute>\n";
   tmpstr += getIndent(indent + 1) + "<second>" + newdate.get(Calendar.SECOND) + "</second>\n";
   tmpstr += getIndent(indent + 1) + "<timezone>\n";
   tmpstr += getIndent(indent + 2) + newdate.getTimeZone().getDisplayName() + "\n";
   tmpstr += getIndent(indent + 1) + "</timezone>\n";
   tmpstr += getIndent(indent) + "</Date>\n";

   return tmpstr;
} // end-method

// ==========================================================================

} // end-class
