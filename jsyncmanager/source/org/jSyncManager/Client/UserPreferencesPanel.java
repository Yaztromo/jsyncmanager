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
// $Id: UserPreferencesPanel.java,v 3.0001 2003/10/29 19:39:17 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.Client;

import javax.swing.*;
import java.awt.event.*;
import java.awt.*;
import java.util.ResourceBundle;

// ==========================================================================

/** The User Preferences Panel.
  * This class contains the user preferences panel.
  * @author Ian DALLAS 
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2003/10/29 19:39:17 $.
  * @version $Revision: 3.0001 $
  */

public final class UserPreferencesPanel extends JPanel implements ActionListener {
   private RegistrationData preferences;
   private static ResourceBundle rb = ResourceBundle.getBundle("org.jSyncManager.Client.Resources.Text.JSyncManClientResources");
   private SettingsDialog parent;
   private JCheckBox useDateTimeSync = null;

// ==========================================================================

   /** Constructs a new UserPreferencesPanel.
     * @param preferences the user preferences class instance.
     * @param parent the parent SettingsDialog.
     */
   public UserPreferencesPanel(RegistrationData preferences, SettingsDialog parent) {
      super();
      this.preferences=preferences;
      setLayout(new GridLayout(0, 1));
      useDateTimeSync = new JCheckBox(rb.getString("use_date_time_sync"), preferences.getSyncTimeOption());

      add(useDateTimeSync);

      this.parent=parent;
   } // end-constructor

// ==========================================================================

   /** Saves changes to the UserPreferences object and calls UserPreferences.saveChanges(). 
     */
   public void save() {
      preferences.setSyncTimeOption(isDateTimeSyncEnabled());
   } // end-method

// --------------------------------------------------------------------------

   /** A method to handle events.
     * @param ae the ActionEvent to be processed.
     */
   public void actionPerformed(ActionEvent ae) {
      save();
   } // end-method

// --------------------------------------------------------------------------

   /** Tests to see wether or not the date/time synchronization option is enabled.
     * @return <b>true</b> if date/time synchronization is enabled, <b>false</b> otherwise.
     */
   boolean isDateTimeSyncEnabled() {
      return useDateTimeSync.isSelected();
   } // end-method

// ==========================================================================

} // end-class

