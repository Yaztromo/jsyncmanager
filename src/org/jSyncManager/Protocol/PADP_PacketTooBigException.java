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

/** The PADP_PacketTooBigException class.
  * This exeception is generated when a received PADP packet is too big
  * to be transmitted.
  * @author Brad BARCLAY &lt;bbarclay@acm.org&gt;
  * @author Lost modified by: $Author$ on $Date$.
  * @version $Revision$
  */

public class PADP_PacketTooBigException extends Exception {

/** Constructs a new PADP_PacketTooBigException object.
  */

public PADP_PacketTooBigException() {
}
/** Constructs a new PADP_PacketTooBigException object with the given message.
  * @param s a String containing the exeception message text.
  */

public PADP_PacketTooBigException(String s) {
	super(s);
}
}
