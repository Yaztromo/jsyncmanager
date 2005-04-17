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
// $Id: LogStreamInterface.java,v 3.2 2004/07/14 04:31:15 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Tools;

// ==========================================================================

/** The Log Stream Interface.
  * This interface must be implemented by classes that wish to use the LogStream class.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2004/07/14 04:31:15 $.
  * @version $Revision: 3.2 $
  */

public interface LogStreamInterface {

// ==========================================================================

   /** This method is called when the log stream has a line of text to be posted to the log.
     * @param in the line to be logged.
     */

   void postToLog(String in);

// ==========================================================================

} // end-interface

