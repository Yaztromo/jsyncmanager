package jSyncManager.GUIParts;

/** An Exception thrown by ComSelectDialog when no serial transports can be found. 
  * @author Brad BARCLAY &lt;bbarclay@acm.org&gt;
  * @version 1.0
  */
	
public class NoPortHandlerAvailableException extends Exception {
/** NoPortHandlerAvailableException constructor. 
  */

public NoPortHandlerAvailableException() {
}
/** NoPortHandlerAvailableException constructor. 
  * @param s The message to store in this exception.
  */

public NoPortHandlerAvailableException(String s) {
	super(s);
}
}
