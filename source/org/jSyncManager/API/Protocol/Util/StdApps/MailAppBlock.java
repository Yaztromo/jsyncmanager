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
// $Id: MailAppBlock.java,v 1.1.1.1 2002/11/27 17:28:17 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util.StdApps;

import org.jSyncManager.API.Protocol.Util.*;
import org.jSyncManager.API.Tools.UnsignedByte;

/**
 * INCOMPLETE.  NOT READY FOR USE.
  * @author Brad BARCLAY &lt;bbarclay@acm.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2002/11/27 17:28:17 $.
  * @version $Revision: 1.1.1.1 $
 */

public class MailAppBlock extends DLPBlock {

/**
 * MailAppBlock constructor comment.
 */

public MailAppBlock() {

}
/**
 * This method was created in VisualAge.
 * @param block org.jSyncManager.API.Protocol.Util.DLPBlock
 */
public MailAppBlock(DLPBlock block) {
	this.data=block.getData();
	this.blockSize=block.getBlockSize();
	parseFields();
}
/**
 * This method was created in VisualAge.
 */
private void generateData() {
}
/**
 * This method was created in VisualAge.
 * @return byte[]
 */
public byte[] getData() {
	generateData();
	return data;
}
/**
 * This method was created in VisualAge.
 */
private void parseFields() {
}
}
