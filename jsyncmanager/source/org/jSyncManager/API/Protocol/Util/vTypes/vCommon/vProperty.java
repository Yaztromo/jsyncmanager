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
// $Id: vProperty.java,v 1.8 2004/07/06 01:06:31 dingodave Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util.vTypes.vCommon;

import java.io.BufferedReader;
import java.io.IOException;
import java.text.ParseException;
import java.util.Vector;
import java.util.Hashtable;

import org.jSyncManager.API.Protocol.Util.DLPRecord;

/** Common ancestor for vProperty types.
 *
 * @see org.jSyncManager.API.Protocol.Util.DLPRecord.
 *
 * @author David A. Bartmess &lt;dingodave@edingo.net&gt;.
 * <br>Last modified by: $Author: dingodave $ on $Date: 2004/07/06 01:06:31 $.
 * @version $Revision: 1.8 $
 */
public class vProperty extends org.jSyncManager.API.Protocol.Util.vTypes.vCommon.vObject {
   private static java.util.ResourceBundle vObjectResources = java.util.ResourceBundle.getBundle("org.jSyncManager.API.Protocol.Util.vTypes.Resources.Text.JSyncManVObjectResources");

   private String name = null;
   private java.lang.Object value = null;
   private Hashtable params = null;
   
   private String group = null;
   private boolean grouped = false;

// ==========================================================================
    
   /** Creates a new instance of vProperty
    */
   public vProperty() {
      super();
   } // end-constructor
   
// --------------------------------------------------------------------------
    
   /** Creates a new instance of vProperty
    * @param name String value of name
    * @param value Object value
    */
   public vProperty(String name, Object value) {
      this();
      this.name = name;
      this.value = value;
   } // end-constructor

// --------------------------------------------------------------------------
    
   /**
    * Creates a new instance of vProperty
    * @param line String value of line to be parsed into vProperty type
    * @throws ParseException in case of String parsing not containing valid content.
    */
   public vProperty(String line) throws java.text.ParseException {
      this();
      parse(line);
   } // end-constructor

// --------------------------------------------------------------------------
    
   /**
    * Creates a new instance of vProperty
    * @param reader BufferedReader input to be parsed into vProperty type
    * @throws ParseException in case of String parsing not containing valid content.
    */
   public vProperty(BufferedReader reader) throws java.text.ParseException, java.io.IOException {
      this();
      parse(reader);
   } // end-constructor

// --------------------------------------------------------------------------
    
   /**
    * Parses a String for property values and parameters.
    * @param newline String value of line to be parsed.
    * @throws ParseException in case of String parsing not containing valid content.
    */   
//   protected void parse(BufferedReader reader) throws java.text.ParseException, java.io.IOException {
//      String newline = null;
//      
//      super.parse(reader);
//      if ((newline = readFoldedLine(reader)) != null) {
//         parse(newline);
//      }
//   }
      
// --------------------------------------------------------------------------
    
   /**
    * Parses a String for property values and parameters.
    * @param newline String value of line to be parsed.
    * @throws ParseException in case of String parsing not containing valid content.
    */   
   protected void parse(String newline) throws java.text.ParseException {
      String line = newline;
      
      if (!(line.trim().startsWith("BEGIN") || line.trim().startsWith("END"))) {
         if (line.indexOf(":") < 0) {
            throw new java.text.ParseException("Error parsing vProperty: Invalid format\n(" + line + ")", 0);
         }
         else {
            if (line.indexOf(";") > 0) {
               if (line.indexOf(".") >= 0 && line.indexOf(".") < line.indexOf(":") && line.indexOf(".") < line.indexOf(";")) {
                  setGrouped(true);
                  setGroup(line.substring(0, line.indexOf(".") - 1));
                  line = line.substring(line.indexOf(".") + 1);
               }

               if (line.indexOf(";") >= 0 && line.indexOf(";") < line.indexOf(":")) {
                  setName(line.substring(0, line.indexOf(";")));
                  line = line.substring(line.indexOf(";") + 1);
                  parseParams(line.substring(0, line.indexOf(":")));
                  setValue(line.substring(line.indexOf(":") + 1));
               }
               else {
                  setName(line.substring(0, line.indexOf(":")));
               }
            }
            else {
               setName(line.substring(0, line.indexOf(":")));
            }

            setValue(line.substring(line.indexOf(":") + 1));
         }
      }
   } //end-method
   
// --------------------------------------------------------------------------
    
   private void parseParams(String paramstr) {
      if (paramstr != null) {
         String paramstrs[] = paramstr.split(";");
         
         for (int i = 0; i < paramstrs.length; i++) {
            if (paramstrs[i].indexOf("=") >= 0) {
               String paramName = paramstrs[i].substring(0, paramstrs[i].indexOf("="));
               String paramValue = paramstrs[i].substring(paramstrs[i].indexOf("=") + 1);
               getParams().put(paramName, paramValue);
            }
            else {
               getParams().put(paramstrs[i], "");
            }
         }
      }
   } //end-method
   
// --------------------------------------------------------------------------
    
   /**
    * Finds all resources starting with the given partial key.
    * @param partialkey String value of partial key to be searched for.
    * @return Enumeration of key values found. This can be an empty Enumeration, but not equal
    * to null.
    */   
   public java.util.Enumeration getResources(String partialkey) {
      java.util.Enumeration e = vObjectResources.getKeys();
      java.util.Vector vec = new java.util.Vector(1,1);
      
      while (e.hasMoreElements()) {
         String tmpstr = (String)e.nextElement();
         if (tmpstr.startsWith(partialkey)) {
            vec.addElement(vObjectResources.getString(tmpstr));
         }
      }
      
      return vec.elements();
   } //end-method
   
   /**
    * Finds the first resource starting with the given partial key.
    * @param partialkey String value of partial key to be searched for.
    * @return String value of found key, or null if not found.
    */   
   public String getResource(String partialkey) {
      java.util.Enumeration e = vObjectResources.getKeys();
      String resource = null;
      
      while (e.hasMoreElements()) {
         String tmpstr = (String)e.nextElement();
         if (tmpstr.startsWith(partialkey)) {
            resource = vObjectResources.getString(tmpstr);
            break;
         }
      }
      
      return resource;
   } //end-method
   
    
// --------------------------------------------------------------------------
    
   /**
    * Formats the object in .vcs format, according to the RFC 2445.
    * @specification http://www.ietf.org/rfc/rfc2445.txt
    * @return RFC2445 specification-formatted String.
    */   
   public String format() {
      String tmpstr = new String();

      tmpstr += getName();
      java.util.Iterator iter = getParams().entrySet().iterator();
      while (iter.hasNext()) {
         java.util.Map.Entry entry = (java.util.Map.Entry)iter.next();
         tmpstr += ";" + entry.getKey();
         if (entry.getValue() != null && ((String)entry.getValue()).length() > 0) {
            tmpstr += " = " + (String)entry.getValue();
         }
      }
      tmpstr += ":" + getValue().toString();
      
      // According to RFC2445, lines should not be more than 75 "octets" long
      if (tmpstr.length() > 75) {
         String newstr = tmpstr;
         tmpstr = new String();
         while (newstr.length() > 75) {
            if (tmpstr.length() > 0) {
               tmpstr += System.getProperty("line.separator") + " ";
            }
            tmpstr += newstr.substring(0,75);
            newstr = newstr.substring(newstr.length() > 75 ? 75 : newstr.length());
         }
         tmpstr += System.getProperty("line.separator") + " " + newstr;
      }
      return tmpstr;
   } //end-method
   
// --------------------------------------------------------------------------
    
   /**
    * Returns a string containing the information in the object.
    * @return String value of vProperty class.
    */   
   public String toString() {
      String tmpstr = new String();
      boolean params = false;

      try {
         if (vObjectResources.getString("vobject.NAME." + getName()) != null) {
            tmpstr += vObjectResources.getString("vobject.NAME." + getName());
         }
      }
      catch (java.util.MissingResourceException exc) {
         return tmpstr;
      }
      java.util.Iterator iter = getParams().entrySet().iterator();
      if (iter.hasNext()) {
         tmpstr += "(";
         params = true;
      }
      while (iter.hasNext()) {
         java.util.Map.Entry entry = (java.util.Map.Entry)iter.next();
         tmpstr += entry.getKey();
         if (entry.getValue() != null && ((String)entry.getValue()).length() > 0) {
            tmpstr += "=" + (String)entry.getValue();
         }
         if (iter.hasNext()) {
            tmpstr += ",";
         }
      }
      if (params) {
         tmpstr += ")";
      }
      tmpstr += ":" + getValue().toString();
      
      return tmpstr;
   } //end-method

// Get and Set methods
// --------------------------------------------------------------------------
   
   /**
    * Getter for property name.
    * @return Value of property name.
    */
   public java.lang.String getName() {
      return name;
   } //end-method
   
// --------------------------------------------------------------------------
    
   /**
    * Setter for property name.
    * @param name New value of property name.
    */
   public void setName(java.lang.String name) {
      this.name = name;
   } //end-method
   
// --------------------------------------------------------------------------
    
   /** Getter for property value.
    * @return Value of property value.
    *
    */
   public java.lang.Object getValue() {
      return value;
   } //end-method
   
// --------------------------------------------------------------------------
    
   /** Setter for property value.
    * @param value New value of property value.
    *
    */
   public void setValue(java.lang.Object value) {
      this.value = value;
   } //end-method
   
// --------------------------------------------------------------------------
    
   /** Getter for property params.
    * @return Value of property params.
    *
    */
   public Hashtable getParams() {
      if (this.params == null) {
         this.params = new java.util.Hashtable();
      }
      return this.params;
   } //end-method
   
// --------------------------------------------------------------------------
    
   /** Keyed Getter for property params.
    * @param key Key value of reqested property from HashMap params.
    * @return Indexed value of property param[index].
    *
    */
   public java.lang.String getParam(String key) {
      String tmpstr = null;
      tmpstr = (String)getParams().get(key);
      
      return tmpstr;
   } //end-method
   
// --------------------------------------------------------------------------
    
   /** Add new value to property params.
    * @param param New value to add to property params.
    */
   public void addParam(java.lang.String param) {
      getParams().put(param.substring(0, param.indexOf("=") - 1),
      param.substring(param.indexOf("=") + 1));
   } //end-method
   
// --------------------------------------------------------------------------
    
   /** Add new value to property params.
    * @param key New key for param value.
    * @param param New value to add to property params.
    */
   public void addParam(java.lang.String key, java.lang.String param) {
      getParams().put(key, param);
   } //end-method
   
// --------------------------------------------------------------------------
    
   /** Setter for property params.
    * @param params HashMap of property params.
    */
   public void setParams(Hashtable params) {
      java.util.Iterator iter = getParams().entrySet().iterator();
      while (iter.hasNext()) {
         java.util.Map.Entry entry = (java.util.Map.Entry)iter.next();
         getParams().put(entry.getKey(), entry.getValue());
      }
   } //end-method
   
// --------------------------------------------------------------------------
    
   /** Setter for property params.
    * @param params String array of property params.
    */
   public void setParams(java.lang.String[] params) {
      for (int i = 0; i < params.length; i++) {
         getParams().put(params[i].substring(0, params[i].indexOf("=") - 1),
         params[i].substring(params[i].indexOf("=") + 1));
      }
   } //end-method
   
// --------------------------------------------------------------------------
    
   /** Getter for property isGrouped.
    * @return Value of property isGrouped.
    *
    */
   public boolean isGrouped() {
      return grouped;
   } //end-method
   
// --------------------------------------------------------------------------
    
   /** Setter for property isGrouped.
    * @param isGrouped New value of property isGrouped.
    *
    */
   public void setGrouped(boolean isGrouped) {
      this.grouped = isGrouped;
   } //end-method
   
// --------------------------------------------------------------------------
    
   /** Getter for property group.
    * @return Value of property group.
    *
    */
   public java.lang.String getGroup() {
      return group;
   } //end-method
   
// --------------------------------------------------------------------------
    
   /** Setter for property group.
    * @param group New value of property group.
    *
    */
   public void setGroup(java.lang.String group) {
      this.group = group;
   } //end-method
   
// --------------------------------------------------------------------------
    
   /** Getter for property encodingTypes.
    * @return Value of property encodingTypes.
    *
    */
   public java.util.Enumeration getEncodingTypes() {
      return getResources("vobject.ENCODING");
   } //end-method
// --------------------------------------------------------------------------
    
   /** Getter for property keyTypes.
    * @return Value of property keyTypes.
    *
    */
   public java.util.Enumeration getKeyTypes() {
      return getResources("vobject.vCard.KEY");
   } //end-method
   
// --------------------------------------------------------------------------
    
   /** Getter for property soundTypes.
    * @return Value of property soundTypes.
    *
    */
   public java.util.Enumeration getSoundTypes() {
      return getResources("vobject.vCard.SOUND");
   } //end-method
   
// --------------------------------------------------------------------------
    
   /** Getter for property valueTypes.
    * @return Value of property valueTypes.
    *
    */
   public java.util.Enumeration getValueTypes() {
      return getResources("vobject.VALUE");
   } //end-method

// ==========================================================================
    
}