// --------------------------------------------------------------------------
// The jSyncManager Project -- Source File.
// Copyright (c) 1998 - 2002 Brad BARCLAY <bbarclay@acm.org>
// --------------------------------------------------------------------------
// OSI Certified Open Source Software
// This file is licensed under the GNU General Public License, version 2.
// http://www.opensource.org/licenses/gpl-license.php
// --------------------------------------------------------------------------
// $Id$
// --------------------------------------------------------------------------

package jSyncManager.Protocol.Util;

/** This class contains the exception thrown when MD5 encryption is not supported
  * on the users platform.
  * @author Brad BARCLAY &lt;bbarclay@acm.org&gt;
  * @author Lost modified by: $Author$ on $Date$.
  * @version $Revision$
  */

public class EncryptionNotSupportedException extends Exception {

   public EncryptionNotSupportedException() {
      super();
   } // end-constructor

   public EncryptionNotSupportedException(String s) {
      super(s);
   } // end-constructor
} // end-class

