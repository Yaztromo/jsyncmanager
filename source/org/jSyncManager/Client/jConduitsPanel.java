// --------------------------------------------------------------------------
// The jSyncManager Project -- Source File.
// Copyright (c) 1998 - 2003 Brad BARCLAY <bbarclay@jsyncmanager.org>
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
// $Id: jConduitsPanel.java,v 1.15 2003/06/16 08:12:12 dingodave Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.Client;

import javax.swing.JPanel;
import java.util.ResourceBundle;
import javax.swing.*;
import java.awt.*;
import java.util.*;
import java.awt.event.*;

import org.jSyncManager.API.Conduit.AbstractConduit;
import org.jSyncManager.Client.GUIParts.*;

// ==========================================================================

/** The jConduits Panel.
 * This class handles the jConduits panel.
 * @author Ian DALLAS &lt;occupant@iandallas.com&gt;
 * <br>Last modified by: $Author: dingodave $ on $Date: 2003/06/16 08:12:12 $.
 * @version $Revision: 1.15 $
 */
public class jConduitsPanel extends AbstractSettingsPanel implements javax.swing.event.ListSelectionListener, java.awt.event.ActionListener {
    protected JList jConduitList;
    protected HashMap isJConduitActive;
    protected ArrayList jConduitNames;
    private static ResourceBundle rb = ResourceBundle.getBundle("org.jSyncManager.Client.Resources.Text.JSyncManClientResources");
    private SettingsDialog parent;
    protected JButton install;
    protected JButton remove;
    protected DefaultListModel listModel;
    protected JConduitInstallDialog instDlg = null;
    
    // ==========================================================================
    
    public jConduitsPanel(RegistrationData preferences, SettingsDialog parent) {
        super(preferences);
        
        this.parent=parent;
        isJConduitActive = new HashMap();
        jConduitNames = new ArrayList();
        
        Vector c=preferences.getConduits();
        for (int i=0;i<c.size();i++) {
            if (c.elementAt(i)!=null) {
                PluginSettings ps=createPluginSettings((AbstractConduit)c.elementAt(i));
                ps.setAssociation((AbstractConduit)c.elementAt(i));
                if (ps!=null) addPluginSettings(ps);
            } /* endif */
        } /* endfor */
        
        if (listModel.getSize()>0) {
            jConduitList.setSelectedIndex(0);
            jConduitList.ensureIndexIsVisible(0);
        } /* endif */
        
    } // end-constructor
    
    // ==========================================================================
    
    protected Object getSelectedPlugin() {
        return jConduitList.getSelectedValue();
    } // end-method
    
    // --------------------------------------------------------------------------
    
    protected void addPluginSettings(PluginSettings settings) {
        String name = settings.getName();
        this.pluginSettingsHashMap.put(name, settings);
        this.jConduitNames.add(name);
        this.isJConduitActive.put(name, new Boolean(true));
        listModel.addElement(name);
    } // end-method
    
    // --------------------------------------------------------------------------
    
    protected JPanel buildPluginSelectionPanel() {
        if (listModel==null) listModel=new DefaultListModel();
        jConduitList = new JList(listModel);
        jConduitList.addListSelectionListener(this);
        jConduitList.setOpaque(false);
        jConduitList.setVisibleRowCount(4);
        jConduitList.setSelectionBackground(Color.black);
        jConduitList.setSelectionForeground(Color.white);
        jConduitList.setBackground(null);
        JScrollPane scrollPane = new JScrollPane(jConduitList);
        scrollPane.setBorder(BorderFactory.createLineBorder(java.awt.Color.orange));
        
        install = new JButton(rb.getString("install"));
        remove = new JButton(rb.getString("remove"));
        
        install.addActionListener(this);
        remove.addActionListener(this);
        
//        install.setAlignmentX(JPanel.RIGHT_ALIGNMENT);
//        remove.setAlignmentX(JPanel.RIGHT_ALIGNMENT);
//        install.setAlignmentY(JPanel.TOP_ALIGNMENT);
//        remove.setAlignmentY(JPanel.TOP_ALIGNMENT);
//        scrollPane.setAlignmentX(JPanel.LEFT_ALIGNMENT);
//        scrollPane.setAlignmentY(JPanel.TOP_ALIGNMENT);
        
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints constraints = new GridBagConstraints();
        //   panel.setLayout(new BoxLayout(panel, BoxLayout.X_AXIS));
        
        constraints.gridx = 0;
        constraints.gridy = 0;
        constraints.insets = new Insets(5, 5, 5, 5);
        constraints.fill = GridBagConstraints.BOTH;
        constraints.weightx = 1.0;
        constraints.weighty = 1.0;
        panel.add(scrollPane, constraints);
//        panel.add(Box.createHorizontalStrut(10));
//        panel.add(Box.createHorizontalGlue());
        constraints.gridx = 1;
        constraints.gridy = 0;
        constraints.insets = new Insets(5, 5, 5, 5);
        constraints.fill = GridBagConstraints.HORIZONTAL;
        panel.add(install);
//        panel.add(Box.createHorizontalStrut(5));
        constraints.gridx = 1;
        constraints.gridy = 1;
        constraints.insets = new Insets(5, 5, 5, 5);
        constraints.fill = GridBagConstraints.HORIZONTAL;
        panel.add(remove);
        panel.setBorder(BorderFactory.createEmptyBorder(10,10,10,9));
        panel.setBackground(java.awt.Color.white);
        
        return panel;
    } // end-method
    
    // --------------------------------------------------------------------------
    
    public void valueChanged(javax.swing.event.ListSelectionEvent e) {
        if (jConduitList.getSelectedValue()==null) return;
        String name = jConduitList.getSelectedValue().toString();
        this.showSelectedPluginSettings(name);
    } // end-method
    
    // --------------------------------------------------------------------------
    
    public void handleActionEvent(ActionEvent ae) {
        if (ae.getSource()==install) {
            // Install button was pressed here
            showInstConduitDlg();
            return;
        } /* endif */
        
        if (ae.getSource()==remove) {
            // Remove button was pressed here
            String jConduitName=(String)getSelectedPlugin();
            AbstractConduit c=(AbstractConduit)((PluginSettings)pluginSettingsHashMap.get(jConduitName)).getAssociation();
            
            // Remove it from the JList
            listModel.removeElement(jConduitName);
            
            // Remove it from the HashMap
            pluginSettingsHashMap.remove(jConduitName);
            
            // Remove it from the preferences object
            preferences.removeConduit(c);
            
            // Select the first item in the list
            if (listModel.getSize()>0) {
                jConduitList.setSelectedIndex(0);
                jConduitList.ensureIndexIsVisible(0);
            } else {
                // The list in now empty.  Display a blank Panel.
                pluginSettingsPanel.removeAll();
                pluginDescription.setText("");
                this.paintComponents(this.getGraphics());
            } /* endif */
            return;
        } /* endif */
        
        if (instDlg!=null) {
//            if (ae.getSource()==instDlg.okButton || ae.getSource()==instDlg.getNewentry()) {
            if (ae.getSource()==instDlg.okButton) {
                instDlg.setVisible(false);
                installConduit(instDlg.getSelected());
                instDlg.getEntryField().setText("");
                instDlg.getEntryField().setEnabled(false);
                instDlg.getNewentry().setSelected(false);
                return;
            } /* endif */
            if (ae.getSource()==instDlg.cancelButton) {
                instDlg.getEntryField().setText("");
                instDlg.getEntryField().setEnabled(false);
                instDlg.getNewentry().setSelected(false);
                instDlg.setVisible(false);
            } /* endif */
        } /* endif */
    } // end-method
    
    // --------------------------------------------------------------------------
    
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
    
    // --------------------------------------------------------------------------
    
    /** Called when the user presses the "Install" button to add a new jConduit.
     */
    private void showInstConduitDlg() {
        if (instDlg==null) instDlg = new JConduitInstallDialog(parent);
        instDlg.okButton.addActionListener(this);
        instDlg.cancelButton.addActionListener(this);
//        instDlg.getNewentry().addActionListener(this);
        instDlg.setVisible(true);
    } // end-method
    
    // --------------------------------------------------------------------------
    
    private void installConduit(String s) {
        AbstractConduit conduit;
        DetailedErrorMessageDialog demd=new DetailedErrorMessageDialog(instDlg, rb.getString("error.conduitinstaller.title"));
        
        try {
            //      Class cls = Class.forName("org.jSyncManager.Conduit." +s+"."+s);
            Class cls = Class.forName(s);
            conduit = (AbstractConduit)cls.newInstance();
        } 
        catch (NullPointerException exc) {
            return;
        }
        catch(Throwable t) {
            // Handle Conduit Not Found error here
            demd.setErrorText(rb.getString("error.conduitinstaller.notfound.error"));
            demd.setDescriptionText(rb.getString("error.conduitinstaller.notfound.desc"));
            demd.setDetailsText(t);
            demd.setVisible(true);
            return;
        } // end-try
        
        if(!(conduit instanceof AbstractConduit)) {
            // Error!
            // Not a Conduit error.
            demd.setErrorText(rb.getString("error.conduitinstaller.notaconduit.error"));
            demd.setDescriptionText(rb.getString("error.conduitinstaller.notaconduit.desc"));
            demd.setDetailsText(rb.getString("error.conduitinstaller.notaconduit.details"));
            demd.setVisible(true);
        } 
        else {
            // Make sure this jConduit isn't already installed.
            try {
                preferences.getConduit(conduit.getConduitName());
                // Conduit already installed error.
                //demd.setErrorText(rb.getString("error.conduitinstaller.alreadyinstalled.error"));
                //demd.setDescriptionText(rb.getString("error.conduitinstaller.alreadyinstalled.desc"));
                //demd.setDetailsText(rb.getString("error.conduitinstaller.alreadyinstalled.details"));
                //demd.setVisible(true);
            } /* endtry */
            catch (Throwable t) {
                // If we get here, it's because the jConduit was /not/ found, which is what we want.

                // Install the jConduit
                preferences.registerConduit(conduit);

                // Add the jConduit info to the panel
                PluginSettings ps=createPluginSettings(conduit);
                ps.setAssociation(conduit);
                if (ps!=null) addPluginSettings(ps);
            } /* endcatch */
        } /* endif */
        
        // Done!
    } // end-method
    
    // --------------------------------------------------------------------------
    
    private void installConduit(AbstractConduit conduit) {
        DetailedErrorMessageDialog demd=new DetailedErrorMessageDialog(instDlg, rb.getString("error.conduitinstaller.title"));

        if (conduit==null) {
            // Handle Conduit Not Found error here
            demd.setErrorText(rb.getString("error.conduitinstaller.notfound.error"));
            demd.setDescriptionText(rb.getString("error.conduitinstaller.notfound.desc"));
            demd.setDetailsText(rb.getString("error.conduitinstaller.notfound.desc"));
            demd.setVisible(true);
            return;
        } /* endif */
        
        if(!(conduit instanceof AbstractConduit)) {
            // Error!
            // Not a Conduit error.
            demd.setErrorText(rb.getString("error.conduitinstaller.notaconduit.error"));
            demd.setDescriptionText(rb.getString("error.conduitinstaller.notaconduit.desc"));
            demd.setDetailsText(rb.getString("error.conduitinstaller.notaconduit.details"));
            demd.setVisible(true);
        } else {
            // Make sure this jConduit isn't already installed.
            try {
                preferences.getConduit(conduit.getConduitName());
            } /* endtry */
            catch (Throwable t) {
                // If we get here, it's because the jConduit was /not/ found, which is what we want.

                // Install the jConduit
                preferences.registerConduit(conduit);

                // Add the jConduit info to the panel
                PluginSettings ps=createPluginSettings(conduit);
                ps.setAssociation(conduit);
                if (ps!=null) addPluginSettings(ps);
            } /* endcatch */
        } /* endif */
        
        // Done!
    } // end-method
    
    // ==========================================================================
    
} // end-class

