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
// $Id: AddressAppBlock.java,v 1.6 2003/04/23 00:22:51 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util.StdApps;

import org.jSyncManager.API.Protocol.Util.*;
import org.jSyncManager.API.Tools.*;

// ==========================================================================

/** AddAppBlock record abstraction/parser class.
  * This class reprenests a Palm Address Application database record.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2003/04/23 00:22:51 $.
  * @version $Revision: 1.6 $
  */

public class AddressAppBlock extends DLPBlock {
	// Country codes
	public static final byte AUSTRALIA		= (byte)0;
	public static final byte AUSTRIA		= (byte)1;
	public static final byte BELGIUM		= (byte)2;	
	public static final byte BRAZIL			= (byte)3;
	public static final byte CANADA			= (byte)4; 
	public static final byte DENMARK		= (byte)5;
	public static final byte FINLAND		= (byte)6;
	public static final byte FRANCE			= (byte)7;
	public static final byte GERMANY		= (byte)8;
	public static final byte HONGKONG		= (byte)9;
	public static final byte ICELAND		= (byte)10;
	public static final byte IRELAND		= (byte)11;
	public static final byte ITALY			= (byte)12;
	public static final byte JAPAN			= (byte)13;
	public static final byte LUXEMBOURG		= (byte)14;
	public static final byte MEXICO			= (byte)15;
	public static final byte NETHERLANDS	= (byte)16;
	public static final byte NEWZEALAND		= (byte)17;
	public static final byte NORWAY			= (byte)18;
	public static final byte SPAIN			= (byte)19;
	public static final byte SWEDEN			= (byte)20;
	public static final byte SWITZERLAND	= (byte)21;
	public static final byte UNITEDKINGDOM	= (byte)22;
	public static final byte UNITEDSTATES	= (byte)23;

	// Flags for category testing go here
	public static final char CATEGORY1		= 0x00001;
	public static final char CATEGORY2		= 0x00002;
	public static final char CATEGORY3		= 0x00004;
	public static final char CATEGORY4		= 0x00008;
	public static final char CATEGORY5		= 0x00010;
	public static final char CATEGORY6		= 0x00020;
	public static final char CATEGORY7		= 0x00040;
	public static final char CATEGORY8		= 0x00080;
	public static final char CATEGORY9		= 0x00100;
	public static final char CATEGORY10		= 0x00200;
	public static final char CATEGORY11		= 0x00400;
	public static final char CATEGORY12		= 0x00800;
	public static final char CATEGORY13		= 0x01000;
	public static final char CATEGORY14		= 0x02000;
	public static final char CATEGORY15		= 0x04000;
	public static final char CATEGORY16		= 0x08000;

	public static final int NUM_FIELD_LABELS= 22;

	private CategoryInfo[] categories = new CategoryInfo[16];
	private int modifiedFieldLabelBitmap = 0;
	private java.lang.String[] fieldLabels = new String[NUM_FIELD_LABELS];
	private byte countryCode = 0;
	private boolean viewByCompany = false;
	private byte lastUniqueID = 0;
	private int numCategories = 0;

// ==========================================================================

/**
 * AddressAppBlock default constructor.
 */

public AddressAppBlock() {
	super();
} // end-constructor

// --------------------------------------------------------------------------

/** AddressAppBlock constructor from DLPBlock.
 * This constructor will parse the DLPBlock data.
 * @param block org.jSyncManager.API.Protocol.Util.DLPBlock
 */
public AddressAppBlock(DLPBlock block) {
	this.data=block.getData();
	this.blockSize=block.getBlockSize();
	parseFields();
} // end-constructor

// ==========================================================================

/** Converts a bitmap int value to an offset int value.
 * @param value int
 * @return int
 */
private int convertBitmapToOffset(int value) {
	return (int)(Math.log((double)value)/Math.log(2.0d));
} // end-method

// --------------------------------------------------------------------------

/** Generate the data block from the existing data.
 */
protected void generateData() 	{
	// Determine the size of the data array
	int size=0, i=0;

	// Add in the fixed fields
	size+=14;

	// Add in the variant fields
	size+=CategoryInfo.MAX_CATEGORIES*CategoryInfo.MAX_NAME_LENGTH;
	size+=CategoryInfo.MAX_CATEGORIES;
	size+=NUM_FIELD_LABELS*CategoryInfo.MAX_NAME_LENGTH;

	data=new byte[size];

	// First, add in the renamed categories char
	// These should be null, as the host should already know about
	// the change
	data[i++]=0;
	data[i++]=0;

	// Next, add in the category names
	for(int j=0;j<CategoryInfo.MAX_CATEGORIES;j++) {
		byte[] temp=categories[j].getCategoryName().getBytes();
		for(int k=0;k<temp.length;k++) {
			data[i++]=temp[k];
		}
		for(int k=0;k<CategoryInfo.MAX_NAME_LENGTH-temp.length;k++) {
			data[i++]=0;
		}
	}

	// Next, add in the category IDs
	for(int j=0;j<CategoryInfo.MAX_CATEGORIES;j++) {
		data[i++]=categories[j].getCategoryID();
	}

	// Next, add in the last category ID value
	data[i++]=getLastUniqueID();

	// Next, add in the three reserved (null) bytes
	data[i++]=0;
	data[i++]=0;
	data[i++]=0;

	
	// Next add in the dirty field label bitmap (set this to null)
	data[i++]=0;
	data[i++]=0;
	data[i++]=0;
	data[i++]=0;

	// Next, add in the Field names:
	for(int j=0;j<NUM_FIELD_LABELS;j++) {
		byte[] temp=getFieldLabel(j).getBytes();
		for(int k=0;k<temp.length;k++) {
			data[i++]=temp[k];
		}
		for(int k=0;k<CategoryInfo.MAX_NAME_LENGTH-temp.length;k++) {
			data[i++]=0;
		}
	}

	// Next, add in the country type byte
	data[i++]=getCountryCode();

	// Next, add in the view type
	if(getViewByCompany()) {
		data[i++]=(byte)1;
	} else {
		data[i++]=(byte)0;
	}

	// Finally, add in the two reserved end bytes
	data[i++]=0;
	data[i++]=0;

	// Done!	
} // end-method

// --------------------------------------------------------------------------

/** Return the CategoryInof block from the existing data.
 * @param i int
 * @return jSyncManager.Protocol.Util.StdApps.CategoryInfo
 */
public CategoryInfo getCategoryInfo(int i) {
	return categories[i%16];
} // end-method

// --------------------------------------------------------------------------

/** Return the country code from the existing data.
 * @return byte
 */
public byte getCountryCode() {
	return countryCode;
} // end-method

// --------------------------------------------------------------------------

/** Return the data block as byte array.
 * @return byte[]
 */
public byte[] getData() {
	generateData();
	return data;
} // end-method

// --------------------------------------------------------------------------

/** Return the Field Labels as a String variable.
 * @param i int
 * @return java.lang.String
 */
public String getFieldLabel(int i) {
	return fieldLabels[i%NUM_FIELD_LABELS];
} // end-method

// --------------------------------------------------------------------------

/** Return the Fields Label by the offset value, derived from the bitmap.
 * @return java.lang.String
 * @param i int
 */
public String getFieldLabelByBitmap(int i) {
	return fieldLabels[convertBitmapToOffset(i)%NUM_FIELD_LABELS];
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

/** Return a boolean value denoting whether to view by company.
 * @return boolean
 */
public boolean getViewByCompany() {
	return viewByCompany;
} // end-method

// --------------------------------------------------------------------------

/** Return a boolean value denoting whether a field is modified by given category.
 * @param category int
 * @return boolean
 */
public boolean isFieldModified(int category) {
	return (modifiedFieldLabelBitmap&category)>0;
} // end-method

// --------------------------------------------------------------------------

/** Parse the byte array data block to the AddressAppBlock data fields. 
 */
protected void parseFields() 	{
	// Convert from a byte array to an AddressAppBlock object.
	char renamedCatsBitmap;
	String[] catNames=new String[CategoryInfo.MAX_CATEGORIES];
	byte[] catIDs=new byte[CategoryInfo.MAX_CATEGORIES];
	int i=0;

	// Start by reading the renamed category bitmap
	renamedCatsBitmap=UnsignedByte.unsignedBytes2Char(data[i++], data[i++]);

	// Next read the category names
	for (int j=0;j<CategoryInfo.MAX_CATEGORIES;j++) {
		byte[] tempName=new byte[CategoryInfo.MAX_NAME_LENGTH];
		for (int k=0;k<CategoryInfo.MAX_NAME_LENGTH;k++) {
			tempName[k]=data[i++];
		}
		catNames[j]=StringManipulator.strip(new String(tempName));
		if (catNames[j].length()>0) numCategories++;
	}

	// Next read the category ID bitmap
	for(int j=0;j<CategoryInfo.MAX_CATEGORIES;j++) {
		catIDs[j]=data[i++];
	}

	lastUniqueID=data[i++];

	// All of the category info has now been read.  Build a CategoryInfo array
	
	for(int j=0;j<CategoryInfo.MAX_CATEGORIES;j++) {
		categories[j]=new CategoryInfo();
		categories[j].setCategoryID(catIDs[j]);
		categories[j].setCategoryName(catNames[j]);
		categories[j].setModifiedFlag((renamedCatsBitmap&(char)Math.pow(2, j))>0);
	}

	i+=3;						// Skip 3 reserved bytes

	// Next, parse the modified fields bitmap
	modifiedFieldLabelBitmap=UnsignedByte.unsignedBytes2Int(data[i++], data[i++], data[i++], data[i++]);

	// Next, grab the field labels
	for (int j=0;j<NUM_FIELD_LABELS;j++) {
		byte[] tempName=new byte[CategoryInfo.MAX_NAME_LENGTH];
		for (int k=0;k<CategoryInfo.MAX_NAME_LENGTH;k++) {
			tempName[k]=data[i++];
		}
		fieldLabels[j]=StringManipulator.strip(new String(tempName));
	}

	// Next, read and store the country type
	countryCode=data[i++];

	// Finally, set the View By Company Flag
	if (data[i++]!=(byte)0) viewByCompany=true;
} // end-method

// --------------------------------------------------------------------------

/** Set the category info block, given the bitmap to the category.
 * @param info jSyncManager.Protocol.Util.StdApps.CategoryInfo
 * @param i int
 */
public void setCategoryInfo(CategoryInfo info, int i) {
	categories[i%16]=info;
} // end-method

// --------------------------------------------------------------------------

/** Set the country code.
 * @param newValue byte
 */
public void setCountryCode(byte newValue) {
	this.countryCode = newValue;
} // end-method

// --------------------------------------------------------------------------

/** Set the Field Label by index.
 * @param label java.lang.String
 * @param i int
 */
public void setFieldLabel(String label, int i) {
	fieldLabels[(i+1)%NUM_FIELD_LABELS]=label;
} // end-method

// --------------------------------------------------------------------------

/** Set the last unique ID value.
 * @param newValue byte
 */
public void setLastUniqueID(byte newValue) {
	this.lastUniqueID = newValue;
} // end-method

// --------------------------------------------------------------------------

/** Set the number of categories.
 * @param newValue int
 */
private void setNumCategories(int newValue) {
	this.numCategories = newValue;
} // end-method

// --------------------------------------------------------------------------

/** Set whether to view by company.
 * @param newValue boolean
 */
public void setViewByCompany(boolean newValue) {
	this.viewByCompany = newValue;
} // end-method

// ==========================================================================

} // end-class

