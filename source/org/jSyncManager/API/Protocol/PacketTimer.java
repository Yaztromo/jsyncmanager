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
// $Id: PacketTimer.java,v 1.6 2003/04/23 03:20:18 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol;

import java.io.PrintStream;

// ==========================================================================

/** The PacketTimer class.
  * This class provides timer services to the PADP layer, including
  * the ACK packet timer, the inter-packet timer, and the tickle timer.
  * Additional classes wishing to use this timer should implement
  * the PacketTimerInterface.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2003/04/23 03:20:18 $.
  * @version $Revision: 1.6 $
  * @see PacketTimerInterface
  */

public class PacketTimer extends Thread {
   /** Holds the timeout value for this timer, in milliseconds.   */
	private long timeout;

   /** The object to alert when the timer expires.                */
	private PacketTimerInterface timerWatcher;

   /** The state of the debugging information dump.
     * Set this field to <b>true</b> if you want to output debugging information,
     * <b>false</b> otherwise.
     */
	private volatile boolean debugMode=false;

// ==========================================================================

/** Creates a new PacketTimer with the specified parameters.
  * @param time the time to wait before timeout.
  * @param watcher the class to notify when this timer times out.
  * @param flag denotes wether debugging text should be displayed from this timer object.
  */

PacketTimer(long time, PacketTimerInterface watcher, boolean flag) {
	timeout = time;
	timerWatcher = watcher;
	setDaemon(true);
	debugMode = flag;
	if(flag) System.err.println("[Timer] > Timer " + time + " constructed.");
} // end-constructor

// ==========================================================================

/** Runs the packet timer.
  * <B>Note:</B> this method should <I>not</I> be called by application 
  * developers.  Please call start() instead, as this is a Thread subclass.
  * @see java.lang.Thread#start
  */

public void run() {
	try {
		synchronized(this) {
			wait(timeout);
		}
	} catch(InterruptedException ex) {
		if(debugMode) System.err.println("[Timer] > Timer ID " + timeout + " interrupted.");
		return;
	}
	if(debugMode) System.err.println("[Timer] > Timer ID " + timeout + " expired.");
	timerWatcher.timerExpired(this);
} // end-method

// ==========================================================================

} // end-class

