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
// $Id: ApplicationJMenuBar.java,v 1.14 2003/08/13 02:01:50 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.Client;

import javax.swing.*;
import javax.help.*;
import java.util.ResourceBundle;

import org.jSyncManager.API.Threads.Synchronizer;

// ==========================================================================

/** The main menu bar class.
  * This class handled the menu bar for the jSyncmanager Swing GUI.
  * @author Ian DALLAS 
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2003/08/13 02:01:50 $.
  * @version $Revision: 1.14 $
  */

public final class ApplicationJMenuBar extends JMenuBar implements LogStreamInterface {

   private ApplicationJFrame parentFrame;
   private SettingsDialog settingsDialog;
   private RegistrationData preferences;
   private ButtonGroup onSyncOptionsGroup;
   private LogJFrame logFrame = null;
   private JMenuItem synchronize = null;
   private JMenuItem backup      = null;
   JMenuItem restore     = null;

   private JMenu file;
   private JMenu settings;
   private JMenu help;
   private JMenuItem log;
   private JMenuItem quit;
   private JMenuItem connection;
   private JMenuItem jConduits;
   private JMenuItem preferencesMenuItem;
   private JMenuItem helpTopics;
   private JMenuItem about;
   private JMenu     onSync;
   private JsmHelpSingleton helpSingleton = null;

   private static ResourceBundle rb = ResourceBundle.getBundle("org.jSyncManager.Client.Resources.Text.JSyncManClientResources");

   public static String ON_SYNC_STANDARD_SYNC = rb.getString("standard_sync");
   public static String ON_SYNC_RESTORE       = rb.getString("restore_sync");
   public static String ON_SYNC_BACKUP        = rb.getString("backup_sync");

// ==========================================================================

   public ApplicationJMenuBar(ApplicationJFrame frame, RegistrationData prefs) {
      this.parentFrame = frame;

      file = new JMenu(rb.getString("file_option"));
      settings = new JMenu(rb.getString("settings_option"));
      help = new JMenu(rb.getString("help_option"));

      log         = new JMenuItem(rb.getString("view_log"));
      quit        = new JMenuItem(rb.getString("quit_option"));
      connection  = new JMenuItem(rb.getString("connection"));
      jConduits   = new JMenuItem(rb.getString("jconduits"));
      preferencesMenuItem = new JMenuItem(rb.getString("preferences_option"));
      helpTopics  = new JMenuItem(rb.getString("help_topics"));
      about       = new JMenuItem(rb.getString("about_jsyncmanager"));

      JMenu     onSync      = new JMenu(rb.getString("sync_type"));
      synchronize = new JRadioButtonMenuItem(this.ON_SYNC_STANDARD_SYNC);
      backup      = new JRadioButtonMenuItem(this.ON_SYNC_BACKUP);
   	restore     = new JRadioButtonMenuItem(this.ON_SYNC_RESTORE);

      onSyncOptionsGroup = new ButtonGroup();
      onSyncOptionsGroup.add(synchronize);
      onSyncOptionsGroup.add(backup);
      onSyncOptionsGroup.add(restore);

      // Set "Standard Sync" as default
      synchronize.setSelected(true);

      final JFrame temp = parentFrame;

      connection.addActionListener(new java.awt.event.ActionListener() {
         public void actionPerformed(java.awt.event.ActionEvent e) {
            showSettingsDialog(SettingsDialog.CONNECTIONS_TAB);
         }
      });

      jConduits.addActionListener(new java.awt.event.ActionListener() {
         public void actionPerformed(java.awt.event.ActionEvent e) {
            showSettingsDialog(SettingsDialog.JCONDUITS_TAB);
         }
      });

      preferencesMenuItem.addActionListener(new java.awt.event.ActionListener() {
         public void actionPerformed(java.awt.event.ActionEvent e) {
            showSettingsDialog(SettingsDialog.PREFERENCES_TAB);
         }
      });

      restore.addActionListener(frame);

      logFrame = new LogJFrame(temp, getPreferences());
      log.addActionListener(new java.awt.event.ActionListener() {
         public void actionPerformed(java.awt.event.ActionEvent e) {
            logFrame.show();
         }
      });

      about.addActionListener(new java.awt.event.ActionListener() {
         public void actionPerformed(java.awt.event.ActionEvent e) {
            JDialog d = new AboutDialog(temp);
            d.pack();
            d.setLocationRelativeTo(temp);
            d.show();
         }
   	});

      quit.addActionListener(new java.awt.event.ActionListener() {
         public void actionPerformed(java.awt.event.ActionEvent e) {
            try {
               preferences.saveSettings();
            } /* endtry */
            catch (Throwable t) {
               t.printStackTrace(System.err);
            } /* endcatch */
            System.exit(1);
         }
      });

      try {
         helpSingleton = JsmHelpSingleton.getHelpSingleton();
         helpSingleton.getHelpBroker().enableHelp(helpTopics, "jsm_welcome", helpSingleton.getHelpSet());
         helpTopics.addActionListener(new CSH.DisplayHelpFromSource(helpSingleton.getHelpBroker()));
      } /* endtry */
      catch (NoClassDefFoundError e) {
         // JavaHelp is not available.  Disable the help button.
         helpSingleton=null;
         helpTopics.setEnabled(false);
      } /* endcatch */


      this.add(file);
      this.add(settings);
      this.add(help);

      file.add(log);
   	file.addSeparator();
   	file.add(quit);
   	settings.add(connection);
   	settings.add(jConduits);
   	settings.add(preferencesMenuItem);
   	settings.addSeparator();
   	settings.add(onSync);
   	help.add(helpTopics);
   	help.add(about);

      onSync.add(synchronize);
      onSync.add(backup);
   	onSync.add(restore);

      this.setBackground(java.awt.Color.black);
   	file.setBackground(java.awt.Color.black);
   	settings.setBackground(java.awt.Color.black);
   	help.setBackground(java.awt.Color.black);
   	file.setForeground(java.awt.Color.white);
   	settings.setForeground(java.awt.Color.white);
   	help.setForeground(java.awt.Color.white);

      setPreferences(prefs);
      settingsDialog = new SettingsDialog(parentFrame, this.getPreferences());
   } // end-constructor

// ==========================================================================

   private void showSettingsDialog(String tab) {
      //settingsDialog.pack();
      settingsDialog.setLocationRelativeTo(parentFrame);
      settingsDialog.setTab(tab);
      settingsDialog.pack();
      settingsDialog.show();
   } // end-method

// --------------------------------------------------------------------------

   public RegistrationData getPreferences() {
      return this.preferences;
   } // end-method

// --------------------------------------------------------------------------

   public void setPreferences(RegistrationData value) {
      this.preferences = value;
      this.updateValues();
   } // end-method

// --------------------------------------------------------------------------

   public void saveUserPreferences() {
      try {
         preferences.saveSettings();
      } /* endtry */
      catch (Exception e) {
         e.printStackTrace(System.err);
      } /* endcatch */
   } // end-method

// --------------------------------------------------------------------------

   public void postToLog(String in) {
      logFrame.appendText(in);
   } // end-method

// --------------------------------------------------------------------------

   public int getSyncTypeSelection() {
      if (backup.isSelected()) return Synchronizer.BACKUP_SYNC;
      if (restore.isSelected()) return Synchronizer.RESTORE_SYNC;
      return Synchronizer.NORMAL_SYNC;
   } // end-method

// --------------------------------------------------------------------------

   /** This method will be called by the ApplicationJFrame when we need to disable or re-enable
     * various menu items that we don't want accessable during a synchronization.
     * @param state <b>true</b> if the menu items should be disabled, <b>false</b> if they should be re-enabled.
     */

   void changeMenuItemVisibility(boolean state) {
      synchronize.setEnabled(state);
      backup.setEnabled(state);
      restore.setEnabled(state);
      quit.setEnabled(state);
      connection.setEnabled(state);
      jConduits.setEnabled(state);
      preferencesMenuItem.setEnabled(state);
   } // end-method

// --------------------------------------------------------------------------

   /** Resets the sync type back to standard.
     */
   void resetSyncType() {
      synchronize.setSelected(true);
   } // end-method

// --------------------------------------------------------------------------

   boolean isDateTimeSyncEnabled() {
      return settingsDialog.isDateTimeSyncEnabled();
   } // end-method

// --------------------------------------------------------------------------

   void setTransportListener(TransportChangedListener listener) {
      settingsDialog.setTransportListener(listener);

      if (preferences.getTransport()==null) {
         // Display the transport settings panel
         showSettingsDialog(SettingsDialog.CONNECTIONS_TAB);
      } /* endif */
   } // end-method

// --------------------------------------------------------------------------

   private void updateValues() {
      // Setup the GUI to match the settings in the properties object.
   } // end-method

// ==========================================================================

} // end-class