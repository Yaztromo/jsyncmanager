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

package jSyncManager.Conduit.CDKJBridge;
import jSyncManager.Conduit.Conduit;
import palm.conduit.*;
import jSyncManager.*;
import java.io.Serializable;
import jSyncManager.Protocol.NotConnectedException;
import jSyncManager.Protocol.Util.*;

/**
 * A bridge class to support CDK-J Conduits.
 * This class acts as a bridge between the jSyncManager jConduit API
 * specification, and those conduits written to Palm's CDK-Java 
 * specification.
 * @author Brad BARCLAY &lt;bbarclay@acm.org&gt;
 * @author Lost modified by: $Author$ on $Date$.
 * @version $Revision$
 */

public abstract class JConduit extends Conduit {
	private transient palm.conduit.Conduit cdkjConduit=null;
/**
 * CDKJBridge constructor.
 * If your CDK-J conduit needs any special configuration done, do it here.
 */

public JConduit() {
	super();
}
/** Activates this jConduits menu, if one exists.
  */

public final void activateMenu() {
	String s = System.getProperty("jsyncman.home");
	if(s == null) s = System.getProperty("user.home");
	String s1 = System.getProperty("file.separator");

	ConfigureConduitInfo cci=new ConfigureConduitInfo();
	cci.version=getConduitVersion();
	cci.size=0;
	cci.creatorId=getCreatorID();
	cci.pathName=s;
	cci.user="jSyncManager";
	cci.userId=0;
	cci.syncPermanent=0;
	cci.syncPref=0;
	cci.syncTemporary=0;

	getConduit().configure(cci);
}
/**
 * This method was created in VisualAge.
 * @return boolean
 */
protected abstract boolean doFastSync();
/**
 * This method was created in VisualAge.
 * @return java.lang.String
 */
protected abstract String getCDKJConduitClassName();
/**
 * This method was created in VisualAge.
 * @return jSyncManager.Conduit.Conduit
 */
private palm.conduit.Conduit getConduit() {
	if (cdkjConduit==null) {
		try {
			cdkjConduit=(palm.conduit.Conduit)(Class.forName(getCDKJConduitClassName()).newInstance());
		} catch (Exception e) {
			System.out.println("Caught exception in CDKJ Config: "+e.toString());
			return null;
		}
	}
	return cdkjConduit;
}
/**
 * This method was created in VisualAge.
 * @return int
 */
protected abstract int getConduitVersion();
/**
 * This method was created in VisualAge.
 * @return int
 */
protected abstract int getCreatorID();
/**
 * This method was created in VisualAge.
 * @return java.lang.String
 */
protected String getDBName(int num) {
	return getDBNames()[num];
}
/**
 * This method was created in VisualAge.
 * @return java.lang.String
 */
protected abstract String[] getDBNames();
/**
 * This method was created in VisualAge.
 * @return java.lang.String
 */
protected String getFileName(int num) {
	return getFileNames()[num];
}
/**
 * This method was created in VisualAge.
 * @return java.lang.String
 */
protected abstract String[] getFileNames();
/** Gets the text string to be used in the menu item.
  * This method should return null if a given jConduit does not
  * implement a menu item.
  * @return the name for the menu item label.
  */

public final String getMenuName() {
	return getConduitName();
}
/** Used to query wether a given jConduit has a menu item.
  * Note that by default, this method always returns <B>false</B> unless overridden.
  * @return <B>true</B> if this jConduit requires a menu item, <B>false</B> otherwise.
  */  

public final boolean hasMenuItem() {
	return true;
}
/** This method is called when this jConduit is given the opportunity to synchronize.
  * @param conduitHndlr he handle to the active ConduitHandler to use for synchronization.
  * @exception NotConnectedException thrown if the connection to the Palm is lost.
  */

public final void startSync(ConduitHandler conduitHandler) throws NotConnectedException {
	String s = System.getProperty("jsyncman.home");
	if(s == null) s = System.getProperty("user.home");
	String s1 = System.getProperty("file.separator");
	DLPBlock tempBlock;
	byte dbID;

	conduitHandler.setStatus("Running CDK-J Conduit "+getConduitName());
	
	try {
		SyncManager.setConduitHandler(conduitHandler);
		for(int i=0;i<getDBNames().length;i++) {
			SyncProperties sp=new SyncProperties();
			sp.cardNo=0;
			sp.connType=0;
			sp.creator=getCreatorID();
			sp.dbType=(conduitHandler.getDatabaseInfo(getDBName(i)).checkDatabaseFlag(DLPDatabase.RESOURCE_DATABASE)?1:0);
			sp.firstDevice=0;
			sp.hKey=0;
			try {
				sp.localName=getFileName(i);
			} catch (Throwable t) {
				sp.localName=null;
			}
			sp.pathName=s+s1;
			sp.registry="null";
			sp.remoteNames=new String[1];
			sp.remoteNames[i]=getDBName(i);
			sp.syncType=(doFastSync()?0:1);

			sp.userName=conduitHandler.getUserInfo().getUserName();

			dbID=conduitHandler.openDatabase(getDBName(i), DLPDatabase.READ_MODE);

			try {
				tempBlock=conduitHandler.getSortBlock(dbID);
				sp.sortInfoSize=tempBlock.getData().length;
			} catch (ConduitHandlerException e) {
				sp.sortInfoSize=0;
			}

			try {
				tempBlock=conduitHandler.getApplicationBlock(dbID);
				sp.appInfoSize=tempBlock.getData().length;
			} catch (ConduitHandlerException e) {
				sp.appInfoSize=0;
			}

			conduitHandler.closeDatabase(dbID);

			// We now have a fully generated SyncProperties file.
			// Fire it off to the Conduit.
			getConduit().open(sp);
		}
	} catch (ConduitHandlerException e) {
		conduitHandler.setStatus("CDK-J Conduit "+getConduitName()+" ran into an exception:\n"+e.toString()+"\nAborting...");
		try {
			conduitHandler.closeAllDatabases();
		} catch (ConduitHandlerException e1) {
			// Do nothing
		}
	}
}
}
