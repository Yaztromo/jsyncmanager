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

/** The DatabaseFormatException class.
  * This exeception is generated when there is a problem with 
  * the format of a database object.
  * @author Brad BARCLAY &lt;bbarclay@acm.org&gt;
  * @author Lost modified by: $Author$ on $Date$.
  * @version $Revision$
  */
  
public class DatabaseFormatException extends Exception {

/** Constructs a new DatabaseFormatException object.
  */

public DatabaseFormatException() {
}
/** Constructs a new DatabaseFormatException object with the given message.
  * @param s a String containing the exeception message text.
  */

public DatabaseFormatException(String s) {
	super(s);
}
}
