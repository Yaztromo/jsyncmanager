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
// $Id: Email_Base.java,v 1.3 2003/03/24 04:37:48 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.Conduit.Email;

import java.io.*;
import java.util.*;
import javax.mail.*;
import javax.mail.internet.*;

import org.jSyncManager.API.Protocol.Util.StdApps.MailRecord;
import org.jSyncManager.API.Threads.Synchronizer;

/**
 *  Base type of Email Record 
 *  Creation date: (3/3/2002 5:36:09 PM)
 *  @author: David A. Bartmess &lt;dingodave@edingo.net&gt;
 *  @see: SmtpMail
 *  @see: PopMail
 */
public class Email_Base extends MailRecord implements java.io.Serializable {
    private transient java.lang.String name = null;
    private transient java.lang.String host = null;
    private transient int port = -1;
    private transient java.lang.String userid = null;
    private transient java.lang.String pwd = null;
    private transient java.lang.String from = null;
    
    private Properties props = null;
    
    /**
     * Email_Base constructor comment.
     */
    public Email_Base() {
        super();
    }
    
    /**
     * Email_Base constructor comment.
     */
    public Email_Base(String newname, String address, int port, String user, String passwd, String from) {
        super();
        this.setName(newname);
        this.setHost(address);
        this.setPort(Integer.toString(port));
        this.setUserid(user);
        this.setPwd(passwd);
        this.setFrom(from);
        getProps().setProperty("mail.smtp.host", getHost());
        getProps().setProperty("mail.smtp.port", Integer.toString(getPort()));
        getProps().setProperty("mail.smtp.user", getUserid());
        getProps().setProperty("mail.smtp.password", getPwd());
        getProps().setProperty("mail.smtp.from", getFrom());
        getProps().setProperty("mail.smtp.auth", "true");
     }
    
    /**
     * Email_Base constructor comment.
     */
    public Email_Base(String name, String address, String port, String user, String passwd, String from) {
        this(name, address, Integer.parseInt(port), user, passwd, from);
    }
    
    /**
     * Email_Base constructor comment.
     */
    public Email_Base(MailRecord record, String newname, String address, int port, String user, String passwd, String from) {
        super(record);
        this.setName(newname);
        this.setHost(address);
        this.setPort(Integer.toString(port));
        this.setUserid(user);
        this.setPwd(passwd);
        this.setFrom(from);
    }
    
    /**
     * Email_Base constructor comment.
     */
    public Email_Base(Email_Base base) {
        this(base.getName(), base.getHost(), base.getPort(), base.getUserid(), base.getPwd(), base.getFrom());
    }
    
    /**
     * Email_Base constructor comment.
     */
    public Email_Base(MailRecord record, Email_Base base) {
        this(record, base.getName(), base.getHost(), base.getPort(), base.getUserid(), base.getPwd(), base.getFrom());
    }
    
    /**
     * Email_Base constructor comment.
     */
    public Email_Base(MailRecord record, String name, String address, String port, String user, String passwd, String from) {
        this(record, name, address, Integer.parseInt(port), user, passwd, from);
    }
    
    /** Getter for property pwd.
     * @return Value of property pwd.
     *
     */
    public java.lang.String getPwd() {
        return pwd;
    }
    
    /** Setter for property pwd.
     * @param pwd New value of property pwd.
     *
     */
    public void setPwd(java.lang.String pwd) {
        this.pwd = pwd;
    }
    
    /** Getter for property host.
     * @return Value of property host.
     *
     */
    public java.lang.String getHost() {
        return this.host;
    }
    
    /** Setter for property host.
     * @param host New value of property host.
     *
     */
    public void setHost(java.lang.String host) {
        this.host = host;
    }
    
    /** Getter for property port.
     * @return Value of property port.
     *
     */
    public int getPort() {
        return this.port;
    }
    
    /** Setter for property port.
     * @param port New value of property port.
     *
     */
    public void setPort(int port) {
        this.port = port;
    }
    
    /** Setter for property port.
     * @param port New value of property port.
     *
     */
    public void setPort(String port) {
        this.port = Integer.parseInt(port);
    }
    
    /** Getter for property userid.
     * @return Value of property userid.
     *
     */
    public java.lang.String getUserid() {
        return this.userid;
    }
    
    /** Setter for property userid.
     * @param userid New value of property userid.
     *
     */
    public void setUserid(java.lang.String userid) {
        this.userid = userid;
    }
    
    /** Getter for property name.
     * @return Value of property name.
     *
     */
    public java.lang.String getName() {
        return name;
    }
    
    /** Setter for property name.
     * @param name New value of property name.
     *
     */
    public void setName(java.lang.String name) {
        this.name = name;
    }

    public String toString() {
        return this.getName();
    }
    
    /** Getter for property props.
     * @return Value of property props.
     *
     */
    public java.util.Properties getProps() {
        if (props == null) {
            props = new Properties();
        }
        return props;
    }
    
    /** Setter for property props.
     * @param props New value of property props.
     *
     */
    public void setProps(java.util.Properties props) {
        this.props = props;
    }
    
    /** Setter for parent class MailRecord.
     * @param mailrec MailRecord
     */
    public void setMailRecord(MailRecord record) {
        super.setRecord(record);
    }
    
    /** Getter for property from.
     * @return Value of property from.
     *
     */
    public java.lang.String getFrom() {
        return from;
    }
    
    /** Setter for property from.
     * @param from New value of property from.
     *
     */
    public void setFrom(java.lang.String from) {
        this.from = from;
    }
    
}
