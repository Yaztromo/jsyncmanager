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

/** The PADP_QueueOverrunException class.
  * This exeception is generated when the PADP packet incoming queue is overrun.
  * @author Brad BARCLAY &lt;bbarclay@acm.org&gt;
  * @author Lost modified by: $Author$ on $Date$.
  * @version $Revision$
  */

public class PADP_QueueOverrunException extends Exception {

/** Constructs a new PADP_QueueOverrunException object.
  */

public PADP_QueueOverrunException() {
}
/** Constructs a new PADP_QueueOverrunException object with the given message.
  * @param s a String containing the exeception message text.
  */

public PADP_QueueOverrunException(String s) {
	super(s);
}
}
