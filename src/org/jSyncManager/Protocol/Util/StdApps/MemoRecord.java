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
import jSyncManager.Tools.StringManipulator;

/**
  * @author Brad BARCLAY &lt;bbarclay@acm.org&gt;
  * @author Lost modified by: $Author$ on $Date$.
  * @version $Revision$
  */

public class MemoRecord extends DLPRecord {
	private String memoText;
public MemoRecord() {
	memoText = "";
}
/**
 * This method was created in VisualAge.
 * @param record com.ibm.jSyncManager.Protocol.Util.DLPRecord
 */

public MemoRecord(DLPRecord record) {
	this.recordID=record.getRecordID();
	this.index=record.getIndex();
	this.recordSize=record.getRecordSize();
	this.attributes=record.getAttributes();
	this.category=record.getCategory();
	this.data=record.getData();
	parseFields();
}
private void generateData() {
	data = new byte[memoText.length() + 1];
	byte abyte0[] = memoText.getBytes();
	for(int i = 0; i < abyte0.length; i++) data[i] = abyte0[i];
	data[data.length] = 0;
}
/**
 * This method was created in VisualAge.
 * @return byte[]
 */
public byte[] getData() {
	generateData();
	return data;
}
public String getMemoText() {
	return memoText;
}
private void parseFields() {
	memoText = StringManipulator.strip(new String(data));
}
public void setMemoText(String s) {
	memoText = s;
}
/**
 * This method was created in VisualAge.
 * @return java.lang.String
 */
public String toString() {
	return getMemoText();
}
}
