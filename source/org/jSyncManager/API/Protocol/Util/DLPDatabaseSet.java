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
// $Id: DLPDatabaseSet.java,v 1.4 2003/04/13 22:48:08 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util;

import java.io.*;
import java.util.*;
import java.util.zip.*;


// ==========================================================================

/** DLPDatabaseSet class.
  * This class holds several databases.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2003/04/13 22:48:08 $.
  * @version $Revision: 1.4 $
  */

public class DLPDatabaseSet {
	private Vector databases;
	private java.util.Vector databaseInfoSet = new Vector();
	private boolean modifiedFlag=false;
	private final static String DB_LIST_FILENAME = "DBLISTOBJ";
	private boolean fromDirectory=false;
	private String filename;
	private String seperator=System.getProperty("file.separator");

// ==========================================================================

public DLPDatabaseSet() {
	databases = new Vector();
} // end-constructor

// --------------------------------------------------------------------------

/**
 * 
 * @param filename java.lang.String
 */

public DLPDatabaseSet(String filename) throws Exception {
	this.filename=filename;
	FileInputStream fis=new FileInputStream(filename+seperator+DB_LIST_FILENAME);
	InflaterInputStream iis=new InflaterInputStream(fis);
	ObjectInputStream ois=new ObjectInputStream(iis);
	databaseInfoSet=(Vector)ois.readObject();
	fromDirectory=true;

	ois.close();
	iis.close();
	fis.close();
} // end-constructor

// ==========================================================================

public void addDatabase(DLPDatabase db) {
	modifiedFlag=true;
	addDatabaseInfo(db.getDatabaseInfo());

	if(!fromDirectory) {
		databases.addElement(db);
	} else {
		try {
			// Write this file directly to the directory.
			FileOutputStream fos=new FileOutputStream(filename+seperator+db.getUniqueDBID());
			DeflaterOutputStream dos=new DeflaterOutputStream(fos);
			ObjectOutputStream oos=new ObjectOutputStream(dos);

			oos.writeObject(db);

			oos.close();
			dos.close();
			fos.close();
		} catch (IOException e) {
			return;
		}
	}
} // end-method

// --------------------------------------------------------------------------

/**
 * 
 * @param dbInfo jSyncManager.Protocol.Util.DLPDatabaseInfo
 */

private void addDatabaseInfo(DLPDatabaseInfo dbInfo) {
	databaseInfoSet.addElement(dbInfo);
} // end-method

// --------------------------------------------------------------------------

public int databaseCount() {
	return getDatabaseInfoSet().size();
} // end-method

// --------------------------------------------------------------------------

public DLPDatabase getDatabase(int i) {
	if (!fromDirectory) {
		return (DLPDatabase)databases.elementAt(i%databaseCount());
	} else {
		try {
			FileInputStream fis=new FileInputStream(filename+seperator+getDatabaseInfo(i).getUniqueDBID());
			InflaterInputStream iis=new InflaterInputStream(fis);
			ObjectInputStream ois=new ObjectInputStream(iis);

			DLPDatabase ret=(DLPDatabase)ois.readObject();
			ois.close();
			iis.close();
			fis.close();
			
			return ret;
		}catch (Exception e) {
			return null;
		}
	}
} // end-method

// --------------------------------------------------------------------------

public DLPDatabase getDatabase(String s) {
	for(int i = 0; i < databases.size(); i++) {
		if(getDatabase(i).getDatabaseInfo().getName().equals(s)) return getDatabase(i);
	}
	return null;
} // end-method

// --------------------------------------------------------------------------

/**
 * 
 * @return jSyncManager.Protocol.Util.DLPDatabaseInfo
 * @param dbNum int
 */

public DLPDatabaseInfo getDatabaseInfo(int dbNum) {
	return (DLPDatabaseInfo)databaseInfoSet.elementAt(dbNum);
} // end-method

// --------------------------------------------------------------------------

public DLPDatabaseInfo getDatabaseInfo(String s) {
	if (fromDirectory) {
		for(int i = 0; i < databaseInfoSet.size(); i++) {
			if(getDatabaseInfo(i).getName().equals(s)) return getDatabaseInfo(i);
		}
	} else {
		for(int i = 0; i < databases.size(); i++) {
			if(getDatabase(i).getDatabaseInfo().getName().equals(s)) return getDatabase(i).getDatabaseInfo();
		}
	}

	return null;
} // end-method

// --------------------------------------------------------------------------

/**
 * 
 * @return java.util.Vector
 */

private java.util.Vector getDatabaseInfoSet() {
	return databaseInfoSet;
} // end-method

// --------------------------------------------------------------------------

public boolean hasDatabase(String s) {
	for(int i=0;i<databaseCount();i++) {
		if (getDatabaseInfo(i).getName().equals(s)) return true;
	}
	return false;
} // end-method

// --------------------------------------------------------------------------

/**
 * 
 * @return boolean
 */

public boolean isModified() {
	return modifiedFlag;
} // end-method

// --------------------------------------------------------------------------

public void removeDatabase(int i) {
	modifiedFlag=true;
	DLPDatabaseInfo temp=getDatabaseInfo(i);
	removeDatabaseInfo(i);

	if(!fromDirectory) {
		databases.removeElementAt(i);
	} else {
		// Delete the file
		File file=new File(filename+seperator+temp.getUniqueDBID());
		file.delete();
	}
} // end-method

// --------------------------------------------------------------------------

public void removeDatabase(String s) {
	if (!fromDirectory) {
		for(int i = 0; i < databases.size(); i++) {
			if(getDatabase(i).getDatabaseInfo().getName().equals(s)) {
				removeDatabase(i);
				return;
			}
		}
	} else {
		for(int i = 0; i < databaseInfoSet.size(); i++) {
			if(getDatabaseInfo(i).getName().equals(s)) {
				removeDatabase(i);
				return;
			}
		}
	}
} // end-method

// --------------------------------------------------------------------------

/**
 * 
 * @param dbNum int
 */

private void removeDatabaseInfo(int dbNum) {
	databaseInfoSet.removeElementAt(dbNum);
} // end-method

// --------------------------------------------------------------------------

/**
 * 
 * @param newValue java.util.Vector
 */

private void setDatabaseListGroup(java.util.Vector newValue) {
	this.databaseInfoSet = newValue;
} // end-method

// --------------------------------------------------------------------------

public void writeToFile(String filename) throws IOException {
	File file=new File(filename);
	if (!file.exists()) {
		file.mkdirs();
	} else {
		if (!file.isDirectory()) {
			file.delete();
			file.mkdirs();
		}
	}
	
	FileOutputStream fos=new FileOutputStream(filename+seperator+DB_LIST_FILENAME);
	DeflaterOutputStream dos=new DeflaterOutputStream(fos);
	ObjectOutputStream oos=new ObjectOutputStream(dos);
	
	// First, write the database info entry.
	oos.writeObject(getDatabaseInfoSet());
	oos.close();
	dos.finish();
	fos.close();

	// If this was originally read in from a directory anyway, no need to write anything out.
	if (fromDirectory) return;
	
	// Next, write all of the databases.
	for(int i=0;i<databaseCount();i++) {
		fos=new FileOutputStream(filename+seperator+getDatabaseInfo(i).getUniqueDBID());
		dos=new DeflaterOutputStream(fos);
		oos=new ObjectOutputStream(dos);

		// Write the object
		oos.writeObject(getDatabase(i));
		
		// Having finished this, close everything down.
		oos.close();
		dos.finish();
		fos.close();

	}
} // end-method

// ==========================================================================

} // end-class

