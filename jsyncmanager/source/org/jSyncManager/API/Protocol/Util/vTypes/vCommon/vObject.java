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
// $Id: vObject.java,v 1.7 2004/07/06 10:22:52 dingodave Exp $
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
 * <br>Last modified by: $Author: dingodave $ on $Date: 2004/07/06 10:22:52 $.
 * @version $Revision: 1.7 $
 */
public abstract class vObject extends org.jSyncManager.API.Protocol.Util.DLPRecord {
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
      while ((line = readFoldedLine(reader)) != null) {
         if (line.trim().length() > 0) {
            if (line.trim().startsWith(BEGIN)) {
               setStarted(true);
            }
            else {
               if (line.trim().startsWith(END)) {
                  setStarted(false);
                  break;
               }
               else {
                  parse(line);
               }
            }
         }
         
         if (reader.markSupported()) {
            reader.mark(256);
         }
      }
   }
   
// --------------------------------------------------------------------------

   abstract protected void parse(String line) throws java.text.ParseException, java.io.IOException;
   
// --------------------------------------------------------------------------

   protected String readFoldedLine(BufferedReader reader) throws IOException {
      StringBuffer line = null;
      char ch = '\0';
      int tmp = -1;

      while ((tmp = reader.read()) != -1) {
         ch = (char)tmp;
         
         if (ch == 0x0D) {
            ch = (char)reader.read();
            if (ch == 0x0A) {
               reader.mark(256);
               ch = (char)reader.read();
               if (ch == 0x20 || ch == 0x09) {
                  continue;
               }
               else {
                  reader.reset();
                  break;
               }
            }
         }
         else {
            if (System.getProperty("line.separator").equals("\n") && ch == '\n') {
               reader.mark(256);
               ch = (char)reader.read();
               if (ch == 0x20 || ch == 0x09) {
                  continue;
               }
               else {
                  reader.reset();
                  break;
               }
            }
            else {
               if (line == null) {
                  line = new StringBuffer();
               }
               line.append(ch);
            }
         }
      }

      String result = line == null ? null : line.toString();
      
      return result;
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
//      String tmpstr = new String();
      
      String tmpstr = BEGIN + ":" + vObjectName.toUpperCase() + CRLF;
      
      java.util.Iterator iter = getProperties().iterator();
      while (iter.hasNext()) {
         java.lang.Object tmpobj = iter.next();
         if (tmpobj instanceof vProperty) {
            tmpstr += ((vProperty)tmpobj).format() + CRLF;
         }
         else {
            if (tmpobj instanceof vPropertyGroup) {
               vPropertyGroup tmpvec = (vPropertyGroup)tmpobj;
               tmpstr += tmpvec.format() + CRLF;
            }
         }
      }
      tmpstr += END + ":" + vObjectName.toUpperCase();
      
      return tmpstr;
   }
   
// --------------------------------------------------------------------------
    
   /**
    * Convert to String output format
    * @return String representation of vCard
    */   
   public String toString() {
      String tmpstr = new String();
      
      java.util.Iterator iter = getProperties().iterator();
      while (iter.hasNext()) {
         java.lang.Object tmpobj = iter.next();
         if (tmpobj instanceof vProperty) {
            vProperty tmpobj2 = ((vProperty)tmpobj);
            String newstr = tmpobj2.toString();
            tmpstr += newstr + CRLF;
         }
         else if (tmpobj instanceof vPropertyGroup) {
            vPropertyGroup tmpvec = (vPropertyGroup)tmpobj;
            tmpstr += tmpvec.getName() + "." + tmpvec.getName() + CRLF;
            for (int i = 0; i < tmpvec.size(); i++) {
               tmpstr += ((vProperty)tmpvec.elementAt(i)).toString();
            }
         }
      }
      return tmpstr;
   } // end-method
   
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