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
// $Id: VersionInfo.java,v 3.1 2004/10/08 05:24:30 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Threads;

import org.w3c.dom.Element;

// ==========================================================================

/** A class to hold the version information for a given release of the jSyncManager.
  * This class holds version information for a jSyncManager release.
  * Note that the information in this class neds to be manually updated for each release.
  * If you do a build from CVS sources, this class will show the revision number of the last
  * official jSyncManager file release.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2004/10/08 05:24:30 $.
  * @version 1.0
  */

public class VersionInfo {

   /** The alpha release identification string. */
   public static final String ALPHA_RELEASE = "alpha";

   /** The beta release identification string.  */
   public static final String BETA_RELEASE = "beta";

   /** The gamma release identification string. */
   public static final String GAMMA_RELEASE = "gamma";

   /** The final release identification string. */
   public static final String FINAL_RELEASE = "final";

   private static final int MAJOR_VERSION = 3;
   private static final int MINOR_VERSION = 2;
   private static final String RELEASE_TYPE = ALPHA_RELEASE;
   private static final int SUBMINOR = 2;

   /** A field to store the major release version.       */
   private int majorVersion = MAJOR_VERSION;
   
   /** A field to store the minor release version.       */
   private int minorVersion = MINOR_VERSION;
   
   /** A field to store the release type.                */
   private String releaseType = RELEASE_TYPE;
   
   /** A field to store the releases subminor version.   */
   private int subMinor = SUBMINOR;

   /** A static field to store the version info for the running release.   */
   private static VersionInfo currentVersion = new VersionInfo();

// ==========================================================================

/** The internal constructor for creating the current version info object.
  */
private VersionInfo() {
   // noop
} // end-method

// --------------------------------------------------------------------------

/** Creates a new version information object based on the supplied DOM element.
  */
public VersionInfo(Element domElement) throws NumberFormatException {
   majorVersion = Integer.parseInt(domElement.getAttribute("major"));
   minorVersion = Integer.parseInt(domElement.getAttribute("minor"));
   releaseType = domElement.getAttribute("type");
   subMinor = Integer.parseInt(domElement.getAttribute("subminor"));
} // end-constructor

// ==========================================================================

/** Retrieves the major revision for this release.
  * @return the major revision for this release.
  */
public final int getMajorVersion() {
   return MAJOR_VERSION;
} // end-method

// --------------------------------------------------------------------------

/** Retrieves the minor revision for this release.
  * @return the minor revision for this release.
  */
public final int getMinorVersion() {
   return MINOR_VERSION;
} // end-method

// --------------------------------------------------------------------------

/** Retrieves the release status for this release.
  * @return the release status for this release.
  */
public final String getReleaseType() {
   return RELEASE_TYPE;
} // end-method

// --------------------------------------------------------------------------

/** Retrieves the subversion for this release.
  * @return the subversion for this release.
  */
public final int getSubMinor() {
   return SUBMINOR;
} // end-method

// --------------------------------------------------------------------------

/** Converts this version information to a String.
  * @return this version information to a String.
  */
public final String toString() {
   StringBuffer sb = new StringBuffer(16);
   sb.append('v').append(getMajorVersion()).append('.').append(getMinorVersion()).append(' ');
   sb.append(getReleaseType()).append(' ').append(getSubMinor());
   
   return sb.toString();
} // end-method

// --------------------------------------------------------------------------

/** Retrieves the VersionInfo object for the currently running version.
  * @return the VersionInfo object for the currently running version.
  */
public static final VersionInfo getCurrentVersion() {
   return currentVersion;
} // end-method

// ==========================================================================

} // end-class
