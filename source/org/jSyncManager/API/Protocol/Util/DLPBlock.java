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
// $Id: DLPBlock.java,v 1.1.1.1 2002/11/27 17:28:06 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util;

import org.jSyncManager.API.Protocol.DLPFunctionCallException;
import org.jSyncManager.API.Tools.UnsignedByte;
import java.io.Serializable;

/** DLPBlock class.
  * This class stores a data block.
  * @author Brad BARCLAY &lt;bbarclay@acm.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2002/11/27 17:28:06 $.
  * @version $Revision: 1.1.1.1 $
  */

public class DLPBlock implements Serializable {
	protected int blockSize;
	protected byte data[];
public DLPBlock() {
	blockSize = 0;
}
public DLPBlock(byte abyte0[]) throws DLPFunctionCallException {
	blockSize = 0;
	data = new byte[abyte0.length - 2];
	int i = 0;

	try {
		setBlockSize(UnsignedByte.unsignedBytes2Char(abyte0[i++], abyte0[i++]));
		//for(int j = 0; j < data.length; j++) data[j] = abyte0[i++];
		System.arraycopy(abyte0, i, data, 0, data.length);
	} catch(Throwable throwable) {
		throw new DLPFunctionCallException(throwable.toString(), DLPFunctionCallException.NO_DLP_ERROR);
	}
}
private void generateData() {
}
public int getBlockSize() {
	return blockSize;
}
public byte[] getData() {
	return data;
}
private void parseFields() {
}
private void setBlockSize(int i) {
	blockSize = i;
}
private void setData(byte data[]) {
	this.data = data;
}
}
