// --------------------------------------------------------------------------
// The jSyncManager Project -- Source File.
// Copyright (c) 1998 - 2004 Brad BARCLAY <bbarclay@jsyncmanager.org>
// --------------------------------------------------------------------------
// OSI Certified Open Source Software
// --------------------------------------------------------------------------
//
// This library is free software; you can redistribute it and/or modify it
// under the terms of the GNU Lesser General Public License as published 
// by the Free Software Foundation; either version 2.1 of the License, or 
// (at your option) any later version.
//
// This library is distributed in the hope that it will be useful, but
// WITHOUT ANY WARRANTY; without even the implied warranty of 
// MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU 
// Lesser General Public License for more details.
//
// You should have received a copy of the GNU Lesser General Public 
// License along with this library; if not, write to the Free Software
// Foundation, Inc., 59 Temple Place, Suite 330, Boston, MA 02111-1307 USA
//
// --------------------------------------------------------------------------
// $Id: AbstractCDKJBridge.java,v 1.1 2004/07/22 18:34:32 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Conduit.CDKJBridge;

import palm.conduit.*;
import java.util.MissingResourceException;
import java.util.ResourceBundle;

import org.jSyncManager.API.Protocol.NotConnectedException;
import org.jSyncManager.API.Protocol.Util.*;
import org.jSyncManager.API.Threads.Synchronizer;
import org.jSyncManager.API.Conduit.AbstractConduit;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

// ==========================================================================

/**
  * A bridge class to support CDK-J Conduits.
  * This class acts as a bridge between the jSyncManager jConduit API
  * specification, and those conduits written to Palm's CDK-Java 
  * specification.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2004/07/22 18:34:32 $.
  * @version $Revision: 1.1 $
  */

public abstract class AbstractCDKJBridge extends AbstractConduit implements ActionListener {
   private transient palm.conduit.Conduit cdkjConduit=null;
   private transient ResourceBundle cdkjResources=null;

// ==========================================================================

/** AbstractCDKJBridge constructor.
  */
public AbstractCDKJBridge() {
   super();
} // end-constructor

// ==========================================================================

/** Activates the CDK-J conduits configuration dialog.
  */
public void actionPerformed(ActionEvent ae) {
   if (!(ae.getSource() instanceof JButton)) return;

   String s = Synchronizer.getHomeDirectory();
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
} // end-method

// --------------------------------------------------------------------------

/** A flag to denote wether or not this CDK-J conduit expects to do a fast sync.
  * @return <b>true</b> if you want to use the fast sync method, <b>false</b> otherwise.
  */
protected abstract boolean doFastSync();

// --------------------------------------------------------------------------

/** A method to retreive the fully-qualified classname of the CDK-J conduit to bridge.
  * This method should return a string containing the fully-qualified name of your CDK-J conduit class.
  * @return the fully-qualified classname of the CDK-J conduit to bridge.
  */
protected abstract String getCDKJConduitClassName();

// --------------------------------------------------------------------------

/** Retreives the CDK-J conduit to be bridged.
  * @return the CDK-J conduit to be bridged.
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
} // end-method

// --------------------------------------------------------------------------

/** Returns the conduit version for the bridged CDK-J conduit.
  * @return the conduit version for the bridged CDK-J conduit.
  */
protected abstract int getConduitVersion();

// --------------------------------------------------------------------------

/** Retreives the creator ID for the bridged CDK-J conduit.
  * @return the creator ID for the bridged CDK-J conduit.
  */
protected abstract int getCreatorID();

// --------------------------------------------------------------------------

/** Retreives the name of the database at the specified index.
  * @param num the 0-based index of the database name to retreive.
  * @return the name of the database at the specified index.
  */
protected String getDBName(int num) {
   return getDBNames()[num];
} // end-method

// --------------------------------------------------------------------------

/** Retreives the list of names of the databases to synchronize.
  * @return the list of names of the databases to synchronize.
  */
protected abstract String[] getDBNames();

// --------------------------------------------------------------------------

/** Retreives the filename at the specified index.
  * @param num the 0-based index of the filename to retreive.
  * @return the filename at the specified index.
  */
protected String getFileName(int num) {
   return getFileNames()[num];
} // end-method

// --------------------------------------------------------------------------

/** Retreives the list of filenames to synchronize against.
  * @return the list of filenames to synchronize against.
  */
protected abstract String[] getFileNames();

// --------------------------------------------------------------------------

/** This method is called when this jConduit is given the opportunity to synchronize.
  * @param conduitHndlr he handle to the active ConduitHandler to use for synchronization.
  * @param user the user information object for the synchronizing handheld.
  * @exception NotConnectedException thrown if the connection to the Palm is lost.
  */
public final void startSync(ConduitHandler conduitHandler, DLPUserInfo user) throws NotConnectedException {
   String s = Synchronizer.getHomeDirectory();
   String s1 = System.getProperty("file.separator");
   DLPBlock tempBlock;
   byte dbID;

   conduitHandler.setStatus(getCDKJBridgeResourceBundle().getString("conduit.bridge.running")+" "+getConduitName());
   
   try {
      SyncManager.setConduitHandler(conduitHandler);
      SyncProperties sp=new SyncProperties();
      sp.cardNo=0;
      sp.connType=0;
      sp.creator=getCreatorID();
      sp.dbType=(conduitHandler.getDatabaseInfo(getDBName(0)).checkDatabaseFlag(DLPDatabase.RESOURCE_DATABASE)?1:0);
      sp.firstDevice=0;
      sp.hKey=0;
      try {
         sp.localName=getFileName(0);
      } catch (Throwable t) {
         sp.localName=null;
      }
      sp.pathName=s+s1;
      sp.registry="null";
      int len = getDBNames().length;
      sp.remoteNames=new String[len];
      for(int i=0;i<len;i++) {
         sp.remoteNames[i]=getDBName(i);
      }
      sp.syncType=(doFastSync()?0:1);

      sp.userName=user.getUserName();

      dbID=conduitHandler.openDatabase(getDBName(0), DLPDatabase.READ_MODE);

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
   } catch (ConduitHandlerException e) {
      conduitHandler.setStatus("CDK-J Conduit "+getConduitName()+" ran into an exception:\n"+e.toString()+"\nAborting...");
      try {
         conduitHandler.closeAllDatabases();
      } catch (ConduitHandlerException e1) {
         // Do nothing
      }
   }
} // end-method

// --------------------------------------------------------------------------

/** Constructs this jConduits configuration panel.
  * @return this jConduits configuration JPanel.
  */
protected JPanel constructConfigPanel() {
   JPanel ret = new JPanel();
   JButton btn=new JButton(getCDKJBridgeResourceBundle().getString("conduit.bridge.buttontitle"));
   btn.addActionListener(this);
   ret.add(btn, BorderLayout.CENTER);
   return ret;
} // end-method

// --------------------------------------------------------------------------

/** Retreives the name of this jConduits core resource bundle.
  * @return the name of this jConduits core resource bundle.
  */
private final ResourceBundle getCDKJBridgeResourceBundle() throws MissingResourceException {
   if (cdkjResources==null) cdkjResources=ResourceBundle.getBundle("org.jSyncManager.API.Conduit.CDKJBridge.Resources.Text.AbstractCDKJBridgeResources");
   return cdkjResources;
} // end-method

// ==========================================================================

} // end-class
