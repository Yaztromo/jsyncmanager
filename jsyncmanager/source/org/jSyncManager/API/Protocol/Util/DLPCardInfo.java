// --------------------------------------------------------------------------
// The jSyncManager Project -- Source File.
// Copyright (c) 1998 - 2004 Brad BARCLAY <bbarclay@jsyncmanager.org>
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
// $Id: DLPCardInfo.java,v 3.2 2004/07/14 04:31:14 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util;

import org.jSyncManager.API.Protocol.DLPFunctionCallException;
import org.jSyncManager.API.Tools.UnsignedByte;
import java.io.Serializable;

// ==========================================================================

/** A class to hold information on a handheld memory card.
  * This class hold info on memory card information.  As this information is 
  * typically burned into the memory card itself, instancef of 
  * this class is not writable to the handheld.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2004/07/14 04:31:14 $.
  * @version $Revision: 3.2 $
  */
public class DLPCardInfo implements Serializable {
   /** A field to store the card number.                                   */
	private int cardNumber=0;

   /** A field to store the card version.                                  */
	private int cardVersion=0;

   /** A field to store the cards creation (manufacturing) time.           */
	private DLP_Date creationTime=null;

   /** A field to store the amount of ROM on the card.                     */
	private int romSize=0;

   /** A field to store the amount of RAM on the card.                     */
	private int ramSize=0;

   /** A field to store the amount of free RAM on the card.                */
	private int freeRam=0;

   /** A field to store the name of the card.                              */
	private String cardName=null;

   /** A field to store the name of the cards manufacturer.                */
	private String cardManufacturer=null;

// ==========================================================================

/** Construct a new Card Info object with null values.
  */
private DLPCardInfo() {
} // end-constructor

// --------------------------------------------------------------------------

/** Construct a new Card Info object using the specified card info byte array.
  * @param data a byte array containing PalmOS formatted card information.
  * @exception DLPFunctionCallException thrown if an error occurs parsing the card info byte array.
  */
public DLPCardInfo(byte data[]) throws DLPFunctionCallException {
	int i = 0;
	byte temp[] = new byte[8];

	try {
		i++;
		setCardNumber(UnsignedByte.intValue(data[i++]));
      setCardVersion(UnsignedByte.unsignedBytes2Char(data[i++], data[i++]));
		System.arraycopy(data, i, temp, 0, 8);
      i+=8;

		setCreationTime(new DLP_Date(temp));
		setRomSize(UnsignedByte.unsignedBytes2Int(data[i++], data[i++], data[i++], data[i++]));
		setRamSize(UnsignedByte.unsignedBytes2Int(data[i++], data[i++], data[i++], data[i++]));
		setFreeRam(UnsignedByte.unsignedBytes2Int(data[i++], data[i++], data[i++], data[i++]));
		int cardNameSize = UnsignedByte.intValue(data[i++]);
      int manufacturerNameSize = UnsignedByte.intValue(data[i++]);
		temp = new byte[cardNameSize];
		System.arraycopy(data, 26, temp, 0, cardNameSize);
		
		setCardName(new String(temp));
		temp = new byte[manufacturerNameSize];
		System.arraycopy(data, 26+cardNameSize, temp, 0, temp.length);
		
		setCardManufacturer(new String(temp));
	} catch(Exception exception) {
		throw new DLPFunctionCallException(exception.toString(), DLPFunctionCallException.NO_DLP_ERROR);
	}
} // end-constructor

// ==========================================================================

/** Retreives the name of the cards manufacturer.
  * @return  the name of the cards manufacturer.
  */
public String getCardManufacturer() {
	return cardManufacturer;
} // end-method

// --------------------------------------------------------------------------

/** Retreives the name of the card.
  * @return  the name of the card.
  */
public String getCardName() {
	return cardName;
} // end-method

// --------------------------------------------------------------------------

/** Retreives the card number.
  * @return  the card number.
  */
public int getCardNumber() {
	return cardNumber;
} // end-method

// --------------------------------------------------------------------------

/** Retreives the cards version information.
  * @return  the cards version information.
  */
public int getCardVersion() {
	return cardVersion;
} // end-method

// --------------------------------------------------------------------------

/** Retreives the creation time.
  * @return  the creation time.
  */
public DLP_Date getCreationTime() {
	return creationTime;
} // end-method

// --------------------------------------------------------------------------

/** Retreives the amount of free RAM.
  * @return  the amount of free RAM.
  */
public int getFreeRam() {
	return freeRam;
} // end-method

// --------------------------------------------------------------------------

/** Retreives the total RAM size of the card.
  * @return  the total RAM size of the card.
  */
public int getRamSize() {
	return ramSize;
} // end-method

// --------------------------------------------------------------------------

/** Retreives the total ROM size of the card.
  * @return  the total ROM size of the card.
  */
public int getRomSize() {
	return romSize;
} // end-method

// --------------------------------------------------------------------------

/** Sets the card manufacturer name.
  * @param s the card manufacturer name.
  */
private void setCardManufacturer(String s) {
	cardManufacturer = s;
} // end-method

// --------------------------------------------------------------------------

/** Sets the card name.
  * @param s the card name.
  */
private void setCardName(String s) {
	cardName = s;
} // end-method

// --------------------------------------------------------------------------

/** Sets the logical card number.
  * @param i the logical card number.
  */
private void setCardNumber(int i) {
	cardNumber = i;
} // end-method

// --------------------------------------------------------------------------

/** Sets the cards version.
  * @param i the cards version.
  */
private void setCardVersion(int i) {
	cardVersion = i;
} // end-method

// --------------------------------------------------------------------------

/** Sets the cards creation time.
  * @param time the cards creation time.
  */
private void setCreationTime(DLP_Date time) {
	creationTime = time;
} // end-method

// --------------------------------------------------------------------------

/** Sets the amount of free RAM reported by the card.
  * @param i the amount of free RAM reported by the card.
  */
private void setFreeRam(int i) {
	freeRam = i;
} // end-method

// --------------------------------------------------------------------------

/** Sets the amount of RAM reported by the card.
  * @param i the amount of RAM reported by the card.
  */
private void setRamSize(int i) {
	ramSize = i;
} // end-method

// --------------------------------------------------------------------------

/** Sets the amount of ROM reported by the card.
  * @param i the amount of ROM reported by the card.
  */
private void setRomSize(int i) {
	romSize = i;
} // end-method

// --------------------------------------------------------------------------

/** Converts the contents of the Card Info object to a human-readable String.
  * @return  the contents of the Card Info object to a human-readable String.
  */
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

