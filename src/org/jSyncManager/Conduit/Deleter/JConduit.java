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

package jSyncManager.Conduit.Deleter;

import jSyncManager.GUIParts.DeleterFrame;
import jSyncManager.GUIParts.DeleterSelectionFrame;
import jSyncManager.Protocol.Util.DLPDatabaseInfo;
import jSyncManager.ConduitHandler;
import jSyncManager.ConduitHandlerException;
import java.awt.Component;
import java.util.Vector;
import jSyncManager.Protocol.NotConnectedException;
import jSyncManager.Conduit.Conduit;

/** The Deleter jConduit.  This jConduit allows the user to delete 
  * selected databases.  It is particularily useful in deleting the
  * data databases for ROM based application, which are otherwise
  * non-deletable.
  * @author Brad BARCLAY &lt;bbarclay@acm.org&gt;
  * @author Lost modified by: $Author$ on $Date$.
  * @version $Revision$
  */

public class JConduit extends Conduit {
	private transient boolean useNextSync;
	private transient String dbList[];

public JConduit() {
	useNextSync = false;
	dbList = null;
}

/** Activates this jConduits menu.
  */

public void activateMenu() {
	DeleterFrame deleterframe = new DeleterFrame();
	deleterframe.setDeleter(this);
	deleterframe.setActiveState(useNextSync);
	deleterframe.setVisible(true);
}
/** Returns the name of this jConduit for display.
  * @return the name of this jConduit (Delete Conduit).
  */
  
public String getConduitName() {
	return "Delete Conduit";
}
/** Gets the text string to be used in the menu item.
  * @return the name for the menu item label (Delete Databases...).
  */

public String getMenuName() {
	return "Delete Databases...";
}
/**
 * Insert the method's description here.
 * Creation date: (02-09-23 18:46:12)
 * @return byte
 */
public byte getPriority() {
	return (byte)-126;
}
/** Used to query wether this jConduit has a menu item.
  * @return <B>true</B> - this jConduit does require a menu item.
  */  

public boolean hasMenuItem() {
	return true;
}
public void setDbList(String as[]) {
	dbList = as;
}
public void setState(boolean flag) {
	useNextSync = flag;
}
/** This method is called when this jConduit is given the opportunity to synchronize.
  * @param conduithandler he handle to the active ConduitHandler to use for synchronization.
  * @exception NotConnectedException thrown if the connection to the Palm is lost.
  */

public void startSync(ConduitHandler conduithandler) throws NotConnectedException {
	// This jConduit does nothing if this is a modem sync - log it and exit.
	if (conduithandler.isModemSync()) {
		conduithandler.postToLog("Deleter> The Deleter jConduit cannot function during a Modem Sync.  Bypassing...");
		useNextSync=false;
		return;
	}
	
	DeleterSelectionFrame deleterselectionframe = null;
	if(!useNextSync) return;
	conduithandler.startTickles();
	if(deleterselectionframe == null) {
		deleterselectionframe = new DeleterSelectionFrame(conduithandler.getFrameHandle());
	}

	deleterselectionframe.setDeleter(this);

	for(int i = 0; i < conduithandler.getDatabaseInfoList().size(); i++) {
		if(!((DLPDatabaseInfo)conduithandler.getDatabaseInfoList().elementAt(i)).checkDatabaseFlag('\002')) {
			deleterselectionframe.addEntry(((DLPDatabaseInfo)conduithandler.getDatabaseInfoList().elementAt(i)).getName());
		}
	}

	deleterselectionframe.setVisible(true);
	conduithandler.stopTickles();

	if(deleterselectionframe.getState()) {
		String as[] = dbList;
		for(int j = 0; j < as.length; j++) {
			try {
				conduithandler.setStatus("Deleting database: " + as[j]);
				conduithandler.deleteDatabase(as[j]);
			} catch(ConduitHandlerException ex) {}
		}
	}
	setState(false);
}
}
