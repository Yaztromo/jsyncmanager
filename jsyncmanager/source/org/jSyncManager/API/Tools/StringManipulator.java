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
// $Id: StringManipulator.java,v 1.1 2003/10/29 18:11:09 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Tools;

// ==========================================================================

/**
  * A class to provide string manipulation routines.
  * This class only provides static methods, and thus cannot be initialized.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2003/10/29 18:11:09 $.
  * @version $Revision: 1.1 $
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

// --------------------------------------------------------------------------

/** Returns the length of the char array from the specified point in the specified data array.
  * This method basically counts the number of bytes between the specified start point, and
  * the first null encountered, or the end of the array.
  * @param data the byte array to test.
  * @param i the starting index to scan from.
  * @return the number of bytes between i and the first null.
  */
public static int getCharArrayLength(byte data[], int i) {
   int j;
   for(j = i; data[j] != 0; j++);
   return (j - i) + 1;
} // end-method

// ==========================================================================

} // end-class

