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
// $Id: SynchronizerListener.java,v 3.3 2004/09/23 02:25:17 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Threads;

import java.io.File;
import org.jSyncManager.API.Conduit.*;
import org.jSyncManager.API.Protocol.Util.*;

// ==========================================================================

/**
  * An interface to be implemented by classes that wish to implement
  * Synchronizer callback functionality.
  * Any application that wishes to use the Synchronizer class to implement data sync capabilities
  * needs to provide a class that implements this interface the the Synchronizer instance so that
  * the Synchronizer can make callbacks to exchange information, and to allow the application to
  * handle app-centric processing during synchronization.
  * Note that every call provides as a parameter the Synchronizer that generated the call.
  * Applications that implement multiple Synchronizers should use this to differentiate between them.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2004/09/23 02:25:17 $.
  * @version $Revision: 3.3 $
  */

public interface SynchronizerListener {

// ==========================================================================

/**
 * This message is called by the Synchronizer instance specified when it has completed
 * a synchronization.
 * @param s a reference to the Synchronizer that has completed a sync job.
 */
void endOfSync(Synchronizer s);

// --------------------------------------------------------------------------

/**
 * Retrieves a Vector object containing the active instances of the conduits to be synchronized.
 * Conduits are only used during a standard sync.  This method is not called for a backup or restore sync.
 * @return a Vector object containing the active instances of the conduits to be synchronized.
 * @param s a reference to the Synchronizer that has completed a sync job.
 */
java.util.Vector getConduits(Synchronizer s);

// --------------------------------------------------------------------------

/**
 * Retrieves the DefaultConduit object to be used at the end of a standard sync.
 * @return the DefaultConduit object to be used at the end of a standard sync.
 * @param s a reference to the Synchronizer that has completed a sync job.
 */
AbstractConduit getDefaultConduit(Synchronizer s);

// --------------------------------------------------------------------------

/**
 * Requests new user information from the sync application.
 * If the Synchronizer engine determines that the handheld contains no user information,
 * it will request that the application provide the necessary information so it may be written
 * to the handheld.  For applications that can't handle this (such as remote servers), return null
 * to inform the Synchronizer that it should reject this user.
 * @return a DLPUserInfo object describing the new user, or null.
 * @param s a reference to the Synchronizer that has completed a sync job.
 */
DLPUserInfo getNewUserInfo(Synchronizer s);

// --------------------------------------------------------------------------

/**
 * Retrieves the type of synchronization to perform.
 * Valid return values include Synchronizer.NORMAL_SYNC, Synchronizer.BACKUP_SYNC, and Synchronizer.RESTORE_SYNC. 
 * @return the type of synchronization to perform.
 * @param s a reference to the Synchronizer that has completed a sync job.
 */
int getSyncType(Synchronizer s);

// --------------------------------------------------------------------------

/**
 * This message is called by the Synchronizer instance specified when it has reached
 * the mid-point of a synchronization job.  The mid-point is defined to be after all user, system,
 * and database info has been read, date and time synchronized (as requested), but before the
 * main synchronization task has begun.
 * @param s a reference to the Synchronizer that has reached the mid-point of a sync job.
 */
void midSync(Synchronizer s);

// --------------------------------------------------------------------------

/**
 * Gives the application a chance to process the user info for the handhelds owner.
 * Processing of this information is application-specific.  An application
 * may simply return from this method with no penalty.
 * @param userInfo the DLPUserInfo object for the currently synchronizing handheld.
 * @param s a reference to the Synchronizer that has completed a sync job.
 */
void processUser(DLPUserInfo userInfo, Synchronizer s);

// --------------------------------------------------------------------------

/**
 * This message is called by the Synchronizer instance specified when it has began
 * a synchronization job.
 * @param s a reference to the Synchronizer that has started a sync job.
 */
void startOfSync(Synchronizer s);

// --------------------------------------------------------------------------

/**
 * Requests wether or not date and time synchronization should be used at sync time.
 * Date and Time sync will write the sync hosts current date and time to the handheld.
 * Note however that some users may not desire this functionality, particularily if their
 * handheld is in a different timezone than the system they're syncing against.
 * This method allows the application to provide the user with such a choice.  Note that
 * the user shouldn't be interrupted at sync time with this question -- it should be something they
 * are required to set/unset prior to synchronization.
 * @return <b>true</b> if the date/time should be synchronized, <b>false</b> otherwise.
 * @param s a reference to the Synchronizer that has completed a sync job.
 */
boolean useTimeSync(Synchronizer s);

// --------------------------------------------------------------------------

/**
 * Requests user validation from the implementing application.
 * An application implementing synchronization functionality through the Synchronizer class
 * has the option of accepting or rejecting users based on their user ID.
 * Note that it is perfectly acceptable to hard-code this call to return <b>true</b> to allow anyone to sync.
 * However, hard-coding to always return <b>false</b> will prevent anyone from ever synchronizing.
 * @return <b>true</b> if the application is willing to allow this user to sync, <b>false</b> otherwise.
 * @param user the DLPUserInfo object to validate.
 * @param serialNumber the serial number of the device making the connection.
 * @param s a reference to the Synchronizer that is requesting the validation.
 */
boolean validateUser(DLPUserInfo user, String serialNumber, Synchronizer s);

// --------------------------------------------------------------------------

/** Gets the database set to be used for the restore operation.
  * If the sync type equals Synchronizer.RESTORE_SYNC, this method will be called at sync time
  * to retreive the File containing the directory with the databases to be restored.
  * @return the File object containing the directory of databases to be restored.
  */
File getRestoreDatabasePath();

// ==========================================================================

} /* end-interface */
