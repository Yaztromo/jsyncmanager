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

import jSyncManager.GUIParts.RestoreDBVerifyDlg;
import jSyncManager.Protocol.Util.*;
import jSyncManager.ConduitHandler;
import jSyncManager.ConduitHandlerException;
import java.io.IOException;
import java.util.Vector;
import jSyncManager.Protocol.NotConnectedException;

/** The default jConduit.  This jConduit is always used during synchronization.
  * It provides backup and restore capabilities for database flagged as
  * requiring backup.
  * @author Brad BARCLAY &lt;bbarclay@acm.org&gt;
  * @author Lost modified by: $Author$ on $Date$.
  * @version $Revision$
  */

public class DefaultConduit extends Conduit {
	private RestoreDBVerifyDlg RestoreDlg;
public DefaultConduit() {
	RestoreDlg = new RestoreDBVerifyDlg();
}
/** Returns the name of this jConduit for display.
  * @return the name of this jConduit (Default Conduit).
  */
  
public String getConduitName() {
	return "Default Conduit";
}
private void restoreDatabase(ConduitHandler conduithandler, DLPDatabase dlpdatabase) throws ConduitHandlerException, NotConnectedException {
	conduithandler.setStatus("Restoring Database: " + dlpdatabase.getDatabaseInfo().getName());
	conduithandler.writeDatabase(dlpdatabase);
}
/** This method is called when this jConduit is given the opportunity to synchronize.
  * @param conduithandler he handle to the active ConduitHandler to use for synchronization.
  * @exception NotConnectedException thrown if the connection to the Palm is lost.
  */

public void startSync(ConduitHandler conduithandler) throws NotConnectedException {
	DLPDatabaseSet dlpdatabaseset;
	Vector vector = conduithandler.getDatabaseInfoList();
	boolean flag = false;
	String s = System.getProperty("jsyncman.home");
	if(s == null) s = System.getProperty("user.home");
	String s1 = System.getProperty("file.separator");
	String s2;

	try {
		s2 = conduithandler.getUserInfo().getUserName().replace(' ', '_');
	} catch(NullPointerException ex) {
		s2 = "jSyncMan";
	}
	
	conduithandler.startTickles();
	try {
		dlpdatabaseset = new DLPDatabaseSet(s + s1 + s2 + ".data");
	} catch(Throwable ex) {
		dlpdatabaseset = new DLPDatabaseSet();
	}
	conduithandler.stopTickles();

	try {
		for(int i = 0; i < dlpdatabaseset.databaseCount(); i++) {
			try {
				if(!conduithandler.hasDatabase(dlpdatabaseset.getDatabase(i).getDatabaseInfo().getName()) || dlpdatabaseset.getDatabase(i).getDatabaseInfo().getModificationNumber() > conduithandler.getDatabaseInfo(dlpdatabaseset.getDatabase(i).getDatabaseInfo().getName()).getModificationNumber()) {
					if(!flag) {
						conduithandler.startTickles();
						RestoreDlg.show(dlpdatabaseset.getDatabase(i).getDatabaseInfo().getName());
						conduithandler.stopTickles();
						switch(RestoreDlg.getResultCode()) {
						case 1:
							restoreDatabase(conduithandler, dlpdatabaseset.getDatabase(i));
							break;
						case 3:
							flag = true;
							restoreDatabase(conduithandler, dlpdatabaseset.getDatabase(i));
							break;
						case 4:
							dlpdatabaseset.removeDatabase(i);
							break;
						}
					} else {
						restoreDatabase(conduithandler, dlpdatabaseset.getDatabase(i));
					}
				}
			} catch(ConduitHandlerException ex) {
				conduithandler.postToLog("Caught ConduitHandler exception: "+ex.toString());
			}
		}
	} catch (Exception e) {
		conduithandler.postToLog("Caught exception at end of 1: "+e.toString());	
	}

	for(int j = 0; j < vector.size(); j++) {
		if(((DLPDatabaseInfo)vector.elementAt(j)).checkDatabaseFlag('\b')) {
			try {
				if(!dlpdatabaseset.hasDatabase(((DLPDatabaseInfo)vector.elementAt(j)).getName()) || dlpdatabaseset.getDatabaseInfo(((DLPDatabaseInfo)vector.elementAt(j)).getName()).getModificationNumber() < ((DLPDatabaseInfo)vector.elementAt(j)).getModificationNumber()) {
					if(dlpdatabaseset.hasDatabase(((DLPDatabaseInfo)vector.elementAt(j)).getName())) {
						dlpdatabaseset.removeDatabase(((DLPDatabaseInfo)vector.elementAt(j)).getName());
					}
					conduithandler.postToLog("Backing up database "+((DLPDatabaseInfo)vector.elementAt(j)).getName());
					dlpdatabaseset.addDatabase(conduithandler.readDatabase(((DLPDatabaseInfo)vector.elementAt(j)).getName()));
				}
			} catch(ConduitHandlerException ex) {
				conduithandler.postToLog("6> Caught ConduitHandler exception: "+ex.toString());
			}
		}
	}

	try {
		dlpdatabaseset.writeToFile(s + s1 + s2 + ".data");
	} catch(Exception ex)	{
		conduithandler.postToLog("Write failed: "+ex.toString());
		return;
	}
}
}
