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

/** The DatabaseNotFoundException.
 * This exception is generated when a jConduit tries to access a database which does not exist.
 * @author Brad BARCLAY &lt;bbarclay@acm.org&gt;
 * @author Lost modified by: $Author$ on $Date$.
 * @version $Revision$
 */

public class DatabaseNotFoundException extends Exception {
/** Constructs a new DatabaseNotFoundException object.
  */

public DatabaseNotFoundException() {
}
/** Constructs a new DatabaseNotFoundException object, using the
  * specified message text.
  * @param s a text message to accompiany this exception.
  */
  
public DatabaseNotFoundException(String s) {
	super(s);
}
}
