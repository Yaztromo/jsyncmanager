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
// $Id: DateBookAppBlock.java,v 1.6 2003/04/23 00:22:52 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util.StdApps;

import org.jSyncManager.API.Protocol.Util.DLPBlock;
import org.jSyncManager.API.Tools.StringManipulator;

// ==========================================================================

/**
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2003/04/23 00:22:52 $.
  * @version $Revision: 1.6 $
  */

public class DateBookAppBlock extends DLPBlock {
	private CategoryInfo categories[];
	private byte lastUniqueID;
	private int numCategories = 0;
	private byte startOfWeek;

// ==========================================================================

/** DateBookAppBlock default constructor.
 */

public DateBookAppBlock() {
	super();
} // end-constructor

// --------------------------------------------------------------------------

/** DateBookAppBlock constructor from DLPBlock.
 * This constructor will parse the DLPBlock data.
 * @param block org.jSyncManager.API.Protocol.Util.DLPBlock
 */

public DateBookAppBlock(DLPBlock block) {
	this.data=block.getData();
	this.blockSize=block.getBlockSize();
	parseFields();
} // end-constructor

// ==========================================================================

/** Find the category info block, given the category ID.
 * @param i int category ID
 * @return int Index of the category info block.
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
	int l = 0;
	data[l++] = 0;
	data[l++] = 0;
	data[l++] = 0;
	data[l++] = 0;

	for(int i = 0; i < 16; i++) {
		byte abyte0[] = categories[i].getCategoryName().getBytes();
		int k = abyte0.length <= 16 ? abyte0.length : 16;
		for(int i1 = 0; i1 < k; i1++) data[l++] = abyte0[i1];

		if(abyte0.length < 16) {
			for(int j1 = 0; j1 < 16 - abyte0.length; j1++) data[l++] = 0;
		}
	}

	for(int j = 0; j < 16; j++) data[l++] = categories[j].getCategoryID();

	data[l++] = lastUniqueID;
	data[l++] = 0;
	data[l++] = 0;
	data[l++] = 0;
	data[l++] = startOfWeek;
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

/** Generate and return the raw data block from the existing fields.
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

/** Return the byte value for the start of the week.
 * @return byte
 */

public byte getStartOfWeek() {
	return startOfWeek;
} // end-method

// --------------------------------------------------------------------------

/** Parse the data fields.
 */
protected void parseFields() {
	int counter = 0;

	for(int i = 0; i < 16; i++) {
		categories[i] = new CategoryInfo();
		categories[i].setModifiedFlag((data[counter++] >> i & 0x1) != 0);
	} 
	
	for(int j = 0; j < 16; j++) {
		byte temp[] = new byte[16];
		for(int l = 0; l < 16; l++) temp[l] = data[counter++];
		categories[j].setCategoryName(StringManipulator.strip(new String(temp)));
		if (categories[j].getCategoryName().length()>0) numCategories++;
	}

	for(int k = 0; k < 16; k++) categories[k].setCategoryID(data[counter++]);

	lastUniqueID = data[counter++];
	counter += 3;
	startOfWeek = data[counter++];
} // end-method

// --------------------------------------------------------------------------

/** Set the category info block, given the index.
 * @param i int Index of the category info slot.
 */
public void setCategoryInfo(CategoryInfo categoryinfo, int i) {
	categories[i] = categoryinfo;
} // end-method

// --------------------------------------------------------------------------

/** Set the number of categories.
 * @param newValue int
 */
private void setNumCategories(int newValue) {
	this.numCategories = newValue;
} // end-method

// --------------------------------------------------------------------------

/** Set the value for the start of the week field.
 * @param newValue byte
 */

public void setStartOfWeek(byte newValue) {
	this.startOfWeek = newValue;
} // end-method

// ==========================================================================

} // end-class

