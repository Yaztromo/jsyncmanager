// --------------------------------------------------------------------------
// The jSyncManager Project -- Source File.
// Copyright (c) 1998 - 2002 Brad BARCLAY <bbarclay@acm.org>
// --------------------------------------------------------------------------
// OSI Certified Open Source Software
// --------------------------------------------------------------------------
//
// This program is free software; you can redistribute it and/or modify it 
// under the terms of the GNU General Public License as published by the Free 
// Software Foundation; either version 2 of the License, or (at your option) 
// any later version.
//
// This program is distributed in the hope that it will be useful, but WITHOUT
// ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or 
// FITNESS FOR A PARTICULAR PURPOSE. See the GNU General Public License for 
// more details.
//
// You should have received a copy of the GNU General Public License along 
// with this program; if not, write to the Free Software Foundation, Inc., 
// 59 Temple Place, Suite 330, Boston, MA 02111-1307 USA
//
// --------------------------------------------------------------------------
// $Id: DLPAppPreference.java,v 1.1.1.1 2002/11/27 17:28:05 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util;

import org.jSyncManager.API.Tools.UnsignedByte;
import org.jSyncManager.API.Protocol.DLPFunctionCallException;

/** DLPAppPreference class.
  * This class stores application preference data.
  * @author Brad BARCLAY &lt;bbarclay@acm.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2002/11/27 17:28:05 $.
  * @version $Revision: 1.1.1.1 $
  */
  
public class DLPAppPreference {
	private byte[] preference;
	private char actualSize;
	private char version;

	// Statics
	public final static char READ_ACTUAL_SIZE = 0xFFFF;
	public final static byte REQUEST_BACKUP_PREF = (byte)0x80;
/**
 * This method was created in VisualAge.
 */
public DLPAppPreference() {
	super();
}
/**
 * This method was created in VisualAge.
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
}
/**
 * This method was created in VisualAge.
 * @return char
 */
public char getActualSize() {
	return actualSize;
}
/**
 * This method was created in VisualAge.
 * @return byte[]
 */
public byte[] getPreference() {
	return preference;
}
/**
 * This method was created in VisualAge.
 * @return char
 */
public char getVersion() {
	return version;
}
/**
 * This method was created in VisualAge.
 * @param newValue char
 */
public void setActualSize(char newValue) {
	this.actualSize = newValue;
}
/**
 * This method was created in VisualAge.
 * @param newValue byte[]
 */
public void setPreference(byte[] newValue) {
	this.preference = newValue;
}
/**
 * This method was created in VisualAge.
 * @param newValue char
 */
public void setVersion(char newValue) {
	this.version = newValue;
}
}
