package jSyncManager.Protocol.Util;

/** The DatabaseFormatException class.
  * This exeception is generated when there is a problem with 
  * the format of a database object.
  * @author Brad BARCLAY &lt;bbarclay@acm.org&gt;
  * @version 1.0
  */
  
public class DatabaseFormatException extends Exception {

/** Constructs a new DatabaseFormatException object.
  */

public DatabaseFormatException() {
}
/** Constructs a new DatabaseFormatException object with the given message.
  * @param s a String containing the exeception message text.
  */

public DatabaseFormatException(String s) {
	super(s);
}
}
