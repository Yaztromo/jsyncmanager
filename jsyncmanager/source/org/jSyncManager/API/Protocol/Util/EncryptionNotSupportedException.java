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
// $Id: EncryptionNotSupportedException.java,v 3.0001 2003/10/29 19:39:16 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util;

// ==========================================================================

/** This class contains the exception thrown when MD5 encryption is not supported
  * on the users platform.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2003/10/29 19:39:16 $.
  * @version $Revision: 3.0001 $
  */

public class EncryptionNotSupportedException extends Exception {

// ==========================================================================

/** Construct a new EncryptionNotSupportedException with no details text.
  */

public EncryptionNotSupportedException() {
   super();
} // end-constructor

// --------------------------------------------------------------------------

/** Construct a new EncryptionNotSupportedException with the specified
  * details text String.
  * @param s the exception details message to attach to this exception.
  */

public EncryptionNotSupportedException(String s) {
   super(s);
} // end-constructor

// ==========================================================================

} // end-class

