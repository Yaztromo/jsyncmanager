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
// $Id: PluginSettings.java,v 3.0001 2003/10/29 19:39:17 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.Client;

import javax.swing.*;

// ==========================================================================

/** Plugin Settings Panel.
  * Encapsulates all of the settings information for a plugin.
  * @author Ian DALLAS 
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2003/10/29 19:39:17 $.
  * @version $Revision: 3.0001 $
  */

public class PluginSettings {
   private int currentRow = 0;
   private JPanel fieldsPanel;
   private String name;
   private String description;
   private JPanel fieldsAndDescriptionPanel;
   protected Object associatedObject = null;

// ==========================================================================

   /** Create a new plug-in settings instance.
     */
   public PluginSettings() {
      this.fieldsPanel = new JPanel(new java.awt.GridBagLayout());
      this.fieldsPanel.setBorder(BorderFactory.createLineBorder(java.awt.Color.orange));
      this.fieldsPanel.setOpaque(false);
   } // end-constructor
    
// --------------------------------------------------------------------------
    
   /** Optional method intended for developers who wish to handle
     * the layout of individual fields themselves. Otherwise developers
     * can use the addField() methods. 
     */
   public void setFieldsJPanel(JPanel panel) {
      this.fieldsPanel = panel;
   } // end-method
    
// --------------------------------------------------------------------------

   /** Retreives the JPanel containing this plug-ins fields.
     * @return the JPanel containing this plug-ins fields.
     */
   public JPanel getFieldsJPanel() {
      fieldsPanel.validate();
      return this.fieldsPanel;
   } // end-method
    
// --------------------------------------------------------------------------
    
   /** Returns the combined fields and description panel. 
     * @return the combined fields and description panel. 
     */
   protected JPanel getFieldsAndDescriptionJPanel() {
       return fieldsAndDescriptionPanel;
   } // end-method
    
// --------------------------------------------------------------------------
    
   /** Returns the name of the plugin. 
     * @return the name of the plugin. 
     */
   public String getName() {
      return name;
   } // end-method
    
// --------------------------------------------------------------------------
    
   /** Sets the name of the plugin. 
     * @param value the name of the plugin. 
     */
   public void setName(String value) {
      this.name = value;
   } // end-method
    
// --------------------------------------------------------------------------
    
   /** Returns a description of the plugin which may optionally be in HTML format. 
     * @return a description of the plugin which may optionally be in HTML format. 
     */
   public String getDescription() {
      return description;
   } // end-method
    
// --------------------------------------------------------------------------
    
   /** Sets a description of the plugin which may optionally be in HTML format. 
     * @param value a description of the plugin which may optionally be in HTML format. 
     */
   public void setDescription(String value) {
      this.description = value;
   } // end-method
    
// --------------------------------------------------------------------------

   /** Adds the specified field to this plug-ins panel.
     * @param field the field to this plug-ins panel.
     */
   public void addField(JComponent field) {
      addField(field, new JLabel(""));
   } // end-method
    
// --------------------------------------------------------------------------
    
   /** Adds the specified field with the specified label to this plug-ins panel.
     * @param field the field to this plug-ins panel.
     * @param labelText the label to associate with this field.
     */
   public void addField(JComponent field, String labelText) {
      addField(field, new JLabel(labelText));
   } // end-method
    
// --------------------------------------------------------------------------
    
   /** Adds the specified field to the JPanel. All fields will be
     * arranged in columns with labels on the left and fields on the right. 
     * @param field the field to this plug-ins panel.
     * @param label the label to associate with this field.
     */
   public void addField(JComponent field, JLabel label) {
      java.awt.GridBagConstraints gridBagConstraints;
        
      gridBagConstraints = new java.awt.GridBagConstraints();
      gridBagConstraints.gridx = 0;
      gridBagConstraints.gridy = currentRow;
      gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
      gridBagConstraints.weightx = 0.5;

      label.setBorder(BorderFactory.createEtchedBorder(java.awt.Color.orange, java.awt.Color.black));
      fieldsPanel.add(label, gridBagConstraints);

      gridBagConstraints = new java.awt.GridBagConstraints();
      gridBagConstraints.gridx = 1;
      gridBagConstraints.gridy = currentRow;
      gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
      gridBagConstraints.weightx = 1.0;

      field.setBorder(BorderFactory.createEtchedBorder(java.awt.Color.orange, java.awt.Color.black));
      fieldsPanel.add(field, gridBagConstraints);
        
      currentRow++;
   } // end-method
    
// --------------------------------------------------------------------------
    
   /** Notifies that plugin that settings have been changed and accepted. 
     */
   public void saveChanges() {
   } // end-method
    
// --------------------------------------------------------------------------
    
   /** Called when a user edits fields and decides to cancel their changes.
     * Fields should revert to their state at the time of the last saveChanges()
     * call. 
     */
   public void undoChanges() {
   } // end-method
    
// --------------------------------------------------------------------------
    
   /** Sets the object associated with this plugin settings.
     * @param obj the object to assciate with this PluginSettings object.
     */
   public void setAssociation(Object obj) {
      associatedObject = obj;
   } // end-method
    
// --------------------------------------------------------------------------
    
   /** Retreives the object associated with this plugin settings.
     * @return the object associated with this plugin settings.
     */
   public Object getAssociation() {
      return associatedObject;
   } // end-method
    
// ==========================================================================
    
} // end-class

