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
// $Id: ExpenseAppBlock.java,v 1.6 2003/04/23 00:22:52 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util.StdApps;

import org.jSyncManager.API.Protocol.Util.DLPBlock;
import org.jSyncManager.API.Tools.StringManipulator;

// ==========================================================================

/** Application information block for the Palm Expense database.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2003/04/23 00:22:52 $.
  * @version $Revision: 1.6 $
  */

public class ExpenseAppBlock extends DLPBlock {

// ==========================================================================

    /** Internal class for currency information.
     */
	class CurrencyInfo {
		String country;
		String symbol;
		String exchangeRate;

		byte[] toBytes() {
			byte abyte0[] = new byte[28];
			int l1 = 0;
			byte abyte1[] = country.getBytes();
			int k1 = abyte1.length <= 16 ? abyte1.length : 16;
			for(int i = 0; i < k1; i++) abyte0[l1++] = abyte1[i];

			if(abyte1.length < 16) {
				for(int j = 0; j < 16 - abyte1.length; j++) abyte0[l1++] = 0;
			}

			abyte1 = symbol.getBytes();
			k1 = abyte1.length <= 4 ? abyte1.length : 4;
			for(int k = 0; k < k1; k++) abyte0[l1++] = abyte1[k];

			if(abyte1.length < 4) {
				for(int l = 0; l < 4 - abyte1.length; l++) abyte0[l1++] = 0;
			}

			abyte1 = exchangeRate.getBytes();
			k1 = abyte1.length <= 8 ? abyte1.length : 8;
			for(int i1 = 0; i1 < k1; i1++) abyte0[l1++] = abyte1[i1];

			if(abyte1.length < 8) {
				for(int j1 = 0; j1 < 8 - abyte1.length; j1++) abyte0[l1++] = 0;
			}
			
			return abyte0;
		}

		CurrencyInfo(byte abyte0[], int i) {
			int i1 = i;
			byte abyte1[] = new byte[16];
			for(int j = 0; j < 16; j++) abyte1[j] = abyte0[i1++];

			country = new String(abyte1);
			i1++;
			abyte1 = new byte[4];
			for(int k = 16; k < 20; k++) abyte1[k] = abyte0[i1++];

			symbol = new String(abyte1);
			i1++;
			abyte1 = new byte[8];
			for(int l = 20; l < 28; l++) abyte1[l] = abyte0[i1++];

			exchangeRate = new String(abyte1);
			i1++;
		}
	} // end-inner-class

// ..........................................................................

	private CategoryInfo categories[];
	private byte lastUniqueID;
	private byte sortOrder;
	private CurrencyInfo currencies[];
	public static final byte SORT_BY_DATE = 0;
	public static final byte SORT_BY_TYPE = 1;
	public static final byte MAX_CUSTOM_CURRENCIES = 4;
	public static final byte COUNTRY = 10;
	public static final byte SYMBOL = 11;
	public static final byte EXCHANGE_RATE = 12;
	private int numCategories=0;

// ==========================================================================
/** ExpenseAppBlock default constructor.
 */
public ExpenseAppBlock() {
	categories = new CategoryInfo[16];
	currencies = new CurrencyInfo[4];
} // end-constructor

// --------------------------------------------------------------------------

/** ExpenseAppBlock constructor with given DLPBlock.
 * @param block org.jSyncManager.API.Protocol.Util.DLPBlock
 */
public ExpenseAppBlock(DLPBlock block) {
	this.data=block.getData();
	this.blockSize=block.getBlockSize();
	parseFields();
} // end-constructor

// ==========================================================================

/** Find the category info block given the category ID.
 * @param i int Requested category ID.
 * @return int Index of requested category.
 */
public int findCategoryInfo(int i) {
	for(int j = 0; j < 16; j++) {
		if(categories[j].getCategoryID() == i) {
			return j;
		}
	}
	return 0;
} // end-method

// --------------------------------------------------------------------------

/** Generate the raw data block from the existing fields.
 */
protected void generateData() {
	data = new byte[392];
	int j1 = 0;
	data[j1++] = 0;
	data[j1++] = 0;
	data[j1++] = 0;
	data[j1++] = 0;

	for(int i = 0; i < 16; i++) {
		byte abyte0[] = categories[i].getCategoryName().getBytes();
		int l = abyte0.length <= 16 ? abyte0.length : 16;
		for(int k1 = 0; k1 < l; k1++) data[j1++] = abyte0[k1];

		if(abyte0.length < 16) {
			for(int l1 = 0; l1 < 16 - abyte0.length; l1++) {
				data[j1++] = 0;
			}
		}
	}

	for(int j = 0; j < 16; j++) data[j1++] = categories[j].getCategoryID();

	data[j1++] = lastUniqueID;
	data[j1++] = 0;
	data[j1++] = 0;
	data[j1++] = 0;
	data[j1++] = sortOrder;

	for(int k = 0; k < 4; k++) {
			byte abyte1[] = currencies[k].toBytes();
			for(int i1 = 0; i1 < abyte1.length; i1++) data[j1++] = abyte1[i1];
	}
} // end-method

// --------------------------------------------------------------------------

/** Get the category info block given the category index.
 * @param i int index to the desired category info.
 * @return CategoryInfo
 */
public CategoryInfo getCategoryInfo(int i) {
	try {
		return categories[i];
	} catch(Throwable ex) {
		return null;
	}
} // end-method

// --------------------------------------------------------------------------

/** Return a String representation of the currency info block.
 * @param byte0 byte data of information type requested.
 * @param i int index to currency info block.
 * @return String
 */
public String getCurrencyInfo(byte byte0, int i) {
	switch(byte0) {
		case 10: /* '\n' */
			return currencies[i].country;

		case 11: /* '\013' */
			return currencies[i].symbol;

		case 12: /* '\f' */
			return currencies[i].exchangeRate;
	}

	return null;
} // end-method

// --------------------------------------------------------------------------

/** Generate and return the data block.
 * @return byte[]
 */
public byte[] getData() {
	generateData();
	return data;
} // end-method

// --------------------------------------------------------------------------

/** Return the last unique ID.
 * @return byte
 */
public byte getLastUniqueID() {
	return lastUniqueID;
} // end-method

// --------------------------------------------------------------------------

/** Return the number of categories.
 * @return int
 */
public int getNumCategories() {
	return numCategories;
} // end-method

// --------------------------------------------------------------------------

/** Get the sort order for the data records.
 * @return byte Sort order.
 */
public byte getSortOrder() {
	return sortOrder;
} // end-method

// --------------------------------------------------------------------------

/** Parse the data fields.
 */
protected void parseFields() {
	int count1 = 0;

	for(int i = 0; i < 16; i++) {
		categories[i] = new CategoryInfo();
		categories[i].setModifiedFlag((data[count1++] >> i & 0x1) != 0);
	}

	for(int j = 0; j < 16; j++) {
		byte temp[] = new byte[16];
		for(int m = 0; m < 16; m++) temp[m] = data[count1++];
		categories[j].setCategoryName(StringManipulator.strip(new String(temp)));
		if (categories[j].getCategoryName().length()>0) numCategories++;
	}

	for(int k = 0; k < 16; k++) categories[k].setCategoryID(data[count1++]);

	lastUniqueID = data[count1++];
	count1 += 3;
	sortOrder = data[count1++];

	for(int l = 0; l < 4; l++) {
		currencies[l] = new CurrencyInfo(data, count1);
		count1 += 28;
	}
} // end-method

// --------------------------------------------------------------------------

/** Set the category info block, given the index.
 * @param i int Index of the category info slot.
 */
public void setCategoryInfo(CategoryInfo categoryinfo, int i) {
	categories[i] = categoryinfo;
} // end-method

// --------------------------------------------------------------------------

/** Set the category info field value <code>s</code> for the type 
 * <code>byte0</code> and index <code>i</code> given.
 * @param byte0 byte value of the currency field type.
 * @param i int value of the index for the requested category info block.
 * @param s String value of the data to set.
 */
public void setCurrencyInfo(byte byte0, int i, String s) {
	switch(byte0) {
		case 10: /* '\n' */
			currencies[i].country = s;
			break;
		case 11: /* '\013' */
			currencies[i].symbol = s;
			break;
		case 12: /* '\f' */
			currencies[i].exchangeRate = s;
			break;
		default:
			return;
	}
} // end-method

// --------------------------------------------------------------------------

/** Set the number of categories.
 * @param newValue int
 */
private void setNumCategories(int newValue) {
	this.numCategories = newValue;
} // end-method

// --------------------------------------------------------------------------
/** Set the sort order of this application block.
 * @param byte0 byte representation of the sort order.
 */
public void setSortOrder(byte byte0) {
	sortOrder = byte0;
} // end-method

// ==========================================================================

} // end-class

