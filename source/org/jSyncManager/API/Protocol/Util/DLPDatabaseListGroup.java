// --------------------------------------------------------------------------
// The jSyncManager Project -- Source File.
// Copyright (c) 1998 - 2003 Brad BARCLAY <bbarclay@jsyncmanager.org>
// --------------------------------------------------------------------------
// OSI Certified Open Source Software
// --------------------------------------------------------------------------
//
// This library is free software; you can redistribute it and/or modify it
// under the terms of the GNU Lesser General Public License as published 
// by the Free Software Foundation; either version 2.1 of the License, or 
// (at your option) any later version.
//
// This library is distributed in the hope that it will be useful, but
// WITHOUT ANY WARRANTY; without even the implied warranty of 
// MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU 
// Lesser General Public License for more details.
//
// You should have received a copy of the GNU Lesser General Public 
// License along with this library; if not, write to the Free Software
// Foundation, Inc., 59 Temple Place, Suite 330, Boston, MA 02111-1307 USA
//
// --------------------------------------------------------------------------
// $Id: DLPDatabaseListGroup.java,v 1.3 2003/01/17 10:12:08 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util;

import org.jSyncManager.API.Protocol.DLPFunctionCallException;
import org.jSyncManager.API.Tools.UnsignedByte;
import java.util.Enumeration;


// ==========================================================================

/** DLPDatabaseList Group class.
  * This class holds information on a group of databases.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2003/01/17 10:12:08 $.
  * @version $Revision: 1.3 $
  */
  
public class DLPDatabaseListGroup implements Enumeration {
	private char lastIndex;
	private byte flags;
	private byte actualCount;
	public static final byte MORE_DATABASES = -128;
	private int nextPtr;
	private DLPDatabaseInfo dbInfo[];

// ==========================================================================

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
} // end-constructor


// ==========================================================================

public static DLPDatabaseListGroup bytes2DBList(byte abyte0[]) throws DLPFunctionCallException {
	return new DLPDatabaseListGroup(abyte0);
} // end-method

// --------------------------------------------------------------------------

public boolean checkFlag(byte byte0) {
	return (flags & byte0) != 0;
} // end-method

// --------------------------------------------------------------------------

public byte getActualCount() {
	return actualCount;
} // end-method

// --------------------------------------------------------------------------

public DLPDatabaseInfo getElement(int i) {
	return dbInfo[i];
} // end-method

// --------------------------------------------------------------------------

public byte getFlags() {
	return flags;
} // end-method

// --------------------------------------------------------------------------

public char getLastIndex() {
	return lastIndex;
} // end-method

// --------------------------------------------------------------------------

public boolean hasMoreElements() {
	return flags == -128;
} // end-method

// --------------------------------------------------------------------------

public Object nextElement() {
	return dbInfo[nextPtr++];
} // end-method

// --------------------------------------------------------------------------

private void setActualCount(byte byte0) {
	actualCount = byte0;
} // end-method

// --------------------------------------------------------------------------

private void setFlags(byte byte0) {
	flags = byte0;
} // end-method

// --------------------------------------------------------------------------

private void setLastIndex(char c) {
	lastIndex = c;
} // end-method

// --------------------------------------------------------------------------

public String toString() {
	StringBuffer stringbuffer = new StringBuffer();
	for(int i = 0; i < dbInfo.length; i++) stringbuffer.append(dbInfo[i].toString());
	return stringbuffer.toString();
} // end-method

// ==========================================================================

} // end-class
