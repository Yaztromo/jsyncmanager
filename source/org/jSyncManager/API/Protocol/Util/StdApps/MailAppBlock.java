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
// $Id: MailAppBlock.java,v 1.6 2003/04/16 04:56:35 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util.StdApps;

import org.jSyncManager.API.Protocol.Util.*;
import org.jSyncManager.API.Tools.*;

// ==========================================================================

/** Application information block for the Palm Mail database.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2003/04/16 04:56:35 $.
  * @version $Revision: 1.6 $
  */

public class MailAppBlock extends DLPBlock {
	private CategoryInfo[] categories = new CategoryInfo[16];
   private byte lastUniqueID = (byte)0;
   private char dirtyAppInfo = 0;
   private byte sortOrder = 0;
   private long unsentMessage = 0L;
   private char signatureOffset = '\0';
   private int  numCategories = 0;

   public static final byte SORT_BY_DATE     = (byte)0;
   public static final byte SORT_BY_FROM     = (byte)1;
   public static final byte SORT_BY_SUBJECT  = (byte)2;
   public static final byte NO_UNSENT_MESSAGES = (byte)-1;

// ==========================================================================

/**
  * MailAppBlock default constructor.
  */

public MailAppBlock() {
   super();
} // end-constructor

// --------------------------------------------------------------------------

/** MailAppBlock constructor from a DLPBlock value.
  * @param block org.jSyncManager.API.Protocol.Util.DLPBlock
  */
public MailAppBlock(DLPBlock block) {
	this.data=block.getData();
	this.blockSize=block.getBlockSize();
	parseFields();
} // end-constructor

// ==========================================================================

/** Generate the raw data block from the existing fields.
 */
protected void generateData() {
	// Determine the size of the data array
	int size=0, i=0;

	// Add in the fixed fields
	size+=17;

	// Add in the variant fields
	size+=CategoryInfo.MAX_CATEGORIES*CategoryInfo.MAX_NAME_LENGTH;
	size+=CategoryInfo.MAX_CATEGORIES;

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
	data[i++]=lastUniqueID;

	// Next, add in the three reserved (null) bytes
	data[i++]=0;
	data[i++]=0;
	data[i++]=0;

   // Next, add the two bytes for the dirty app info
   data[i++]=(byte)((dirtyAppInfo & 0xFF00)>>8);
   data[i++]=(byte)(dirtyAppInfo & 0x00FF);

   //Next, add in the sort order byte
   data[i++]=sortOrder;

   // Next, add in the unsentMessage bytes
   data[i++]=(byte)((unsentMessage & 0x0000FF0000000000L) >> 40);
   data[i++]=(byte)((unsentMessage & 0x000000FF00000000L) >> 32);
   data[i++]=(byte)((unsentMessage & 0x00000000FF000000L) >> 24);
   data[i++]=(byte)((unsentMessage & 0x0000000000FF0000L) >> 16);
   data[i++]=(byte)((unsentMessage & 0x000000000000FF00L) >> 8);
   data[i++]=(byte)(unsentMessage & 0x00000000000000FFL);

   // Lastly, add in the signature offset
   data[i++]=(byte)((signatureOffset & 0xFF00)>>8);
   data[i++]=(byte)(signatureOffset & 0x00FF);

   // Done!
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

/** Parse the data fields.
 */
protected void parseFields() {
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

   // Read the dirtyAppInfo bytes
   dirtyAppInfo = UnsignedByte.unsignedBytes2Char(data[i++], data[i++]);

   // Read the sort order byte
   sortOrder=data[i++];

   // Read in the unsentMessage long
   unsentMessage=(long)UnsignedByte.unsignedBytes2Char(data[i++], data[i++])*0x0000010000000000L;
   unsentMessage+=UnsignedByte.unsignedBytes2Int(data[i++], data[i++], data[i++], data[i++]);

   // Lastly, read in the signatureOffset
   signatureOffset = UnsignedByte.unsignedBytes2Char(data[i++], data[i++]);

   // Done!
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

/** Set the sort order of this application block.
 * @param byte0 byte representation of the sort order.
 */
public void setSortOrder(byte b) {
   sortOrder=b;
} // end-method

// --------------------------------------------------------------------------
/** Get the last unique ID.
 * @return byte Last unique ID.
 */
public byte getLastUniqueID() {
   return lastUniqueID;
} // end-method

// --------------------------------------------------------------------------

/** Set the last unique ID value.
 * @param b byte value of last unique ID.
 */
public void setLastUniqueID(byte b) {
   lastUniqueID=b;
} // end-method

// --------------------------------------------------------------------------
/** Return an array of the category info blocks.
 * @return CategoryInfo[]
 */
public CategoryInfo[] getCategories() {
   return categories;
} // end-method

// --------------------------------------------------------------------------
/** Get the designator for Whether the app info has changed and needs to be refreshed.
 * @return char Dirty App info indicator.
 */
public char getDirtyAppInfo() {
   return dirtyAppInfo;
} // end-method

// --------------------------------------------------------------------------

/** Set the designator for Whether the app info has changed and needs to be refreshed.
 * @param char Dirty App info indicator.
 */
public void setDirtyAppInfo(char c) {
   dirtyAppInfo=c;
} // end-method

// --------------------------------------------------------------------------
/** Get the signature offset.
 * @return char Signature offset.
 */
public char getSignatureOffset() {
   return signatureOffset;
} // end-method

// --------------------------------------------------------------------------

/** Set the signature offset.
 * @param char Signature offset.
 */
public void setSignatureOffset(char c) {
   signatureOffset=c;
} // end-method

// --------------------------------------------------------------------------
/** Get the unsent message indicator value.
 * @return long Unsent message indicator value.
 */
public long getUnsentMessage() {
   return unsentMessage;
} // end-method

// --------------------------------------------------------------------------

/** Set the unsent message indicator value.
 * @param long Unsent message indicator value.
 */
public void setUnsentMessage(long l) {
   unsentMessage=l;
} // end-method

// ==========================================================================

} // end-class
