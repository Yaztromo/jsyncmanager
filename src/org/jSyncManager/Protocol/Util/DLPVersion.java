// --------------------------------------------------------------------------
// The jSyncManager Project -- Source File.
// Copyright (c) 1998 - 2002 Brad BARCLAY <bbarclay@acm.org>
// --------------------------------------------------------------------------
// OSI Certified Open Source Software
// This file is licensed under the GNU General Public License, version 2.
// http://www.opensource.org/licenses/gpl-license.php
// --------------------------------------------------------------------------
// $Id$
// --------------------------------------------------------------------------

package jSyncManager.Protocol.Util;

import java.io.Serializable;

/** DLPVersion class.
  * This class holds version information.
  * @author Brad BARCLAY &lt;bbarclay@acm.org&gt;
  * @author Lost modified by: $Author$ on $Date$.
  * @version $Revision$
  */

public class DLPVersion implements Serializable {
	private int majorVersion=1;
	private int minorVersion=0;

/**
 * This method was created in VisualAge.
 */
DLPVersion() {
}

public DLPVersion(int i, int j) {
	majorVersion = i;
	minorVersion = j;
}

public int getMajorVersion() {
	return majorVersion;
}

public int getMinorVersion() {
	return minorVersion;
}

/**
 * Insert the method's description here.
 * Creation date: (08/04/00 8:08:58 PM)
 * @return float
 */
public float getVersion() {
	return (float)majorVersion+((float)minorVersion/10.0f);
}

public void setMajorVersion(int i) {
	majorVersion = i;
}

public void setMinorVersion(int i) {
	minorVersion = i;
}

public String toString() {
	return new String("Major Version: " + majorVersion + "\nMinor Version: " + minorVersion + "\n");
}

public byte[] versionAsBytes() {
   byte[] ret=new byte[4];
   ret[0] = (byte)(getMajorVersion() / 256);
   ret[1] = (byte)(getMajorVersion() % 256);
   ret[2] = (byte)(getMinorVersion() / 256);
   ret[3] = (byte)(getMinorVersion() % 256);
   return ret;
} // end-method
} // end-class
