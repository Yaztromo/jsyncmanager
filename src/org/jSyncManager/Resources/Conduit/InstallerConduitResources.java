// --------------------------------------------------------------------------
// The jSyncManager Project -- Source File.
// Copyright (c) 1998 - 2002 Brad BARCLAY <bbarclay@acm.org>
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
// $Id: InstallerConduitResources.java,v 1.2 2002/11/15 14:47:46 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.Resources.Conduit;

import java.io.Serializable;

/** The default (English) language resources file for the jSyncManager Installer jConduit class.
  * @author Brad BARCLAY &lt;bbarclay@acm.org&gt;
  * @author Lost modified by: $Author: yaztromo $.
  * @version $Revision: 1.2 $
  */

public class InstallerConduitResources extends java.util.ListResourceBundle implements Serializable {
	static final Object[][] contents = {
		{"Language", "English"}, 
		{"Translator", "Brad BARCLAY"}, 
		{"Translator E-Mail", "bbarclay@acm.org"}, 
      {"conduit.name", "Installer jConduit"},
      {"conduit.description", "This jConduit provides the user with the ability to install databases to their handheld during synchronization."},
      {"installer.toplabel", "Databases scheduled for installation:"},
      {"installer.addfromdisk", "Add from Disk"},
      {"installer.addfromURL", "Add from URL"},
      {"installer.removedb", "Remove Database"},
      {"installer.dbopenerror", "Unable to load database: "},
      {"installer.writingdb", "Writing Database: "},
      {"installer.instdberror", "Unable to install database due to: "},
      {"installer.chooser.description", "PRC and PDB Files"},
      {"installer.urldlg.label", "Please enter the URL of the database to install:"},
      {"installer.urldlg.okbtn", "Ok"},
      {"installer.urldlg.cancelbtn", "Cancel"},
      {"installer.urldlg.title", "Load Database from URL"},
	};

/** Returns the contents of this ListBundleResources class.
  * @see java.util.ListBundleResource
  * @return an Object array containing this classes resources.
  */

public Object[][] getContents() {
	return contents;
}
/** Returns the name of the language this class represents.
  * @return the name of the language this class represents.
  */

public String toString() {
	return "English";
}
}
