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
// $Id: DatabaseNotFoundException.java,v 3.0001 2003/10/29 19:39:14 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Conduit;

// ==========================================================================

/** The DatabaseNotFoundException.
 * This exception is generated when a jConduit tries to access a database which does not exist.
 * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
 * <br>Last modified by: $Author: yaztromo $ on $Date: 2003/10/29 19:39:14 $.
 * @version $Revision: 3.0001 $
 */

public class DatabaseNotFoundException extends Exception {

// ==========================================================================

/** Constructs a new DatabaseNotFoundException object.
  */

public DatabaseNotFoundException() {
} // end-constructor

// --------------------------------------------------------------------------

/** Constructs a new DatabaseNotFoundException object, using the
  * specified message text.
  * @param s a text message to accompiany this exception.
  */
  
public DatabaseNotFoundException(String s) {
	super(s);
} // end-constructor

// ==========================================================================

} // end-class

