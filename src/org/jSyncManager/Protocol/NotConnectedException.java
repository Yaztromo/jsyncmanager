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

package jSyncManager.Protocol;

/** The NotConnectedException class.
  * This exeception is generated when the connection to the Palm is lost
  * due to unforseen circumstances.
  * @author Brad BARCLAY &lt;bbarclay@acm.org&gt;
  * @author Lost modified by: $Author$ on $Date$.
  * @version $Revision$
  */

public class NotConnectedException extends Exception {

/** Constructs a new NotConnectedException object.
  */

public NotConnectedException() {
}
/** Constructs a new NotConnectedException object with the given message.
  * @param s a String containing the exeception message text.
  */

public NotConnectedException(String s) {
	super(s);
}
}
