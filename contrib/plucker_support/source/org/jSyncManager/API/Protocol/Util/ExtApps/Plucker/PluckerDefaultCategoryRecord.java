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
// $Id: PluckerDefaultCategoryRecord.java,v 1.4 2005/01/02 10:08:37 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util.ExtApps.Plucker;

import org.jSyncManager.API.Protocol.Util.DLPRecord;
import org.jSyncManager.API.Protocol.Util.ParseException;
import org.jSyncManager.API.Tools.StringManipulator;

import java.util.*;

// ==========================================================================

/** 
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2005/01/02 10:08:37 $.
  * @version $Revision: 1.4 $
  */

public class PluckerDefaultCategoryRecord extends PluckerAbstractDataRecord {
   /** A handle to the vector containing the default category names. */
   private Vector defaultCategories = new Vector();

// ==========================================================================

/** PluckerDefaultCategoryRecord default constructor.
 */
public PluckerDefaultCategoryRecord() {
   super();
} // end-constructor

// --------------------------------------------------------------------------

/** Construct a new PluckerDefaultCategoryRecord object with the specified Index Record.
  * @param indexRec the Index Record associated with this record.
  */
public PluckerDefaultCategoryRecord(PluckerIndexRecord indexRec) {
   super(indexRec);
} // end-constructor

// --------------------------------------------------------------------------

/** Construct a new Metadata Record object from the contents of the specified DLPBlock object.
  * @param record a DLPBlock object as read from a Plucker database.
  * @param indexRec the Index Record associated with this record.
  */
public PluckerDefaultCategoryRecord(DLPRecord record, PluckerIndexRecord indexRec) throws ParseException {
   super(record, indexRec);
} // end-constructor

// ==========================================================================

/** Causes the sub-class to generate its data.
  * This record type doesn't provide a data portion, 
  * but instead puts everything into the header block.
  * @return the data block for the subclass's data.
  */
protected byte[] generateDataBlock() {
   return null;
} // end-method

// --------------------------------------------------------------------------

/** Causes the sub-class to generate its header.
  * @return the header block for the subclass.
  */
protected synchronized byte[] generateHeaderBlock() {
   // Calculate the size of the return array
   int size = 0;  
   for(int i=0;i<defaultCategories.size();i++) size+=((String)defaultCategories.elementAt(i)).length()+1;
   
   if (size%2==1) size++;  // End on an even offset.
   byte[] ret = new byte[size];
   int k = 0;

   for(int i=0;i<defaultCategories.size();i++) {
      byte[] temp = ((String)defaultCategories.elementAt(i)).getBytes();
      System.arraycopy(temp, 0, ret, k, temp.length);
      k+=temp.length;
      ret[k++] = 0;  // Null termination
   } // end-for

   // Ensure the data array ends on an even boundry.
   if (size%2==1) ret[k] = 0;

   return ret;
} // end-method

// --------------------------------------------------------------------------

/** Parse the data fields.
  * @throws ParseException if the data cannot be parsed correctly.
  */
protected void parseFields() throws ParseException {
   // Parse the header first
   int decompressedDataSize = parseHeaderFields();

   // Start parsing this object.
   defaultCategories.removeAllElements();
   int k = PluckerAbstractDataRecord.PACKET_HEADER_SIZE;
   
   while(k<data.length) {
      int size = StringManipulator.getCharArrayLength(data, k);
      byte[] temp = new byte[size];
      System.arraycopy(data, k, temp, 0, size);
      k+=size+1;  // Skip the terminating null
      
      String s = new String(temp);
      defaultCategories.addElement(s);
   } // end-method

   // Done!
} // end-method

// --------------------------------------------------------------------------

/** Return a human-readable String representation of this memo record object.
  * @return a String representation of this memo record object.
  */
public String toString() {
   StringBuffer sb = new StringBuffer();
   sb.append("Default Categories:\n");
   for(int i=0;i<defaultCategories.size();i++) sb.append("  ").append((String)defaultCategories.elementAt(i)).append('\n');
   return sb.toString();
} // end-method

// --------------------------------------------------------------------------

/** Retrieves an array of String containing all the default categories.
  * @return an array of String containing all the default categories.
  */
public String[] getDefaultCatagories() {
   String[] ret = new String[defaultCategories.size()];
   
   for(int i=0;i<defaultCategories.size();i++) ret[i]=(String)defaultCategories.elementAt(i);
   
   return ret;
} // end-method

// --------------------------------------------------------------------------

/** Retrieves the number of default categories.
  * @return the number of default categories.
  */
public int getNumDefaultCategories() {
   return defaultCategories.size();
} // end-method

// --------------------------------------------------------------------------

/** Retrieves the category at the specified index.
  * @param i the index of the category to retrieve.
  * @return the category at the specified index, or null if no such index exists.
  */
public String getDefaultCategoryByIndex(int i) {
   if (i<0 || i>defaultCategories.size()) return null;
   else return (String)defaultCategories.elementAt(i);
} // end-method

// --------------------------------------------------------------------------

/** Adds a new default category.
  * @param cat the new default category to add.
  */
public void addDefaultCategory(String cat) {
   defaultCategories.addElement(cat);
} // end-method

// --------------------------------------------------------------------------

/** Sets all of the default categories from the specified array of String.
  * @param categories the names of the default categories to use.
  */
public void setDefaultCategories(String[] categories) {
   defaultCategories.clear();
   for (int i=0;i<categories.length;i++) {
      if (categories[i]!=null) addDefaultCategory(categories[i]);
   } // end-for
} // end-method

// --------------------------------------------------------------------------

/** Removes the default category at the specified index.
  * @param i the index of the default category to be removed.
  */
public void removeDefaultCategoryAtIndex(int i) {
   defaultCategories.removeElementAt(i);
} // end-method

// --------------------------------------------------------------------------

/** Remove the named default category.
  * @param s the named category to be removed.
  */
public void removeDefaultCategoryByName(String s) {
   for(int i=0;i<defaultCategories.size();i++) {
      if (((String)defaultCategories.elementAt(i)).equals(s)) {
         defaultCategories.removeElementAt(i);
         break;
      } // end-method
   } // end-for
} // end-method

// --------------------------------------------------------------------------

/** Retrieves the record type identifier for this record.
  * @param compressed set to <B>true</B> if this record is compressed, <B>false</B> otherwise.
  * @return the record ID for this record.
  */
protected byte getRecordType(boolean compressed) {
   return PluckerAbstractDataRecord.DATATYPE_CATEGORY;
} // end-if

// ==========================================================================

} // end-class
