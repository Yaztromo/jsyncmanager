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

package jSyncManager.Tools;

import jSyncManager.Protocol.Util.*;
import java.awt.*;
import java.io.PrintStream;

/** An application class used to extract database sets into PRC and PDB files.
  * This class is usuable by both other applications and in stand-alone
  * mode to extract PRC and PDB files from serialized DLPDatabaseSets.
  * @see jSyncManager.Protocol.Util.DLPDatabaseSet
  * @author Brad BARCLAY &lt;bbarclay@acm.org&gt;
  * @author Lost modified by: $Author$ on $Date$.
  * @version $Revision$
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
	String s2 = System.getProperty("jsyncman.home");
	if(s2 == null) s2 = System.getProperty("user.home");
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
