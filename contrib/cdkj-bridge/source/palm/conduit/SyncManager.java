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
// $Id: SyncManager.java,v 1.3 2004/05/06 03:27:28 yaztromo Exp $
// --------------------------------------------------------------------------

package palm.conduit;

import java.io.*;
import java.util.*;
import org.jSyncManager.API.Protocol.NotConnectedException;
import org.jSyncManager.API.Protocol.Util.*;
import org.jSyncManager.API.Conduit.*;

// ==========================================================================

/** 
  *
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2004/05/06 03:27:28 $.
  * @version $Revision: 1.3 $
  */

public class SyncManager {

   /** Indicates a normal record database. */
   static final public int DB_RECORD = 0x0000;

   /** Indicates a resource database. */
   static final public int DB_RESOURCE = 0x0001;

   /** Indicates a ROM-based database. */
   static final public int DB_READ_ONLY = 0x0002;

   /** Indicates an Application Info Block is dirty. */
   static final public int DB_INFO_DIRTY = 0x0004;

   /** Indicates if database should be backed up to PC if no app-specific conduit has been supplied. */
   static final public int DB_BACKUP_DB = 0x0008;

   /** Informs the backup/restore conduit that it's OK for it to install a newer. */
   static final public int DB_OK_TO_INSTALL_NEW = 0x0010;

   /** if set indicates that the device should be reset after this database is installed. */
   static final public int DB_RESET_AFTER_INSTALL = 0x0020;

   /** Indicates that the databse is open. */
   static final public int DB_OPEN_DB = 0x8000;

   /** Database flag used to open a db in secret mode. */
   static final public int OPEN_SECRET = 0x0010;

   /** Database flag used to open a db for exclusive mode. */
   static final public int OPEN_EXCLUSIVE = 0x0020;

   /** Database flag used to open a db for write mode. */
   static final public int OPEN_WRITE = 0x0040;

   /** Database flag used to open a db for read mode. */
   static final public int OPEN_READ = 0x0080;

   /** Set to get database attributes (name, creator, type,
     *  flags, etc.) -- this is an option to allow find operations
     *  to skip returning this data as a performance optimization
     * time, which we would rather avoid if it is not needed. */
   static final public byte DB_INFO_OPT_GET_ATTRIBUTES = (byte) 0x80;

   /** Set to get record count and data size also -- this is
     *  an option because the operation can take a long
     *  time, which we would rather avoid if it is not needed. */
   static final public byte DB_INFO_OPT_GET_SIZE = (byte) 0x40;

   /** Set to get max rec/resource size also -- this is
     *  an option because the operation can take a long
     *  time, which we would rather avoid if it is not needed
     *  (SYNC_DB_INFO_OPT_GET_MAX_REC_SIZE is only supported for
     *  SyncReadOpenDbInfo). */
   static final public byte DB_INFO_OPT_GET_MAX_REC_SIZE = (byte) 0x20;

   /** Search option flags for the SyncFindDbByTypeCreatorParams structure. */
   static final public byte DB_SRCH_OPT_NEW_SEARCH = (byte) 0x80;

   /** Set to search for the latest version only. */
   static final public byte DB_SRCH_OPT_ONLY_LATEST = (byte) 0x40;
   /** Update the backup date after closing. */
   static final public byte CLOSE_DB_OPT_UPDATE_BACKUP_DATE = (byte) 0x80;
   /** Update the modification date after closing. */
   static final public byte CLOSE_DB_OPT_UPDATE_MOD_DATE = (byte) 0x40;

   private static final int READ_SIZE = 1024;

   /** This value is here for compatibility purposes, and has no effect. */
   static boolean usingJDirect = false;
   private static final boolean haveCheckedVM = true;

   /** Integer representing the major version of the Palm OS on the device. */
   static int majorVersion;

   /** Integer representing the minor version of the Palm OS on the device. */
   static int minorVersion;

   /** The Conduit Handler we're bridging this CDKJ implementation to.   */
   private static ConduitHandler conduitHandler = null;
   private static boolean tickling = false;
   private static Hashtable hashTable = new Hashtable();

   /** 
	* Used to keep track of the search in 
	* {@link #findDbByTypeCreator(byte, byte, int, int)}, initially set to
	* <code>-1</code> to indicate that no search has been performed, yet.
	*/
   private static int findDbByTypeCreatorIndex = -1;

   /** 
	* Contains {@link DLPDatabaseInfo} relating to all databases retrieved with 
	* {@link ConduitHandler#getDatabaseInfoList()}, which is gathered at the
	* beginning of a sync. Note that the information in that list might
	* be out of date due to changes which might have been made by the
	* conduits which ran before yours.
	*/
   private static Vector dbInfoList;

// ==========================================================================

   /** Adds a log entry on the device
     * @param text The text string to be added to the log.
     */

   static public void addLogEntry(String text) throws SyncException {
      if (tickling) stopTickles();
      conduitHandler.addSyncLogEntry(text);
   } // end-method

// --------------------------------------------------------------------------

   /** Changes a category number on the device.
     *  @param handle Database file handle from an OpenDB or CreateDB call.
     *  @param from Original category id
     *  @param to New category id
     */

   static public void changeCategory(int handle, int from, int to) throws SyncException {
      if (tickling) stopTickles();

      try {
         conduitHandler.moveCategory((byte)handle, (byte)from, (byte)to);
      } catch (ConduitHandlerException e) {
         throw new SyncException("Error Changing Category");
      } catch (NotConnectedException e1) {
         throw new SyncException("Not connected.");
      }
   } // end-method

// --------------------------------------------------------------------------

   /** Closes the currently open database on the device.
     *  @param handle Database file handle from an OpenDB or CreateDB call.
     */

   static public void closeDB(int handle) throws SyncException {
      if (tickling) stopTickles();
      try {
         conduitHandler.closeDatabase((byte)handle);
         hashTable.remove(new Byte((byte)handle));
      } catch (ConduitHandlerException e) {
         throw new SyncException("Error During Close of Database");
      } catch (NotConnectedException e1) {
         throw new SyncException("Not connected.");
      }
   } // end-method

// --------------------------------------------------------------------------

   /** Closes a database and optionally updates its backup 
     *  and/or modification date; bOptFlags may be zero or one
     *  or more CLOSE_DB_OPT_* flags bitwise or'ed
     *  together (***non-zero bOptFlags may only be passed to PalmOS v3.0
     *  or later; passing non-zero flags to older version will cause the
     *  close command to fail***)
     */

   public static void closeDBEx(byte dbHandle, byte optFlags) throws SyncException{
      if (tickling) stopTickles();
      closeDB((int)dbHandle);
   } // end-method

// --------------------------------------------------------------------------

   /** Creates a new database on the Palm OS device.
     *  @param creator The creator of the database
     *  @param flags Res/Rec/RAM
     *  @param cardNo The card on which to create the database
     *  @param name The target database name
     *  @param type For example the hexadecimal value of "sysFileTApplication"
     *  @return handle of the created database.
     */

   static public int createDB(int creator, int flags, int cardNo, String name, int type) throws SyncException {
      if (tickling) stopTickles();
      try {
         return(int)conduitHandler.createDatabase(idToString(creator), idToString(type), name, (char)flags, (char)0);
      } catch (ConduitHandlerException e) {
         throw new SyncException("Error Creating Database");
      } catch (NotConnectedException e1) {
         throw new SyncException("Not connected.");
      }
   } // end-method

// --------------------------------------------------------------------------

   private static void dataFromRec(RawRecordInfo data, Record record) throws IOException {
      ByteArrayOutputStream byteOut;
      DataOutputStream dataOut;
      data.recId = (int) record.getId();
      data.recIndex = (short) record.getIndex();
      data.catId = (byte) record.getCategoryIndex();
      if (record.isArchived()) {
         data.attribs |= Record.ARCHIVE;
      }
      if (record.isPrivate()) {
         data.attribs |= Record.PRIVATE;
      }
      if (record.isDeleted()) {
         data.attribs |= Record.DELETE;
      }
      if (record.isModified() || record.isNew()) {
         data.attribs |= Record.DIRTY;
      }
      byteOut = new ByteArrayOutputStream();
      dataOut = new DataOutputStream(byteOut);
      record.writeData(dataOut);
      dataOut.flush();
      dataOut.close();
      data.setBytes(byteOut.toByteArray());
   } // end-method

// --------------------------------------------------------------------------

   private static void dataToRec(Record record, RawRecordInfo data) throws IOException {
      ByteArrayInputStream byteIn;
      DataInputStream dataIn;
      record.setId(data.recId);
      record.setIndex(data.recIndex);
      record.setCategoryIndex(data.catId);

      //set all boolean values for attributes from the device record
      record.setIsArchived((data.attribs & Record.ARCHIVE) != 0);
      record.setIsPrivate((data.attribs & Record.PRIVATE) != 0);
      record.setIsDeleted((data.attribs & Record.DELETE) != 0);
      record.setIsModified((data.attribs & Record.DIRTY) != 0);

      // Only convert body if remote record is not deleted
      if (!record.isDeleted()) {
         byte bytes[] = data.getBytes();
         byteIn = new ByteArrayInputStream(bytes, 0, data.recSize);
         dataIn = new DataInputStream(byteIn);
         record.readData(dataIn); //translates the body of the record
         dataIn.close();
      }
   } // end-method

// --------------------------------------------------------------------------

   /** Deletes all resource records from the currently open database on the device.
    *  Use this routine on a remote database consisting of resource
    *  type records. These records generally consist of code
    *  resources, such as an executable program that runs on the device
    *  @param handle Database file handle from an OpenDB or CreateDB call.
    */

   static public void deleteAllResourceRec(int handle) throws SyncException {
      if (tickling) stopTickles();
      try {
         conduitHandler.deleteResource((byte)handle, DLPResource.DELETE_ALL, 0, (char)0);
      } catch (ConduitHandlerException e) {
         throw new SyncException("Error Deleting Resource Recs");
      } catch (NotConnectedException e1) {
         throw new SyncException("Not connected.");
      }
   } // end-method

// --------------------------------------------------------------------------

   /** Deletes a database.
    *  Instructs the Palm OS device to delete the named
    *  database from its storage on the specified card number.
    *  The database must be closed (not in use).
    *  @param name Name of database to remove (must be closed)
    *  @param cardNo Number of card where database resides
    */

   static public void deleteDB(String name, int cardNo) throws SyncException {
      if (tickling) stopTickles();
      try {
         conduitHandler.deleteDatabase(name);
      } catch (ConduitHandlerException e) {
         throw new SyncException("Error Deleting Database");
      } catch (NotConnectedException e1) {
         throw new SyncException("Not connected.");
      }
   } // end-method

// --------------------------------------------------------------------------

   /** Deletes a specific record on the device.
    *  Instructs the device to delete the record specified.
    *  @param handle Database file handle from an OpenDB or CreateDB call.
    *  @param record Reference to the record to be deleted
    */

   static public void deleteRecord(int handle, Record record) throws SyncException {
      if (tickling) stopTickles();
      try {
         conduitHandler.deleteRecord((byte)handle, (byte)0, record.getId());
      } catch (ConduitHandlerException e) {
         throw new SyncException("Error Deleting Record");
      } catch (NotConnectedException e1) {
         throw new SyncException("Not connected.");
      }
   } // end-method

// --------------------------------------------------------------------------

   /** Deletes the passed resource on the device.
    *  This routine instructs the device to delete a resource record
    *  identified by its unique ID from the open database.
    *  Use this routine on a remote database consisting of resource type records.
    *  These records typically consist of code resources such as executable pro-grams
    *  which run on the device.
    *  @param handle Database file handle from an OpenDB or CreateDB call.
    *  @param record Reference to the resource record to be deleted
    */

   static public void deleteResourceRec(int handle, Record record) throws SyncException {
      if (tickling) stopTickles();
      try {
         conduitHandler.deleteResource((byte)handle, (byte)0, 0, (char)record.getId());
      } catch (ConduitHandlerException e) {
         throw new SyncException("Error Deleting Resource Rec");
      } catch (NotConnectedException e1) {
         throw new SyncException("Not connected.");
      }
   } // end-method

// --------------------------------------------------------------------------

   /** Looks for a database given its name and memory card number;
    *  returns comprehensive information about the database, if found
    *  Only supported in HotSync version 2.2 or greater.
    */

   public static SyncDatabaseInfo findDbByName(byte optFlags, int cardNum, String databaseName) throws SyncException{
      byte handle=(byte)0;
      int maxRecSize=0, dataBytes=0;
      if (tickling) stopTickles();

      try {
         SyncDatabaseInfo info = new SyncDatabaseInfo();
         DLPDatabase db=conduitHandler.readDatabase(databaseName);

         info.appBlkSize=db.getApplicationBlock().getBlockSize();
         info.sortBlkSize=db.getSortBlock().getBlockSize();
         info.baseInfo=new DbList();
         info.numRecords=db.getElements();

         boolean type=db.isResourceDB();

         for (int i=0;i<info.numRecords;i++) {
            if (type) {
               DLPResource temp1=(DLPResource)db.getElement(i);
               if (temp1.getResourceSize()>maxRecSize)   maxRecSize=temp1.getResourceSize();
               dataBytes+=temp1.getResourceSize();
            } else {
               DLPRecord temp1=(DLPRecord)db.getElement(i);
               if (temp1.getRecordSize()>maxRecSize) maxRecSize=temp1.getRecordSize();
               dataBytes+=temp1.getRecordSize();
            }
         }

         info.dataBytes=dataBytes;
         info.maxRecSize=maxRecSize;
         info.totalBytes=dataBytes+info.appBlkSize+info.sortBlkSize;

         return info;
      } catch (ConduitHandlerException e) {
         throw new SyncException("Error in findDbByName");
      } catch (NotConnectedException e1) {
         throw new SyncException("Not connected.");
      }
   } // end-method

// --------------------------------------------------------------------------

   /** Looks for a database given its type and creator; can be iterated; wild cards are
    *  supported; returns comprehensive information about the database, if found
    *  Only supported in HotSync version 2.2 or greater.
    *  <p>
    *  Note, that in the current implementation only the field 
    * {@link SyncDatabaseInfo#baseInfo} in the return value is populated. All other fields
    * (ones dealing with record count, size, etc.) are set to <code>0</code>!
    * 
    *  @param optFlags in original Palm method, one of mulitple flags like 
    * 	{@link #DB_INFO_OPT_GET_ATTRIBUTES}. This implementation
    * 	<b>always</b> behaves as if {@link #DB_INFO_OPT_GET_ATTRIBUTES}
    * 	was specified.
    *  @param srchFlags if <code>srchFlags & 
    *  {@link #DB_SRCH_OPT_NEW_SEARCH} == {@link #DB_SRCH_OPT_NEW_SEARCH}</code>,
    *  the search counter is reset to the beginning of the database info array available  
    *  through {@link ConduitHandler#getDatabaseInfoList()}.
    *  @param type the integer type id of the Palm OS databases to search for
    *  @param creator the creator id of the Palm OS database to search for
    *  @return a SyncDatabaseInfo, whose field <code>baseInfo</code> is the only
    *  field containing useful information. If no database was found, <code>null</code>
    *  is returned.
    */

   public static SyncDatabaseInfo findDbByTypeCreator(byte optFlags, byte srchFlags, int type, int creator) throws SyncException{
      if((srchFlags & DB_SRCH_OPT_NEW_SEARCH) != 0)
      {
         findDbByTypeCreatorIndex = -1;
      }
      
      if(dbInfoList == null)
         dbInfoList = conduitHandler.getDatabaseInfoList();
      
      if(dbInfoList == null)
         throw new SyncException("Couldn't retrieve database info list from ConduitHandler.");
      
      int len = dbInfoList.size();
      // have we reached the end of the list?
      if(findDbByTypeCreatorIndex >= (len - 1))
      {
      	return null;
      }

      // increment the index before retrieving the vector element      
      while(++findDbByTypeCreatorIndex < len)
      {
           DLPDatabaseInfo dbInfo = (DLPDatabaseInfo) dbInfoList.elementAt(findDbByTypeCreatorIndex);
           
           if(dbInfo.getCreator() == creator && dbInfo.getType() == type)
           {
              SyncDatabaseInfo syncInfo = new SyncDatabaseInfo();
              syncInfo.baseInfo = new DbList(dbInfo);
              return syncInfo;
           }
      }
    
      return null;
   } // end-method

// --------------------------------------------------------------------------

   /** Returns the API version of HotSync (ie: 2.1 for HS2.1, 3.0 for HS3.0)
    *  @return A array containing the pdwMajorIntRef (index 0) and
    *  the pdwMinorIntRef (index 1)
    */

   static public int[] getAPIVersion() throws SyncException {
      if (tickling) stopTickles();

      int versions[]=new int[2];
      int i=(int)(conduitHandler.queryDLPVersion()*10.0f);
      versions[0]=i/10;
      versions[1]=i%10;

      return versions;
   } // end-method

// --------------------------------------------------------------------------

   /**
    * This method was created in VisualAge.
    * @return jSyncManager.PalmPilot.jSyncManager.ConduitHandler
    */
   public static ConduitHandler getConduitHandler() {
      return conduitHandler;
   } // end-method

// --------------------------------------------------------------------------

   /** Obtains current record count from currently open device database.
    *  This routine obtains the total record count for the currently open database
    *  on the device.
    *  @param handle Database file handle from an OpenDB or CreateDB call.
    *  @return Int value of the record count.
    */

   static public int getDBRecordCount(int handle) throws SyncException {
      if (tickling) stopTickles();
      try {
         return conduitHandler.getOpenDatabaseInfo((byte)handle);
      } catch (ConduitHandlerException e) {
         throw new SyncException("Error Getting Record Count");
      } catch (NotConnectedException e1) {
         throw new SyncException("Not connected.");
      }
   } // end-method

// --------------------------------------------------------------------------

   /** Reads OS version information from the device
    *  Only supported in HotSync version 2.1 or greater.
    */

   public static short [] getHHOSVersion() throws SyncException {
      if (tickling) stopTickles();
      short version[] = new short[2];

      DLPSystemInfo sysInfo=conduitHandler.getSystemInfo();
      version[0]=(short)sysInfo.getCompatibilityVersion().getMajorVersion();
      version[1]=(short)sysInfo.getCompatibilityVersion().getMinorVersion();

      return version;
   } // end-method

// --------------------------------------------------------------------------

   /**
    * This method was created in VisualAge.
    * @return java.lang.String
    * @param id int
    */
   private static String idToString(int id) {
      byte temp[] = new byte[4];
      int i = 0;
      for (int j = 0x1000000; j > 0; j /= 256) temp[i++] = (byte)((id & j * 255) / j);
      return new String(temp);
   } // end-method

// --------------------------------------------------------------------------

   /** Get the max record size that may be allocated
    *  on the remote device (if sufficient free space exists).
    *  (0xFFFFFFFF = any size up to available free space; 0 = unknown)
    *  Only supported in HotSync version 2.2 or greater.
    */

   public static int maxRemoteRecordSize() throws SyncException {
      if (tickling) stopTickles();

      DLPSystemInfo sysInfo=conduitHandler.getSystemInfo();
      return sysInfo.getMaxRecordSize();
   } // end-method

// --------------------------------------------------------------------------

   /** Opens a database on the Palm OS device for read/write/exclusive access.
    *  @param name Name of remote database to open (contained in SyncProperties object)
    *  @param cardNo Number of memory card on which the SyncProperties
    *  object resides (currently, only 0 is supported)
    *  @param openMode Integer flag that can be a combination of eDbWrite (0),
    *  eDbRead (1), and eDbExclusive (2). In eDbExclusive mode, no user can access
    *  the file
    *  @return Integer value of the file handle of the open database
    */

   static public int openDB(String name, int cardNo, int openMode) throws SyncException {
      if (tickling) stopTickles();

      try {
         byte dbID=conduitHandler.openDatabase(name, (byte)openMode);
         hashTable.put(new Byte(dbID), name);
         return(int)dbID;
      } catch (ConduitHandlerException e) {
         throw new SyncException("Error Opening Database");
      } catch (NotConnectedException e1) {
         throw new SyncException("Not connected.");
      }
   } // end-method

// --------------------------------------------------------------------------

   /** Instructs the device to delete every record from the currently
    *  open database, regardless of the current status flags.
    *  @param handle Database file handle from an OpenDB or CreateDB call.
    */

   static public void purgeAllRecs(int handle) throws SyncException {
      if (tickling) stopTickles();

      if (tickling) stopTickles();
      try {
         conduitHandler.deleteRecord((byte)handle, DLPRecord.DELETE_ALL_RECORDS, (char)0);
      } catch (ConduitHandlerException e) {
         throw new SyncException("Error Purging All Recs");
      } catch (NotConnectedException e1) {
         throw new SyncException("Not connected.");
      }
   } // end-method

// --------------------------------------------------------------------------

   /** Purges all the records in a particular category
    *  @param handle Database file handle from an OpenDB or CreateDB call.
    *  @param category The id of the category to purge all records
    */

   static public void purgeAllRecsInCategory(int handle, int category) throws SyncException {
      if (tickling) stopTickles();

      if (tickling) stopTickles();

      if (tickling) stopTickles();
      try {
         conduitHandler.deleteRecord((byte)handle, DLPRecord.DELETE_ALL_IN_CATEGORY, (char)0);
      } catch (ConduitHandlerException e) {
         throw new SyncException("Error Purging All Records In Category");
      } catch (NotConnectedException e1) {
         throw new SyncException("Not connected.");
      }
   } // end-method

// --------------------------------------------------------------------------

   /** Deletes all records from the currently
    *  open database that have their status flags set to delete. When the user deletes
    *  a record on the device, the record is marked for deletion but not actually
    *  removed from the data file. This allows the conduit program on the PC
    *  to delete matching records from the local data file and purge the record
    *  after the PC record has been purged.
    *  @param handle Database file handle from an OpenDB or CreateDB call.
    */

   static public void purgeDeletedRecs(int handle) throws SyncException {
      if (tickling) stopTickles();
      try {
         conduitHandler.cleanupDatabase((byte)handle);
      } catch (ConduitHandlerException e) {
         throw new SyncException("Error Purging Deleted Recs");
      } catch (NotConnectedException e1) {
         throw new SyncException("Not connected.");
      }
   } // end-method

// --------------------------------------------------------------------------

   /** Reads the Application Preference Info from the hand-held device.
    *  @param creator The creator of the AppPreferenceInfo
    *  @param prefId The identifier of the AppPreferenceInfo
    *  @param reqBytesv Number of preference bytes requested
    *  @param retBytes Number of preference bytes copied to caller's buffer
    *  @param backedUp Boolean value: If true, the target pref database is the backed-up database
    *  @param nBytes Buffer size
    *  @param pBytes Data buffer
    *  @return AppPreferenceInfo Object containing preference information
    */
   static public AppPreferenceInfo readAppPreference(int creator, short prefId, short reqBytesv, short retBytes, boolean backedUp, byte[] bytes) throws SyncException {
      if (tickling) stopTickles();

      try {
         AppPreferenceInfo preferenceInfo = new AppPreferenceInfo (creator, prefId, reqBytesv, retBytes, backedUp, bytes);
         DLPAppPreference preference=conduitHandler.readAppPreference(creator, (char)prefId, (char)reqBytesv, (backedUp?DLPAppPreference.REQUEST_BACKUP_PREF:(byte)0));
         preferenceInfo.setBytes(preference.getPreference());
         preferenceInfo.actSize=(short)preference.getActualSize();
         preferenceInfo.version=(short)preference.getVersion();

         return preferenceInfo;
      } catch (ConduitHandlerException e) {
         throw new SyncException("Error Reading Preference Info");
      } catch (NotConnectedException e1) {
         throw new SyncException("Not connected.");
      }
   } // end-method

// --------------------------------------------------------------------------

   /** Locates and retrieves information.  The AppInfoBlock is a generalized way for a
    *  Palm OS device application to store application-specific information in a
    *  database. This call instructs the Palm OS device to locate and retrieve
    *  the information stores it in the passed DbGenInfo object.
    *  @param handle Database file handle from an OpenDB or CreateDB call.
    *  @param databasename The name of the database on which to read.
    *  @return  Byte array containing AppInfoBlock information.
    */

   static public byte[] readDBAppInfoBlock(int handle, String databaseName) throws SyncException {
      if (tickling) stopTickles();

      try {
         DLPBlock appBlock = conduitHandler.getApplicationBlock((byte)handle);
         return appBlock.getData();
      } catch (ConduitHandlerException e) {
         throw new SyncException("Error Reading AppInfoBlock");
      } catch (NotConnectedException e1) {
         throw new SyncException("Not connected.");
      }
   } // end-method

// --------------------------------------------------------------------------

   /** Retrieives information about a list of databases on Palm OS device.
    *  This function allows the caller to discover a list of all the databases (both
    *  data and program) that reside on a memory card within the Palm OS de-vice.
    *  This is analogous to a directory listing on a PC; the result contains
    *  both data files and program files.
    *  @param cardNo Number of card to search on Palm OS device.
    *  @param startIX Beginning offset of list to search (0-based)
    *  @param bRam If TRUE, search RAM, otherwise search ROM
    *  @param return An array of DbList objects each describing an existing database
    */

   static public DbList[] readDBList(int cardNo, int startIX, boolean bRam) throws SyncException {
      if (tickling) stopTickles();

      java.util.Vector dbList=conduitHandler.getDatabaseInfoList();
      DbList[] databaseList;
      int j=0;

      try {
         if (bRam) databaseList=new DbList[conduitHandler.getStorageInfo((byte)cardNo).getRamDatabaseCount()];
         else databaseList=new DbList[conduitHandler.getStorageInfo((byte)cardNo).getRomDatabaseCount()];
      } catch (ConduitHandlerException e) {
         throw new SyncException(e.toString());
      } catch (NotConnectedException e1) {
         throw new SyncException(e1.toString());
      }

      for (int i=0;i<dbList.size();i++) {
         DLPDatabaseInfo temp=(DLPDatabaseInfo)dbList.elementAt(i);
         if (bRam && temp.checkMiscFlag(DLPDatabaseInfo.RAM_BASED)) {
            databaseList[j]=new DbList(temp);
         } else {
            if (!bRam) {
               databaseList[j]=new DbList(temp);
            }
         }

         try {
            byte dbID=conduitHandler.openDatabase(temp.getName(), DLPDatabase.READ_MODE);
            databaseList[j++].setRecCount(conduitHandler.getOpenDatabaseInfo(dbID));
            conduitHandler.closeDatabase(dbID);
         } catch (ConduitHandlerException e) {
            databaseList[j++].setRecCount(0);
         } catch (NotConnectedException e1) {
            throw new SyncException(e1.toString());
         }
      }
      return databaseList;
   } // end-method

// --------------------------------------------------------------------------

   /** Reads database information from the device.
    *  Provides a way to exchange a block of information attached
    *  to a database on the device. This function is not required; conduits may or
    *  may not use it.
    *  @param handle Database file handle from an OpenDB or CreateDB call.
    *  @param databaseName The name of the database on which to read
    *  @return The byte array containing the database information.
    */

   static public byte[] readDBSortInfoBlock(int handle, String databaseName) throws SyncException {
      if (tickling) stopTickles();

      try {
         DLPBlock appBlock = conduitHandler.getSortBlock((byte)handle);
         return appBlock.getData();
      } catch (ConduitHandlerException e) {
         throw new SyncException("Error Reading SortInfoBlock");
      } catch (NotConnectedException e1) {
         throw new SyncException("Not connected.");
      }
   } // end-method

// --------------------------------------------------------------------------

   /** Reads feature information from the device
    *  Only supported in HotSync version 2.1 or greater.
    */

   public static int readFeature(int featureCreator, short featureNum)  throws SyncException{
      if (tickling) stopTickles();

      // This is not yet supported by the jSyncManager
      throw new SyncException("Not supported.");

      //  Normal SynException error message: "Error readFeature"
   } // end-method

// --------------------------------------------------------------------------

   /** Traverses the currently open database on device and return the next modified record.
    *  Instructs the Palm OS device to traverse its currently open database and return
    *  the next record it encounters that has been modified since the last synchronization
    *  session.
    *  @param handle Database file handle from an OpenDB or CreateDB call.
    *  @param record Reference to the Record object to be populated with the next modified
    *  record information.
    */

   static public void readNextModifiedRec(int handle, Record record) throws IOException {
      if (tickling) stopTickles();

      try {
         DLPRecord rec=conduitHandler.readNextModifiedRecord((byte)handle);
         RawRecordInfo ret=new RawRecordInfo(0, 0, 0);

         ret.recId=rec.getRecordID();
         ret.recIndex=(short)rec.getIndex();
         ret.attribs=rec.getAttributes();
         ret.recSize=rec.getRecordSize();
         ret.totalBytes=(short)rec.getRecordSize();
         ret.setBytes(rec.getData());

         dataToRec(record, ret);

      } catch (ConduitHandlerException e) {
         throw new SyncException("Error Reading Next Record");
      } catch (NotConnectedException e1) {
         throw new SyncException("Not connected.");
      }
   } // end-method

// --------------------------------------------------------------------------

   /** Reads the next modified Record in the category set previously by changeCategory method call
    *  @param handle Database file handle from an OpenDB or CreateDB call.
    *  @param record Reference to a Record object
    */

   static public void readNextModifiedRecInCategory (int handle, Record record) throws IOException {
      if (tickling) stopTickles();

      try {
         DLPRecord rec=conduitHandler.readNextModifiedRecordInCategory((byte)handle, (byte)record.getCategoryIndex());
         RawRecordInfo ret=new RawRecordInfo(0, 0, 0);

         ret.recId=rec.getRecordID();
         ret.recIndex=(short)rec.getIndex();
         ret.attribs=rec.getAttributes();
         ret.recSize=rec.getRecordSize();
         ret.totalBytes=(short)rec.getRecordSize();
         ret.setBytes(rec.getData());

         dataToRec(record, ret);

      } catch (ConduitHandlerException e) {
         throw new SyncException("Error Reading Next Record");
      } catch (NotConnectedException e1) {
         throw new SyncException("Not connected.");
      }
   } // end-method

// --------------------------------------------------------------------------

   /** Reads the next Record in the category set previously by changeCategory method call.
    *  @param handle Database file handle from an OpenDB or CreateDB call.
    *  @param record Reference to a Record object
    */

   static public void readNextRecInCategory (int handle, Record record) throws IOException {
      if (tickling) stopTickles();

      try {
         DLPRecord rec=conduitHandler.readNextRecordInCategory((byte)handle, (byte)record.getCategoryIndex());
         RawRecordInfo ret=new RawRecordInfo(0, 0, 0);

         ret.recId=rec.getRecordID();
         ret.recIndex=(short)rec.getIndex();
         ret.attribs=rec.getAttributes();
         ret.recSize=rec.getRecordSize();
         ret.totalBytes=(short)rec.getRecordSize();
         ret.setBytes(rec.getData());

         dataToRec(record, ret);

      } catch (ConduitHandlerException e) {
         throw new SyncException("Error Reading Next Record");
      } catch (NotConnectedException e1) {
         throw new SyncException("Not connected.");
      }
   } // end-method

// --------------------------------------------------------------------------

   /** Returns comprehensive information about an open database
    *  Only supported in HotSync version 2.2 or greater.
    */

   public static SyncDatabaseInfo readOpenDbInfo(byte optFlags, byte dbHandle) throws SyncException{
      if (tickling) stopTickles();
      SyncDatabaseInfo info=new SyncDatabaseInfo();
      int data=0, max=0, total=0;

      try {
         info.appBlkSize=conduitHandler.getApplicationBlock(dbHandle).getData().length;
         DLPDatabaseInfo dbInfo=conduitHandler.getDatabaseInfo((String)hashTable.get(new Byte(dbHandle)));
         info.baseInfo=new DbList(dbInfo);
         info.numRecords=conduitHandler.getOpenDatabaseInfo(dbHandle);
         info.sortBlkSize=conduitHandler.getSortBlock(dbHandle).getData().length;

         for (int i=0;i<info.numRecords;i++) {
            if (dbInfo.checkDatabaseFlag(DLPDatabase.RESOURCE_DATABASE)) {
               DLPResource temp=conduitHandler.readResourceByIndex(dbHandle, (char)i);
               data+=temp.getData().length;
               if (temp.getData().length>max) max=temp.getData().length;
            } else {
               DLPRecord temp=conduitHandler.readRecordByIndex(dbHandle, (char)i);
               data+=temp.getData().length;
               if (temp.getData().length>max) max=temp.getData().length;
            }
         }

         info.totalBytes=data+info.appBlkSize+info.sortBlkSize;
         info.dataBytes=data;
         info.maxRecSize=max;

         return info;    
      } catch (ConduitHandlerException e) {
         throw new SyncException("Error in readOpenDbInfo");
      } catch (NotConnectedException e1) {
         throw new SyncException("Not connected.");
      }
   } // end-method

// --------------------------------------------------------------------------

   /** Reads the PositionXMap from the device. Reads the IDs for all the
    *   records in the currently open database and returns them
    *   in the order that they appear in the database.
    *  @param FileHandle The filehandle of the open database
    *  @param FirstPos Offset of first position to read
    *  @param MaxEntries The total number of record Id's to read
    *  @return Byte array containing a list of record IDs in the
    *   index order which they are stored in the database
    */

   static public byte[] readPositionXMap(byte fileHandle, short firstPos, short maxEntries) throws SyncException {
      if (tickling) stopTickles();

      try {
         int[] temp=conduitHandler.readRecordIDList(fileHandle, (byte)0, (char)firstPos, (char)maxEntries);
         byte[] ret=new byte[temp.length];

         for (int i=0;i<temp.length;i++)   ret[i]=(byte)temp[i];
         return ret;
      } catch (ConduitHandlerException e) {
         throw new SyncException("Error Reading PositionXMap");
      } catch (NotConnectedException e1) {
         throw new SyncException("Not connected.");
      }
   } // end-method

// --------------------------------------------------------------------------

   /** Read product compatibility information from the device
    *  Only supported in HotSync version 2.2 or greater.
    */

   public static SyncProdCompInfo readProdCompInfo() throws SyncException {
      if (tickling) stopTickles();

      SyncProdCompInfo ret=new SyncProdCompInfo();
      DLPSystemInfo temp=conduitHandler.getSystemInfo();
      ret.compVerMajor=(short)temp.getCompatibilityVersion().getMajorVersion();
      ret.compVerMinor=(short)temp.getCompatibilityVersion().getMinorVersion();
      ret.dlpVerMajor=(short)temp.getDlpVersion().getMajorVersion();
      ret.dlpVerMinor=(short)temp.getDlpVersion().getMinorVersion();
      return ret;

      //"Error in readProdCompInfo");
   } // end-method

// --------------------------------------------------------------------------

   /** Searches device database for match on a record.
    *  This function can be thought of as a seek and find procedure. The device
    *  searches its currently open database and looks for a match on the unique
    *  record.
    *  @param handle Database file handle from an OpenDB or CreateDB call.
    *  @param record Reference to incoming Record object to be populated.
    */

   static public void readRecordById(int handle, Record record) throws IOException {
      if (tickling) stopTickles();

      try {
         DLPRecord rec=conduitHandler.readRecordByID((byte)handle, (int)record.getId());
         RawRecordInfo ret=new RawRecordInfo(0, 0, 0);

         ret.recId=rec.getRecordID();
         ret.recIndex=(short)rec.getIndex();
         ret.attribs=rec.getAttributes();
         ret.recSize=rec.getRecordSize();
         ret.totalBytes=(short)rec.getRecordSize();
         ret.setBytes(rec.getData());

         dataToRec(record, ret);

      } catch (ConduitHandlerException e) {
         throw new SyncException("Error Reading Next Record");
      } catch (NotConnectedException e1) {
         throw new SyncException("Not connected.");
      }
   } // end-method

// --------------------------------------------------------------------------

   /** Traverses Palm OS device database records.
    *  By iteratively supplying sequential values to the object member
    *  recIndex, starting with zero, a conduit can use this function to
    *  traverse a Palm OS device database from top to bottom. The Record object
    *  member recIndex can be though of an array offset, in essence accessing
    *  a specific record in an open database by its relative offset from the beginning
    *  of the file.
    *  The device typically traverses its currently open database from the top and
    *  returns the record body located at the index position. Upon successful
    *  execution of the routine, the Record object members will
    *  contain the raw record body from the device.
    *  @param handle Database file handle from an OpenDB or CreateDB call.
    *  @param record Reference to incoming Record object to be populated
    */

   static public void readRecordByIndex(int handle, Record record) throws IOException {
      if (tickling) stopTickles();

      try {
         DLPRecord rec=conduitHandler.readRecordByIndex((byte)handle, (char)record.getIndex());
         RawRecordInfo ret=new RawRecordInfo(0, 0, 0);

         ret.recId=rec.getRecordID();
         ret.recIndex=(short)rec.getIndex();
         ret.attribs=rec.getAttributes();
         ret.recSize=rec.getRecordSize();
         ret.totalBytes=(short)rec.getRecordSize();
         ret.setBytes(rec.getData());

         dataToRec(record, ret);

      } catch (ConduitHandlerException e) {
         throw new SyncException("Error Reading Next Record");
      } catch (NotConnectedException e1) {
         throw new SyncException("Not connected.");
      }
   } // end-method

// --------------------------------------------------------------------------

   /** Traverses the currently open database records.
    *  This routine provides a mechanism to traverse the currently open resource
    *  database on the device from top to bottom. The record member
    *  recIndex can be thought of as an array offset, in essence accessing a
    *  specific record in an open database by its relative offset from the beginning
    *  of the file. Upon successful execution of the routine, the Record object members will
    *  contain the raw record body from the device.
    *  Use this routine on a remote database consisting of resource type
    *  records. These record types generally consist of code resources, such as an
    *  executable program which runs on the device, as well as other types of resources
    *  like preferences, images, and so on.
    *  @param handle Database file handle from an OpenDB or CreateDB call.
    *  @param record Reference to incoming Record object
    *  @param index Reference to index of the Record object
    *  @param bBody Indicates whether to retrieve the record (TRUE) or not
    (FALSE). Default is TRUE.
    */

   static public void readResRecordByIndex(int handle, Record record, boolean bBody) throws IOException {
      if (tickling) stopTickles();

      if (tickling) stopTickles();

      try {
         DLPResource rec=conduitHandler.readResourceByIndex((byte)handle, (char)record.getIndex());
         RawRecordInfo ret=new RawRecordInfo(0, 0, 0);

         ret.recId=rec.getResourceID();
         ret.recIndex=(short)rec.getIndex();
         ret.recSize=rec.getResourceSize();
         ret.totalBytes=(short)rec.getResourceSize();
         ret.reserved=rec.getResourceType();
         ret.setBytes(rec.getData());

         dataToRec(record, ret);

      } catch (ConduitHandlerException e) {
         throw new SyncException("Error Reading Next Record");
      } catch (NotConnectedException e1) {
         throw new SyncException("Not connected.");
      }
   } // end-method

// --------------------------------------------------------------------------

   /** Retrieives information about the specified memory card.
    *  Memory card numbers on the device start at zero.
    *  @param cardNo Desired Card Number.
    *  @return Card Card object read from the device.
    */

   static public Card readSingleCardInfo(int cardNo) throws SyncException {
      if (tickling) stopTickles();

      try {
         DLPCardInfo temp=conduitHandler.getStorageInfo((byte)cardNo).getCardInfo(cardNo);
         Card card = new Card();

         card.cardName           = temp.getCardName();
         card.cardNameLen        = (byte)temp.getCardName().length();
         card.cardNo             = (byte)temp.getCardNumber();
         card.cardVersion        = (short)temp.getCardVersion();
         card.createDate         = temp.getCreationTime().convertToSeconds();
         card.freeRam            = temp.getFreeRam();
         card.manufName          = temp.getCardManufacturer();
         card.manufNameLen       = (byte)temp.getCardManufacturer().length();
         card.ramDbCount         = (short)conduitHandler.getStorageInfo((byte)cardNo).getRamDatabaseCount();
         card.ramSize            = temp.getRamSize();
         card.romDbCount         = (short)conduitHandler.getStorageInfo((byte)cardNo).getRomDatabaseCount();
         card.romSize            = temp.getRomSize();

         return card;
      } catch (Exception e) {
         throw new SyncException("Error Reading Card Information");
      }
   } // end-method

// --------------------------------------------------------------------------

   /** Reads the System Date and Time from the device.
    *  @return An integer representing the Date/Time from the device.
    */

   static public int readSysDateTime() throws SyncException {
      if (tickling) stopTickles();

      return(new DLP_Date()).convertToSeconds();
      //"Error Reading System Date/Time");
   } // end-method

// --------------------------------------------------------------------------

   /** Retrieives system information from the Palm OS device.
    *  The returned information includes the revision level of the ROM software, the ID of    *  the device, a string buffer containing product text information.
    *  @return SystemInfo SystemInfo object containing system info.
    */

   static public SystemInfo readSystemInfo() throws SyncException {
      if (tickling) stopTickles();

      byte[] temp=new byte[4];
      int mask=0xFF000000;

      for (int i=0;i<4;i++) {
         temp[i]=(byte)((conduitHandler.getSystemInfo().getProductID()&mask)/(mask/0xFF));
         mask/=0x100;
      }

      SystemInfo system = new SystemInfo(temp);
      system.romSoftVersion=conduitHandler.getSystemInfo().getRomVersion();
      system.localId=conduitHandler.getSystemInfo().getLocaleID();

      // "Error Reading System Info");
      return system;
   } // end-method

// --------------------------------------------------------------------------

   /** Reads user information from the device
    *  @param userID The ID number for the requested user
    */

   static public UserInfo readUserID(int userID) throws SyncException {
      if (tickling) stopTickles();

      DLPUserInfo temp=conduitHandler.getUserInfo();
      UserInfo userInfo = new UserInfo(userID);
      userInfo.name=temp.getUserName();
      userInfo.password=new String(temp.getEncryptedPassword());

      try {
         userInfo.lastSyncDate=(new DLP_Date(temp.getLastSyncDate())).convertToSeconds();
      } catch (Exception e) {
         userInfo.lastSyncDate=0;
      }

      userInfo.lastSyncPC=temp.getLastHostID();
      userInfo.id=temp.getUserID();
      userInfo.viewerId=temp.getViewerID();

      return userInfo;
   } // end-method

// --------------------------------------------------------------------------

   /** Reboots the system on the device.
    */

   static public void rebootSystem() throws SyncException {
      if (tickling) stopTickles();

      try {
         conduitHandler.resetSystem();
      } catch (ConduitHandlerException e) {
         throw new SyncException("Error Rebooting System");
      } catch (NotConnectedException e1) {
         throw new SyncException("Not connected.");
      }
   } // end-method

// --------------------------------------------------------------------------

   /** Documentation unavailable at this time...
    *  @param handle Database file handle from an OpenDB or CreateDB call.
    */

   static public void resetRecordIndex (int handle) throws SyncException {
      if (tickling) stopTickles();

      try {
         conduitHandler.cleanupDatabase((byte)handle);
      } catch (ConduitHandlerException e) {
         throw new SyncException("Error Resetting record Index");
      } catch (NotConnectedException e1) {
         throw new SyncException("Not connected.");
      }
   } // end-method

// --------------------------------------------------------------------------

   /** Resets flags of all open database records that is, clear dirty and archived
    *  flags for the whole database.
    *  Instructs the Palm OS device to scan all the records of the open database
    *  and clears dirty and archived flags. This may or may not be applicable for
    *  every conduit.
    *  Applications typically call this function before closing the database.
    *  @param handle Database file handle from an OpenDB or CreateDB call.
    */

   static public void resetSyncFlags(int handle) throws SyncException {
      if (tickling) stopTickles();

      try {
         conduitHandler.resetSyncFlags((byte)handle);
      } catch (ConduitHandlerException e) {
         throw new SyncException("Error Resetting Sync Flags");
      } catch (NotConnectedException e1) {
         throw new SyncException("Not connected.");
      }
   } // end-method

// --------------------------------------------------------------------------

   /**
    * This method was created in VisualAge.
    * @param newValue jSyncManager.PalmPilot.jSyncManager.ConduitHandler
    */
   public static void setConduitHandler(ConduitHandler newValue) {
      SyncManager.conduitHandler = newValue;
      Log.setConduitHandler(newValue);
   } // end-method

// --------------------------------------------------------------------------

   /**
    * This method was created in VisualAge.
    */

   private static void stopTickles() {
      conduitHandler.stopTickles();
      tickling=false;
   } // end-method

// --------------------------------------------------------------------------

   /** Returns a 32 bit integer that represents the result of reordering the bytes
    *  of the passed 32 bit integer, such that
   
    *  |0|1|2|3| -> |3|2|1|0|
   
    *  For the purpose of this method both the parameter and the return value
    *  are treated as unsigned numbers.
    */

   public static int swapBytes(int flop) {
      return((0xFF000000 & flop) >>> 24) |
      ((0x00FF0000 & flop) >>> 8)  |
      ((0x0000FF00 & flop) <<  8)  |
      ((0x000000FF & flop) << 24);
   } // end-method

// --------------------------------------------------------------------------

   /** Returns a 16 bit short that represents the result of reordering the bytes
    *  of the passed 16 bit short, such that
    *  |0|1| -> |1|0|
    *  For the purpose of this method both the parameter and the return value
    *  are treated as unsigned numbers.
    */

   public static short swapBytes(short flop) {
      return(short)(0x0000FFFF & (((0x00FF & flop) >>> 8) | ((0xFF00 & flop) << 8)));
   } // end-method

// --------------------------------------------------------------------------

   /** Returns an int from a byte*/

   static public int uint(byte b) {
      return((int)0x0) | (((int)b) & 0x000000FF);
   } // end-method

// --------------------------------------------------------------------------

   /** Returns an int from a short*/

   static public int uint(short s) {
      return((int)0x0) | (((int)s) & 0x0000FFFF);
   } // end-method

// --------------------------------------------------------------------------

   /** Writes Application Preference Info to the hand-held device.
    *  @param version The version for the AppPreferenceInfo
    *  @param creator The creator id for the AppPreferenceInfo
    *  @param prefId The identifier of the AppPreferenceInfo
    *  @param backedUp Boolean value: If true, the target pref database is the backed-up database - Supplied by caller
    *  @param nBytes Data size
    *  @param pBytes Data buffer
    *  @return AppPreferenceInfo object containing preference information
    */

   static public AppPreferenceInfo writeAppPreference(short version, int creator, short prefId, boolean backedUp, byte[] bytes) throws SyncException {
      if (tickling) stopTickles();

      try {
         DLPAppPreference temp=new DLPAppPreference();
         temp.setPreference(bytes);
         temp.setVersion((char)version);
         temp.setActualSize((char)bytes.length);

         conduitHandler.writeAppPreference(creator, (char)prefId, (backedUp?DLPAppPreference.REQUEST_BACKUP_PREF:(byte)0), temp);

         return new AppPreferenceInfo( version, creator, prefId, backedUp, bytes);
      } catch (ConduitHandlerException e) {
         throw new SyncException("Error Reading Preference Info");
      } catch (NotConnectedException e1) {
         throw new SyncException("Not connected.");
      }
   } // end-method

// --------------------------------------------------------------------------

   /** Instructs the device to write the information in the passed object to the
    *  devices permanent storage associated with the open file handle.
    *  @param handle Database file handle from an OpenDB or CreateDB call.
    *  @param fileName Name of the remote Database
    *  @param bytes Byte array to be written in the Database App Info Block
    */

   static public void writeDBAppInfoBlock(int handle, String fileName, byte[] bytes) throws SyncException {
      if (tickling) stopTickles();

      try {
         conduitHandler.writeApplicationBlock((byte)handle, bytes);
      } catch (ConduitHandlerException e) {
         throw new SyncException("Error Writing Database App Info Block");
      } catch (NotConnectedException e1) {
         throw new SyncException("Not connected.");
      }
   } // end-method

// --------------------------------------------------------------------------

   /** Instructs the device to write information to
    *  the device's permanent storage associated with the open database file handle.
    *  @param handle Database file handle from an OpenDB or CreateDB call.
    *  @param fileName Name of the remote Database.
    *  @param bytes Byte array to be written in the Database Sort Info Block.
    */

   static public void writeDBSortInfoBlock(int handle, String fileName, byte[] bytes) throws SyncException {
      if (tickling) stopTickles();

      try {
         conduitHandler.writeSortBlock((byte)handle, bytes);
      } catch (ConduitHandlerException e) {
         throw new SyncException("Error Writing Database App Info Block");
      } catch (NotConnectedException e1) {
         throw new SyncException("Not connected.");
      }
   } // end-method

// --------------------------------------------------------------------------

   /** Instructs the device to write the passed record into the open database. The
    *  caller must supply either a valid record ID in the Record object member id or place
    *  zero in this member. A zero instructs the device to append the record as a new
    *  record to the open database.
    *  @param handle Database file handle from an OpenDB or CreateDB call.
    *  @param record Reference to incoming Record object
    */

   static public void writeRec(int handle, Record record) throws IOException {
      if (tickling) stopTickles();
      RawRecordInfo data;
      data = new RawRecordInfo(handle, record.getId(), 0);
      dataFromRec(data, record);
      try {
         record.setId(conduitHandler.writeRecord((byte)handle, DLPRecord.DATA_INCLUDED, 
                        data.recId, data.attribs, (byte)data.catId, data.getBytes()));
      } catch (ConduitHandlerException e) {
         throw new SyncException("Error Writing Record");
      } catch (NotConnectedException e1) {
         throw new SyncException("Not connected.");
      }
   } // end-method

// --------------------------------------------------------------------------

   /** Writes the passed resource into the open database.
    *  This routine instructs the device to write the resource passed in the Record
    *  object member id into the open database.
    *  Use this routine on a remote database consisting of resource type records.
    *  These records typically consist of code resources, such as an executable
    *  program which run on the device, as well as other types of resource like
    *  images or preferences.
    *  @param handle Database file handle from an OpenDB or CreateDB call.
    *  @param record Reference to incoming Record object
    *  @param index Reference to index of the Record object
    */

   static public void writeResourceRec(int handle, Record record) throws IOException {
      if (tickling) stopTickles();
      RawRecordInfo data;
      data = new RawRecordInfo(handle, record.getId(), 0);
      dataFromRec(data, record);
      try {
         record.setId(0);
         conduitHandler.writeResource((byte)handle, data.reserved, (char)data.recId, data.getBytes());
      } catch (ConduitHandlerException e) {
         throw new SyncException("Error Writing Resource Rec");
      } catch (NotConnectedException e1) {
         throw new SyncException("Not connected.");
      }
   } // end-method

// --------------------------------------------------------------------------

   /** Writes the date/time to the device
    *  @param lDate An integer representing the date/time
    */

   static public void writeSysDateTime(int lDate) throws SyncException {
      if (tickling) stopTickles();
      return;      // Not supported.

      // "Error Writing System Date/Time");
   } // end-method

// --------------------------------------------------------------------------

   /** Writes user information to the device.
    *  @param userName The name of the user
    *  @param password The user's password
    */

   static public int writeUserID(UserInfo userInfo) throws SyncException {
      if (tickling) stopTickles();

      // This method is not supported - just return the users current ID.

      // "Error Writing User Info");
      return conduitHandler.getUserInfo().getUserID();
   } // end-method

// --------------------------------------------------------------------------

   /** Conduit uses to keep connection to hand-held device from timing out. Every 7 seconds
    *  HS must talk to device (the hand-held device must hear from PC
    *  or it will close the connection). This function breaks the conduits hold
    *  on the queue and allows PC to call the hand-held device, keeping the connection
    *  open.
    *  @param wMaxMiliSecs
    */

   static public void yieldCycles(int wMaxMiliSecs) throws SyncException {
      if (tickling) return;
      else conduitHandler.startTickles();
      tickling=true;
   } // end-method

// ==========================================================================

} // end-class
