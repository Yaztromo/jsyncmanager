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
// $Id: SmtpMail.java,v 3.5 2004/07/14 04:31:15 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.Conduit.Email;

import java.io.*;
import java.util.*;
import javax.mail.*;
import javax.mail.internet.*;
import javax.activation.*;

import org.jSyncManager.API.Protocol.Util.StdApps.MailRecord;
import org.jSyncManager.API.Conduit.ConduitHandler;
import org.jSyncManager.API.Protocol.Util.ParseException;

// ==========================================================================

/** Class to implement sending of email via SMTP.
 * @author Dave BARTMESS &lt;dbartmess@jsyncmanager.org&gt;
 * <br>Last modified by: $Author: yaztromo $ on $Date: 2004/07/14 04:31:15 $.
 * @version $Revision: 3.5 $
 */
public class SmtpMail extends Email_Base {
   private static Session session = null;
   private static Transport transport = null;
   
   // ==========================================================================
   
   /** Creates a new instance of SmtpMail.
    */
   public SmtpMail() {
   } // end-constructor
   
   // --------------------------------------------------------------------------
   
   /** Creates a new instance of SmtpMail.
    * @param base Email Base object.
    * @throws NoSuchProviderException No such protocol provider.
    * @throws MessagingException Messaging system exception.
    */
   public SmtpMail(Email_Base base) throws NoSuchProviderException, MessagingException {
      super(base);
      setSession(Session.getInstance(getProps(), new SmtpAuthenticator(base.getUserid(), base.getPwd())));
      transport = getSession().getTransport("smtp");
      transport.connect(base.getHost(), base.getPort(), base.getUserid(), base.getPwd());
   } // end-constructor
   
   // --------------------------------------------------------------------------
   
   /** Creates a new instance of SmtpMail with given DLPRecord type, and Email Base type.
    * @param record MailRecord type.
    * @param base Email base object.
    * @throws NoSuchProviderException Unknown provider class.
    * @throws MessagingException Email Messaging exception.
    * @throws IOException IO Exception thrown when reading stream.
    */
   public SmtpMail(MailRecord record, Email_Base base) throws NoSuchProviderException, MessagingException, IOException, ParseException {
      super(record, base);
      setSession(Session.getInstance(getProps(), new SmtpAuthenticator(base.getUserid(), base.getPwd())));
      transport = getSession().getTransport("smtp");
      transport.connect(base.getHost(), base.getPort(), base.getUserid(), base.getPwd());
   } // end-constructor
   
   // ==========================================================================
   
   /** Creates a Mime type message.
    * @param smtp_host SMTP Host to connect to.
    * @param from IP Address and/or email URL for source account.
    * @param to IP Address and/or email URL for destination account.
    * @param subject Subject line of email.
    * @throws IOException Thrown when reading stream.
    * @throws AddressException Thrown when URL email address is incorrect.
    * @throws MessagingException Throw when a messaging error occurs.
    * @return Returns MimeMessage type.
    */
   protected MimeMessage prepareHeader(String smtp_host, String from, String to, String subject) throws IOException, AddressException, MessagingException {
      MimeMessage msg = new MimeMessage(getSession());
      
      System.err.println("TO: [" + to + "]");
      
      InternetAddress addr[] = InternetAddress.parse(parseAddressString(to));
//      msg.addRecipients(Message.RecipientType.TO, new InternetAddress[] {addr.parse(parseAddressString(to)) });
      msg.addRecipients(Message.RecipientType.TO, addr);
      
      InternetAddress from_addr = new InternetAddress(from);
      msg.setFrom(from_addr);
      
      msg.setSubject(subject);
      
      return msg;
   } // end-method
   
   // --------------------------------------------------------------------------
   
   /** Send email message through ConduitHandler
    * @param handler Conduit Handler handle.
    * @throws IOException Thrown if error in input stream.
    * @throws AddressException URL Address not usable.
    * @throws MessagingException Thrown if error occurs in messaging subsystem.
    */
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
   
   /** Sends a message with attachments.
    * @param attach Vector of attachments in MimeBodyPart format.
    * @param handler Conduit handler.
    * @throws IOException Thrown in case of stream I/O error.
    * @throws AddressException Thrown if URL Address is invalid.
    * @throws MessagingException Thrown in case of Messaging error.
    */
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
         Transport.send(msg);
      } catch (SendFailedException exc) {
         String tmpstr = exc.getMessage() + "\n" + exc.getInvalidAddresses();
         postToLog(handler, tmpstr);
      }
   } // end-method
   
   // --------------------------------------------------------------------------
   
   /** Main (test) function.
    * @param args No arguments necessary.
    * @throws Exception Thrown exceptions from test case.
    */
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
   
   /** Compare to another SmtpMail object.
    * @param obj SmtpMail object to compare this object against.
    * @return <b>true</b> if equal to given object, <b>false</b> otherwise.
    */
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
      SmtpMail.session = session;
   } // end-method
   
   // --------------------------------------------------------------------------
   
   /** Parse any InternetAddress strings to make sure no whitespace is included.
    * @return a String representation of this MailRecord.
    */
   protected String parseAddressString(String addr) {
      String tmpstr = null;
      if (addr !=null && addr.indexOf("\n") > -1) {
         tmpstr = addr;
         tmpstr = tmpstr.replace('\n', ',');
         tmpstr = tmpstr.replace('\t', ',');
      }
      return tmpstr;
   } // end-method
   
   // ==========================================================================
   
} // end-class

