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
// $Id: StringManipulator.java,v 1.4 2003/04/13 22:48:09 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Tools;

// ==========================================================================

/**
  * A class to provide string manipulation routines.
  * This class only provides static methods, and thus cannot be initialized.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2003/04/13 22:48:09 $.
  * @version $Revision: 1.4 $
  */

public final class StringManipulator {

// ==========================================================================

/** This class cannot be constructed.
  */
private StringManipulator() {
}

// ==========================================================================

/**
 * This method returns the substring from the first character 
 * to the first null, if one exists.
 * @return the substring of the given string up to the first null.
 * @param s the string to strip.
 */
public static String strip(String s) {
	if(s.indexOf(0)==-1) {
		return s;
	} else {
		return s.substring(0, s.indexOf(0));
	} /* endif */
} // end-method

// ==========================================================================

} // end-class

