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
// $Id: SettingsDialog.java,v 3.3 2004/07/14 04:31:15 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.Client;

import javax.swing.*;
import javax.help.*;
import java.awt.event.*;
import java.awt.*;
import java.util.HashMap;
import java.util.ResourceBundle;

// ==========================================================================

/** The Settings dialog.
  * Parent dialog window that manages a tabbed pane with
  * UserPreferences, Connection, and jConduit settings panels.
  * @author Ian DALLAS 
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2004/07/14 04:31:15 $.
  * @version $Revision: 3.3 $
  */

public class SettingsDialog extends JDialog {
   private JTabbedPane tabbedPane;
   private HashMap tabs;

   /** The settings dialog Ok button.          */
   JButton ok;

   /** The settings dialog Cancel button.          */
   JButton cancel;

   /** The settings dialog Help button.          */
   JButton help;
    
   private RegistrationData preferences = null;
   private static ResourceBundle rb = ResourceBundle.getBundle("org.jSyncManager.Client.Resources.Text.JSyncManClientResources");
    
   private ConnectionPanel connections = null;
   private jConduitsPanel jconduits = null;
   private UserPreferencesPanel preferencesPanel = null;

   /** A field to store the name label for the connections tab.               */    
   public static final String CONNECTIONS_TAB = rb.getString("connection_option");

   /** A field to store the name label for the jConduits tab.                 */    
   public static final String JCONDUITS_TAB   = rb.getString("jconduits2");

   /** A field to store the name label for the preferences tab.               */    
   public static final String PREFERENCES_TAB = rb.getString("preferences_option");

   /** A useful constant to denote when the parent settings dialogs
     * Cancel or Close buttons have been pressed.                         */
   public static final int CANCEL_BUTTON_PRESSED = org.jSyncManager.API.Conduit.AbstractConduit.CANCEL_BUTTON_PRESSED; 

   /** A useful constant to denote when the parent settings dialogs 
     * OK button has been pressed.                                        */
   public static final int OK_BUTTON_PRESSED = org.jSyncManager.API.Conduit.AbstractConduit.OK_BUTTON_PRESSED;

   /** A useful constant to denote when the parent settings dialogs
     * Cancel or Close buttons have been pressed.                         */
   public static final int HELP_BUTTON_PRESSED = org.jSyncManager.API.Conduit.AbstractConduit.HELP_BUTTON_PRESSED; 
  
// ==========================================================================

   /** Create a new SettingDialog.
     * @param owner the owning frame.
     * @param preferences the user application preferences object for this instance.
     */    
   public SettingsDialog(Frame owner, RegistrationData preferences) {
      super(owner);
      java.awt.GridBagConstraints gridBagConstraints;

      this.getContentPane().setLayout(new GridBagLayout());
      this.preferences = preferences;
        
      tabs = new HashMap();
      
      tabbedPane = buildTabbedPane();
      JPanel buttonPanel = buildButtonPanel();
        
      this.setModal(true);
      this.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
      this.setTitle(rb.getString("settings_option"));

      gridBagConstraints = new java.awt.GridBagConstraints();
      gridBagConstraints.gridx = 0;
      gridBagConstraints.gridy = 0;
      gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
      gridBagConstraints.weightx = 1.0;
      gridBagConstraints.weighty = 1.0;
      gridBagConstraints.insets = new java.awt.Insets(5, 0, 5, 0);
      this.getContentPane().add(tabbedPane, gridBagConstraints);

      gridBagConstraints = new java.awt.GridBagConstraints();
      gridBagConstraints.gridx = 0;
      gridBagConstraints.gridy = 1;
      gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
      gridBagConstraints.weightx = 1.0;
      gridBagConstraints.insets = new java.awt.Insets(5, 0, 5, 0);
      this.getContentPane().add(buttonPanel, gridBagConstraints);
      
      setLocationRelativeTo(null);
   } // end-constructor
    
// ==========================================================================

   /** Sets the specified tab.
     * @param tab the name of the tab to set.
     */    
   public void setTab(String tab) {
      this.tabbedPane.setSelectedComponent((JComponent)tabs.get(tab));
   } // end-method
    
// --------------------------------------------------------------------------
    
   private JTabbedPane buildTabbedPane() {
      connections = new ConnectionPanel(preferences, this);
      jconduits = new jConduitsPanel(preferences, this);
      preferencesPanel = new UserPreferencesPanel(preferences, this);
        
      tabs.put(CONNECTIONS_TAB, connections);
      tabs.put(JCONDUITS_TAB, jconduits);
      tabs.put(PREFERENCES_TAB, preferencesPanel);
        
      JTabbedPane tabbedPane = new JTabbedPane();
      tabbedPane.addTab(CONNECTIONS_TAB, (JComponent)tabs.get(CONNECTIONS_TAB));
      tabbedPane.addTab(JCONDUITS_TAB, (JComponent)tabs.get(JCONDUITS_TAB));
      tabbedPane.addTab(PREFERENCES_TAB, (JComponent)tabs.get(PREFERENCES_TAB));
        
      return tabbedPane;
   } // end-method
    
// --------------------------------------------------------------------------
    
   private JPanel buildButtonPanel() {
      java.awt.GridBagConstraints gridBagConstraints;
      ok = new JButton(rb.getString("ok_button"));
      cancel = new JButton(rb.getString("cancel_button"));
      help = new JButton(rb.getString("help_option"));
        
      final JDialog temp = this;
      cancel.addActionListener(new ActionListener() {
         public void actionPerformed(ActionEvent e) {
            temp.hide();
	    jconduits.sendButtonActionMessage(CANCEL_BUTTON_PRESSED);
         }
      });
        
      ok.addActionListener(connections);
      ok.addActionListener(jconduits);
      ok.addActionListener(preferencesPanel);
      ok.addActionListener(new ActionListener() {
         public void actionPerformed(ActionEvent e) {
            temp.hide();
	    jconduits.sendButtonActionMessage(OK_BUTTON_PRESSED);
         }
      });

      try {
         JsmHelpSingleton helpSingleton = JsmHelpSingleton.getHelpSingleton();
         helpSingleton.getHelpBroker().enableHelp(help, "jsm_welcome", helpSingleton.getHelpSet());
         help.addActionListener(new CSH.DisplayHelpFromSource(helpSingleton.getHelpBroker()));
      } /* endtry */
      catch (NoClassDefFoundError e) {
         // JavaHelp is not available.  Disable the help button.
         help.setEnabled(false);
      } /* endcatch */

      help.addActionListener(new ActionListener() {
         public void actionPerformed(ActionEvent e) {
            JsmHelpSingleton hs;
            try {
               hs = JsmHelpSingleton.getHelpSingleton();
            } /* endtry */
            catch (NoClassDefFoundError err) {
               // If we get here, JavaHelp is unavailable, so we'll just return.
               return;
            } /* endcatch */

            if (tabbedPane.getSelectedComponent()==connections) {
               // Show the Transports TOC
               hs.getHelpBroker().setCurrentView("transport_toc");
            } /* endif */

            if (tabbedPane.getSelectedComponent()==jconduits) {
               // Show the Transports TOC
               hs.getHelpBroker().setCurrentView("jconduit_toc");
            } /* endif */

            if (tabbedPane.getSelectedComponent()==preferencesPanel) {
               // Show the Transports TOC
               hs.getHelpBroker().setCurrentView("preferences_toc");
            } /* endif */
	    jconduits.sendButtonActionMessage(HELP_BUTTON_PRESSED);
         }
      });
      

      JPanel buttonPanel = new JPanel();
      buttonPanel.setLayout(new GridBagLayout());
      gridBagConstraints = new java.awt.GridBagConstraints();
      gridBagConstraints.gridx = 0;
      gridBagConstraints.gridy = 0;
      gridBagConstraints.fill = java.awt.GridBagConstraints.NONE;
      gridBagConstraints.insets = new java.awt.Insets(0, 5, 0, 5);
      buttonPanel.add(ok, gridBagConstraints);
        
      gridBagConstraints = new java.awt.GridBagConstraints();
      gridBagConstraints.gridx = 1;
      gridBagConstraints.gridy = 0;
      gridBagConstraints.fill = java.awt.GridBagConstraints.NONE;
      gridBagConstraints.insets = new java.awt.Insets(0, 5, 0, 5);
      buttonPanel.add(cancel, gridBagConstraints);

      gridBagConstraints = new java.awt.GridBagConstraints();
      gridBagConstraints.gridx = 2;
      gridBagConstraints.gridy = 0;
      gridBagConstraints.fill = java.awt.GridBagConstraints.NONE;
      gridBagConstraints.insets = new java.awt.Insets(0, 5, 0, 5);
      buttonPanel.add(help, gridBagConstraints);
      buttonPanel.setOpaque(false);
        
      return buttonPanel;
   } // end-method
    
// --------------------------------------------------------------------------

   /** Sets the transport listener object for this settings dialog.
     * @param listener the transport listener object for this settings dialog.
     */
   void setTransportListener(TransportChangedListener listener) {
      connections.setTransportListener(listener);
   } // end-method
    
// --------------------------------------------------------------------------

   /** Tests to see if date/time synchronization is enabled.
     * @return <b>true</b> if date/time synchronization is enabled, <b>false</b> otherwise.
     */    
   boolean isDateTimeSyncEnabled() {
      return preferencesPanel.isDateTimeSyncEnabled();
   } // end-method
    
// --------------------------------------------------------------------------
    
   /** Getter for ok button.
     * @return the ok button.
     */
   public javax.swing.JButton getOk() {
      return ok;
   } // end-method
    
// --------------------------------------------------------------------------
    
   /** Setter for the ok button.
     * @param ok new value for the ok button.
     */
   public void setOk(javax.swing.JButton ok) {
      this.ok = ok;
   } // end-method
    
// --------------------------------------------------------------------------
    
   /** Getter for property help.
     * @return value of property help.
     */
   public javax.swing.JButton getHelp() {
      return help;
   } // end-method
    
// --------------------------------------------------------------------------
    
   /** Setter for property help.
     * @param help new value of property help.
     */
   public void setHelp(javax.swing.JButton help) {
      this.help = help;
   } // end-method
    
// --------------------------------------------------------------------------
    
   /** Getter for property cancel.
     * @return value of property cancel.
     */
   public javax.swing.JButton getCancel() {
      return cancel;
   } // end-method
    
// --------------------------------------------------------------------------
    
   /** Setter for property cancel.
     * @param cancel new value of property cancel.
     */
   public void setCancel(javax.swing.JButton cancel) {
      this.cancel = cancel;
   } // end-method
    
// --------------------------------------------------------------------------

   /** Sets the visibility of this dialog.
     * @param b <b>true</b> if this dialog should be visible, <b>false</b> otherwise.
     */
   public void show() {
      java.awt.Rectangle rect=getBounds();
      java.awt.Dimension dimension = java.awt.Toolkit.getDefaultToolkit().getScreenSize();
      setBounds((dimension.width - rect.width) / 2, (dimension.height - rect.height) / 2, rect.width, rect.height);
      super.show();
   } // end-method

// ==========================================================================
    
} // end-class

