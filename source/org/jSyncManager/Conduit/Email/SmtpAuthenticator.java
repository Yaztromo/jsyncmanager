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
