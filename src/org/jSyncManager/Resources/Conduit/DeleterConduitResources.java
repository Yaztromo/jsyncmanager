// --------------------------------------------------------------------------
// The jSyncManager Project -- Source File.
// Copyright (c) 1998 - 2002 Brad BARCLAY <bbarclay@acm.org>
// --------------------------------------------------------------------------
// OSI Certified Open Source Software
// This file is licensed under the GNU General Public License, version 2.
// http://www.opensource.org/licenses/gpl-license.php
// --------------------------------------------------------------------------
// $Id$
// --------------------------------------------------------------------------

package jSyncManager.Resources.Conduit;

import java.io.Serializable;

/** The default (English) language resources file for the jSyncManager Deleter jConduit class.
  * @author Brad BARCLAY &lt;bbarclay@acm.org&gt;
  * @author Lost modified by: $Author$.
  * @version $Revision$
  */

public class DeleterConduitResources extends java.util.ListResourceBundle implements Serializable {
	static final Object[][] contents = {
		{"Language", "English"}, 
		{"Translator", "Brad BARCLAY"}, 
		{"Translator E-Mail", "bbarclay@acm.org"}, 
      {"conduit.name", "Deleter jConduit"},
      {"conduit.description", "This jConduit provides the user with the ability to delete databases from their handheld during synchronization."},
      {"deleter.onoff.text", "Enable Deleter jConduit (for next sync only)."},
      {"deleter.bypassmodemsync", "The Deleter jConduit cannot function during a Modem Sync.  Bypassing..."},
      {"deleter.deletedb", "Deleting database: "},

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
