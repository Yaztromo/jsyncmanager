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

package jSyncManager.Protocol.Util;

import jSyncManager.Protocol.DLPFunctionCallException;
import jSyncManager.Tools.UnsignedByte;
import java.util.Enumeration;

/** DLPDatabaseList Group class.
  * This class holds information on a group of databases.
  * @author Brad BARCLAY &lt;bbarclay@acm.org&gt;
  * @author Lost modified by: $Author$ on $Date$.
  * @version $Revision$
  */
  
public class DLPDatabaseListGroup implements Enumeration {
	private char lastIndex;
	private byte flags;
	private byte actualCount;
	public static final byte MORE_DATABASES = -128;
	private int nextPtr;
	private DLPDatabaseInfo dbInfo[];

public DLPDatabaseListGroup(byte groupData[]) throws DLPFunctionCallException {
	lastIndex = 0;
	flags = 0;
	actualCount = 0;
	nextPtr = 0;
	dbInfo = null;
	int i = 0;

	try {
		setLastIndex((char)(UnsignedByte.intValue(groupData[i++]) * 256 + UnsignedByte.intValue(groupData[i++])));
		setFlags(groupData[i++]);
		setActualCount(groupData[i++]);
  		dbInfo = new DLPDatabaseInfo[UnsignedByte.intValue(getActualCount())];

		for(int j = 0; j < dbInfo.length; j++) {
			int k, size, startIndex;
         byte nextDB[];

         size=UnsignedByte.intValue(groupData[i]);
			nextDB = new byte[size];
         startIndex=i;
			System.arraycopy(groupData, i, nextDB, 0, 44);
			i+=44;k=44;

			for(; groupData[i] != 0; nextDB[k++] = groupData[i++]);
			//while (i<groupData.length && groupData[i]==0) i++;
         i=startIndex+size;
			dbInfo[j] = new DLPDatabaseInfo(nextDB);
		}
	} catch(Throwable throwable) {
		throw new DLPFunctionCallException("DLPDatabaseListGroup caught exception: " + throwable.toString(), DLPFunctionCallException.NO_DLP_ERROR);
	}
}

public static DLPDatabaseListGroup bytes2DBList(byte abyte0[]) throws DLPFunctionCallException {
	return new DLPDatabaseListGroup(abyte0);
}

public boolean checkFlag(byte byte0) {
	return (flags & byte0) != 0;
}

public byte getActualCount() {
	return actualCount;
}

public DLPDatabaseInfo getElement(int i) {
	return dbInfo[i];
}

 public byte getFlags() {
	return flags;
}

public char getLastIndex() {
	return lastIndex;
}

public boolean hasMoreElements() {
	return flags == -128;
}

public Object nextElement() {
	return dbInfo[nextPtr++];
}

private void setActualCount(byte byte0) {
	actualCount = byte0;
}

private void setFlags(byte byte0) {
	flags = byte0;
}

private void setLastIndex(char c) {
	lastIndex = c;
}

public String toString() {
	StringBuffer stringbuffer = new StringBuffer();
	for(int i = 0; i < dbInfo.length; i++) stringbuffer.append(dbInfo[i].toString());
	return stringbuffer.toString();
}

}
