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
// $Id: DLPCardInfo.java,v 1.1.1.1 2002/11/27 17:28:06 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util;

import org.jSyncManager.API.Protocol.DLPFunctionCallException;
import org.jSyncManager.API.Tools.UnsignedByte;
import java.io.Serializable;

/** DLPCardInfo class.
  * This class hold info on memory card information.
  * @author Brad BARCLAY &lt;bbarclay@acm.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2002/11/27 17:28:06 $.
  * @version $Revision: 1.1.1.1 $
  */

public class DLPCardInfo implements Serializable {
	private int cardNumber;
	private int cardVersion;
	private DLP_Date creationTime;
	private int romSize;
	private int ramSize;
	private int freeRam;
	private String cardName;
	private String cardManufacturer;
private DLPCardInfo() {
	cardNumber = 0;
	cardVersion = 0;
	creationTime = null;
	romSize = 0;
	ramSize = 0;
	freeRam = 0;
	cardName = null;
}
public DLPCardInfo(byte abyte0[]) throws DLPFunctionCallException {
	cardNumber = 0;
	cardVersion = 0;
	creationTime = null;
	romSize = 0;
	ramSize = 0;
	freeRam = 0;
	cardName = null;
	int i = 0;
	byte abyte1[] = new byte[8];

	try {
		i++;
		setCardNumber(UnsignedByte.intValue(abyte0[i++]));
		setCardVersion(UnsignedByte.intValue(abyte0[i++]) * 256 + UnsignedByte.intValue(abyte0[i++]));
		//for(int j = 0; j < 8; j++) abyte1[j] = abyte0[i++];
		System.arraycopy(abyte0, i, abyte1, 0, 8);

		setCreationTime(new DLP_Date(abyte1));
		setRomSize(UnsignedByte.unsignedBytes2Int(abyte0[i++], abyte0[i++], abyte0[i++], abyte0[i++]));
		setRamSize(UnsignedByte.unsignedBytes2Int(abyte0[i++], abyte0[i++], abyte0[i++], abyte0[i++]));
		setFreeRam(UnsignedByte.unsignedBytes2Int(abyte0[i++], abyte0[i++], abyte0[i++], abyte0[i++]));
		i = UnsignedByte.intValue(abyte0[i++]);
		abyte1 = new byte[i];
		//for(int k = 0; k < i; k++) abyte1[k] = abyte0[26 + k];
		System.arraycopy(abyte0, 26, abyte1, 0, i);
		
		setCardName(new String(abyte1));
		abyte1 = new byte[UnsignedByte.intValue(abyte0[25])];
		//for(int l = 0; l < abyte1.length; l++) abyte1[l] = abyte0[26 + i + l];
		System.arraycopy(abyte0, 26+i, abyte1, 0, abyte1.length);
		
		setCardManufacturer(new String(abyte1));
	} catch(Exception exception) {
		throw new DLPFunctionCallException(exception.toString(), DLPFunctionCallException.NO_DLP_ERROR);
	}
}
public String getCardManufacturer() {
	return cardManufacturer;
}
public String getCardName() {
	return cardName;
}
public int getCardNumber() {
	return cardNumber;
}
public int getCardVersion() {
	return cardVersion;
}
public DLP_Date getCreationTime() {
	return creationTime;
}
public int getFreeRam() {
	return freeRam;
}
public int getRamSize() {
	return ramSize;
}
public int getRomSize() {
	return romSize;
}
private void setCardManufacturer(String s) {
	cardManufacturer = s;
}
private void setCardName(String s) {
	cardName = s;
}
private void setCardNumber(int i) {
	cardNumber = i;
}
private void setCardVersion(int i) {
	cardVersion = i;
}
private void setCreationTime(DLP_Date dlp_date) {
	creationTime = dlp_date;
}
private void setFreeRam(int i) {
	freeRam = i;
}
private void setRamSize(int i) {
	ramSize = i;
}
private void setRomSize(int i) {
	romSize = i;
}
public String toString() {
	StringBuffer stringbuffer = new StringBuffer();
	stringbuffer.append("  Card Number:        " + cardNumber + "\n");
	stringbuffer.append("  Card Version:       " + cardVersion + "\n");
	stringbuffer.append("  Creation Time:      " + creationTime.toString() + "\n");
	stringbuffer.append("  ROM Size:           " + romSize + "\n");
	stringbuffer.append("  RAM Size:           " + ramSize + "\n");
	stringbuffer.append("  Free RAM:           " + freeRam + "\n");
	stringbuffer.append("  Card Name:          " + cardName + "\n");
	stringbuffer.append("  Card Manufacturer:  " + cardManufacturer + "\n");
	return stringbuffer.toString();
}
}
