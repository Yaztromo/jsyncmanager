// --------------------------------------------------------------------------
// The jSyncManager Project -- Source File.
// Copyright (c) 1998 - 2004 Brad BARCLAY <bbarclay@jsyncmanager.org>
// --------------------------------------------------------------------------
// OSI Certified Open Source Software
// --------------------------------------------------------------------------
//
// This library is free software; you can redistribute it and/or modify it
// under the terms of the GNU Lesser General Public License as published 
// by the Free Software Foundation; either version 2.1 of the License, or 
// (at your option) any later version.
//
// This library is distributed in the hope that it will be useful, but
// WITHOUT ANY WARRANTY; without even the implied warranty of 
// MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU 
// Lesser General Public License for more details.
//
// You should have received a copy of the GNU Lesser General Public 
// License along with this library; if not, write to the Free Software
// Foundation, Inc., 59 Temple Place, Suite 330, Boston, MA 02111-1307 USA
//
// --------------------------------------------------------------------------
// $Id$
// --------------------------------------------------------------------------

package org.jSyncManager.Transport;

import org.jSyncManager.API.Transport.TransportException;

// ==========================================================================

/** The Serial Error Generator Transport.
  * This transport is used purely for experimental research purposes, and shouldn't be used
  * in any sort of production enviroment.  It is based off the Java Communications API Transport,
  * and is designed specifically to generate errors in a uniform distribution.
  * This is useful for protocol developers and researchers to test the robustness of
  * their protocol implementations.  In the case of the jSyncManager, it is used to test the
  * error handling of the SLP/PADP protocols.
  *<P><B>While every attempt has been made to make the jSyncManager robust in its error detection and handling,
  * it is <I>very</I> strongly encouraged that you use a handheld dedicated to testing purposes, or one
  * that has an alternate full backup, as this transport generates random errors!!!</B>
  * <P>The error rates for both reading and writing can be changed by setting the properties
  * jsyncman.transport.readerrorrate and jsyncman.transport.writeerrorrate to values between 0.0d and 1.0d
  * inclusive.  Note that even a single percent of error rate will probably prevent any synchronization from
  * occurring, as each 1KB packet would contain an average of 10 errors, so you need to set these values fairly
  * low if you want to learn anything useful.  The defaults should normally suffice for most jSyncManager
  * protocol stack testing.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author on $Date$.
  * @version $Revision$
  */

public class SerialErrorGeneratorTransport extends CommAPITransport {

   /** The default read error rate of 1:4000.
     * This value should suffice to let some packets through, suitable for
     * testing the error handling of the system.
     */
   public static double DEFAULT_READ_ERROR_RATE = 0.00025d;  // Default of 1:4000 error rate.
   
   /** The default write error rate of 0.
     * We're normally interested in how the jSyncManager reacts to input errors,
     * not how the handheld reactos to errors from the jSyncManager, so the default is 0.
     * This can be overridden using the jsyncman.transport.writeerrorrate property.
     */
   public static double DEFAULT_WRITE_ERROR_RATE = 0.0d;
   
   /** The read error rate to be used by instances of this transport.      */
   private static double readErrorRate;

   /** The write error rate to be used by instances of this transport.     */
   public static double writeErrorRate;

// --------------------------------------------------------------------------

   // Static initializer
   static {
      try {
         readErrorRate = Double.parseDouble(System.getProperty("jsyncman.transport.readerrorrate"));
      } catch (Throwable t) {
         // If the value parsed isn't a double or isn't present, use the default.
         readErrorRate = DEFAULT_READ_ERROR_RATE;
      } // end-catch

      try {
         writeErrorRate = Double.parseDouble(System.getProperty("jsyncman.transport.writeerrorrate"));
      } catch (Throwable t) {
         // If the value parsed isn't a double or isn't present, use the default.
         writeErrorRate = DEFAULT_WRITE_ERROR_RATE;
      } // end-catch
   } // end-static

// ==========================================================================

/** Create a new instance of the Serial Error Generator Transport.
  * @exception TransportException thrown if the Java Comm API cannot be found,
  * or if the Java Comm API can't find any serial ports on the users system.
  */

public SerialErrorGeneratorTransport() throws TransportException {
	super();
} // end-constructor

// ==========================================================================

/** Read a single byte from the Java COMM API port.
  * Note that this implementation will randomly generate errors.  It works by generating a random
  * number each time a byte is read, and if it's less than the error rate, will increment the value read by 1.
  * This method will also dump a message to stderr anytime an error is generated.  This is useful when used
  * with either the jsyncman.slpdebug or jsyncman.padpdebug properties in order to see when and where problems
  * are handled, and wether problems result from the errors.
  * Note as well that there is added overhead to using this transport, so be aware that you may not be able to
  * synchronize well at high speeds, or with large quantities of data.
  * @return a (possibly incorrect) single byte from the Comm API Transport.
  */

public byte readByte() {
   byte ret = super.readByte();
   if (readErrorRate > 0.0d && readErrorRate > Math.random()) {
      // Oops -- an error occurred! ;)
      System.err.println("[ErrorTransport] - ************************************************");
      System.err.println("[ErrorTransport] - *** A serial input error has been generated! ***");
      System.err.println("[ErrorTransport] - ************************************************");
      ret++;
   } /* endif */
   
   return ret;
} // end-method

// --------------------------------------------------------------------------

/** Writes an array of bytes to the Java COMM API port.
  * Note that this implementation will randomly generate errors.  It works by generating a random
  * number for each byte to be written, and if it's less than the error rate, will increment the value read by 1.
  * This method will also dump a message to stderr anytime an error is generated.  This is useful when used
  * with either the jsyncman.slpdebug or jsyncman.padpdebug properties in order to see when and where problems
  * are handled, and wether problems result from the errors.
  * The default error rate for writes is 0.0d, so normally write errors won't be calculated.
  * Note as well that there is added overhead to using this transport, so be aware that you may not be able to
  * synchronize well at high speeds, or with large quantities of data.
  * @param data the bytes to be written to the serial port.
  */

public void writeBytes(byte data[]) {
   for(int i=0;i<data.length;i++) {
      if (writeErrorRate > 0.0d && writeErrorRate > Math.random()) {
         // Oops -- an error occurred! ;)
         System.err.println("[ErrorTransport] - *************************************************");
         System.err.println("[ErrorTransport] - *** A serial output error has been generated! ***");
         System.err.println("[ErrorTransport] - *************************************************");
         data[i]++;
      } /* endif */
   } /* endfor */

   super.writeBytes(data);
} // end-method

// --------------------------------------------------------------------------

/** Returns the fully-qualified classname for the resources package to use for this transport.
  * @return a String object containing the fully qualified classname for the ResoureBundle 
  * class to use for this transport.
  */

public String getResourceBundleName() {
   return "org.jSyncManager.Transport.Resources.Text.SerialErrorGeneratorTransportResources";
} // end-method

// ==========================================================================

} // end-class
