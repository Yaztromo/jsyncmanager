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

package org.jSyncManager.API.Protocol.Util.vTypes.vCommon;

import java.io.BufferedReader;
import java.io.IOException;
import java.text.ParseException;
import java.util.Vector;

import org.jSyncManager.API.Protocol.Util.DLPRecord;

/** Base object class for vTypes.
 * 
 * @author dingodave
 * <br>Last modified by: $Author: yaztromo $ on $Date: 2003/10/29 19:39:16 $.
 * @version $Revision: 3.0001 $
 */
public class vObject extends org.jSyncManager.API.Protocol.Util.DLPRecord {
   private static java.util.ResourceBundle vObjectResources = java.util.ResourceBundle.getBundle("org.jSyncManager.API.Protocol.Util.vTypes.Resources.Text.JSyncManVObjectResources");
   
   /**
    * Base vObject name for this instantiation of the class.
    */   
   protected String vObjectName = this.getClass().getName().substring(this.getClass().getName().lastIndexOf((int)'.')+1);
   /**
    * Designator for beginning of vObject instantiated class type.
    */   
   protected String BEGIN = vObjectResources.getString("vobject.BEGIN");
   /**
    * Designator for end of vObject instantiated class type.
    */   
   protected String END = vObjectResources.getString("vobject.END");
   
   private boolean started = false;
   /**
    * Vector of vProperty class types.
    */   
   protected Vector properties = null;
   /**
    * Vector of vPropertyGroup types.
    */   
   protected Vector groups = null;
   
// Static variables
// ==========================================================================
    
   /**
    * Standard line terminator for .vcs files
    */   
   public static final String CRLF = "\r\n";
   
   // Entity Types
   /**
    * vCard entity designators.
    */   
   public static final int CARDENTITY = 0;
   /**
    * vCalendar entity designators.
    */   
   public static final int CALENTITY = 1;
   /**
    * vEvent entity designators.
    */   
   public static final int EVENTENTITY = 2;
   /**
    * Todo entity designators.
    */   
   public static final int TODOENTITY = 4;
   
   // Property types
   /**
    * Designator for vName types.
    */   
   public static final int NAMETYPE = 0;
   /**
    * Designator for vAddress types.
    */   
   public static final int ADDRESSTYPE = 1;
   /**
    * Designator for vOrg types.
    */   
   public static final int ORGTYPE = 2;
   /**
    * Designator for vAgent types.
    */   
   public static final int AGENTTYPE = 3;
   /**
    * Max type index.
    */   
   public static final int MAXTYPE = 4;
   
   // Property definitions
   /**
    * vProperty type designators.
    */   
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
   
   // Static type definitions
   /**
    * vProperty parameter designators.
    */   
   public static final String propertyParameters[] = {
      "CHARSET", "ENCODING", "LANGUAGE", "VALUE", "TYPE", "ROLE", "X-"
   };
   /** Encoding parameter types */
   public static final String encodingTypes[] = {
      "7BIT", "8-BIT", "BASE64", "QUOTED-PRINTABLE"
   };
   /** Parameter value types */
   public static final String valueTypes[] = {
      "INLINE", "URL", "CONTENT-ID", "CID", "X-"
   };
   /** Sound Parameter types */
   public static final String soundTypes[] = {
      "WAVE", "PCM", "AIFF"
   };
   /** Encryption Key Parameter types */
   public static final String keyTypes[] = {
      "X509", "PGP"
   };
   
// ==========================================================================
    
   /** Creates a new instance of vCalendar */
   public vObject() {
      super();
   } //end-constructor
   
// --------------------------------------------------------------------------
    
   public vObject(DLPRecord record) throws ParseException, IOException {
      super(record);
   } //end-constructor
   
// --------------------------------------------------------------------------
    
   public vObject(BufferedReader reader) throws ParseException, IOException {
      this();
      parse(reader);
   } //end-constructor
   
// ==========================================================================
    
   protected void parse(BufferedReader reader) throws ParseException, java.io.IOException {
      String line = null;
      
      if (reader.markSupported()) {
         reader.mark(256);
      }
      while ((line = reader.readLine()) != null) {
         if (line.trim().length() > 0) {
            if (line.trim().startsWith(BEGIN)) {
               setStarted(true);
               break;
            }
            else {
               if (line.trim().startsWith(END)) {
                  setStarted(false);
                  break;
               }
               else {
                  reader.reset();
                  break;
               }
            }
         }
      }
   }
   
// --------------------------------------------------------------------------
    
   protected vPropertyGroup findGroup(String groupname) {
      vPropertyGroup group = null;
      for (int i = 0; i < getProperties().size(); i++) {
         if (getProperties().elementAt(i) instanceof vPropertyGroup) {
            vPropertyGroup tmpgroup = (vPropertyGroup)getProperties().elementAt(i);
            if (tmpgroup.getName().equalsIgnoreCase(groupname)) {
               group = tmpgroup;
            }
         }
      }
      
      if (group == null) {
         group = new vPropertyGroup(groupname);
      }
      
      return group;
   } // end-method
   
// --------------------------------------------------------------------------
    
   /** Getter for property started.
    * @return Value of property started.
    *
    */
   public boolean isStarted() {
      return started;
   }
   
// --------------------------------------------------------------------------
    
   /** Setter for property started.
    * @param started New value of property started.
    *
    */
   public void setStarted(boolean started) {
      this.started = started;
   }
   
// --------------------------------------------------------------------------
    
   /**
    * Getter for property properties.
    * @return Value of property properties.
    */
   public java.util.Vector getProperties() {
      return properties;
   }
   
// --------------------------------------------------------------------------
    
   /**
    * Setter for property properties.
    * @param properties New value of property properties.
    */
   public void setProperties(java.util.Vector properties) {
      this.properties = properties;
   }
   
// --------------------------------------------------------------------------
    
   public String format() {
      String tmpstr = new String();
      
      java.util.Iterator iter = getProperties().iterator();
      while (iter.hasNext()) {
         java.lang.Object tmpobj = iter.next();
         if (tmpobj instanceof vProperty) {
            tmpstr += ((vProperty)tmpobj).format() + CRLF;
         }
         else {
            if (tmpobj instanceof vPropertyGroup) {
               vPropertyGroup tmpvec = (vPropertyGroup)tmpobj;
               tmpstr += tmpvec.toString() + CRLF;
            }
         }
      }
      
      return tmpstr;
   }
   
// --------------------------------------------------------------------------
    
   public String toString() {
      return new String();
   };

// --------------------------------------------------------------------------
    
   /* Insert DLPRecord contents into parent element.
    * @param rec DLPRecord to be inserted.
    */
   public void insertRecord(DLPRecord rec) {
      this.setRecordID(rec.getRecordID());
      this.setRecordID(rec.getIndex());
      this.setRecordID(rec.getRecordSize());
      this.setRecordID(rec.getAttributes());
      this.setRecordID(rec.getCategory());
   }
   
// --------------------------------------------------------------------------
    
   /**
    * Getter for property vObjectName.
    * @return Value of property vObjectName.
    */
   public java.lang.String getVObjectName() {
      return vObjectName;
   }
   
// --------------------------------------------------------------------------
    
   /**
    * Setter for property vObjectName.
    * @param vObjectName New value of property vObjectName.
    */
   public void setVObjectName(java.lang.String vObjectName) {
      this.vObjectName = vObjectName;
   }
   
 // end-method

// ==========================================================================
    
}