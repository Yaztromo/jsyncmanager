// --------------------------------------------------------------------------
// The jSyncManager Project -- Source File.
// Copyright (c) 1998 - 2003 Brad BARCLAY <bbarclay@jsyncmanager.org>
// --------------------------------------------------------------------------
// OSI Certified Open Source Software
// --------------------------------------------------------------------------
//
// This program is free software; you can redistribute it and/or modify it 
// under the terms of the GNU General Public License as published by the Free 
// Software Foundation; either version 2 of the License, or (at your option) 
// any later version.
//
// This program is distributed in the hope that it will be useful, but WITHOUT
// ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or 
// FITNESS FOR A PARTICULAR PURPOSE. See the GNU General Public License for 
// more details.
//
// You should have received a copy of the GNU General Public License along 
// with this program; if not, write to the Free Software Foundation, Inc., 
// 59 Temple Place, Suite 330, Boston, MA 02111-1307 USA
//
// --------------------------------------------------------------------------
// $Id: LogStream.java,v 1.3 2003/04/13 22:48:10 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.Client;

import java.io.*;

/** The Log Stream class.
  * This class acts as a standard Output Stream implementation that can send
  * complete lines to a method provided by a LogStreamInterface implementor.
  * @see LogStreamInterface
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2003/04/13 22:48:10 $.
  * @version $Revision: 1.3 $
  */

// ==========================================================================

class LogStream extends OutputStream {
   StringBuffer in;	// Input buffer
   LogStreamInterface log=null;

// ==========================================================================

   public LogStream(LogStreamInterface l) {
      in=new StringBuffer();
      log=l;
   } // end-constructor
		
// ==========================================================================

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

