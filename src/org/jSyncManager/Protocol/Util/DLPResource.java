package jSyncManager.Protocol.Util;

import jSyncManager.Protocol.DLPFunctionCallException;
import jSyncManager.Tools.UnsignedByte;
import java.io.Serializable;

/** DLPResource class.
  * This class holds a single data resource.
  * @author Brad BARCLAY &lt;bbarclay@acm.org&gt;
  * @version 1.0
  */
  
public class DLPResource implements Serializable {
	private int resourceType;
	private char resourceID;
	private char index;
	private char resourceSize;
	private byte data[];
	public static final byte DELETE_ALL = -128;
DLPResource() {
	resourceType = 0;
	resourceID = 0;
	index = 0;
	resourceSize = 0;
}
public DLPResource(byte abyte0[]) throws DLPFunctionCallException	{
	resourceType = 0;
	resourceID = 0;
	index = 0;
	resourceSize = 0;
	int i = 0;

	try {
		setResourceType(UnsignedByte.unsignedBytes2Int(abyte0[i++], abyte0[i++], abyte0[i++], abyte0[i++]));
		setResourceID(UnsignedByte.unsignedBytes2Char(abyte0[i++], abyte0[i++]));
		setIndex(UnsignedByte.unsignedBytes2Char(abyte0[i++], abyte0[i++]));
		setResourceSize(UnsignedByte.unsignedBytes2Char(abyte0[i++], abyte0[i++]));
		data = new byte[getResourceSize()];
		//for(int j = 0; j < data.length; j++) data[j] = abyte0[i++];
		System.arraycopy(abyte0, i, data, 0, data.length);
	} catch(Throwable throwable) {
		throw new DLPFunctionCallException(throwable.toString(), DLPFunctionCallException.NO_DLP_ERROR);
	}
}
public byte[] getData() {
	return data;
}
public char getIndex() {
	return index;
}
public char getResourceID() {
	return resourceID;
}
public char getResourceSize() {
	return resourceSize;
}
public int getResourceType() {
	return resourceType;
}
public String getResourceTypeString() {
	byte abyte0[] = new byte[4];
	int i = 0;
	for(int j = 0x1000000; j > 0; j /= 256) abyte0[i++] = (byte)((resourceType & j * 255) / j);
	return new String(abyte0);
}
void setData(byte abyte0[]) {
	data = abyte0;
}
void setIndex(char c) {
	index = c;
}
void setResourceID(char c) {
	resourceID = c;
}
void setResourceSize(char c) {
	resourceSize = c;
}
void setResourceType(int i) {
	resourceType = i;
}
}
