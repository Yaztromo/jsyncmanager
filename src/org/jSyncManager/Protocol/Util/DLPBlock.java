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

import jSyncManager.Protocol.DLPFunctionCallException;
import jSyncManager.Tools.UnsignedByte;
import java.io.Serializable;

/** DLPBlock class.
  * This class stores a data block.
  * @author Brad BARCLAY &lt;bbarclay@acm.org&gt;
  * @author Lost modified by: $Author$ on $Date$.
  * @version $Revision$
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
