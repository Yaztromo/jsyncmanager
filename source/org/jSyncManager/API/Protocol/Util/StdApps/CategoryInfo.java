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
// $Id: CategoryInfo.java,v 1.9 2003/04/13 22:48:09 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util.StdApps;

// ==========================================================================

/**
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2003/04/13 22:48:09 $.
  * @version $Revision: 1.9 $
  */

public class CategoryInfo {
	private String categoryName;
	private byte categoryID;
	private boolean modifiedFlag;
	public static final byte MAX_CATEGORIES = 16;
	public static final byte MAX_NAME_LENGTH = 16;

// ==========================================================================

public CategoryInfo() {
	modifiedFlag = false;
	categoryName = "";
	categoryID = 0;
} // end-constructor

// ==========================================================================

public byte getCategoryID() {
	return categoryID;
} // end-method

// --------------------------------------------------------------------------

public String getCategoryName() {
	return categoryName;
} // end-method

// --------------------------------------------------------------------------

public boolean getModifiedFlag() {
	return modifiedFlag;
} // end-method

// --------------------------------------------------------------------------

public void setCategoryID(byte byte0) {
	categoryID = byte0;
} // end-method

// --------------------------------------------------------------------------

public void setCategoryName(String s) {
	categoryName = s;
} // end-method

// --------------------------------------------------------------------------

void setModifiedFlag(boolean flag) {
	modifiedFlag = flag;
} // end-method

// ==========================================================================

} // end-class

