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
// $Id: jConduitsPanel.java,v 1.6 2003/04/07 22:56:38 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.Client;

import javax.swing.JPanel;
import java.util.ResourceBundle;
import javax.swing.*;
import java.awt.*;
import java.util.*;
import javax.swing.table.DefaultTableModel;
import java.awt.event.*;

import org.jSyncManager.API.Conduit.AbstractConduit;

/** The jConduits Panel.
  * This class handles the jConduits panel.
  * @author Ian DALLAS &lt;occupant@iandallas.com&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2003/04/07 22:56:38 $.
  * @version $Revision: 1.6 $
  */

public class jConduitsPanel extends AbstractSettingsPanel implements javax.swing.event.ListSelectionListener {

//  protected JTable jConduitJTable;
  protected JList jConduitList;
  protected HashMap isJConduitActive;
  protected ArrayList jConduitNames;
  private static ResourceBundle rb = ResourceBundle.getBundle("org.jSyncManager.Client.Resources.Text.JSyncManClientResources");
  private SettingsDialog parent;

  public jConduitsPanel(RegistrationData preferences, SettingsDialog parent) {

    super(preferences);

    this.parent=parent;
    isJConduitActive = new HashMap();
    jConduitNames = new ArrayList();

    Vector c=preferences.getConduits();
    for (int i=0;i<c.size();i++) {
      if (c.elementAt(i)!=null) {
         PluginSettings ps=createPluginSettings((AbstractConduit)c.elementAt(i));
         if (ps!=null) addPluginSettings(ps);
      } /* endif */
    } /* endfor */
  } // end-constructor

  protected Object getSelectedPlugin() {
    return jConduitList.getSelectedValue();
  }

  protected void addPluginSettings(PluginSettings settings) {
    String name = settings.getName();
    this.pluginSettingsHashMap.put(name, settings);
    this.jConduitNames.add(name);
    this.isJConduitActive.put(name, new Boolean(true));
    this.jConduitList.setListData(this.jConduitNames.toArray());
  }

  protected JPanel buildPluginSelectionPanel() {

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

    panel.setLayout(new BoxLayout(panel, BoxLayout.X_AXIS));

    panel.add(scrollPane);
    panel.add(Box.createHorizontalStrut(10));
    panel.add(Box.createHorizontalGlue());
    panel.add(install);
    panel.add(Box.createHorizontalStrut(5));
    panel.add(remove);
    panel.setBorder(BorderFactory.createEmptyBorder(10,10,10,9));
    panel.setBackground(java.awt.Color.white);

    return panel;
  }

  public void valueChanged(javax.swing.event.ListSelectionEvent e) {
    if (jConduitList.getSelectedValue()==null) {
      System.err.println("jConduitList.getSelectedValue() returned null!");
      return;
    } /* endif */
    String name = jConduitList.getSelectedValue().toString();
    this.showSelectedPluginSettings(name);
  }

public void handleActionEvent(ActionEvent ae) {

} // end-method

protected PluginSettings createPluginSettings(AbstractConduit conduit) {
   if (conduit==null) return null;
   PluginSettings ret = new PluginSettings();

   try {
      ret.setFieldsJPanel(conduit.getConfigurationPanel());
      ret.setName(conduit.getConduitName());
      ret.setDescription(conduit.getConduitDescription());
   } /* endtry */
   catch (Throwable t) {
      t.printStackTrace(System.err);
      return null;
   } /* endcatch */
   return ret;   
} // end-method

} // end-class

