// --------------------------------------------------------------------------
// The jSyncManager Project -- Source File.
// Copyright (c) 1998 - 2003 Brad BARCLAY <bbarclay@jsyncmanager.org>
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
// $Id: Server.java,v 1.10 2003/06/26 02:25:24 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.Server;

import org.jSyncManager.API.Conduit.*;
import org.jSyncManager.API.Threads.*;
import org.jSyncManager.API.Protocol.Util.*;
import org.jSyncManager.API.Transport.*;
import java.util.*;
import java.io.*;
import java.util.zip.*;

// ==========================================================================

/** jSyncManager MultiPort Server Application class.
  * This class constitutes the logic for the jSyncManager MultiPort Server.  The MultiPort Server
  * is used to listen to potentially dozens (or even hundreds or more...) simultaneous instances
  * of the jSyncManager Synchronization engine.
  * Use of this application requires the "jsyncmanserver.properties" file.  
  * See the release notes for details.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2003/06/26 02:25:24 $.
  * @version $Revision: 1.10 $
  */

public class Server implements SynchronizerListener {
   private Vector conduits=new Vector();
   private Thread threads[];
   private Synchronizer synchronizers[];
   private SLPTransportInterface transports[];
   private boolean timeSync=false;
   private Properties props=new Properties();
   private boolean enableNetSync = false;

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

// ==========================================================================

   /** Creates a new instance of the jSyncManager MultiPort Server.
     */
   public Server() {
      super();
      // Display copyright notice.
      System.err.println("\njSyncManager Multiport Server "+Synchronizer.getVersion()+".");
      System.err.println("Copyright (c) 1999 - 2003 "+Synchronizer.author);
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
         System.err.println("and that it is correctly formatted.");
         System.exit(2);
      }

      // ..........................................................................

      try {
         numListeners=Integer.parseInt(props.getProperty("jsyncman.server.numListeners").trim());
         if (numListeners<1) throw new NumberFormatException();
      } catch (NumberFormatException e) {
         System.err.println("*** Property jsyncman.server.numListeners must be a positive integer value!");
         System.err.println("Please edit your jsyncmanserver.properties file to correct this fault.");
         System.exit(3);
      }

      // ..........................................................................

      String logFile=props.getProperty("jsyncman.server.logFile").trim();
      if(logFile!=null) {
         if(!logFile.toUpperCase().equals("CONSOLE")) {
            try {
               fos=new FileOutputStream(userHome+File.separator+logFile);
            } catch (Exception e) {
               System.err.println("*** Unable to open the log file");
               System.err.println("The log file may be locked or in use.  The server will \ncontinue with logging disabled.");
               fos=null;
            }
         }
      }
   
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

      // Load the jConduits file
      loadConduits(userHome+File.separator);
   } // end-constructor

// ==========================================================================

   /** Configures an instance of the synchronizer engine.
     * @param num the instance number to configure.
     */
   private void configSynchronizer(int num) {
      // Get the speed value for this synchronizer

      try {
         int speed=Integer.parseInt(props.getProperty("jsyncman.server.speed."+num));
         synchronizers[num]=new Synchronizer(transports[num], this);   
      } catch (Exception e) {
         System.err.println("*** Property \"jsyncman.server.speed."+num+"\" contains an invalid value.");
         System.err.println("Please make sure that the property is a positive integer and retry.");
         System.exit(7);
      }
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
         FileInputStream fis2 = new FileInputStream(path + "jsyncmanserver.jconduits");
         InflaterInputStream inflaterinputstream = new InflaterInputStream(fis2);
         ObjectInputStream objectinputstream = new ObjectInputStream(inflaterinputstream);
         conduits = (Vector)objectinputstream.readObject();
         objectinputstream.close();
         inflaterinputstream.close();
         fis2.close();
      } catch(Exception ex) {
         conduits=new Vector();
      }   
   } // end-method

// --------------------------------------------------------------------------

   /** Starts the jSyncManager MultiPort Server.
     * @param args The application recognises no arguments.
     */
   public static void main(java.lang.String[] args) {
      try {
         Server server=new Server();
         server.startServer();
      } catch (Exception e) {
         // This should never happen
         System.err.println("Exception encountered starting server: \n"+e.toString());
         System.exit(99);
      }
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
      logStreams[syncNum].printlnToSuper("["+syncNum+"] "+x);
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
         threads[i].setDaemon(true);
         threads[i].start();
      }
      System.err.println("Done!");
   } // end-method

// --------------------------------------------------------------------------

   /** Informs the server to shutdown all operations.
     * @param the remote administration password.
     * @return a Boolean object representing the status of the request.
     * <b>true</b> == request accepted, <b>false</b> otherwise.
     * @exception java.rmi.RemoteException Any exception thrown while processing the request.
     */

   public Boolean stopServer(String password) throws Exception {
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
     * @param userID the ID of the user to process.
     * @param s the synchronization engine making the request.
     * @return <b>true</b> if this user is allowed to synchronize, <b>false</b> otherwise.
     */
   public synchronized boolean validateUser(int userID, Synchronizer s) {
      // Security validate the user ID here.
      return true;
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

// ==========================================================================

} // end-class

