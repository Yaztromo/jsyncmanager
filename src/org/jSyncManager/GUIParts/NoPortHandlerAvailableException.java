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

package jSyncManager.GUIParts;

/** An Exception thrown by ComSelectDialog when no serial transports can be found. 
  * @author Brad BARCLAY &lt;bbarclay@acm.org&gt;
  * @author Lost modified by: $Author$ on $Date$.
  * @version $Revision$
  */
	
public class NoPortHandlerAvailableException extends Exception {
/** NoPortHandlerAvailableException constructor. 
  */

public NoPortHandlerAvailableException() {
}
/** NoPortHandlerAvailableException constructor. 
  * @param s The message to store in this exception.
  */

public NoPortHandlerAvailableException(String s) {
	super(s);
}
}
