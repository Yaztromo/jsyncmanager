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
// $Id: SmtpAuthenticator.java,v 1.2 2003/03/24 04:37:48 yaztromo Exp $
// --------------------------------------------------------------------------

/*
 * SmtpAuthenticator.java
 *
 * Created on March 19, 2003, 9:46 PM
 */

package org.jSyncManager.Conduit.Email;

/**
 *
 * @author  dingodave
 */
public class SmtpAuthenticator extends javax.mail.Authenticator {
    
    private String user = null;
    
    private String pwd = null;
    
    /** Creates a new instance of SmtpAuthenticator */
    protected SmtpAuthenticator() {
    }
    
    public SmtpAuthenticator(String user, String pwd) {
        this.user = user;
        this.pwd = pwd;
    }
    
    javax.mail.PasswordAuthentication getPasswordAuthenticator() {
        return new javax.mail.PasswordAuthentication(user, pwd);
    }
    
}
