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

package jSyncManager.Transport;

import java.util.*;

// ==========================================================================

/** Serial Transport Abstract Class. 
  * This is a specific implementation of the SLPTransportInterface designed for
  * use with serial ports.  The HotSync protocol needs to be able to change the serial rate
  * dynamically after negotiating the connection with the handheld, and thus requires
  * an additional method over the standard SLPTransportInterface class.
  * see SLPTransportInterface
  * @author Brad BARCLAY &lt;bbarclay@acm.org&gt;
  * @author Lost modified by: $Author$ on $Date$.
  * @version $Revision$
  */

public abstract class SerialTransportInterface extends SLPTransportInterface {

   public SerialTransportInterface() throws TransportException {
      super();
   } // end-constructor

// ==========================================================================

/** Changes the speed of the underlying transport mechanism. This method should allow the protocol stack
  * to set the speed for communications, if the underlying transport supports speed changing. This is
  * implemented for speed negotiation for serial line transports, other transports should present a null
  * implementation if speed negotiation is not supported (ie: for a TCP/IP based transport) 
  * @param speed - The speed to set the transport to.
  * @exception Exception any exception the underlying code may throw.
  */

public abstract void setSpeed(int speed) throws TransportException;

// --------------------------------------------------------------------------

/** A method to retreive the users preferred sync speed.
  * As the transport takes care of storing user selections on its own, and as the
  * CMP layer negotiates the speed for the transfer after connecting, it needs a way to
  * determine at what speed the user prefers to sync at.
  * @return the maximum serial rate the user has selected to sync at.
  */

public abstract int getPreferredSyncSpeed();

// ==========================================================================

} // end-class

