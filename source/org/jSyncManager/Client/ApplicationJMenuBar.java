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
// $Id: ApplicationJMenuBar.java,v 1.3 2003/03/01 06:49:08 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.Client;

import javax.swing.*;
import java.util.ResourceBundle;

/** The main menu bar class.
  * This class handled the menu bar for the jSyncmanager Swing GUI.
  * @author Ian DALLAS &lt;occupant@iandallas.com&gt;
  * <br>Last modified by: $Author$ on $Date$.
  * @version $Revision$
  */

public class ApplicationJMenuBar extends JMenuBar implements LogStreamInterface {

  private ApplicationJFrame parentFrame;
  private SettingsDialog settingsDialog;
  private UserPreferences preferences;
  private ButtonGroup onSyncOptionsGroup;
  private LogJFrame logFrame = null;

  private static ResourceBundle rb = ResourceBundle.getBundle("org.jSyncManager.Client.Resources.Text.JSyncManClientResources");

  public static String ON_SYNC_STANDARD_SYNC = rb.getString("standard_sync");
  public static String ON_SYNC_RESTORE       = rb.getString("restore_sync");
  public static String ON_SYNC_BACKUP        = rb.getString("backup_sync");

  public ApplicationJMenuBar(ApplicationJFrame frame) {

    this.parentFrame = frame;

    JMenu file = new JMenu(rb.getString("file_option"));
    JMenu settings = new JMenu(rb.getString("settings_option"));
    JMenu help = new JMenu(rb.getString("help_option"));

    JMenuItem export      = new JMenuItem(rb.getString("export_data"));
    JMenuItem log         = new JMenuItem(rb.getString("view_log"));
    JMenuItem quit        = new JMenuItem(rb.getString("quit_option"));
    JMenuItem connection  = new JMenuItem(rb.getString("connection"));
    JMenuItem jConduits   = new JMenuItem(rb.getString("jconduits"));
    JMenuItem preferencesMenuItem = new JMenuItem(rb.getString("preferences_option"));
    JMenuItem helpTopics  = new JMenuItem(rb.getString("help_topics"));
    JMenuItem about       = new JMenuItem(rb.getString("about_jsyncmanager"));

    JMenu     onSync      = new JMenu(rb.getString("sync_type"));
    JMenuItem synchronize = new JRadioButtonMenuItem(this.ON_SYNC_STANDARD_SYNC);
    JMenuItem backup      = new JRadioButtonMenuItem(this.ON_SYNC_BACKUP);
    JMenuItem restore     = new JRadioButtonMenuItem(this.ON_SYNC_RESTORE);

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

  }

  private void showSettingsDialog(String tab) {

    if (settingsDialog == null) {
      settingsDialog = new SettingsDialog(parentFrame, this.getPreferences());
    }
    settingsDialog.pack();
    settingsDialog.setLocationRelativeTo(parentFrame);
    settingsDialog.setTab(tab);
    settingsDialog.pack();
    settingsDialog.show();

  }

  public UserPreferences getPreferences() {
    return this.preferences;
  }

  public void setPreferences(UserPreferences value) {
    this.preferences = value;
    this.updateValues();
  }

  public void saveUserPreferences() {
    this.saveOnSyncValue();
    preferences.saveChanges();
  }

  private void saveOnSyncValue() {
    Object[] selectedObjects = this.onSyncOptionsGroup.getSelection().getSelectedObjects();
    JMenuItem item = (JMenuItem)selectedObjects[0];
    preferences.setTaskPerformedOnSync(item.getName());
  }

  private void updateValues() {
    updateOnSyncValue(preferences.getTaskPerformedOnSync());
  }

  private void updateOnSyncValue(String value) {
    java.util.Enumeration e = onSyncOptionsGroup.getElements();
    while (e.hasMoreElements()) {
      JMenuItem item = (JMenuItem) e.nextElement();
      if (item.getText().equals(value)) {
        item.setSelected(true);
        return;
      }
    }
  }

public void postToLog(String in) {
   logFrame.appendText(in);
} // end-method

}