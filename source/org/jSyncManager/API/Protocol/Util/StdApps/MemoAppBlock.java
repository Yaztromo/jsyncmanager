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
// $Id: MemoAppBlock.java,v 1.6 2003/04/23 03:20:23 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util.StdApps;

import org.jSyncManager.API.Protocol.Util.DLPBlock;
import org.jSyncManager.API.Tools.*;

// ==========================================================================

/** This class parses and generates the application block information 
  * for the MemoPad application.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2003/04/23 03:20:23 $.
  * @version $Revision: 1.6 $
  */

public class MemoAppBlock extends DLPBlock {
   /** An array of Category objects associated with this database app block.  */
	private CategoryInfo categories[];

   /** The last unique ID used in this database.                              */
	private byte lastUniqueID;

   /** A constant denoting that the records should be unsorted.
     */
	public static final byte UNSORTED = 0;

   /** A constant denoting that the records should be alphabetical.
     */
	public static final byte ALPHA_ORDER = 1;

   /** The sort order to apply to this database.                              
     * @see MemoAppBlock#UNSORTED
     * @see MemoAppBlock#ALPHA_ORDER
     */
	private byte sortOrder;

   /** The number of categories retreived.                                    */
	private int numCategories = 0;

// ==========================================================================

/** Constructs an empty Memo application block.
  */

public MemoAppBlock() {
	categories = new CategoryInfo[16];
} // end-constructor

// --------------------------------------------------------------------------

/** Constructs an application block based on the block information passed.
  * @param block the DLPBlock containing the MemoPad application block to parse.
  */
public MemoAppBlock(DLPBlock block) {
	this.data=block.getData();
	this.blockSize=block.getBlockSize();
	parseFields();
} // end-constructor

// ==========================================================================

/** Retreives the category index for the category with the specified category ID, if available.
  * @param i the category ID of the information to retreive.
  * @return the category index of the category with the specified ID, or -1 if the cotegory is not found.
  */
public int findCategoryInfo(int i) {
	for(int j = 0; j < 16; j++) {
		if(categories[j].getCategoryID() == i) {
			return j;
		}
	}
	return -1;
} // end-method

// --------------------------------------------------------------------------

/** Takes this classes fields and uses them to generate a byte 
  * array representation of the App Block.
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
	data[l++] = 0;
	data[l++] = 0;
	data[l++] = sortOrder;
} // end-method

// --------------------------------------------------------------------------

/** Retreives the category info for the category with the specified index number.
  * @param i the index number of the category to retreive.
  * @return CateroryInfo the requested category information.
  */
public CategoryInfo getCategoryInfo(int i) {
	try {
		return categories[i];
	} catch(Throwable ex) {
		return null;
	}
} // end-method

// --------------------------------------------------------------------------

/** Retreives the data array for this application block object.
  * @return the data array for this application block object.
  */
public byte[] getData() {
	generateData();
	return data;
} // end-method

// --------------------------------------------------------------------------

/** Retreives the last unique category ID number.
  * @return the last unique category ID number.
  */
public byte getLastUniqueID() {
	return lastUniqueID;
} // end-method

// --------------------------------------------------------------------------

/** Retreives the number of categories held in this application block.
  * @return the number of categories held in this application block.
  */
public int getNumCategories() {
	return numCategories;
} // end-method

// --------------------------------------------------------------------------

/** Retreives the sort order in use by this application block.
  * @return the sort order in use by this application block.
  */
public byte getSortOrder() {
	return sortOrder;
} // end-method

// --------------------------------------------------------------------------

/** Parses the data array into a set of class fields.
  */
protected void parseFields() {
	int counter = 0;
   int flags=(int)UnsignedByte.unsignedBytes2Char(data[counter++], data[counter++]);

	for(int i = 0; i < 16; i++) {
		categories[i] = new CategoryInfo();
		categories[i].setModifiedFlag((flags >> i & 0x1) != 0);
	} 
	
	for(int j = 0; j < 16; j++) {
		byte temp[] = new byte[16];
		for(int l = 0; l < 16; l++) temp[l] = data[counter++];
		categories[j].setCategoryName(StringManipulator.strip(new String(temp)));
		if (categories[j].getCategoryName().length()>0) numCategories++;
	}

	for(int k = 0; k < 16; k++) categories[k].setCategoryID(data[counter++]);

	lastUniqueID = data[counter++];
	counter += 5;
	sortOrder = data[counter++];
} // end-method

// --------------------------------------------------------------------------

/** Sets the category information for the specified category index.
  * @param CategoryInfo the category information.
  * @param i the index in which to store this category information.
  */
public void setCategoryInfo(CategoryInfo categoryinfo, int i) {
	categories[i] = categoryinfo;
} // end-method

// --------------------------------------------------------------------------

/** Sets the number of categories.
  * @param newValue the number of categories.
  */
private void setNumCategories(int newValue) {
	this.numCategories = newValue;
} // end-method

// --------------------------------------------------------------------------

/** Sets the sort order.
  * @param so the sort order to bet set.
  * @see MemoAppBlock#UNSORTED
  * @see MemoAppBlock#ALPHA_ORDER
  */
public void setSortOrder(byte so) {
	sortOrder = so;
} // end-method

// ==========================================================================

} // end-class

