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
// $Id: SerialTransportInterface.java,v 3.0001 2003/10/29 19:39:17 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Transport;

import java.util.*;

// ==========================================================================

/** Serial Transport Abstract Class. 
  * This is a specific implementation of the SLPTransportInterface designed for
  * use with serial ports.  The HotSync protocol needs to be able to change the serial rate
  * dynamically after negotiating the connection with the handheld, and thus requires
  * an additional method over the standard SLPTransportInterface class.
  * see SLPTransportInterface
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2003/10/29 19:39:17 $.
  * @version $Revision: 3.0001 $
  */

public abstract class SerialTransportInterface extends SLPTransportInterface {
   /** The initial serial port rate of 9600bps.                      */
   public static final int INITIAL_SERIAL_SPEED = 9600;

   /** The desired maximum connection rate selected by the user.     */
   protected int serialSpeed = INITIAL_SERIAL_SPEED;

// ==========================================================================

/** SerialTransportInterface constructor.
  * @exception Any TransportException thrown by the parent class is rethrown by this constructor.
  */

public SerialTransportInterface() throws TransportException {
   super();
} // end-constructor

// ==========================================================================

/** Changes the speed of the underlying transport mechanism. This method should allow the protocol stack
  * to set the speed for communications, if the underlying transport supports speed changing. This is
  * implemented for speed negotiation for serial line transports, other transports should present a null
  * implementation if speed negotiation is not supported (ie: for a TCP/IP based transport) 
  * @param speed - The speed to set the transport to.
  * @exception TransportException any exception the underlying code may throw.
  */

protected abstract void setSpeed(int speed) throws TransportException;

// --------------------------------------------------------------------------

/** A method to retreive the users preferred sync speed.
  * As the transport takes care of storing user selections on its own, and as the
  * CMP layer negotiates the speed for the transfer after connecting, it needs a way to
  * determine at what speed the user prefers to sync at.
  * @return the maximum serial rate the user has selected to sync at.
  */

public abstract int getPreferredSyncSpeed();

// --------------------------------------------------------------------------

/** This method is called when it's time to switch serial speeds.
  * @param hiSpeed <b>true</b> if we need to switch to our highest speed, <b>false</b> to switch to the initialization speed.
  * @exception TransportException any exception the underlying code may throw.
  */
  
public final void switchSpeed(boolean hiSpeed) throws TransportException {
   setSpeed(hiSpeed?getPreferredSyncSpeed():INITIAL_SERIAL_SPEED);
} // end-method

// ==========================================================================

} // end-class

