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
// $Id: ToDoListAppBlock.java,v 3.6 2004/10/29 15:54:42 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util.StdApps;

import org.jSyncManager.API.Protocol.Util.DLPBlock;
import org.jSyncManager.API.Protocol.Util.ParseException;
import org.jSyncManager.API.Tools.*;

// ==========================================================================

/** Application information block for the Palm ToDoList database.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2004/10/29 15:54:42 $.
  * @version $Revision: 3.6 $
  */
public class ToDoListAppBlock extends AbstractAppBlock {
	private int dirtyAppInfo;
	private byte sortOrder;

   /** A value denoting that we should sort the databases records by due date and then priority.
     */
	public static final byte SORT_BY_DUEDATE_THEN_PRIORITY = 0;

   /** A value denoting that we should sort the databases records by priority then due date.
     */
	public static final byte SORT_BY_PRIORITY_THEN_DUEDATE = 1;

   /** A value denoting that we should sort the databases records by category and then priority.
     */
	public static final byte SORT_BY_CATEGORY_THEN_PRIORITY = 2;

   /** A value denoting that we should sort the databases records by category and then due date.
     */
	public static final byte SORT_BY_CATEGORY_THEN_DUEDATE = 3;

// ==========================================================================

/** ExpenseAppBlock default constructor.
 */
public ToDoListAppBlock() {
	super();
} // end-constructor

// --------------------------------------------------------------------------

/** Construct a new ToDoList app block object using the data from the specified DLPBlork object.
  * @param block a DLPBlock object containing an app block from the ToDo List database.
  */
public ToDoListAppBlock(DLPBlock block) throws ParseException {
   super(block);
} // end-constructor

// ==========================================================================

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

   l = UnsignedByte.copyIntToByteArray(dirtyAppInfo, data, l);
	data[l++] = sortOrder;
} // end-method

// --------------------------------------------------------------------------

/** Get the designator for Whether the app info has changed and needs to be refreshed.
  * @return the Dirty App info indicator.
  */
public int getDirtyAppInfo() {
	return dirtyAppInfo;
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
	dirtyAppInfo = (int)UnsignedByte.unsignedBytes2Char(data[counter++], data[counter++]);
	sortOrder = data[counter++];
} // end-method

// --------------------------------------------------------------------------

/** Set the designator for whether the app info has changed and needs to be refreshed.
  * @param i the new value for the dirtyAppInfo field.
  */
public void setDirtyAppInfo(int i) {
	dirtyAppInfo = i;
} // end-method

// --------------------------------------------------------------------------

/** Returns the name of the database on the Palm this app block processes.
  * @return the name of the database on the Palm this app block processes.
  */
public static String getDatabaseName() {
   return "ToDoDB";
} // end-static-method

// ==========================================================================

} // end-class

