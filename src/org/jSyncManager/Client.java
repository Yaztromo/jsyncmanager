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

package jSyncManager;

import jSyncManager.GUIParts.JSyncManagerFrame;

/**
 * An executable class for launching the jSyncManager end-user client.
 * @author Brad BARCLAY &lt;bbarclay@acm.org&gt;
 * @author Lost modified by: $Author$ on $Date$.
 * @version $Revision$
 */

public class Client {
	
/**
 * Starts the jSyncMananger end-user GUI client.
 * Application parameters accepted:  none.
 */

public static void main(java.lang.String[] args) {
	JSyncManagerFrame jsFrame=new JSyncManagerFrame();
}
}
