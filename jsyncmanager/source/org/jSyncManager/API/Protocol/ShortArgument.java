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
// $Id: ShortArgument.java,v 3.2 2004/08/10 23:27:10 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol;

import java.io.Serializable;
import org.jSyncManager.API.Tools.UnsignedByte;

// ==========================================================================

/** The short argument abstract class.
  * This argument type is used as a parent to all "short" arguments.  Short arguments
  * all contain an argument ID, and can have multiple representations.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2004/08/20 08:11:47 $.
  * @version $Revision: 3.4 $
  */
abstract class ShortArgument extends Argument implements Serializable {
   /** A field to hold this arguments ID number.            */
   byte argumentID;

   /** The data contained by this argument.                 */
   byte data[];

// ==========================================================================

   /** Create a new short argument.
     * This class cannot be constructed directly, as it is marked as abstract.
     * Instead, this is provided so subclasses can call super() in their constructors.
     */
   ShortArgument() {
      super();
   } // end-constructor

// --------------------------------------------------------------------------

   /** Constructs a new argument from the specified data.
     * As this class is abstract, direct calls to this constructor will fail.
     */
   ShortArgument(byte inData[]) {
      super();
      if(inData.length == 0) return;
      argumentID = inData[0];
   } // end-constructor

// --------------------------------------------------------------------------

   /** Convert this object to a human-readable String.
     * @return this object to a human-readable String.
     */
   public String toString() {
      StringBuffer sb = new StringBuffer();
      sb.append("Argument ID:              "+argumentID+"\n");
      sb.append("Data:\n");
      sb.append(UnsignedByte.toString(data));
      sb.append("\n");
      return sb.toString();
   } // end-method

// ==========================================================================

} // end-class
