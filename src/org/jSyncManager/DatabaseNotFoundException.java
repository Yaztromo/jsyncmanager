package jSyncManager;

/** The DatabaseNotFoundException.
  * This exception is generated when a jConduit tries to access a database which does not exist.
  * @author Brad BARCLAY &lt;bbarclay@acm.org&gt;
  * @version 1.0
  */

public class DatabaseNotFoundException extends Exception {
/** Constructs a new DatabaseNotFoundException object.
  */

public DatabaseNotFoundException() {
}
/** Constructs a new DatabaseNotFoundException object, using the
  * specified message text.
  * @param s a text message to accompiany this exception.
  */
  
public DatabaseNotFoundException(String s) {
	super(s);
}
}
