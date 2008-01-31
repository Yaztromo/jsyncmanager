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
// $Id: DateBookAppBlock.java,v 3.5 2004/10/29 15:54:42 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util.StdApps;

import org.jSyncManager.API.Protocol.Util.DLPBlock;
import org.jSyncManager.API.Protocol.Util.ParseException;

import org.jSyncManager.API.Tools.*;

// ==========================================================================

/** The application block parser for the DateBook application.
  * This class provides all of the parsing and access routines for the data
  * contained within the application block belonging to the DateBook handheld application.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2004/10/29 15:54:42 $.
  * @version $Revision: 3.5 $
  */

public class DateBookAppBlock extends AbstractAppBlock {
   /** The day that the user considers the start of the week.              */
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
 * @param block an application block from the Datebook database.
 */
public DateBookAppBlock(DLPBlock block) throws ParseException {
   super(block);
} // end-constructor

// ==========================================================================

/** Generate the raw data block from the existing fields.
 */
protected void generateData() {
	data = new byte[280];
	int l = 0;
	data[l++] = 0;
	data[l++] = 0;

	for(int i = 0; i < 16; i++) {
		byte temp[] = categories[i].getCategoryName().getBytes();
		int k = temp.length <= 16 ? temp.length : 16;
		for(int i1 = 0; i1 < k; i1++) data[l++] = temp[i1];

		if(temp.length < 16) {
			for(int j1 = 0; j1 < 16 - temp.length; j1++) data[l++] = 0;
		}
	}

	for(int j = 0; j < 16; j++) data[l++] = categories[j].getCategoryID();

	data[l++] = lastUniqueID;
	data[l++] = 0;
	data[l++] = 0;
	data[l++] = 0;
	data[l++] = startOfWeek;
   data[l++] = 0;
} // end-method

// --------------------------------------------------------------------------

/** Return the byte value for the start of the week.
 * @return the byte value for the start of the week.
 */

public byte getStartOfWeek() {
	return startOfWeek;
} // end-method

// --------------------------------------------------------------------------

/** Parse the data fields.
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
	counter += 3;
	startOfWeek = data[counter++];
} // end-method

// --------------------------------------------------------------------------

/** Set the value for the start of the week field.
 * @param newValue the value for the start of the week field.
 */

public void setStartOfWeek(byte newValue) {
	this.startOfWeek = newValue;
} // end-method

// --------------------------------------------------------------------------

/** Returns the name of the database on the Palm this app block processes.
  * @return the name of the database on the Palm this app block processes.
  */
public static String getDatabaseName() {
   return "DatebookDB";
} // end-static-method

// ==========================================================================

} // end-class

