// --------------------------------------------------------------------------
// The jSyncManager Project -- Source File.
// Copyright (c) 1998 - 2003 Brad BARCLAY <bbarclay@jsyncmanager.org>
// --------------------------------------------------------------------------
// OSI Certified Open Source Software
// --------------------------------------------------------------------------
//
// This library is free software; you can redistribute it and/or modify it
// under the terms of the GNU Lesser General Public License as published
// by the Free Software Foundation; either version 2.1 of the License, or
// (at your option) any later version.
//
// This library is distributed in the hope that it will be useful, but
// WITHOUT ANY WARRANTY; without even the implied warranty of
// MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU
// Lesser General Public License for more details.
//
// You should have received a copy of the GNU Lesser General Public
// License along with this library; if not, write to the Free Software
// Foundation, Inc., 59 Temple Place, Suite 330, Boston, MA 02111-1307 USA
//
// --------------------------------------------------------------------------
// $Id: vObject.java,v 1.1 2004/06/11 18:53:35 dingodave Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util.vTypes.vEntity;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.util.Vector;
import java.util.GregorianCalendar;

import javax.mail.internet.InternetAddress;

import org.jSyncManager.API.Protocol.Util.vTypes.vCommon.*;

/** vCalProperty class - Property class for the vCalendar class.
 *  Handles all property objects for vCalendar class.
 *
 * @author  dingodave
 * <br>Last modified by: $Author: yaztromo $ on $Date: 2003/10/29 19:39:16 $.
 * @version $Revision: 3.0001 $
 */
public class vCalProperty extends vProperty {
   /** vCalendar Parameter types */
   public static final String calTypes[] = {
      "ATTACH",
      "ATTENDEE",
      "DCREATED",
      "COMPLETED",
      "DESCRIPTION",
      "DUE",
      "DTEND",
      "EXRULE",
      "LAST-MODIFIED",
      "LOCATION",
      "RNUM",
      "PRIORITY",
      "RELATED-TO",
      "RRULE",
      "SEQUENCE",
      "DTSTART",
      "SUMMARY",
      "TRANSP",
      "X-"
   };
   /** vCalendar Entity Property types */
   public static final String calEntityTypes[] = {
      "AALARM", "CATEGORIES", "CLASS", "EXDATE", "MALARM", "PALARM", "RDATE", "RESOURCES", "STATUS"
   };
   /** vCalendar Categories Parameter types */
   public static final String categories[] = {
      "APPOINTMENT", "BUSINESS", "EDUCATION", "HOLIDAY", "MEETING",
      "MISCELLANEOUS", "PERSONAL", "PHONE CALL", "SICK DAY", "SPECIAL OCCASION",
      "TRAVEL", "VACATION", "X-"
   };
   /** vCalendar Classes Parameter types */
   public static final String classes[] = {
      "PUBLIC", "PRIVATE", "CONFIDENTIAL", "X-"
   };
   /** vCalendar Resources Parameter types */
   public static final String resources[] = {
      "CATERING", "CHAIRS", "EASEL", "PROJECTOR", "VCR", "VEHICLE", "X-"
   };
   /** vCalendar Status Parameter types */
   public static final String calStatuses[] = {
      "ACCEPTED", "NEEDS ACTION", "SENT", "TENTATIVE", "CONFIRMED", "DECLINED", "COMPLETED", "DELEGATED", "X-"
   };
   /** vCalendar Role Parameter types */
   public static final String calRoles[] = {
      "ATTENDEE", "ORGANIZER", "OWNER", "X-"
   };
   /** Event Entity designator */
   public static final int EVENTTYPE = 0;
   /** Todo Entity designator */
   public static final int TODOTYPE = 1;
   
// --------------------------------------------------------------------------
    
   private Vector eventCategories = null;
   private Vector eventClasses = null;
   private Vector eventResources = null;
   private String eventStatus = null;
   
   /** Entity type - either vEvent (0) or vTodo (1) */
   private int entityType = -1;
   
// ==========================================================================
   
   /** Creates a new instance of vParameter */
   public vCalProperty() {
      super();
   }
   
// --------------------------------------------------------------------------
    
   public vCalProperty(String prop) throws java.text.ParseException {
      parse(prop);
   }

// --------------------------------------------------------------------------
    
   public vCalProperty(vCalProperty prop) {
      setName(prop.getName());
      setParams(prop.getParams());
      setValue(prop.getValue());
      setGroup(prop.getGroup());
      setGrouped(prop.isGrouped());
   }
   
// ==========================================================================
   
   /**
    * Getter for property entityType.
    * @return Value of property entityType.
    */
   public int getEntityType() {
      return entityType;
   }
   
// --------------------------------------------------------------------------
    
   /**
    * Setter for property entityType.
    * @param entityType New value of property entityType.
    */
   public void setEntityType(int entityType) {
      this.entityType = entityType;
   }
   
// --------------------------------------------------------------------------
    
   public boolean isEvent() {
      boolean result = false;
      if (getEntityType() == EVENTTYPE) result = true;
      return result;
   }
   
// --------------------------------------------------------------------------
    
   public boolean isTodo() {
      boolean result = false;
      if (getEntityType() == TODOTYPE) result = true;
      return result;
   }
   
// --------------------------------------------------------------------------
    
   /**
    * Getter for property eventCategories.
    * @return Value of property eventCategories.
    */
   public java.util.Vector getEventCategories() {
      return eventCategories;
   }
   
// --------------------------------------------------------------------------
    
   /**
    * Getter for property eventCategories at index <code>ind</code>.
    * @return Value of property eventCategories at index <code>ind</code>.
    */
   public String getEventCategories(int ind) {
      return (String)eventCategories.elementAt(ind);
   }
   
// --------------------------------------------------------------------------
    
   /**
    * Setter for property eventCategories.
    * @param eventCategories New value of property eventCategories.
    */
   public void setEventCategories(java.util.Vector eventCategories) {
      this.eventCategories = eventCategories;
   }
   
// --------------------------------------------------------------------------
    
   /**
    * Getter for property eventClasses.
    * @return Value of property eventClasses.
    */
   public java.util.Vector getEventClasses() {
      return eventClasses;
   }
   
// --------------------------------------------------------------------------
    
   /**
    * Getter for property eventClasses at index <code>ind</code>.
    * @return Value of property eventClasses at index <code>ind</code>.
    */
   public String getEventClass(int ind) {
      return (String)eventClasses.elementAt(ind);
   }
   
// --------------------------------------------------------------------------
    
   /**
    * Setter for property eventClasses.
    * @param classes New value of property eventClasses.
    */
   public void setEventClasses(java.util.Vector classes) {
      this.eventClasses = classes;
   }
   
// --------------------------------------------------------------------------
    
   /**
    * Getter for property resources.
    * @return Value of property resources.
    */
   public java.util.Vector getEventResources() {
      return eventResources;
   }
   
// --------------------------------------------------------------------------
    
   /**
    * Getter for property resources at index ind.
    * @return Value of property resources.
    */
   public String getEventResources(int ind) {
      return (String)eventResources.elementAt(ind);
   }
   
// --------------------------------------------------------------------------
    
   /**
    * Setter for property resources.
    * @param resources New value of property resources.
    */
   public void setEventResources(java.util.Vector resources) {
      this.eventResources = resources;
   }
   
// --------------------------------------------------------------------------
    
   /**
    * Getter for property status.
    * @return Value of property status.
    */
   public java.lang.String getEventStatus() {
      return eventStatus;
   }
   
// --------------------------------------------------------------------------
    
   /**
    * Setter for property status.
    * @param status New value of property status.
    */
   public void setEventStatus(java.lang.String status) {
      this.eventStatus = status;
   }

// ==========================================================================
   
}