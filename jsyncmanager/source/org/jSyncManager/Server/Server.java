// --------------------------------------------------------------------------
// The jSyncManager Project -- Source File.
// Copyright (c) 1998 - 2004 Brad BARCLAY <bbarclay@jsyncmanager.org>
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
// $Id: Server.java,v 3.21 2004/12/07 23:40:29 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.Server;

import org.jSyncManager.API.Conduit.*;
import org.jSyncManager.API.Threads.*;
import org.jSyncManager.API.Protocol.Util.*;
import org.jSyncManager.API.Transport.*;
import org.jSyncManager.Transport.*;
import org.jSyncManager.API.Security.*;

import java.net.*;
import java.util.*;
import java.io.*;
import java.util.zip.*;
import java.rmi.*;
import java.rmi.server.*;

// ==========================================================================

/** jSyncManager MultiPort Server Application class.
  * This class constitutes the logic for the jSyncManager MultiPort Server.  The MultiPort Server
  * is used to listen to potentially dozens (or even hundreds or more...) simultaneous instances
  * of the jSyncManager Synchronization engine.
  * Use of this application requires the "jsyncmanserver.properties" file.  
  * See the release notes for details.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2004/12/07 23:40:29 $.
  * @version $Revision: 3.21 $
  */

public class Server extends UnicastRemoteObject implements SynchronizerListener, ServerRMIInterface {
   private Vector conduits=new Vector();
   private Thread threads[];
   private Hashtable socketThreads;
   private Vector freeSocketThreads;
   private Synchronizer synchronizers[];
   private SLPTransportInterface transports[];
   private boolean timeSync=false;
   private Properties props=new Properties();
   private ServerSocket tcpConnListener;
   private int tcpMaxConnections = -1;    // -1 == unlimited connections
   private UserValidationInterface userValidator = null;
   private boolean logToConsole = false;
   
   private static final int FIRST_TCP_ID_NUM = 2000000000;
   private int nextTCPid = FIRST_TCP_ID_NUM;
   
   private Hashtable socketLogTable = null;
   
   /** The default filename for the jConduit serialization file.  */
   public static final String JCONDUIT_FILE = "jsyncmanserver.jconduits";

   

// --------------------------------------------------------------------------

   private class LogPrintStream extends PrintWriter {
      int synchronizerNum;
      
      public LogPrintStream(OutputStream out, int syncNum) {
         super(out);
         synchronizerNum=syncNum;
      }

      public void println(String x) {
         printLineToLog(synchronizerNum, x);
      }

      public void printlnToSuper(String x) {
         super.println(x);
      }
   }

// ..........................................................................

   private LogPrintStream logStreams[];
   private FileOutputStream fos=null;

// ..........................................................................

   private class ExitThread extends Thread {
      public void run() {
         try {
            System.err.print("*** Waiting 3 seconds...");
            synchronized(this) {
               wait(3000L);
            }
         } catch (InterruptedException e) {}
         System.err.println("Done!");
         System.exit(0);
      }
   }

// ..........................................................................

   private class SocketThread extends Thread {
      public void run() {
         while(true) {
            try {
               Socket s = tcpConnListener.accept();
               handleIncomingSocketReq(s);
            } catch (IOException e) {
               // Do nothing
               e.printStackTrace(System.err);
            } /* endcatch */
         } /* endwhile */
      } /* endmethod */
   } /* end-inner-class */

// ..........................................................................

   private class SocketSyncObject {
      Thread syncThread;
      Synchronizer syncEngine;
      ServerTCPSocketTransport transport;
      LogPrintStream log;
      
      SocketSyncObject(Thread t, Synchronizer s, ServerTCPSocketTransport trans, LogPrintStream lps) {
         syncThread = t;
         syncEngine = s;
         transport = trans;
         log = lps;
      } // end-constructor
   } // end-class

// ==========================================================================

   /** Creates a new instance of the jSyncManager MultiPort Server.
     */
   public Server() throws RemoteException {
      super();
      // Display copyright notice.
      System.err.println("\njSyncManager Multiport Server "+VersionInfo.getCurrentVersion().toString()+".");
      System.err.println("Copyright (c) 1999 - 2005 "+Synchronizer.author);
      System.err.println("=============================================================================\n");
   
      // ..........................................................................

      // Determine settings
      int numListeners=0;
      FileInputStream fis=null;
      String userHome=Synchronizer.getHomeDirectory();

      // ..........................................................................

      try {
         fis=new FileInputStream(userHome+File.separator+"jsyncmanserver.properties");
      } catch (Exception e) {
         // File not found - abort
         System.err.println("*** Properties file \"jsyncmanserver.properties\"\nnot found in "+userHome);
         System.err.println("Please set the jsyncman.server.home property to point to the directory");
         System.err.println("containing your server properties file, or place a copy of your ");
         System.err.println("jsyncmanserver.properties file into "+userHome);
         System.exit(1);
      }

      // ..........................................................................

      try {
         props.load(fis);
      } catch (IOException e) {
         System.err.println("*** Unable to load the properties file!");
         System.err.println("The properties file has been found, but cannot be opened or parsed.");
         System.err.println("Please check that the file is not locked and in use by another process,");
         System.err.println("that it is correctly formatted, and that you have the correct read permissions.");
         System.exit(2);
      }

      // ..........................................................................

      try {
         numListeners=Integer.parseInt(props.getProperty("jsyncman.server.numListeners").trim());
      } catch (NumberFormatException e) {
         numListeners=0;
      }

      // ..........................................................................

      String logFile=props.getProperty("jsyncman.server.logFile").trim();
      if(logFile!=null) {
         if(!logFile.toUpperCase().equals("CONSOLE")) {
            logToConsole = false;
            try {
               fos=new FileOutputStream(userHome+File.separator+logFile, true);
            } catch (Exception e) {
               System.err.println("*** Unable to open the log file");
               System.err.println("The log file may be locked or in use.  The server will \ncontinue with logging disabled.");
               fos=null;
            } // end-catch
         } // end-if
      } // end-if
   
      // ..........................................................................

      String userValidatorClassName=props.getProperty("jsyncman.server.user_validator");
      if(userValidatorClassName!=null && !userValidatorClassName.equals("")) {
         try {
            Class validatorClass = Class.forName(userValidatorClassName);
            userValidator = (UserValidationInterface)validatorClass.newInstance();
         } catch (Throwable t) {
            System.err.println("*** User validation class \""+userValidatorClassName+"\" cound not be initialized.  Continuing without user validation.");
            System.err.println("*** Exception which caused the above message is:\n"+t.toString());
            t.printStackTrace(System.err);
            userValidator = null;
         } // end-class
      } // end-if
   
      // ..........................................................................

      transports=new SLPTransportInterface[numListeners];
      synchronizers=new Synchronizer[numListeners];
      threads=new Thread[numListeners];
      logStreams=new LogPrintStream[numListeners];

      // ..........................................................................

      // Initialize transports, synchronizers, logs and threads.   
      for(int i=0;i<numListeners;i++) {   
         configTransport(i);
         configSynchronizer(i);

         // Initialize logging for this synchronizer, if set
         if(fos!=null) logStreams[i]=new LogPrintStream(fos, i);
         else if(logFile!=null && logFile.toUpperCase().equals("CONSOLE")) {
            logStreams[i]=new LogPrintStream(System.err, i);
         }
         if(logStreams[i]!=null) synchronizers[i].setLogStream(logStreams[i]);

         // Generate the thread
         threads[i]=new Thread(synchronizers[i]);
      }

      // ..........................................................................

      // Get the time sync option property
      String timeSyncOpt=props.getProperty("jsyncman.server.timeSyncOption").trim();
      if(timeSyncOpt!=null && timeSyncOpt.toLowerCase().equals("true")) {
         timeSync=true;
      }
   
      // ..........................................................................

      // Configure the TCP/IP sync server settings, if enabled
      String tcpEnable=props.getProperty("jsyncman.server.networkSync.enable").trim();
      if(tcpEnable.toUpperCase().equals("TRUE")) {
         socketLogTable = new Hashtable();
         String tcpMaxConnsString = props.getProperty("jsyncman.server.networkSync.maxSockets").trim();
         try {
            tcpMaxConnections = Integer.parseInt(tcpMaxConnsString);
         } catch (NumberFormatException e) {
            // If the number is unparsable, assume unlimited connections.
            tcpMaxConnections = -1;
         } /* endcatch */

         String tcpAdapterAddress = props.getProperty("jsyncman.server.networkSync.adapterAddress").trim();
         InetAddress addr;
         try {
            addr = InetAddress.getByName(tcpAdapterAddress);
         } catch (java.net.UnknownHostException e) {
            // Assume connections are allowed on any port
            System.err.println("*** TCP Sync Engine will permit connections on any/all adapters.");
            addr = null;
         }
         
         socketThreads = new Hashtable();
         freeSocketThreads = new Vector();
         
         initTCPSync(addr);
      } else if (numListeners==0) {
         System.err.println("*** No listeners defined.  Exiting...");
         System.exit(3);
      } /* endif */
   
      // ..........................................................................


      // Load the jConduits file
      loadConduits(userHome+File.separator);
   } // end-constructor

// ==========================================================================

   /** Configures an instance of the synchronizer engine.
     * @param num the instance number to configure.
     */
   private void configSynchronizer(int num) {
      synchronizers[num]=new Synchronizer(transports[num], this);   
   } // end-method

// --------------------------------------------------------------------------

   /** Configure a transport for a sync engine instance.
     * @param num the number of the transport to construct.
     */
   private void configTransport(int num) {
      // First get the transport type
      String type=props.getProperty("jsyncman.server.type."+num).trim();
      
      // Initialize the transport
      try {
         transports[num]=(SLPTransportInterface)Class.forName("org.jSyncManager.Transport."+type).newInstance();
         transports[num].initialize(props, num);
      } catch (Exception e) {
         System.err.println("*** Caught exception initializing transport "+num+".");
         System.err.println("The server encountered an exception while attempting to create a Transport.");
         System.err.println("   Exception: "+e.toString());
         e.printStackTrace(System.err);
         System.exit(6);
      }
   } // end-method

// --------------------------------------------------------------------------

   /** Ends a synchronization operation.
     * @param s the Synchronizer engine that is ending its sync.
     */
   public synchronized void endOfSync(Synchronizer s) {
      // Do any cleanup here.
      
      // If the Synchronizer is a Server TCP socket synchronizer, ensure it shuts down here.
      SocketSyncObject sso = (SocketSyncObject)socketThreads.get(s);
      
      if (sso != null) {
         freeSocketThreads.addElement(sso);
      }
   } // end-method

// --------------------------------------------------------------------------

   /** Finalizes this instance.
     * @see java.lang.Object#finalize
     * @exception Throwable thrown if any exception or error occurs during finalization.
     */
   protected void finalize() throws Throwable {
      // Finalize here - should at least shut down the Synchronizers,
      // and close the transports.
      return;
   } // end-method

// --------------------------------------------------------------------------

   /** Gets the jConduits for use with a given synchronization engine instance.
     * @param s the Synchronizer engine instance to get jConduits for.
     */
   public synchronized Vector getConduits(Synchronizer s) {
      return conduits;
   } // end-method

// --------------------------------------------------------------------------

   /** Gets the instance of the Default jConduit.
     * The MultiPort server doesn't implement the Default jConduit, so this method returns null.
     * @param s the synchronizer engine requesting the default jConduit instance.
     * @return returns null;
     */
   public AbstractConduit getDefaultConduit(Synchronizer s) {
      return null;
   } // end-method

// --------------------------------------------------------------------------

   /** Requests new user information for a given synchronizer instance.
     * The MultiPort server doesn't support querying for a user name, so this always returns null.
     * @param s the synchronization engine instance requesting the new user info.
     * @return null.
     */
   public synchronized DLPUserInfo getNewUserInfo(Synchronizer s) {
      // This class doesn't provide for adding new users - just return null.
      return null;
   } // end-method

// --------------------------------------------------------------------------

   /** Retreives the sync type for use by the specified sync engine.
     * This method always returns Synchronizer.NORMAL_SYNC.
     * @param s the synchronization engine instance requesting sync type.
     * @return Synchronizer.NORMAL_SYNC.
     */
   public int getSyncType(Synchronizer s) {
      // Returns the Normal Sync type.
      return Synchronizer.NORMAL_SYNC;
   } // end-method

// --------------------------------------------------------------------------

   /** Loads the jConduits from the specified path.
     * @param path the path containing the "jsyncmanserver.jconduits" file.
     */
   private void loadConduits(String path) {
      try {
         FileInputStream fis2 = new FileInputStream(path + JCONDUIT_FILE);
         InflaterInputStream inflaterinputstream = new InflaterInputStream(fis2);
         ObjectInputStream objectinputstream = new ObjectInputStream(inflaterinputstream);
         conduits = (Vector)objectinputstream.readObject();
         objectinputstream.close();
         inflaterinputstream.close();
         fis2.close();
      } catch(Exception ex) {
         conduits=new Vector();
      }

      for (Enumeration e=conduits.elements();e.hasMoreElements(); ) {
         ((AbstractConduit)e.nextElement()).initialize();
      } /* endfor */

   } // end-method

// --------------------------------------------------------------------------

   /** Starts the jSyncManager MultiPort Server.
     * @param args The application recognises no arguments.
     */
   public static void main(java.lang.String[] args) {
      Server server = null;
      //SecurityManager security = System.getSecurityManager();
      try {
         //if (System.getSecurityManager() == null) System.setSecurityManager(new RMISecurityManager());
         server=new Server();
         Naming.rebind("jsm_server", server);
      } catch (java.rmi.ConnectException e) {
         System.err.println("The RMI Registry service isn't running.  Continuing without RMI support.");
         //System.setSecurityManager(security);
      } catch (Exception e) {
         // This should never happen
         System.err.println("Exception encountered starting server: \n"+e.toString());
         e.printStackTrace(System.err);
         System.exit(99);
      } finally {
         server.startServer();
      } // end-finally
   } // end-method

// --------------------------------------------------------------------------

   /** Perform mid-sync tasks for the specified synchronization engine.
     * The MultiPort server requires no mid-sync tasks.
     * @param s the synchronizer engine requesting mid-sync processing.
     */
   public synchronized void midSync(Synchronizer s) {
      // Perform mid-sync tasks here.
      return;
   } // end-method

// --------------------------------------------------------------------------

   /** Prints a line of text to the sync engine log.
     * @param syncNum the number of the synchronizer engine requesting log write access.
     * @param x the message to be written to the log file.
     */
   private void printLineToLog(int syncNum, String x) {
      if (syncNum >= FIRST_TCP_ID_NUM) {
         // Grab the stream to write to from the hash table
         LogPrintStream lps = (LogPrintStream)socketLogTable.get(new Integer(syncNum));
         if (lps==null) {
            System.err.println("Unable to find TCP socket with ID: "+syncNum);
            return;
         } // end-if
         lps.printlnToSuper("[TCP-"+(syncNum-FIRST_TCP_ID_NUM)+"] "+x);
      } else logStreams[syncNum].printlnToSuper("["+syncNum+"] "+x);
   } // end-method

// --------------------------------------------------------------------------

   /** Processes a user for a given synchronization engine.
     * The MultiPort Server currently does no user-level processing.
     * @param userInfo the information on the user performing the synchronization.
     * @param s the synchronization engine making the request to process user information.
     */
   public synchronized void processUser(DLPUserInfo userInfo, Synchronizer s) {
      // Process the sync user here.
   } // end-method

// --------------------------------------------------------------------------

   /** An entry point to provide synchronization initialization tasks for the given engine.
     * The MultiPort server does no start-of-sync processing.
     * @param s the sync engine instance requesting the sart-of-sync processing.
     */
   public synchronized void startOfSync(Synchronizer s) {
      // Provide synchronization startup configuration here.
      return;
   } // end-method

// --------------------------------------------------------------------------

   /** Start the MultiPort Server.
     */
   public void startServer() {
      System.err.print("Starting server...");
   
      // Starts all of the server threads.
      for(int i=0;i<threads.length;i++) {
         threads[i].setDaemon(false);
         threads[i].start();
      }
      System.err.println("Done!");
   } // end-method

// --------------------------------------------------------------------------

   /** Informs the server to shutdown all operations.
     * @param password the remote administration password.
     * @return a Boolean object representing the status of the request.
     * <b>true</b> == request accepted, <b>false</b> otherwise.
     * @exception java.rmi.RemoteException Any exception thrown while processing the request.
     */
   public Boolean stopServer(String password) throws RemoteException {
      if(!password.toLowerCase().equals(props.getProperty("jsyncman.server.admin.password"))) return new Boolean(false);
      System.err.print("*** Received stop server request from remote administration client. \nShutting down...");
      for(int i=0;i<threads.length;i++) {
         try {
            synchronizers[i].stopSync();
            threads[i].interrupt();
         } catch (Exception e) {}
      }
      System.err.println("Done!");
      ExitThread et=new ExitThread();
      et.start();
      return new Boolean(true);
   } // end-method

// --------------------------------------------------------------------------

   /** An entry point for the synchronization engine to request wether or not to synchronize the time.
     * @param s the synchronization engine making the request.
     * @return <b>true</b> if time synchronization is enabled, <b>false</b> otherwise.
     */
   public synchronized boolean useTimeSync(Synchronizer s) {
      // Return the time sync setting here.
      return timeSync;
   } // end-method

// --------------------------------------------------------------------------

   /** Validates the specified user information.
     * The MultiPort server currently provides no user-validation security.
     * @param user the user information object to process.
     * @param serialNumber the serial number of the connecting device (if available).
     * @param s the synchronization engine making the request.
     * @return <b>true</b> if this user is allowed to synchronize, <b>false</b> otherwise.
     */
   public synchronized boolean validateUser(DLPUserInfo user, String serialNumber, Synchronizer s) {
      // Security validate the user ID here.
      if (userValidator == null) return true;
      else return userValidator.isSyncUserPermitted(user, serialNumber);
   } // end-method

// --------------------------------------------------------------------------

   /** Retreives the path used to retreive databases for a restore operation.
     * The MultiPort Server doesn't support restore operations, thus this method returns null.
     * @return null.
     */
   public File getRestoreDatabasePath() {
      // Server doesn't support restore sync.
      return null;
   } // end-method

// --------------------------------------------------------------------------

   /** Initializes the TCP/IP synchronization subsystem.
     * @param adapterAddress the address of the adapter to bind incoming connections to.
     */
     
   private void initTCPSync(InetAddress adapterAddress) {
      try {
         tcpConnListener = new ServerSocket(TCPSocketTransport.LISTENER_PORT, 0, adapterAddress);
         SocketThread st = new SocketThread();
         st.start();
      } catch (Exception e) {
         System.err.println("*** Caught exception while initializing TCP sync support:\n"+e.toString());
      }
   } // end-method

// --------------------------------------------------------------------------

   /** Handles an incoming socket request.
     * @param sock the incoming connection socket.
     */
   private void handleIncomingSocketReq(Socket sock) {
      if (freeSocketThreads.size() == 0) {
         ServerTCPSocketTransport st = null;
         try {
            st = new ServerTCPSocketTransport();
         } catch (TransportException e) {
            System.err.println("*** Caught an exception initializing the socket:\n"+e.toString());
            return;
         } /* endcatch */
         st.setSocket(sock);
      
         Synchronizer sync = new Synchronizer(st, this);
      
         LogPrintStream lps = null;

         if(fos!=null) {
            lps=new LogPrintStream(fos, nextTCPid);
         } else if(logToConsole) {
            lps=new LogPrintStream(System.err, nextTCPid);
         } // end-if

         socketLogTable.put(new Integer(nextTCPid++), lps);

         if (lps!=null) sync.setLogStream(lps);
         sync.setRunOnceMode(true);
      
         Thread t = new Thread(sync);
      
         SocketSyncObject sso = new SocketSyncObject(t, sync, st, lps);
         socketThreads.put(sync, sso);
      
         t.start();
      } else {
         SocketSyncObject sso = (SocketSyncObject)freeSocketThreads.elementAt(0);
         sso.transport.setSocket(sock);
         freeSocketThreads.removeElementAt(0);
         sso.syncThread = new Thread(sso.syncEngine);
         sso.syncThread.start();
      } /* endif */
   } // end-method
   
// ==========================================================================

} // end-class
