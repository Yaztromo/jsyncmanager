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
// $Id: UserPreferencesPanel.java,v 1.2 2003/03/01 01:17:20 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.Client;

import javax.swing.*;
import java.awt.event.*;
import java.io.File;
import java.awt.FlowLayout;
import java.util.ResourceBundle;

/** The User Preferences Panel.
  * This class contains the user preferences panel.
  * @author Ian DALLAS &lt;occupant@iandallas.com&gt;
  * <br>Last modified by: $Author$ on $Date$.
  * @version $Revision$
  */

public class UserPreferencesPanel extends JPanel {

  private JTextField dataExportDirectory;
  private UserPreferences preferences;
  private static ResourceBundle rb = ResourceBundle.getBundle("org.jSyncManager.Client.Resources.Text.JSyncManClientResources");

  public UserPreferencesPanel(UserPreferences preferences) {

    FlowLayout flow = (FlowLayout) this.getLayout();
    flow.setAlignment(flow.LEFT);

    this.add(new JLabel(rb.getString("export_dir")));
    this.add(buildDataExportDirectoryField(preferences.getDataExportDirectory()));

  }

  /** Saves changes to the UserPreferences object and calls UserPreferences.saveChanges(). */

  public void save() {
    File exportDir = stringToFile(dataExportDirectory.getText());
    preferences.setDataExportDirectory(exportDir);
    preferences.saveChanges();
  }

  /** If the string is empty or null, or the file doesn't exist, a
   * null object will be returned.
   */

  private File stringToFile(String value) {
    File file = new File(value);
    if (file.exists()) {
      return file;
    }
    else {
      return null;
    }

  }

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

    JPanel panel = new JPanel();
    panel.add(dataExportDirectory);
    panel.add(browse);
    return panel;

  }

}