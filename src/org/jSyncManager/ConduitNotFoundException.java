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

/** The ConduitNotFoundException.
 * This exception is generated when the user specifies the installation
 * of a jConduit which cannot be found.
 * @author Brad BARCLAY &lt;bbarclay@acm.org&gt;
 * @author Lost modified by: $Author$ on $Date$.
 * @version $Revision$
 */
  
public class ConduitNotFoundException extends Exception {
/** Constructs a new ConduitNotFoundException object.
  */

public ConduitNotFoundException() {
}
/** Constructs a new ConduitNotFoundException object, using the
  * specified message text.
  * @param s a text message to accompiany this exception.
  */

public ConduitNotFoundException(String s) {
	super(s);
}
}
