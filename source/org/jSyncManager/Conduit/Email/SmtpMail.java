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
// $Id: SmtpMail.java,v 1.7 2003/07/08 23:11:59 dingodave Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.Conduit.Email;

import java.io.*;
import java.util.*;
import javax.mail.*;
import javax.mail.internet.*;
import javax.activation.*;

import org.jSyncManager.API.Protocol.Util.StdApps.MailRecord;
import org.jSyncManager.API.Conduit.ConduitHandler;

// ==========================================================================

public class SmtpMail extends Email_Base {
   private static Session session = null;
   private static Transport transport = null;

// ==========================================================================

   public SmtpMail() {
   } // end-constructor

// --------------------------------------------------------------------------

   public SmtpMail(Email_Base base) throws NoSuchProviderException, MessagingException {
      super(base);
      setSession(Session.getInstance(getProps(), new SmtpAuthenticator(base.getUserid(), base.getPwd())));
      transport = getSession().getTransport("smtp");
      transport.connect (base.getHost(), base.getPort(), base.getUserid(), base.getPwd());
   } // end-constructor
    
// --------------------------------------------------------------------------

   public SmtpMail(MailRecord record, Email_Base base) throws NoSuchProviderException, MessagingException, IOException {
      super(record, base);
      setSession(Session.getInstance(getProps(), new SmtpAuthenticator(base.getUserid(), base.getPwd())));
      transport = getSession().getTransport("smtp");
      transport.connect (base.getHost(), base.getPort(), base.getUserid(), base.getPwd());
   } // end-constructor
    
// ==========================================================================

   protected MimeMessage prepareHeader(String smtp_host, String from, String to, String subject) throws IOException, AddressException, MessagingException {
      MimeMessage msg = new MimeMessage(getSession());
        
      InternetAddress addr = new InternetAddress(to);
      msg.addRecipients(Message.RecipientType.TO,
      new InternetAddress[] {addr });
        
      InternetAddress from_addr = new InternetAddress(from);
      msg.setFrom(from_addr);
        
      msg.setSubject(subject);
        
      return msg;
   } // end-method
    
// --------------------------------------------------------------------------

   public void sendMail(ConduitHandler handler) throws IOException, AddressException, MessagingException {
      postToLog(handler, "Sending: [" + getSubject() + "]");
      MimeMessage msg = prepareHeader(getHost(), getFrom(), getTo(), getSubject());
      msg.setContent(getMessageBody(), "text/plain");
      try {
         transport.sendMessage(msg, msg.getAllRecipients());
      } catch (SendFailedException exc) {
         String tmpstr = exc.getMessage() + "\n" + exc.getInvalidAddresses();
         postToLog(handler, tmpstr);
      }
   } // end-method
    
// --------------------------------------------------------------------------

   public void sendMailWithAttachments(Vector attach, ConduitHandler handler) throws IOException, AddressException, MessagingException {
      Message msg = prepareHeader(getHost(), getFrom(), getTo(), getSubject());

      MimeMultipart mp = new MimeMultipart();
        
      MimeBodyPart text = new MimeBodyPart();
      text.setDisposition(Part.INLINE);
      text.setContent(getMessageBody(), "text/plain");
      mp.addBodyPart(text);
        
      for (int i = 0; i < attach.size(); i++) {
         MimeBodyPart file_part = new MimeBodyPart();
         File file = (File) attach.elementAt(i);
         FileDataSource fds = new FileDataSource(file);
         DataHandler dh = new DataHandler(fds);
         file_part.setFileName(file.getName());
         file_part.setDisposition(Part.ATTACHMENT);
         file_part.setDescription("Attached file: " + file.getName());
         file_part.setDataHandler(dh);
         mp.addBodyPart(file_part);
      }
        
      msg.setContent(mp);
      try {
         transport.send(msg);
      } catch (SendFailedException exc) {
         String tmpstr = exc.getMessage() + "\n" + exc.getInvalidAddresses();
         postToLog(handler, tmpstr);
      }
   } // end-method
    
// --------------------------------------------------------------------------

   public static void main(String args[]) throws Exception {
      // create some properties and get the default Session
      MimeMessage message = new MimeMessage(session);
        
      // create a message
      InternetAddress ia[] = new InternetAddress[1];
      ia[0] = new InternetAddress("webmaster@edingo.net", "Webmaster");
        
      message.setFrom(new InternetAddress("dingodave@edingo.net", "Dave Bartmess"));
      message.setRecipients(Message.RecipientType.TO, ia);
      message.setSubject("Hello World");
        
      MimeBodyPart mbp1 = new MimeBodyPart();
      mbp1.setText("Hello World!  This message was generated using JavaMail.");
        
      MimeMultipart mp1 = new MimeMultipart();
      mp1.addBodyPart(mbp1);
      message.setContent(mp1);
      Transport transport = session.getTransport("smtp");
      transport.connect(session.getProperty("mail.smtp.host"), Integer.parseInt(session.getProperty("mail.smtp.port")), session.getProperty("mail.smtp.user"), session.getProperty("mail.smtp.password"));

      try {
         transport.send(message);
      } catch (SendFailedException exc) {
         System.err.println(exc.getMessage());
         System.err.println(exc.getInvalidAddresses());
      }
   } // end-method
    
// --------------------------------------------------------------------------

   public boolean equals(SmtpMail obj) {
      if (obj instanceof SmtpMail &&
          this.getHost().equalsIgnoreCase(obj.getHost()) &&
          this.getPort() == obj.getPort() && 
          this.getUserid().equals(obj.getUserid()) &&
          this.getPwd().equals(obj.getPwd())) return true;

      return false;
   } // end-method

// --------------------------------------------------------------------------

   /** Getter for property session.
     * @return Value of property session.
     */
   public javax.mail.Session getSession() {
      if (session == null) {
         setSession(Session.getInstance(getProps(), new SmtpAuthenticator(getUserid(), getPwd())));
      }
      return session;
   } // end-method

// --------------------------------------------------------------------------

   /** Setter for property session.
     * Sets session from default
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

// ==========================================================================

} // end-class

