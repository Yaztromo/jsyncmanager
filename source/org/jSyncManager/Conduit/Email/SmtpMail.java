package org.jSyncManager.Conduit.Email;

import java.io.*;
import java.util.*;

import javax.mail.*;
import javax.mail.internet.*;
import javax.activation.*;

import org.jSyncManager.API.Protocol.Util.StdApps.MailRecord;

public class SmtpMail extends Email_Base {
    private static Session session = null;
    private static Store store = null;
    
    public SmtpMail() {
        setSession(Session.getDefaultInstance(getProps()));
    }
    
    public SmtpMail(Email_Base base) throws NoSuchProviderException {
        super(base);
        setStore(getSession().getStore("smtp"));
    }
    
    public SmtpMail(MailRecord record, Email_Base base) throws NoSuchProviderException, IOException {
        super(record, base);
        setStore(getSession().getStore("smtp"));
    }
    
    protected Message prepareHeader(String smtp_host, String from, String to, String subject) throws IOException, AddressException, MessagingException {
        Message msg = new MimeMessage(getSession());
        
        
        InternetAddress addr = new InternetAddress(to);
        msg.addRecipients(Message.RecipientType.TO,
        new InternetAddress[] {addr });
        
        InternetAddress from_addr = new InternetAddress(from);
        msg.setFrom(from_addr);
        
        msg.setSubject(subject);
        
        return msg;
    }
    
    public void sendMail(String from, String to, String subject, String message) throws IOException, AddressException, MessagingException {
        Message msg = prepareHeader(getHost(), from, to, subject);
        msg.setContent(message, "text/plain");
        Transport.send(msg);
    }
    
    public void sendMailWithAttachments(String smtp_host, String from, String to, String subject, String message, Vector attach) throws IOException, AddressException, MessagingException {
        Message msg = prepareHeader(smtp_host, from, to, subject);

        MimeMultipart mp = new MimeMultipart();
        
        MimeBodyPart text = new MimeBodyPart();
        text.setDisposition(Part.INLINE);
        text.setContent(message, "text/plain");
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
        Transport.send(msg);
    }
    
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
        
//        MimeBodyPart mbp2 = new MimeBodyPart();
//        FileDataSource fds = new FileDataSource("e:\\development\\LostPasswordscript.zip");
//        mbp2.setDataHandler(new DataHandler(fds));
//        mbp2.setFileName(fds.getName());
        
        MimeMultipart mp1 = new MimeMultipart();
        mp1.addBodyPart(mbp1);
//        mp1.addBodyPart(mbp2);
        
        message.setContent(mp1);
        
        
        Transport transport = session.getTransport("smtp");
        transport.connect(session.getProperty("mail.smtp.host"), Integer.parseInt(session.getProperty("mail.smtp.port")), session.getProperty("mail.smtp.user"), session.getProperty("mail.smt.password"));
        try {
            transport.send(message);
        }
        catch (SendFailedException exc) {
            System.out.println(exc.getMessage());
            System.out.println(exc.getInvalidAddresses());
        }
    }
    
    public boolean equals(SmtpMail obj) {
        boolean retValue = false;
        
        if (obj instanceof SmtpMail &&
            this.getHost().equalsIgnoreCase(obj.getHost()) &&
            this.getPort() == obj.getPort() && 
            this.getUserid().equals(obj.getUserid()) &&
            this.getPwd().equals(obj.getPwd()));

        return retValue;
    }

    /** Getter for property store.
     * @return Value of property store.
     *
     */
    public javax.mail.Store getStore() throws NoSuchProviderException {
        if (store == null) {
            setStore();
        }
        return store;
    }
    
    /** Setter for property store.
     * Gets store from session
     *
     */
    public void setStore() throws NoSuchProviderException {
        setStore(getSession().getStore("pop3"));
    }
    
    /** Setter for property store.
     * @param store New value of property store.
     *
     */
    public void setStore(javax.mail.Store store) {
        this.store = store;
    }
    
    /** Getter for property session.
     * @return Value of property session.
     *
     */
    public javax.mail.Session getSession() {
        if (session == null) {
            setSession(Session.getDefaultInstance(getProps()));
        }
        return session;
    }

    /** Setter for property session.
     * Sets session from default
     *
     */
    public void setSession() {
        getSession();
    }
    
    /** Setter for property session.
     * @param session New value of property session.
     *
     */
    public void setSession(javax.mail.Session session) {
        this.session = session;
    }
}
