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
// $Id$
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util;

import org.jSyncManager.API.Tools.UnsignedByte;

// ==========================================================================

/** A class to contain the information on an expansion card.
  * Expansion card information is available through a set of strings.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2004/07/14 04:31:14 $.
  * @version $Revision: 3.2 $
  */
public class DLPExpansionCardInfo {

   /** A constant flag denoting that this card supports reading and writing sectors of data. */
   public static final int HAS_STORAGE = 1;
   
   /** A constant flag denoting that this card is read-only.                                 */
   public static final int READ_ONLY = 2;
   
   /** A constant flag denoting that this card supports a dumb serial interface.             */
   public static final int SUPPORTS_DUMB_SERIAL = 4;
      
   /** A set of flags denoting the cards capabilities.   */
   private int capabilityFlags = 0;
   
   /** The strings contained in this card info object.   */
   private String[] infoStrings;
   
// ==========================================================================

/** Constructs a new DLPExpansionCardInfo object from the given data packet.
  * @param pkt a data packet containing card information.
  */
public DLPExpansionCardInfo(byte[] pkt) {
   int i = 0;
   capabilityFlags = UnsignedByte.unsignedBytes2Int(pkt[i++], pkt[i++], pkt[i++], pkt[i++]);
   int size = UnsignedByte.unsignedBytes2Char(pkt[i++], pkt[i++]);
   
   infoStrings = new String[size];
   for(int k=0;k<size;k++) {
      int j=0;
      byte[] temp = new byte[256];
      while (pkt[i]!=0) {
         temp[j++] = pkt[i++];
      } // end-while
      i++;
      infoStrings[k]=new String(temp);
   } // end-method
} // end-constructor

// ==========================================================================

/** Retrieves the capability flags bitmap.
  * @return the capability flags bitmap.
  */
public int getCapabilityFlags() {
   return capabilityFlags;
} // end-method

// --------------------------------------------------------------------------

/** Retrieves the number of info strings contained in this object.
  * @return the number of info strings contained in this object.
  */
public int getStringCount() {
   return infoStrings.length;
} // end-method

// --------------------------------------------------------------------------

/** Retrieves the string at the given index.
  * @param index the index of the string to retrieve.
  * @return the string at the selected index.
  */
public String getString(int index) {
   if (index>getStringCount()) return null;
   else return infoStrings[index];
} // end-method

// ==========================================================================

} // end-class
