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
// $Id: AddConduitDialog.java,v 1.4 2003/02/13 07:29:02 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.Client;

/**
 * <p>Title: </p>
 * <p>Description: </p>
 * <p>Copyright: Copyright (c) 2003</p>
 * <p>Company: </p>
 * @author unascribed
 * @version 1.0
 */

import javax.swing.*;

public class ApplicationJMenuBar extends JMenuBar {

  private ApplicationJFrame parentFrame;
  private SettingsDialog settingsDialog;
  private UserPreferences preferences;
  private ButtonGroup onSyncOptionsGroup;

  public static String ON_SYNC_STANDARD_SYNC = "Stanard Sync";
  public static String ON_SYNC_RESTORE       = "Restore";
  public static String ON_SYNC_BACKUP        = "Backup";

  public ApplicationJMenuBar(ApplicationJFrame frame) {

    this.parentFrame = frame;

    JMenu file = new JMenu("File");
    JMenu settings = new JMenu("Settings");
    JMenu help = new JMenu("Help");

    JMenuItem export      = new JMenuItem("Export Data...");
    JMenuItem log         = new JMenuItem("View Log...");
    JMenuItem quit        = new JMenuItem("Quit");
    JMenuItem connection  = new JMenuItem("Connection...");
    JMenuItem jConduits   = new JMenuItem("jConduits...");
    JMenuItem preferencesMenuItem = new JMenuItem("Preferences...");
    JMenuItem helpTopics  = new JMenuItem("Help Topics");
    JMenuItem about       = new JMenuItem("About jSyncmanager");

    JMenu     onSync      = new JMenu("On Sync");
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


    log.addActionListener(new java.awt.event.ActionListener() {
      public void actionPerformed(java.awt.event.ActionEvent e) {
        LogJFrame logFrame = new LogJFrame(temp, getPreferences());
        logFrame.setText("Blah, blah, blah. <br><br>Yada, yada, yada.");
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

}