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
// $Id: UserPreferences.java,v 1.2 2003/03/01 09:18:44 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.Client;

import java.io.File;
import java.util.HashMap;

/** The User Preferences class.
  * This class contains the user preferences.
  * @author Ian DALLAS &lt;occupant@iandallas.com&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2003/03/01 09:18:44 $.
  * @version $Revision: 1.2 $
  */

public class UserPreferences {

  private static HashMap loadedPreferences = new HashMap();

  private File dataExportDirectory;
  private File logExportFile;
  private String taskPerformedOnSync;
  private String selectedConnection;

  private UserPreferences() {
  }

  public void setDataExportDirectory(File value) { this.dataExportDirectory = value; }
  public File getDataExportDirectory() { return this.dataExportDirectory; }

  public void setLogExportFile(File value) { this.logExportFile = value; }
  public File getLogExportFile() { return this.logExportFile; }

  public void setTaskPerformedOnSync(String value) { this.taskPerformedOnSync = value; }
  public String getTaskPerformedOnSync() { return this.taskPerformedOnSync; }

  public void setSelectedConnection(String value) { this.selectedConnection = value; }
  public String getSelectedConnection() { return this.selectedConnection; }

  /** Factory method to load a user's preferences based on the users's name
   * or perhaps some other id field. The application should keep track of
   * which preferences files have been loaded, so that duplicate objects aren't created,
   * which would lead to persistence versioning issues.
   */

  public static UserPreferences load(Object userID) {
    // If it already exists, return it
    if (loadedPreferences.containsKey(userID)) {
      return (UserPreferences) loadedPreferences.get(userID);
    }
    // Otherwise create a new object. This should load previously saved users...
    else {
      UserPreferences preferences = new UserPreferences();
      loadedPreferences.put(userID, preferences);
      return preferences;
    }
  }

  /** Save changes to the UserPreferences. Should probably bounce them down to disk. */

  public void saveChanges() {
    throw new java.lang.UnsupportedOperationException("Method has not been implemented yet.");
  }

}