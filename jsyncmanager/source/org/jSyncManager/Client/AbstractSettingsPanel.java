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
// $Id: AbstractSettingsPanel.java,v 3.0001 2003/10/29 19:39:17 yaztromo Exp $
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
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2003/10/29 19:39:17 $.
  * @version $Revision: 3.0001 $
  */

public abstract class AbstractSettingsPanel extends JPanel implements ActionListener {
   /** A hash map for storing plug-in settings.                      */
   protected HashMap pluginSettingsHashMap;

   /** A handle to the previously selected plug-in.                  */
   protected Object previousSelectedPlugin;

   /** The plug-in settings panel.                                   */
   protected JPanel pluginSettingsPanel;

   /** The plug-in selection panel.                                  */
   protected JPanel pluginSelectionPanel;

   /** An editor pane to hold the plug-ins description.              */
   protected JEditorPane pluginDescription;

   /** A handle to the plug-in descriptions component.               */
   protected JComponent pluginDescriptionComponent;

   /** A handle to the application preferences object.               */
   protected RegistrationData preferences;

// ==========================================================================

   /** Creates a new Abstract Settings Panel.
     * @param preferences a handle to the active application settings object.
     */   
   public AbstractSettingsPanel(RegistrationData preferences) {
      this.preferences = preferences;
      this.pluginSettingsHashMap = new HashMap();
      this.setLayout(new BorderLayout());
      this.add(buildPluginSelectionPanel(), BorderLayout.NORTH);
      this.add(buildPluginSettingsPanel(), BorderLayout.CENTER);
   } // end-constructor

// ==========================================================================

   /** Build a JPanel to hold information about an installed plugin. 
     * @return the constructed JPanel object.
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
      constraints.weightx = 3.0;
      constraints.weighty = 1.0;
      constraints.gridwidth=GridBagConstraints.RELATIVE;
      constraints.gridheight=GridBagConstraints.REMAINDER;
      constraints.fill = GridBagConstraints.BOTH;
      panel.add(scrollPane, constraints);
      constraints.weightx = 1.0;
      constraints.gridx = GridBagConstraints.RELATIVE;
      constraints.gridwidth=GridBagConstraints.REMAINDER;
      constraints.gridheight=GridBagConstraints.REMAINDER;
    	panel.add(pluginDescriptionComponent, constraints);

      return panel;
   } // end-method

// --------------------------------------------------------------------------

   /** A method to process action events.
     * @param e the Action Event that triggered this method.
     */
   public final void actionPerformed(ActionEvent e) {
      Object pluginName = getSelectedPlugin();
      if (pluginName != this.previousSelectedPlugin) {
         showSelectedPluginSettings(pluginName);
      }
      handleActionEvent(e);
   } // end-method

// --------------------------------------------------------------------------

   /** Once a plugin has been selected, show the settings for it. 
     * @param pluginName the plug-in to display.
     */
   public void showSelectedPluginSettings(Object pluginName) {
      if (pluginName==null) return;

      this.previousSelectedPlugin = pluginName;

      PluginSettings settings = (PluginSettings) this.pluginSettingsHashMap.get(pluginName);
    	JPanel fieldsPanel = settings.getFieldsJPanel();

      pluginSettingsPanel.removeAll();
      pluginSettingsPanel.add(fieldsPanel);

      setPluginDescription(settings.getDescription(), fieldsPanel.getPreferredSize().height, fieldsPanel.getMaximumSize().height);
    	this.paintComponents(this.getGraphics());
  } // end-method

// --------------------------------------------------------------------------

   /** Sets the plug-ins description.
     * @param value the plug-ins description.
     * @param preferredHeight the preferred height for the description.
     * @param maxHeight the maximum height for the description.
     */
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
     * @return the created component containing the description.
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
     * @return the preferred size for this component as a Dimension object.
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

   /** An abstract method to allow sub-classes to process action events.
     * As this parent class needs to process certain events, sub-classes
     * that also need to handle their own events should implement this method instead of
     * actionPerformed.  After this class procosses the event, it will be passed onto the
     * subclass through this method.
     * @param e the Action Event that needs to be processed.
     */
   public abstract void handleActionEvent(ActionEvent e);

// --------------------------------------------------------------------------

   /** Retreives a handle to the selected plug-in.
     * @return a handle to the selected plug-in.
     */
   protected abstract Object getSelectedPlugin();

// --------------------------------------------------------------------------

   /** Add the specified plug-in settings object to this panel.
     * @param settings the PluginSettings object to add to this panel.
     */
   protected abstract void addPluginSettings(PluginSettings settings);

// --------------------------------------------------------------------------

   /** Builds the plug-in selection panel.
     * @return the constructed plug-in selection panel.
     */
   protected abstract JPanel buildPluginSelectionPanel();

// ==========================================================================

} // end-class

