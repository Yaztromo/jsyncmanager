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
// $Id: MemoAppBlock.java,v 3.4 2004/10/12 17:35:39 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util.StdApps;

import org.jSyncManager.API.Protocol.Util.DLPBlock;
import org.jSyncManager.API.Protocol.Util.ParseException;
import org.jSyncManager.API.Tools.*;

// ==========================================================================

/** This class parses and generates the application block information 
  * for the MemoPad application.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2004/10/12 17:35:39 $.
  * @version $Revision: 3.4 $
  */

public class MemoAppBlock extends AbstractAppBlock {
   /** A constant denoting that the records should be unsorted.               */
	public static final byte UNSORTED = 0;

   /** A constant denoting that the records should be alphabetical.           */
	public static final byte ALPHA_ORDER = 1;

   /** The sort order to apply to this database.                              
     * @see MemoAppBlock#UNSORTED
     * @see MemoAppBlock#ALPHA_ORDER
     */
	private byte sortOrder;

// ==========================================================================

/** Constructs an empty Memo application block.
  */
public MemoAppBlock() {
	super();
} // end-constructor

// --------------------------------------------------------------------------

/** Constructs an application block based on the block information passed.
  * @param block the DLPBlock containing the MemoPad application block to parse.
  */
public MemoAppBlock(DLPBlock block) throws ParseException {
   super(block);
} // end-constructor

// ==========================================================================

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

/** Parses the data array into a set of class fields.
  * @throws ParseException if the data cannot be parsed correctly.
  */
protected void parseFields() throws ParseException {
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

/** Returns the name of the database on the Palm this app block processes.
  * @return the name of the database on the Palm this app block processes.
  */
public static String getDatabaseName() {
   return "MemoDB";
} // end-static-method

// ==========================================================================

} // end-class

