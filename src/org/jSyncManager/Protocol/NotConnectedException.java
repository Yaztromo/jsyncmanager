package jSyncManager.Protocol;

/** The NotConnectedException class.
  * This exeception is generated when the connection to the Palm is lost
  * due to unforseen circumstances.
  * @author Brad BARCLAY &lt;bbarclay@acm.org&gt;
  * @version 1.0
  */

public class NotConnectedException extends Exception {

/** Constructs a new NotConnectedException object.
  */

public NotConnectedException() {
}
/** Constructs a new NotConnectedException object with the given message.
  * @param s a String containing the exeception message text.
  */

public NotConnectedException(String s) {
	super(s);
}
}
