// --------------------------------------------------------------------------
// The jSyncManager Project -- Source File.
// Copyright (c) 1998 - 2002 Brad BARCLAY <bbarclay@acm.org>
// --------------------------------------------------------------------------
// OSI Certified Open Source Software
// This file is licensed under the GNU General Public License, version 2.
// http://www.opensource.org/licenses/gpl-license.php
// --------------------------------------------------------------------------
// $Id$
// --------------------------------------------------------------------------

package jSyncManager.Protocol.Util.StdApps;

import jSyncManager.Protocol.Util.DLPRecord;
import jSyncManager.Protocol.Util.DLP_Date;
import jSyncManager.Tools.*;
import java.util.Calendar;

/**
  * @author Brad BARCLAY &lt;bbarclay@acm.org&gt;
  * @author Lost modified by: $Author$ on $Date$.
  * @version $Revision$
  */

public class ToDoListRecord extends DLPRecord {
	private Calendar dueDate;
	private byte priority;
	private String description;
	private String note;
	private boolean dueDateFlag=false;
public ToDoListRecord() {
	dueDateFlag = true;
	noDueDate();
	priority = 0;
	description = "";
	note = "";
}
/**
 * This method was created in VisualAge.
 * @param record com.ibm.jSyncManager.Protocol.Util.DLPRecord
 */

public ToDoListRecord(DLPRecord record) {
	this.recordID=record.getRecordID();
	this.index=record.getIndex();
	this.recordSize=record.getRecordSize();
	this.attributes=record.getAttributes();
	this.category=record.getCategory();
	this.data=record.getData();
	parseFields();
}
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
}
/**
 * This method was created in VisualAge.
 * @return byte[]
 */
public byte[] getData() {
	generateData();
	return data;
}
public String getDescription() {
	return description;
}
public Calendar getDueDate() {
	return dueDate;
}
public String getNote() {
	return note;
}
public byte getPriority() {
	return (byte)(priority & 0xffffff7f);
}
public boolean hasDueDate() {
	return dueDateFlag;
}
public boolean isCompleted() {
	return (priority & 0x80) > 0;
}
public void noDueDate() {
	dueDateFlag = false;
}
private void parseFields() {
	int j = 2;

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
}
public void setCompletionState(boolean flag) {
	if(flag) {
		priority |= 0x80;
	} else {
		if ((priority & 0x80)!=0) priority ^= 0x80;
	}
}
public void setDescription(String s) {
	description = s;
}
public void setDueDate(Calendar calendar) {
	dueDate = calendar;
	dueDateFlag = true;
}
public void setNote(String s) {
	note = s;
}
public void setPriority(char c) {
	priority = (byte)(c |(isCompleted()?0x80:0));
}
/**
 * This method was created in VisualAge.
 * @return java.lang.String
 */

public String toString() {
	StringBuffer buf=new StringBuffer();
	buf.append("Item Description:   "+getDescription()+"\n");
	if (hasDueDate()) buf.append("Due Date:           "+getDueDate().getTime().toString()+"\n");
	buf.append("Priority:           "+getPriority()+"\n");
	if (getNote()!=null && getNote().length()!=0) buf.append("Note:               "+getNote()+"\n");
	buf.append("Completion State:   "+(isCompleted()?"Complete":"Incomplete")+"\n");
	buf.append("\n\n");
	
	return buf.toString();
}
}
