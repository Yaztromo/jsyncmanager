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
// $Id: SettingsDialog.java,v 1.5 2003/03/03 06:40:43 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.Client;

import javax.swing.*;
import java.awt.event.*;
import java.awt.*;
import java.util.HashMap;
import java.util.ResourceBundle;

import org.jSyncManager.Client.Layout.TableLayout;

// ==========================================================================

/** The Settings dialog.
  * Parent dialog window that manages a tabbed pane with 
  * UserPreferences, Connection, and jConduit settings panels.
  * @author Ian DALLAS &lt;occupant@iandallas.com&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2003/03/03 06:40:43 $.
  * @version $Revision: 1.5 $
  */

public class SettingsDialog extends JDialog {

   private JTabbedPane tabbedPane;
   private HashMap tabs;
   JButton ok;
   private JButton cancel;
   private JButton help;

   private RegistrationData preferences = null;
   private static ResourceBundle rb = ResourceBundle.getBundle("org.jSyncManager.Client.Resources.Text.JSyncManClientResources");

   private ConnectionPanel connections = null;
   private jConduitsPanel jconduits = null;
   private UserPreferencesPanel preferencesPanel = null;

   public static final String CONNECTIONS_TAB = rb.getString("connection_option");
   public static final String JCONDUITS_TAB   = rb.getString("jconduits2");
   public static final String PREFERENCES_TAB = rb.getString("preferences_option");

// ==========================================================================

public SettingsDialog(Frame owner, RegistrationData preferences) {
   super(owner);
   this.preferences = preferences;

   tabs = new HashMap();

   tabbedPane = buildTabbedPane();
   JPanel buttonPanel = buildButtonPanel();

   this.setModal(true);
   this.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
   this.setTitle(rb.getString("settings_option"));

   int border = 10;
   double[][] sizes = {
      {border, TableLayout.FILL, border}, // columns
      {border, TableLayout.PREFERRED, 5, TableLayout.PREFERRED, border} // rows
   };
   TableLayout table = new TableLayout(sizes);
   this.getContentPane().setLayout(table);

   this.getContentPane().add(tabbedPane, "1,1");
   this.getContentPane().add(buttonPanel, "1,3");
} // end-constructor

// ==========================================================================

public void setTab(String tab) {
   this.tabbedPane.setSelectedComponent((JComponent)tabs.get(tab));
} // end-method

// --------------------------------------------------------------------------

private JTabbedPane buildTabbedPane() {
   connections = new ConnectionPanel(preferences, this);
   jconduits = new jConduitsPanel(preferences, this);
   preferencesPanel = new UserPreferencesPanel(preferences, this);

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
} // end-method

// --------------------------------------------------------------------------

private JPanel buildButtonPanel() {
   ok = new JButton(rb.getString("ok_button"));
   cancel = new JButton(rb.getString("cancel_button"));
   help = new JButton(rb.getString("help_option"));

   final JDialog temp = this;
   cancel.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
         temp.hide();
      }
   });

   ok.addActionListener(connections);
   ok.addActionListener(jconduits);
   ok.addActionListener(preferencesPanel);
   ok.addActionListener(new ActionListener() {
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
} // end-method

// --------------------------------------------------------------------------

void setTransportListener(TransportChangedListener listener) {
   connections.setTransportListener(listener);
} // end-method

// --------------------------------------------------------------------------

boolean isDateTimeSyncEnabled() {
   return preferencesPanel.isDateTimeSyncEnabled();
} // end-method

// ==========================================================================

} // end-class