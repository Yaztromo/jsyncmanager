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
// $Id: Synchronizer.java,v 3.21 2005/03/10 17:56:30 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Threads;

import org.jSyncManager.API.Conduit.*;
import org.jSyncManager.API.Protocol.*;
import org.jSyncManager.API.Protocol.Util.*;
import org.jSyncManager.API.Transport.*;
import org.jSyncManager.Transport.*;
import java.util.*;
import java.io.*;

// ==========================================================================

/** The jSyncManager Data Synchronization Engine class.
  * This class encapsulates the jSyncManagers synchronization engine as
  * a seperate Runnable class, allowing it to be incorporated into multithreaded
  * applications which listen to multiple synchronization ports at once.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2005/03/10 17:56:30 $.
  * @version $Revision: 3.21 $
  */

public class Synchronizer implements Runnable, ConduitManager {

   /** Denotes the "Normal" jConduit sync type.    */
   public static final int NORMAL_SYNC = 0;

   /** Denotes the Backup sync type.    */
   public static final int BACKUP_SYNC = 1;

   /** Denotes the Restore sync type.    */
   public static final int RESTORE_SYNC = 2;

   /** This class variable holds the name and e-mail address of the Synchronization engine author. */
   public static final String author = new String("The jSyncManager Team <http://www.jsyncmanager.org>");

   /** Denotes a value for when we are unable to query the device serial number.                   */
   public static final String SERIAL_NUMBER_QUERY_ERROR = "SERIAL READ ERROR";

   /** This variable hold the reference to the PrintWriter to be used for writing status messages. */
   public PrintWriter statusStream = null;
   /** This variable hold the reference to the PrintWriter to be used for writing log messages. */
   public PrintWriter logStream = null;

   /** This variable hold the run state of the sync engine. 
     * <b>true</b> denotes that the engine is running, <b>false</b> denotes that it is no longer running. */
   public volatile boolean running=true;

   private SynchronizerListener parent = null;
   private JHotSync jhsHandler = null;
   private SLPTransportInterface transport;
   private DLPUserInfo userInfo;
   private Vector databaseInfo = new Vector();
   private DLPSystemInfo sysInfo;
   private DLPStorageInfo storInfo;
   private DLPDatabaseListGroup dbList;
   private String userPath;
   private StringBuffer palmSyncLogBuffer = null;
   private boolean runOnce = false;

   private class ConduitList {
      AbstractConduit conduit=null;
      ConduitList next=null;

      ConduitList(AbstractConduit c) {
         conduit=c;
      } // end-inner-constructor
   } // end-inner-class

   private ConduitList root;
   private static String homeDirectory = null;
   private long startTime=0;
   private ResourceBundle rb=ResourceBundle.getBundle("org.jSyncManager.API.Resources.Text.JSyncManAPIResources");

   private class DatabaseFileFilter implements FilenameFilter {
      public boolean accept(File file, String name) {
         // Accept only PRC and PDB files
         if (name.toUpperCase().endsWith("PRC") ||
             name.toUpperCase().endsWith("PDB") ||
             name.toUpperCase().endsWith("PQA")) {
            return true;
         } else {
            return false;
         } /* endif */
      } // end-method
   } // end-class

// ==========================================================================

/**
 * Basic class Constructor.  Only accessible by this class and its subclasses.
 */
protected Synchronizer() {
   userPath = Synchronizer.getHomeDirectory();
} /* end-constructor */

// --------------------------------------------------------------------------

/**
 * Creates a new instance of the Synchronization engine.
 * The Synchronization engine requires callbacks to the implementing application.  The implementing
 * application must thus implement the SynchronizerListener interface to provide these callbacks.
 * @see org.jSyncManager.API.Threads.SynchronizerListener
 * @param transport an instance of the Transport to use.
 * @param listener a handle to the class that implements SynchronizationListener.
 */
public Synchronizer(SLPTransportInterface transport, SynchronizerListener listener) {
   this();
   
   this.transport=transport;
   parent=listener;

   jhsHandler=new JHotSync(transport);
} /* end-constructor */

// ==========================================================================

/** Appends a string of text to the handhelds synchronization log.
  * @param text the text to append to the handhelds sync log.
  */
public synchronized void appendToPalmSyncLog(String text) {
   if (palmSyncLogBuffer==null) palmSyncLogBuffer=new StringBuffer();
   palmSyncLogBuffer.append(text);
   palmSyncLogBuffer.append("\n");
} /* end-method */

// --------------------------------------------------------------------------

/** Runs the backup synchronization procedure.
  * This method is called by startHotSync when the SynchronizationListener's 
  * getSyncType method returns BACKUP_SYNC.
  */

private void backupSync() throws NotConnectedException {
   int l = databaseInfo.size();
   byte dbID = 0;
   String setName = userInfo.getUserName().replace(' ', '_');
   String savePath=Synchronizer.getHomeDirectory() + System.getProperty("file.separator") + setName + ".backup";
   (new File(savePath)).mkdirs();

   setStatus(rb.getString("engine.sync.init"));

   for(int i = 0; i < l; i++) {

      if (Thread.currentThread().isInterrupted()) {
         // Some thread has interrupted us -- so we end here.
         setStatus("Synchronization canceled by thread interruption.");
         setStatus(rb.getString("engine.threadinterrupted"));
         running=false;
         break;
      } /* endif */

      DLPDatabaseInfo dlpdatabaseinfo = (DLPDatabaseInfo)databaseInfo.elementAt(i);
      if(   !dlpdatabaseinfo.checkDatabaseFlag(DLPDatabase.READ_ONLY) &&
            !dlpdatabaseinfo.checkDatabaseFlag(DLPDatabase.DB_OPEN) &&
            !dlpdatabaseinfo.getName().endsWith("_a68k")) {
         setStatus(rb.getString("engine.backup.backingup")+" " + dlpdatabaseinfo.getName());

         try {
            jhsHandler.openConduit();
            dbID = jhsHandler.openDatabase((byte)0, DLPDatabase.READ_MODE, dlpdatabaseinfo.getName());
            int i1 = jhsHandler.getOpenDatabaseInfo(dbID);
            DLPDatabase dlpdatabase;

            if(dlpdatabaseinfo.checkDatabaseFlag(DLPDatabase.RESOURCE_DATABASE)) {
               dlpdatabase = new DLPDatabase(true, dlpdatabaseinfo);
               for(int j = 0; j < i1; j++) {
                  dlpdatabase.addElement(jhsHandler.readResource(dbID, (char)j, (char)0, (char)0xFFFF));
               }
            } else {
               dlpdatabase = new DLPDatabase(false, dlpdatabaseinfo);
               for(int k = 0; k < i1; k++) {
                  dlpdatabase.addElement(jhsHandler.readRecord(dbID, (char)k, (char)0, (char)0xFFFF));
               }
            }
            
            try {
               DLPBlock dlpblock = jhsHandler.getApplicationBlock(dbID, (char)0, (char)0xFFFF);
               dlpdatabase.setApplicationBlock(dlpblock);
            } catch(DLPFunctionCallException ex) {}
            
            try {
               DLPBlock dlpblock1 = jhsHandler.getSortBlock(dbID, (char)0, (char)0xFFFF);
               dlpdatabase.setSortBlock(dlpblock1);
            } catch(DLPFunctionCallException ex) {}
            
            // Save the database here!
            dlpdatabase.exportDatabase(savePath);
            dlpdatabase = null;
         } catch(DLPFunctionCallException dlpfunctioncallexception) {
            setStatus(rb.getString("engine.backup.exception") + " " + dlpdatabaseinfo.getName() + "\n" + dlpfunctioncallexception.toString());
         }
         
         try {
            if(dbID != 0) {
               jhsHandler.closeDatabase(dbID);
            }
         } catch(DLPFunctionCallException dlpfunctioncallexception1) {
            setStatus(rb.getString("engine.backup.closeexception") + " " + dlpdatabaseinfo.getName() + "\n" + dlpfunctioncallexception1.toString());
         }
      }
   }

} /* end-method */

// --------------------------------------------------------------------------

/**
 * Signals the end of the synchronization process.
 * This method will be called internally for a variety of reasons:
 * <OL><LI> the handheld signals that the user has selected its "cancel" button to end the sync,
 * <LI> the sync engine determines that the connection has been lost, or
 * <LI> the thread has been interrupted. </OL>
 * @param state <b>true</b> if this was called when the connection is still established, <b>false</b> otherwise.
 */

private void endHotSync(boolean state) {
   long totalTime=System.currentTimeMillis()-startTime;
   int hours=(int)(totalTime/3600000);
   int minutes=(int)(totalTime/60000 - hours*60);
   int seconds=(int)(totalTime/1000 - hours*60 - minutes*60);
   int millis=(int)(totalTime%1000);
   postToLog(rb.getString("engine.sync.time")+" "+hours+":"+minutes+":"+seconds+"."+millis);

   if(state) {
      try {
         jhsHandler.suspend();
      } catch (NotConnectedException e) {}
   }
   
   postToLog("===================================");
   if (parent!=null) parent.endOfSync(this);
} /* end-method */

// --------------------------------------------------------------------------

/**
 * Code to perform when this object is garbage collected.
 * When finalized, the communications system is also properly closed down.
 */

protected void finalize() throws Throwable {
   jhsHandler.disconnect();
} /* end-method */

// --------------------------------------------------------------------------

/**
 * Called internally to get the conduit with the specified index.
 * @return the AbstractConduit object with the specified index, or null if the index doesn't exist.
 * @param i the index value for the AbstractConduit object to be retrieved.
 */

private AbstractConduit getConduit(int i) {
   return (AbstractConduit)parent.getConduits(this).elementAt(i);
} /* end-method */

// --------------------------------------------------------------------------

/**
 * Called internally to determine how many conduits are to be called.
 * @return the number of Conduits to be called during the sync.
 */

private int getConduitCount() {
   return parent.getConduits(this).size();
} /* end-method */

// --------------------------------------------------------------------------

/**
 * Retrieves a vector containing all the database info objects collected by this Synchronizer.
 * @return a vector containing all of the DLPDatabaseInfo objects collected by the Synchronizer.
 */

public synchronized Vector getDBInfo() {
   return databaseInfo;
} /* end-method */

// --------------------------------------------------------------------------

/** Retrieves the database info for the named database.
  * @param s the name of the database to retreive the info object for.
  * @return the DLPDatabaseInfo object for the requested database.
  * @exception throws a DatabaseNotFoundException if the database named doesn't exist.
  */

public synchronized DLPDatabaseInfo getDBInfo(String s) throws DatabaseNotFoundException {
   for(int i = 0; i < databaseInfo.size(); i++) {
      if(((DLPDatabaseInfo)databaseInfo.elementAt(i)).getName().equals(s)) {
         return (DLPDatabaseInfo)databaseInfo.elementAt(i);
      }
   }
   throw new DatabaseNotFoundException("Database not found: " + s);
} /* end-method */

// --------------------------------------------------------------------------

/**
 * Returns the DLP version for the synchronizing device.
 * @return the DLPVersion object for the synchronizing device.
 */

public synchronized DLPVersion getDLPVersion() {
   return sysInfo.getDlpVersion();
} /* end-method */

// --------------------------------------------------------------------------

/**
 * Returns wether or not popups are allowed by jConduits.
 * This is hard-coded to disallow popups.  This should either be changed or removed in a future release.
 * @return <b>true</b> if popups should be allowed, <b>false</b> otherwise.
 */
public synchronized boolean getPopupState() {
   return false;
} /* end-method */

// --------------------------------------------------------------------------

/**
 * Retrieves the storage info for the synchronizing device.
 * @return The DLPStorageInfo for the synchronizing device.
 */
public synchronized DLPStorageInfo getStorageInfo() {
   return storInfo;
} /* end-method */

// --------------------------------------------------------------------------

/**
 * Retrieves the system info for the synchronizing device.
 * @return The DLPSystemInfo for the synchronizing device.
 */
public synchronized DLPSystemInfo getSystemInfo() {
   return sysInfo;
} /* end-method */

// --------------------------------------------------------------------------

/**
 * Retrieves the user info for the synchronizing device.
 * @return The DLPUserInfo for the synchronizing device.
 */
public synchronized DLPUserInfo getUserInfo() {
   return userInfo;
} /* end-method */

// --------------------------------------------------------------------------

/**
 * This method is used to determine if this jSyncManager instance
 * is listening to a serial port with a cradle, or a serial port with
 * a modem attached.
 * @return <b>true</B> if the attached serial device is a modem, <B>false</B> otherwise.
 */

public synchronized boolean isModemListener() {
   return (transport instanceof ModemTransport);
} /* end-method */

// --------------------------------------------------------------------------

/**
 * This method is called to post text information to the log stream.
 * @param s the text to post to the log stream.
 */

public synchronized void postToLog(String s) {
   if(logStream!=null) {
      logStream.println(s);
      logStream.flush();
   }
} /* end-method */

// --------------------------------------------------------------------------

/** Runs the restore synchronization procedure.
  * This method is called by startHotSync when the SynchronizationListener's 
  * getSyncType method returns RESTORE_SYNC.
  */

private void restoreSync() throws NotConnectedException {
   //DLPDatabaseSet dbSet = parent.getRestoreDatabaseSet();
   File dbPath = parent.getRestoreDatabasePath();

   if (dbPath==null || !dbPath.isDirectory()) {
      postToLog(rb.getString("engine.restore.nullset"));
      return;
   } /* endif */

   // Get the list of databases in a Vector
   File[] dbSet = dbPath.listFiles(new DatabaseFileFilter());

   setStatus(rb.getString("engine.restore.init"));

   for(int i = 0; i < dbSet.length; i++) {

      if (Thread.currentThread().isInterrupted()) {
         // Some thread has interrupted us -- so we end here.
         running=false;
         return;
      } /* endif */

      DLPDatabase currentDB = null;
      try {
           currentDB = DLPDatabase.importFromFile(dbSet[i]);
      } /* endtry */
      catch (DatabaseFormatException e) {
         // Unable to load the database -- skip it
         e.printStackTrace(logStream);
         continue;
      } /* endcatch */

      DLPDatabaseInfo dbInfo = currentDB.getDatabaseInfo();
      byte dbHandle;

      // Handle the case where the database being restored is the Graffiti Shortcuts database.
      if (dbInfo.getCreatorID().equals("graf")) dbInfo.setupToInstallNewer();

      try {
         jhsHandler.openConduit();
      } /* endtry */
      catch (DLPFunctionCallException e) {
         postToLog(rb.getString("engine.restore.openconduitwarning")+"\n"+e.toString());
      } /* endcatch */

      try {
         dbHandle = jhsHandler.createDatabase((byte)0, dbInfo.getCreator(), dbInfo.getType(), dbInfo.getName(), dbInfo.getDatabaseFlags(), (char)dbInfo.getVersion());
      } catch(DLPFunctionCallException ex) {
         dbHandle = 0;

         try {
            jhsHandler.deleteDatabase((byte)0, dbInfo.getName());
            dbHandle = jhsHandler.createDatabase((byte)0, dbInfo.getCreator(), dbInfo.getType(), dbInfo.getName(), dbInfo.getDatabaseFlags(), (char)dbInfo.getVersion());
         } catch(DLPFunctionCallException ex2) {
            postToLog(rb.getString("engine.restore.createremoveerror1")+" \"" + dbInfo.getName() + "\""+rb.getString("engine.restore.createremoveerror2"));
            dbHandle = 0;
            continue;
         }
      }
      
      try {
         setStatus(rb.getString("engine.restore.db")+" " + dbInfo.getName());
         if(currentDB.getApplicationBlock() != null) {
            jhsHandler.writeApplicationBlock(dbHandle, currentDB.getApplicationBlock().getData());
         }
         
         if(currentDB.getSortBlock() != null) {
            jhsHandler.writeSortBlock(dbHandle, currentDB.getSortBlock().getData());
         }
         
         if(dbInfo.checkDatabaseFlag(' ') | dbInfo.getName().equals("NetSync")) {
            jhsHandler.resetSystem();
         }
         
         if(dbInfo.checkDatabaseFlag(DLPDatabase.RESOURCE_DATABASE)) {
            for(int j = 0; j < currentDB.getElements(); j++) {
               try {
                  DLPResource tempRes = (DLPResource)currentDB.getElement(j);
                  jhsHandler.writeResource(dbHandle, tempRes.getResourceType(), tempRes.getResourceID(), tempRes.getData());
               } catch(DLPFunctionCallException e2) {
                  postToLog(rb.getString("engine.restore.writereserror")+" " + e2.toString());
               }
            }
         } else {
            for(int k = 0; k < currentDB.getElements(); k++) {
               try {
                  DLPRecord tempRec = (DLPRecord)currentDB.getElement(k);
                  jhsHandler.writeRecord(dbHandle, (byte)0, 0, tempRec.getAttributes(), tempRec.getCategory(), tempRec.getData());
               } catch(DLPFunctionCallException e3) {
                  postToLog(rb.getString("engine.restore.writerecerror")+" " + e3.toString());
               }
            }
         }
         jhsHandler.closeDatabase(dbHandle);
      } catch(DLPFunctionCallException e4) {
         postToLog(rb.getString("engine.restore.restoreerror1")+" \"" + dbInfo.getName() + "\" "+rb.getString("engine.restore.restoreerror2")+" " + e4.toString());

         try {
            jhsHandler.closeDatabase(dbHandle);
         } catch(DLPFunctionCallException e5) {
            postToLog(rb.getString("engine.restore.closedberror")+" " + e5.toString() + "\n");
         }
      }
   }
   setStatus(rb.getString("engine.restore.complete"));
} /* end-method */

// --------------------------------------------------------------------------

/**
 * Used by java.lang.Thread to start executing the Synchronization engine.
 * This class implements Runnable, and is intended to be put inside a new Thread object.
 * To start the sync engine, call you Thread objects "start()" method.
 */

public void run() {
   startHotSync();
} /* end-method */

// --------------------------------------------------------------------------

/**
 * Sets the PrintSteam object that all logging information should be posted to.
 * @param stream the PrintSteam object that all logging information should be posted to.
 */
public void setLogStream(PrintStream stream) {
   logStream=new PrintWriter(stream);
} /* end-method */

// --------------------------------------------------------------------------

/**
 * Sets the PrintWriter object that all logging information should be posted to.
 * @param stream the PrintWriter object that all logging information should be posted to.
 */
public void setLogStream(PrintWriter stream) {
   logStream=stream;
} /* end-method */

// --------------------------------------------------------------------------

/**
 * Writes a line of text to the status stream.
 * Note that text sent via this method to the status stream will also automatically be 
 * posted to the logging stream as well.
 * @param s the text to post to the status stream.
 */
public synchronized void setStatus(String s) {
   if(statusStream!=null) {
      statusStream.println(s);
      statusStream.flush();
   }
   postToLog(s);
} /* end-method */

// --------------------------------------------------------------------------

/**
 * Sets the PrintSteam object that all sync status information should be posted to.
 * @param stream the PrintSteam object that all sync status information should be posted to.
 */
public synchronized void setStatusStream(java.io.PrintStream stream) {
   statusStream=new PrintWriter(stream);
} /* end-method */

// --------------------------------------------------------------------------

/**
 * Sets the PrintWriter object that all sync status information should be posted to.
 * @param stream the PrintWriter object that all sync status information should be posted to.
 */
public synchronized void setStatusStream(java.io.PrintWriter stream) {
   statusStream=stream;
} /* end-method */

// --------------------------------------------------------------------------

/** Runs the standard (jConduit) synchronization procedure.
  * This method is called by startHotSync when the SynchronizationListener's 
  * getSyncType method returns NORMAL_SYNC.
  */

private void standardSync() throws NotConnectedException {
   int i;
   ConduitHandler conduithandler = new ConduitHandler(this, jhsHandler);

   // Start by sorting the conduits
   root=null;
   ConduitList curr, prev, temp;
   for (i=0;i<getConduitCount();i++) {
      if (root==null) {
         // Set the first element as the root
         root=new ConduitList(getConduit(i));
         continue;
      }

      curr=root;
      prev=null;
      
      while (getConduit(i)!=null && curr!=null && getConduit(i).getPriority()<curr.conduit.getPriority()) {
         prev=curr;
         curr=curr.next;
      }

      if (curr==null) {
         // We hit the end of the list -- stick us at the back
         temp=new ConduitList(getConduit(i));
         prev.next=temp;
         continue;
      } else {
         // We stopped somewhere else in the list -- add to the current position
         temp=new ConduitList(getConduit(i));
         temp.next=curr;
         if (prev!=null) prev.next=temp;

         if (curr==root) {
            // We just inserted before the root -- make temp the new root
            root=temp;
         }
      }
   }

   curr=root;
   setStatus(rb.getString("engine.sync.start"));

   while (curr!=null) {

      if (Thread.currentThread().isInterrupted()) {
         // Some thread has interrupted us -- so we end here.
         running=false;
         break;
      } /* endif */

      setStatus(rb.getString("engine.sync.conduit.calling")+" " + curr.conduit.toString() + "...");
      try {
         jhsHandler.openConduit();
         curr.conduit.startSync(conduithandler, getUserInfo());
      } catch(DLPFunctionCallException ex) {
         setStatus(rb.getString("engine.sync.syncerror")+" " + curr.conduit.toString() + "!");
         postToLog(ex.toString());
      } catch (RuntimeException rte) {
         setStatus(rb.getString("engine.sync.syncerror")+" " + curr.conduit.toString() + "!");
         postToLog(rte.toString());
         rte.printStackTrace(System.err);
         try {
            conduithandler.closeAllDatabases();
         } catch (ConduitHandlerException e) {
            postToLog(rb.getString("engine.sync.closealldbfailure"));
         } // end-catch
      } finally {
         curr=curr.next;
      }
   }

   if (Thread.currentThread().isInterrupted()) {
      // Some thread has interrupted us -- so we end here.
      running=false;
      return;
   } /* endif */

   try {
      jhsHandler.openConduit();
      if (!(System.getProperty("jsyncman.bypassdefault")!=null && System.getProperty("jsyncman.bypassdefault").equals("true")) && parent.getDefaultConduit(this)!=null) {
         setStatus(rb.getString("engine.defaultconduit.backup"));
         parent.getDefaultConduit(this).startSync(conduithandler, getUserInfo());
      }
   } catch(Throwable throwable) {
      setStatus(rb.getString("engine.defaultconduit.exception")+" " + throwable.toString());
      throwable.printStackTrace(System.err);
   }
   
   setStatus(rb.getString("engine.sync.finalizing"));
   return;
} /* end-method */

// --------------------------------------------------------------------------

/** Starts the synchronization engine.
 */

private void startHotSync() {
   boolean flag;
   running=true;

   // .......................................................................

   do {
      flag = true;
      Runtime.getRuntime().runFinalization();
      Runtime.getRuntime().gc();

      try {
         setStatus(rb.getString("engine.sync.waiting"));
         palmSyncLogBuffer=new StringBuffer();
         jhsHandler.connect();
         startTime=System.currentTimeMillis();
         
         postToLog(rb.getString("engine.sync.syncstarttime")+" "+new java.util.Date().toString());
         setStatus(rb.getString("engine.sync.start"));
         if(parent!=null) parent.startOfSync(this);

         if (Thread.currentThread().isInterrupted()) {
            // Some thread has interrupted us -- so we end here.
            setStatus(rb.getString("engine.threadinterrupted"));
            endHotSync(true);
            running=false;
            break;
         } /* endif */

   // .......................................................................

         if(flag) {
            try {
               // Get the System Info
               //jhsHandler.openConduit();
               setStatus(rb.getString("engine.sync.getsysinfo"));
               sysInfo = jhsHandler.getSystemInfo();
               //postToLog(sysInfo.toString());
            } catch(DLPFunctionCallException dlpfunctioncallexception) {
               if (dlpfunctioncallexception.getErrorCode()==DLP_Packet.ERR_CANCEL_SYNC) {
                  setStatus(rb.getString("engine.sync.usercancelled"));
                  endHotSync(true);
                  continue;
               } else {
                  setStatus(rb.getString("engine.sync.initerror")+" " + dlpfunctioncallexception.toString());
               }
            } 

   // .......................................................................

         try {
            // Get the user info
            jhsHandler.openConduit();
            userInfo = jhsHandler.getUserInfo();
            if(userInfo.getUserName() == null) throw new DLPFunctionCallException(DLPFunctionCallException.NO_DLP_ERROR);
            setStatus(rb.getString("engine.sync.owner")+" " + userInfo.getUserName());
            parent.processUser(userInfo, this);
         } catch(DLPFunctionCallException ex) {
            if (ex.getErrorCode()==DLP_Packet.ERR_CANCEL_SYNC) {
               setStatus(rb.getString("engine.sync.usercancelled"));
               endHotSync(true);
               continue;
            } else {
               // If there is no existing user info, set it now
               jhsHandler.startTickles();
               if(parent!=null && parent.getSyncType(this)!=RESTORE_SYNC) {
                  try {
                     DLPUserInfo userInfo=parent.getNewUserInfo(this);
                     jhsHandler.stopTickles();
                     if(userInfo!=null) jhsHandler.setUserInfo(userInfo);
                     else {
                        setStatus(rb.getString("engine.sync.nouserinfo"));
                        endHotSync(true);
                        continue;
                     } // end-if
                  } catch(DLPFunctionCallException ex2) {
                     setStatus(rb.getString("engine.sync.userinfo.writeerror"));
                  }
               }
            }
         } 

         if (Thread.currentThread().isInterrupted()) {
            // Some thread has interrupted us -- so we end here.
            setStatus(rb.getString("engine.threadinterrupted"));
            endHotSync(true);
            running=false;
            break;
         } /* endif */

   // .......................................................................

         // Try to get the device serial number
         String serialNumber;

         // Check to see if the Queries database is available         
         try {
            byte dbID = jhsHandler.openDatabase((byte)0, DLPDatabase.READ_MODE, "Queries");
         
            DLPRecord rec = jhsHandler.readRecord(dbID, (char)2, (char)14, (char)12);
            jhsHandler.closeDatabase(dbID);
      
            serialNumber = new String(rec.getData());
         } catch (DLPFunctionCallException fce) {
            String rpcProperty = System.getProperty("jsyncman.enable_rpc_snum");
            if (rpcProperty!=null && rpcProperty.toLowerCase().equals("true")) {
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
                  RPCPacket ret=jhsHandler.processRPC(pkt);
                  // Parameter 2 has what we requested.
                  serialNumber = new String(ret.getParamData(2));
               } catch(DLPFunctionCallException fce2) {
                  serialNumber = SERIAL_NUMBER_QUERY_ERROR;
               } // end-catch
            } else {
               serialNumber = SERIAL_NUMBER_QUERY_ERROR;
            } // end-if
         } // end-catch

   // .......................................................................

         if((userInfo==null && parent.getSyncType(this)!=RESTORE_SYNC) || !parent.validateUser(userInfo, serialNumber, this)) {
            // jSyncManager Security Check
            setStatus(rb.getString("engine.sync.userinfo.notallowed"));
            try {
               jhsHandler.addSyncLogEntry(rb.getString("engine.sync.notallowed.log"));
            } catch(DLPFunctionCallException exception) {
               if (exception.getErrorCode()==DLP_Packet.ERR_CANCEL_SYNC) {
                  setStatus(rb.getString("engine.sync.usercancelled"));
               } else {
                  setStatus(rb.getString("engine.sync.initerror")+" " + exception.toString());
               }
            } // end-catch
            endHotSync(true);
            continue;
         } // end-if

         if (Thread.currentThread().isInterrupted()) {
            // Some thread has interrupted us -- so we end here.
            setStatus(rb.getString("engine.threadinterrupted"));
            endHotSync(true);
            running=false;
            break;
         } /* endif */

   // .......................................................................

            try {
               // Get the Storage Info
               jhsHandler.openConduit();
               setStatus(rb.getString("engine.sync.getstorageinfo"));
               storInfo = jhsHandler.getStorageInfo((byte)0);
               //postToLog(storInfo.toString());
            } catch(DLPFunctionCallException dlpfunctioncallexception1) {
               if (dlpfunctioncallexception1.getErrorCode()==DLP_Packet.ERR_CANCEL_SYNC) {
                  setStatus(rb.getString("engine.sync.usercancelled"));
                  endHotSync(true);
                  continue;                  
               } else {
                  setStatus(rb.getString("engine.sync.initerror")+" " + dlpfunctioncallexception1.toString());
               }
            }  

   // .......................................................................

            if(parent.useTimeSync(this) && (sysInfo.getCompatibilityVersion().getVersion()<3.1f
               ||sysInfo.getCompatibilityVersion().getVersion()>3.99f) ) {
               // Synchronize the date/time
               setStatus(rb.getString("engine.sync.datetime"));
               try {
                  jhsHandler.openConduit();
                  jhsHandler.setTime(new GregorianCalendar());
               } catch(DLPFunctionCallException dlpfunctioncallexception2) {
                  if (dlpfunctioncallexception2.getErrorCode()==DLP_Packet.ERR_CANCEL_SYNC) {
                     setStatus(rb.getString("engine.sync.usercancelled"));
                     endHotSync(true);
                     continue;
                  } else {
                     setStatus(rb.getString("engine.sync.initerror")+" " + dlpfunctioncallexception2.toString());
                  }
               } 
            }
            
            if (Thread.currentThread().isInterrupted()) {
               // Some thread has interrupted us -- so we end here.
               setStatus(rb.getString("engine.threadinterrupted"));
               endHotSync(true);
               running=false;
               break;
            } /* endif */

   // .......................................................................

            try {
               // Retrieve the database Info.
               setStatus(rb.getString("engine.sync.dbinfo"));
               DLPDatabaseInfo dbInfoTemp;

               databaseInfo.removeAllElements();
               float dlpVersion;

               try {
                  dlpVersion=(float)sysInfo.getDlpVersion().getMajorVersion()+(float)(sysInfo.getDlpVersion().getMinorVersion()/10f);
               } catch (Throwable t) {
                  // Assume v1.0:
                  dlpVersion=1.0f;
               }

               int i=0, j=0;
               do {
                  i=0;
                  jhsHandler.openConduit();
                  dbList = jhsHandler.getDatabaseList((byte)(DLPDatabase.SEARCH_RAM_BASED_DB_FLAG | DLPDatabase.SEARCH_ROM_BASED_DB_FLAG | (dlpVersion>=1.2?DLPDatabase.READ_MULTI_FLAG:0)), (byte)0, (char)j);
                  do {
                     dbInfoTemp=(DLPDatabaseInfo)dbList.nextElement();
                     databaseInfo.addElement(dbInfoTemp);
                     i++;
                  } while (i<dbList.getActualCount());
                  j=dbList.getLastIndex()+1;

                  if (Thread.currentThread().isInterrupted()) {
                     // Some thread has interrupted us -- so we end here.
                     setStatus(rb.getString("engine.threadinterrupted"));
                     endHotSync(true);
                     running=false;
                     break;
                  } /* endif */
               } while (dbList.hasMoreElements());
            } catch(DLPFunctionCallException dlpfunctioncallexception3) {
               if (dlpfunctioncallexception3.getErrorCode()==DLP_Packet.ERR_CANCEL_SYNC) {
                  setStatus(rb.getString("engine.sync.usercancelled"));
                  endHotSync(true);
                  continue;
               } else {
                  setStatus(rb.getString("engine.sync.initerror")+" " + dlpfunctioncallexception3.toString());
               }
            } 

   // .......................................................................

            if (Thread.currentThread().isInterrupted()) {
               // Some thread has interrupted us -- so we end here.
               setStatus(rb.getString("engine.threadinterrupted"));
               endHotSync(true);
               running=false;
               break;
            } /* endif */

            try {
               jhsHandler.openConduit();
            } catch (DLPFunctionCallException dlpE2) {
               if (dlpE2.getErrorCode()==DLP_Packet.ERR_CANCEL_SYNC) {
                  setStatus(rb.getString("engine.sync.usercancelled"));
                  endHotSync(true);
                  continue;
               } else {
                  setStatus(rb.getString("engine.sync.initerror")+" " + dlpE2.toString());
               }
            } 

   // .......................................................................

            if(parent!=null) parent.midSync(this);
            if(parent!=null && parent.getSyncType(this)==BACKUP_SYNC) {
               backupSync();
            } else {
               if(parent!=null && parent.getSyncType(this)==RESTORE_SYNC) {
                  restoreSync();
               } else {
                  standardSync();
               }
            }
            
   // .......................................................................

            try {
               appendToPalmSyncLog(rb.getString("engine.sync.complete")+" " + new GregorianCalendar().getTime().toString());
               jhsHandler.addSyncLogEntry(palmSyncLogBuffer.toString());
               userInfo.setLastSyncDate(new GregorianCalendar());
               // Hopefully this is going to be sufficiently unique for each host!
               userInfo.setLastHostID(java.net.InetAddress.getLocalHost().hashCode());
               jhsHandler.setUserInfo(userInfo);
            } catch(Exception exception1) {
               setStatus(rb.getString("engine.sync.log.writeerror")+" " + exception1.toString());
            }
            setStatus(rb.getString("engine.sync.success"));
         }
         endHotSync(true);

         if (Thread.currentThread().isInterrupted()) {
            // Some thread has interrupted us -- so we end here.
            running=false;
            break;
         } /* endif */

   // .......................................................................


      } catch(NotConnectedException ex) {
         setStatus(rb.getString("engine.sync.lostconnection"));
         endHotSync(false);
         continue;
      } catch(SecurityException t) {
         postToLog(rb.getString("engine.sync.fatalexception")+"\n"+t.toString());
         setStatus(rb.getString("engine.sync.aborting"));
         endHotSync(false);
         continue;
      } 
   } while(running & !runOnce);

   // If we get here, the synchronizer thread is being shut-down, so clean everything up, and close off the transport.
   try {
      running=false; // Added in case Run-Once was enabled and the reason for falling through.
      jhsHandler.disconnect();
      transport.close();
   } /* endtry */
   catch (Exception e) {
      System.err.println("\nA synchronizer thread was unable to close down the protocol stack or its transport due to:");
      e.printStackTrace(System.err);
   } /* endcatch */
} /* end-method */

// --------------------------------------------------------------------------

/**
 * Requests a stop to the synchronization engine.
 * Note that calling this method merely flags the synchronization engine to force it
 * to stop <u>after</u> the end of the next synchronization.
 * For a more immediate (but still controlled) end to the sync engine, interrupt it's thread.
 */
public synchronized void stopSync() {
   running=false;
} /* end-method */

// --------------------------------------------------------------------------

/** Retrieves the jSyncManager Home directory.
  * This method returns the user.home directory.  However, the user may override this using
  * the jsyncman.home property.
  * @return the jSyncManager Home directory.
  */

public static String getHomeDirectory() {
   if (homeDirectory != null) return homeDirectory;

   StringBuffer sb=new StringBuffer();
   String jsmhome=System.getProperty("jsyncman.home");
   if (jsmhome==null) {
      // user.home should always exist, so we won't bother to check.
      jsmhome=System.getProperty("user.home");
   } /* endif */
   
   sb.append(jsmhome);

   if (!jsmhome.endsWith(File.separator)) sb.append(File.separator);
   sb.append(".jsyncmanager");

   homeDirectory=sb.toString();
   File homeDir=new File(homeDirectory);
   if (!homeDir.exists()) homeDir.mkdirs();

   return homeDirectory;
} // end-method

// --------------------------------------------------------------------------

/** Sets this synchronizers run once mode.
  * @param mode <B>true</B> if this Synchronizer should run only once, <B>false</B> otherwise.
  */
public void setRunOnceMode(boolean mode) {
   runOnce = mode;
} // end-method

// ==========================================================================

} /* end-class */
