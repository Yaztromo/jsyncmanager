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
// $Id: ToDoListAppBlock.java,v 1.7 2003/04/23 03:20:24 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util.StdApps;

import org.jSyncManager.API.Protocol.Util.DLPBlock;
import org.jSyncManager.API.Tools.*;

// ==========================================================================

/** Application information block for the Palm ToDoList database.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2003/04/23 03:20:24 $.
  * @version $Revision: 1.7 $
  */

public class ToDoListAppBlock extends DLPBlock {
	private CategoryInfo categories[];
	private byte lastUniqueID;
	private int dirtyAppInfo;
	private byte sortOrder;
	
	public static final byte DUEDATE_PRIORITY = 0;
	public static final byte PRIORITY_DUEDATE = 1;
	public static final byte CATEGORY_PRIORITY = 2;
	public static final byte CATEGORY_DUEDATE = 3;
	private int numCategories = 0;

// ==========================================================================

/** ExpenseAppBlock default constructor.
 */
public ToDoListAppBlock() {
	categories = new CategoryInfo[16];
} // end-constructor

// --------------------------------------------------------------------------

/** ToDoListAppBlock constructor with given DLPBlock.
 * @param block org.jSyncManager.API.Protocol.Util.DLPBlock
 */
public ToDoListAppBlock(DLPBlock block) {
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
			for(int j1 = 0; j1 < 16 - abyte0.length; j1++) {
				data[l++] = 0;
			}
		}
	}

	for(int j = 0; j < 16; j++) data[l++] = categories[j].getCategoryID();

	data[l++] = lastUniqueID;
	data[l++] = 0;
	data[l++] = 0;
	data[l++] = 0;
	data[l++] = (byte)((dirtyAppInfo & 0xff000000) / 0x1000000);
	data[l++] = (byte)((dirtyAppInfo & 0xff0000) / 0x10000);
	data[l++] = (byte)((dirtyAppInfo & 0xff00) / 256);
	data[l++] = (byte)(dirtyAppInfo & 0xff);
	data[l++] = sortOrder;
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

/** Generate and return the data block.
 * @return byte[]
 */
public byte[] getData() {
	generateData();
	return data;
} // end-method

// --------------------------------------------------------------------------

/** Get the designator for Whether the app info has changed and needs to be refreshed.
 * @return char Dirty App info indicator.
 */
public int getDirtyAppInfo() {
	return dirtyAppInfo;
} // end-method

// --------------------------------------------------------------------------

/** Get the last unique ID.
 * @return byte Last unique ID.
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
	int i1 = 0;

	for(int i = 0; i < 16; i++) {
		categories[i] = new CategoryInfo();
		categories[i].setModifiedFlag((data[i1++] >> i & 0x1) != 0);
	}

	for(int j = 0; j < 16; j++) {
		byte abyte0[] = new byte[16];
		for(int l = 0; l < 16; l++) abyte0[l] = data[i1++];
		categories[j].setCategoryName(StringManipulator.strip(new String(abyte0)));
		if (categories[j].getCategoryName().length()>0) numCategories++;
	}

	for(int k = 0; k < 16; k++) categories[k].setCategoryID(data[i1++]);

	lastUniqueID = data[i1++];
	i1 += 3;
	dirtyAppInfo = UnsignedByte.unsignedBytes2Int(data[i1++], data[i1++], data[i1++], data[i1++]);
	sortOrder = data[i1++];
} // end-method

// --------------------------------------------------------------------------

/** Set the category info block, given the index.
 * @param i int Index of the category info slot.
 */
public void setCategoryInfo(CategoryInfo categoryinfo, int i) {
	categories[i] = categoryinfo;
} // end-method

// --------------------------------------------------------------------------

/** Set the designator for Whether the app info has changed and needs to be refreshed.
 * @param char Dirty App info indicator.
 */
public void setDirtyAppInfo(int i) {
	dirtyAppInfo = i;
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

