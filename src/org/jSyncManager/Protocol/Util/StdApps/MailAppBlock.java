package jSyncManager.Protocol.Util.StdApps;

import jSyncManager.Protocol.Util.*;
import jSyncManager.Tools.UnsignedByte;

/**
 * This type was created in VisualAge.
 * INCOMPLETE.  NOT READY FOR USE.
 */

public class MailAppBlock extends DLPBlock {

/**
 * MailAppBlock constructor comment.
 */

public MailAppBlock() {

}
/**
 * This method was created in VisualAge.
 * @param block com.ibm.jSyncManager.Protocol.Util.DLPBlock
 */
public MailAppBlock(DLPBlock block) {
	this.data=block.getData();
	this.blockSize=block.getBlockSize();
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
