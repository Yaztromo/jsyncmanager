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
// $Id: ApplicationJMenuBar.java,v 1.5 2003/03/03 06:15:21 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.Client;

import javax.swing.*;
import java.util.ResourceBundle;

import org.jSyncManager.API.Threads.Synchronizer;

// ==========================================================================

/** The main menu bar class.
  * This class handled the menu bar for the jSyncmanager Swing GUI.
  * @author Ian DALLAS &lt;occupant@iandallas.com&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2003/03/03 06:15:21 $.
  * @version $Revision: 1.5 $
  */

public class ApplicationJMenuBar extends JMenuBar implements LogStreamInterface {

   private ApplicationJFrame parentFrame;
   private SettingsDialog settingsDialog;
   private UserPreferences preferences;
   private ButtonGroup onSyncOptionsGroup;
   private LogJFrame logFrame = null;
   private JMenuItem synchronize = null;
   private JMenuItem backup      = null;
   private JMenuItem restore     = null;

   private JMenu file;
   private JMenu settings;
   private JMenu help;
   private JMenuItem export;
   private JMenuItem log;
   private JMenuItem quit;
   private JMenuItem connection;
   private JMenuItem jConduits;
   private JMenuItem preferencesMenuItem;
   private JMenuItem helpTopics;
   private JMenuItem about;
   private JMenu     onSync;

   private static ResourceBundle rb = ResourceBundle.getBundle("org.jSyncManager.Client.Resources.Text.JSyncManClientResources");

   public static String ON_SYNC_STANDARD_SYNC = rb.getString("standard_sync");
   public static String ON_SYNC_RESTORE       = rb.getString("restore_sync");
   public static String ON_SYNC_BACKUP        = rb.getString("backup_sync");

// ==========================================================================

public ApplicationJMenuBar(ApplicationJFrame frame, UserPreferences prefs) {
   this.parentFrame = frame;

   file = new JMenu(rb.getString("file_option"));
   settings = new JMenu(rb.getString("settings_option"));
   help = new JMenu(rb.getString("help_option"));

   export      = new JMenuItem(rb.getString("export_data"));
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


   logFrame = new LogJFrame(temp, getPreferences());
   log.addActionListener(new java.awt.event.ActionListener() {
      public void actionPerformed(java.awt.event.ActionEvent e) {
         logFrame.show();
      }
   });

   export.addActionListener(new java.awt.event.ActionListener() {
      public void actionPerformed(java.awt.event.ActionEvent e) {
         JFileChooser chooser = new JFileChooser();
         chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
         chooser.showSaveDialog(temp);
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
         System.exit(1);
      }
   });

   this.add(file);
   this.add(settings);
   this.add(help);

   file.add(export);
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

public UserPreferences getPreferences() {
   return this.preferences;
} // end-method

// --------------------------------------------------------------------------

public void setPreferences(UserPreferences value) {
   this.preferences = value;
   this.updateValues();
} // end-method

// --------------------------------------------------------------------------

public void saveUserPreferences() {
   this.saveOnSyncValue();
   preferences.saveChanges();
} // end-method

// --------------------------------------------------------------------------

private void saveOnSyncValue() {
   Object[] selectedObjects = this.onSyncOptionsGroup.getSelection().getSelectedObjects();
   JMenuItem item = (JMenuItem)selectedObjects[0];
   preferences.setTaskPerformedOnSync(item.getName());
} // end-method

// --------------------------------------------------------------------------

private void updateValues() {
   updateOnSyncValue(preferences.getTaskPerformedOnSync());
} // end-method

// --------------------------------------------------------------------------

private void updateOnSyncValue(String value) {
   java.util.Enumeration e = onSyncOptionsGroup.getElements();
   while (e.hasMoreElements()) {
      JMenuItem item = (JMenuItem) e.nextElement();
      if (item.getText().equals(value)) {
         item.setSelected(true);
         return;
      }
   }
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
   export.setEnabled(state);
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
} // end-method

// ==========================================================================

} // end-class