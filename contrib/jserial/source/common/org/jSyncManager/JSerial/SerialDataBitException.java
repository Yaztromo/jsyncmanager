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
// $Id: SerialDataBitException.java,v 1.1 2003/10/31 05:03:53 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.JSerial;

// ==========================================================================

/** The SerialDataBitException class.
  * This class represents an exception that will occur if a problem is encountered
  * setting the number of data bits to use for a given serial port.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2003/10/31 05:03:53 $.
  * @version $Revision: 1.1 $
  */
public class SerialDataBitException extends Exception {

// ==========================================================================

   /** The following constructor is a messageless exception.
     */
   public SerialDataBitException() { super(); }

// --------------------------------------------------------------------------

   /** The following constructor builds an exception with a given message.
     * @param s the message to include with this exception.
     */
   public SerialDataBitException(String s) { super(s); }

// ==========================================================================

} // end-class

