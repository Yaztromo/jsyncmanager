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
// $Id: PopMail.java,v 3.4 2004/09/30 20:25:18 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.Conduit.Email;

import java.io.*;
import java.util.*;

import javax.mail.*;
import javax.mail.internet.*;
import javax.activation.*;

import org.jSyncManager.API.Protocol.Util.StdApps.MailRecord;
import org.jSyncManager.API.Protocol.Util.ParseException;
import org.jSyncManager.API.Conduit.ConduitHandler;

// ==========================================================================

/** A class for handling POP e-mail for the Email jConduit.
  * @author Dave BARTMESS &lt;dbartmess@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2004/09/30 20:25:18 $.
  * @version $Revision: 3.4 $
  */
public class PopMail extends Email_Base {
   private transient Session session = null;
   private transient Store store = null;
   private transient Vector emails = null;
   private static transient Vector msgs;

// ==========================================================================

   /** Creates a new PopMail object.
     * @throws NoSuchProviderException Invalid or missing provider.
     * @throws MessagingException Exception in messaging input/output.
     */   
   public PopMail() throws NoSuchProviderException, MessagingException {
      setSession(Session.getDefaultInstance(getProps()));
   } // end-constructor
    
// --------------------------------------------------------------------------

   /** Construct a new PopMail object with given MailRecord and Email_Base types.
     * @param record MailRecord of new PopMail object.
     * @param base Email_Base of new PopMail instance.
     * @throws NoSuchProviderException Invalid or missing provider.
     * @throws MessagingException Exception in messaging.
     */   
   public PopMail(MailRecord record, Email_Base base) throws NoSuchProviderException, MessagingException, ParseException {
      super(record, base);
      setStore(getSession().getStore("pop3"));
   } // end-constructor
    
// --------------------------------------------------------------------------

   /** Construct a new PopMail instance from given Email_Base type.
     * @param base Email_Base type for base parameters and info.
     * @throws NoSuchProviderException Invalid or missing provider.
     * @throws MessagingException Exception in messaging.
     */   
   public PopMail(Email_Base base) throws NoSuchProviderException, MessagingException {
      super(base);
      setStore(getSession().getStore("pop3"));
   } // end-constructor
    
// ==========================================================================

   /** Test scenario.
     * Requires mail.jar, activation.jar.
     * Usage: java -cp .;mail.jar;activation.jar PopMail <Hostname> <Port> <userid>
     * <user password>
     * @param args Parameters to PopMail instance: Hostname / Port / userid / user password.
     */   
   public static void main(String args[]) {
      try {
         PopMail pop3 = new PopMail();
         pop3.setHost(args[0]);
         pop3.setPort(args[1]);
         pop3.setUserid(args[2]);
         pop3.setPwd(args[3]);
         pop3.fetch(null);
      } catch (NoSuchProviderException exc) {
         exc.printStackTrace(System.err);
      } catch (MessagingException exc) {
         exc.printStackTrace(System.err);
      } catch (IOException exc) {
         exc.printStackTrace(System.err);
      }
   } // end-static-method
    
// --------------------------------------------------------------------------

   /** Fetch all currently pending messages.
     * @param handler Conduit Handler for logging purposes.
     * @throws NoSuchProviderException Invalid or missing provider.
     * @throws MessagingException Exception in messaging.
     * @throws IOException I/O exception in stream.
     * @return Vector of Email_Base types for messages.
     */   
   public Vector fetch(ConduitHandler handler) throws NoSuchProviderException, MessagingException, IOException {
      Message[] messages = null;
      store.connect(getHost(), getPort(), getUserid(), getPwd());

      postToLog(handler, "Fetching from " + getHost());
      // Open the default folder
      Folder folder = store.getDefaultFolder();
      if (folder == null) throw new NullPointerException("No default mail folder");
        
      folder = folder.getFolder("INBOX");
      if (folder == null) throw new NullPointerException("Unable to get folder: " + folder);

      // Get message count
      folder.open(Folder.READ_WRITE);
      int totalMessages = folder.getMessageCount();
      if (totalMessages == 0) {
         postToLog(handler, "No messages found in inbox");
         folder.close(false);
         store.close();
         return getEmails();
      }
        
      // Get attributes & flags for all messages
      messages = folder.getMessages();
      FetchProfile fp = new FetchProfile();
      fp.add(FetchProfile.Item.ENVELOPE);
      fp.add(FetchProfile.Item.CONTENT_INFO);
      fp.add(FetchProfile.Item.FLAGS);
      fp.add("X-Mailer");
      folder.fetch(messages, fp);
        
      // Process each message
      for (int i = 0; i < messages.length; i++) {
         process((MimeMessage)messages[i], handler);
      }
        
      folder.close(true);
      store.close();
        
      return getEmails();
   } // end-method
    
// --------------------------------------------------------------------------

   private void process(MimeMessage message, ConduitHandler handler) throws IOException, MessagingException {
      MailRecord mailrec = new MailRecord();
      Object genContent = message.getContent();

      mailrec.setSubject(message.getSubject());
      postToLog(handler, "Recv: " + message.getSubject());
      mailrec.setFrom(((Address)message.getFrom()[0]).toString());
        
      Address sentTo[] = message.getRecipients(Message.RecipientType.TO);
      String to = new String(sentTo[0].toString());
      for (int i = 1; i < sentTo.length; i++) {
         to += "," + sentTo[i].toString();
      }
      mailrec.setSentTo(to);
        
      Address sentCc[] = message.getRecipients(Message.RecipientType.CC);
      if (sentCc != null && sentCc.length > 0) {
         String cc = new String(sentCc[0].toString());
         for (int i = 1; i < sentCc.length; i++) {
            cc += "," + sentCc[i].toString();
         }
         mailrec.setCC(cc);
      }
        
      Address sentBcc[] = message.getRecipients(Message.RecipientType.BCC);
      if (sentBcc != null && sentBcc.length > 0) {
         String bcc = new String(sentBcc[0].toString());
         for (int i = 1; i < sentBcc.length; i++) {
            bcc += "," + sentBcc[i].toString();
         }
         mailrec.setBCC(bcc);
      }
        
      mailrec.setReadFlag(message.isSet(Flags.Flag.SEEN));
        
      java.util.GregorianCalendar sentDate = new java.util.GregorianCalendar();
      sentDate.setTime(message.getSentDate());
      mailrec.setTime(sentDate);

      if (genContent instanceof String) {
         mailrec.setMessageBody(((String)genContent).replace('\r', ' '));
      } /* endif */
       
      if (genContent instanceof Multipart) {
         Multipart contents = (Multipart) genContent;
         postToLog(handler, "Multipart Email: " + contents.getCount() + " Parts");
            
         // Find body text (actual written message)
         for (int i = 0; i < contents.getCount(); i++) {
            if (contents.getBodyPart(i).getContentType().indexOf("text/plain") >= 0) {
               Enumeration enm = message.getAllHeaders();
               while (enm.hasMoreElements()) {
                  System.err.println(((Header)enm.nextElement()).getName() + ": " + ((Header)enm.nextElement()).getValue());
               }
               mailrec.setMessageBody((String)contents.getBodyPart(i).getDataHandler().getContent());
            } else {
               mailrec.setMessageBody("An undisplayable attachment was not included in the sync. User should check the email on the host machine for further information");
               postToLog(handler, "An undisplayable attachment was not included in the sync. User should check the email on the host machine for further information");
            }
         }
      }
        
      getEmails().addElement(mailrec);
      addMsg(message);
   } // end-method
    
// --------------------------------------------------------------------------

   /** Check whether this PopMail instance is equal to the given instance.
     * @param obj PopMail object to compare this to.
     * @return <b>true</b> if equal to given PopMail object, <b>false</b> if not.
     */   
   public boolean equals(PopMail obj) {
      boolean retValue = false;
        
      if (obj instanceof PopMail &&
         this.getHost().equalsIgnoreCase(obj.getHost()) &&
         this.getPort() == obj.getPort() &&
         this.getUserid().equals(obj.getUserid()) &&
         this.getPwd().equals(obj.getPwd())) {
         retValue = true;
      }
        
      return retValue;
   } // end-method
    
// --------------------------------------------------------------------------

   /** Getter for property emails.
     * @return Value of property emails.
     */
   public java.util.Vector getEmails() {
      if (emails == null) {
         emails = new Vector(1,1);
      }
      return emails;
   } // end-method
    
// --------------------------------------------------------------------------

   /** Setter for property emails.
     * @param emails New value of property emails.
     */
   public void setEmails(java.util.Vector emails) {
      this.emails = emails;
   } // end-method

// --------------------------------------------------------------------------

   /** Getter for property store.
     * @return Value of property store.
     * @throws NoSuchProviderException Invalid or missing provider.
     */
   public javax.mail.Store getStore() throws NoSuchProviderException {
      if (store == null) {
         setStore();
      }
      return store;
   } // end-method
    
// --------------------------------------------------------------------------

   /** Setter for property store.
     * Gets store from session.
     * @throws NoSuchProviderException Invalid or missing provider.
     */
   public void setStore() throws NoSuchProviderException {
      setStore(getSession().getStore("pop3"));
   } // end-method
    
// --------------------------------------------------------------------------

   /** Setter for property store.
     * @param store New value of property store.
     */
   public void setStore(javax.mail.Store store) {
      this.store = store;
   } // end-method
    
// --------------------------------------------------------------------------

   /** Getter for property session.
     * @return Value of property session.
     */
   public javax.mail.Session getSession() {
      if (session == null) {
         setSession(Session.getDefaultInstance(getProps()));
      }
      return session;
   } // end-method

// --------------------------------------------------------------------------

   /** Setter for property session.
     * Sets session from default.
     */
   public void setSession() {
      getSession();
   } // end-method
    
// --------------------------------------------------------------------------

   /** Setter for property session.
     * @param session New value of property session.
     */
   public void setSession(javax.mail.Session session) {
      this.session = session;
   } // end-method
    
// --------------------------------------------------------------------------

   /** Getter for property messages.
     * @return Value of property messages.
     */
   public Vector getMsgs() {
      if (PopMail.msgs == null) {
         PopMail.msgs = new Vector(1,1);
      }
      return this.msgs;
   } // end-method
    
// --------------------------------------------------------------------------

   /** Setter for property messages.
     * @param message New value of property messages.
     */
   protected void addMsg(javax.mail.internet.MimeMessage message) {
      getMsgs().addElement(message);
   } // end-method

// ==========================================================================

} // end-class

