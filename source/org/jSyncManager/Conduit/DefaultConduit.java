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
// $Id: DefaultConduit.java,v 1.6 2003/04/13 22:48:10 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.Conduit;

import org.jSyncManager.Client.LegacyClient.RestoreDBVerifyDlg;
import org.jSyncManager.API.Protocol.Util.*;
import org.jSyncManager.API.Conduit.ConduitHandler;
import org.jSyncManager.API.Conduit.ConduitHandlerException;
import org.jSyncManager.API.Protocol.NotConnectedException;
import org.jSyncManager.API.Threads.Synchronizer;
import org.jSyncManager.API.Conduit.*;

import java.io.*;
import java.util.Vector;
import javax.swing.*;

// ==========================================================================

/** The default jConduit.  This jConduit is always used during synchronization.
  * It provides backup and restore capabilities for database flagged as
  * requiring backup.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2003/04/13 22:48:10 $.
  * @version $Revision: 1.6 $
  */

public class DefaultConduit extends AbstractConduit {
   private RestoreDBVerifyDlg RestoreDlg;

// ==========================================================================

   public DefaultConduit() {
      super();
      RestoreDlg = new RestoreDBVerifyDlg();
   } // end-constructor

// ==========================================================================

   /** Retrieves the name of the class to use as the Conduits Resource Bundle.
     * This method should return a String containing the fully-qualified classname
     * of the class to use for this jConduits textual resources.
     * You may return null from this method, however if you do so you're expected to 
     * override the getConduitName and getConduitDescription methods to return suitable data.
     * We suggest using Resource Bundles to ensure that your jConduits can be translated to other 
     * languages.
     * @return the fully-qualified classname of the class to use as this jConduits resource bundle.
     */
   protected String getResourceBundleName() {
      return "org.jSyncManager.Conduit.Resources.Text.DefaultConduitResources";
   } // end-method

// --------------------------------------------------------------------------

   private void restoreDatabase(ConduitHandler conduithandler, DLPDatabase dlpdatabase) throws ConduitHandlerException, NotConnectedException {
      conduithandler.setStatus("Restoring Database: " + dlpdatabase.getDatabaseInfo().getName());
      conduithandler.writeDatabase(dlpdatabase);
   } // end-method

// --------------------------------------------------------------------------

   /** Constructs a configuration panel for this jConduit.
     * This jConduit doesn't require a configuration panel.
     * @return null.
     */
   protected JPanel constructConfigPanel() {
      return null;
   } // end-method

// --------------------------------------------------------------------------

   /** This method is called when this jConduit is given the opportunity to synchronize.
     * @param conduithandler he handle to the active ConduitHandler to use for synchronization.
     * @exception NotConnectedException thrown if the connection to the Palm is lost.
     */
   public void startSync(ConduitHandler conduithandler, DLPUserInfo user) throws NotConnectedException {
      DLPDatabaseSet dlpdatabaseset;
      Vector vector = conduithandler.getDatabaseInfoList();
      boolean flag = false;
      String s = Synchronizer.getHomeDirectory();
      String s1 = System.getProperty("file.separator");
      String s2;

      try {
         s2 = user.getUserName().replace(' ', '_');
      } catch(NullPointerException ex) {
         s2 = "jSyncMan";
      }
   
      conduithandler.startTickles();
      try {
         dlpdatabaseset = new DLPDatabaseSet(s + s1 + s2 + ".data");
      } catch(Throwable ex) {
         dlpdatabaseset = new DLPDatabaseSet();
      }
      conduithandler.stopTickles();

      try {
         for(int i = 0; i < dlpdatabaseset.databaseCount(); i++) {
            try {
               if(!conduithandler.hasDatabase(dlpdatabaseset.getDatabase(i).getDatabaseInfo().getName()) || dlpdatabaseset.getDatabase(i).getDatabaseInfo().getModificationNumber() > conduithandler.getDatabaseInfo(dlpdatabaseset.getDatabase(i).getDatabaseInfo().getName()).getModificationNumber()) {
                  if(!flag) {
                     conduithandler.startTickles();
                     RestoreDlg.show(dlpdatabaseset.getDatabase(i).getDatabaseInfo().getName());
                     conduithandler.stopTickles();
                     switch(RestoreDlg.getResultCode()) {
                     case 1:
                        restoreDatabase(conduithandler, dlpdatabaseset.getDatabase(i));
                        break;
                     case 3:
                        flag = true;
                        restoreDatabase(conduithandler, dlpdatabaseset.getDatabase(i));
                        break;
                     case 4:
                        dlpdatabaseset.removeDatabase(i);
                        break;
                     }
                  } else {
                     restoreDatabase(conduithandler, dlpdatabaseset.getDatabase(i));
                  }
               }
            } catch(ConduitHandlerException ex) {
               conduithandler.postToLog("Caught ConduitHandler exception: "+ex.toString());
            }
         }
      } catch (Exception e) {
         StringWriter sw=new StringWriter();
         PrintWriter pw=new PrintWriter(sw, true);
         conduithandler.postToLog("DefaultConduit> Caught exception at end of 1: "+e.toString());
         e.printStackTrace(pw);
         conduithandler.postToLog(sw.toString());

         try {
            pw.close();
            sw.close();
         } /* endtry */
         catch (Exception e1) {
            // Do nothing
         } /* endcatch */
      }

      for(int j = 0; j < vector.size(); j++) {
         if(((DLPDatabaseInfo)vector.elementAt(j)).checkDatabaseFlag('\b')) {
            try {
               if(!dlpdatabaseset.hasDatabase(((DLPDatabaseInfo)vector.elementAt(j)).getName()) || dlpdatabaseset.getDatabaseInfo(((DLPDatabaseInfo)vector.elementAt(j)).getName()).getModificationNumber() < ((DLPDatabaseInfo)vector.elementAt(j)).getModificationNumber()) {
                  if(dlpdatabaseset.hasDatabase(((DLPDatabaseInfo)vector.elementAt(j)).getName())) {
                     dlpdatabaseset.removeDatabase(((DLPDatabaseInfo)vector.elementAt(j)).getName());
                  }
                  conduithandler.postToLog("Backing up database "+((DLPDatabaseInfo)vector.elementAt(j)).getName());
                  dlpdatabaseset.addDatabase(conduithandler.readDatabase(((DLPDatabaseInfo)vector.elementAt(j)).getName()));
               }
            } catch(ConduitHandlerException ex) {
               conduithandler.postToLog("6> Caught ConduitHandler exception: "+ex.toString());
            }
         }
      }

      try {
         dlpdatabaseset.writeToFile(s + s1 + s2 + ".data");
      } catch(Exception ex)   {
         conduithandler.postToLog("Write failed: "+ex.toString());
         return;
      }
   } // end-method

// ==========================================================================

} // end-class

