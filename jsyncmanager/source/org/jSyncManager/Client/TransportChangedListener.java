// --------------------------------------------------------------------------
// The jSyncManager Project -- Source File.
// Copyright (c) 1998 - 2004 Brad BARCLAY <bbarclay@jsyncmanager.org>
// --------------------------------------------------------------------------
// OSI Certified Open Source Software
// --------------------------------------------------------------------------
//
// This program is free software; you can redistribute it and/or modify it 
// under the terms of the GNU General Public License as published by the Free 
// Software Foundation; either version 2 of the License, or (at your option) 
// any later version.
//
// This program is distributed in the hope that it will be useful, but WITHOUT
// ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or 
// FITNESS FOR A PARTICULAR PURPOSE. See the GNU General Public License for 
// more details.
//
// You should have received a copy of the GNU General Public License along 
// with this program; if not, write to the Free Software Foundation, Inc., 
// 59 Temple Place, Suite 330, Boston, MA 02111-1307 USA
//
// --------------------------------------------------------------------------
// $Id: TransportChangedListener.java,v 3.0001 2003/10/29 19:39:17 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.Client;

import org.jSyncManager.API.Transport.SLPTransportInterface;

// ==========================================================================

/** The Transport Changed Listener Interface.
  * This interface should be implemented by any class that wishes to be alerted when
  * the user has changed their transport from the current selection, to something different.
  * Note that it is not necessary to fire this event if the user has simply modified their existing
  * Transport settings, as this will be picked up automatically.  It should only be fired if the user
  * has changed which Transport class they wish to use.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2003/10/29 19:39:17 $.
  * @version $Revision: 3.0001 $
  */

public interface TransportChangedListener {

// ==========================================================================

   /** This method will be called when the used has changed their transport class.
     * @param t the new Transport instance to be used.
     */
   void changeTransport(SLPTransportInterface t);

// ==========================================================================

} // end-interface
