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
// $Id: UserPreferences.java,v 1.3 2003/04/13 22:48:10 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.Client;

import java.io.File;
import java.util.HashMap;

// ==========================================================================

/** The User Preferences class.
  * This class contains the user preferences.
  * @author Ian DALLAS &lt;occupant@iandallas.com&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2003/04/13 22:48:10 $.
  * @version $Revision: 1.3 $
  */

public class UserPreferences {

   private static HashMap loadedPreferences = new HashMap();

   private File dataExportDirectory;
   private File logExportFile;
   private String taskPerformedOnSync;
   private String selectedConnection;

// ==========================================================================

   private UserPreferences() {
   } // end-constructor

// ==========================================================================

   public void setDataExportDirectory(File value) {
      this.dataExportDirectory = value; 
   } // end-method

// --------------------------------------------------------------------------

   public File getDataExportDirectory() { 
      return this.dataExportDirectory;
   } // end-method

// --------------------------------------------------------------------------

   public void setLogExportFile(File value) { 
      this.logExportFile = value; 
   } // end-method

// --------------------------------------------------------------------------

   public File getLogExportFile() { 
      return this.logExportFile; 
   } // end-method

// --------------------------------------------------------------------------

   public void setTaskPerformedOnSync(String value) { 
      this.taskPerformedOnSync = value; 
   } // end-method

// --------------------------------------------------------------------------

   public String getTaskPerformedOnSync() { 
      return this.taskPerformedOnSync; 
   } // end-method

// --------------------------------------------------------------------------

   public void setSelectedConnection(String value) { 
      this.selectedConnection = value; 
   } // end-method

// --------------------------------------------------------------------------

   public String getSelectedConnection() { 
      return this.selectedConnection; 
   } // end-method

// --------------------------------------------------------------------------

   /** Factory method to load a user's preferences based on the users's name
     * or perhaps some other id field. The application should keep track of
     * which preferences files have been loaded, so that duplicate objects aren't created,
     * which would lead to persistence versioning issues.
     */
   public static UserPreferences load(Object userID) {
      // If it already exists, return it
      if (loadedPreferences.containsKey(userID)) {
         return (UserPreferences) loadedPreferences.get(userID);
      } else {
         // Otherwise create a new object. This should load previously saved users...
         UserPreferences preferences = new UserPreferences();
         loadedPreferences.put(userID, preferences);
         return preferences;
      }
   } // end-method

// --------------------------------------------------------------------------

  /** Save changes to the UserPreferences. Should probably bounce them down to disk. 
    */
   public void saveChanges() {
      throw new java.lang.UnsupportedOperationException("Method has not been implemented yet.");
   } // end-method

// ==========================================================================

} // end-class
