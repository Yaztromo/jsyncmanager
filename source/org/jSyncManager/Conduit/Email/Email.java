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
// $Id: Email.java,v 1.7 2003/05/02 19:24:43 dingodave Exp $
// --------------------------------------------------------------------------
package org.jSyncManager.Conduit.Email;

import org.jSyncManager.API.Conduit.*;
import org.jSyncManager.API.Protocol.*;
import org.jSyncManager.API.Protocol.Util.*;
import org.jSyncManager.API.Protocol.Util.StdApps.*;
import org.jSyncManager.API.Threads.Synchronizer;
import org.jSyncManager.API.Tools.UnsignedByte;

import java.io.*;
import java.awt.*;
import javax.swing.*;
import javax.swing.border.*;
import java.util.*;

import javax.mail.*;
import javax.mail.internet.*;

// ==========================================================================

/** This jConduit simply dumps the contents of the standard Palm application
 * databases to nicely formatted text files in the users home directory.
 * @author David Bartmess &lt;dingodave@edingo.net&gt;
 * <br> Last modified by: $Author: dingodave $.
 * @version $Revision: 1.7 $
 */

public class Email extends AbstractConduit {
    public static final String PROP_FILENAME = "jsync_email.properties";
    public static final String DBNAME = "MailDB";
    public static final String DUMP_DIRNAME = "Email";
    protected transient Properties config = null;
    
    protected transient HashMap map = null;
    
    protected transient ConduitHandler conduitHdlr = null;
    protected transient ConnectionsPanel configPanel = null;
    
    protected transient Vector emailConns = null;  // Vector of ALL email connections in database
    protected transient Vector vEmails = null;  // Vector of ALL emails in database
    
    protected transient byte outbox = -1;   // outbox category id
    protected transient byte inbox = -1;    // inbox category id
    protected transient byte sent = -1; // sent category id
    
// ==========================================================================

    /** Creates a new instance of Email */
    public Email() throws javax.mail.MessagingException, javax.mail.NoSuchProviderException, IOException {
        super();
    }
    
// ==========================================================================

    protected JPanel constructConfigPanel() {
        if (configPanel == null) {
            configPanel = new ConnectionsPanel();
        }
        
        return configPanel;
    }
    
// --------------------------------------------------------------------------

    protected String getResourceBundleName() {
        return "org.jSyncManager.Conduit.Resources.Text.EmailConduitResources";
    }
    
// --------------------------------------------------------------------------

    /** This method is called when this jConduit is given the opportunity to synchronize.
     * @param conduitHandler he handle to the active ConduitHandler to use for synchronization.
     * @exception NotConnectedException thrown if the connection to the Palm is lost.
     */
    
    public void startSync(ConduitHandler conduitHandler, DLPUserInfo user) throws NotConnectedException {
        MailAppBlock mailAppBlock=null;
        MailRecord mailRec=null;
        byte dbHandle=0;
        int pos;
        StringWriter sw=new StringWriter();
        PrintWriter pw=new PrintWriter(sw, true);
        String propname = Synchronizer.getHomeDirectory()+System.getProperty("file.separator")+PROP_FILENAME;
        Email_Base smtpbase = null;
        Email_Base popbase = null;

        emailConns = getConfigPanel().getConns();
        if (emailConns == null || emailConns.size() == 0) {
            conduitHandler.postToLog("No connections are established, please create connections in the Configuration panel\n");
        }

        conduitHdlr = conduitHandler;

        // Attempt to open Connection properties file. If it fails, 
        // return immediately after closing down, because no email can be sent or retrieved
        try {
            getConfig().load(new FileInputStream(propname));
        }
        catch (java.io.FileNotFoundException exc) {
            conduitHdlr.postToLog("No Connection Properties file found:\n\t" + propname + "\n");
            try {
                conduitHdlr.closeDatabase(dbHandle);
                pw.close();
                sw.close();
            } catch (Exception e1) {
               if (e1 instanceof NotConnectedException) throw (NotConnectedException)e1;
               // Ignore if its anything else.
            }
            return;
        }
        catch (java.io.IOException exc) {
            conduitHdlr.postToLog("Error opening " + propname + "\n" + exc.toString());
            try {
                conduitHdlr.closeDatabase(dbHandle);
                pw.close();
                sw.close();
            } catch (Exception e1) {
               if (e1 instanceof NotConnectedException) throw (NotConnectedException)e1;
               // Ignore if its anything else.
            }
            return;
        }
        
        // Get all MailRec records from database, and prepare to process
        try {
            mailRec=null;
            conduitHdlr.postToLog("\n");
            
            byte mode=(byte)DLPDatabase.READ_MODE|DLPDatabase.WRITE_MODE|DLPDatabase.EXCLUSIVE_MODE;
            
            dbHandle=conduitHdlr.openDatabase(DBNAME, mode);
            conduitHdlr.openConduit();
            
            int count=conduitHdlr.getOpenDatabaseInfo(dbHandle);
            conduitHdlr.postToLog(DBNAME + " Database claims "+count+" records:");
            
            DLPBlock appBlock=conduitHdlr.getApplicationBlock(dbHandle);
            
            mailAppBlock=new MailAppBlock(appBlock);

            CategoryInfo mailcats[] = mailAppBlock.getCategories();
            int outbox_no = 0;
            int inbox_no = 0;
            int sent_no = 0;
            for (int i = 0; i < mailAppBlock.getNumCategories(); i++) {
                if (mailcats[i].getCategoryName().equalsIgnoreCase("outbox")) {
                    outbox = mailcats[i].getCategoryID();
                    outbox_no++;
                }
                if (mailcats[i].getCategoryName().equalsIgnoreCase("inbox")) {
                    inbox = mailcats[i].getCategoryID();
                    inbox_no++;
                }
                if (mailcats[i].getCategoryName().equalsIgnoreCase("filed")) {
                    sent = mailcats[i].getCategoryID();
                    sent_no++;
                }
            }
            
            conduitHdlr.postToLog("OUTBOX: "+outbox_no+" records:");
            conduitHdlr.postToLog("INBOX: "+inbox_no+" records:");
            conduitHdlr.postToLog("SENT: "+sent_no+" records:");

            // Fetch all email
            Vector inboxEmails = new Vector(1,1);
            
            readMap();

            for (int i = 0; i < getEmail_connections().size(); i++) {
                if (getEmail_connections().elementAt(i) instanceof SmtpMail) {
                    try {
                        smtpbase = (SmtpMail)getEmail_connections().elementAt(i);
                    }
                    catch (NoSuchProviderException exc) {
                        conduitHdlr.postToLog("Unable to reconcile POP3 Provider. Please make sure you have mail.jar installed correctly\n" + exc.getMessage() + "\n");
                    }
                    catch (MessagingException exc) {
                        conduitHdlr.postToLog("Unable to send email to " + ((PopMail)getEmailConns().elementAt(i)).getHost() + ". Please make sure your connection parameters are correct\n" + exc.getMessage() + "\n");
                    }
                    catch (IOException exc) {
                        conduitHdlr.postToLog("Unable to write file" + exc.getMessage() + "\n");
                    }
                    break;
                }
            }
            
            // First, send all email pending in OUTBOX
            for(int i=0;i<count;i++) {
                try {
                    mailRec = new MailRecord(conduitHdlr.readNextModifiedRecordInCategory(dbHandle, outbox));
                }
                catch (ConduitHandlerException exc) {
                    if (exc.getDlpException().getErrorCode() ==  DLP_Packet.ERR_NOT_FOUND) {
                        break;
                    }
                    else {
                        throw(exc);
                    }
                }
                if (mailRec.getCategory() == outbox) {
                    if (!mailRec.checkAttribute(DLPRecord.DELETED)) {
                        conduitHdlr.startTickles();
                        SmtpMail tmp = new SmtpMail(mailRec, smtpbase);
                        tmp.sendMail();
                        conduitHdlr.stopTickles();
                        tmp.setCategory(sent);
                        int newID = conduitHdlr.writeRecord(dbHandle, DLPRecord.DIRTY, (DLPRecord)tmp);
                    }
                }
            }
            
            for (int i = 0; i < getEmail_connections().size(); i++) {
                if (getEmail_connections().elementAt(i) instanceof PopMail) {
                    try {
                        popbase = (PopMail)getEmail_connections().elementAt(i);
                        conduitHdlr.startTickles();
                        Vector tmpvec = new Vector(1,1);
                        tmpvec.addAll(((PopMail)getEmail_connections().elementAt(i)).fetch());
                        for (int k = 0; k < tmpvec.size(); k++) {
                            PopMail tmpmail = new PopMail((MailRecord)tmpvec.elementAt(k), popbase);
                            //tmpmail.setAttributes(DLPRecord.DIRTY);
                            Vector msgs = tmpmail.getMsgs();
                            if (tmpmail.getMsgs().size() > 0 && !exists(((MimeMessage)tmpmail.getMsgs().elementAt(k)).getMessageID())) {
                                int newID = conduitHdlr.writeRecord(dbHandle, DLPRecord.DIRTY, (DLPRecord)tmpmail);
                                getMap().put(Integer.toString(newID), ((MimeMessage)tmpmail.getMsgs().elementAt(k)).getMessageID());
                            }
                        }
                        conduitHdlr.stopTickles();
                    }
                    catch (NoSuchProviderException exc) {
                        conduitHdlr.postToLog("Unable to reconcile POP3 Provider. Please make sure you have mail.jar installed correctly\n" + exc.getMessage() + "\n");
                    }
                    catch (MessagingException exc) {
                        conduitHdlr.postToLog("Unable to send email to " + ((PopMail)getEmailConns().elementAt(i)).getHost() + ". Please make sure your connection parameters are correct\n" + exc.getMessage() + "\n");
                    }
                    catch (IOException exc) {
                        conduitHdlr.postToLog("Unable to write file" + exc.getMessage() + "\n");
                    }
                }
            }

            conduitHdlr.resetRecordIndex(dbHandle);
            for (int del = 0; del < conduitHdlr.getOpenDatabaseInfo(dbHandle); del++) {
                mailRec = new MailRecord(conduitHdlr.readRecordByIndex(dbHandle, (char)del));
                boolean deleted = mailRec.checkAttribute(DLPRecord.DELETED);
                boolean contained = map.containsKey(Integer.toString(mailRec.getRecordID()));
                if (mailRec.checkAttribute(DLPRecord.DELETED) && map.containsKey(Integer.toString(mailRec.getRecordID()))) {
                    map.remove(Integer.toString(mailRec.getRecordID()));
                }
            }
            writeMap();
            
            conduitHdlr.cleanupDatabase(dbHandle);
            
            conduitHdlr.closeDatabase(dbHandle);
        } catch (ConduitHandlerException e) {
            conduitHdlr.postToLog("\nEmail 1> Caught exception: "+e.toString());
            if (mailRec!=null) {
                conduitHdlr.postToLog("Failed on record: \n"+mailRec.toString()+"\n");
                conduitHdlr.postToLog("Record size: "+mailRec.getData().length+"\n\n");
                e.printStackTrace();
            }
            try {
                conduitHdlr.closeDatabase(dbHandle);
            } catch (Exception e1) {
               if (e1 instanceof NotConnectedException) throw (NotConnectedException)e1;
               // Ignore if its anything else.
            }
        } catch (Throwable e) {
            if (e instanceof NotConnectedException) throw (NotConnectedException)e;
            e.printStackTrace(pw);
            conduitHdlr.postToLog("\nEmail 2>Caught exception: "+e.toString());
            conduitHdlr.postToLog(sw.toString());
            if (mailRec!=null) {
                conduitHdlr.postToLog("Failed on record: \n"+mailRec.toString()+"\n");
                conduitHdlr.postToLog("Record size: "+mailRec.getData().length+"\n\n");
                e.printStackTrace();
            }
            try {
                conduitHdlr.closeDatabase(dbHandle);
            } catch (Exception e1) {
               if (e1 instanceof NotConnectedException) throw (NotConnectedException)e1;
               // Ignore if anything else
            }
        }
        
        try {
            pw.close();
            sw.close();
        } /* endtry */
        catch (Exception e) {
            // Ignore.
        } /* endcatch */
    } // end-method

// --------------------------------------------------------------------------

    protected void fetch(ConduitHandler handler) throws javax.mail.NoSuchProviderException, MessagingException, IOException {
        Vector tmpvec = new Vector(1,1);
        for (int i = 0; i < getEmailConns().size(); i++) {
            if (getEmailConns().elementAt(i) instanceof PopMail) {
                try {
                    tmpvec.addAll(((PopMail)getEmailConns().elementAt(i)).fetch());
                }
                catch (NoSuchProviderException exc) {
                    handler.postToLog("\n******\nUnable to reconcile POP3 Provider. Please make sure you have mail.jar installed correctly\n" + exc.getMessage() + "\n******\n");
                }
                catch (MessagingException exc) {
                    handler.postToLog("\n******\nUnable to fetch email from " + ((PopMail)getEmailConns().elementAt(i)).getHost() + ". Please make sure your connection parameters are correct\n" + exc.getMessage() + "\n******\n");
                }
                catch (IOException exc) {
                    handler.postToLog("\n******\nUnable to write file" + exc.getMessage() + "\n******\n");
                }
            }
        }

        for (int j = 0; j < tmpvec.size(); j++) {
            PopMail tmpmail = (PopMail)tmpvec.elementAt(j);
            handler.postToLog("NEW MESSAGE:");
            handler.postToLog("To: " + tmpmail.getTo());
            handler.postToLog("Date:" + tmpmail.getTime().toString());
            handler.postToLog("Subject:" + tmpmail.getSubject());
            handler.postToLog("ReplyTo: " + tmpmail.getReplyTo());
            handler.postToLog("Body: " + tmpmail.getMessageBody());
        }
    }
    
    // --------------------------------------------------------------------------
    
    protected Vector getEmail_connections() throws javax.mail.MessagingException, javax.mail.NoSuchProviderException, IOException {
        String name = Synchronizer.getHomeDirectory() + System.getProperty("file.separator") + PROP_FILENAME;
        if (getEmailConns().size() <= 0) {
            try {
                getConfig().load(new java.io.FileInputStream(name));
            }
            catch (FileNotFoundException exc) {
                System.err.println("No Connection Properties file found:\n\t" + name + "\n");
                return new Vector(1,1);
            }

            int count = 0;
            try {
                count = Integer.parseInt(getConfig().getProperty("connection.count"));
            }
            catch (NumberFormatException exc) {
                count = 0;
            }
            for (int i = 0; i < count; i++) {
                String type = getConfig().getProperty("conntype." + i);
                if (type.equals("pop3")) {
                    PopMail pop = new PopMail(
                        new Email_Base(getConfig().getProperty("name." + i), 
                                        getConfig().getProperty("host." + i), 
                                        getConfig().getProperty("port." + i), 
                                        getConfig().getProperty("userid." + i), 
                                        getConfig().getProperty("pwd." + i),
                                        getConfig().getProperty("from." + i)));
                    addEmail_connection(pop);
                }
                else if (type.equals("smtp")) {
                    SmtpMail smtp = new SmtpMail(
                        new Email_Base(getConfig().getProperty("name." + i), 
                                        getConfig().getProperty("host." + i), 
                                        getConfig().getProperty("port." + i), 
                                        getConfig().getProperty("userid." + i), 
                                        getConfig().getProperty("pwd." + i),
                                        getConfig().getProperty("from." + i)));
                    
                    addEmail_connection(smtp);
                }
                else {
                    System.err.println("Invalid connection type in properties file");
                }
            }
        }
        
        return getEmailConns();
    }
    
// --------------------------------------------------------------------------

    /** Setter for property email_connections.
     * @param email_connections New value of property email_connections.
     *
     */
    public void setEmail_connections(java.util.Vector email_connections) {
        setEmailConns(email_connections);
    }

// --------------------------------------------------------------------------

    /** Setter for property email_connections.
     * @param email_connections New value of property email_connections.
     *
     */
    public void addEmail_connection(Email_Base email) {
        getEmailConns().addElement(email);
    }
    
// --------------------------------------------------------------------------

    /** Getter for property inbox.
     * @return Value of property inbox.
     *
     */
    public byte getInbox() {
        return inbox;
    }
    
// --------------------------------------------------------------------------

    /** Setter for property inbox.
     * @param inbox New value of property inbox.
     *
     */
    public void setInbox(byte inbox) {
        this.inbox = inbox;
    }
    
// --------------------------------------------------------------------------

    /** Getter for property outbox.
     * @return Value of property outbox.
     *
     */
    public byte getOutbox() {
        return outbox;
    }
    
// --------------------------------------------------------------------------

    /** Setter for property outbox.
     * @param outbox New value of property outbox.
     *
     */
    public void setOutbox(byte outbox) {
        this.outbox = outbox;
    }
    
// --------------------------------------------------------------------------

    /** Getter for property sent.
     * @return Value of property sent.
     *
     */
    public byte getSent() {
        return sent;
    }
    
// --------------------------------------------------------------------------

    /** Setter for property sent.
     * @param sent New value of property sent.
     *
     */
    public void setSent(byte sent) {
        this.sent = sent;
    }
    
// --------------------------------------------------------------------------

    /** Getter for property configPanel.
     * @return Value of property configPanel.
     *
     */
    public ConnectionsPanel getConfigPanel() {
        return configPanel;
    }
    
// --------------------------------------------------------------------------

    /** Setter for property configPanel.
     * @param configPanel New value of property configPanel.
     *
     */
    public void setConfigPanel(ConnectionsPanel configPanel) {
        this.configPanel = configPanel;
    }
    
// --------------------------------------------------------------------------

    /** Getter for property emailConns.
     * @return Value of property emailConns.
     *
     */
    public java.util.Vector getEmailConns() {
        if (emailConns == null) {
            emailConns = new Vector(1,1);
        }
        return emailConns;
    }
    
// --------------------------------------------------------------------------

    /** Setter for property emailConns.
     * @param emailConns New value of property emailConns.
     *
     */
    public void setEmailConns(java.util.Vector emailConns) {
        this.emailConns = emailConns;
    }
    
// --------------------------------------------------------------------------

    /** Getter for property config.
     * @return Value of property config.
     *
     */
    public java.util.Properties getConfig() {
        if (config == null) {
            config = new Properties();
        }
        return config;
    }
    
// --------------------------------------------------------------------------

    /** Setter for property config.
     * @param config New value of property config.
     *
     */
    public void setConfig(java.util.Properties config) {
        this.config = config;
    }
    
// --------------------------------------------------------------------------

    /** Getter for property vEmails.
     * @return Value of property vEmails.
     *
     */
    public java.util.Vector getVEmails() {
        if (vEmails == null) {
            vEmails = new Vector(1,1);
        }
        return vEmails;
    }
    
// --------------------------------------------------------------------------

    /** Setter for property vEmails.
     * @param vEmails New value of property vEmails.
     *
     */
    public void setVEmails(java.util.Vector vEmails) {
        this.vEmails = vEmails;
    }

// --------------------------------------------------------------------------

    public void readMap() throws java.io.IOException {
        String name = Synchronizer.getHomeDirectory()+System.getProperty("file.separator")+DUMP_DIRNAME+System.getProperty("file.separator")+"Inbox.ndx";
        try {
            ObjectInputStream input = new ObjectInputStream(new FileInputStream(name));
            map = (HashMap)input.readObject();
        }
        catch (java.io.FileNotFoundException exc) {
            map = new HashMap(1);
        }
        catch (ClassNotFoundException exc) {
            conduitHdlr.postToLog("Email.readMap(): " + exc.getMessage());
            System.err.println("Email.readMap(): Class Not Found:\n");
            exc.printStackTrace(System.err);
        }
    }
    
// --------------------------------------------------------------------------

    public void writeMap() throws java.io.IOException {
        String filepath = Synchronizer.getHomeDirectory()+System.getProperty("file.separator")+DUMP_DIRNAME+System.getProperty("file.separator");
        String filename = "Inbox.ndx";
        try {
            File tmpdir = new File(filepath);
            if (!tmpdir.exists()) {
                tmpdir.mkdirs();
            }
            ObjectOutputStream output = new ObjectOutputStream(new FileOutputStream(filepath + filename));
            output.writeObject(map);
        }
        catch (FileNotFoundException exc) {
            System.err.println(exc.getMessage());
        }
    }
    
// --------------------------------------------------------------------------

    public boolean exists(String msgid) {
        return getMap().containsValue(msgid);
    }
    
// --------------------------------------------------------------------------

    /** Getter for property map.
     * @return Value of property map.
     *
     */
    public java.util.HashMap getMap() {
        if (map == null) {
            map = new HashMap(1);
        }
        return map;
    }
    
// --------------------------------------------------------------------------

    /** Setter for property map.
     * @param map New value of property map.
     *
     */
    public void setMap(java.util.HashMap map) {
        this.map = map;
    }
    
// ==========================================================================

}
