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
 * <p>Description: Parent dialog window that manages a tabbed pane with
 * UserPreferences, Connection, and jConduit settings panels.</p>
 * <p>Copyright: Copyright (c) 2003</p>
 * <p>Company: </p>
 * @author unascribed
 * @version 1.0
 */

import javax.swing.*;
import java.awt.event.*;
import java.awt.*;
import java.util.HashMap;
import org.jSyncManager.Client.Layout.TableLayout;

public class SettingsDialog extends JDialog {

  private JTabbedPane tabbedPane;
  private HashMap tabs;
  private JButton ok;
  private JButton cancel;
  private JButton help;

  private UserPreferences preferences;

  public static final String CONNECTIONS_TAB = "Connection";
  public static final String JCONDUITS_TAB   = "jConduits";
  public static final String PREFERENCES_TAB = "Preferences";

  public SettingsDialog(Frame owner, UserPreferences preferences) {

    super(owner);
    this.preferences = preferences;

    tabs = new HashMap();

    tabbedPane = buildTabbedPane();
    JPanel buttonPanel = buildButtonPanel();

    this.setModal(true);
    this.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
    this.setTitle("Settings");

    int border = 10;
    double[][] sizes = {
      {border, TableLayout.FILL, border}, // columns
      {border, TableLayout.PREFERRED, 5, TableLayout.PREFERRED, border} // rows
      };
    TableLayout table = new TableLayout(sizes);
    this.getContentPane().setLayout(table);

    this.getContentPane().add(tabbedPane, "1,1");
    this.getContentPane().add(buttonPanel, "1,3");

  }

  public void setTab(String tab) {
    this.tabbedPane.setSelectedComponent((JComponent)tabs.get(tab));
  }

  private JTabbedPane buildTabbedPane() {

    ConnectionPanel connections = new ConnectionPanel(preferences);
    jConduitsPanel jconduits = new jConduitsPanel(preferences);
    UserPreferencesPanel preferencesPanel = new UserPreferencesPanel(preferences);

/*************************************************************************************/
// Add code here to select the proper connection and jconduit based on the user's preferences
/*************************************************************************************/

    tabs.put(CONNECTIONS_TAB, new JScrollPane(connections));
    tabs.put(JCONDUITS_TAB, new JScrollPane(jconduits));
    tabs.put(PREFERENCES_TAB, new JScrollPane(preferencesPanel));

    JTabbedPane tabbedPane = new JTabbedPane();
    tabbedPane.addTab(CONNECTIONS_TAB, (JComponent)tabs.get(CONNECTIONS_TAB));
    tabbedPane.addTab(JCONDUITS_TAB, (JComponent)tabs.get(JCONDUITS_TAB));
    tabbedPane.addTab(PREFERENCES_TAB, (JComponent)tabs.get(PREFERENCES_TAB));

    return tabbedPane;
  }

  private JPanel buildButtonPanel() {

    ok = new JButton("OK");
    cancel = new JButton("Cancel");
    help = new JButton("Help");

    final JDialog temp = this;
    cancel.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        temp.hide();
      }
    });

    JPanel buttonPanel = new JPanel();
    buttonPanel.add(ok);
    buttonPanel.add(Box.createHorizontalStrut(5));
    buttonPanel.add(cancel);
    buttonPanel.add(Box.createHorizontalStrut(5));
    buttonPanel.add(help);
    buttonPanel.setOpaque(false);
    FlowLayout layout = (FlowLayout) buttonPanel.getLayout();
    layout.setAlignment(FlowLayout.RIGHT);
    layout.setHgap(0);
    layout.setVgap(0);

    return buttonPanel;

  }

}