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

package jSyncManager.Protocol.Util;

import jSyncManager.Tools.UnsignedByte;
import jSyncManager.Protocol.DLPFunctionCallException;

/** DLPAppPreference class.
  * This class stores application preference data.
  * @author Brad BARCLAY &lt;bbarclay@acm.org&gt;
  * @author Lost modified by: $Author$ on $Date$.
  * @version $Revision$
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
