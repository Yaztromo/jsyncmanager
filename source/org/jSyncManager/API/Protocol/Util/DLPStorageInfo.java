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
// $Id: DLPStorageInfo.java,v 1.4 2003/04/13 22:48:09 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util;

import org.jSyncManager.API.Protocol.DLPFunctionCallException;
import org.jSyncManager.API.Tools.UnsignedByte;
import java.io.Serializable;

// ==========================================================================

/** The DLP Storage Information class.
  * This class holds information on the available system storage.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2003/04/13 22:48:09 $.
  * @version $Revision: 1.4 $
  */

public class DLPStorageInfo implements Serializable {
   /** A field to store the number of cards present on the system.         */
	private int numCards=0;

   /** A flag te denote wether or not the handheld has more cards.
     * This is set to <b>true</b> if there are more cards present, <b>false</b> otherwise.
     */
	private boolean hasMoreCards=false;

   /** The Card Info objects for all available cards on the system.        */
	private DLPCardInfo cards[]=null;

   /** The number of ROM databases present on the system.                  */
	private int romDataBaseCount=0;

   /** The number of RAM databases present on the system.                  */
	private int ramDatabaseCount=0;

   /** A flag denoting wether or not an extended responce was detected.
     * This is set automatically to <b>true</b> if extended information 
     * was received, <b>false</b> otherwise.
     */
	private boolean extResponse=false;

// ==========================================================================

/** Construct a new Storage Info object based on the received arguments.
  * @param arg1 the first argument received in response to the storage info request.
  * @param the secord argument received, or null if no second argument was received.
  * @exception DLPFunctionCallException if any parsing errors are detected.
  */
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
} // end-constructor

// ==========================================================================

/** Get the Card Info object for the specified card, by index.
  * @param i the index of the card to query.
  * @exception DLPFunctionCallException if the specified card doesn't exist.
  */
public DLPCardInfo getCardInfo(int i) throws DLPFunctionCallException {
	try {
		return cards[i];
	} catch(Throwable ex) {
		throw new DLPFunctionCallException("Invalid Card ID number: " + i, DLPFunctionCallException.NO_DLP_ERROR);
	}
} // end-method

// --------------------------------------------------------------------------

/** Check to see if the handheld has more cards not reported by this object.
  * @return <b>true</b> if the handheld has more cards to report, <b>false</b> otherwise.
  */
public boolean getHasMoreCards() {
	return hasMoreCards;
} // end-method

// --------------------------------------------------------------------------

/** Gets the total number of cards available on the handheld.
  * @return the total number of cards available on the handheld.
  */
public int getNumCards() {
	return numCards;
} // end-method

// --------------------------------------------------------------------------

/** Gets the total count of RAM-based databases.
  * @return the total count of RAM-based databases.
  */
public int getRamDatabaseCount() {
	return ramDatabaseCount;
} // end-method

// --------------------------------------------------------------------------

/** Gets the total count of ROM-based databases.
  * @return the total count of ROM-based databases.
  */
public int getRomDatabaseCount() {
	return romDataBaseCount;
} // end-method

// --------------------------------------------------------------------------

/** Checks to see wether or not this object received an extended response.
  * @return <b>true</b> if an extended response was detected, <b>false</b> otherwise.
  */
public boolean hasExtendedResponse() {
	return extResponse;
} // end-method

// --------------------------------------------------------------------------

/** Sets the flag denoting that more cards are available on the system.
  * @param flag <b>true</b> if more cards are available on the handheld, <b>false</b> otherwise.
  */
private void setHasMoreCards(boolean flag) {
	hasMoreCards = flag;
} // end-method

// --------------------------------------------------------------------------

/** Sets the total number of cards available on the system.
  * @param i the total number of cards available on the system.
  */
private void setNumCards(int i) {
	numCards = i;
} // end-method

// --------------------------------------------------------------------------

/** Sets the RAM-based database count.
  * @param i the RAM-based database count.
  */
private void setRamDatabaseCount(int i) {
	ramDatabaseCount = i;
} // end-method

// --------------------------------------------------------------------------

/** Sets the ROM-based database count.
  * @param i the ROM-based database count.
  */
private void setRomDatabaseCount(int i) {
	romDataBaseCount = i;
} // end-method

// --------------------------------------------------------------------------

/** Convert this object to a human-readable String.
  * @return this object as a human-readable String.
  */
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
} // end-method

// ==========================================================================

} // end-class

