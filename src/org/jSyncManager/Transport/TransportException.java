// --------------------------------------------------------------------------
// The jSyncManager Project -- Source File.
// Copyright (c) 1998 - 2002 Brad BARCLAY <bbarclay@acm.org>
// --------------------------------------------------------------------------
// OSI Certified Open Source Software
// This file is licensed under the GNU General Public License, version 2.
// http://www.opensource.org/licenses/gpl-license.php
// --------------------------------------------------------------------------
// $Id: TransportException.java,v 1.2 2002/11/12 20:38:23 dingodave Exp $
// --------------------------------------------------------------------------

package jSyncManager.Transport;

// ==========================================================================

/** An exception class for dealing with errors while initializing the transport class.
  * @author Brad BARCLAY &lt;bbarclay@acm.org&gt;
  * @author Last modified by: $Author: dingodave $ on $Date: 2002/11/12 20:38:23 $.
  * @version $Revision: 1.2 $
  */

public class TransportException extends Exception {
   /** A constant used to denote that this exception was generated for an undefined reason.
     * Use of this type should be carefully considered, and avoided whenever possible.
     * As this reason code doesn't allow you to attach any other information, it's generally
     * preferable that you create a new instance of Exception, and imbed that into a new
     * TransportException.                                                                */
   public static final byte TRANSPORT_EXCEPTION_UNDEFINED = (byte)0;

   /** A constant to denote that this exception was generated when an exception occurred. */
   public static final byte TRANSPORT_EXCEPTION_OCCURRED = (byte)1;
   
   /** A constant to denote that this exception was generated when the initializer 
     * failed due to insufficient transport configuration.                                */
   public static final byte TRANSPORT_NOT_ENOUGH_INFO = (byte)2;

   /** A constant to denote that this exception was generated because an I/O operation on the 
     * transport was requested before it was initialized.                                 */
   public static final byte TRANSPORT_NOT_INITIALIZED = (byte)3;

   /** Used to store the exception that generated this exception, if any.                 */
   private Throwable ex = null;

   /** Used to store the exception reason code.                                           */
   private byte reason = TRANSPORT_EXCEPTION_UNDEFINED;

// ==========================================================================

/** Constructor to construct a TransportInitException that was caused due to insufficient 
  * config information.
  * @param reasonCode the reason code representing why this exception was thrown.
  */

public TransportException(byte reasonCode) {
   super();
   reason=reasonCode;
} // end-constructor

// --------------------------------------------------------------------------

/** Constructor to construct a TransportInitException that was caused due to an exception.
  * This constructor will assume the reason code is TRANSPORT_EXCEPTION_OCCURRED.
  * @param e the Exception that caused this exception to be thrown.
  */

public TransportException(Throwable e) {
   super();
   ex=e;
   reason=TRANSPORT_EXCEPTION_OCCURRED;
} // end-constructor

// --------------------------------------------------------------------------

/** Constructor to construct a TransportInitException that was caused due to an exception,
  * with a developer-specified reason code.
  * @param e the Exception that caused this exception to be thrown.
  * @param reasonCode the reason code representing why this exception was thrown.
  */

public TransportException(Throwable e, byte reasonCode) {
   super();
   ex=e;
   reason=reasonCode;
} // end-constructor

// ==========================================================================

/** Returns the reason code for why this exception was generated.
  * @return the reason code for why this exception was generated.
  */

public byte getReasonCode() {
   return reason;
} // end-method

// --------------------------------------------------------------------------

/** Returns the exception that caused this exception to be generated.
  * This method returns <b>null</b> if this exception was generated for a reason
  * other than an exception being thrown in the transport initializer.
  * @return the Throwable that caused this to be thrown, or <b>null</b> if no exception caused this one.
  */

public Throwable getException() {
   return ex;
} // end-method

// --------------------------------------------------------------------------

public java.lang.String toString() {
   String exceptionText;
   if (getException()!=null) {
      exceptionText=getException().toString();
   } else {
      exceptionText="No Exception";
   } /* endif */

	return new String("TransportException: " + exceptionText + ": Reason Code: " + getReasonCode());
} // end-method

// ==========================================================================

} // end-class

