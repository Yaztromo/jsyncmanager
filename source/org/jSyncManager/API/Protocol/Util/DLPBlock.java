// --------------------------------------------------------------------------
// The jSyncManager Project -- Source File.
// Copyright (c) 1998 - 2002 Brad BARCLAY <bbarclay@jsyncmanager.org>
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
// $Id: DLPBlock.java,v 1.3 2003/01/17 10:12:08 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util;

import org.jSyncManager.API.Protocol.DLPFunctionCallException;
import org.jSyncManager.API.Tools.UnsignedByte;
import java.io.Serializable;

// ==========================================================================

/** DLPBlock class.
  * This class stores a data block.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2003/01/17 10:12:08 $.
  * @version $Revision: 1.3 $
  */

public class DLPBlock implements Serializable {
	protected int blockSize;
	protected byte data[];

// ==========================================================================

public DLPBlock() {
	blockSize = 0;
} // end-constructor

// --------------------------------------------------------------------------

public DLPBlock(byte inputData[]) throws DLPFunctionCallException {
	blockSize = 0;
	data = new byte[inputData.length - 2];
	int i = 0;

	try {
		setBlockSize(UnsignedByte.unsignedBytes2Char(inputData[i++], inputData[i++]));
		System.arraycopy(inputData, i, data, 0, data.length);
	} catch(Throwable throwable) {
		throw new DLPFunctionCallException(throwable.toString(), DLPFunctionCallException.NO_DLP_ERROR);
	}
} // end-constructor

// ==========================================================================

private void generateData() {
} // end-method

// --------------------------------------------------------------------------

public int getBlockSize() {
	return blockSize;
} // end-method

// --------------------------------------------------------------------------

public byte[] getData() {
	return data;
} // end-method

// --------------------------------------------------------------------------

private void parseFields() {
} // end-method

// --------------------------------------------------------------------------

private void setBlockSize(int i) {
	blockSize = i;
} // end-method

// --------------------------------------------------------------------------

private void setData(byte data[]) {
	this.data = data;
} // end-method

// --------------------------------------------------------------------------

/**
 * This method was created in VisualAge.
 * @return java.lang.String
 */
public String toString() {
   StringBuffer sb=new StringBuffer();

   sb.append("Block Size:     ");sb.append(blockSize);sb.append("\n\n");
   sb.append(UnsignedByte.toString(data));

   return sb.toString();
} // end-method

// ==========================================================================

} // end-class

