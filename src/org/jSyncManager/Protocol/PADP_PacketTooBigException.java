package jSyncManager.Protocol;

/** The PADP_PacketTooBigException class.
  * This exeception is generated when a received PADP packet is too big
  * to be transmitted.
  * @author Brad BARCLAY &lt;bbarclay@acm.org&gt;
  * @version 1.0
  */

public class PADP_PacketTooBigException extends Exception {

/** Constructs a new PADP_PacketTooBigException object.
  */

public PADP_PacketTooBigException() {
}
/** Constructs a new PADP_PacketTooBigException object with the given message.
  * @param s a String containing the exeception message text.
  */

public PADP_PacketTooBigException(String s) {
	super(s);
}
}
