// --------------------------------------------------------------------------
// The jSyncManager Project -- Source File.
// Copyright (c) 1998 - 2004 Brad BARCLAY <bbarclay@jsyncmanager.org>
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
// $Id: SmtpAuthenticator.java,v 3.0001 2003/10/29 19:39:17 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.Conduit.Email;

// ==========================================================================

/** A class to authenticate the SMTP user.
  * @author Dave BARTMESS &lt;dbartmess@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2003/10/29 19:39:17 $.
  * @version $Revision: 3.0001 $
  */
public class SmtpAuthenticator extends javax.mail.Authenticator {
   private String user = null;
   private String pwd = null;

// ==========================================================================

   /** Creates a new instance of SmtpAuthenticator.
     */
   protected SmtpAuthenticator() {
   } // end-method

// --------------------------------------------------------------------------
    
   /** Creates a new instance of SmtpAuthenticator with given userid and password.
     * @param user User ID to be used in SMTP authentication.
     * @param pwd Password to be used in SMTP authentication.
     */   
   public SmtpAuthenticator(String user, String pwd) {
      this.user = user;
      this.pwd = pwd;
   } // end-method

// ==========================================================================

   /** Retrieves the password authentication object.
     * @return the password authentication object.
     */
   javax.mail.PasswordAuthentication getPasswordAuthenticator() {
      return new javax.mail.PasswordAuthentication(user, pwd);
   } // end-method

// ==========================================================================

} // end-class

