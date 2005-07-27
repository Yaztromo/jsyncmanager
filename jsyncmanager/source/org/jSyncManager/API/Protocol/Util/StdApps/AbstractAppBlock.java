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
// $Id: AbstractAppBlock.java,v 1.5 2004/11/09 19:03:13 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util.StdApps;

import org.jSyncManager.API.Protocol.Util.*;

// ==========================================================================

/** This interface provides the common method signatures for App Block classes.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2004/11/09 19:03:13 $.
  * @version $Revision: 1.5 $
  */
public abstract class AbstractAppBlock extends DLPBlock {
   /** An array to hold category information.                              */
   protected CategoryInfo categories[] = new CategoryInfo[16];

   /** The last unique ID in use.                                          */
   protected byte lastUniqueID = (byte)0;

   /** The number of categories in this database.                          */
   protected int numCategories = 0;

   /** The sort order for this database.                                   */
   protected byte sortOrder = 0;

// ==========================================================================

public AbstractAppBlock() {
   super();
} // end-constructor

// --------------------------------------------------------------------------

public AbstractAppBlock(DLPBlock block) throws ParseException {
   this.data=block.getData();
   this.blockSize=block.getBlockSize();
   parseFields();
} // end-constructor

// ==========================================================================

/** Find a category info object, given the category ID.
 * @param categoryName the name of the category to search for.
 * @return the index of the category info block, or -1 if not found.
 */
public int findCategoryInfoByName(String categoryName) {
   for(int j = 0; j < 16; j++) {
      if(categories[j].getCategoryName().equals(categoryName)) return j;
   }
   return -1;
} // end-method

// --------------------------------------------------------------------------

/** Find a category info object, given the category ID.
 * @param i int category ID.
 * @return the matching CategoryInfo object, or null if no matching category object is found.
 */
public CategoryInfo findCategoryInfoObject(int i) {
   for(int j = 0; j < 16; j++) {
      if(categories[j].getCategoryID() == i) {
         return getCategoryInfo(j);
      }
   }
   return null;
} // end-method

// --------------------------------------------------------------------------

/** Find the category info block, given the category ID.
 * @param i int category ID.
 * @return the index of the category info block.
 */
public int findCategoryInfo(int i) {
   for(int j = 0; j < 16; j++) {
      if(categories[j].getCategoryID() == i) {
         return j;
      }
   }
   return -1;
} // end-method

// --------------------------------------------------------------------------

/** Get the category info block given the category index.
  * @param i int index to the desired category info.
  * @return the CategoryInfo object containing the requested category information.
  */
public CategoryInfo getCategoryInfo(int i) {
   try {
      return categories[i];
   } catch(Throwable ex) {
      return null;
   }
} // end-method

// --------------------------------------------------------------------------

/** Return the last unique ID.
  * @return the last unique ID.
  */
public byte getLastUniqueID() {
   return lastUniqueID;
} // end-method

// --------------------------------------------------------------------------

/** Return the number of categories.
  * @return the number of categories.
  */
public int getNumCategories() {
   return numCategories;
} // end-method

// --------------------------------------------------------------------------

/** Set the category info block, given the index.
  * @param categoryinfo the CategoryInfo object to set.
  * @param i Index in which to insert of the category info.
  */
public void setCategoryInfo(CategoryInfo categoryinfo, int i) {
   categories[i] = categoryinfo;
} // end-method

// --------------------------------------------------------------------------

/** Set the number of categories.
  * @param newValue the number of categories.
  */
private void setNumCategories(int newValue) {
   this.numCategories = newValue;
} // end-method

// --------------------------------------------------------------------------

/** Get the sort order for the data records.
  * @return the sort order used by this database.
  */
public byte getSortOrder() {
   return sortOrder;
} // end-method

// --------------------------------------------------------------------------

/** Set the sort order of this application block.
  * @param order byte representation of the sort order.
  */
public void setSortOrder(byte order) {
   sortOrder = order;
} // end-method

// --------------------------------------------------------------------------

/** Set the last unique ID value.
  * @param newValue the last unique ID value.
  */
public void setLastUniqueID(byte newValue) {
   this.lastUniqueID = newValue;
} // end-method

// --------------------------------------------------------------------------

/** Return an array of the category info blocks.
  * @return an array of the category info blocks.
  */
public CategoryInfo[] getCategories() {
   return categories;
} // end-method

// --------------------------------------------------------------------------

/** Adds a category to this application block.
  * @param newCategory the new category to be added.
  * @throws ArrayIndexOutOfBoundsException thrown if the maximum number of categories has been reached.
  */
public void addCategory(CategoryInfo newCategory) {
	setCategoryInfo(newCategory, getNumCategories());
	numCategories++;
} // end-method

// ==========================================================================

} // end-class
