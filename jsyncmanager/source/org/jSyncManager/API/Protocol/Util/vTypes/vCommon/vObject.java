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
// $Id: AddressRecord.java,v 3.4 2004/04/06 02:43:49 dingodave Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util.vTypes.vCommon;

import java.io.BufferedReader;
import java.io.IOException;
import java.text.ParseException;
import java.util.Vector;
import java.util.HashMap;

import org.jSyncManager.API.Protocol.Util.DLPRecord;

/**
 *
 * @author  dingodave
 */
public class vObject extends org.jSyncManager.API.Protocol.Util.DLPRecord implements vObjectInterface {
   private static java.util.ResourceBundle vObjectResources = java.util.ResourceBundle.getBundle("org.jSyncManager.API.Protocol.Util.vTypes.Resources.Text.JSyncManVObjectResources");
   
   protected String BEGIN = vObjectResources.getString("vobject." + this.getClass().getName().substring(this.getClass().getName().lastIndexOf((int)'.')+1) + ".BEGIN");
   protected String END = vObjectResources.getString("vobject." + this.getClass().getName().substring(this.getClass().getName().lastIndexOf((int)'.')+1) + ".END");
   
   private boolean started = false;
   protected Vector properties = null;
   protected Vector groups = null;
   
   // Static variables
   public static final String CRLF = "\r\n";
   
   // Entity Types
   public static final int CARDENTITY = 0;
   public static final int CALENTITY = 1;
   public static final int EVENTENTITY = 2;
   public static final int TODOENTITY = 4;
   
   // Property types
   public static final int NAMETYPE = 0;
   public static final int ADDRESSTYPE = 1;
   public static final int ORGTYPE = 2;
   public static final int AGENTTYPE = 3;
   public static final int MAXTYPE = 4;
   
   // Property definitions
   public static final String propertyTypes[] = {
      "N",           // Name
      "ADR",
      "ORG",
      "AGENT",
      "FN",          // Formatted Name
      "PHOTO",
      "BDAY",
      "LABEL",
      "TEL",
      "EMAIL",
      "MAILER",
      "TZ",
      "GEO",
      "TITLE",
      "ROLE",
      "LOGO",
      "NOTE",
      "REV",
      "SOUND",
      "URL",
      "UID",
      "VERSION",
      "KEY",
      "X-",
      "PRODID",
   };
   
   public static final String propertyParameters[] = {
      "CHARSET", "ENCODING", "LANGUAGE", "VALUE", "TYPE", "ROLE", "X-"
   };
   
   // Static type definitions
   public static final String valueTypes[] = {
      "INLINE", "URL", "CONTENT-ID", "CID", "X-"
   };
   
   public static final String encodingTypes[] = {
      "7BIT", "8-BIT", "BASE64", "QUOTED-PRINTABLE"
   };
   public static final String phoneTypes[] = {
      "PREF", "WORK", "HOME", "VOICE", "FAX", "MSG", "CELL", "PAGER", "BBS", "MODEM", "CAR", "ISDN", "VIDEO"
   };
   public static final String photoLogoTypes[] = {
      "GIF", "CGM", "WMF", "BMP", "MET", "PMB", "DIB", "PICT", "TIFF", "PS", "PDF", "JPEG", "MPEG", "MPEG2", "AVI", "QTIME"
   };
   public static final String addressTypes[] = {
      "DOM", "INTL", "POSTAL", "PARCEL", "HOME", "WORK"
   };
   public static final String emailTypes[] = {
      "AOL", "AppleLink", "ATTMail", "CIS", "eWorld", "INTERNET", "IBMMail", "MCIMail", "POWERSHARE", "PRODIGY", "TLX", "X400"
   };
   public static final String soundTypes[] = {
      "WAVE", "PCM", "AIFF"
   };
   public static final String keyTypes[] = {
      "X509", "PGP"
   };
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
   
   public static final String calEntityTypes[] = {
      "AALARM", "CATEGORIES", "CLASS", "EXDATE", "MALARM", "PALARM", "RDATE", "RESOURCES", "STATUS"
   };
   public static final String categories[] = {
      "APPOINTMENT", "BUSINESS", "EDUCATION", "HOLIDAY", "MEETING",
      "MISCELLANEOUS", "PERSONAL", "PHONE CALL", "SICK DAY", "SPECIAL OCCASION",
      "TRAVEL", "VACATION", "X-"
   };
   public static final String classes[] = {
      "PUBLIC", "PRIVATE", "CONFIDENTIAL", "X-"
   };
   public static final String resources[] = {
      "CATERING", "CHAIRS", "EASEL", "PROJECTOR", "VCR", "VEHICLE", "X-"
   };
   public static final String calStatuses[] = {
      "ACCEPTED", "NEEDS ACTION", "SENT", "TENTATIVE", "CONFIRMED", "DECLINED", "COMPLETED", "DELEGATED", "X-"
   };
   public static final String calRoles[] = {
      "ATTENDEE", "ORGANIZER", "OWNER", "X-"
   };
   
   /** Creates a new instance of vCalendar */
   public vObject() {
      super();
   }
   
   public vObject(DLPRecord record) throws ParseException, IOException {
      super(record);
   }
   
   public vObject(BufferedReader reader) throws ParseException, IOException {
      parse(reader);
   }
   
   public void parse(BufferedReader reader) throws ParseException, java.io.IOException {
      String line = null;
      
      if (reader.markSupported()) {
         reader.mark(256);
      }
      while ((line = reader.readLine()) != null && line.trim().length() > 0) {
         if (line.trim().startsWith(BEGIN)) {
            setStarted(true);
         }
         if (line.trim().startsWith(END)) {
            setStarted(false);
         }
         if (isStarted()) {
            break;
         }
      }
   }
   
   /** Getter for property started.
    * @return Value of property started.
    *
    */
   public boolean isStarted() {
      return started;
   }
   
   /** Setter for property started.
    * @param started New value of property started.
    *
    */
   public void setStarted(boolean started) {
      this.started = started;
   }
   
   /**
    * Getter for property properties.
    * @return Value of property properties.
    */
   public java.util.Vector getProperties() {
      return properties;
   }
   
   /**
    * Setter for property properties.
    * @param properties New value of property properties.
    */
   public void setProperties(java.util.Vector properties) {
      this.properties = properties;
   }
   
   public String format() {
      String tmpstr = new String();
      
      java.util.Iterator iter = getProperties().iterator();
      while (iter.hasNext()) {
         java.lang.Object tmpobj = iter.next();
         if (tmpobj instanceof vProperty) {
            tmpstr += ((vProperty)tmpobj).format() + "\n";
         }
         else {
            if (tmpobj instanceof vPropertyGroup) {
               vPropertyGroup tmpvec = (vPropertyGroup)tmpobj;
               tmpstr += tmpvec.toString() + "\n";
            }
         }
      }
      
      return tmpstr;
   }
   
   public String toString() {
      return new String();
   };

   /* Insert DLPRecord contents into parent element.
    * @param rec DLPRecord to be inserted.
    */
   public void insertRecord(DLPRecord rec) {
      this.setRecordID(rec.getRecordID());
      this.setRecordID(rec.getIndex());
      this.setRecordID(rec.getRecordSize());
      this.setRecordID(rec.getAttributes());
      this.setRecordID(rec.getCategory());
   } // end-method
}