package jSyncManager.Protocol;

/** The PADP_QueueOverrunException class.
  * This exeception is generated when the PADP packet incoming queue is overrun.
  * @author Brad BARCLAY &lt;bbarclay@acm.org&gt;
  * @version 1.0
  */

public class PADP_QueueOverrunException extends Exception {

/** Constructs a new PADP_QueueOverrunException object.
  */

public PADP_QueueOverrunException() {
}
/** Constructs a new PADP_QueueOverrunException object with the given message.
  * @param s a String containing the exeception message text.
  */

public PADP_QueueOverrunException(String s) {
	super(s);
}
}
