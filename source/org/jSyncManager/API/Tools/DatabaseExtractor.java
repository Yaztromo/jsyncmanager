// --------------------------------------------------------------------------
// The jSyncManager Project -- Source File.
// Copyright (c) 1998 - 2003 Brad BARCLAY <bbarclay@jsyncmanager.org>
// --------------------------------------------------------------------------
// OSI Certified Open Source Software
// --------------------------------------------------------------------------
//
// This library is free software; you can redistribute it and/or modify it
// under the terms of the GNU Lesser General Public License as published 
// by the Free Software Foundation; either version 2.1 of the License, or 
// (at your option) any later version.
//
// This library is distributed in the hope that it will be useful, but
// WITHOUT ANY WARRANTY; without even the implied warranty of 
// MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU 
// Lesser General Public License for more details.
//
// You should have received a copy of the GNU Lesser General Public 
// License along with this library; if not, write to the Free Software
// Foundation, Inc., 59 Temple Place, Suite 330, Boston, MA 02111-1307 USA
//
// --------------------------------------------------------------------------
// $Id: DatabaseExtractor.java,v 1.3 2003/02/13 07:22:58 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Tools;

import org.jSyncManager.API.Protocol.Util.*;
import java.awt.*;
import java.io.PrintStream;
import org.jSyncManager.API.Threads.Synchronizer;

/** An application class used to extract database sets into PRC and PDB files.
  * This class is usuable by both other applications and in stand-alone
  * mode to extract PRC and PDB files from serialized DLPDatabaseSets.
  * @see org.jSyncManager.API.Protocol.Util.DLPDatabaseSet
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2003/02/13 07:22:58 $.
  * @version $Revision: 1.3 $
  */

public class DatabaseExtractor {

private DatabaseExtractor() {
}
/** Prompt the user for the database set to extract, and do the extraction.
  */

public static void doExtraction(Frame frame) {
	DLPDatabaseSet dlpdatabaseset = null;
	FileDialog filedialog = new FileDialog(frame);
	String s1 = System.getProperty("file.separator");
	String s2 = Synchronizer.getHomeDirectory();
	filedialog.setDirectory(s2);
	filedialog.setVisible(true);
	if(filedialog.getFile() == null) return;
	String s = filedialog.getDirectory() + s1 + filedialog.getFile();

	try {
		dlpdatabaseset = new DLPDatabaseSet(s);
	} catch(Exception exception) {
		System.out.println("Error while opening database set: " + exception.toString());
		return;
	}
	
	for(int i = 0; i < dlpdatabaseset.databaseCount(); i++) {
		System.out.println("Extracting database: " + dlpdatabaseset.getDatabase(i).getDatabaseInfo().getName());
		dlpdatabaseset.getDatabase(i).exportDatabase(filedialog.getDirectory());
	}
}
/** Runs the extractor in stand-alone mode.
  * This method neither requires nor expects any parameters.
  */

public static void main(String args[]) {
	doExtraction(new Frame());
	System.exit(0);
}
}
