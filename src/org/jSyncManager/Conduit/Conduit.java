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

package jSyncManager.Conduit;

import jSyncManager.ConduitHandler;
import java.io.Serializable;
import jSyncManager.Protocol.NotConnectedException;

/** The abstract class representing a jConduit. All jConduits are derived from this class. 
  * @author Brad BARCLAY &lt;bbarclay@acm.org&gt;
  * @author Lost modified by: $Author$ on $Date$.
  * @version $Revision$
  */

public abstract class Conduit implements Serializable {

/** The constructor used to initialize new jConduits.
  */

public Conduit() {
}
/** Activates this jConduits menu, if one exists.
  */

public void activateMenu() {
}
/** Returns the name of this jConduit for display.
  * @return the name of this jConduit.
  */

public abstract String getConduitName();
/** Gets the text string to be used in the menu item.
  * This method should return null if a given jConduit does not
  * implement a menu item.
  * @return the name for the menu item label.
  */

public String getMenuName() {
	return null;
}
/**
 * Insert the method's description here.
 * Creation date: (02-09-23 18:45:39)
 * @return byte
 */
public byte getPriority() {
	return (byte) 0;
}
/** Used to query wether a given jConduit has a menu item.
  * Note that by default, this method always returns <B>false</B> unless overridden.
  * @return <B>true</B> if this jConduit requires a menu item, <B>false</B> otherwise.
  */  

public boolean hasMenuItem() {
	return false;
}
/** This method is called when this jConduit is given the opportunity to synchronize.
  * @param conduitHndlr he handle to the active ConduitHandler to use for synchronization.
  * @exception NotConnectedException thrown if the connection to the Palm is lost.
  */

public abstract void startSync(ConduitHandler conduitHndlr) throws NotConnectedException;
/** Returns the name of this jConduit.
  * @param the name of this jConduit.
  * @see getConduitName()
  */

public String toString() {
	return getConduitName();
}
}
