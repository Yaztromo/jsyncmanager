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
// $Id: ConnectionPanel.java,v 1.1 2003/02/28 04:11:54 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.Client;

import javax.swing.*;

/**
 * <p>Title: </p>
 * <p>Description: </p>
 * <p>Copyright: Copyright (c) 2003</p>
 * <p>Company: </p>
 * @author unascribed
 * @version 1.0
 */

import org.jSyncManager.Client.Layout.TableLayout;
import java.awt.*;
import java.util.ResourceBundle;

public class ConnectionPanel extends AbstractSettingsPanel {

  private JComboBox connection;
  private static ResourceBundle rb = ResourceBundle.getBundle("org.jSyncManager.Client.Resources.Text.JSyncManClientResources");

  public ConnectionPanel(UserPreferences preferences) {
    super(preferences);
    this.addPluginSettings(buildDockPanel());
    this.addPluginSettings(buildModemPanel());
    this.addPluginSettings(buildUSBPanel());
  }

  protected Object getSelectedPlugin() {
    return connection.getSelectedItem();
  }

  protected void addPluginSettings(PluginSettings settings) {
    String name = settings.getName();
    this.connection.addItem(name);
    this.pluginSettingsHashMap.put(name, settings);
    this.connection.addActionListener(this);
  }

  protected JPanel buildPluginSelectionPanel() {

    JPanel panel = new JPanel();
    int border = 10;
    double[][] sizes = {
      {border, TableLayout.PREFERRED, border, TableLayout.FILL, TableLayout.PREFERRED, 5, TableLayout.PREFERRED, border}, // columns
      {border, TableLayout.PREFERRED, border} // rows
      };
    TableLayout table = new TableLayout(sizes);
    panel.setLayout(table);

    connection = new JComboBox();
    connection.setOpaque(false);
    connection.setBorder(BorderFactory.createLineBorder(Color.orange));

    JButton install = new JButton(rb.getString("install"));
    JButton remove = new JButton(rb.getString("remove"));

    panel.add(connection, "1, 1");
    panel.add(install, "4, 1");
    panel.add(remove, "6, 1");

    panel.setBackground(Color.white);
    return panel;

  }

  protected PluginSettings buildDockPanel() {

    PluginSettings settings = new PluginSettings();
    settings.setName("Java Communications Serial API");

    JTextField textField = new JTextField();
    JCheckBox box = new JCheckBox();
    box.setOpaque(false);

    JComboBox commPort = new JComboBox();
    commPort.addItem("Comm 1");
    commPort.addItem("Comm 3");
    commPort.addItem("Comm 4");
    commPort.addItem("LPTI 1");

    JComboBox commSpeed = new JComboBox();
    commSpeed.addItem("9600");
    commSpeed.addItem("19200");
    commSpeed.addItem("57600");
    commSpeed.addItem("115200");

    settings.addField(commPort, "Comm Port");
    settings.addField(commSpeed, "Comm Speed");
    settings.addField(box, "Check box");

    return settings;

  }

  protected PluginSettings buildModemPanel() {

    PluginSettings panel = new PluginSettings();
    panel.setName("Java Communications Dock API");

    JTextField textField = new JTextField();
    JCheckBox box = new JCheckBox();
    box.setOpaque(false);

    JComboBox commPort = new JComboBox();
    commPort.addItem("Comm 1");
    commPort.addItem("Comm 3");
    commPort.addItem("Comm 4");
    commPort.addItem("LPTI 1");

    JComboBox commSpeed = new JComboBox();
    commSpeed.addItem("9600");
    commSpeed.addItem("19200");
    commSpeed.addItem("57600");
    commSpeed.addItem("115200");

    JTextField initString = new JTextField();

    panel.addField(textField, "Text Field");
    panel.addField(commPort, "Comm Port");
    panel.addField(commSpeed, "Comm Speed");
    panel.addField(box, "Check box");
    panel.setDescription("<b>About jUSB ConnectionSettings</b><br>Sing, O goddess, the anger of Achilles son of Peleus, that brought countless ills upon the Achaeans. Many a brave soul did it send hurrying down to Hades, and many a hero did it yield a prey to dogs and vultures, for so were the counsels of Jove fulfilled from the day on which the son of Atreus, king of men, and great Achilles, first fell out with one another.");

    return panel;

  }

  protected PluginSettings buildUSBPanel() {

    PluginSettings panel = new PluginSettings();
    panel.setName("jUSB");

    JTextField textField = new JTextField();
    JCheckBox box = new JCheckBox();
    box.setOpaque(false);

    JComboBox commSpeed = new JComboBox();
    commSpeed.addItem("Blue");
    commSpeed.addItem("Red");
    commSpeed.addItem("Orange");
    commSpeed.addItem("Green");

    JTextField initString = new JTextField();

    panel.addField(commSpeed, "Color");
    panel.addField(textField, "Name");

    return panel;

  }

}