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
// $Id: UserPreferencesPanel.java,v 1.6 2003/04/03 20:56:40 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.Client;

import javax.swing.*;
import java.awt.event.*;
import java.io.File;
import java.awt.*;
import java.util.ResourceBundle;
import org.jSyncManager.API.Threads.Synchronizer;

// ==========================================================================

/** The User Preferences Panel.
  * This class contains the user preferences panel.
  * @author Ian DALLAS &lt;occupant@iandallas.com&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2003/04/03 20:56:40 $.
  * @version $Revision: 1.6 $
  */

public class UserPreferencesPanel extends JPanel implements ActionListener {

  private JTextField dataExportDirectory;
  private RegistrationData preferences;
  private static ResourceBundle rb = ResourceBundle.getBundle("org.jSyncManager.Client.Resources.Text.JSyncManClientResources");
  private SettingsDialog parent;
  private JCheckBox useDateTimeSync = null;

// ==========================================================================

  public UserPreferencesPanel(RegistrationData preferences, SettingsDialog parent) {
    super();
    this.preferences=preferences;
    JPanel exportPanel = new JPanel();
    FlowLayout flow = (FlowLayout) exportPanel.getLayout();
    flow.setAlignment(flow.LEFT);
    setLayout(new GridLayout(0, 1));
    useDateTimeSync = new JCheckBox(rb.getString("use_date_time_sync"), preferences.getSyncTimeOption());

    exportPanel.add(new JLabel(rb.getString("export_dir")));
    exportPanel.add(buildDataExportDirectoryField(new File(Synchronizer.getHomeDirectory())));

    add(useDateTimeSync);
    add(exportPanel);

    this.parent=parent;
  }

// ==========================================================================

  /** Saves changes to the UserPreferences object and calls UserPreferences.saveChanges(). */

  public void save() {
    //File exportDir = stringToFile(dataExportDirectory.getText());
    //preferences.setDataExportDirectory(exportDir);
    preferences.setSyncTimeOption(isDateTimeSyncEnabled());
  }

// --------------------------------------------------------------------------

  /** If the string is empty or null, or the file doesn't exist, a
   * null object will be returned.
   */

  private File stringToFile(String value) {
    File file = new File(value);
    if (file.exists()) {
      return file;
    } else {
      return null;
    }
  }

// --------------------------------------------------------------------------

  private JComponent buildDataExportDirectoryField(File directory) {
    dataExportDirectory = new JTextField();
    dataExportDirectory.setColumns(20);

    if (directory != null) {
      dataExportDirectory.setText(directory.getAbsolutePath());
    }

    // Allows local instance to be referenced in an annonymous class
    final JPanel temp = this;

    JButton browse = new JButton(rb.getString("browse"));
    browse.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        String currentSelection = dataExportDirectory.getText();
        File currentDirectory = new File(currentSelection);
        if (currentDirectory.exists() && currentDirectory.isDirectory()) {
          chooser.setSelectedFile(currentDirectory);
        }
        int returnValue = chooser.showSaveDialog(temp);
        if (returnValue == chooser.APPROVE_OPTION) {
          File selected = chooser.getSelectedFile();
          dataExportDirectory.setText(selected.getAbsolutePath());
        }
      }
    });

    browse.setEnabled(false);
    dataExportDirectory.setEditable(false);

    JPanel panel = new JPanel();
    panel.add(dataExportDirectory);
    panel.add(browse);
    return panel;

  }

// --------------------------------------------------------------------------

public void actionPerformed(ActionEvent ae) {
   save();
} // end-method

// --------------------------------------------------------------------------

boolean isDateTimeSyncEnabled() {
   return useDateTimeSync.isSelected();
} // end-method

// ==========================================================================

} // end-class