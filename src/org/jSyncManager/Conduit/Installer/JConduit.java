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

package jSyncManager.Conduit.Installer;

import jSyncManager.GUIParts.InstallerFrame;
import jSyncManager.Protocol.Util.*;
import jSyncManager.ConduitHandler;
import jSyncManager.ConduitHandlerException;
import java.awt.Component;
import java.io.PrintStream;
import java.net.URL;
import java.util.Vector;
import jSyncManager.Protocol.NotConnectedException;
import jSyncManager.Conduit.Conduit;

/** A jConduit used to install PRC and PDB files.
  * This jConduit allows the user to install PRC and PDB files from
  * either a local or network filesystem, or via a specified URL.
  * @author Brad BARCLAY &lt;bbarclay@acm.org&gt;
  * @author Lost modified by: $Author$ on $Date$.
  * @version $Revision$
  */

public class JConduit extends Conduit {
	private Vector dbList;
	private transient InstallerFrame frame;

public JConduit() {
	dbList = new Vector();
	frame = new InstallerFrame();
}

/** Activates this jConduits menu.
  */

public void activateMenu() {
	if(frame == null) frame = new InstallerFrame();
	frame.clear();
	String s = System.getProperty("jsyncman.home");
	if(s == null) s = System.getProperty("user.home");
	frame.setHomeDirectory(s);

	for(int i = 0; i < dbList.size(); i++) {
		frame.addDatabaseEntry(((DLPDatabase)dbList.elementAt(i)).getDatabaseInfo().getName());
	}

	frame.setInstaller(this);
	frame.setVisible(true);
}
public void addDatabase(String s) {
	try {
		DLPDatabase dlpdatabase = DLPDatabase.importFromFile(s);
		dbList.addElement(dlpdatabase);
		frame.addDatabaseEntry(dlpdatabase.getDatabaseInfo().getName());
	} catch(DatabaseFormatException databaseformatexception) {
		System.out.println("Unable to load database: " + databaseformatexception.toString());
	}
}
/** Returns the name of this jConduit for display.
  * @return the name of this jConduit (Database Installer).
  */
  
public String getConduitName() {
	return "Database Installer";
}
public void getFromURL(URL url) {
	try {
		DLPDatabase dlpdatabase = DLPDatabase.importFromURL(url);
		dbList.addElement(dlpdatabase);
		frame.addDatabaseEntry(dlpdatabase.getDatabaseInfo().getName());
	} catch(DatabaseFormatException databaseformatexception) {
		System.out.println("Unable to load database: " + databaseformatexception.toString());
	}
}
/** Gets the text string to be used in the menu item.
  * @return the name for the menu item label (Install Database...).
  */

public String getMenuName() {
	return "Install Database...";
}
/**
 * Insert the method's description here.
 * Creation date: (02-09-23 18:46:12)
 * @return byte
 */
public byte getPriority() {
	return (byte)-127;
}
/** Used to query wether this jConduit has a menu item.
  * @return <B>true</B> - this jConduit does require a menu item.
  */  

public boolean hasMenuItem() {
	return true;
}
public void removeDatabase(String s) {
	for(int i = 0; i < dbList.size(); i++) {
		if(((DLPDatabase)dbList.elementAt(i)).getDatabaseInfo().getName().equals(s)) {
			dbList.removeElementAt(i);
		}
	}
}
/** This method is called when this jConduit is given the opportunity to synchronize.
  * @param conduithandler he handle to the active ConduitHandler to use for synchronization.
  * @exception NotConnectedException thrown if the connection to the Palm is lost.
  */

public void startSync(ConduitHandler conduithandler) throws NotConnectedException {
	for(int i = 0; i < dbList.size(); i++) {
		try {
			conduithandler.setStatus("Writing Database: " + ((DLPDatabase)dbList.elementAt(i)).getDatabaseInfo().getName());
			conduithandler.writeDatabase((DLPDatabase)dbList.elementAt(i));
		} catch(ConduitHandlerException conduithandlerexception) {
			conduithandler.postToLog("Unable to install database due to: " + conduithandlerexception.toString());
		}
	}
	dbList.removeAllElements();
}
}
