package jSyncManager.Threads;

import jSyncManager.*;
import jSyncManager.GUIParts.*;
import jSyncManager.Conduit.*;
import jSyncManager.Protocol.*;
import jSyncManager.Protocol.Util.*;
import jSyncManager.Transport.*;
import java.util.*;
import java.io.*;

/**
 * This class encapsulates the jSyncManagers synchronization engine as
 * a seperate Runnable class, allowing it to be incorporated into multithreaded
 * applications which listen to multiple synchronization ports at once.
 * Creation date: (04/03/00 12:48:00 AM)
 * @author: Brad BARCLAY &lt;bbarclay@acm.org&gt;
 */

public class Synchronizer implements Runnable, ConduitManager {
	public static final String version = "1.2 r01";
	public static final String author = new String("Brad BARCLAY <bbarclay@acm.org>");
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
	public PrintWriter statusStream = null;
	public PrintWriter logStream = null;
	public volatile boolean running=true;

	public static final int NORMAL_SYNC = 0;
	public static final int BACKUP_SYNC = 1;
	public static final int RESTORE_SYNC = 2;

	class ConduitList {
		Conduit conduit=null;
		ConduitList next=null;

		ConduitList(Conduit c) {
			conduit=c;
		}
	}

	private ConduitList root;
/**
 * Insert the method's description here.
 * Creation date: (09/04/00 11:46:48 PM)
 */
protected Synchronizer() {
	userPath = System.getProperty("jsyncman.home");
	if(userPath == null) userPath = System.getProperty("user.home");
}
/**
 * Insert the method's description here.
 * Creation date: (04/03/00 1:24:35 AM)
 * @param transport com.ibm.jSyncManager.Transport.SLPTransportInterface
 * @param conduits java.util.Vector
 * @param synctime boolean
 */
public Synchronizer(SLPTransportInterface transport, int syncSpeed, SynchronizerListener listener) {
	userPath = System.getProperty("jsyncman.home");
	if(userPath == null) userPath = System.getProperty("user.home");
	
	this.transport=transport;
	parent=listener;

	jhsHandler=new JHotSync(transport);
	jhsHandler.setSpeed(syncSpeed);
}
/**
 * This method was created in VisualAge.
 * @param text java.lang.String
 */
public synchronized void appendToPalmSyncLog(String text) {
	if (palmSyncLogBuffer==null) palmSyncLogBuffer=new StringBuffer();
	palmSyncLogBuffer.append(text);
	palmSyncLogBuffer.append("\n");
}
private void backupSync() throws NotConnectedException {
	int l = databaseInfo.size();
	byte byte0 = 0;
	DLPDatabaseSet dlpdatabaseset = new DLPDatabaseSet();
	setStatus("Starting PalmPilot Backup...");

	for(int i = 0; i < l; i++) {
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
}
/**
 * This method was created in VisualAge.
 */

private void endHotSync(boolean state) {
	if(state) {
		try {
			jhsHandler.suspend();
		} catch (NotConnectedException e) {}
	}
	
	postToLog("===================================");
	if (parent!=null) parent.endOfSync(this);
}
/**
 * Code to perform when this object is garbage collected.
 * 
 * Any exception thrown by a finalize method causes the finalization to
 * halt. But otherwise, it is ignored.
 */
protected void finalize() throws Throwable {
	// Insert code to finalize the receiver here.
	// This implementation simply forwards the message to super.  You may replace or supplement this.

	jhsHandler.disconnect();
	//transport.close();	
}
/**
 * Insert the method's description here.
 * Creation date: (04/03/00 1:20:43 AM)
 * @return com.ibm.jSyncManager.Conduit.Conduit
 * @param i int
 */

private Conduit getConduit(int i) {
	return (Conduit)parent.getConduits(this).elementAt(i);
}
/**
 * Insert the method's description here.
 * Creation date: (04/03/00 1:21:23 AM)
 * @return int
 */

private int getConduitCount() {
	return parent.getConduits(this).size();
}
public synchronized Vector getDBInfo() {
	return databaseInfo;
}
public synchronized DLPDatabaseInfo getDBInfo(String s) throws DatabaseNotFoundException {
	for(int i = 0; i < databaseInfo.size(); i++) {
		if(((DLPDatabaseInfo)databaseInfo.elementAt(i)).getName().equals(s)) {
			return (DLPDatabaseInfo)databaseInfo.elementAt(i);
		}
	}
	throw new DatabaseNotFoundException("Database not found: " + s);
}
/**
 * This method was created in VisualAge.
 * @return com.ibm.jSyncManager.Protocol.Util.DLPVersion
 */
public synchronized DLPVersion getDLPVersion() {
	return sysInfo.getDlpVersion();
}
/**
 * This method was created in VisualAge.
 * @return boolean
 */
public synchronized boolean getPopupState() {
	return false;
}
/**
 * This method was created in VisualAge.
 * @return com.ibm.jSyncManager.Protocol.Util.DLPStorageInfo
 */
public synchronized DLPStorageInfo getStorageInfo() {
	return storInfo;
}
/**
 * This method was created in VisualAge.
 * @return com.ibm.jSyncManager.Protocol.Util.DLPSystemInfo
 */
public synchronized DLPSystemInfo getSystemInfo() {
	return sysInfo;
}
public synchronized DLPUserInfo getUserInfo() {
	return userInfo;
}
/**
 * This method is used to determine if this jSyncManager instance
 * is listening to a serial port with a cradle, or a serial port with
 * a modem attached.
 * @return <b>true</B> if the attached serial device is a modem, <B>false</B> otherwise.
 */

public synchronized boolean isModemListener() {
	return (transport instanceof ModemTransport);
}
/**
 * This method was created in VisualAge.
 * @param s java.lang.String
 */

public synchronized void postToLog(String s) {
	if(logStream!=null) {
		logStream.println(s);
		logStream.flush();
	}
}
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
}
/**
 * run method comment.
 */
public void run() {
	startHotSync();
}
/**
 * Insert the method's description here.
 * Creation date: (04/03/00 3:00:10 AM)
 * @param stream java.io.PrintStream
 */
public void setLogStream(PrintStream stream) {
	logStream=new PrintWriter(stream);
}
/**
 * Insert the method's description here.
 * Creation date: (04/03/00 3:00:10 AM)
 * @param stream java.io.PrintStream
 */
public void setLogStream(PrintWriter stream) {
	logStream=stream;
}
/**
 * Insert the method's description here.
 * Creation date: (04/03/00 2:26:31 AM)
 * @param speed int
 */
public void setSpeed(int speed) {
	jhsHandler.setSpeed(speed);
}
/**
 * Insert the method's description here.
 * Creation date: (04/03/00 12:57:46 AM)
 * @param s java.lang.String
 */
public synchronized void setStatus(String s) {
	if(statusStream!=null) {
		statusStream.println(s);
		statusStream.flush();
	}
	postToLog(s);
}
/**
 * Insert the method's description here.
 * Creation date: (04/03/00 12:56:43 AM)
 * @param stream java.io.PrintStream
 */

public synchronized void setStatusStream(java.io.PrintStream stream) {
	statusStream=new PrintWriter(stream);
}
/**
 * Insert the method's description here.
 * Creation date: (04/03/00 12:56:43 AM)
 * @param stream java.io.PrintStream
 */
public synchronized void setStatusStream(java.io.PrintWriter stream) {
	statusStream=stream;
}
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
		setStatus("Calling Conduit " + curr.conduit.toString() + "...");
		try {
			jhsHandler.openConduit();
			curr.conduit.startSync(conduithandler);
		} catch(DLPFunctionCallException ex) {
			setStatus("Encountered error syncing " + curr.conduit.toString() + "!");
		} finally {
			curr=curr.next;
		}
	}

	try {
		jhsHandler.openConduit();
		if (!(System.getProperty("jsyncman.bypassdefault")!=null && System.getProperty("jsyncman.bypassdefault").equals("true")) && parent.getDefaultConduit(this)!=null) {
			setStatus("Backing up flagged Databases");
			parent.getDefaultConduit(this).startSync(conduithandler);
		}
	} catch(Throwable throwable) {
		setStatus("Caught exception in default conduit: " + throwable.toString());
	}
	
	setStatus("Finalizing Sync...");
	return;
}
private void startHotSync() {
	boolean flag;
	running=true;

	do {
		flag = true;
		Runtime.getRuntime().runFinalization();
		Runtime.getRuntime().gc();

		try {
			setStatus("Waiting for Wakeup.");
			palmSyncLogBuffer=new StringBuffer();
			jhsHandler.connect();
			
			postToLog("Synchronization started at: "+new java.util.Date().toString());
			setStatus("Starting HotSync Session...");
			if(parent!=null) parent.startOfSync(this);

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

			if(flag) {
				try {
					// Get the System Info
					jhsHandler.openConduit();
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
				try {
					// Get the Storage Info
					jhsHandler.openConduit();
					setStatus("Retrieving Storage Info.");
					storInfo = jhsHandler.getStorageInfo((byte)0);
				} catch(DLPFunctionCallException dlpfunctioncallexception1) {
					if (dlpfunctioncallexception1.getErrorCode()==DLP_Packet.ERR_CANCEL_SYNC) {
						setStatus("Synchronization canceled by user.");
						endHotSync(true);
						continue;						
					} else {
						setStatus("*** (3)Error encountered during sync initialization: " + dlpfunctioncallexception1.toString());
					}
				}
				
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

					try {
						storeInfo=jhsHandler.getStorageInfo((byte)0);
						postToLog(storeInfo.toString());
					} catch(DLPFunctionCallException dlpfunctioncallexception3) {
						setStatus("*** (4.5)Error encountered during sync initialization: " + dlpfunctioncallexception3.toString());
					}
					
					int i=0, j=0;
					do {
						i=0;
						jhsHandler.openConduit();
						dbList = jhsHandler.getDatabaseList((byte)(DLPDatabase.RAM_BASED_DB_FLAG | DLPDatabase.ROM_BASED_DB_FLAG | (dlpVersion>=1.2?DLPDatabase.READ_MULTI_FLAG:0)), (byte)0, (char)j);
						do {
							postToLog("Getting DB #"+(j+i));
							dbInfoTemp=(DLPDatabaseInfo)dbList.nextElement();
							databaseInfo.addElement(dbInfoTemp);
							postToLog("Got database: "+dbInfoTemp.getName());
							i++;
						} while (i<dbList.getActualCount());
						j=dbList.getLastIndex()+1;
					} while (dbList.hasMoreElements());
					
					//postToLog(databaseInfo.toString());
				} catch(DLPFunctionCallException dlpfunctioncallexception3) {
					if (dlpfunctioncallexception3.getErrorCode()==DLP_Packet.ERR_CANCEL_SYNC) {
						setStatus("Synchronization canceled by user.");
						endHotSync(true);
						continue;
					} else {
						setStatus("*** (5)Error encountered during sync initialization: " + dlpfunctioncallexception3.toString());
					}
				}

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
				
				try {
					appendToPalmSyncLog("jSyncManager Sync complete at " + new GregorianCalendar().getTime().toString());
					jhsHandler.addSyncLogEntry(palmSyncLogBuffer.toString());
				} catch(Exception exception1) {
					setStatus("$$$ Error while writing sync log entry: " + exception1.toString());
				}
				setStatus("HotSync Successful!");
			}
			endHotSync(true);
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
}
/**
 * Insert the method's description here.
 * Creation date: (04/03/00 2:32:34 AM)
 */
public synchronized void stopSync() {
	running=false;
}
}
