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
// $Id: DLPAppPreference.java,v 3.0001 2003/10/29 19:39:16 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util;

import org.jSyncManager.API.Tools.UnsignedByte;
import org.jSyncManager.API.Protocol.DLPFunctionCallException;

// ==========================================================================

/** A class to hold a handheld application preference.
  * This class stores application preference data.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2003/10/29 19:39:16 $.
  * @version $Revision: 3.0001 $
  */
  
public class DLPAppPreference {
   /** The bytes representing this application preference.                 */
	private byte[] preference;

   /** The actual size of this application preference.                     */
	private char actualSize;

   /** The version of this application preference.                         */
	private char version;

	// Statics
   /** Used when specifying the number of bytes to return when requesting an app preference,
     * this value will return all the bytes in the application preference.
     */
	public final static char READ_ACTUAL_SIZE = 0xFFFF;

   /** A flag to request a backup preference.                              */
	public final static byte REQUEST_BACKUP_PREF = (byte)0x80;

// ==========================================================================

/** Create a new, empty application preference object.
  */
public DLPAppPreference() {
	super();
} // end-constructor

// --------------------------------------------------------------------------

/** Create an application preference object from the provided byte representation.
  * @param data the byte representation of an app preference, as read from the handheld.
  * @exception DLPFunctionCallException thrown in the event of any errors with the preference data.
  */

public DLPAppPreference(byte[] data) throws DLPFunctionCallException {
	int i=0, j=0;
	// The first two bytes are the version
	try {
		setVersion(UnsignedByte.unsignedBytes2Char(data[i++], data[i++]));
		setActualSize(UnsignedByte.unsignedBytes2Char(data[i++], data[i++]));
		preference=new byte[(int)UnsignedByte.unsignedBytes2Char(data[i++], data[i++])];
		System.arraycopy(data, i, preference, j, data.length-i);
	} catch (Throwable t) {
		throw new DLPFunctionCallException("*** Unable to parse Preference: "+t.toString(), DLPFunctionCallException.NO_DLP_ERROR);
	}
} // end-constructor

// ==========================================================================

/** Return the actual reported size of the app preference.
  * In order to satisfy packet byte alignment issues, the handheld may return
  * more bytes than are actually in the preference.  This value may thus be slightly
  * smaller than the number of bytes in the preference data.
  * @return the actual reported size of the app preference.
  */
public char getActualSize() {
	return actualSize;
} // end-method

// --------------------------------------------------------------------------

/** Get the application preference as a byte array.
  * @return the application preference as a byte array.
  */
public byte[] getPreference() {
	return preference;
} // end-method

// --------------------------------------------------------------------------

/** Get the version of the app preference.
  * @return the version of the app preference.
  */
public char getVersion() {
	return version;
} // end-method

// --------------------------------------------------------------------------

/** Set the actual size of the app preference.
  * @param newValue the actual size of the app preference.
  */
public void setActualSize(char newValue) {
	this.actualSize = newValue;
} // end-method

// --------------------------------------------------------------------------

/** Set the preference data.
  * @param newValue the new preference data.
  */
public void setPreference(byte[] newValue) {
	this.preference = newValue;
} // end-method

// --------------------------------------------------------------------------

/** Set the version for this application preference.
  * @param newValue the version for this application preference.
  */
public void setVersion(char newValue) {
	this.version = newValue;
} // end-method

// --------------------------------------------------------------------------

/** Convert the application preference to human-readable text.
  * @return this app preference as a String of human-readable text.
  */
public String toString() {
   StringBuffer sb=new StringBuffer();

   sb.append("Actual Size:    ");sb.append((int)actualSize);sb.append('\n');
   sb.append("Version:        ");sb.append((int)version);sb.append("\n\n");

   sb.append(UnsignedByte.toString(preference));

   return sb.toString();
} // end-method

// ==========================================================================

} // end-class

