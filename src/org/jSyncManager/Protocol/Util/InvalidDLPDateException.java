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

/** The InvalidDLPDateException class.
  * This exeception is generated when a specified DLP date value is invalid.
  * @author Brad BARCLAY &lt;bbarclay@acm.org&gt;
  * @author Lost modified by: $Author$ on $Date$.
  * @version $Revision$
  */
  
public class InvalidDLPDateException extends Exception {

/** Constructs a new InvalidDLPDateException object.
  */

public InvalidDLPDateException() {
}
/** Constructs a new InvalidDLPDateException object with the given message.
  * @param s a String containing the exeception message text.
  */

public InvalidDLPDateException(String s) {
	super(s);
}
}
