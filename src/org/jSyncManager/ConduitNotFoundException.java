package jSyncManager;

/** The ConduitNotFoundException.
  * This exception is generated when the user specifies the installation
  * of a jConduit which cannot be found.
  * @author Brad BARCLAY &lt;bbarclay@acm.org&gt;
  * @version 1.0
  */
  
public class ConduitNotFoundException extends Exception {
/** Constructs a new ConduitNotFoundException object.
  */

public ConduitNotFoundException() {
}
/** Constructs a new ConduitNotFoundException object, using the
  * specified message text.
  * @param s a text message to accompiany this exception.
  */

public ConduitNotFoundException(String s) {
	super(s);
}
}
