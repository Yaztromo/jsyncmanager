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
// $Id: DLPCardInfo.java,v 1.3 2003/01/17 10:12:08 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util;

import org.jSyncManager.API.Protocol.DLPFunctionCallException;
import org.jSyncManager.API.Tools.UnsignedByte;
import java.io.Serializable;


// ==========================================================================

/** DLPCardInfo class.
  * This class hold info on memory card information.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2003/01/17 10:12:08 $.
  * @version $Revision: 1.3 $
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

// ==========================================================================

private DLPCardInfo() {
	cardNumber = 0;
	cardVersion = 0;
	creationTime = null;
	romSize = 0;
	ramSize = 0;
	freeRam = 0;
	cardName = null;
} // end-constructor

// --------------------------------------------------------------------------

public DLPCardInfo(byte data[]) throws DLPFunctionCallException {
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
		setCardNumber(UnsignedByte.intValue(data[i++]));
		setCardVersion(UnsignedByte.intValue(data[i++]) * 256 + UnsignedByte.intValue(data[i++]));
		System.arraycopy(data, i, abyte1, 0, 8);

		setCreationTime(new DLP_Date(abyte1));
		setRomSize(UnsignedByte.unsignedBytes2Int(data[i++], data[i++], data[i++], data[i++]));
		setRamSize(UnsignedByte.unsignedBytes2Int(data[i++], data[i++], data[i++], data[i++]));
		setFreeRam(UnsignedByte.unsignedBytes2Int(data[i++], data[i++], data[i++], data[i++]));
		i = UnsignedByte.intValue(data[i++]);
		abyte1 = new byte[i];
		System.arraycopy(data, 26, abyte1, 0, i);
		
		setCardName(new String(abyte1));
		abyte1 = new byte[UnsignedByte.intValue(data[25])];
		System.arraycopy(data, 26+i, abyte1, 0, abyte1.length);
		
		setCardManufacturer(new String(abyte1));
	} catch(Exception exception) {
		throw new DLPFunctionCallException(exception.toString(), DLPFunctionCallException.NO_DLP_ERROR);
	}
} // end-constructor

// ==========================================================================

public String getCardManufacturer() {
	return cardManufacturer;
} // end-method

// --------------------------------------------------------------------------

public String getCardName() {
	return cardName;
} // end-method

// --------------------------------------------------------------------------

public int getCardNumber() {
	return cardNumber;
} // end-method

// --------------------------------------------------------------------------

public int getCardVersion() {
	return cardVersion;
} // end-method

// --------------------------------------------------------------------------

public DLP_Date getCreationTime() {
	return creationTime;
} // end-method

// --------------------------------------------------------------------------

public int getFreeRam() {
	return freeRam;
} // end-method

// --------------------------------------------------------------------------

public int getRamSize() {
	return ramSize;
} // end-method

// --------------------------------------------------------------------------

public int getRomSize() {
	return romSize;
} // end-method

// --------------------------------------------------------------------------

private void setCardManufacturer(String s) {
	cardManufacturer = s;
} // end-method

// --------------------------------------------------------------------------

private void setCardName(String s) {
	cardName = s;
} // end-method

// --------------------------------------------------------------------------

private void setCardNumber(int i) {
	cardNumber = i;
} // end-method

// --------------------------------------------------------------------------

private void setCardVersion(int i) {
	cardVersion = i;
} // end-method

// --------------------------------------------------------------------------

private void setCreationTime(DLP_Date dlp_date) {
	creationTime = dlp_date;
} // end-method

// --------------------------------------------------------------------------

private void setFreeRam(int i) {
	freeRam = i;
} // end-method

// --------------------------------------------------------------------------

private void setRamSize(int i) {
	ramSize = i;
} // end-method

// --------------------------------------------------------------------------

private void setRomSize(int i) {
	romSize = i;
} // end-method

// --------------------------------------------------------------------------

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
} // end-method

// ==========================================================================

} // end-class
