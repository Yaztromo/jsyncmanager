// --------------------------------------------------------------------------
// The jSyncManager Project -- Source File.
// Copyright (c) 1998 - 2004 Brad BARCLAY <bbarclay@jsyncmanager.org>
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
// $Id: jConduitsPanel.java,v 3.3 2004/07/14 04:31:15 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.Client;

import javax.swing.*;
import java.awt.*;
import java.util.*;
import java.awt.event.*;

import org.jSyncManager.API.Conduit.AbstractConduit;
import org.jSyncManager.Client.GUIParts.*;

// ==========================================================================

/** The jConduits Panel.
  * This class handles the jConduits panel.
  * @author Ian DALLAS 
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2004/07/14 04:31:15 $.
  * @version $Revision: 3.3 $
  */
public final class jConduitsPanel extends AbstractSettingsPanel implements javax.swing.event.ListSelectionListener, java.awt.event.ActionListener {
   private JList jConduitList;
   private HashMap isJConduitActive;
   private ArrayList jConduitNames;
   private static ResourceBundle rb = ResourceBundle.getBundle("org.jSyncManager.Client.Resources.Text.JSyncManClientResources");
   private SettingsDialog parent;
   private JButton install;
   private JButton remove;
   private DefaultListModel listModel;
   private JConduitInstallDialog instDlg = null;
    
// ==========================================================================

   /** Constructs a new jConduits Panel instance.
     * @param preferences the user application preferences object to use.
     * @param parent the parent SettingsDialog object.
     */    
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
    
   /** Retreives a handle to the selected plug-in.
     * @return a handle to the selected plug-in.
     */
   protected Object getSelectedPlugin() {
      return jConduitList.getSelectedValue();
   } // end-method
    
// --------------------------------------------------------------------------
    
   /** Add the specified plug-in settings object to this panel.
     * @param settings the PluginSettings object to add to this panel.
     */
   protected void addPluginSettings(PluginSettings settings) {
      String name = settings.getName();
      this.pluginSettingsHashMap.put(name, settings);
      this.jConduitNames.add(name);
      this.isJConduitActive.put(name, new Boolean(true));
      listModel.addElement(name);
   } // end-method
    
// --------------------------------------------------------------------------
    
   /** Builds the plug-in selection panel.
     * @return the constructed plug-in selection panel.
     */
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
        
      JPanel panel = new JPanel(new GridBagLayout());
      GridBagConstraints constraints = new GridBagConstraints();
        
      constraints.gridx = 0;
      constraints.gridy = 0;
      constraints.insets = new Insets(5, 5, 5, 5);
      constraints.fill = GridBagConstraints.BOTH;
      constraints.weightx = 1.0;
      constraints.weighty = 1.0;
      panel.add(scrollPane, constraints);

      constraints.gridx = 1;
      constraints.gridy = 0;
      constraints.insets = new Insets(5, 5, 5, 5);
      constraints.fill = GridBagConstraints.HORIZONTAL;
      panel.add(install);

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

   /** An event handler to manage when a list has had its value changed.
     * @param e the ListSelectionEvent that triggered this method call.
     */    
   public void valueChanged(javax.swing.event.ListSelectionEvent e) {
      if (jConduitList.getSelectedValue()==null) return;
      String name = jConduitList.getSelectedValue().toString();
      this.showSelectedPluginSettings(name);
   } // end-method
    
// --------------------------------------------------------------------------
    
   /** An method to handle the processing of action events from the parent class.
     * @param ae the Action Event that needs to be processed.
     */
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
         if (ae.getSource()==instDlg.okButton) {
            instDlg.hide();
            installConduit(instDlg.getSelected());
            instDlg.getEntryField().setText("");
            instDlg.getEntryField().setEnabled(false);
            instDlg.clearButtons();
            return;
         } /* endif */
         if (ae.getSource()==instDlg.cancelButton) {
            instDlg.getEntryField().setText("");
            instDlg.getEntryField().setEnabled(false);
            instDlg.clearButtons();
            instDlg.hide();
         } /* endif */
      } /* endif */
   } // end-method
    
// --------------------------------------------------------------------------
    
   private PluginSettings createPluginSettings(AbstractConduit conduit) {
      if (conduit==null) return null;
      PluginSettings ret = new PluginSettings();
        
      try {
         JPanel jcPanel=conduit.getConfigurationPanel();
         if (jcPanel!=null) ret.setFieldsJPanel(jcPanel);
         else ret.setFieldsJPanel(new JPanel());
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
      instDlg.show();
   } // end-method
    
// --------------------------------------------------------------------------
    
   private void installConduit(String s) {
      AbstractConduit conduit;
      DetailedErrorMessageDialog demd=new DetailedErrorMessageDialog(getParentDialog(), rb.getString("error.conduitinstaller.title"));
        
      try {
         Class cls = Class.forName(s);
         conduit = (AbstractConduit)cls.newInstance();
      } catch (NullPointerException exc) {
         return;
      } catch(Throwable t) {
         // Handle Conduit Not Found error here
         demd.setErrorText(rb.getString("error.conduitinstaller.notfound.error"));
         demd.setDescriptionText(rb.getString("error.conduitinstaller.notfound.desc"));
         demd.setDetailsText(t);
         demd.show();
         return;
      } // end-try
        
      if(!(conduit instanceof AbstractConduit)) {
         // Error!
         // Not a Conduit error.
         demd.setErrorText(rb.getString("error.conduitinstaller.notaconduit.error"));
         demd.setDescriptionText(rb.getString("error.conduitinstaller.notaconduit.desc"));
         demd.setDetailsText(rb.getString("error.conduitinstaller.notaconduit.details"));
         demd.show();
      } else {
         // Make sure this jConduit isn't already installed.
         try {
            preferences.getConduit(conduit.getConduitName());
            // Conduit already installed error.
            //demd.setErrorText(rb.getString("error.conduitinstaller.alreadyinstalled.error"));
            //demd.setDescriptionText(rb.getString("error.conduitinstaller.alreadyinstalled.desc"));
            //demd.setDetailsText(rb.getString("error.conduitinstaller.alreadyinstalled.details"));
            //demd.show();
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
      DetailedErrorMessageDialog demd=new DetailedErrorMessageDialog(getParentDialog(), rb.getString("error.conduitinstaller.title"));

      if (conduit==null) {
         // Handle Conduit Not Found error here
         demd.setErrorText(rb.getString("error.conduitinstaller.notfound.error"));
         demd.setDescriptionText(rb.getString("error.conduitinstaller.notfound.desc"));
         Throwable t = instDlg.getFailureThrowable();
         if (t == null) demd.setDetailsText(rb.getString("error.conduitinstaller.notfound.desc"));
         else demd.setDetailsText(t);
         demd.show();
         return;
      } /* endif */
        
      if(!(conduit instanceof AbstractConduit)) {
         // Error!
         // Not a Conduit error.
         demd.setErrorText(rb.getString("error.conduitinstaller.notaconduit.error"));
         demd.setDescriptionText(rb.getString("error.conduitinstaller.notaconduit.desc"));
         demd.setDetailsText(rb.getString("error.conduitinstaller.notaconduit.details"));
         demd.show();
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

// --------------------------------------------------------------------------

/** Iterates through all of the jConduits calling their jConduitDialogActionPerformed methods
  * with the specified action value.
  * @param action an integer represneting the action taken in this dialog.
  */

void sendButtonActionMessage(int action) {
   Iterator jConduitIterator = pluginSettingsHashMap.values().iterator();

   while (jConduitIterator.hasNext()) {
      AbstractConduit tempConduit = (AbstractConduit)((PluginSettings)jConduitIterator.next()).getAssociation();
      tempConduit.jConduitDialogActionPerformed(action);
   } // end-while
} // end-method

// --------------------------------------------------------------------------

/** Retrieves the parent JDialog for this panel.
  * @return  the parent JDialog for this panel.
  */
protected JDialog getParentDialog() {
   Container temp = getParent();
   while (!(temp instanceof JDialog)) temp = temp.getParent();
   return (JDialog)temp;
} // end-method

// ==========================================================================
    
} // end-class

