// --------------------------------------------------------------------------
// The jSyncManager Project -- Source File.
// Copyright (c) 1998 - 2003 Brad BARCLAY <bbarclay@jsyncmanager.org>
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
// $Id: ConduitManager.java,v 1.6 2003/05/08 04:34:21 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Conduit;

import java.util.Vector;
import org.jSyncManager.API.Protocol.Util.*;

// ==========================================================================

/**
 * An interface for applications that wish to manage Conduit access.
 * This interface provides the mechanism by which the ConduitManager accesses data.
 * Generally at the start of sync, the Synchronizer class will collect
 * information that may be useful to jConduits.  This interface provides
 * a mechanism for the ConduitHandler to ruquest this information from the
 * underlying synchronization application.
 * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
 * <br>Last modified by: $Author: yaztromo $ on $Date: 2003/05/08 04:34:21 $.
 * @version $Revision: 1.6 $
 */

public interface ConduitManager {

/**
 * Appends a string to the Palm's Sync Log.
 * To increase speed and reduce packet overhead, the jSyncManager does
 * not write through each and every request to add something to the Palm's
 * sync log.  Instead, it collocts this information, and then sends it all
 * at once at the end of sync.  Data passed into this method should collect
 * this data, and process it approperiately.
 * @param text an entry for the Palm's sync log.  Note that in general these
 * are provided without a carrige return or linefeed at the end, so you'll
 * have to provide them yourself, as necessary.
 * @param text the String to append to the Palm sync log.
 */

void appendToPalmSyncLog(String text);

// --------------------------------------------------------------------------

/** Retrieves the database info vector.
  * At the start of synchronization, the jSyncManager queries all
  * of the databases for their information, and stores them in a
  * set of DLPDatabaseInfo blocks inside a Vector.
  * Calls to this method return this vector.  
  * Note that the data within this vector may be slightly out of date,
  * as other jConduits may have modified these databases since the
  * database info vector was built.
  * @return a Vector containing DLPDatabaseInfo objects.
  */

public Vector getDBInfo();

// --------------------------------------------------------------------------

/** Returns a database information object for the specified, named database.
  * This method will return the DLPDatabaseInfo object corresponding the the specified
  * named database, if it exists.  Note that in the typical jSyncManager
  * implementation, this data is retrieved from the database info Vector, as opposed
  * to directly from the Palm, meaning the info can be slightly out of date.
  * Conduits that need up-to-date info should query the database info directly.
  * @param s the database name to retrieve info for.
  * @exception DatabaseNotFoundException if the named database does not exist on this device.
  * @return the requested database info object.
  */

DLPDatabaseInfo getDBInfo(String s) throws DatabaseNotFoundException;

// --------------------------------------------------------------------------

/** Retrieves the DLP version number.
  * Some jCondiuts may want to call methods which are only available on
  * specific versions of the DLP protocol.  At the start of sync, the jSyncManager
  * reads the DLP version number, and stores it for later use.  This method
  * will return this value.
  * @return a DLPVersion object containing the DLP version number for the attached device.
  */

DLPVersion getDLPVersion();

// --------------------------------------------------------------------------

/**
 * Returns the desired popup state.
 * Some jConduits may want to display their own GUI progress panels.  
 * However, the user may find this visually distracting.  This option
 * should be queried by all jConduits that wish to popup a panel during sync
 * to determine wether or not to display their panels.
 * GUI synchronizers should set this to the value specified by the user.
 * Note that non-GUI synchronizers should set this to <b>false</b>.
 * @return <b>true</b> if the user (and application) will allow popups, <b>false</b> otherwise.
 */

boolean getPopupState();

// --------------------------------------------------------------------------

/**
 * Retrieves the storage information object from the remote device.
 * Typically, this data is read at the start of sync by the synchronization
 * application.  This method exposes this information for jConduits to read.
 * @return the DLPStorageInfo object associated with the attached synchronization device.
 */

DLPStorageInfo getStorageInfo();

// --------------------------------------------------------------------------

/**
 * Retrieves hardware system information from the remote device.
 * @return the DLPSystemInfo object associated with the remote device.
 */

DLPSystemInfo getSystemInfo();

// --------------------------------------------------------------------------

/** Retrieves the user info object for the remote device.
  * User information is read and stored at the start of sync.  
  * This method allows jConduits to query this information.
  * @return the DLPUserInfo object associated with the user info on the remote device.
  */

DLPUserInfo getUserInfo();

// --------------------------------------------------------------------------

/**
 * This method is used to determine if this jSyncManager instance
 * is listening to a serial port with a cradle, or a serial port with
 * a modem attached.
 * @return <b>true</B> if the attached serial device is a modem, <B>false</B> otherwise.
 */

boolean isModemListener();

// --------------------------------------------------------------------------

/** Posts the desired string to the synchronization log.
  * Calls to this method add the specified string to the host-side
  * synchronization log.
  * @param s the String to appond to the sync log.
  */

void postToLog(String s);

// --------------------------------------------------------------------------

/** Sets the desired status message on the host side status display.
  * Calls to this method are similar to postToLog, however they are intended
  * for important status update information.  Note that it most implementations,
  * messages posted via this method should also be writte to the synchronization log.
  * @param s the String to post to the status display.
  */

void setStatus(String s);

// ==========================================================================

} // end-interface

