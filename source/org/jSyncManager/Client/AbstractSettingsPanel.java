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
// $Id: AbstractSettingsPanel.java,v 1.12 2003/07/15 17:19:22 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.Client;

import javax.swing.*;

import java.util.HashMap;
import java.util.Iterator;
import java.awt.*;
import java.awt.event.*;

// ==========================================================================

/** The Abstract Settings Panel.
  * This class is the abstract parent of all settings panels.
  * @author Ian DALLAS 
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2003/07/15 17:19:22 $.
  * @version $Revision: 1.12 $
  */

public abstract class AbstractSettingsPanel extends JPanel implements ActionListener {
   protected HashMap pluginSettingsHashMap;
   protected Object previousSelectedPlugin;
   protected JPanel pluginSettingsPanel;
   protected JPanel pluginSelectionPanel;
   protected JEditorPane pluginDescription;
   protected JComponent pluginDescriptionComponent;
   protected RegistrationData preferences;

   protected abstract Object getSelectedPlugin();
   protected abstract void addPluginSettings(PluginSettings settings);
   protected abstract JPanel buildPluginSelectionPanel();

// ==========================================================================
   
   public AbstractSettingsPanel(RegistrationData preferences) {
      this.preferences = preferences;
      this.pluginSettingsHashMap = new HashMap();
      this.setLayout(new BorderLayout());
      this.add(buildPluginSelectionPanel(), BorderLayout.NORTH);
      this.add(buildPluginSettingsPanel(), BorderLayout.CENTER);
   } // end-constructor

// ==========================================================================

   /** Build a JPanel to hold information about an installed plugin. 
     */
   protected JPanel buildPluginSettingsPanel() {

      JPanel panel = new JPanel();
      panel.setLayout(new GridBagLayout());

      this.pluginSettingsPanel = new JPanel();
      pluginSettingsPanel.setLayout(new FlowLayout());
      GridBagConstraints constraints = new GridBagConstraints();
    
      JComponent pluginDescriptionComponent = this.buildPluginDescriptionComponent();

      JScrollPane scrollPane = new JScrollPane(pluginSettingsPanel);
      constraints.gridx = 0;
      constraints.gridy = 0;
      constraints.weightx = 4.0;
      constraints.weighty = 1.0;
      constraints.gridwidth=GridBagConstraints.RELATIVE;
      constraints.gridheight=GridBagConstraints.REMAINDER;
      constraints.fill = constraints.BOTH;
      panel.add(scrollPane, constraints);
      constraints.weightx = 2.0;
      constraints.gridx = GridBagConstraints.RELATIVE;
      constraints.gridwidth=GridBagConstraints.REMAINDER;
      constraints.gridheight=GridBagConstraints.REMAINDER;
    	panel.add(pluginDescriptionComponent, constraints);

      return panel;
   } // end-method

// --------------------------------------------------------------------------

   public final void actionPerformed(ActionEvent e) {
      Object pluginName = getSelectedPlugin();
      if (pluginName != this.previousSelectedPlugin) {
         showSelectedPluginSettings(pluginName);
      }
      handleActionEvent(e);
   } // end-method

// --------------------------------------------------------------------------

   /** Once a plugin has been selected, show the settings for it. 
     */

   public void showSelectedPluginSettings(Object pluginName) {
      if (pluginName==null) return;

      this.previousSelectedPlugin = pluginName;

      PluginSettings settings = (PluginSettings) this.pluginSettingsHashMap.get(pluginName);
    	JPanel fieldsPanel = settings.getFieldsJPanel();

      pluginSettingsPanel.removeAll();

    	//GridBagConstraints constraints = new java.awt.GridBagConstraints();
    	//constraints.gridx = 0;
    	//constraints.gridy = 0;
    	//constraints.fill = java.awt.GridBagConstraints.BOTH;
    	//constraints.insets = new Insets(0,0,0,0);
    	//pluginSettingsPanel.add(fieldsPanel, constraints);
      pluginSettingsPanel.add(fieldsPanel);

      setPluginDescription(settings.getDescription(), fieldsPanel.getPreferredSize().height, fieldsPanel.getMaximumSize().height);
    	this.paintComponents(this.getGraphics());
  } // end-method

// --------------------------------------------------------------------------

   private void setPluginDescription(String value, int preferredHeight, int maxHeight) {
      // If a description has been supplied, show it
      if (value != null) {
         pluginDescription.setText(value);
      } else {
         pluginDescription.setText("");
      }

      pluginDescriptionComponent.setPreferredSize(new Dimension(200, preferredHeight));
      pluginDescriptionComponent.setMaximumSize(new Dimension(200, maxHeight));
      SwingUtilities.invokeLater(new Runnable() { // This code runs after other AWT code has finished.
         public void run() {
            ((JScrollPane)pluginDescriptionComponent).getViewport().setViewPosition(new Point(0,0));
         }
      });
   } // end-method

// --------------------------------------------------------------------------

   /** Creates a JEditorPane to hold <html> text describing a plugin,
     * if such text is supplied by the plugin developer.
     */

   protected JComponent buildPluginDescriptionComponent() {
      pluginDescription = new JEditorPane("text/html", "<html></html>");
      pluginDescription.setEditable(false);
      pluginDescription.setOpaque(false);

      JScrollPane scrollPane = new JScrollPane(pluginDescription);
      scrollPane.setBorder(null);

      this.pluginDescriptionComponent = scrollPane;

      return scrollPane;
   } // end-method

// --------------------------------------------------------------------------

   /** This is overriden so that the preferred size is the largest preferred size
     * of any PluginSettings objects that have been added. This ensures that the
     * JPanel is large enough to accomodate all plugins without resizing.
     */

   public Dimension getPreferredSize() {
      Iterator i = this.pluginSettingsHashMap.values().iterator();
      Dimension max = new Dimension(200, 100);
      while (i.hasNext()) {
         PluginSettings settings = (PluginSettings) i.next();
         JPanel fieldsPanel = settings.getFieldsJPanel();
         fieldsPanel.invalidate();
         max = combineDimensions(max, fieldsPanel.getPreferredSize());
      }
      this.pluginSettingsPanel.setPreferredSize(max);
      return super.getPreferredSize();
   } // end-method

// --------------------------------------------------------------------------

   /** Returns the max height and max width for a pair of Dimension objects. 
     */
   private Dimension combineDimensions(Dimension a, Dimension b) {
      int width = (int) Math.max(a.getWidth(), b.getWidth());
      int height = (int) Math.max(a.getHeight(), b.getHeight());
      return new Dimension(width, height);
   } // end-method

// --------------------------------------------------------------------------

   public abstract void handleActionEvent(ActionEvent e);

// ==========================================================================

} // end-class

