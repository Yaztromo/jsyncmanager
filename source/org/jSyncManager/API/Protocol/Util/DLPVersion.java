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
// $Id: DLPVersion.java,v 1.3 2003/01/17 10:12:08 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util;

import java.io.Serializable;

// ==========================================================================

/** DLPVersion class.
  * This class holds version information.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2003/01/17 10:12:08 $.
  * @version $Revision: 1.3 $
  */

public class DLPVersion implements Serializable {
	private int majorVersion=1;
	private int minorVersion=0;


// ==========================================================================

/**
  * 
  */
DLPVersion() {
   super();
} // end-constructor

// --------------------------------------------------------------------------

public DLPVersion(int i, int j) {
	majorVersion = i;
	minorVersion = j;
} // end-constructor

// ==========================================================================

public int getMajorVersion() {
	return majorVersion;
} // end-method

// --------------------------------------------------------------------------

public int getMinorVersion() {
	return minorVersion;
} // end-method

// --------------------------------------------------------------------------

/**
 * Insert the method's description here.
 * Creation date: (08/04/00 8:08:58 PM)
 * @return float
 */
public float getVersion() {
	return (float)majorVersion+((float)minorVersion/10.0f);
} // end-method

// --------------------------------------------------------------------------

public void setMajorVersion(int i) {
	majorVersion = i;
} // end-method

// --------------------------------------------------------------------------

public void setMinorVersion(int i) {
	minorVersion = i;
} // end-method

// --------------------------------------------------------------------------

public String toString() {
	return new String("Major Version: " + majorVersion + "\nMinor Version: " + minorVersion + "\n");
} // end-method

// --------------------------------------------------------------------------

public byte[] versionAsBytes() {
   byte[] ret=new byte[4];
   ret[0] = (byte)(getMajorVersion() / 256);
   ret[1] = (byte)(getMajorVersion() % 256);
   ret[2] = (byte)(getMinorVersion() / 256);
   ret[3] = (byte)(getMinorVersion() % 256);
   return ret;
} // end-method

// ==========================================================================

} // end-class
