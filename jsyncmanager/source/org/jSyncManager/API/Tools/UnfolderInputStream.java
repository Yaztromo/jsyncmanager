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
// $Id: UnfolderInputStream.java,v 1.1 2004/12/05 07:42:55 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Tools;

import java.io.InputStream;
import java.io.IOException;

// ==========================================================================

/** The Unfolding Input Stream class.
  * This class provides an input stream mechanism for stripping out "folds" in input data.
  * Folds are defined as the character sequence 
  * &lt;CR&gt;&lt;LF&gt;&lt;SPACE&gt; or &lt;CR&gt;&lt;LF&gt;&lt;TAB&gt;, and 
  * are typically found in iCalendar (RFC2445) format files.
  * While the existing jSyncManager iCalendar classes do correctly unfold input data for\
  * RFC2445 conforming iCalendar files, there are iCalendar files out there which do not
  * correctly conform to this standard, most notably the output from Mozilla Calendar and
  * Mozilla Sunfire (see <A HREF="https://bugzilla.mozilla.org/show_bug.cgi?id=273039">Mozilla Bugzilla bug #273039</A> 
  * for details.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2004/12/05 07:42:55 $.
  * @version $Revision: 1.1 $
  */

public class UnfolderInputStream extends InputStream {
   
   /** A field to store the reference to the underlying Input Stream to read from.  */
   protected InputStream is = null;
   
   /** A field used to store the next two characters to be returned, if necessary.  */
   protected int[] nextChars = new int[2];
   
   /** A field used to flag how many characters in the nextChars buffer need to be returned.
     */
   protected int numChars = 0;
      
// ==========================================================================

/** Constructs a new UnfolderInputStream using the provided underlying stream for data input.
  * @param is the stream to read from.
  */
public UnfolderInputStream(InputStream is) {
   this.is = is;
} // end-method

// ==========================================================================

/** Reads a byte of data from the underlying stream.
  * Note that this implementation will skip any folds.
  * @return the next byte of data in the stream, skipping any folds.
  * @exception IOException if any I/O error occurs.
  */
public int read() throws IOException {
   if (is==null) throw new IOException("Underlying stream is null!!!");
   
   if (numChars > 0) return nextChars[(numChars--)%2];
   
   int val = is.read();
   if (val != (int)'\r' && val != (int)'\n') return val;

   // Val is the first character of a fold ('\r').  Record it and check the next character.
   nextChars[0]=is.read();
   
   if (nextChars[0]!=(int)'\n' && nextChars[0]!=(int)'\r') {
      // We have a CR, but no LF.  This is technically an error, but we won't touch it.
      numChars = 1;
      return (int)'\r';
   } // end-if
   
   // If we get here, we're received a CR and LF.  Get the next character.
   nextChars[1]=is.read();
   
   if(nextChars[1]!=(int)' ' && nextChars[1]!=(int)'\t') {
      // This is just a regular CRLF, with no fold.
      numChars = 2;
      return (int)'\r';
   } // end-if

   // If we get here, we've just read in a fold.  Return the next character in the stream.
   return is.read();
} // end-method

// ==========================================================================
   
} // end-class
