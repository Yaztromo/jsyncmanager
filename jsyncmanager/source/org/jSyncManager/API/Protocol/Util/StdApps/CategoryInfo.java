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
// $Id: CategoryInfo.java,v 3.4 2005/07/27 07:46:55 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util.StdApps;

import org.jSyncManager.API.Tools.UnsignedByte;

// ==========================================================================

/** A class to hold Category information for the standard PalmOS databases.
  * This class is also usuable for any other databases that follow the PalmOS 
  * categury information standards.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2005/07/27 07:46:55 $.
  * @version $Revision: 3.4 $
  */

public class CategoryInfo {
   /** A field to store the name of the category.                          */
	private String categoryName="";

   /** The ID number for this category.                                    */
	private byte categoryID=0;

   /** The modified flag for this category.
     * this flag is set by the handheld if the user has changed this category
     * in some manner, typically by changing its name.
     * <P>Set to <b>true</b> if this category has been modified, <b>false</b> otherwise.</P>
     */
	private boolean modifiedFlag=false;

   /** The maximum number of categories allowed in a single database.      */
	public static final byte MAX_CATEGORIES = 16;

   /** The maximum length, in bytes, of a categories name.                 */
	public static final byte MAX_NAME_LENGTH = 16;

// ==========================================================================

/** Construct a new Category Info object using null information.
  */
public CategoryInfo() {
} // end-constructor

// --------------------------------------------------------------------------

/** Construct a new CategoryInfo object using the supplied name and ID.
  * @param name the name of the category.
  * @param id the category ID value.
  */
public CategoryInfo(String name, byte id) {
	categoryName = name;
	categoryID = id;
	modifiedFlag = true;
} // end-constructor

// ==========================================================================

/** Retreives the ID number for this category.
  * @return the ID number for this category.
  */
public byte getCategoryID() {
	return categoryID;
} // end-method

// --------------------------------------------------------------------------

/** Retreives the name of this category.
  * @return the name of this category.
  */
public String getCategoryName() {
	return categoryName;
} // end-method

// --------------------------------------------------------------------------

/** Retreives the modified flag for this category.
  * @return <b>true</b> if this category has been modified, <b>false</b> otherwise.
  */
public boolean getModifiedFlag() {
	return modifiedFlag;
} // end-method

// --------------------------------------------------------------------------

/** Sets the ID number for this category.
  * @param id the ID number for this category.
  */
public void setCategoryID(byte id) {
	categoryID = id;
} // end-method

// --------------------------------------------------------------------------

/** Sets the name of this category.
  * @param name the name of this category.
  */
public void setCategoryName(String name) {
	categoryName = name;
} // end-method

// --------------------------------------------------------------------------

/** Sets the modified flag for this category.
  * @param flag set to <b>true</b> if this category has been modified, <b>false</b> otherwise.
  */
public void setModifiedFlag(boolean flag) {
	modifiedFlag = flag;
} // end-method

// --------------------------------------------------------------------------

/** Converts the information in this CategoryInfo object to a human-readable String.
  * @return this CategoryInfo as a human-readable string.
  */
public String toString() {
   StringBuffer sb = new StringBuffer("      ");
   String catIDStr = UnsignedByte.toString(getCategoryID());
   sb.append(catIDStr).append(':');
   
   // Alignment spaces
   if (catIDStr.length()<3) {
      if (catIDStr.length()<2) sb.append("  ");
      else sb.append(' ');
   } // end-if
   
   sb.append(getCategoryName());
   
   // Alignment spaces
   for(int i=0;i<17-getCategoryName().length();i++) sb.append(' ');
   
   // If this category has been modified, append (M).
   if (getModifiedFlag()) sb.append("(M)");
   
   sb.append('\n');
   
   return sb.toString();
} // end-method

// ==========================================================================

} // end-class
