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
// $Id: ConduitHandler.java,v 3.25 2004/11/23 01:19:04 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Conduit;

import org.jSyncManager.API.Protocol.*;
import org.jSyncManager.API.Protocol.Util.*;
import org.jSyncManager.API.Protocol.Util.VFS.*;

import java.awt.Frame;
import java.util.*;
import java.io.*;

// ==========================================================================

/** The Conduit Handler class.
 * This class provides high-level access to Palm data structures for 
 * synchronization logic classes conforming to the jConduit specification.
 * Note that this class cannot be constructed outside its parent package.
 * jConduits are passed an active instance of the ConduitHandler at sync time.
 * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
 * <br>Last modified by: $Author: yaztromo $ on $Date: 2004/11/23 01:19:04 $.
 * @version $Revision: 3.25 $
 */

public final class ConduitHandler {
	private ConduitManager cManager;
	private JHotSync jHotSync;
	private Hashtable hash;
	public static final double version = 1.299d;
	public static Frame frame=null;

	public static final byte READ_ID_LIST_SORT_FLAG = (byte)0x80;
	public static final byte WRITE_APP_PREF_BACKUP = (byte)0x80;

// ==========================================================================

/** Constructs a new Conduit Handler object, using the specified
  * jSyncManager instance as its parent, and the specified
  * jHotSync instance for Palm communications.
  * @param cmanager a handle to the active instance of ConduitManager.
  * @param jhotsync a handle to the active JHotSync object.
  */

public ConduitHandler(ConduitManager cmanager, JHotSync jhotsync) {
	hash = new Hashtable();
	cManager = cmanager;
	jHotSync = jhotsync;
} // end-constructor

// ==========================================================================

/**
 * Adds an entry to the Palm's synchronization log.
 * Note that this data is not written to the Palm until the end of the 
 * synchronization process.  An end-of-line will automatically be appended
 * to each text object before writing.
 * @param text the text string to write to the Palm's sync log.
 */

public void addSyncLogEntry(String text) {
	cManager.appendToPalmSyncLog(text);
} // end-method

// --------------------------------------------------------------------------

/** Cleans-up the specified database.
  * Calls to this method causes the Palm to discard any records flagged
  * for deletion in the specified database.
  * This should be called at the end of a database synchronization
  * in order to free up memory on the Palm.
  * @param dbID the handle of an open database to be cleaned up.
  * @exception ConduitHandlerException thrown if the underlying DLP protocol layer reports an error.
  * @exception NotConnectedException thrown if the connection to the Palm has been or is lost during this method call.
  */

public void cleanupDatabase(byte dbID) throws ConduitHandlerException, NotConnectedException {
	try {
		jHotSync.cleanupDatabase(dbID);
	} catch(DLPFunctionCallException e) {
		throw new ConduitHandlerException(e.toString(), e);
	}
} // end-method

// --------------------------------------------------------------------------

/** Closes all open databases.
  * This method will close every open database on the Palm.
  * @exception ConduitHandlerException thrown if the underlying DLP protocol layer reports an error.
  * @exception NotConnectedException thrown if the connection to the Palm has been or is lost during this method call.
  */

public void closeAllDatabases() throws ConduitHandlerException, NotConnectedException {
	try {
		jHotSync.closeAllDatabases();
	} catch (DLPFunctionCallException e) {
		throw new ConduitHandlerException(e.toString(), e);
	}
} // end-method

// --------------------------------------------------------------------------

/** Closes a specified database.
  * This method will immediately close the speficied open database.
  * @param dbID the handle of the open database to be closed.
  * @exception ConduitHandlerException thrown if the underlying DLP protocol layer reports an error.
  * @exception NotConnectedException thrown if the connection to the Palm has been or is lost during this method call.
  */

public void closeDatabase(byte dbID) throws ConduitHandlerException, NotConnectedException {
	try {
		jHotSync.closeDatabase(dbID);
	} catch(DLPFunctionCallException e) {
		throw new ConduitHandlerException(e.toString(), e);
	}
} // end-method

// --------------------------------------------------------------------------

/** Creates a new database with the specified parameters.
  * The newly created database will automatically be open.  The returned byte will contain the database handle
  * for use with subsequent read and write requests (don't forget to close the database when you're finished with it,
  * otherwise you risk causing a "too many databases open" error during subsequent attempts to open databases).
  * @param creator the 4 character creator ID for the database being created (if more than 4 characters are present, only the first four will be used).
  * @param type the 4 character database type identifier for the database being created (if more than 4 characters are present, only the first four will be used).
  * @param dbName the name of the database to create.
  * @param flags the database creation flags.
  * @param version the version number for the database being created.
  * @return the database handle for the newly created database.
  * @exception ConduitHandlerException thrown if the underlying DLP protocol layer reports an error.
  * @exception NotConnectedException thrown if the connection to the Palm has been or is lost during this method call.
  */

public byte createDatabase(String creator, String type, String dbName, char flags, char version) throws ConduitHandlerException, NotConnectedException {
	try {
		return jHotSync.createDatabase((byte)0, creator, type, dbName, flags, version);
	} catch(DLPFunctionCallException e) {
		throw new ConduitHandlerException(e.toString(), e);
	}
} // end-method

// --------------------------------------------------------------------------

/** Deletes the specified database.
  * This method deletes the specified database from the remote Palm device.
  * Note that without a host-side backup, these deletions are permenent.
  * The database to be deleted should not be open when specified for deletion,
  * otherwise an error will occur.
  * @param dbName the name of the database to delete.
  * @exception ConduitHandlerException thrown if the underlying DLP protocol layer reports an error.
  * @exception NotConnectedException thrown if the connection to the Palm has been or is lost during this method call.
  */

public void deleteDatabase(String dbName) throws ConduitHandlerException, NotConnectedException {
	try {
		jHotSync.deleteDatabase((byte)0, dbName);
	} catch(DLPFunctionCallException e) {
		throw new ConduitHandlerException(e.toString(), e);
	}
} // end-method

// --------------------------------------------------------------------------

/** Deletes a record from the remote Palm.
  * @param dbID the handle to the database containing the record to be deleted.
  * @param flags the record deletion flags. 
  * @see DLPRecord for possible values.
  * @param recordID the ID number of the record to be deleted. If you are deleting a complete category (@see DLPRecord#DELETE_ALL_IN_CATEGORY), give the category ID here. 
  * @exception ConduitHandlerException thrown if the underlying DLP protocol layer reports an error.
  * @exception NotConnectedException thrown if the connection to the Palm has been or is lost during this method call.
  */

public void deleteRecord(byte dbID, byte flags, int recordID) throws ConduitHandlerException, NotConnectedException {
	try {
		jHotSync.deleteRecord(dbID, flags, recordID);
	} catch(DLPFunctionCallException e) {
		throw new ConduitHandlerException(e.toString(), e);
	}
} // end-method

// --------------------------------------------------------------------------

/** Deletes the specified resource from the specified Palm database.
  * @param dbID the handle of the open database to delete the specified resource from.
  * @param flags the resource flags to use during the deletion.
  * @param type the resource type information.
  * @param resourceID the ID number of the resource to delete.
  * @exception ConduitHandlerException thrown if the underlying DLP protocol layer reports an error.
  * @exception NotConnectedException thrown if the connection to the Palm has been or is lost during this method call.
  */

public void deleteResource(byte dbID, byte flags, int type, char resourceID) throws ConduitHandlerException, NotConnectedException {
	try {
		jHotSync.deleteResource(dbID, flags, type, resourceID);
	} catch (DLPFunctionCallException e) {
		throw new ConduitHandlerException(e.toString(), e);
	}
} // end-method

// --------------------------------------------------------------------------

/** Retrieves the application block for the specified database.
  * @param dbID the handle of the open database from which to retrieve the Application Block.
  * @exception ConduitHandlerException thrown if the underlying DLP protocol layer reports an error.
  * @exception NotConnectedException thrown if the connection to the Palm has been or is lost during this method call.
  */

public DLPBlock getApplicationBlock(byte dbID) throws ConduitHandlerException, NotConnectedException {
	try {
		return jHotSync.getApplicationBlock(dbID, (char)0, (char)-1);
	} catch(DLPFunctionCallException e) {
		throw new ConduitHandlerException(e.toString(), e);
	}
} // end-method

// --------------------------------------------------------------------------

/** Retrieves the Database Info object for a specified database.
  * Note that the jSyncManager collects this information at the beginning 
  * of the synchronization, thus this information may not be available for 
  * databases created since this time, and may be incorrect for databases
  * created since this time.
  * @param dbName the name of the database the retrieve information on.
  * @return the DLPDatabaseInfo object for the requested database.
  * @exception ConduitHandlerException thrown if the specified database did not exist at the start of sync.
  */

public DLPDatabaseInfo getDatabaseInfo(String dbName) throws ConduitHandlerException {
	try {
		return cManager.getDBInfo(dbName);
	} catch(DatabaseNotFoundException ex) {
		throw new ConduitHandlerException("Database Not Found.", null);
	}
} // end-method

// --------------------------------------------------------------------------

/** Retrieves a Vector containing the DLPDatabaseInfo objects for 
  * every database on the remote Palm.
  * Note that this information is obtained at the beginning of 
  * synchronization, and thus may be out-of-date when read by a jConduit.
  * @return a Vector of DLPDatabaseInfo objects.
  * @see org.jSyncManager.API.Protocol.Util.DLPDatabaseInfo
  */

public Vector getDatabaseInfoList() {
	return cManager.getDBInfo();
} // end-method

// --------------------------------------------------------------------------

/** Returns a handle to the main jSyncManager frame.
  * This method is suitable for grabbing the jSyncManager as a Frame
  * object for passing into a Dialog constructor for jConduits requiring GUI 
  * display.
  * This method returns null if the Frame parent has not been set.
  * @return the Frame handle to the jSyncManager object.
  */

public Frame getFrameHandle() {
	return frame;
} // end-method

// --------------------------------------------------------------------------

/** Returns the number of resources or records in a currently open database.
  * @param dbID the handle of the open database to query.
  * @exception ConduitHandlerException thrown if the underlying DLP protocol layer reports an error.
  * @exception NotConnectedException thrown if the connection to the Palm has been or is lost during this method call.
  */

public int getOpenDatabaseInfo(byte dbID) throws ConduitHandlerException, NotConnectedException {
	try {
		return jHotSync.getOpenDatabaseInfo(dbID);
	} catch (DLPFunctionCallException e) {
		throw new ConduitHandlerException(e.toString(), e);
	}
} // end-method

// --------------------------------------------------------------------------

/** Gets a named property from the ConduitHandler.
  * The ConduitHandler is constructed at the beginning of sync time,
  * and is iteritively passed to each installed and active jConduit.
  * Multiple jConduits which form a grouping may do simple inter-conduit
  * communications by leaving a message with the ConduitHandler with
  * a specified key, which can be later retrieved via this method by
  * a subsequent jConduit.  All such keys and values are destroyed at the
  * end of synchronization - jConduits which require persistent storage
  * should use their own object variables (note that all jConduit object
  * variables are serialized persistently across jSyncManager invocations
  * unless they are marked as being transient).
  * @param key the key value to retrieve from the property hash.
  * @return an Object corresponding to the associated key, or null
  * if the specified key is not found.
  * @see ConduitHandler#storeProperty
  */

public Object getProperty(Object key) {
	return hash.get(key);
} // end-method

// --------------------------------------------------------------------------

/** Returns the number of records in the specified database.
  * @param dbID the handle of the open database to query.
  * @deprecated as of v1.1, this method has been renamed to getOpenDatabaseInfo.
  * @see ConduitHandler#getOpenDatabaseInfo
  * @exception ConduitHandlerException thrown if the underlying DLP protocol layer reports an error.
  * @exception NotConnectedException thrown if the connection to the Palm has been or is lost during this method call.
  */

public int getRecordCount(byte dbID) throws ConduitHandlerException, NotConnectedException {
	return getOpenDatabaseInfo(dbID);
} // end-method

// --------------------------------------------------------------------------

/** Retrieves the Sort Block from the specified database, if one exists.
  * @param dbID the handle of the open database from which to retrieve the sort block, if one exists.
  * @exception ConduitHandlerException thrown if the underlying DLP protocol layer reports an error.
  * @exception NotConnectedException thrown if the connection to the Palm has been or is lost during this method call.
  */

public DLPBlock getSortBlock(byte dbID) throws ConduitHandlerException, NotConnectedException {
	try {
		return jHotSync.getSortBlock(dbID, (char)0, (char)-1);
	} catch(DLPFunctionCallException e) {
		throw new ConduitHandlerException(e.toString(), e);
	}
} // end-method

// --------------------------------------------------------------------------

/**
 * Retrieves the storage info object obtained at the beginning of the synchronization.
 * @return the DLPStorageInfo object representing the storage information at the start of the synchronization.
 * @deprecated This method is no longer suggested for use, as it only returns storage information from the beginning of the synchronization process.  Please use <I>getStorageInfo(byte)</I> instead.
 * @see ConduitHandler#getStorageInfo(byte)
 */
 
public DLPStorageInfo getStorageInfo() {
	return cManager.getStorageInfo();
} // end-method

// --------------------------------------------------------------------------

/** Gets the current storage info for the specified memory card.
  * Unlike getStorageInfo(), this method queries and returns the information
  * directly from the Palm at the time of the call, and can thus be considered to be
  * current and correct.
  * @param card the card number to query (currently, this should always be set to 0).
  * @return the DLPStorageInfo object for the specified memory card.
  * @exception ConduitHandlerException thrown if the underlying DLP protocol layer reports an error.
  * @exception NotConnectedException thrown if the connection to the Palm has been or is lost during this method call.
  */

public DLPStorageInfo getStorageInfo(byte card) throws ConduitHandlerException, NotConnectedException {
	try {
		return jHotSync.getStorageInfo(card);
	} catch(DLPFunctionCallException e) {
		throw new ConduitHandlerException(e.toString(), e);
	}
} // end-method

// --------------------------------------------------------------------------

/**
 * Retrieves the Palm's system information object.
 * Note that this information is obtained at the beginning of 
 * synchronization, however, this information does not change during the
 * course of the synchronization, and thus is considered accurate.
 * @return the DLPSystemInfo containing the Palm's system information.
 */

public DLPSystemInfo getSystemInfo() {
	return cManager.getSystemInfo();
} // end-method

// --------------------------------------------------------------------------

/** Retrieves the user information from the Palm.
  * Note that this information is obtained at the beginning of 
  * synchronization, however, this information does not change during the
  * course of the synchronization, and thus is considered accurate.
  * @return a DLPUserInfo object containing the current Palm users information.
  */

public DLPUserInfo getUserInfo() {
	return cManager.getUserInfo();
} // end-method

// --------------------------------------------------------------------------

/**
 * Returns the version number for this ConduitHandler class.
 * The version number should be queried by jConduit which require
 * methods and features not found in previous versions of the ConduitHandler
 * in order to verify that they will be available.
 * @return the ConduitHandler version, as a double.
 */

public final static double getVersion() {
	return version;
} // end-method

// --------------------------------------------------------------------------

/** Checks to see if the Palm has the specified database.
  * This information is based on the database information on the Palm as
  * of the start of synchronization.
  * @param dbName the name of the database to check for existance.
  * @exception NotConnectedException thrown if the connection to the Palm has been or is lost during this method call.
  */

public boolean hasDatabase(String dbName) throws NotConnectedException {
	try {
		getDatabaseInfo(dbName);
		return true;
	} catch(ConduitHandlerException ex) {
		return false;
	}
} // end-method

// --------------------------------------------------------------------------

/**
 * This method is used to determine wether this is a modem or cradle synchronization.
 * This method is useful for jConduits which have different operations based on
 * wether the synchronization type is via a local dock, or via a remote modem dialup.
 * @return <B>true</B> if this is a modem synchronization, <B>false</B> otherwise.
 */

public boolean isModemSync() {
	return cManager.isModemListener();
} // end-method

// --------------------------------------------------------------------------

/** Used to query wether the jSyncManager has been set to supress popups or not.
  * jConduits which present a GUI interface should honour this user setting
  * by suppressing popups when this method returns <B>false</B>.  This is
  * important for embedded application use, and for modem and network
  * synchronization where the Palm and user may not be present at the
  * synchronization host to dismiss dialogs.
  * @return boolean <B>true</B> if it's okay to display popups, <B>false</B> otherwise.
  */

public boolean isPopupAllowed() {
	return cManager.getPopupState();
} // end-method

// --------------------------------------------------------------------------

/** Moves a category from one ID to another for the specified database.
  * @param dbID the handle of the open database in which to move the categories.
  * @param to the category ID to move the records to.
  * @param from the category ID to move the records from.
  * @exception ConduitHandlerException thrown if the underlying DLP protocol layer reports an error.
  * @exception NotConnectedException thrown if the connection to the Palm has been or is lost during this method call.
  */

public void moveCategory(byte dbID, byte to, byte from) throws ConduitHandlerException, NotConnectedException {
	try {
		jHotSync.moveCategory(dbID, to, from);
	} catch(DLPFunctionCallException e) {
		throw new ConduitHandlerException(e.toString(), e);
	}
} // end-method

// --------------------------------------------------------------------------

/** Informs the remote Palm that a new jConduit is being opened.
  * Calls to this method update the Palm's display during the HotSync to
  * show that actions are being undertaken on the host side.
  * Note that calling this method is not normally necessary, as the
  * jSyncManager always makes this call prior to calling a jConduit's
  * startSync(ConduitHandler) method.  This method should only be used by
  * jConduits which internally implement multiple conduits to multiple databases.
  * @exception ConduitHandlerException thrown if the underlying DLP protocol layer reports an error.
  * @exception NotConnectedException thrown if the connection to the Palm has been or is lost during this method call.
  */

public void openConduit() throws ConduitHandlerException, NotConnectedException {
	try {
		jHotSync.openConduit();
	} catch(DLPFunctionCallException e) {
		throw new ConduitHandlerException(e.toString(), e);
	} 
} // end-method

// --------------------------------------------------------------------------

/** Opens the specified database in the specified mode.
  * @param dbName the name of the database to open.
  * @param mode the mode in which to open this database (see DLPDatabase for available modes).
  * @see org.jSyncManager.API.Protocol.Util.DLPDatabase
  * @exception ConduitHandlerException thrown if the underlying DLP protocol layer reports an error.
  * @exception NotConnectedException thrown if the connection to the Palm has been or is lost during this method call.
  */

public byte openDatabase(String dbName, byte mode) throws ConduitHandlerException, NotConnectedException {
	try {
		return jHotSync.openDatabase((byte)0, mode, dbName);
	} catch(DLPFunctionCallException e) {
		throw new ConduitHandlerException(e.toString(), e);
	}
} // end-method

// --------------------------------------------------------------------------

/**
 * Adds a text message to the jSyncManager's synchronization log.
 * Note that this method will not display any text in the Sync Window's
 * status line.  If you require status info to be displayed, use setStatus(String).
 * @param s a String to add to the jSyncManager synchronization log.
 * @see ConduitHandler#setStatus
 */

public void postToLog(String s) {
	cManager.postToLog(s);
} // end-method

// --------------------------------------------------------------------------

/**
 * Queries the remote Palm's DLP version number.
 * This method is useful for jConduit which may sync differently for different DLP versions.
 * Note that if this information is not available, this method will return 1.0.
 * @return the DLP version number as a float consisting if <I>major revision.minor revision</I>
 */

public float queryDLPVersion() {
	try {
		return (float)cManager.getDLPVersion().getMajorVersion()+(float)cManager.getDLPVersion().getMinorVersion()/10f;
	} catch (NullPointerException e) {
		return 1.0f;
	}
} // end-method

// --------------------------------------------------------------------------

/** Reads the specified application preference.
  * @return The DLPAppPreference object representing the requested app preference.
  * @param creatorID the app preference creator ID.
  * @param prefID the desired preference ID.
  * @param size the size in bytes to read.
  * @param flags Valid preference flags.
  * @see org.jSyncManager.API.Protocol.Util.DLPAppPreference
  * @exception ConduitHandlerException thrown if the underlying DLP protocol layer reports an error.
  * @exception NotConnectedException thrown if the connection to the Palm has been or is lost during this method call.
  */

public DLPAppPreference readAppPreference(int creatorID, char prefID, char size, byte flags) throws ConduitHandlerException, NotConnectedException {
	try {
		return jHotSync.readAppPreference(creatorID, prefID, size, flags);
	} catch (DLPFunctionCallException e) {
		throw new ConduitHandlerException(e.toString(), e);
	}
} // end-method

// --------------------------------------------------------------------------

/** Reads the specified application preference.
  * @return The DLPAppPreference object representing the requested app preference.
  * @param creatorID the app preference creator ID.
  * @param prefID the desired preference ID.
  * @param size the size in bytes to read.
  * @param flags Valid preference flags.
  * @see org.jSyncManager.API.Protocol.Util.DLPAppPreference
  * @exception ConduitHandlerException thrown if the underlying DLP protocol layer reports an error.
  * @exception NotConnectedException thrown if the connection to the Palm has been or is lost during this method call.
  */

public DLPAppPreference readAppPreference(String creatorID, char prefID, char size, byte flags) throws ConduitHandlerException, NotConnectedException {
   byte[] id=creatorID.getBytes();
   return readAppPreference(id, prefID, size, flags);
} // end-method

// --------------------------------------------------------------------------

/** Reads the specified application preference.
  * @return The DLPAppPreference object representing the requested app preference.
  * @param creatorID the app preference creator ID.
  * @param prefID the desired preference ID.
  * @param size the size in bytes to read.
  * @param flags Valid preference flags.
  * @see org.jSyncManager.API.Protocol.Util.DLPAppPreference
  * @exception ConduitHandlerException thrown if the underlying DLP protocol layer reports an error.
  * @exception NotConnectedException thrown if the connection to the Palm has been or is lost during this method call.
  */

public DLPAppPreference readAppPreference(byte[] creatorID, char prefID, char size, byte flags) throws ConduitHandlerException, NotConnectedException {
   int id=0;
   int rot=0;
   for (int i=3;i>=0;--i) {
      id|=creatorID[i]<<rot;
      rot+=8;
   } /* endfor */
   return readAppPreference(id, prefID, size, flags);
} // end-method

// --------------------------------------------------------------------------

/** Reads an entire database from the Palm.
  * This method will read an entire database from the Palm, including all records, resources, blocks and attributes.
  * The resulting database can be saved in serialized form, or as a PRC/PDB file, and otherwise generally manipulated.
  * @return a DLPDatabase object representing the desired database.
  * @param dbName the name of the Database to retrieve.
  * @exception ConduitHandlerException thrown if the underlying DLP protocol layer reports an error.
  * @exception NotConnectedException thrown if the connection to the Palm has been or is lost during this method call.
  */

public DLPDatabase readDatabase(String dbName) throws ConduitHandlerException, NotConnectedException {
	DLPDatabaseInfo dlpdatabaseinfo = getDatabaseInfo(dbName);
	try {
		byte temp = openDatabase(dbName, (byte)-128);
		int k = jHotSync.getOpenDatabaseInfo(temp);
		DLPDatabase dlpdatabase;

		if(dlpdatabaseinfo.checkDatabaseFlag(DLPDatabase.RESOURCE_DATABASE)) {
			dlpdatabase = new DLPDatabase(true, dlpdatabaseinfo);

			for(int i = 0; i < k; i++) {
				dlpdatabase.addElement(jHotSync.readResource(temp, (char)i, (char)0, '\uFFFF'));
			}
		} else {
			dlpdatabase = new DLPDatabase(false, dlpdatabaseinfo);
			for(int i = 0; i < k; i++) {
				dlpdatabase.addElement(jHotSync.readRecord(temp, (char)i, (char)0, '\uFFFF'));
			}
		}

		try {
			DLPBlock dlpblock = jHotSync.getApplicationBlock(temp, (char)0, (char)65535);
			dlpdatabase.setApplicationBlock(dlpblock);
		} catch(DLPFunctionCallException ex) {}
		
		try {
			DLPBlock dlpblock1 = jHotSync.getSortBlock(temp, (char)0, (char)65535);
			dlpdatabase.setSortBlock(dlpblock1);
		} catch(DLPFunctionCallException ex) {}
		
		if(temp != 0) {
			jHotSync.closeDatabase(temp);
		}

		return dlpdatabase;
	} catch(DLPFunctionCallException dlpfunctioncallexception) {
		throw new ConduitHandlerException(dlpfunctioncallexception.toString(), dlpfunctioncallexception);
	}
} // end-method

// --------------------------------------------------------------------------

/** Read the next record from the specified database which has it's Modified flag set.
  * This method will return the next modified record.  Modified records are those which have been changed since
  * the last synchronization.  
  * If there are no more modified records to be read, a ConduitHandlerException will be thrown with a
  * DLP_Packet.ERR_NOT_FOUND result.
  * @param dbID the ID of the database to read the next modified record from.
  * @exception ConduitHandlerException thrown if the underlying DLP protocol layer reports an error.
  * @exception NotConnectedException thrown if the connection to the Palm has been or is lost during this method call.
  */

public DLPRecord readNextModifiedRecord(byte dbID) throws ConduitHandlerException, NotConnectedException {
	try {
		return jHotSync.readNextModifiedRecord(dbID);
	} catch(DLPFunctionCallException e) {
		throw new ConduitHandlerException(e.toString(), e);
	}
} // end-method

// --------------------------------------------------------------------------

/** Read the next record from the specified database and category which has it's Modified flag set.
  * This method will return the next modified record in the specified category.  Modified records 
  * are those which have been changed since the last synchronization.  
  * If there are no more modified records to be read, a ConduitHandlerException will be thrown with a
  * DLP_Packet.ERR_NOT_FOUND result.
  * @param dbID the ID of the database to read the next modified record from.
  * @param category the category ID to read the record from.
  * @exception ConduitHandlerException thrown if the underlying DLP protocol layer reports an error.
  * @exception NotConnectedException thrown if the connection to the Palm has been or is lost during this method call.
  */

public DLPRecord readNextModifiedRecordInCategory(byte dbID, byte category) throws ConduitHandlerException, NotConnectedException {
	try {
		return jHotSync.readNextModifiedRecordInCategory(dbID, category);
	} catch (DLPFunctionCallException e) {
		throw new ConduitHandlerException(e.toString(), e);
	}
} // end-method

// --------------------------------------------------------------------------

/** Read the next record from the specified database and category.
  * This method will return the next record in the specified category. 
  * If there are no more records to be read, a ConduitHandlerException will be thrown with a
  * DLP_Packet.ERR_NOT_FOUND result.
  * @param dbID the ID of the database to read the next record from.
  * @param category the category ID to read the record from.
  * @exception ConduitHandlerException thrown if the underlying DLP protocol layer reports an error.
  * @exception NotConnectedException thrown if the connection to the Palm has been or is lost during this method call.
  */

public DLPRecord readNextRecordInCategory(byte dbID, byte category) throws ConduitHandlerException, NotConnectedException {
	try {
		return jHotSync.readNextRecordInCategory(dbID, category);
	} catch (DLPFunctionCallException e) {
		throw new ConduitHandlerException(e.toString(), e);
	}		
} // end-method

// --------------------------------------------------------------------------

/** Reads the record from the specified database that has the specified record index.
  * @param dbID the ID of the database to read from.
  * @param index the index of the record to be read.  This index is a 1-based ordinal denoting the record order within the database.
  * @exception ConduitHandlerException thrown if the underlying DLP protocol layer reports an error.
  * @exception NotConnectedException thrown if the connection to the Palm has been or is lost during this method call.
  * @deprecated this method has been replaced by readRecordByIndex, as it is too easy to incorrectly cast and confuse calls between the overloaded readRecord methods.
  * @see ConduitHandler#readRecordByIndex
  */

public DLPRecord readRecord(byte dbID, char index) throws ConduitHandlerException, NotConnectedException {
	try {
		return jHotSync.readRecord(dbID, index, (char)0, '\uFFFF');
	} catch(DLPFunctionCallException e) {
		throw new ConduitHandlerException(e.toString(), e);
	}
} // end-method

// --------------------------------------------------------------------------

/** Reads the record from the specified database that has the specified record ID.
  * @param dbID the ID of the database to read from.
  * @param recordID the ID number of the record to be read.  Record ID nubmers are unique identifiers for each record.
  * @exception ConduitHandlerException thrown if the underlying DLP protocol layer reports an error.
  * @exception NotConnectedException thrown if the connection to the Palm has been or is lost during this method call.
  * @deprecated this method has been replaced by readRecordByID, as it is too easy to incorrectly cast and confuse calls between the overloaded readRecord methods.
  * @see ConduitHandler#readRecordByID
  */

public DLPRecord readRecord(byte dbID, int recordID) throws ConduitHandlerException, NotConnectedException {
	try {
		return jHotSync.readRecord(dbID, recordID, (char)0, '\uFFFF');
	} catch(DLPFunctionCallException e) {
		throw new ConduitHandlerException(e.toString(), e);
	}
} // end-method

// --------------------------------------------------------------------------

/** Reads the record from the specified database that has the specified record ID.
  * @param dbID the ID of the database to read from.
  * @param recordID the ID number of the record to be read.  Record ID nubmers are unique identifiers for each record.
  * @exception ConduitHandlerException thrown if the underlying DLP protocol layer reports an error.
  * @exception NotConnectedException thrown if the connection to the Palm has been or is lost during this method call.
  */

public DLPRecord readRecordByID(byte dbID, int recordID) throws ConduitHandlerException, NotConnectedException {
	try {
		return jHotSync.readRecord(dbID, recordID, (char)0, '\uFFFF');
	} catch(DLPFunctionCallException e) {
		throw new ConduitHandlerException(e.toString(), e);
	}
} // end-method

// --------------------------------------------------------------------------

/** Reads the record from the specified database that has the specified record index.
  * @param dbID the ID of the database to read from.
  * @param recordIndex the index of the record to be read.  This index is a 1-based ordinal denoting the record order within the database.
  * @exception ConduitHandlerException thrown if the underlying DLP protocol layer reports an error.
  * @exception NotConnectedException thrown if the connection to the Palm has been or is lost during this method call.
  */

public DLPRecord readRecordByIndex(byte dbID, char recordIndex) throws ConduitHandlerException, NotConnectedException {
	try {
		return jHotSync.readRecord(dbID, recordIndex, (char)0, '\uFFFF');
	} catch(DLPFunctionCallException e) {
		throw new ConduitHandlerException(e.toString(), e);
	}
} // end-method

// --------------------------------------------------------------------------

/** Reads the ID list for the records contained within the specified database.
  * This method returns a list of ID numbers contained within the selected database.
  * @param dbID the handle to the open database.
  * @param flags Set to ConduitHandler.READ_ID_LIST_SORT_FLAG to sort the returned record IDs, or 0 otherwise.
  * @param firstRecNum the first record index number to return.  If out of bounds,
  * a ConditHandlerException will be thrown with  DLP_Packet.ERR_NOT_FOUND set.
  * @param maximumEntries the maximum number of entries to return.
  * @exception ConduitHandlerException thrown if the underlying DLP protocol layer reports an error.
  * @exception NotConnectedException thrown if the connection to the Palm has been or is lost during this method call.
  */

public int[] readRecordIDList(byte dbID, byte flags, char firstRecNum, char maximumEntries) throws ConduitHandlerException, NotConnectedException {
	try {
		return jHotSync.readRecordIDList(dbID, flags, firstRecNum, maximumEntries);
	} catch(DLPFunctionCallException e) {
		throw new ConduitHandlerException(e.toString(), e);
	}
} // end-method

// --------------------------------------------------------------------------

/** Reads the resource from the specified database that has the specified resource index.
  * @param dbID the ID of the database to read from.
  * @param resourceIndex the index of the resource to be read.  This index is a 1-based ordinal denoting the resource order within the database.
  * @exception ConduitHandlerException thrown if the underlying DLP protocol layer reports an error.
  * @exception NotConnectedException thrown if the connection to the Palm has been or is lost during this method call.
  * @deprecated this method has been replaced by readResourceByIndex, as it is too easy to incorrectly cast and confuse calls between the overloaded readResource methods.
  * @see ConduitHandler#readResourceByIndex
  */

public DLPResource readResource(byte dbID, char resourceIndex) throws ConduitHandlerException, NotConnectedException {
	try {
		return jHotSync.readResource(dbID, resourceIndex, (char) 0, '\uFFFF');
	} catch (DLPFunctionCallException e) {
		throw new ConduitHandlerException(e.toString(), e);
	}
} // end-method

// --------------------------------------------------------------------------

/** Reads the resource from the specified database that has the specified resource ID.
  * @param dbID the ID of the database to read from.
  * @param type the resource type.
  * @param resourceID the ID number of the resource to be read.  Resource ID numbers are unique identifiers for each resource.
  * @exception ConduitHandlerException thrown if the underlying DLP protocol layer reports an error.
  * @exception NotConnectedException thrown if the connection to the Palm has been or is lost during this method call.
  * @deprecated this method has been replaced by readResourceByID, as it is too easy to incorrectly cast and confuse calls between the overloaded readResource methods.
  * @see ConduitHandler#readResourceByID
  */

public DLPResource readResource(byte dbID, int type, char resourceID) throws ConduitHandlerException, NotConnectedException {
	try {
		return jHotSync.readResource(dbID, type, resourceID, (char)0, '\uFFFF');
	} catch(DLPFunctionCallException e) {
		throw new ConduitHandlerException(e.toString(), e);
	}
} // end-method

// --------------------------------------------------------------------------

/** Reads the resource from the specified database that has the specified resource ID.
  * @param dbID the ID of the database to read from.
  * @param type the resource type.
  * @param resourceID the ID number of the resource to be read.  Resource ID numbers are unique identifiers for each resource.
  * @exception ConduitHandlerException thrown if the underlying DLP protocol layer reports an error.
  * @exception NotConnectedException thrown if the connection to the Palm has been or is lost during this method call.
  */

public DLPResource readResourceByID(byte dbID, int type, char resourceID) throws ConduitHandlerException, NotConnectedException {
	try {
		return jHotSync.readResource(dbID, type, resourceID, (char)0, '\uFFFF');
	} catch(DLPFunctionCallException e) {
		throw new ConduitHandlerException(e.toString(), e);
	}
} // end-method

// --------------------------------------------------------------------------

/** Reads the resource from the specified database that has the specified resource index.
  * @param dbID the ID of the database to read from.
  * @param resourceIndex the index of the resource to be read.  This index is a 1-based ordinal denoting the resource order within the database.
  * @exception ConduitHandlerException thrown if the underlying DLP protocol layer reports an error.
  * @exception NotConnectedException thrown if the connection to the Palm has been or is lost during this method call.
  */

public DLPResource readResourceByIndex(byte dbID, char resourceIndex) throws ConduitHandlerException, NotConnectedException {
	try {
		return jHotSync.readResource(dbID, resourceIndex, (char)0, '\uFFFF');
	} catch(DLPFunctionCallException e) {
		throw new ConduitHandlerException(e.toString(), e);
	}
} // end-method

// --------------------------------------------------------------------------

/** Resets the readNextModifiedRecord counters back to the beginning of the database.
  * Calling this method will reset where the readNextModifiedRecord methods 
  * read records from.  It resets the pointer back to the first modified record
  * in the specified database.
  * @param dbID the handle to the database to reset.
  * @exception ConduitHandlerException thrown if the underlying DLP protocol layer reports an error.
  * @exception NotConnectedException thrown if the connection to the Palm has been or is lost during this method call.
  */

public void resetRecordIndex(byte dbID) throws ConduitHandlerException, NotConnectedException {
	try {
		jHotSync.resetRecordIndex(dbID);
	} catch(DLPFunctionCallException e) {
		throw new ConduitHandlerException(e.toString(), e);
	}
} // end-method

// --------------------------------------------------------------------------

/** Resets all dirty flags in the specified database, and sorts the last sync time to now.
  * Calls to this method will reset all of the modified flags for the specified database.
  * The database last sync time will also be set to the time of this call.
  * @param dbID the handle to the database to reset.
  * @exception ConduitHandlerException thrown if the underlying DLP protocol layer reports an error.
  * @exception NotConnectedException thrown if the connection to the Palm has been or is lost during this method call.
  */

public void resetSyncFlags(byte dbID) throws ConduitHandlerException, NotConnectedException {
	try {
		jHotSync.resetSyncFlags(dbID);
	} catch(DLPFunctionCallException e) {
		throw new ConduitHandlerException(e.toString(), e);
	}
} // end-method

// --------------------------------------------------------------------------

/** Causes the Palm to require a reboot after synchronization completes.
  * Calls to this method will cause the Palm, at the end of sync, to
  * tell the user that their Palm needs to be restarted, providing them
  * with a button to do so.
  * This method should only be called for OS patches and other system-level
  * databases that require a system restart to take effect.
  * @exception ConduitHandlerException thrown if the underlying DLP protocol layer reports an error.
  * @exception NotConnectedException thrown if the connection to the Palm has been or is lost during this method call.
  */

public void resetSystem() throws ConduitHandlerException, NotConnectedException {
	try {
		jHotSync.resetSystem();
	} catch(DLPFunctionCallException e) {
		throw new ConduitHandlerException(e.toString(), e);
	}
} // end-method

// --------------------------------------------------------------------------

/**
 * Sets the Frame handle to use for dialogs.
 * Note that jConduits should <b>not</b> call this method.
 * @param f the Frame object handle.
 */

public static void setFrameHandle(Frame f) {
	frame=f;
} // end-method

// --------------------------------------------------------------------------

/** Displays a text string in the Sync Windows status line.
  * Calls to this method display the specified text in the jSyncManager's
  * Sync Window status line, and also adds the specified text to the
  * jSyncManager's synchronization log.  To post just to the log, please use
  * postToLog(String).
  * @param status the status String to be displayed.
  * @see ConduitHandler#postToLog
  */

public void setStatus(String status) {
	cManager.setStatus(status);
} // end-method

// --------------------------------------------------------------------------

/** Starts the sending of tickle packets.
  * Tickle packets are transmitted to the Palm from the PADP protocol layer
  * in order to prevent timeouts during lengthy operations, and are sent
  * at predetermined intervals until explicitly stopped.
  * This method should be called by jConduit before doing any stenuous
  * operations, such as file IO, which may cause the Palm time out before
  * processing is completed.  Tickle packets should be explicitly stopped
  * before making any other calls to this class.
  * @see ConduitHandler#stopTickles  
  */

public void startTickles() {
	jHotSync.startTickles();
} // end-method

// --------------------------------------------------------------------------

/** Stops the transmission of tickle packets.
  * @see ConduitHandler#startTickles
  */

public void stopTickles() {
	jHotSync.stopTickles();
} // end-method

// --------------------------------------------------------------------------

/** Stores a jConduit property.
  * @see ConduitHandler#getProperty
  */

public void storeProperty(Object key, Object data) {
	hash.put(key, data);
} // end-method

// --------------------------------------------------------------------------

/** Writes an application block to the remote device.
  * This method will write an application block to the specified database.
  * @param dbID the handle to an open database to write the app block to.
  * @param appBlock the application block (as a DLPBlock object) to write.
  * @exception ConduitHandlerException thrown if the underlying DLP protocol layer reports an error.
  * @exception NotConnectedException thrown if the connection to the Palm has been or is lost during this method call.
  */

public void writeApplicationBlock(byte dbID, DLPBlock appBlock) throws ConduitHandlerException, NotConnectedException {
	try {
		jHotSync.writeApplicationBlock(dbID, appBlock);
	} catch(DLPFunctionCallException e) {
		throw new ConduitHandlerException(e.toString(), e);
	}
} // end-method

// --------------------------------------------------------------------------

/** Writes an application block to the remote device.
  * This method will write an application block to the specified database.
  * @param dbID the handle to an open database to write the app block to.
  * @param appBlock the application block (as an array of bytes) to write.
  * @exception ConduitHandlerException thrown if the underlying DLP protocol layer reports an error.
  * @exception NotConnectedException thrown if the connection to the Palm has been or is lost during this method call.
  */

public void writeApplicationBlock(byte dbID, byte appBlock[]) throws ConduitHandlerException, NotConnectedException {
	try {
		jHotSync.writeApplicationBlock(dbID, appBlock);
	} catch(DLPFunctionCallException e) {
		throw new ConduitHandlerException(e.toString(), e);
	}
} // end-method

// --------------------------------------------------------------------------

/** Writes an application preference to the remote device.
  * This method allows for the writing aof application preferences to the remote device.
  * @param creatorID the desired creator ID.
  * @param prefID the desired preference ID.
  * @param flags Set to either ConduitHandler.WRITE_APP_PREF_BACKUP to restore a backed up app preference.
  * Set to 0 otherwise.
  * @param preference the preference to write.
  * @exception jSyncManager.Protocol.DLPFunctionCallException The exception description.
  * @exception ConduitHandlerException thrown if the underlying DLP protocol layer reports an error.
  * @exception NotConnectedException thrown if the connection to the Palm has been or is lost during this method call.
  */

public void writeAppPreference(int creatorID, char prefID, byte flags, DLPAppPreference preference) throws ConduitHandlerException, NotConnectedException {
	try {
		jHotSync.writeAppPreference(creatorID, prefID, flags, preference);
	} catch (DLPFunctionCallException e) {
		throw new ConduitHandlerException(e.toString(), e);
	}
} // end-method

// --------------------------------------------------------------------------

/** Write an entire database to the remote device.
  * Calls to this method allow for the writing of an entire DLPDatabase object to the remote device.
  * @param dbName the DLPDatabase object to write.
  * @exception ConduitHandlerException thrown if the underlying DLP protocol layer reports an error.
  * @exception NotConnectedException thrown if the connection to the Palm has been or is lost during this method call.
  */

public void writeDatabase(DLPDatabase dbName) throws ConduitHandlerException, NotConnectedException {
	byte byte0 = 0;
	DLPDatabase dbName1 = dbName;
	DLPDatabaseInfo dbNameinfo = dbName1.getDatabaseInfo();

	try {
		byte0 = jHotSync.createDatabase((byte)0, dbNameinfo.getCreator(), dbNameinfo.getType(), dbNameinfo.getName(), dbNameinfo.getDatabaseFlags(), (char)dbNameinfo.getVersion());
	} catch(DLPFunctionCallException ex) {
		byte0 = 0;
		try {
			jHotSync.deleteDatabase((byte)0, dbNameinfo.getName());
			byte0 = jHotSync.createDatabase((byte)0, dbNameinfo.getCreator(), dbNameinfo.getType(), dbNameinfo.getName(), dbNameinfo.getDatabaseFlags(), (char)dbNameinfo.getVersion());
		} catch(Throwable ex2) {
			byte0 = 0;
			System.err.println("Unable to write database object! 0");
			throw new ConduitHandlerException("Unable to write database object!", null);
		}
	}

	try {
		if(dbName1.getApplicationBlock() != null) {
			jHotSync.writeApplicationBlock(byte0, dbName1.getApplicationBlock().getData());
		}
		
		if(dbName1.getSortBlock() != null) {
			jHotSync.writeSortBlock(byte0, dbName1.getSortBlock().getData());
		}
		
		if(dbNameinfo.checkDatabaseFlag(' ') | dbNameinfo.getName().equals("NetSync")) {
			jHotSync.resetSystem();
		}

		if(dbNameinfo.checkDatabaseFlag('\001')) {
			for(int i = 0; i < dbName1.getElements(); i++) {
				try {
					DLPResource dlpresource = (DLPResource)dbName1.getElement(i);
					jHotSync.writeResource(byte0, dlpresource.getResourceType(), dlpresource.getResourceID(), dlpresource.getData());
				} catch(Throwable ex) {
					System.err.println("Unable to write database object! 1");
					throw new ConduitHandlerException("Unable to write database object!", null);
				}
			}
		} else {
			for(int j = 0; j < dbName1.getElements(); j++) {
				try {
					DLPRecord dlprecord = (DLPRecord)dbName1.getElement(j);
					jHotSync.writeRecord(byte0, (byte)0, 0, dlprecord.getAttributes(), dlprecord.getCategory(), dlprecord.getData());
				} catch(Throwable ex) {
					System.err.println("Unable to write database object! 2");
					throw new ConduitHandlerException("Unable to write database object!", null);
				}
			}
		}
		jHotSync.closeDatabase(byte0);
	} catch(Throwable ex) {
		try {
			jHotSync.closeDatabase(byte0);
		} catch(Throwable ex2) {}
		System.err.println("Unable to write database object!");
		throw new ConduitHandlerException("Unable to write database object! 3", null);
	}
} // end-method

// --------------------------------------------------------------------------

/** Writes a record to the remote device.
  * This method will write the specified record to the remote device.
  * @param dbID the open database handle to write to.
  * @param flags the record writing flags.  See DLPRecord for valid flags.
  * @param recordID the ID of the record to be written.
  * Set to 0 to allow the remote device to assign a suitable ID number.
  * @param attributes the record attributes.  See DLPRecord for valid attributes.
  * @see org.jSyncManager.API.Protocol.Util.DLPRecord#ARCHIVED
  * @see org.jSyncManager.API.Protocol.Util.DLPRecord#DELETED 
  * @see org.jSyncManager.API.Protocol.Util.DLPRecord#DIRTY
  * @see org.jSyncManager.API.Protocol.Util.DLPRecord#SECRET
  * @param category the category ID to write to.
  * @param data the record data to be written.
  * @exception ConduitHandlerException thrown if the underlying DLP protocol layer reports an error.
  * @exception NotConnectedException thrown if the connection to the Palm has been or is lost during this method call.
  * @see org.jSyncManager.API.Protocol.Util.DLPRecord
  * @return the records ID number.
  */

public int writeRecord(byte dbID, byte flags, int recordID, byte attributes, byte category, byte data[]) throws ConduitHandlerException, NotConnectedException {
	try {
		return jHotSync.writeRecord(dbID, flags, recordID, attributes, category, data);
	} catch(DLPFunctionCallException e) {
		throw new ConduitHandlerException(e.toString(), e);
	}
} // end-method

// --------------------------------------------------------------------------

/** Writes a record to the remote device.
  * This method will write the specified record to the remote device.
  * @param dbID the open database handle to write to.
  * @param flags the record writing flags.  See DLPRecord for valid flags.
  * @see org.jSyncManager.API.Protocol.Util.DLPRecord#ARCHIVED
  * @see org.jSyncManager.API.Protocol.Util.DLPRecord#DELETED 
  * @see org.jSyncManager.API.Protocol.Util.DLPRecord#DIRTY
  * @see org.jSyncManager.API.Protocol.Util.DLPRecord#SECRET
  * @param record the DLPRecord object to write.
  * @exception ConduitHandlerException thrown if the underlying DLP protocol layer reports an error.
  * @exception NotConnectedException thrown if the connection to the Palm has been or is lost during this method call.
  * @see org.jSyncManager.API.Protocol.Util.DLPRecord
  */

public int writeRecord(byte dbID, byte flags, DLPRecord record) throws ConduitHandlerException, NotConnectedException {
	try {
		return jHotSync.writeRecord(dbID, flags, record);
	} catch(DLPFunctionCallException e) {
		throw new ConduitHandlerException(e.toString(), e);
	}
} // end-method

// --------------------------------------------------------------------------

/** Writes a resource to the remote device.
  * This method will write the specified resource to the remote device.
  * @param dbID the open database handle to write to.
  * @param type the resource type buing written.
  * @param resourceID the ID of the resource to be written.
  * Set to 0 to allow the remote device to assign a suitable ID number.
  * @param data the byte array containing the resource data to be written.
  * @exception ConduitHandlerException thrown if the underlying DLP protocol layer reports an error.
  * @exception NotConnectedException thrown if the connection to the Palm has been or is lost during this method call.
  * @see org.jSyncManager.API.Protocol.Util.DLPResource
  */

public void writeResource(byte dbID, int type, char resourceID, byte data[]) throws ConduitHandlerException, NotConnectedException {
	try {
		jHotSync.writeResource(dbID, type, resourceID, data);
	} catch(DLPFunctionCallException e) {
		throw new ConduitHandlerException(e.toString(), e);
	}
} // end-method

// --------------------------------------------------------------------------

/** Writes a resource to the remote device.
  * This method will write the specified resource to the remote device.
  * @param dbID the open database handle to write to.
  * @param resource the DLPResource object to write.
  * @exception ConduitHandlerException thrown if the underlying DLP protocol layer reports an error.
  * @exception NotConnectedException thrown if the connection to the Palm has been or is lost during this method call.
  * @see org.jSyncManager.API.Protocol.Util.DLPResource
  */

public void writeResource(byte dbID, DLPResource resource) throws ConduitHandlerException, NotConnectedException {
	try {
		jHotSync.writeResource(dbID, resource);
	} catch(DLPFunctionCallException e) {
		throw new ConduitHandlerException(e.toString(), e);
	}
} // end-method

// --------------------------------------------------------------------------

/** Writes an sort block to the remote device.
  * This method will write an sort block to the specified database.
  * @param dbID the handle to an open database to write the sort block to.
  * @param sortBlock the sort block (as a DLPBlock object) to write.
  * @exception ConduitHandlerException thrown if the underlying DLP protocol layer reports an error.
  * @exception NotConnectedException thrown if the connection to the Palm has been or is lost during this method call.
  */

public void writeSortBlock(byte dbID, DLPBlock sortBlock) throws ConduitHandlerException, NotConnectedException {
	try {
		jHotSync.writeSortBlock(dbID, sortBlock);
	} catch(DLPFunctionCallException e) {
		throw new ConduitHandlerException(e.toString(), e);
	}
} // end-method

// --------------------------------------------------------------------------

/** Writes an sort block to the remote device.
  * This method will write an sort block to the specified database.
  * @param dbID the handle to an open database to write the sort block to.
  * @param sortBlock the sort block (as an array of bytes) to write.
  * @exception ConduitHandlerException thrown if the underlying DLP protocol layer reports an error.
  * @exception NotConnectedException thrown if the connection to the Palm has been or is lost during this method call.
  */

public void writeSortBlock(byte dbID, byte sortBlock[]) throws ConduitHandlerException, NotConnectedException {
	try {
		jHotSync.writeSortBlock(dbID, sortBlock);
	} catch(DLPFunctionCallException e) {
		throw new ConduitHandlerException(e.toString(), e);
	}
} // end-method

// --------------------------------------------------------------------------

/** Retreives the handhelds serial number.
  * This method uses RPC to read the serial number of the handheld device.
  * Note that this function may not work on all handheld devices.
  * @return a String containing the serial number information.
  * @exception ConduitHandlerException thrown if the underlying DLP protocol layer reports an error.
  * @exception NotConnectedException thrown if the connection to the Palm has been or is lost during this method call.
  */

public String getDeviceSerialNumber() throws ConduitHandlerException, NotConnectedException {

   // Check to see if the Queries database is available
   if (hasDatabase("Queries")) {
      byte dbID = openDatabase("Queries", DLPDatabase.READ_MODE);
      DLPRecord rec = readRecordByIndex(dbID, (char)2);
      closeDatabase(dbID);
      
      byte[] ret = new byte[12];
      System.arraycopy(rec.getData(), 14, ret, 0, 12);
         
      return new String(ret);
   } else if (System.getProperty("jsyncman.enable_rpc_snum")!=null && System.getProperty("jsyncman.enable_rpc_snum").toLowerCase().equals("true")) {
      // Try to get the serial number using RPC
      byte[] param0 = { (byte)0x00, (byte)0x00, (byte)0x00, (byte)0x0C };
      byte[] param1 = { (byte)0x10, (byte)0x00, (byte)0x80, (byte)0x06 };
      byte[] param2 = { (byte)0x9F, (byte)0x6D, (byte)0x00, (byte)0x40,
                        (byte)0xB8, (byte)0x24, (byte)0x01, (byte)0x40,
                        (byte)0x0B, (byte)0x00, (byte)0x00, (byte)0x00 };

      RPCPacket pkt = new RPCPacket((byte)0, (char)0xA026, 0, 0);
      pkt.addParameter((byte)0, param0);
      pkt.addParameter((byte)0, param1);
      pkt.addParameter((byte)1, param2);

      try {
         RPCPacket ret=jHotSync.processRPC(pkt);
         // Parameter 2 has what we requested.
         return new String(ret.getParamData(2));
      } catch(DLPFunctionCallException e) {
         throw new ConduitHandlerException(e.toString(), e);
      } // end-catch
   } // end-if
   return null;
} // end-method

// --------------------------------------------------------------------------

/** Reads the specified feature from the handheld. 
  * Features are used to store short application-specific data from the handheld.
  * Features are stored as a 4-byte value, and are identified by a creator ID and a feature number.
  * @param creator the creator ID, expressed as an integer.
  * @param featureNum the feature number to be read.
  * @return the requested feature value.
  * @exception ConduitHandlerException thrown if the underlying DLP protocol layer reports an error.
  * @exception NotConnectedException thrown if the connection to the Palm has been or is lost during this method call.
  */
public int readFeature(int creator, char featureNum) throws ConduitHandlerException, NotConnectedException {
	try {
		return jHotSync.readFeature(creator, featureNum);
	} catch(DLPFunctionCallException e) {
		throw new ConduitHandlerException(e.toString(), e);
	}
} // end-method

// --------------------------------------------------------------------------

/** Reads the specified feature from the handheld. 
  * Features are used to store short application-specific data from the handheld.
  * Features are stored as a 4-byte value, and are identified by a creator ID and a feature number.
  * @param creator the 4-character creator ID, expressed as a String.
  * @param featureNum the feature number to be read.
  * @return the requested feature value.
  * @exception ConduitHandlerException thrown if the underlying DLP protocol layer reports an error.
  * @exception NotConnectedException thrown if the connection to the Palm has been or is lost during this method call.
  */
public int readFeature(String creator, char featureNum) throws ConduitHandlerException, NotConnectedException {
   byte[] creatorIDBytes=creator.getBytes();
   int creatorID = (creatorIDBytes[0]<<24) | (creatorIDBytes[1]<<16) | (creatorIDBytes[2]<<8) | (creatorIDBytes[3]);
   return readFeature(creatorID, featureNum);
} // end-method

// --------------------------------------------------------------------------

/** Opens a VFS file.
  * @param volRef the volume reference to open the file from.
  * @param openMode the open mode flags for the file.
  * @param pathString the path and filename of the file to open.
  * @return the file reference to the opened file.
  * @exception ConduitHandlerException thrown if the underlying DLP protocol layer reports an error.
  * @exception NotConnectedException thrown if the connection to the Palm has been or is lost during this method call.
  */
public FileReference openVFSFile(VolumeReference volRef, char openMode, String pathString) throws ConduitHandlerException, NotConnectedException {
	try {
		return jHotSync.openVFSFile(volRef, openMode, pathString);
	} catch(DLPFunctionCallException e) {
		throw new ConduitHandlerException(e.toString(), e);
	}
} // end-method

// --------------------------------------------------------------------------

/** Sets the specified information for a database.
  * @param dbID the database ID handle of the database to modify.
  * @param clearFlags a set of flags to denote which fields should be cleared.
  * @param setFlags a set of flags to denote which flags should be set.
  * @param dbVersion the new database version.
  * @param creationDate the new creation date for the database.
  * @param modifiedDate the new modification date for the database.
  * @param backupDate the new backup date for the database.
  * @param dbTypeID the databases new type ID.
  * @param dbCreator the new creator for the database.
  * @param dbName the new name for the database.
  * @exception ConduitHandlerException thrown if the underlying DLP protocol layer reports an error.
  * @exception NotConnectedException thrown if the connection to the Palm has been or is lost during this method call.
  */
public void setDatabaseInfo(byte dbID, char clearFlags, char setFlags, char dbVersion, DLP_Date creationDate, DLP_Date modifiedDate, DLP_Date backupDate, int dbTypeID, int dbCreator, String dbName) throws ConduitHandlerException, NotConnectedException {
	try {
		jHotSync.setDatabaseInfo(dbID, clearFlags, setFlags, dbVersion, creationDate, modifiedDate, backupDate, dbTypeID, dbCreator, dbName);
	} catch(DLPFunctionCallException e) {
		throw new ConduitHandlerException(e.toString(), e);
	}
} // end-method

// --------------------------------------------------------------------------

/** Finds the specified database by name.
  * Note that you should generally pass in at least the flag DLPFindDBResponse.GET_ATTRIBUTES_FLAG
  * in order to get information on the database.  Otherwise you'lll get null if the database
  * exists, and a ConduitHandlerException with a DLP_Packet.ERR_NOT_FOUND code if it isn't.
  * @param flags the search flags to use.
  * @param cardNumber the card number to search on.
  * @param dbName the name of the database to find.
  * @return the handhelds search results object.
  * @exception ConduitHandlerException thrown if the underlying DLP protocol layer reports an error.
  * @exception NotConnectedException thrown if the connection to the Palm has been or is lost during this method call.
  */
public DLPFindDBResponse findDatabaseByName(byte flags, byte cardNumber, String dbName) throws ConduitHandlerException, NotConnectedException {
	try {
		return jHotSync.findDatabaseByName(flags, cardNumber, dbName);
	} catch(DLPFunctionCallException e) {
		throw new ConduitHandlerException(e.toString(), e);
	}
} // end-method

// --------------------------------------------------------------------------

/** Finds information on a database using its open database handle.
  * @param flags the search flags to use.
  * @param dbID the open database handle to query.
  * @return the handhelds search results object.
  * @exception ConduitHandlerException thrown if the underlying DLP protocol layer reports an error.
  * @exception NotConnectedException thrown if the connection to the Palm has been or is lost during this method call.
  */
public DLPFindDBResponse findDatabaseByOpenHandle(byte flags, byte dbID) throws ConduitHandlerException, NotConnectedException {
	try {
		return jHotSync.findDatabaseByOpenHandle(flags, dbID);
	} catch(DLPFunctionCallException e) {
		throw new ConduitHandlerException(e.toString(), e);
	}
} // end-method

// --------------------------------------------------------------------------

/** Finds a database based on its creator information.
  * @param flags the search flags to use.
  * @param searchFlags the search flags to use.
  * @param type the type information for the database to find.
  * @param creator the creator ID of the database to find.
  * @return the handhelds search results object.
  * @exception ConduitHandlerException thrown if the underlying DLP protocol layer reports an error.
  * @exception NotConnectedException thrown if the connection to the Palm has been or is lost during this method call.
  */
public DLPFindDBResponse findDatabaseByCreator(byte flags, byte searchFlags, int type, int creator) throws ConduitHandlerException, NotConnectedException {
	try {
		return jHotSync.findDatabaseByCreator(flags, searchFlags, type, creator);
	} catch(DLPFunctionCallException e) {
		throw new ConduitHandlerException(e.toString(), e);
	}
} // end-method

// --------------------------------------------------------------------------

/** Finds a database based on its creator information.
  * @param flags the search flags to use.
  * @param searchFlags the search flags to use.
  * @param type the type information for the database to find.
  * @param creator the creator ID of the database to find.
  * @return the handhelds search results object.
  * @exception ConduitHandlerException thrown if the underlying DLP protocol layer reports an error.
  * @exception NotConnectedException thrown if the connection to the Palm has been or is lost during this method call.
  */
public DLPFindDBResponse findDatabaseByCreator(byte flags, byte searchFlags, String type, String creator) throws ConduitHandlerException, NotConnectedException {
   byte[] typeBytes=type.getBytes();
   int typeInt = (typeBytes[0]<<24) | (typeBytes[1]<<16) | (typeBytes[2]<<8) | (typeBytes[3]);

   byte[] creatorIDBytes=creator.getBytes();
   int creatorID = (creatorIDBytes[0]<<24) | (creatorIDBytes[1]<<16) | (creatorIDBytes[2]<<8) | (creatorIDBytes[3]);
   try {
      return jHotSync.findDatabaseByCreator(flags, searchFlags, typeInt, creatorID);
	} catch(DLPFunctionCallException e) {
		throw new ConduitHandlerException(e.toString(), e);
	}
} // end-method

// --------------------------------------------------------------------------

/** Retrieves a list of the slot reference IDs present on this device.
  * To query the number of slots, use returnedValue.length.
  * @return a list of the slot reference IDs present on this device.
  * @exception ConduitHandlerException thrown if the underlying DLP protocol layer reports an error.
  * @exception NotConnectedException thrown if the connection to the Palm has been or is lost during this method call.
  */
public SlotReference[] getExpansionSlotEnumeration() throws ConduitHandlerException, NotConnectedException {
   try {
      return jHotSync.getSlotEnumeration();
	} catch(DLPFunctionCallException e) {
		throw new ConduitHandlerException(e.toString(), e);
	}
} // end-method

// --------------------------------------------------------------------------

/** Tests to see wether a card is present in the specified expansion slot.
  * @param slotRef the expansion slot reference to test.
  * @return <B>true</B> if a card is present, <B>false</B> otherwise.
  * @exception ConduitHandlerException thrown if the underlying DLP protocol layer reports an error.
  * @exception NotConnectedException thrown if the connection to the Palm has been or is lost during this method call.
  */
public boolean isExpansionCardPresent(SlotReference slotRef) throws ConduitHandlerException, NotConnectedException {
   try {
      return jHotSync.isExpansionCardPresent(slotRef);
	} catch(DLPFunctionCallException e) {
		throw new ConduitHandlerException(e.toString(), e);
	}
} // end-method

// --------------------------------------------------------------------------

/** Reads the information for the specified expansion card.
  * @param slotRef the expansion slot reference to query.
  * @return the information for the specified expansion card.
  * @exception ConduitHandlerException thrown if the underlying DLP protocol layer reports an error.
  * @exception NotConnectedException thrown if the connection to the Palm has been or is lost during this method call.
  */
public DLPExpansionCardInfo getExpansionCardInfo(SlotReference slotRef) throws ConduitHandlerException, NotConnectedException {
   try {
      return jHotSync.getExpansionCardInfo(slotRef);
	} catch(DLPFunctionCallException e) {
		throw new ConduitHandlerException(e.toString(), e);
	}
} // end-method

// --------------------------------------------------------------------------

/** VFS File custom control method.
  * Calls to this method will make the corresponding custom control calls to the handhelds
  * VFS Manager filesystem API.
  * @param fsCreator the fsCreator value.
  * @param apiCreator the apiCreator value.
  * @param apiSelector the API Selector
  * @param buffer the data to transmit with this request.
  * @return an array of char containing the returned data.
  * @exception ConduitHandlerException thrown if the underlying DLP protocol layer reports an error.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */
public char[] makeVFSCustomControlRequest(int fsCreator, int apiCreator, char apiSelector, char[] buffer) throws ConduitHandlerException, NotConnectedException {
   try {
      return jHotSync.makeVFSCustomControlRequest(fsCreator, apiCreator, apiSelector, buffer);
   } catch (DLPFunctionCallException e) {
		throw new ConduitHandlerException(e.toString(), e);
	}
} // end-method

// --------------------------------------------------------------------------

/** Retrieves the VFS Default Directory.
  * @param volRef the volume reference number of the volume to query.
  * @param fileType a String containing the file type information.
  * @return the default directory for the specified volume and filetype.
  * @exception ConduitHandlerException thrown if the underlying DLP protocol layer reports an error.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */  
public String getVFSDefaultDirectory(VolumeReference volRef, String fileType) throws ConduitHandlerException, NotConnectedException {
   try {
      return jHotSync.getVFSDefaultDirectory(volRef, fileType);
   } catch (DLPFunctionCallException e) {
		throw new ConduitHandlerException(e.toString(), e);
	}
} // end-method

// --------------------------------------------------------------------------

/** Creates a file on the specified VFS volume.
  * @param volRef the volume reference number of the volume to query.
  * @param filename a String containing the files path and filename.
  * @exception ConduitHandlerException thrown if the underlying DLP protocol layer reports an error.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */  
public void createVFSFile(VolumeReference volRef, String filename) throws ConduitHandlerException, NotConnectedException {
   try {
      jHotSync.createVFSFile(volRef, filename);
   } catch (DLPFunctionCallException e) {
		throw new ConduitHandlerException(e.toString(), e);
	}
} // end-method

// --------------------------------------------------------------------------

/** Closes the specified file reference on a VFS volume.
  * @param file the file reference of the file to close.
  * @exception ConduitHandlerException thrown if the underlying DLP protocol layer reports an error.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */  
public void closeVFSFile(FileReference file) throws ConduitHandlerException, NotConnectedException {
   try {
      jHotSync.closeVFSFile(file);
   } catch (DLPFunctionCallException e) {
		throw new ConduitHandlerException(e.toString(), e);
	}
} // end-method

// --------------------------------------------------------------------------

/** Imports a handheld database from a file on a VFS filesystem.
  * Calling this method will take a PRC or PDB file on a VFS volume, and will install it as a
  * handheld database.
  * @param volRef the volume reference number of the volume to query.
  * @param filename a String containing the files path and filename.
  * @exception ConduitHandlerException thrown if the underlying DLP protocol layer reports an error.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */  
public ImportDBFromVFSFileResponse importDatabaseFromVFSFile(VolumeReference volRef, String filename) throws ConduitHandlerException, NotConnectedException {
   try {
      return jHotSync.importDatabaseFromVFSFile(volRef, filename);
   } catch (DLPFunctionCallException e) {
		throw new ConduitHandlerException(e.toString(), e);
	}   
} // end-method

// --------------------------------------------------------------------------

/** Exports a handheld database to a file on a VFS filesystem.
  * Calling this method will take a handheld database, and will then save it to a VFS filesystem
  * as a PRC or PDB file.
  * @param volRef the volume reference number of the volume to query.
  * @param cardNum the card number the database resides on.
  * @param dbID the databases ID number.
  * @param filename a String containing the files path and filename.
  * @exception ConduitHandlerException thrown if the underlying DLP protocol layer reports an error.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */  
public void exportDatabaseToVFSFile(VolumeReference volRef, char cardNum, int dbID, String filename) throws ConduitHandlerException, NotConnectedException {
   try {
      jHotSync.exportDatabaseToVFSFile(volRef, cardNum, dbID, filename);
   } catch (DLPFunctionCallException e) {
		throw new ConduitHandlerException(e.toString(), e);
	}   
} // end-method

// --------------------------------------------------------------------------

/** Deletes the specified file from a VFS filesystem.
  * @param volRef the volume reference number of the volume to delete from.
  * @param filename a String containing the files path and filename.
  * @exception ConduitHandlerException thrown if the underlying DLP protocol layer reports an error.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */  
public void deleteVFSFile(VolumeReference volRef, String filename) throws ConduitHandlerException, NotConnectedException {
   try {
      jHotSync.deleteVFSFile(volRef, filename);
   } catch (DLPFunctionCallException e) {
		throw new ConduitHandlerException(e.toString(), e);
	}   
} // end-method

// --------------------------------------------------------------------------

/** Rennames the specified VFS file to the newly specified name.
  * @param volRef the volume reference number of the volume to delete from.
  * @param oldFilename a String containing the name of the file to be renamed.
  * @param newFilename a String containing the new name for the file.
  * @exception ConduitHandlerException thrown if the underlying DLP protocol layer reports an error.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */  
public void renameVFSFile(VolumeReference volRef, String oldFilename, String newFilename) throws ConduitHandlerException, NotConnectedException {
   try {
      jHotSync.renameVFSFile(volRef, oldFilename, newFilename);
   } catch (DLPFunctionCallException e) {
		throw new ConduitHandlerException(e.toString(), e);
	}   
} // end-method

// --------------------------------------------------------------------------

/** Retrieves the location of the file pointer in the specified VFS file.
  * @param file the file reference of the file to query.
  * @return an integer containing the value for the specified files current I/O position pointer.
  * @exception ConduitHandlerException thrown if the underlying DLP protocol layer reports an error.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */
public int queryVFSFilePosition(FileReference file) throws ConduitHandlerException, NotConnectedException {
   try {
      return jHotSync.queryVFSFilePosition(file);
   } catch (DLPFunctionCallException e) {
		throw new ConduitHandlerException(e.toString(), e);
	}   
} // end-method

// --------------------------------------------------------------------------

/** Resizes the specified file to the specified new size in bytes.
  * @param file the file reference of the file to resize.
  * @param newSize the new size of the file.
  * @exception ConduitHandlerException thrown if the underlying DLP protocol layer reports an error.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */
public void resizeVFSFile(FileReference file, int newSize) throws ConduitHandlerException, NotConnectedException {
   try {
      jHotSync.resizeVFSFile(file, newSize);
   } catch (DLPFunctionCallException e) {
		throw new ConduitHandlerException(e.toString(), e);
	}   
} // end-method

// --------------------------------------------------------------------------

/** Retrieves the file attributes for the specified file.
  * @param file the file reference of the file to query.
  * @return an integer containing the files attributes bitmap.
  * @exception ConduitHandlerException thrown if the underlying DLP protocol layer reports an error.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */
public int queryVFSFileAttributes(FileReference file) throws ConduitHandlerException, NotConnectedException {
   try {
      return jHotSync.queryVFSFileAttributes(file);
   } catch (DLPFunctionCallException e) {
		throw new ConduitHandlerException(e.toString(), e);
	}   
} // end-method

// --------------------------------------------------------------------------

/** Sets the atttributes for the specified file
  * @param file the file reference of the file to set the attributes for.
  * @param attributes the new file attributes bitmap.
  * @exception ConduitHandlerException thrown if the underlying DLP protocol layer reports an error.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */
public void setVFSFileAttributes(FileReference file, int attributes) throws ConduitHandlerException, NotConnectedException {
   try {
      jHotSync.setVFSFileAttributes(file, attributes);
   } catch (DLPFunctionCallException e) {
		throw new ConduitHandlerException(e.toString(), e);
	}   
} // end-method

// --------------------------------------------------------------------------

/** Retrieves the size of the specified file.
  * @param file the file reference of the file to query.
  * @return an integer containing the requested file size.
  * @exception ConduitHandlerException thrown if the underlying DLP protocol layer reports an error.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */
public int getVFSFileSize(FileReference file) throws ConduitHandlerException, NotConnectedException {
   try {
      return jHotSync.getVFSFileSize(file);
   } catch (DLPFunctionCallException e) {
		throw new ConduitHandlerException(e.toString(), e);
	}   
} // end-method

// --------------------------------------------------------------------------

/** Creates the specified directory on the specified VFS volume.
  * @param volRef the volume reference number of the volume to create the directory onto.
  * @param pathname a String containing the directory's path.
  * @exception ConduitHandlerException thrown if the underlying DLP protocol layer reports an error.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */  
public void createVFSDirectory(VolumeReference volRef, String pathname) throws ConduitHandlerException, NotConnectedException {
   try {
      jHotSync.createVFSDirectory(volRef, pathname);
   } catch (DLPFunctionCallException e) {
		throw new ConduitHandlerException(e.toString(), e);
	}   
} // end-method

// --------------------------------------------------------------------------

/** Enumerates all the VFS volumes available on the system.
  * @return a char array containing all of the available VFS volumes on the handheld device.
  * @exception ConduitHandlerException thrown if the underlying DLP protocol layer reports an error.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */
public VolumeReference[] enumerateVFSVolumes() throws ConduitHandlerException, NotConnectedException {
   try {
      return jHotSync.enumerateVFSVolumes();
   } catch (DLPFunctionCallException e) {
		throw new ConduitHandlerException(e.toString(), e);
	}   
} // end-method

// --------------------------------------------------------------------------

/** Retrieves the VFS Volume label.
  * @param volRef the volume reference number of the volume to query.
  * @return the volume label for the specified VFS volume.
  * @exception ConduitHandlerException thrown if the underlying DLP protocol layer reports an error.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */  
public String getVFSVolumeLabel(VolumeReference volRef) throws ConduitHandlerException, NotConnectedException {
   try {
      return jHotSync.getVFSVolumeLabel(volRef);
   } catch (DLPFunctionCallException e) {
		throw new ConduitHandlerException(e.toString(), e);
	}   
} // end-method

// --------------------------------------------------------------------------

/** Sets the volume label for the specified VFS Volume.
  * @param volRef the volume reference number of the volume to query.
  * @param newLabel the new label to use on the specified volume.
  * @exception ConduitHandlerException thrown if the underlying DLP protocol layer reports an error.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */  
public void setVFSVolumeLabel(VolumeReference volRef, String newLabel) throws ConduitHandlerException, NotConnectedException {
   try {
      jHotSync.setVFSVolumeLabel(volRef, newLabel);
   } catch (DLPFunctionCallException e) {
		throw new ConduitHandlerException(e.toString(), e);
	}   
} // end-method

// --------------------------------------------------------------------------

/** Retrieves a file date for the specified file.
  * This method can return three possible file dates:  the creation date, modified date, and last accessed date.
  * To specify which to return, use one of the VFS date constants in the DLP_Date class.
  * @see org.jSyncManager.API.Protocol.Util.DLP_Date
  * @param file the file reference of the file to query.
  * @param dateType the date type to return.
  * @return a Calendar object containing the requested date data.
  * @exception ConduitHandlerException thrown if the underlying DLP protocol layer reports an error.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */
public Calendar getVFSFileDate(FileReference file, char dateType) throws ConduitHandlerException, NotConnectedException {
   try {
      return DLP_Date.seconds2Calendar(jHotSync.getVFSFileDate(file, dateType));
   } catch (DLPFunctionCallException e) {
		throw new ConduitHandlerException(e.toString(), e);
	}   
} // end-method

// --------------------------------------------------------------------------

/** Sets the specified date for the specified file.
  * This method can set three possible file dates:  the creation date, modified date, and last accessed date.
  * To specify which to set, use one of the VFS date constants in the DLP_Date class.
  * @see org.jSyncManager.API.Protocol.Util.DLP_Date
  * @param file the file reference of the file to query.
  * @param dateType the date type to be set.
  * @param newValue the new value for the specified date.
  * @exception ConduitHandlerException thrown if the underlying DLP protocol layer reports an error.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */
public void setVFSFileDate(FileReference file, char dateType, Calendar newValue) throws ConduitHandlerException, NotConnectedException {
   try {
      jHotSync.setVFSFileDate(file, dateType, new DLP_Date(newValue).convertToSeconds());
   } catch (DLPFunctionCallException e) {
		throw new ConduitHandlerException(e.toString(), e);
	} catch (InvalidDLPDateException e1) {
      throw new ConduitHandlerException(e1.toString(), null);
   } // end-catch
} // end-method

// --------------------------------------------------------------------------

/** Formats the specified VFS volume.
  * @param mountParams the mount parameters to use to do the formatting.
  * @exception ConduitHandlerException thrown if the underlying DLP protocol layer reports an error.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */  
public void formatVFSVolume(MountParameters mountParams) throws ConduitHandlerException, NotConnectedException {
   try {
      jHotSync.formatVFSVolume((char)0, (byte)0, mountParams);
   } catch (DLPFunctionCallException e) {
		throw new ConduitHandlerException(e.toString(), e);
   } // end-catch
} // end-method

// --------------------------------------------------------------------------

/** Determines wether or not the given file reference's pointer is at the End Of File (EOF).
  * @param file the file reference of the file to query.
  * @return <B>true</B> if we're at the end-of-file, <B>false</B> otherwise.
  * @exception ConduitHandlerException thrown if the underlying DLP protocol layer reports an error.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */
public boolean isVFSFileAtEOF(FileReference file) throws ConduitHandlerException, NotConnectedException {
   try {
      return jHotSync.isVFSFileAtEOF(file);
   } catch (DLPFunctionCallException e) {
		throw new ConduitHandlerException(e.toString(), e);
   } // end-catch
} // end-method

// --------------------------------------------------------------------------

/** Reads the specified number of bytes from a VFS file.
  * @param file the file reference to read from.
  * @param numBytes the number of bytes to be read.
  * @return an array of bytes containing the read data.
  * @exception ConduitHandlerException thrown if the underlying DLP protocol layer reports an error.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */
public byte[] readVFSFile(FileReference file, int numBytes)  throws ConduitHandlerException, NotConnectedException {
   try {
      return jHotSync.readVFSFile(file, numBytes);
   } catch (DLPFunctionCallException e) {
		throw new ConduitHandlerException(e.toString(), e);
   } // end-catch
} // end-method

// --------------------------------------------------------------------------

/** Reads the specified number of bytes from a VFS file, and outputs it to a stream.
  * This method is less memory intensive than readVFSFile for large files.
  * @param file the file reference to read from.
  * @param numBytes the number of bytes to be read.
  * @param out the OutputStream object to write the data to.
  * @exception ConduitHandlerException thrown if the underlying DLP protocol layer reports an error.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */
public int readVFSFileToStream(FileReference file, int numBytes, OutputStream out)  throws ConduitHandlerException, NotConnectedException {
   try {
      return jHotSync.readVFSFileToStream(file, numBytes, out);
   } catch (DLPFunctionCallException e) {
		throw new ConduitHandlerException(e.toString(), e);
   } // end-catch
} // end-method

// --------------------------------------------------------------------------

/** Write the specified data to a VFS file.
  * @param file the file reference to write to.
  * @param data the data to be written.
  * @exception ConduitHandlerException thrown if the underlying DLP protocol layer reports an error.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */
public int writeVFSFile(FileReference file, byte[] data)  throws ConduitHandlerException, NotConnectedException {
   try {
      return jHotSync.writeVFSFile(file, data);
   } catch (DLPFunctionCallException e) {
		throw new ConduitHandlerException(e.toString(), e);
   } // end-catch
} // end-method

// --------------------------------------------------------------------------

/** Seeks to the specified position in the specified VFS file.
  * @param file the file reference to seek in.
  * @param origin the location to seek from.
  * @see org.jSyncManager.API.Protocol.Util.VFS.FileReference#SEEK_ORIGIN_BEGINNING
  * @see org.jSyncManager.API.Protocol.Util.VFS.FileReference#SEEK_ORIGIN_CURRENT_POSITION
  * @see org.jSyncManager.API.Protocol.Util.VFS.FileReference#SEEK_ORIGIN_END
  * @param offset the offset to seek to (may be negative).
  * @exception ConduitHandlerException thrown if the underlying DLP protocol layer reports an error.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */
public void seekVFSFile(FileReference file, char origin, int offset)  throws ConduitHandlerException, NotConnectedException {
   try {
      jHotSync.seekVFSFile(file, origin, offset);
   } catch (DLPFunctionCallException e) {
		throw new ConduitHandlerException(e.toString(), e);
   } // end-catch
} // end-method

// --------------------------------------------------------------------------

/** Write the specified data stream to a VFS file.
  * @param file the file reference to write to.
  * @param stream the data stream to be written from.
  * @param length the number of bytes to be written.
  * @return the response from the handheld write proccess.
  * @exception ConduitHandlerException thrown if the underlying DLP protocol layer reports an error.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */
public int writeVFSFileFromStream(FileReference file, InputStream stream, int length)  throws ConduitHandlerException, NotConnectedException {
   try {
      return jHotSync.writeVFSFileFromStream(file, stream, length);
   } catch (DLPFunctionCallException e) {
		throw new ConduitHandlerException(e.toString(), e);
   } // end-catch
} // end-method

// --------------------------------------------------------------------------

/** Retrieves an enumeration of the entries in the specified directory.
  * @param file the file reference of the directory to enumerate.
  * @param iterator the directory entry iterator (pass 0 to start the enumeration).
  * @return the enumeration of the directory entries.
  * @exception ConduitHandlerException thrown if the underlying DLP protocol layer reports an error.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */
public DirectoryEntryEnumeration enumerateDirectory(FileReference file, int iterator)  throws ConduitHandlerException, NotConnectedException {
   try {
      return jHotSync.enumerateDirectory(file, iterator);
   } catch (DLPFunctionCallException e) {
		throw new ConduitHandlerException(e.toString(), e);
   } // end-catch
} // end-method

// --------------------------------------------------------------------------

/** Retrieves the volume information for the specified volume.
  * @param volRef the volume reference to query.
  * @return the VolumeInfo object for this volume.
  * @exception ConduitHandlerException thrown if the underlying DLP protocol layer reports an error.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */
public VolumeInfo getVFSVolumeInfo(VolumeReference volRef)  throws ConduitHandlerException, NotConnectedException {
   try {
      return jHotSync.getVFSVolumeInfo(volRef);
   } catch (DLPFunctionCallException e) {
		throw new ConduitHandlerException(e.toString(), e);
   } // end-catch
} // end-method

// --------------------------------------------------------------------------

/** Retrieves the volume size information for the specified volume.
  * @param volRef the volume reference to query.
  * @return the VolumeSize object for this volume.
  * @exception ConduitHandlerException thrown if the underlying DLP protocol layer reports an error.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */
public VolumeSize getVFSVolumeSize(VolumeReference volRef)  throws ConduitHandlerException, NotConnectedException {
   try {
      return jHotSync.getVFSVolumeSize(volRef);
   } catch (DLPFunctionCallException e) {
		throw new ConduitHandlerException(e.toString(), e);
   } // end-catch
} // end-method

// --------------------------------------------------------------------------

/** Write the specified data stream to a VFS file.
  * This method will write the supplied data stream as a series of 1KB packets.
  * This is convienent if you don't know the length of the data in the stream beforehand,
  * however it is somewhat slower due to all of the extra protocol handler packet overhead.
  * @param file the file reference to write to.
  * @param stream the data stream to be written from.
  * @return the response from the handheld write proccess.
  * @exception ConduitHandlerException thrown if the underlying DLP protocol layer reports an error.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */
public int writeVFSFileFromStream(FileReference file, InputStream stream)  throws ConduitHandlerException, NotConnectedException, IOException {
   try {
      byte[] buffer = new byte[1024];
      int bytesRead = 0;
      int ret = 0;
      
      while((bytesRead = stream.read(buffer)) != -1) {
         ret += jHotSync.writeVFSFile(file, buffer, bytesRead);
      } // end-while
      return ret;
   } catch (DLPFunctionCallException e) {
		throw new ConduitHandlerException(e.toString(), e);
   } // end-catch
} // end-method

// ==========================================================================

} // end-class
