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
// $Id: DLPResource.java,v 1.3 2003/01/17 10:12:08 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util;

import org.jSyncManager.API.Protocol.DLPFunctionCallException;
import org.jSyncManager.API.Tools.UnsignedByte;
import java.io.Serializable;

// ==========================================================================

/** DLPResource class.
  * This class holds a single data resource.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2003/01/17 10:12:08 $.
  * @version $Revision: 1.3 $
  */
  
public class DLPResource implements Serializable {
	private int resourceType;
	private char resourceID;
	private char index;
	private char resourceSize;
	private byte data[];
	public static final byte DELETE_ALL = -128;

// ==========================================================================

DLPResource() {
	resourceType = 0;
	resourceID = 0;
	index = 0;
	resourceSize = 0;
} // end-constructor

// --------------------------------------------------------------------------

public DLPResource(byte abyte0[]) throws DLPFunctionCallException	{
	resourceType = 0;
	resourceID = 0;
	index = 0;
	resourceSize = 0;
	int i = 0;

	try {
		setResourceType(UnsignedByte.unsignedBytes2Int(abyte0[i++], abyte0[i++], abyte0[i++], abyte0[i++]));
		setResourceID(UnsignedByte.unsignedBytes2Char(abyte0[i++], abyte0[i++]));
		setIndex(UnsignedByte.unsignedBytes2Char(abyte0[i++], abyte0[i++]));
		setResourceSize(UnsignedByte.unsignedBytes2Char(abyte0[i++], abyte0[i++]));
		data = new byte[getResourceSize()];
		//for(int j = 0; j < data.length; j++) data[j] = abyte0[i++];
		System.arraycopy(abyte0, i, data, 0, data.length);
	} catch(Throwable throwable) {
		throw new DLPFunctionCallException(throwable.toString(), DLPFunctionCallException.NO_DLP_ERROR);
	}
} // end-constructor

// ==========================================================================

public byte[] getData() {
	return data;
} // end-method

// --------------------------------------------------------------------------

public char getIndex() {
	return index;
} // end-method

// --------------------------------------------------------------------------

public char getResourceID() {
	return resourceID;
} // end-method

// --------------------------------------------------------------------------

public char getResourceSize() {
	return resourceSize;
} // end-method

// --------------------------------------------------------------------------

public int getResourceType() {
	return resourceType;
} // end-method

// --------------------------------------------------------------------------

public String getResourceTypeString() {
	byte abyte0[] = new byte[4];
	int i = 0;
	for(int j = 0x1000000; j > 0; j /= 256) abyte0[i++] = (byte)((resourceType & j * 255) / j);
	return new String(abyte0);
} // end-method

// --------------------------------------------------------------------------

void setData(byte abyte0[]) {
	data = abyte0;
} // end-method

// --------------------------------------------------------------------------

void setIndex(char c) {
	index = c;
} // end-method

// --------------------------------------------------------------------------

void setResourceID(char c) {
	resourceID = c;
} // end-method

// --------------------------------------------------------------------------

void setResourceSize(char c) {
	resourceSize = c;
} // end-method

// --------------------------------------------------------------------------

void setResourceType(int i) {
	resourceType = i;
} // end-method

// ==========================================================================

} // end-class
