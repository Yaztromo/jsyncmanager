// --------------------------------------------------------------------------
// The jSyncManager Project -- Source File.
// Copyright (c) 1998 - 2002 Brad BARCLAY <bbarclay@jsyncmanager.org>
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
// $Id: CategoryInfo.java,v 1.7 2003/01/04 16:16:47 dingodave Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util.StdApps;

/**
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: dingodave $ on $Date: 2003/01/04 16:16:47 $.
  * @version $Revision: 1.7 $
  */

public class CategoryInfo {
	private String categoryName;
	private byte categoryID;
	private boolean modifiedFlag;
	public static final byte MAX_CATEGORIES = 16;
	public static final byte MAX_NAME_LENGTH = 16;
public CategoryInfo() {
	modifiedFlag = false;
	categoryName = "";
	categoryID = 0;
}
public byte getCategoryID() {
	return categoryID;
}
public String getCategoryName() {
	return categoryName;
}
public boolean getModifiedFlag() {
	return modifiedFlag;
}
public void setCategoryID(byte byte0) {
	categoryID = byte0;
}
public void setCategoryName(String s) {
	categoryName = s;
}
void setModifiedFlag(boolean flag) {
	modifiedFlag = flag;
}

}
