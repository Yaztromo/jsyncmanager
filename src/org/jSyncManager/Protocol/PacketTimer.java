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

package jSyncManager.Protocol;

import java.io.PrintStream;

/** The PacketTimer class.
  * This class provides timer services to the PADP layer, including
  * the ACK packet timer, the inter-packet timer, and the tickle timer.
  * Additional classes wishing to use this timer should implement
  * the PacketTimerInterface.
  * @author Brad BARCLAY &lt;bbarclay@acm.org&gt;
  * @author Lost modified by: $Author$ on $Date$.
  * @version $Revision$
  * @see PacketTimerInterface
  */

public class PacketTimer extends Thread {
	private long timeout;
	private PacketTimerInterface timerWatcher;
	private volatile boolean debugMode=false;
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
	if(flag) System.out.println("[Timer] > Timer " + time + " constructed.");
}
/** Runs the packet timer.
  * <B>Note:</B> this method should <I>not</I> be called by application 
  * developers.  Please call start() instead, as this is a Thread subclass.
  * @see java.lang.Thread.start()
  */

public void run() {
	try {
		synchronized(this) {
			wait(timeout);
		}
	} catch(InterruptedException ex) {
		if(debugMode) System.out.println("[Timer] > Timer ID " + timeout + " interrupted.");
		return;
	}
	if(debugMode) System.out.println("[Timer] > Timer ID " + timeout + " expired.");
	timerWatcher.timerExpired(this);
}
}
