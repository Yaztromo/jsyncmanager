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

/** The PacketTimerInterface Interface.
  * This interface should be implemented by all classes wishing to listen
  * to the PacketTimer class when timing events occur.
  * @author Brad BARCLAY &lt;bbarclay@acm.org&gt;
  * @author Lost modified by: $Author$ on $Date$.
  * @version $Revision$
  * @see PacketTimer
  */

public interface PacketTimerInterface {
/** This method is called by the PacketTimer when its activated
  * timer times out.  Note that slasses can use multiple packet timers
  * at once, and can identify them by the packettimer parameter.
  * @param packettimer the PacketTimer which timed out.
  */

public abstract void timerExpired(PacketTimer packettimer);
}
