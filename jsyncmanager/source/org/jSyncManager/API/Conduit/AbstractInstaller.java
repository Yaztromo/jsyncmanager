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
// $Id: AbstractInstaller.java,v 3.4 2005/02/18 15:18:48 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Conduit;

import org.jSyncManager.API.Protocol.Util.*;
import org.jSyncManager.API.Protocol.NotConnectedException;

/** An Abstract jConduit used to install whole databases to the handheld.
  * This jConduit allows you to create your own jConduit to install whole databases,
  * simply by providing an array of databases to be installed, and a bit of decision making logic.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * @author Last modified by: $Author: yaztromo $.
  * @version $Revision: 3.4 $
  */

// ==========================================================================

public abstract class AbstractInstaller extends AbstractConduit {

// ==========================================================================

/** Abstract Installer Constructor.
  */

public AbstractInstaller() {
	super();
} // end-constructor

// ==========================================================================

/** Returns a list of databases to be installed to the handheld at sync time.
  * Your implementation should provide an array of DLPDatabase objects when this method
  * is called.  It will be used by this classes startSync method to install databases to
  * the handheld.
  * @param handler the ConduitHandler object for this sync (so you can check handheld data if necessary)
  * @param userInfo the DLPUserInfo object for the currently synchronizing user.
  * @return an array of DLPDatabase objects.
  * @see org.jSyncManager.API.Protocol.Util.DLPDatabase
  */

protected abstract DLPDatabase[] getDatabaseList(ConduitHandler handler, DLPUserInfo userInfo);

// --------------------------------------------------------------------------

/** Determines wether or not this database should be installed.
  * This method will be called at sync time by the startSync method to give your
  * Installer jConduit implemenattion the ability to decide wether or not the database
  * should be installed.  Reasons why you may not want to allow the database to be installed 
  * include if the database already exists on the handheld at a newer revision, or
  * if the specified user shouldn't be permitted access to this database.
  * @param db the database object to be installed.
  * @param handler the ConduitHandler object for this sync (so you can check handheld data if necessary)
  * @param user the DLPUserInfo object for the currently syncing user.
  * @return <b>true</b> if this database can be installed, <b>false</b> otherwise.
  */

protected abstract boolean isDatabaseInstallAllowed(DLPDatabase db, ConduitHandler handler, DLPUserInfo user) throws NotConnectedException;

// --------------------------------------------------------------------------

/** A method to clear the database list supplied by your AbstractInstaller implementation.
  * This method is called at the end of the startSync method to give your implementation an
  * opportunity to clear the installed database list.  You may wish to do this if the install
  * is intended to be a one-time installation.  Note that if the connection is lost during sync,
  * this method will not be called, and you'll have no way of knowing what databases were installed,
  * and which ones were not.
  */

protected abstract void clearDatabaseList();

// --------------------------------------------------------------------------

/** A method to handle when a database is to be installed.
  * You may use this method to provide an alert to the user when a database is about to be installed.
  * @param db the database that is about to be installed.
  */

protected abstract void installingDatabase(DLPDatabase db, ConduitHandler handler) throws NotConnectedException;

// --------------------------------------------------------------------------

/** A method to handle when a database is to be skipped (ie: not installed).
  * You may use this method to provide an alert to the user when a database is about to be skipped.
  * @param db the database that is about to be skipped.
  */

protected abstract void skippingDatabase(DLPDatabase db, ConduitHandler handler) throws NotConnectedException;

// --------------------------------------------------------------------------

/** A method to handle when an exception is encountered while trying to install a database.
  * You may use this method to provide an alert to the user when the installation of a database 
  * is aborted due to a ConduitHandlerException.  You may refer to the exception to determine why
  * the exception occurred, and to then display a message to the user.
  * @param db the database that was being installed when the exception occurred.
  */

protected abstract void exceptionInstallingDatabase(DLPDatabase db, ConduitHandler handler, ConduitHandlerException e) throws NotConnectedException;

// --------------------------------------------------------------------------

/** This method is called when this jConduit is given the opportunity to synchronize.
  * @param cHandler he handle to the active ConduitHandler to use for synchronization.
  * @param user the user information object for the synchronizing handheld.
  * @exception NotConnectedException thrown if the connection to the Palm is lost.
  */

public final void startSync(ConduitHandler cHandler, DLPUserInfo user) throws NotConnectedException {
   DLPDatabase[] dbList=getDatabaseList(cHandler, user);

   if (dbList == null) return;
   
	for(int i = 0; i < dbList.length; i++) {
      if (dbList[i]!=null && isDatabaseInstallAllowed(dbList[i], cHandler, user)) {
		   try {
			   installingDatabase(dbList[i], cHandler);
			   cHandler.writeDatabase(dbList[i]);
		   } catch(ConduitHandlerException e) {
			   exceptionInstallingDatabase(dbList[i], cHandler, e);
         }
		} else {
         skippingDatabase(dbList[i], cHandler);
      } // end-if
   } /* endfor */
   clearDatabaseList();
} // end-method

// ==========================================================================

} // end-class
