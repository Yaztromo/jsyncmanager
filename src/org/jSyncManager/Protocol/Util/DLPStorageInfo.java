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
import java.io.Serializable;

/** DLPStorageInfo class.
  * This class holds information on the available system storage.
  * @author Brad BARCLAY &lt;bbarclay@acm.org&gt;
  * @author Lost modified by: $Author$ on $Date$.
  * @version $Revision$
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
