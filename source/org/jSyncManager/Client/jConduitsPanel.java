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
// $Id: jConduitsPanel.java,v 1.3 2003/03/01 02:59:12 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.Client;

import javax.swing.JPanel;
import java.util.ResourceBundle;
import javax.swing.*;
import java.awt.*;
import java.util.*;
import javax.swing.table.DefaultTableModel;

/** The jConduits Panel.
  * This class handles the jConduits panel.
  * @author Ian DALLAS &lt;occupant@iandallas.com&gt;
  * <br>Last modified by: $Author$ on $Date$.
  * @version $Revision$
  */

public class jConduitsPanel extends AbstractSettingsPanel implements javax.swing.event.ListSelectionListener {

//  protected JTable jConduitJTable;
  protected JList jConduitList;
  protected HashMap isJConduitActive;
  protected ArrayList jConduitNames;
  private static ResourceBundle rb = ResourceBundle.getBundle("org.jSyncManager.Client.Resources.Text.JSyncManClientResources");

  public jConduitsPanel(UserPreferences preferences) {

    super(preferences);

    isJConduitActive = new HashMap();
    jConduitNames = new ArrayList();

    ConnectionPanel panel = new ConnectionPanel(preferences);
    //this.addPluginSettings(panel.buildDockPanel());
    //this.addPluginSettings(panel.buildModemPanel());
    //this.addPluginSettings(panel.buildUSBPanel());

  }

  protected Object getSelectedPlugin() {
    return jConduitList.getSelectedValue();
//    CustomTableModel model = (CustomTableModel) jConduitJTable.getModel();
//    return model.getValueAt(jConduitJTable.getSelectedRow(), jConduitJTable.getSelectedColumn());
  }

  protected void addPluginSettings(PluginSettings settings) {
    String name = settings.getName();
    this.pluginSettingsHashMap.put(name, settings);
    this.jConduitNames.add(name);
    this.isJConduitActive.put(name, new Boolean(true));
    this.jConduitList.setListData(this.jConduitNames.toArray());
  }

  protected JPanel buildPluginSelectionPanel() {

//    jConduitJTable = new JTable();
    jConduitList = new JList();
    jConduitList.addListSelectionListener(this);
    jConduitList.setOpaque(false);
    jConduitList.setVisibleRowCount(4);
    jConduitList.setSelectionBackground(Color.black);
    jConduitList.setSelectionForeground(Color.white);
    jConduitList.setBackground(null);
    JScrollPane scrollPane = new JScrollPane(jConduitList);
    scrollPane.setBorder(BorderFactory.createLineBorder(java.awt.Color.orange));

    JButton install = new JButton(rb.getString("install"));
    JButton remove = new JButton(rb.getString("remove"));

    install.setAlignmentX(JPanel.RIGHT_ALIGNMENT);
    remove.setAlignmentX(JPanel.RIGHT_ALIGNMENT);
    install.setAlignmentY(JPanel.TOP_ALIGNMENT);
    remove.setAlignmentY(JPanel.TOP_ALIGNMENT);
    scrollPane.setAlignmentX(JPanel.LEFT_ALIGNMENT);
    scrollPane.setAlignmentY(JPanel.TOP_ALIGNMENT);

    JPanel panel = new JPanel();
//    final ImageIcon image = new ImageIcon("pinstripes_large.gif");
//
//    JPanel panel = new JPanel(){
//      public void paintComponent(Graphics g){
//        g.drawImage(image.getImage(), 0, 0, null);
//        super.paintComponent(g);
//      }
//    };
//    panel.setOpaque(false);


    panel.setLayout(new BoxLayout(panel, BoxLayout.X_AXIS));
//    java.awt.FlowLayout flow = (java.awt.FlowLayout) panel.getLayout();
//    flow.setAlignment(flow.LEFT);

    panel.add(scrollPane);
    panel.add(Box.createHorizontalStrut(10));
    panel.add(Box.createHorizontalGlue());
    panel.add(install);
    panel.add(Box.createHorizontalStrut(5));
    panel.add(remove);
    panel.setBorder(BorderFactory.createEmptyBorder(10,10,10,9));
    panel.setBackground(java.awt.Color.white);

//    JPanel wrapper = new JPanel();
//    wrapper.add(panel);
//    java.awt.FlowLayout flow = (java.awt.FlowLayout) wrapper.getLayout();
//    flow.setAlignment(flow.LEFT);

//    return wrapper;
    return panel;
  }

  public void valueChanged(javax.swing.event.ListSelectionEvent e) {
    String name = jConduitList.getSelectedValue().toString();
    this.showSelectedPluginSettings(name);
  }

}

class CustomTableModel extends DefaultTableModel {

  private ArrayList jConduitNames;
  private HashMap isJConduitActive;

  public CustomTableModel(ArrayList jConduitNames, HashMap isJConduitActive) {
    System.out.println("Inside = " + jConduitNames.size());
    this.jConduitNames = jConduitNames;
    this.isJConduitActive = isJConduitActive;
  }

  public int getColumnCount() { return 2; }
  public int getRowCount() {
    if (jConduitNames == null)
      return 0;
    else
      return jConduitNames.size();
  }
  public Object getValueAt(int row, int col) {
    if (col == 0) {
      return new Boolean(true);
    }
    else if (col == 1) {
      return jConduitNames.get(row);
    }
    else {
      return null;
    }
  }
}

