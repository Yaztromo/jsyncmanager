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
// $Id: DLPDatabaseListGroup.java,v 1.5 2003/05/08 04:34:21 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util;

import org.jSyncManager.API.Protocol.DLPFunctionCallException;
import org.jSyncManager.API.Tools.UnsignedByte;
import java.util.Enumeration;


// ==========================================================================

/** A class to store a group of database information objects.
  * This class holds information on a group of databases.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2003/05/08 04:34:21 $.
  * @version $Revision: 1.5 $
  */
public class DLPDatabaseListGroup implements Enumeration {
   /** A field to hold the last index represented by this Database List Group object.  */
	private char lastIndex=0;

   /** A field to store the flags associated with this object.
     * @see DLPDatabaseListGroup#MORE_DATABASES
     */
	private byte flags=0;

   /** A field to store the actual count of entries in this list group.                */
	private byte actualCount=0;

   /** A flag to denote that there are more database info to be retreived from the handheld.
     */
	public static final byte MORE_DATABASES = -128;

   /** The pointer to the next element of the enumeration.                             */
	private int nextPtr=0;

   /** An array to hold all of the Database Info objects.                              */
	private DLPDatabaseInfo dbInfo[]=null;

// ==========================================================================

/** Construct a new database list group object based on the byte array retreived from the handheld.
  * @param groupData the byte array containing the database data list retreived from the handheld.
  * @exception DLPFunctionCallException thrown if a parsing error occurs.
  */
public DLPDatabaseListGroup(byte groupData[]) throws DLPFunctionCallException {
	int i = 0;

	try {
		setLastIndex((char)(UnsignedByte.intValue(groupData[i++]) * 256 + UnsignedByte.intValue(groupData[i++])));
		setFlags(groupData[i++]);
		setActualCount(groupData[i++]);
  		dbInfo = new DLPDatabaseInfo[UnsignedByte.intValue(getActualCount())];

		for(int j = 0; j < dbInfo.length; j++) {
			int k, size, startIndex;
         byte nextDB[];

         size=UnsignedByte.intValue(groupData[i]);
			nextDB = new byte[size];
         startIndex=i;
			System.arraycopy(groupData, i, nextDB, 0, 44);
			i+=44;k=44;

			for(; groupData[i] != 0; nextDB[k++] = groupData[i++]);
         i=startIndex+size;
			dbInfo[j] = new DLPDatabaseInfo(nextDB);
		}
	} catch(Throwable throwable) {
		throw new DLPFunctionCallException("DLPDatabaseListGroup caught exception: " + throwable.toString(), DLPFunctionCallException.NO_DLP_ERROR);
	}
} // end-constructor


// ==========================================================================

/** Converts a list of database information to a Database List group object.
  * @param data a byte array of database list information.
  * @exception DLPFunctionCallException thrown if there are any array parsing errors.
  */
public static DLPDatabaseListGroup bytes2DBList(byte data[]) throws DLPFunctionCallException {
	return new DLPDatabaseListGroup(data);
} // end-method

// --------------------------------------------------------------------------

/** Tests to see if the specified flag is present in this object.
  * @param flag the flag to test.
  * @return <b>true</b> if the flog is enabled in this object, <b>false</b> otherwise.
  */
public boolean checkFlag(byte flag) {
	return (flags & flag) != 0;
} // end-method

// --------------------------------------------------------------------------

/** Returns the actual count of databases.
  * @return the actual count of databases.
  */
public byte getActualCount() {
	return actualCount;
} // end-method

// --------------------------------------------------------------------------

/** Retreives the specified element from the database info array.
  * @param i the index of the item to query.
  * @return the Database Info object from the requested index.
  */
public DLPDatabaseInfo getElement(int i) {
	return dbInfo[i];
} // end-method

// --------------------------------------------------------------------------

/** Retreives the flags associated with this object.
  * @return  the flags associated with this object.
  */
public byte getFlags() {
	return flags;
} // end-method

// --------------------------------------------------------------------------

/** Returns the last index number for the database info array.
  * @return the last index number for the database info array.
  */
public char getLastIndex() {
	return lastIndex;
} // end-method

// --------------------------------------------------------------------------

/** Tests to see if this enumeration has more elements.
  * @return <b>true</b> if there are more elements in this enumeration, <b>false</b> otherwise.
  */
public boolean hasMoreElements() {
	return flags == -128;
} // end-method

// --------------------------------------------------------------------------

/** Retreives the next element of this enumeration.
  * Returned objects are instances of the DLPDatabaseInfo class.
  * @see DLPDatabaseInfo
  * @return  the next element of this enumeration.
  */
public Object nextElement() {
	return dbInfo[nextPtr++];
} // end-method

// --------------------------------------------------------------------------

/** Sets the actual count of database info items.
  * @param count the actual count of database info items.
  */
private void setActualCount(byte count) {
	actualCount = count;
} // end-method

// --------------------------------------------------------------------------

/** Sets the flags for this object.
  * @param flags the flags for this object.
  */
private void setFlags(byte flags) {
	this.flags = flags;
} // end-method

// --------------------------------------------------------------------------

/** Sets the last index for the database info list.
  * @param last the last index for the database info list.
  */
private void setLastIndex(char last) {
	lastIndex = last;
} // end-method

// --------------------------------------------------------------------------

/** Converts this objects data to a human readable String.
  * @return  this objects data as a human readable String.
  */
public String toString() {
	StringBuffer stringbuffer = new StringBuffer();
	for(int i = 0; i < dbInfo.length; i++) stringbuffer.append(dbInfo[i].toString());
	return stringbuffer.toString();
} // end-method

// ==========================================================================

} // end-class

