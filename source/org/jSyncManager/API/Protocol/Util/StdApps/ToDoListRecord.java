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
// $Id: ToDoListRecord.java,v 1.6 2002/12/18 14:25:41 dingodave Exp $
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
  * @author Lost modified by: $Author: dingodave $ on $Date: 2002/12/18 14:25:41 $.
  * @version $Revision: 1.6 $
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
      xmlstr.append("<!DOCTYPE jSyncManagerToDoListRecord").append("[\n");
   }
   
   xmlstr.append(getIndent(indent)).append("<!ELEMENT jSyncManagerToDoListRecord");
   xmlstr.append(" (duedate, priority, description, note)>\n");
   xmlstr.append(getIndent(indent + 1)).append("<!ATTLIST jSyncManagerToDoListRecord");
   xmlstr.append(" duedateflag (false|true) 'false'>\n");
   
   xmlstr.append(super.getDTD(indent + 1, false));

   xmlstr.append(getIndent(indent + 1)).append("<!ELEMENT duedate (month, dayofmonth, year, hour, minute, second, timezone)>\n");
   xmlstr.append(getIndent(indent + 2)).append("<!ATTLIST duedate dst (false|true) 'false'>\n");
   xmlstr.append(getIndent(indent + 2)).append("<!ELEMENT month (#PCDATA)>\n");
   xmlstr.append(getIndent(indent + 2)).append("<!ELEMENT dayofmonth (#PCDATA)>\n");
   xmlstr.append(getIndent(indent + 2)).append("<!ELEMENT year (#PCDATA)>\n");
   xmlstr.append(getIndent(indent + 2)).append("<!ELEMENT hour (#PCDATA)>\n");
   xmlstr.append(getIndent(indent + 2)).append("<!ELEMENT minute (#PCDATA)>\n");
   xmlstr.append(getIndent(indent + 2)).append("<!ELEMENT second (#PCDATA)>\n");
   xmlstr.append(getIndent(indent + 2)).append("<!ELEMENT timezone (#PCDATA)>\n");
   xmlstr.append(getIndent(indent + 1)).append("<!ELEMENT priority (#PCDATA)>\n");
   xmlstr.append(getIndent(indent + 1)).append("<!ELEMENT description (#PCDATA)>\n");
   xmlstr.append(getIndent(indent + 1)).append("<!ELEMENT note (#PCDATA)>\n");

   if (needHeader) {
      xmlstr.append("]>\n");
   }
   
   return xmlstr;
} // end-method

// --------------------------------------------------------------------------

public StringBuffer getXMLHeader() {
    StringBuffer xmlstr = getDTD();
    xmlstr.append("<jSyncManagerToDoListDB>\n");
    return xmlstr;
}

// --------------------------------------------------------------------------

public StringBuffer getXMLTrailer() {
    return new StringBuffer("</jSyncManagerToDoListDB>\n");
}

// --------------------------------------------------------------------------

/** Get XML String to create XML file from fields in class
 * @return XML code String
 */
public StringBuffer getXML() {
   return getXML(1);
} // end-method

// --------------------------------------------------------------------------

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
        xmlstr.append("<jSyncManagerToDoListDB>\n");
    }
   xmlstr.append(getXML(1));
    if (headerNeeded)
    {
        xmlstr.append("</jSyncManagerToDoListDB>\n");
    }
   
   return xmlstr;
} // end-method

// --------------------------------------------------------------------------

public StringBuffer getXML(int indent) {
   StringBuffer xmlstr = new StringBuffer();
   
   xmlstr.append(getIndent(indent)).append("<jSyncManagerToDoListRecord>\n");
   
   xmlstr.append(super.getXML(indent + 1));

   xmlstr.append(getIndent(indent + 1)).append("<duedate>\n");
   xmlstr.append(getDateXML(indent + 2, getDueDate())).append("\n");
   xmlstr.append(getIndent(indent + 1)).append("</duedate>\n");
   xmlstr.append(getIndent(indent + 1)).append("<priority>" + getPriority()).append("</priority>\n");
   xmlstr.append(getIndent(indent + 1)).append("<description>" + getDescription()).append("</description>\n");
   xmlstr.append(getIndent(indent + 1)).append("<note>" + getNote()).append("</note>\n");
   xmlstr.append(getIndent(indent)).append("</jSyncManagerToDoListRecord>\n");
   
   return xmlstr;
} // end-method

// --------------------------------------------------------------------------

protected StringBuffer getDateXML(int indent, Calendar newdate) {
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
} // end-method

// ==========================================================================

} // end-class
