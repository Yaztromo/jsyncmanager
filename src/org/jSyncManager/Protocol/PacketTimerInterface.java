package jSyncManager.Protocol;

/** The PacketTimerInterface Interface.
  * This interface should be implemented by all classes wishing to listen
  * to the PacketTimer class when timing events occur.
  * @author Brad BARCLAY &lt;bbarclay@acm.org&gt;
  * @version 1.0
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
