// --------------------------------------------------------------------------
// The jSyncManager Project -- Source File.
// Copyright (c) 1998 - 2002 Brad BARCLAY <bbarclay@jsyncmanager.org>
// --------------------------------------------------------------------------
// OSI Certified Open Source Software
// --------------------------------------------------------------------------
//
// This program is free software; you can redistribute it and/or modify it 
// under the terms of the GNU General Public License as published by the Free 
// Software Foundation; either version 2 of the License, or (at your option) 
// any later version.
//
// This program is distributed in the hope that it will be useful, but WITHOUT
// ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or 
// FITNESS FOR A PARTICULAR PURPOSE. See the GNU General Public License for 
// more details.
//
// You should have received a copy of the GNU General Public License along 
// with this program; if not, write to the Free Software Foundation, Inc., 
// 59 Temple Place, Suite 330, Boston, MA 02111-1307 USA
//
// --------------------------------------------------------------------------
// $Id: Synchronizer.java,v 2.90 2002/12/17 21:49:21 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Threads;

import org.jSyncManager.Conduit.*;
import org.jSyncManager.API.Conduit.*;
import org.jSyncManager.API.Protocol.*;
import org.jSyncManager.API.Protocol.Util.*;
import org.jSyncManager.API.Transport.*;
import org.jSyncManager.Transport.*;
import java.util.*;
import java.io.*;

// ==========================================================================

/**
  * This class encapsulates the jSyncManagers synchronization engine as
  * a seperate Runnable class, allowing it to be incorporated into multithreaded
  * applications which listen to multiple synchronization ports at once.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * @author Lost modified by: $Author: yaztromo $ on $Date: 2002/12/17 21:49:21 $.
  * @version $Revision: 2.90 $
  */

public class Synchronizer implements Runnable, ConduitManager {

   /** Denotes the "Normal" jConduit sync type.    */
	public static final int NORMAL_SYNC = 0;
   /** Denotes the Backup sync type.    */
	public static final int BACKUP_SYNC = 1;
   /** Denotes the Restore sync type.    */
	public static final int RESTORE_SYNC = 2;
   /** This class variable holds the version of this Synchronizer Engine.     */
   protected static final String version = "$Revision: 2.90 $";
   /** This class variable holds the name and e-mail address of the Synchronization engine author. */
	public static final String author = new String("The jSyncManager Team <http://www.jsyncmanager.org>");

   /** This class variable holds the state of this Synchronizer engine.       */
   protected static final String state = "$State: Exp $";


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
	private String restoreName;
	private boolean initializing = false;
	private StringBuffer palmSyncLogBuffer = null;

	class ConduitList {
		AbstractConduit conduit=null;
		ConduitList next=null;

		ConduitList(AbstractConduit c) {
			conduit=c;
		}
	}

	private ConduitList root;
   private static String homeDirectory = null;
   private long startTime=0;

// ==========================================================================

/**
 * Basic class Constructor.  Only accessible by this class and it's subclasses.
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
 * @param syncSpeed the synchronization speed to use (for dock and modem sync).
 * @param listener a handle to the class that implements SynchronizationListener.
 */
public Synchronizer(SLPTransportInterface transport, SynchronizerListener listener) {
   this();
	
	this.transport=transport;
	parent=listener;

	jhsHandler=new JHotSync(transport);
   if (transport instanceof SerialTransportInterface) 
      jhsHandler.setSpeed(((SerialTransportInterface)transport).getPreferredSyncSpeed());
} /* end-constructor */

// ==========================================================================

/**
 * Appends a string of text to the handhelds synchronization log.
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
	byte byte0 = 0;
	DLPDatabaseSet dlpdatabaseset = new DLPDatabaseSet();
	setStatus("Starting PalmPilot Backup...");

	for(int i = 0; i < l; i++) {

      if (Thread.currentThread().isInterrupted()) {
         // Some thread has interrupted us -- so we end here.
         setStatus("Synchronization canceled by thread interruption.");
         running=false;
         break;
      } /* endif */

		DLPDatabaseInfo dlpdatabaseinfo = (DLPDatabaseInfo)databaseInfo.elementAt(i);
		if((!dlpdatabaseinfo.checkDatabaseFlag('\002')) & (!dlpdatabaseinfo.checkDatabaseFlag('\u8000'))) {
			setStatus("Backing up " + dlpdatabaseinfo.getName());

			try {
				jhsHandler.openConduit();
				byte0 = jhsHandler.openDatabase((byte)0, (byte)-128, dlpdatabaseinfo.getName());
				int i1 = jhsHandler.getOpenDatabaseInfo(byte0);
				DLPDatabase dlpdatabase;

				if(dlpdatabaseinfo.checkDatabaseFlag('\001')) {
					dlpdatabase = new DLPDatabase(true, dlpdatabaseinfo);
					for(int j = 0; j < i1; j++) {
						dlpdatabase.addElement(jhsHandler.readResource(byte0, (char)j, (char)0, '\uFFFF'));
					}
				} else {
					dlpdatabase = new DLPDatabase(false, dlpdatabaseinfo);
					for(int k = 0; k < i1; k++) {
						dlpdatabase.addElement(jhsHandler.readRecord(byte0, (char)k, (char)0, '\uFFFF'));
					}
				}
				
				try {
					DLPBlock dlpblock = jhsHandler.getApplicationBlock(byte0, 0, 65535);
					dlpdatabase.setApplicationBlock(dlpblock);
				} catch(DLPFunctionCallException ex) {}
				
				try {
					DLPBlock dlpblock1 = jhsHandler.getSortBlock(byte0, 0, 65535);
					dlpdatabase.setSortBlock(dlpblock1);
				} catch(DLPFunctionCallException ex) {}
				
				dlpdatabaseset.addDatabase(dlpdatabase);
				dlpdatabase = null;
			} catch(DLPFunctionCallException dlpfunctioncallexception) {
				setStatus("Exception encountered during backup of database: " + dlpdatabaseinfo.getName() + "\n" + dlpfunctioncallexception.toString());
			}
			
			try {
				if(byte0 != 0) {
					jhsHandler.closeDatabase(byte0);
				}
			} catch(DLPFunctionCallException dlpfunctioncallexception1) {
				setStatus("Exception encountered during close of database: " + dlpdatabaseinfo.getName() + "\n" + dlpfunctioncallexception1.toString());
			}
		}
	}

	try {
		String s = userInfo.getUserName().replace(' ', '_');
		dlpdatabaseset.writeToFile(userPath + System.getProperty("file.separator") + s + ".backup");
	} catch(IOException ioexception) {
		setStatus("Exception during write of backup file: " + ioexception.toString());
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
   postToLog("Sync Time: "+hours+":"+minutes+":"+seconds+"."+millis);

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
	boolean flag = false;
	DLPDatabaseSet dlpdatabaseset = new DLPDatabaseSet();
	Object obj = null;
	Object obj1 = null;

	try {
		dlpdatabaseset = new DLPDatabaseSet(restoreName);
	} catch(Exception ioexception) {
		setStatus("Exception during read of backup file: " + ioexception.toString());
		return;
	}
	
	setStatus("Starting PalmPilot Restore...");

	for(int i = 0; i < dlpdatabaseset.databaseCount(); i++) {

      if (Thread.currentThread().isInterrupted()) {
         // Some thread has interrupted us -- so we end here.
         running=false;
         return;
      } /* endif */

		DLPDatabase dlpdatabase = dlpdatabaseset.getDatabase(i);
		DLPDatabaseInfo dlpdatabaseinfo = dlpdatabase.getDatabaseInfo();
		byte byte0;

		try {
			byte0 = jhsHandler.createDatabase((byte)0, dlpdatabaseinfo.getCreator(), dlpdatabaseinfo.getType(), dlpdatabaseinfo.getName(), dlpdatabaseinfo.getDatabaseFlags(), (char)dlpdatabaseinfo.getVersion());
		} catch(DLPFunctionCallException ex) {
			byte0 = 0;

			try {
				jhsHandler.deleteDatabase((byte)0, dlpdatabaseinfo.getName());
				byte0 = jhsHandler.createDatabase((byte)0, dlpdatabaseinfo.getCreator(), dlpdatabaseinfo.getType(), dlpdatabaseinfo.getName(), dlpdatabaseinfo.getDatabaseFlags(), (char)dlpdatabaseinfo.getVersion());
			} catch(DLPFunctionCallException ex2) {
				setStatus("Unable to create or remove database \"" + dlpdatabaseinfo.getName() + "\"; skipping restore.");
				byte0 = 0;
				continue;
			}
		}
		
		try {
			setStatus("Restoring database " + dlpdatabaseinfo.getName());
			if(dlpdatabase.getApplicationBlock() != null) {
				jhsHandler.writeApplicationBlock(byte0, dlpdatabase.getApplicationBlock().getData());
			}
			
			if(dlpdatabase.getSortBlock() != null) {
				jhsHandler.writeSortBlock(byte0, dlpdatabase.getSortBlock().getData());
			}
			
			if(dlpdatabaseinfo.checkDatabaseFlag(' ') | dlpdatabaseinfo.getName().equals("NetSync")) {
				jhsHandler.resetSystem();
			}
			
			if(dlpdatabaseinfo.checkDatabaseFlag('\001')) {
				for(int j = 0; j < dlpdatabase.getElements(); j++) {
					try {
						DLPResource dlpresource = (DLPResource)dlpdatabase.getElement(j);
						jhsHandler.writeResource(byte0, dlpresource.getResourceType(), dlpresource.getResourceID(), dlpresource.getData());
					} catch(DLPFunctionCallException dlpfunctioncallexception) {
						setStatus("% *** Exception encountered while writing resource: " + dlpfunctioncallexception.toString());
					}
				}
			} else {
				for(int k = 0; k < dlpdatabase.getElements(); k++) {
					try {
						DLPRecord dlprecord = (DLPRecord)dlpdatabase.getElement(k);
						jhsHandler.writeRecord(byte0, (byte)0, 0, dlprecord.getAttributes(), dlprecord.getCategory(), dlprecord.getData());
					} catch(DLPFunctionCallException dlpfunctioncallexception1) {
						setStatus("% *** Exception encountered while writing record: " + dlpfunctioncallexception1.toString());
					}
				}
			}
			jhsHandler.closeDatabase(byte0);
		} catch(DLPFunctionCallException dlpfunctioncallexception2) {
			setStatus("Unable to restore database \"" + dlpdatabaseinfo.getName() + "\" due to exception: " + dlpfunctioncallexception2.toString());

			try {
				jhsHandler.closeDatabase(byte0);
			} catch(DLPFunctionCallException dlpfunctioncallexception3) {
				setStatus("% Error encountered closing database: " + dlpfunctioncallexception3.toString() + "\n");
			}
		}
	}
	setStatus("Restore complete!");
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
 * Sets the desired synchronization speed for serial docking station connections.
 * All serial docking stations start syncing at 9600bps.  However, at the start of the sync,
 * the sync speed is negotiated between the host and device, using the lower of the two offered speeds.
 * Setting this value will allow the host to offer the specified speed at the start of the next sync.
 * Note that this speed is ignored for all other connection types.
 * @param speed the desired synchronization speed for serial docking station connections.
 */
public void setSpeed(int speed) {
	jhsHandler.setSpeed(speed);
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
		
		while (getConduit(i).getPriority()<curr.conduit.getPriority() && curr!=null) {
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
	setStatus("Starting Synchronization...");

	while (curr!=null) {

      if (Thread.currentThread().isInterrupted()) {
         // Some thread has interrupted us -- so we end here.
         running=false;
         break;
      } /* endif */

		setStatus("Calling Conduit " + curr.conduit.toString() + "...");
		try {
			jhsHandler.openConduit();
			curr.conduit.startSync(conduithandler, getUserInfo());
		} catch(DLPFunctionCallException ex) {
			setStatus("Encountered error syncing " + curr.conduit.toString() + "!");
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
			setStatus("Backing up flagged Databases");
			parent.getDefaultConduit(this).startSync(conduithandler, getUserInfo());
		}
	} catch(Throwable throwable) {
		setStatus("Caught exception in default conduit: " + throwable.toString());
	}
	
	setStatus("Finalizing Sync...");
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
			setStatus("Waiting for Wakeup.");
			palmSyncLogBuffer=new StringBuffer();
			jhsHandler.connect();
         startTime=System.currentTimeMillis();
			
			postToLog("Synchronization started at: "+new java.util.Date().toString());
			setStatus("Starting HotSync Session...");
			if(parent!=null) parent.startOfSync(this);

         if (Thread.currentThread().isInterrupted()) {
            // Some thread has interrupted us -- so we end here.
            setStatus("Synchronization canceled by thread interruption.");
            endHotSync(true);
            running=false;
            break;
         } /* endif */

   // .......................................................................

			if(flag) {
				try {
					// Get the System Info
					//jhsHandler.openConduit();
					setStatus("Retrieving System Info.");
					sysInfo = jhsHandler.getSystemInfo();
					//postToLog(sysInfo.toString());
				} catch(DLPFunctionCallException dlpfunctioncallexception) {
					if (dlpfunctioncallexception.getErrorCode()==DLP_Packet.ERR_CANCEL_SYNC) {
						setStatus("Synchronization canceled by user.");
						endHotSync(true);
						continue;
					} else {
						setStatus("*** (2)Error encountered during sync initialization: " + dlpfunctioncallexception.toString());
					}
				} 

   // .......................................................................

			try {
				// Get the user info
				jhsHandler.openConduit();
				userInfo = jhsHandler.getUserInfo();
				if(userInfo.getUserName() == null) throw new DLPFunctionCallException(DLPFunctionCallException.NO_DLP_ERROR);
				setStatus("PalmPilot Owner: " + userInfo.getUserName());
				parent.processUser(userInfo, this);
			} catch(DLPFunctionCallException ex) {
				if (ex.getErrorCode()==DLP_Packet.ERR_CANCEL_SYNC) {
					setStatus("Synchronization canceled by user.");
					endHotSync(true);
					continue;
				} else {
					// If there is no existing user info, set it now
					jhsHandler.startTickles();
					if(parent!=null && parent.getSyncType(this)==RESTORE_SYNC) {
						try {
							DLPUserInfo userInfo=parent.getNewUserInfo(this);
							if(userInfo!=null) jhsHandler.setUserInfo(userInfo);
							else endHotSync(false);
							continue;
						} catch(DLPFunctionCallException ex2) {
							setStatus("Unable to write user info!");
						}
					}
					jhsHandler.stopTickles();
				}
			} 

         if (Thread.currentThread().isInterrupted()) {
            // Some thread has interrupted us -- so we end here.
            setStatus("Synchronization canceled by thread interruption.");
            endHotSync(true);
            running=false;
            break;
         } /* endif */

   // .......................................................................

			if(!parent.validateUser(userInfo.getUserID(), this)) {
				// jSyncManager Security Check
				setStatus("User not allowed to synchronize!  Aborting...");
				try {
					jhsHandler.addSyncLogEntry("Unable to synchronize data as this Palm's user ID does not pass the hosts security check.  Synchronization aborted.");
				} catch(DLPFunctionCallException exception) {
					if (exception.getErrorCode()==DLP_Packet.ERR_CANCEL_SYNC) {
						setStatus("Synchronization canceled by user.");
						endHotSync(true);
						continue;
					} else {
						setStatus("*** (1)Error encountered during sync initialization: " + exception.toString());
					}
				} 
				flag = false;
			}

         if (Thread.currentThread().isInterrupted()) {
            // Some thread has interrupted us -- so we end here.
            setStatus("Synchronization canceled by thread interruption.");
            endHotSync(true);
            running=false;
            break;
         } /* endif */

   // .......................................................................

				try {
					// Get the Storage Info
					jhsHandler.openConduit();
					setStatus("Retrieving Storage Info.");
					storInfo = jhsHandler.getStorageInfo((byte)0);
				} catch(DLPFunctionCallException dlpfunctioncallexception1) {
					if (dlpfunctioncallexception1.getErrorCode()==DLP_Packet.ERR_CANCEL_SYNC) {
						setStatus("Synchronization cancelled by user.");
						endHotSync(true);
						continue;						
					} else {
						setStatus("*** (3)Error encountered during sync initialization: " + dlpfunctioncallexception1.toString());
					}
				}  

   // .......................................................................

				if(parent.useTimeSync(this) && (sysInfo.getCompatibilityVersion().getVersion()<3.1f
					||sysInfo.getCompatibilityVersion().getVersion()>3.99f) ) {
					// Synchronize the date/time
					setStatus("Synchronizing Date/Time");
					try {
						jhsHandler.openConduit();
						jhsHandler.setTime(new GregorianCalendar());
					} catch(DLPFunctionCallException dlpfunctioncallexception2) {
						if (dlpfunctioncallexception2.getErrorCode()==DLP_Packet.ERR_CANCEL_SYNC) {
							setStatus("Synchronization canceled by user.");
							endHotSync(true);
							continue;
						} else {
							setStatus("*** (4)Error encountered during sync initialization: " + dlpfunctioncallexception2.toString());
						}
					} 
				}
				
            if (Thread.currentThread().isInterrupted()) {
               // Some thread has interrupted us -- so we end here.
               setStatus("Synchronization canceled by thread interruption.");
               endHotSync(true);
               running=false;
               break;
            } /* endif */

   // .......................................................................

				try {
					// Retrieve the database Info.
					setStatus("Retrieving Database Info...");
					DLPDatabaseInfo dbInfoTemp;
					DLPStorageInfo storeInfo;

					databaseInfo.removeAllElements();
					float dlpVersion;

					try {
						dlpVersion=(float)sysInfo.getDlpVersion().getMajorVersion()+(float)(sysInfo.getDlpVersion().getMinorVersion()/10f);
					} catch (Throwable t) {
						// Assume v1.0:
						dlpVersion=1.0f;
					}

   // .......................................................................

					try {
						storeInfo=jhsHandler.getStorageInfo((byte)0);
					} catch(DLPFunctionCallException dlpfunctioncallexception3) {
						setStatus("*** (4.5)Error encountered during sync initialization: " + dlpfunctioncallexception3.toString());
					}
					
   // .......................................................................

					int i=0, j=0;
					do {
						i=0;
						jhsHandler.openConduit();
						dbList = jhsHandler.getDatabaseList((byte)(DLPDatabase.RAM_BASED_DB_FLAG | DLPDatabase.ROM_BASED_DB_FLAG | (dlpVersion>=1.2?DLPDatabase.READ_MULTI_FLAG:0)), (byte)0, (char)j);
						do {
							dbInfoTemp=(DLPDatabaseInfo)dbList.nextElement();
							databaseInfo.addElement(dbInfoTemp);
							i++;
						} while (i<dbList.getActualCount());
						j=dbList.getLastIndex()+1;

                  if (Thread.currentThread().isInterrupted()) {
                     // Some thread has interrupted us -- so we end here.
                     setStatus("Synchronization canceled by thread interruption.");
                     endHotSync(true);
                     running=false;
                     break;
                  } /* endif */
					} while (dbList.hasMoreElements());
				} catch(DLPFunctionCallException dlpfunctioncallexception3) {
					if (dlpfunctioncallexception3.getErrorCode()==DLP_Packet.ERR_CANCEL_SYNC) {
						setStatus("Synchronization canceled by user.");
						endHotSync(true);
						continue;
					} else {
						setStatus("*** (5)Error encountered during sync initialization: " + dlpfunctioncallexception3.toString());
					}
				} 

   // .......................................................................

            if (Thread.currentThread().isInterrupted()) {
               // Some thread has interrupted us -- so we end here.
               setStatus("Synchronization canceled by thread interruption.");
               endHotSync(true);
               running=false;
               break;
            } /* endif */

				try {
					jhsHandler.openConduit();
				} catch (DLPFunctionCallException dlpE2) {
					if (dlpE2.getErrorCode()==DLP_Packet.ERR_CANCEL_SYNC) {
						setStatus("Synchronization canceled by user.");
						endHotSync(true);
						continue;
					} else {
						setStatus("*** (6)Error encountered during sync initialization: " + dlpE2.toString());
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
					appendToPalmSyncLog("jSyncManager Sync complete at " + new GregorianCalendar().getTime().toString());
					jhsHandler.addSyncLogEntry(palmSyncLogBuffer.toString());
				} catch(Exception exception1) {
					setStatus("$$$ Error while writing sync log entry: " + exception1.toString());
				}
				setStatus("HotSync Successful!");
			}
			endHotSync(true);

         if (Thread.currentThread().isInterrupted()) {
            // Some thread has interrupted us -- so we end here.
            running=false;
            break;
         } /* endif */

   // .......................................................................


		} catch(NotConnectedException ex) {
			setStatus("*** Connection to Palm lost.  Aborting.");
			endHotSync(false);
			continue;
		} catch(SecurityException t) {
			setStatus("Fatal sync exception caught: \n"+t.toString()+"\nAborting sync.");
			endHotSync(false);
			continue;
		} 
	} while(running);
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

/** Retrieves the version of this Synchronizer implementation.
  * @return String the version of this Synchronizers implementation.
  */
public static String getVersion() {
   StringBuffer sb=new StringBuffer(version.substring(version.indexOf(" ")+1, version.lastIndexOf(" ")));
   sb.append(' ');
   sb.append(state.substring(state.indexOf(" ")+1, state.lastIndexOf(" ")));
   return sb.toString();
} // end-method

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

// ==========================================================================

} /* end-class */

