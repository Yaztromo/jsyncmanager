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
// $Id: Email.java,v 3.0001 2003/10/29 19:39:17 yaztromo Exp $
// --------------------------------------------------------------------------
package org.jSyncManager.Conduit.Email;

import org.jSyncManager.API.Conduit.*;
import org.jSyncManager.API.Protocol.*;
import org.jSyncManager.API.Protocol.Util.*;
import org.jSyncManager.API.Protocol.Util.StdApps.*;
import org.jSyncManager.API.Threads.Synchronizer;

import java.io.*;
import java.awt.*;
import javax.swing.*;
import javax.swing.border.*;
import java.util.*;

import javax.mail.*;
import javax.mail.internet.*;

// ==========================================================================

/** The Email jConduit class.
  * This jConduit simply dumps the contents of the standard Palm application
  * databases to nicely formatted text files in the users home directory.
  * @author David Bartmess &lt;dingodave@edingo.net&gt;
  * <br> Last modified by: $Author: yaztromo $.
  * @version $Revision: 3.0001 $
  */
public final class Email extends AbstractConduit {
   /** Properties file name.                          */
   public static final String PROP_FILENAME = "jsync_email.properties";

   /** Database name.                                 */
   public static final String DBNAME = "MailDB";

   /** Name of directory to place output into.        */
   public static final String DUMP_DIRNAME = "Email";

   /** Configuration properties object.               */
   private transient Properties config = null;
    
   /** Hashmap of message IDs.                        */
   private transient HashMap map = null;
    
   /** Connections Panel object.                      */
   private transient ConnectionsPanel configPanel = null;
    
   /** Vector of ALL email connections in database.   */
   private transient Vector emailConns = null;

   /** Vector of ALL emails in database.              */
   private transient Vector vEmails = null;
    
   /** Outbox category id.                            */
   private transient byte outbox = -1;

   /** Inbox category id.                             */   
   private transient byte inbox = -1;

   /** Sent category id.                              */   
   private transient byte sent = -1;

   private static final long serialVersionUID = 5668195204890920577L;

   private transient ConduitHandler handler = null;
    
// ==========================================================================

   /** Creates a new instance of Email.
     * @throws MessagingException Messaging Exception.
     * @throws NoSuchProviderException Invalid or missing Provider.
     * @throws IOException I/O Exception in stream output.
     */
   public Email() throws javax.mail.MessagingException, javax.mail.NoSuchProviderException, IOException {
      super();
   } // end-constructor
    
// ==========================================================================

   /** Create and return the Configuration Panel for this class.
     * @return Returns the Configuration Panel object.
     */   
   protected JPanel constructConfigPanel() {
      if (configPanel == null) {
         configPanel = new ConnectionsPanel();
      }
        
      return configPanel;
   } // end-method
    
// --------------------------------------------------------------------------

   /** Retrieve resource bundle file name.
     * @return Returns the name of the resource bundle file.
     */   
   protected String getResourceBundleName() {
      return "org.jSyncManager.Conduit.Resources.Text.EmailConduitResources";
   } // end-method
    
// --------------------------------------------------------------------------

   /** This method is called when this jConduit is given the opportunity to synchronize.
     * @param user DLP User Info block.
     * @param conduitHandler he handle to the active ConduitHandler to use for synchronization.
     * @exception NotConnectedException thrown if the connection to the Palm is lost.
     */
   public void startSync(ConduitHandler conduitHandler, DLPUserInfo user) throws NotConnectedException {
      MailAppBlock mailAppBlock=null;
      MailRecord mailRec=null;
      byte dbHandle=0;
      StringWriter sw=new StringWriter();
      PrintWriter pw=new PrintWriter(sw, true);
      String propname = Synchronizer.getHomeDirectory()+System.getProperty("file.separator")+PROP_FILENAME;
      Email_Base smtpbase = null;
      Email_Base popbase = null;

      setHandler(conduitHandler);

      emailConns = getConfigPanel().getConns();
      if (emailConns == null || emailConns.size() == 0) {
         getHandler().postToLog("No connections are established, please create connections in the Configuration panel\n");
      }

      // Attempt to open Connection properties file. If it fails, 
      // return immediately after closing down, because no email can be sent or retrieved
      try {
         getConfig().load(new FileInputStream(propname));
      } catch (java.io.FileNotFoundException exc) {
         getHandler().postToLog("No Connection Properties file found:\n\t" + propname + "\n");
         try {
            getHandler().closeDatabase(dbHandle);
            pw.close();
            sw.close();
         } catch (Exception e1) {
           if (e1 instanceof NotConnectedException) throw (NotConnectedException)e1;
           // Ignore if its anything else.
         }
         return;
      } catch (java.io.IOException exc) {
         getHandler().postToLog("Error opening " + propname + "\n" + exc.toString());
         try {
            getHandler().closeDatabase(dbHandle);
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
         getHandler().postToLog("\n");
            
         byte mode=(byte)DLPDatabase.READ_MODE|DLPDatabase.WRITE_MODE|DLPDatabase.EXCLUSIVE_MODE;
            
         dbHandle=getHandler().openDatabase(DBNAME, mode);
         getHandler().openConduit();
            
         int count=getHandler().getOpenDatabaseInfo(dbHandle);
         getHandler().postToLog(DBNAME + " Database claims "+count+" records:");
            
         DLPBlock appBlock=getHandler().getApplicationBlock(dbHandle);
            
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
            
         getHandler().postToLog("OUTBOX: "+outbox_no+" records:");
         getHandler().postToLog("INBOX: "+inbox_no+" records:");
         getHandler().postToLog("SENT: "+sent_no+" records:");

         readMap();

         for (int i = 0; i < getEmail_connections(getHandler()).size(); i++) {
            if (getEmail_connections(getHandler()).elementAt(i) instanceof SmtpMail) {
               try {
                  smtpbase = (SmtpMail)getEmail_connections(getHandler()).elementAt(i);
               } catch (NoSuchProviderException exc) {
                  getHandler().postToLog("Unable to reconcile POP3 Provider. Please make sure you have mail.jar installed correctly\n" + exc.getMessage() + "\n");
               } catch (MessagingException exc) {
                  getHandler().postToLog("Unable to send email to " + ((PopMail)getEmailConns().elementAt(i)).getHost() + ". Please make sure your connection parameters are correct\n" + exc.getMessage() + "\n");
               } catch (IOException exc) {
                  getHandler().postToLog("Unable to write file" + exc.getMessage() + "\n");
               }
               break;
            }
         }
            
         // First, send all email pending in OUTBOX
         for(int i=0;i<count;i++) {
            try {
               mailRec = new MailRecord(getHandler().readNextModifiedRecordInCategory(dbHandle, outbox));
            } catch (ConduitHandlerException exc) {
               if (exc.getDlpException().getErrorCode() ==  DLP_Packet.ERR_NOT_FOUND) {
                  break;
               } else {
                  throw(exc);
               }
            }
            if (mailRec.getCategory() == outbox) {
               if (!mailRec.checkAttribute(DLPRecord.DELETED)) {
                  getHandler().startTickles();
                  SmtpMail tmp = new SmtpMail(mailRec, smtpbase);
                  tmp.sendMail(getHandler());
                  getHandler().stopTickles();
                  tmp.setCategory(sent);
                  getHandler().writeRecord(dbHandle, DLPRecord.DIRTY, (DLPRecord)tmp);
               }
            }
         }
            
         for (int i = 0; i < getEmail_connections(getHandler()).size(); i++) {
            if (getEmail_connections(getHandler()).elementAt(i) instanceof PopMail) {
               try {
                  popbase = (PopMail)getEmail_connections(getHandler()).elementAt(i);
                  getHandler().startTickles();
                  Vector tmpvec = new Vector(1,1);
                  tmpvec.addAll(((PopMail)getEmail_connections(getHandler()).elementAt(i)).fetch(getHandler()));
                  for (int k = 0; k < tmpvec.size(); k++) {
                     PopMail tmpmail = new PopMail((MailRecord)tmpvec.elementAt(k), popbase);
                     //tmpmail.setAttributes(DLPRecord.DIRTY);
                     Vector msgs = tmpmail.getMsgs();
                     if (msgs.size() > 0 && !exists(((MimeMessage)msgs.elementAt(k)).getMessageID())) {
                        int newID = getHandler().writeRecord(dbHandle, DLPRecord.DIRTY, (DLPRecord)tmpmail);
                        getMap().put(Integer.toString(newID), ((MimeMessage)msgs.elementAt(k)).getMessageID());
                     }
                  }
                  getHandler().stopTickles();
               } catch (NoSuchProviderException exc) {
                  getHandler().postToLog("Unable to reconcile POP3 Provider. Please make sure you have mail.jar installed correctly\n" + exc.getMessage() + "\n");
               } catch (MessagingException exc) {
                  getHandler().postToLog("Unable to send email to " + ((PopMail)getEmailConns().elementAt(i)).getHost() + ". Please make sure your connection parameters are correct\n" + exc.getMessage() + "\n");
               } catch (IOException exc) {
                  getHandler().postToLog("Unable to write file" + exc.getMessage() + "\n");
               }
            }
         }

         getHandler().resetRecordIndex(dbHandle);
         for (int del = 0; del < getHandler().getOpenDatabaseInfo(dbHandle); del++) {
            mailRec = new MailRecord(getHandler().readRecordByIndex(dbHandle, (char)del));
            if (mailRec.checkAttribute(DLPRecord.DELETED) && map.containsKey(Integer.toString(mailRec.getRecordID()))) {
               map.remove(Integer.toString(mailRec.getRecordID()));
            }
         }
         writeMap();
            
         getHandler().cleanupDatabase(dbHandle);
            
         getHandler().closeDatabase(dbHandle);
      } catch (ConduitHandlerException e) {
         getHandler().postToLog("\nEmail 1> Caught exception: "+e.toString());
         if (mailRec!=null) {
            getHandler().postToLog("Failed on record: \n"+mailRec.toString()+"\n");
            getHandler().postToLog("Record size: "+mailRec.getData().length+"\n\n");
            e.printStackTrace();
         }
         try {
            getHandler().closeDatabase(dbHandle);
         } catch (Exception e1) {
           if (e1 instanceof NotConnectedException) throw (NotConnectedException)e1;
           // Ignore if its anything else.
         }
      } catch (Throwable e) {
         if (e instanceof NotConnectedException) throw (NotConnectedException)e;
         e.printStackTrace(pw);
         getHandler().postToLog("\nEmail 2>Caught exception: "+e.toString());
         getHandler().postToLog(sw.toString());
         if (mailRec!=null) {
            getHandler().postToLog("Failed on record: \n"+mailRec.toString()+"\n");
            getHandler().postToLog("Record size: "+mailRec.getData().length+"\n\n");
            e.printStackTrace();
         }
         try {
            getHandler().closeDatabase(dbHandle);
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

      setHandler(null);
   } // end-method

// --------------------------------------------------------------------------

   /** Fetch all pending email from connections.
     * @param handler Conduit handler for logging.
     * @throws NoSuchProviderException Invalid provider.
     * @throws MessagingException Errors occured in message processing.
     * @throws IOException I/O Errors occurred in stream processing.
     */   
   private void fetch(ConduitHandler handler) throws javax.mail.NoSuchProviderException, MessagingException, IOException {
      Vector tmpvec = new Vector(1,1);
      for (int i = 0; i < getEmailConns().size(); i++) {
         if (getEmailConns().elementAt(i) instanceof PopMail) {
            try {
               tmpvec.addAll(((PopMail)getEmailConns().elementAt(i)).fetch(getHandler()));
            } catch (NoSuchProviderException exc) {
               handler.postToLog("\n******\nUnable to reconcile POP3 Provider. Please make sure you have mail.jar installed correctly\n" + exc.getMessage() + "\n******\n");
            } catch (MessagingException exc) {
               handler.postToLog("\n******\nUnable to fetch email from " + ((PopMail)getEmailConns().elementAt(i)).getHost() + ". Please make sure your connection parameters are correct\n" + exc.getMessage() + "\n******\n");
            } catch (IOException exc) {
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
   } // end-method
    
// --------------------------------------------------------------------------
    
   /** Retrieve email connections from properties file.
     * @param handler Conduit handler for logging.
     * @throws MessagingException Messaging error.
     * @throws NoSuchProviderException Invalid or missing provider.
     * @throws IOException I/O error in stream output.
     * @return Vector of EmailBase types.
     */   
   private Vector getEmail_connections(ConduitHandler handler) throws javax.mail.MessagingException, javax.mail.NoSuchProviderException, IOException {
      String name = Synchronizer.getHomeDirectory() + System.getProperty("file.separator") + PROP_FILENAME;
      if (getEmailConns().size() <= 0) {
         try {
            getConfig().load(new java.io.FileInputStream(name));
         } catch (FileNotFoundException exc) {
            handler.postToLog("No Connection Properties file found:\n\t" + name + "\n");
            return new Vector(1,1);
         }

         int count = 0;
         try {
            count = Integer.parseInt(getConfig().getProperty("connection.count"));
         } catch (NumberFormatException exc) {
            count = 0;
         }
         for (int i = 0; i < count; i++) {
            String type = getConfig().getProperty("conntype." + i);
            if (type.equals("pop3")) {
               PopMail pop = new PopMail(
                  new Email_Base(handler,
                                 getConfig().getProperty("name." + i), 
                                 getConfig().getProperty("host." + i), 
                                 getConfig().getProperty("port." + i), 
                                 getConfig().getProperty("userid." + i), 
                                 getConfig().getProperty("pwd." + i),
                                 getConfig().getProperty("from." + i)));
               addEmail_connection(pop);
            } else if (type.equals("smtp")) {
               SmtpMail smtp = new SmtpMail(
                  new Email_Base(handler,
                                 getConfig().getProperty("name." + i), 
                                 getConfig().getProperty("host." + i), 
                                 getConfig().getProperty("port." + i), 
                                 getConfig().getProperty("userid." + i), 
                                 getConfig().getProperty("pwd." + i),
                                 getConfig().getProperty("from." + i)));
                    
               addEmail_connection(smtp);
            } else {
               System.err.println("Invalid connection type in properties file");
            }
         }
      }
      return getEmailConns();
   } // end-method
    
// --------------------------------------------------------------------------

   /** Setter for property email_connections.
     * @param email_connections New value of property email_connections.
     */
   public void setEmail_connections(java.util.Vector email_connections) {
      setEmailConns(email_connections);
   } // end-method

// --------------------------------------------------------------------------

   /** Setter for property email_connections.
     * @param email New value of property email_connections.
     */
   public void addEmail_connection(Email_Base email) {
      getEmailConns().addElement(email);
   } // end-method
    
// --------------------------------------------------------------------------

   /** Getter for property inbox.
     * @return Value of property inbox.
     */
   public byte getInbox() {
      return inbox;
   } // end-method
    
// --------------------------------------------------------------------------

   /** Setter for property inbox.
     * @param inbox New value of property inbox.
     */
   public void setInbox(byte inbox) {
      this.inbox = inbox;
   } // end-method
    
// --------------------------------------------------------------------------

   /** Getter for property outbox.
     * @return Value of property outbox.
     */
   public byte getOutbox() {
      return outbox;
   } // end-method
    
// --------------------------------------------------------------------------

   /** Setter for property outbox.
     * @param outbox New value of property outbox.
     */
   public void setOutbox(byte outbox) {
      this.outbox = outbox;
   } // end-method
    
// --------------------------------------------------------------------------

   /** Getter for property sent.
     * @return Value of property sent.
     */
   public byte getSent() {
      return sent;
   } // end-method
    
// --------------------------------------------------------------------------

   /** Setter for property sent.
     * @param sent New value of property sent.
     */
   public void setSent(byte sent) {
      this.sent = sent;
   } // end-method
    
// --------------------------------------------------------------------------

   /** Getter for property configPanel.
     * @return Value of property configPanel.
     */
   public ConnectionsPanel getConfigPanel() {
      return configPanel;
   } // end-method
    
// --------------------------------------------------------------------------

   /** Setter for property configPanel.
     * @param configPanel New value of property configPanel.
     */
   public void setConfigPanel(ConnectionsPanel configPanel) {
      this.configPanel = configPanel;
   } // end-method
    
// --------------------------------------------------------------------------

   /** Getter for property emailConns.
     * @return Value of property emailConns.
     */
   public java.util.Vector getEmailConns() {
      if (emailConns == null) {
         emailConns = new Vector(1,1);
      }
      return emailConns;
   } // end-method
    
// --------------------------------------------------------------------------

   /** Setter for property emailConns.
     * @param emailConns New value of property emailConns.
     */
   public void setEmailConns(java.util.Vector emailConns) {
      this.emailConns = emailConns;
   } // end-method
    
// --------------------------------------------------------------------------

   /** Getter for property config.
     * @return Value of property config.
     */
   public java.util.Properties getConfig() {
      if (config == null) {
         config = new Properties();
      }
      return config;
   } // end-method
    
// --------------------------------------------------------------------------

   /** Setter for property config.
     * @param config New value of property config.
     */
   public void setConfig(java.util.Properties config) {
      this.config = config;
   } // end-method
    
// --------------------------------------------------------------------------

   /** Getter for property vEmails.
     * @return Value of property vEmails.
     */
   public java.util.Vector getVEmails() {
      if (vEmails == null) {
         vEmails = new Vector(1,1);
      }
      return vEmails;
   } // end-method
    
// --------------------------------------------------------------------------

   /** Setter for property vEmails.
     * @param vEmails New value of property vEmails.
     */
   public void setVEmails(java.util.Vector vEmails) {
      this.vEmails = vEmails;
   } // end-method

// --------------------------------------------------------------------------

   /** Get Hashmap of email IDs from properties.
     * @throws IOException I/O Exception in stream handling.
     */   
   public void readMap() throws java.io.IOException {
      String name = Synchronizer.getHomeDirectory()+System.getProperty("file.separator")+DUMP_DIRNAME+System.getProperty("file.separator")+"Inbox.ndx";
      try {
         ObjectInputStream input = new ObjectInputStream(new FileInputStream(name));
         map = (HashMap)input.readObject();
      } catch (java.io.FileNotFoundException exc) {
         map = new HashMap(1);
      } catch (ClassNotFoundException exc) {
         getHandler().postToLog("Email.readMap(): Class Not Found: " + exc.getMessage());
      }
   } // end-method
    
// --------------------------------------------------------------------------

   /** Write hashmap of email IDs to properties file.
     * @throws IOException I/O Exception in stream handling.
     */   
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
      } catch (FileNotFoundException exc) {
         System.err.println(exc.getMessage());
      }
   } // end-method
    
// --------------------------------------------------------------------------

   /** Check whether the given message ID already exists in the hashmap.
     * @param msgid message id to check against hashmap for existence.
     * @return Returns 1 if message id is found, 0 if not.
     */   
   public boolean exists(String msgid) {
      return getMap().containsValue(msgid);
   } // end-method
    
// --------------------------------------------------------------------------

   /** Getter for property map.
     * @return Value of property map.
     */
   public java.util.HashMap getMap() {
      if (map == null) {
         map = new HashMap(1);
      }
      return map;
   } // end-method
    
// --------------------------------------------------------------------------

   /** Setter for property map.
     * @param map New value of property map.
     */
   public void setMap(java.util.HashMap map) {
      this.map = map;
   } // end-method

// --------------------------------------------------------------------------

   /** Getter for property handler.
     * @return Value of property handler.
     */
   public org.jSyncManager.API.Conduit.ConduitHandler getHandler() {
      return handler;
   } // end-method

// --------------------------------------------------------------------------

   /** Setter for property handler.
     * @param handler New value of property handler.
     */
   public void setHandler(org.jSyncManager.API.Conduit.ConduitHandler handler) {
      this.handler = handler;
   } // end-method
    
// ==========================================================================

} // end-class

