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
// $Id: DLPStorageInfo.java,v 1.1.1.1 2002/11/27 17:28:09 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util;

import org.jSyncManager.API.Protocol.DLPFunctionCallException;
import org.jSyncManager.API.Tools.UnsignedByte;
import java.io.Serializable;

/** DLPStorageInfo class.
  * This class holds information on the available system storage.
  * @author Brad BARCLAY &lt;bbarclay@acm.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2002/11/27 17:28:09 $.
  * @version $Revision: 1.1.1.1 $
  */

public class DLPStorageInfo implements Serializable {
	private int numCards=0;
	private boolean hasMoreCards=false;
	private DLPCardInfo cards[]=null;
	private int romDataBaseCount=0;
	private int ramDatabaseCount=0;
	private boolean extResponse=false;
public DLPStorageInfo(byte arg1[], byte arg2[]) throws DLPFunctionCallException {
	int i = 0;

	try {
		setNumCards(UnsignedByte.intValue(arg1[i++]) + 1);
		setHasMoreCards(UnsignedByte.intValue(arg1[i++]) != 0);
		i++;
		int j = UnsignedByte.intValue(arg1[i++]);
		int m = i;
		cards = new DLPCardInfo[j];

		for(int k = 0; k < j; k++) {
			byte temp[] = new byte[UnsignedByte.intValue(arg1[m])];

			//for(int l = 0; l < 26 + UnsignedByte.intValue(arg1[m + 24]) + UnsignedByte.intValue(arg1[m + 25]); l++) {
			//	temp[l] = arg1[m + l];
			//}
			System.arraycopy(arg1, m, temp, 0, 26 + UnsignedByte.intValue(arg1[m + 24]) + UnsignedByte.intValue(arg1[m + 25]));

			cards[k] = new DLPCardInfo(temp);
			m += UnsignedByte.intValue(arg1[m + 24]) + UnsignedByte.intValue(arg1[m + 25]);
		}

		if(arg2 != null) {
			extResponse = true;
			setRomDatabaseCount(UnsignedByte.intValue(arg2[0]) * 256 + UnsignedByte.intValue(arg2[1]));
			setRamDatabaseCount(UnsignedByte.intValue(arg2[2]) * 256 + UnsignedByte.intValue(arg2[3]));
		}
	} catch(Throwable t) {
		throw new DLPFunctionCallException("DLPStorageInfo caught throwable: " + t.toString(), DLPFunctionCallException.NO_DLP_ERROR);
	}
}
public DLPCardInfo getCardInfo(int i) throws DLPFunctionCallException {
	try {
		return cards[i];
	} catch(Throwable ex) {
		throw new DLPFunctionCallException("Invalid Card ID number: " + i, DLPFunctionCallException.NO_DLP_ERROR);
	}
}
public boolean getHasMoreCards() {
	return hasMoreCards;
}
public int getNumCards() {
	return numCards;
}
public int getRamDatabaseCount() {
	return ramDatabaseCount;
}
public int getRomDatabaseCount() {
	return romDataBaseCount;
}
public boolean hasExtendedResponse() {
	return extResponse;
}
private void setHasMoreCards(boolean flag) {
	hasMoreCards = flag;
}
private void setNumCards(int i) {
	numCards = i;
}
private void setRamDatabaseCount(int i) {
	ramDatabaseCount = i;
}
private void setRomDatabaseCount(int i) {
	romDataBaseCount = i;
}
public String toString() {
	StringBuffer stringbuffer = new StringBuffer();
	stringbuffer.append("Number of Cards:    " + numCards + "\n");
	stringbuffer.append("Has More Cards:     " + hasMoreCards + "\n");

	if(extResponse) {
		stringbuffer.append("ROM Database Count: " + romDataBaseCount + "\n");
		stringbuffer.append("RAM Database Count: " + ramDatabaseCount + "\n");
	}

	for(int i = 0; i < cards.length; i++) {
		stringbuffer.append("Card #" + i + ":\n");
		stringbuffer.append(cards[i].toString());
	}

	return stringbuffer.toString();
}
}
