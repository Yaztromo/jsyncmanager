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
// $Id: DefaultConduit.java,v 3.4 2004/07/14 04:31:15 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.Conduit;

import org.jSyncManager.API.Protocol.Util.*;
import org.jSyncManager.API.Protocol.NotConnectedException;
import org.jSyncManager.API.Threads.Synchronizer;
import org.jSyncManager.API.Conduit.*;
import org.jSyncManager.API.Tools.StringManipulator;

import java.io.*;
import java.util.*;
import javax.swing.*;

// ==========================================================================

/** The default jConduit.  This jConduit is always used during synchronization.
  * It provides backup and restore capabilities for database flagged as
  * requiring backup.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2004/07/14 04:31:15 $.
  * @version $Revision: 3.4 $
  */

public class DefaultConduit extends AbstractConduit {
   private transient JCheckBox applyToAllCB = null;
   private transient JLabel dbNameLabel = new JLabel();
   private transient Object[] restoreDlgMessages = null;

   /** A value to represent the selection of the 'Yes' option.          */
   public static final int YES_OPTION = JOptionPane.YES_OPTION;

   /** A value to represent the selection of the 'No' option.           */
   public static final int NO_OPTION = JOptionPane.NO_OPTION;

   /** A value to represent the selection of the 'Cancel' option.       */
   public static final int CANCEL_OPTION = JOptionPane.CANCEL_OPTION;

   /** A value to represent the selection of the 'Yes to All' option.   */
   public static final int YES_TO_ALL_OPTION = 10;

   /** A value to represent the 'No to All' option.                     */
   public static final int NO_TO_ALL_OPTION = CANCEL_OPTION;

// ==========================================================================

   /** Constructs a new Default jConduit instance.
     */
   public DefaultConduit() {
      super();
      applyToAllCB = new JCheckBox(getConduitResourceBundle().getString("conduit.default.checkbox"));
      dbNameLabel.setForeground(java.awt.Color.red);
      restoreDlgMessages = new Object[4];
      restoreDlgMessages[0] = getConduitResourceBundle().getString("conduit.default.restoredlg.message1");
      restoreDlgMessages[1] = dbNameLabel;
      restoreDlgMessages[2] = getConduitResourceBundle().getString("conduit.default.restoredlg.message2");
      restoreDlgMessages[3] = applyToAllCB;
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
      conduithandler.setStatus(getConduitResourceBundle().getString("conduit.restore.message.prefix")+" " + dlpdatabase.getDatabaseInfo().getName());
      
      // Extra steps to perform if we're restoring the Graffiti Shortcuts database.
      DLPDatabaseInfo dbInfo = dlpdatabase.getDatabaseInfo();
      if (dbInfo.getCreatorID().equals("graf")) dbInfo.setupToInstallNewer();
      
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
         s2 = StringManipulator.generateValidFilename(user.getUserName()).replace(' ', '_');
      } catch(NullPointerException ex) {
         s2 = "Unknown_User";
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
               if (dlpdatabaseset==null) continue;
               if (dlpdatabaseset.getDatabase(i)==null) continue;
               if (dlpdatabaseset.getDatabase(i).getDatabaseInfo()==null) continue;
               if (dlpdatabaseset.getDatabase(i).getDatabaseInfo().getName()==null) continue;
               if (conduithandler.getDatabaseInfo(dlpdatabaseset.getDatabase(i).getDatabaseInfo().getName())==null ) continue;
               if (!conduithandler.hasDatabase(dlpdatabaseset.getDatabase(i).getDatabaseInfo().getName()) || dlpdatabaseset.getDatabase(i).getDatabaseInfo().getModificationNumber() > conduithandler.getDatabaseInfo(dlpdatabaseset.getDatabase(i).getDatabaseInfo().getName()).getModificationNumber()) {
                  if(!flag) {
                     conduithandler.startTickles();
                     int choice = showRestoreVerifyDialog(dlpdatabaseset.getDatabase(i).getDatabaseInfo().getName());
                     conduithandler.stopTickles();
                     switch(choice) {
                     case YES_OPTION:
                        restoreDatabase(conduithandler, dlpdatabaseset.getDatabase(i));
                        break;
                     case YES_TO_ALL_OPTION:
                        flag = true;
                        restoreDatabase(conduithandler, dlpdatabaseset.getDatabase(i));
                        break;
                     case NO_OPTION:
                        dlpdatabaseset.removeDatabase(i);
                        break;
                     case NO_TO_ALL_OPTION:
                        i = Integer.MAX_VALUE;
                        break;
                     }
                  } else {
                     restoreDatabase(conduithandler, dlpdatabaseset.getDatabase(i));
                  }
               }
            } catch(ConduitHandlerException ex) {
               conduithandler.postToLog(getConduitResourceBundle().getString("conduit.default.exception.message")+ex.toString());
            }
         }
      } catch (Exception e) {
         StringWriter sw=new StringWriter();
         PrintWriter pw=new PrintWriter(sw, true);
         conduithandler.postToLog(getConduitResourceBundle().getString("conduit.default.exception.message")+e.toString());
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
         if (((DLPDatabaseInfo)vector.elementAt(j)).checkDatabaseFlag(DLPDatabase.BACKUP_FLAG)
              && ((DLPDatabaseInfo)vector.elementAt(j)).checkMiscFlag(DLPDatabaseInfo.RAM_BASED)) {
            try {
               if(!dlpdatabaseset.hasDatabase(((DLPDatabaseInfo)vector.elementAt(j)).getName()) || dlpdatabaseset.getDatabaseInfo(((DLPDatabaseInfo)vector.elementAt(j)).getName()).getModificationNumber() < ((DLPDatabaseInfo)vector.elementAt(j)).getModificationNumber()) {
                  if(dlpdatabaseset.hasDatabase(((DLPDatabaseInfo)vector.elementAt(j)).getName())) {
                     dlpdatabaseset.removeDatabase(((DLPDatabaseInfo)vector.elementAt(j)).getName());
                  }
                  conduithandler.postToLog(getConduitResourceBundle().getString("conduit.backup.message.prefix")+" "+((DLPDatabaseInfo)vector.elementAt(j)).getName());
                  dlpdatabaseset.addDatabase(conduithandler.readDatabase(((DLPDatabaseInfo)vector.elementAt(j)).getName()));
               }
            } catch(ConduitHandlerException ex) {
               conduithandler.postToLog(getConduitResourceBundle().getString("conduit.default.exception.message")+ex.toString());
            }
         }
      }

      try {
         dlpdatabaseset.writeToFile(s + s1 + s2 + ".data");
      } catch(Exception ex)   {
         conduithandler.postToLog(getConduitResourceBundle().getString("conduit.default.exception.message")+ex.toString());
         return;
      }
   } // end-method

// --------------------------------------------------------------------------

/** Displays the database restore dialog.
  * This method displays a dialog to the user to allow them to selectively restore missing databases.
  * This method supports the property <B>jsyncman.defaultconduit.restoreall</B>.  When set to "<b>true</b>",
  * this method will automatically return YES_TO_ALL_OPTION.  If set to any other value, it will return
  * NO_TO_ALL_OPTION.  If not set, it will display the dialog to the user as expected.
  * @param dbName the name of the database to be restored.
  * @return an integer representing the return code.
  */
protected int showRestoreVerifyDialog(String dbName) {
   if (System.getProperty("jsyncman.defaultconduit.restoreall")!=null) {
      if (System.getProperty("jsyncman.defaultconduit.restoreall").toLowerCase().equals("true")) {
         return YES_TO_ALL_OPTION;
      } else {
         return NO_TO_ALL_OPTION;
      } /* endif */
   } /* endif */

   dbNameLabel.setText(dbName);

   int ret = JOptionPane.showConfirmDialog(  null, restoreDlgMessages, 
                                             getConduitResourceBundle().getString("conduit.default.restoredlg.title"),
                                             JOptionPane.YES_NO_CANCEL_OPTION );

   if (applyToAllCB.isSelected()) {
      if (ret == YES_OPTION) {
         ret = YES_TO_ALL_OPTION;
      } else {
         ret = NO_TO_ALL_OPTION;
      } /* endif */
   } /* endif */

   return ret;
} // end-method

// ==========================================================================

} // end-class

