package jSyncManager.Protocol.Util.StdApps;

import jSyncManager.Protocol.Util.DLPRecord;
import jSyncManager.Tools.StringManipulator;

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
