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

package jSyncManager.Protocol.Util.StdApps;

import jSyncManager.Protocol.Util.DLPBlock;
import jSyncManager.Tools.StringManipulator;

/**
  * @author Brad BARCLAY &lt;bbarclay@acm.org&gt;
  * @author Lost modified by: $Author$ on $Date$.
  * @version $Revision$
  */

public class DateBookAppBlock extends DLPBlock {
	private CategoryInfo categories[];
	private byte lastUniqueID;
	private int numCategories = 0;
	private byte startOfWeek;
/**
 * DateBookAppBlock constructor comment.
 */

public DateBookAppBlock() {
	super();
}
/**
 * This method was created in VisualAge.
 * @param block com.ibm.jSyncManager.Protocol.Util.DLPBlock
 */

public DateBookAppBlock(DLPBlock block) {
	this.data=block.getData();
	this.blockSize=block.getBlockSize();
	parseFields();
}
public int findCategoryInfo(int i) {
	for(int j = 0; j < 16; j++) {
		if(categories[j].getCategoryID() == i) {
			return j;
		}
	}
	return 0;
}
/**
 * This method was created in VisualAge.
 */

private void generateData() {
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
}
public CategoryInfo getCategoryInfo(int i) {
	try {
		return categories[i];
	} catch(Throwable ex) {
		return null;
	}
}
/**
 * This method was created in VisualAge.
 * @return byte[]
 */
public byte[] getData() {
	generateData();
	return data;
}
public byte getLastUniqueID() {
	return lastUniqueID;
}
/**
 * This method was created in VisualAge.
 * @return int
 */
public int getNumCategories() {
	return numCategories;
}
/**
 * This method was created in VisualAge.
 * @return byte
 */

public byte getStartOfWeek() {
	return startOfWeek;
}
/**
 * This method was created in VisualAge.
 */
private void parseFields() {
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
}
public void setCategoryInfo(CategoryInfo categoryinfo, int i) {
	categories[i] = categoryinfo;
}
/**
 * This method was created in VisualAge.
 * @param newValue int
 */
private void setNumCategories(int newValue) {
	this.numCategories = newValue;
}
/**
 * This method was created in VisualAge.
 * @param newValue byte
 */

public void setStartOfWeek(byte newValue) {
	this.startOfWeek = newValue;
}
}
