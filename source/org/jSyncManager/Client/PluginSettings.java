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
// $Id: PluginSettings.java,v 1.4 2003/04/13 22:48:10 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.Client;

import javax.swing.*;

// ==========================================================================

/** Plugin Settings Panel.
 * Encapsulates all of the settings information for a plugin.
 * @author Ian DALLAS &lt;occupant@iandallas.com&gt;
 * <br>Last modified by: $Author: yaztromo $ on $Date: 2003/04/13 22:48:10 $.
 * @version $Revision: 1.4 $
 */

public class PluginSettings {
    int currentRow = 0;
    private JPanel fieldsPanel;
    private String name;
    private String description;
    private JPanel fieldsAndDescriptionPanel;
    protected Object associatedObject = null;

// ==========================================================================

    public PluginSettings() {
        this.fieldsPanel = new JPanel(new java.awt.GridBagLayout());
        this.fieldsPanel.setBorder(BorderFactory.createLineBorder(java.awt.Color.orange));
        this.fieldsPanel.setOpaque(false);
    }
    
// --------------------------------------------------------------------------
    
    /** Optional method intended for developers who wish to handle
     * the layout of individual fields themselves. Otherwise developers
     * can use the addField() methods. */
    public void setFieldsJPanel(JPanel panel) {
        this.fieldsPanel = panel;
    }
    
// --------------------------------------------------------------------------
    
    public JPanel getFieldsJPanel() {
        return this.fieldsPanel;
    }
    
// --------------------------------------------------------------------------
    
    /** Returns the combined fields and description panel. */
    protected JPanel getFieldsAndDescriptionJPanel() {
        return fieldsAndDescriptionPanel;
    }
    
// --------------------------------------------------------------------------
    
    /** Returns the name of the plugin. */
    public String getName() {
        return name;
    }
    
// --------------------------------------------------------------------------
    
    /** Sets the name of the plugin. */
    public void setName(String value) {
        this.name = value;
    }
    
// --------------------------------------------------------------------------
    
    /** Returns a description of the plugin which may optionally be in HTML format. */
    public String getDescription() {
        return description;
    }
    
// --------------------------------------------------------------------------
    
    /** Sets a description of the plugin which may optionally be in HTML format. */
    public void setDescription(String value) {
        this.description = value;
    }
    
// --------------------------------------------------------------------------
    
    public void addField(JComponent field) {
        addField(field, new JLabel(""));
    }
    
// --------------------------------------------------------------------------
    
    public void addField(JComponent field, String labelText) {
        addField(field, new JLabel(labelText));
    }
    
// --------------------------------------------------------------------------
    
    /** Adds the specified field to the JPanel. All fields will be
     * arranged in columns with labels on the left and fields on the right. */
    public void addField(JComponent field, JLabel label) {
        java.awt.GridBagConstraints gridBagConstraints;
        
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = currentRow;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(5, 5, 5, 5);

        label.setBorder(BorderFactory.createEtchedBorder(java.awt.Color.orange, java.awt.Color.black));
        fieldsPanel.add(label, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = currentRow;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(5, 5, 5, 5);

        field.setBorder(BorderFactory.createEtchedBorder(java.awt.Color.orange, java.awt.Color.black));
        fieldsPanel.add(field, gridBagConstraints);
        
        currentRow++;
    }
    
// --------------------------------------------------------------------------
    
    /** Notifies that plugin that settings have been changed and accepted. */
    public void saveChanges() {
        
    }
    
// --------------------------------------------------------------------------
    
    /** Called when a user edits fields and decides to cancel their changes.
     * Fields should revert to their state at the time of the last saveChanges()
     * call. */
    public void undoChanges() {
        
    }
    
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

