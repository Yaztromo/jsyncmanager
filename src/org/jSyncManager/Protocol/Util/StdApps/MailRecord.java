package jSyncManager.Protocol.Util.StdApps;


import jSyncManager.Protocol.DLPFunctionCallException;
import jSyncManager.Protocol.Util.DLPRecord;

/** INCOMPLETE.  NOT READY FOR USE.
  */

public class MailRecord extends DLPRecord {

/**
 * This method was created in VisualAge.
 */
public MailRecord() {

}
/**
 * This method was created in VisualAge.
 * @param record com.ibm.jSyncManager.Protocol.Util.DLPRecord
 */

public MailRecord(DLPRecord record) {
	this.recordID=record.getRecordID();
	this.index=record.getIndex();
	this.recordSize=record.getRecordSize();
	this.attributes=record.getAttributes();
	this.category=record.getCategory();
	this.data=record.getData();
	parseFields();
}
/**
 * This method was created in VisualAge.
 */
private void generateData() {
}
/**
 * This method was created in VisualAge.
 * @return byte[]
 */
public byte[] getData() {
	generateData();
	return data;
}
/**
 * This method was created in VisualAge.
 */
private void parseFields() {
}
}
