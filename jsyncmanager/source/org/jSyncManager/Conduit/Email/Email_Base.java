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
// $Id: Email_Base.java,v 3.2 2004/07/14 04:31:15 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.Conduit.Email;

import java.io.*;
import java.util.*;
import javax.mail.*;
import javax.mail.internet.*;

import org.jSyncManager.API.Protocol.Util.StdApps.MailRecord;
import org.jSyncManager.API.Protocol.Util.ParseException;
import org.jSyncManager.API.Conduit.ConduitHandler;

// ==========================================================================

/** The base connection information for the E-Mail jConduit.
  * This class contains the base connection information for the Email jConduit.
  * @see org.jSyncManager.Conduit.Email.SmtpMail
  * @see org.jSyncManager.Conduit.Email.PopMail
  * @author David A. Bartmess &lt;dingodave@edingo.net&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2004/07/14 04:31:15 $
  * @version $Revision: 3.2 $
  */
public class Email_Base extends MailRecord implements java.io.Serializable {
   private transient java.lang.String name = null;
   private transient java.lang.String host = null;
   private transient int port = -1;
   private transient java.lang.String userid = null;
   private transient java.lang.String pwd = null;
   private transient java.lang.String from = null;

   private transient ConduitHandler conduitHandler = null;
   
   private transient Properties props = null;
    
// ==========================================================================
    
   /** Email_Base default constructor. 
      */
   public Email_Base() {
      super();
   } // end-constructor
    
// --------------------------------------------------------------------------

   /** Email_Base constructor.
     * @param newname Name of this email configuration.
     * @param address Address (or name) of email server.
     * @param port Port number of email server.
     * @param user User ID on email server.
     * @param passwd Password of User on email server.
     * @param from "Sent from:" email tag.
     */
   public Email_Base(String newname, String address, int port, String user, String passwd, String from) {
      super();
      this.setName(newname);
      this.setHost(address);
      this.setPort(port);
      this.setUserid(user);
      this.setPwd(passwd);
      this.setFrom(from);
   } // end-constructor
    
// --------------------------------------------------------------------------

   /** Email_Base constructor.
     * @param newname Name of this email configuration.
     * @param address Address (or name) of email server.
     * @param port Port number string of email server.
     * @param user User ID on email server.
     * @param passwd Password of User on email server.
     * @param from "Sent from:" email tag.
     */
   public Email_Base(String newname, String address, String port, String user, String passwd, String from) {
      super();
      this.setName(newname);
      this.setHost(address);
      this.setPort(Integer.parseInt(port));
      this.setUserid(user);
      this.setPwd(passwd);
      this.setFrom(from);
   } // end-constructor
    
// --------------------------------------------------------------------------

   /** Email_Base constructor.
     * @param handler ConduitHandler for this configuration.
     * @param newname Name of this email configuration.
     * @param address Address (or name) of email server.
     * @param port Port number of email server.
     * @param user User ID on email server.
     * @param passwd Password of User on email server.
     * @param from "Sent from:" email tag.
     */
   public Email_Base(ConduitHandler handler, String newname, String address, int port, String user, String passwd, String from) {
      super();
      this.setName(newname);
      this.setHost(address);
      this.setPort(port);
      this.setUserid(user);
      this.setPwd(passwd);
      this.setFrom(from);
      this.setConduitHandler(handler);
   } // end-constructor
    
// --------------------------------------------------------------------------

   /** Email_Base constructor.
     * @param handler ConduitHandler for this configuration.
     * @param name Name of this email configuration.
     * @param address Address (or name) of email server.
     * @param port Port number of email server.
     * @param user User ID on email server.
     * @param passwd Password of User on email server.
     * @param from "Sent from:" email tag.
     */
   public Email_Base(ConduitHandler handler, String name, String address, String port, String user, String passwd, String from) {
      super();
      this.setName(name);
      this.setHost(address);
      this.setPort(Integer.parseInt(port));
      this.setUserid(user);
      this.setPwd(passwd);
      this.setFrom(from);
      this.setConduitHandler(handler);
   } // end-constructor
    
// --------------------------------------------------------------------------

   /** Email_Base constructor.
     * @param handler Conduit handler for logging purposes.
     * @param record MailRecord to create this class from.
     * @param newname Name of this email configuration.
     * @param address Address (or name) of email server.
     * @param port Port number of email server.
     * @param user User ID on email server.
     * @param passwd Password of User on email server.
     * @param from "Sent from:" email tag.
     */
   public Email_Base(ConduitHandler handler, MailRecord record, String newname, String address, int port, String user, String passwd, String from) throws ParseException {
      super(record);
      this.setConduitHandler(handler);
      this.setName(newname);
      this.setHost(address);
      this.setPort(port);
      this.setUserid(user);
      this.setPwd(passwd);
      this.setFrom(from);
   } // end-constructor
    
// --------------------------------------------------------------------------

   /** Email_Base constructor.
     * @param base Email_Base to copy this class from.
     */
   public Email_Base(Email_Base base) {
      this(base.getConduitHandler(), base.getName(), base.getHost(), base.getPort(), base.getUserid(), base.getPwd(), base.getFrom());
   } // end-constructor
    
// --------------------------------------------------------------------------

   /** Email_Base constructor.
     * @param record MailRecord to create this class from.
     * @param base Email_Base to copy this class from.
     */
   public Email_Base(MailRecord record, Email_Base base) throws ParseException {
      this(base.getConduitHandler(), record, base.getName(), base.getHost(), base.getPort(), base.getUserid(), base.getPwd(), base.getFrom());
   } // end-constructor
    
// --------------------------------------------------------------------------

   /** Email_Base constructor.
     * @param conduithandler Conduit handler for logging purposes.
     * @param record MailRecord to create this class from.
     * @param name Name of this email configuration.
     * @param address Address (or name) of email server.
     * @param port Port number of email server.
     * @param user User ID on email server.
     * @param passwd Password of User on email server.
     * @param from "Sent from:" email tag.
     */
   public Email_Base(ConduitHandler conduithandler, MailRecord record, String name, String address, String port, String user, String passwd, String from) throws ParseException {
      this(conduithandler, record, name, address, Integer.parseInt(port), user, passwd, from);
   } // end-constructor
    
// ==========================================================================
    
   /** Getter for property pwd (User Password).
     * @return Value of property pwd.
     */
   public java.lang.String getPwd() {
      return pwd;
   } // end-method
    
// --------------------------------------------------------------------------
    
   /** Setter for property pwd (User Password).
     * @param pwd New value of property pwd.
     */
   public void setPwd(java.lang.String pwd) {
      this.pwd = pwd;
   } // end-method
    
// --------------------------------------------------------------------------
    
   /** Getter for property host.
     * @return Value of property host.
     */
   public java.lang.String getHost() {
      return this.host;
   } // end-method
    
// --------------------------------------------------------------------------
    
   /** Setter for property host.
     * @param host New value of property host.
     */
   public void setHost(java.lang.String host) {
      this.host = host;
   } // end-method
    
// --------------------------------------------------------------------------
    
   /** Getter for property port.
     * @return Value of property port.
     */
   public int getPort() {
      return this.port;
   } // end-method
    
// --------------------------------------------------------------------------
    
   /** Setter for property port.
     * @param port New value of property port.
     */
   public void setPort(int port) {
      this.port = port;
   } // end-method
    
// --------------------------------------------------------------------------
    
   /** Setter for property port.
     * @param port New value of property port.
     */
   public void setPort(String port) {
      this.port = Integer.parseInt(port);
   } // end-method
    
// --------------------------------------------------------------------------
    
   /** Getter for property userid.
     * @return Value of property userid.
     */
   public java.lang.String getUserid() {
      return this.userid;
   } // end-method
    
// --------------------------------------------------------------------------
    
   /** Setter for property userid.
     * @param userid New value of property userid.
     */
   public void setUserid(java.lang.String userid) {
      this.userid = userid;
   } // end-method
    
// --------------------------------------------------------------------------
    
   /** Getter for property name.
     * @return Value of property name.
     */
   public java.lang.String getName() {
      return name;
   } // end-method
    
// --------------------------------------------------------------------------
    
   /** Setter for property name.
     * @param name New value of property name.
     */
   public void setName(java.lang.String name) {
      this.name = name;
   } // end-method
    
// --------------------------------------------------------------------------
    
   /** String representation of the Email_Base class.
     * @return String String containing the representation of the Email_Base class.
     */
   public String toString() {
      return this.getName();
   } // end-method
    
// --------------------------------------------------------------------------
    
   /** Getter for property props.
     * @return Value of property props.
     */
   public java.util.Properties getProps() {
      if (props == null) {
         props = new Properties();
      }
      return props;
   } // end-method
    
// --------------------------------------------------------------------------
    
   /** Setter for property props.
     * @param props New value of property props.
     */
   public void setProps(java.util.Properties props) {
      this.props = props;
   } // end-method
    
// --------------------------------------------------------------------------
    
   /** Setter for parent class MailRecord.
     * @param record MailRecord record.
     */
   public void setMailRecord(MailRecord record) throws ParseException {
      super.setRecord(record);
   } // end-method
    
// --------------------------------------------------------------------------
    
   /** Getter for property from.
     * @return Value of property from.
     */
   public java.lang.String getFrom() {
      return from;
   } // end-method
    
// --------------------------------------------------------------------------
    
   /** Setter for property from.
     * @param from New value of property from.
     */
   public void setFrom(java.lang.String from) {
      this.from = from;
   } // end-method
   
// --------------------------------------------------------------------------
    
   /** Getter for property conduitHandler.
    * @return Value of property conduitHandler.
    */
   public org.jSyncManager.API.Conduit.ConduitHandler getConduitHandler() {
      return conduitHandler;
   } // end-method
   
// --------------------------------------------------------------------------
    
   /** Setter for property conduitHandler.
    * @param conduitHandler New value of property conduitHandler.
    */
   public void setConduitHandler(org.jSyncManager.API.Conduit.ConduitHandler conduitHandler) {
      this.conduitHandler = conduitHandler;
   } // end-method
    
// --------------------------------------------------------------------------

/** This method will write a message to the ConduitHandler.
  * This method exists so that it can prevent an exception from being thrown if the ConduitHandler is null.
  * @param handler the ConduitHandler instance.
  * @param message the message to post.
  */
protected void postToLog(ConduitHandler handler, String message) {
   if (handler!=null) handler.postToLog(message);
} // end-method
    
// ==========================================================================
    
} // end-class

