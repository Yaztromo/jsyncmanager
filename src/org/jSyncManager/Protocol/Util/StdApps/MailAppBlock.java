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

package jSyncManager.Protocol.Util.StdApps;

import jSyncManager.Protocol.Util.*;
import jSyncManager.Tools.UnsignedByte;

/**
 * INCOMPLETE.  NOT READY FOR USE.
  * @author Brad BARCLAY &lt;bbarclay@acm.org&gt;
  * @author Lost modified by: $Author$ on $Date$.
  * @version $Revision$
 */

public class MailAppBlock extends DLPBlock {

/**
 * MailAppBlock constructor comment.
 */

public MailAppBlock() {

}
/**
 * This method was created in VisualAge.
 * @param block com.ibm.jSyncManager.Protocol.Util.DLPBlock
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
