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
// $Id: DLPVersion.java,v 3.3 2004/08/03 02:35:10 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util;

import java.io.Serializable;
import org.jSyncManager.API.Tools.UnsignedByte;

// ==========================================================================

/** A class for handling DLP's Version information block format.
  * This class holds version information, and can convert to and from 
  * DLP version information and Java primitive types.
  * The Palm uses a four byte format for storing version information in a
  * [major version].[minor version] format.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2004/08/03 02:35:10 $.
  * @version $Revision: 3.3 $
  */
public class DLPVersion implements Serializable {
   /** The major version.                             */
	private int majorVersion=1;

   /** The minor version.                             */
	private int minorVersion=0;

   private static final long serialVersionUID = 4304252496671178088L;

// ==========================================================================

/** Construct a new DLPVersion object as version "1.0".
  */
DLPVersion() {
   super();
} // end-constructor

// --------------------------------------------------------------------------

/** Construct a new DLPVersion object using the specified version information.
  * @param major the major version number.
  * @param minor the minor version number.
  */
public DLPVersion(int major, int minor) {
	majorVersion = major;
	minorVersion = minor;
} // end-constructor

// --------------------------------------------------------------------------

/** Construct a new DLPVersion object using the specified version information.
  * @param packedData an int representing the version.
  */
public DLPVersion(int packedData) {
   majorVersion = (packedData & 0xFFFF0000) >> 16;
   minorVersion =  packedData & 0x0000FFFF;
} // end-constructor

// ==========================================================================

/** Retreives the major version number.
  * @return the major version number.
  */
public int getMajorVersion() {
	return majorVersion;
} // end-method

// --------------------------------------------------------------------------

/** Retreives the minor version number.
  * @return the minor version number.
  */
public int getMinorVersion() {
	return minorVersion;
} // end-method

// --------------------------------------------------------------------------

/** Get the version number as a float.
  * @return the version number as a float.
  */
public float getVersion() {
	return (float)majorVersion+((float)minorVersion/10.0f);
} // end-method

// --------------------------------------------------------------------------

/** Set the major version number.
  * @param major the major version number.
  */
public void setMajorVersion(int major) {
	majorVersion = major;
} // end-method

// --------------------------------------------------------------------------

/** Set the minor version number.
  * @param minor the major version number.
  */
public void setMinorVersion(int minor) {
	minorVersion = minor;
} // end-method

// --------------------------------------------------------------------------

/** Convert this version information to human-readable text.
  * @return a human-readable String representing this object.
  */
public String toString() {
	return new String("Major Version: " + majorVersion + "\nMinor Version: " + minorVersion + "\n");
} // end-method

// --------------------------------------------------------------------------

/** Convert this version object to a series of DLP version bytes.
  * @return the byte representation of this object.
  */
public byte[] versionAsBytes() {
   byte[] ret=new byte[4];
   UnsignedByte.copyCharToByteArray((char)getMajorVersion(), ret, 0);
   UnsignedByte.copyCharToByteArray((char)getMinorVersion(), ret, 2);
   return ret;
} // end-method

// ==========================================================================

} // end-class

