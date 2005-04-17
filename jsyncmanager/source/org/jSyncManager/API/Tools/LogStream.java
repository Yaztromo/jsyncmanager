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
// $Id: LogStream.java,v 3.2 2004/07/14 04:31:15 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Tools;

import java.io.*;

/** The Log Stream class.
  * This class acts as a standard Output Stream implementation that can send
  * complete lines to a method provided by a LogStreamInterface implementor.
  * @see LogStreamInterface
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2004/07/14 04:31:15 $.
  * @version $Revision: 3.2 $
  */

// ==========================================================================

public class LogStream extends OutputStream {
   private StringBuffer in;	// Input buffer
   private LogStreamInterface log=null;

// ==========================================================================

   /** Constructs a new instance of the Log Stream.
     * @param l the instance of the LogStreamInterface to send logging lines of data to.
     */
   public LogStream(LogStreamInterface l) {
      in=new StringBuffer();
      log=l;
   } // end-constructor
		
// ==========================================================================

   /** Writes a byte to the stream.
     * @param b the byte to write to the stream.
     * @exception IOException thrown if an I/O exception is encountered.
     */
   public void write(int b) throws IOException {
      if(b!=(int)'\n' && b!=(int)'\r') in.append((char)b);
         else {
            try {
               if(in.charAt(0)=='\n' || in.charAt(0)=='\r') return;
            } catch (Throwable t) {
               return;
            }
         log.postToLog(in.toString());
         in=new StringBuffer();
      }
   } // end-method

// ==========================================================================

} // end-class

