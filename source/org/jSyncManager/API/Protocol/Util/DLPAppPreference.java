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
// $Id: DLPAppPreference.java,v 1.5 2003/04/13 22:48:08 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util;

import org.jSyncManager.API.Tools.UnsignedByte;
import org.jSyncManager.API.Protocol.DLPFunctionCallException;

// ==========================================================================

/** DLPAppPreference class.
  * This class stores application preference data.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2003/04/13 22:48:08 $.
  * @version $Revision: 1.5 $
  */
  
public class DLPAppPreference {
	private byte[] preference;
	private char actualSize;
	private char version;

	// Statics
	public final static char READ_ACTUAL_SIZE = 0xFFFF;
	public final static byte REQUEST_BACKUP_PREF = (byte)0x80;

// ==========================================================================

/**
  * 
  */
public DLPAppPreference() {
	super();
} // end-constructor

// --------------------------------------------------------------------------

/**
  * 
  * @param data byte[]
  */

public DLPAppPreference(byte[] data) throws DLPFunctionCallException {
	int i=0, j=0;
	// The first two bytes are the version
	try {
		setVersion(UnsignedByte.unsignedBytes2Char(data[i++], data[i++]));
		setActualSize(UnsignedByte.unsignedBytes2Char(data[i++], data[i++]));
		preference=new byte[(int)UnsignedByte.unsignedBytes2Char(data[i++], data[i++])];
		//while (i<data.length) preference[j++]=data[i++];
		System.arraycopy(data, i, preference, j, data.length-i);
	} catch (Throwable t) {
		throw new DLPFunctionCallException("*** Unable to parse Preference: "+t.toString(), DLPFunctionCallException.NO_DLP_ERROR);
	}
} // end-constructor

// ==========================================================================

/**
  * 
  * @return char
  */
public char getActualSize() {
	return actualSize;
} // end-method

// --------------------------------------------------------------------------

/**
  * 
  * @return byte[]
  */
public byte[] getPreference() {
	return preference;
} // end-method

// --------------------------------------------------------------------------

/**
  * 
  * @return char
  */
public char getVersion() {
	return version;
} // end-method

// --------------------------------------------------------------------------

/**
  * 
  * @param newValue char
  */
public void setActualSize(char newValue) {
	this.actualSize = newValue;
} // end-method

// --------------------------------------------------------------------------

/**
  * 
  * @param newValue byte[]
  */
public void setPreference(byte[] newValue) {
	this.preference = newValue;
} // end-method

// --------------------------------------------------------------------------

/**
  * 
  * @param newValue char
  */
public void setVersion(char newValue) {
	this.version = newValue;
} // end-method

// --------------------------------------------------------------------------

/**
 * This method was created in VisualAge.
 * @return java.lang.String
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

