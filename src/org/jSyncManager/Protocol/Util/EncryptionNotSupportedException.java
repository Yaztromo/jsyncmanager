package jSyncManager.Protocol.Util;

/** This class contains the exception thrown when MD5 encryption is not supported
  * on the users platform.
  * @author Brad BARCLAY &lt&bbarclay@acm.org&gt;
  * @version 1.0
  */

public class EncryptionNotSupportedException extends Exception {

   public EncryptionNotSupportedException() {
      super();
   } // end-constructor

   public EncryptionNotSupportedException(String s) {
      super(s);
   } // end-constructor
} // end-class

