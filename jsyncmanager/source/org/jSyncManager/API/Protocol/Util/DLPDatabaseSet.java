// --------------------------------------------------------------------------
// The jSyncManager Project -- Source File.
// Copyright (c) 1998 - 2004 Brad BARCLAY <bbarclay@jsyncmanager.org>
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
// $Id: DLPDatabaseSet.java,v 3.0001 2003/10/29 19:39:16 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util;

import java.io.*;
import java.util.*;
import java.util.zip.*;


// ==========================================================================

/** A class for the storage and halndling of multiple DLPDatabase objects.
  * This class holds several databases, and allows for their manipulation,
  * including serialization and deserialization as a set.
  * This class does not represent any structure on the handheld.  It is a utility
  * class designed to make it easier to store and query databases.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2003/10/29 19:39:16 $.
  * @version $Revision: 3.0001 $
  */

public class DLPDatabaseSet {
   /** A vector to store the databases in this set.                     */
	private Vector databases;

   /** A vector to store the set of database information objects.       */
	private java.util.Vector databaseInfoSet = new Vector();

   /** A flag denoting wether or not this set has been modified.
     * Set to <b>true</b> if it has been modified, <b>false</b> otherwise.
     */
	private boolean modifiedFlag=false;

   /** The filename for storing the Database information objects.       */
	private final static String DB_LIST_FILENAME = "DBLISTOBJ";

   /** A flag to denote wether or not this set was created from a directory.
     */
	private boolean fromDirectory=false;

   /** The name of this sets directory.                                 */
	private String filename;

// ==========================================================================


/** Create a new empty database set object.
  */
public DLPDatabaseSet() {
	databases = new Vector();
} // end-constructor

// --------------------------------------------------------------------------

/** Create a new database set object based on the provided serialization directory.
  * @param filename the directory contanining the serialized database information.
  * @exception Exception thrown if any exceptions are encountered.
  */
public DLPDatabaseSet(String filename) throws Exception {
	this.filename=filename;
	FileInputStream fis=new FileInputStream(filename+File.separator+DB_LIST_FILENAME);
	InflaterInputStream iis=new InflaterInputStream(fis);
	ObjectInputStream ois=new ObjectInputStream(iis);
	setDatabaseListGroup((Vector)ois.readObject());
	fromDirectory=true;

	ois.close();
	iis.close();
	fis.close();
} // end-constructor

// ==========================================================================

/** Add the specified database to the set.
  * @param db the database to be added to the set.
  */
public void addDatabase(DLPDatabase db) {
	modifiedFlag=true;
	addDatabaseInfo(db.getDatabaseInfo());

	if(!fromDirectory) {
		databases.addElement(db);
	} else {
		try {
			// Write this file directly to the directory.
			FileOutputStream fos=new FileOutputStream(filename+File.separator+db.getUniqueDBID());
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

/** Add a database info object to the set.
  * @param dbInfo the database info object to be added to the set.
  */
private void addDatabaseInfo(DLPDatabaseInfo dbInfo) {
	databaseInfoSet.addElement(dbInfo);
} // end-method

// --------------------------------------------------------------------------

/** Return the number of databases in this set.
  * @return the number of databases in this set.
  */
public int databaseCount() {
	return getDatabaseInfoSet().size();
} // end-method

// --------------------------------------------------------------------------

/** Retreives the specified database.
  * If the database hasn't been loaded yet, it will be loaded and deserialized first.
  * @param i the database index to be retreived.
  * @return the DLPDatabase object from the requested index.
  */
public DLPDatabase getDatabase(int i) {
	if (!fromDirectory) {
		return (DLPDatabase)databases.elementAt(i%databaseCount());
	} else {
		try {
			FileInputStream fis=new FileInputStream(filename+File.separator+getDatabaseInfo(i).getUniqueDBID());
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

/** Gets the database specified by name.
  * If this database isn't currently present in memory, it will first be loaded
  * from storage.
  * @param s the name of the database to retreive.
  * @return the DLPDatabase object requested.
  */
public DLPDatabase getDatabase(String s) {
	for(int i = 0; i < databases.size(); i++) {
		if(getDatabase(i).getDatabaseInfo().getName().equals(s)) return getDatabase(i);
	}
	return null;
} // end-method

// --------------------------------------------------------------------------

/** Gets the database info object from the specified index.
  * @param dbNum the index of the db info object to retrieve.
  * @return the database info object from the specified index.
  */
public DLPDatabaseInfo getDatabaseInfo(int dbNum) {
	return (DLPDatabaseInfo)databaseInfoSet.elementAt(dbNum);
} // end-method

// --------------------------------------------------------------------------

/** Gets the database info object for the database with the specified name.
  * @param s the name of the database to retrieve the info object for.
  * @return the database info object from the specified database.
  */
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

/** Retreive a handle to the database info object vector.
  * @return a handle to the database info object vector.
  */

private java.util.Vector getDatabaseInfoSet() {
	return databaseInfoSet;
} // end-method

// --------------------------------------------------------------------------

/** Checks to see if this set contains the specified database.
  * @param s the name of the database to check for.
  * @return <b>true</b> if the database is in this set, <b>false</b> otherwise.
  */
public boolean hasDatabase(String s) {
	for(int i=0;i<databaseCount();i++) {
		if (getDatabaseInfo(i).getName().equals(s)) return true;
	}
	return false;
} // end-method

// --------------------------------------------------------------------------

/** Tests to see if this set has been modified.
  * @return <b>true</b> if this set has been modified, <b>false</b> otherwise.
  */
public boolean isModified() {
	return modifiedFlag;
} // end-method

// --------------------------------------------------------------------------

/** Removes the database at the specified index from this set.
  * @param i the index of the database to remove.
  */
public void removeDatabase(int i) {
	modifiedFlag=true;
	DLPDatabaseInfo temp=getDatabaseInfo(i);
	removeDatabaseInfo(i);

	if(!fromDirectory) {
		databases.removeElementAt(i);
	} else {
		// Delete the file
		File file=new File(filename+File.separator+temp.getUniqueDBID());
		file.delete();
	}
} // end-method

// --------------------------------------------------------------------------

/** Removes the database with the specified name from this set.
  * @param s the name of the database to remove.
  */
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

/** Remove the specified database info, by index.
  * @param dbNum the index of the database info object to be removed.
  */
private void removeDatabaseInfo(int dbNum) {
	databaseInfoSet.removeElementAt(dbNum);
} // end-method

// --------------------------------------------------------------------------

/** Sets the database list group to the specified vector.
  * @param newValue the new database list group vector to use.
  */
private void setDatabaseListGroup(java.util.Vector newValue) {
	this.databaseInfoSet = newValue;
} // end-method

// --------------------------------------------------------------------------

/** Write this database set to the specified directory.
  * If the specified directory doesn't exist, this method will attempt to create it first.
  * @param directory the fully qualified path of the directory to write tha databes set to.
  * @exception IOException if any exceptions occur during write.
  */
public void writeToFile(String directory) throws IOException {
	File file=new File(directory);
	if (!file.exists()) {
		file.mkdirs();
	} else {
		if (!file.isDirectory()) {
			file.delete();
			file.mkdirs();
		}
	}
	
	FileOutputStream fos=new FileOutputStream(directory+File.separator+DB_LIST_FILENAME);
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
		fos=new FileOutputStream(directory+File.separator+getDatabaseInfo(i).getUniqueDBID());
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

