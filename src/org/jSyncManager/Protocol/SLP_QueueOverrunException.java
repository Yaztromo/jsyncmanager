package jSyncManager.Protocol;

/** The SLP_QueueOverrunException class.
  * This exeception is generated when the SLP packet incoming or outgoing
  * queue is overrun.
  * @author Brad BARCLAY &lt;bbarclay@acm.org&gt;
  * @version 1.0
  */

public class SLP_QueueOverrunException extends Exception {

/** Constructs a new SLP_QueueOverrunException object.
  */

public SLP_QueueOverrunException() {
}
/** Constructs a new SLP_QueueOverrunException object with the given message.
  * @param s a String containing the exeception message text.
  */

public SLP_QueueOverrunException(String s) {
	super(s);
}
}
