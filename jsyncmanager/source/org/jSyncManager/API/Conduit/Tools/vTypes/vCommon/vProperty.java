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
// $Id: vProperty.java,v 1.6 2004/08/11 22:08:59 dingodave Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Conduit.Tools.vTypes.vCommon;

import java.io.BufferedReader;
import java.io.IOException;
import java.text.ParseException;
import java.util.*;

import org.jSyncManager.API.Protocol.Util.DLPRecord;

/** Common ancestor for vProperty types.
 *
 * @see org.jSyncManager.API.Protocol.Util.DLPRecord
 *
 * @author David A. Bartmess &lt;dingodave@edingo.net&gt;.
 * <br>Last modified by: $Author: dingodave $ on $Date: 2004/08/11 22:08:59 $.
 * @version $Revision: 1.6 $
 */
public class vProperty extends org.jSyncManager.API.Conduit.Tools.vTypes.vCommon.vObject {
   private String name = null;
   private java.lang.Object value = null;
   private Hashtable params = null;
   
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
    * @param file a vFoldedFile instance.
    * @param lineno the line number to start the property from.
    * @throws ParseException in case of String parsing not containing valid content.
    */
   public vProperty(vFoldedFile file) throws java.text.ParseException {
      this();
      parse(file);
   } // end-constructor

// --------------------------------------------------------------------------
    
   /**
    * Parses a String for property values and parameters.
    * @param file a vFoldedFile instance.
    * @param tmplineno the line number to start the parse from.
    * @throws ParseException in case of String parsing not containing valid content.
    */   
   protected void parse(vFoldedFile file) throws java.text.ParseException {
      try {
         String tmpline = file.getLine();

         setName(parseName(tmpline));
         if (tmpline.indexOf(";") >= 0 && tmpline.indexOf(";") < tmpline.indexOf(":")) {
            tmpline = tmpline.substring(tmpline.indexOf(";") + 1);
            setValue(tmpline.substring(tmpline.indexOf(":") + 1));
            parseParams(tmpline.substring(0, tmpline.indexOf(":")));
         }
         else {
            setValue(tmpline.substring(tmpline.indexOf(":") + 1));
         }
      }
      catch (java.io.EOFException exc) {
         // do nothing
      }
   } //end-method
   
// --------------------------------------------------------------------------
    
   private void parseParams(String paramstr) throws ParseException {
      if (paramstr != null) {
         String paramstrs[] = paramstr.split(";");
         
         for (int i = 0; i < paramstrs.length; i++) {
            String paramtmp = paramstrs[i];
            if (paramtmp.indexOf("=") >= 0) {
               String paramName = paramtmp.substring(0, paramtmp.indexOf("="));
               String paramValue = paramtmp.substring(paramtmp.indexOf("=") + 1);
               if (paramName.equals("VALUE")) {
                  String tmpstr = this.getResources().get("VOBJECT", paramValue.toUpperCase());
                  if (tmpstr != null) {
                     if ((paramValue.toUpperCase().equals("DATE") ||
                        paramValue.toUpperCase().equals("DATE-TIME") ||
                        paramValue.toUpperCase().equals("PERIOD")) &&
                        ((String)getValue()).indexOf(",") >= 0) {
                           tmpstr = this.getResources().get("VOBJECT", "DATESET");
                     }
                     try {
                        Class tmpclass = Class.forName("java.lang.String");
                        Class params[] = {tmpclass};
                        Object paramobjs[] = {(String)this.getValue()};
                        java.lang.reflect.Constructor construct = Class.forName(tmpstr).getConstructor(params);
                        vObject obj = (vObject)construct.newInstance(paramobjs);
                        setValue(obj);
                     }
                     catch (ClassNotFoundException exc) {
                        throw(new ParseException("Invalid parameter: Class Not Found Exception (" + tmpstr + "):\n" + exc.getMessage(), 0));
                     }
                     catch (java.lang.NoSuchMethodException exc) {
                        throw(new ParseException("Invalid parameter: No Such Method Exception (" + tmpstr + "):\n" + exc.getMessage(), 0));
                     }
                     catch (java.lang.InstantiationException exc) {
                        throw(new java.text.ParseException("Invalid parameter: Instantiation Exception (" + tmpstr + "):\n" + exc.getMessage(), 0));
                     }
                     catch (java.lang.IllegalAccessException exc) {
                        throw(new java.text.ParseException("Invalid parameter: Illegal Access (" + tmpstr + "):\n" + exc.getMessage(), 0));
                     }
                     catch (java.lang.reflect.InvocationTargetException exc) {
                        throw(new java.text.ParseException("Invalid parameter invocation of " + tmpstr, 0));
                     }
                  }
               }
               else {
                  getParams().put(paramName, paramValue);
               }
            }
            else {
               getParams().put(paramstrs[i], "");
            }
         }
      }
   } //end-method
   
// --------------------------------------------------------------------------
    
   /**
    * Formats the object in .vcs format, according to the RFC 2445.
    * See the specification at <A HREF="http://www.ietf.org/rfc/rfc2445.txt">http://www.ietf.org/rfc/rfc2445.txt</A>
    * @return RFC2445 specification-formatted String.
    */   
   public String format() {
      StringBuffer tmpstr = new StringBuffer();

      tmpstr.append(getName());
      java.util.Iterator iter = getParams().entrySet().iterator();
      while (iter.hasNext()) {
         java.util.Map.Entry entry = (java.util.Map.Entry)iter.next();
         tmpstr.append(";");tmpstr.append(entry.getKey());
         if (entry.getValue() != null && ((String)entry.getValue()).length() > 0) {
            tmpstr.append("=");
            tmpstr.append(entry.getValue());
         }
      }
      tmpstr.append(":");
      if (getValue() instanceof java.lang.String) {
         tmpstr.append(getValue());
      }
      else {
         tmpstr.append(((vObject)getValue()).format());
      }
      
      // According to RFC2445, lines should not be more than 75 "octets" long
      int count = 0;
      String newLine = System.getProperty("line.separator") + " ";

      while(tmpstr.length() > (count + 75)) {
         count+=75;
         tmpstr.insert(count, newLine);
         count+=newLine.length();
      } // end-while

      return tmpstr.toString();
   } //end-method
   
// --------------------------------------------------------------------------
    
   /**
    * Returns a string containing the information in the object.
    * @return String value of vProperty class.
    */   
   public String toString() {
      String tmpstr = new String();
      boolean params = false;

//      if (getResources().get("NAME." + getName().toUpperCase()) == null) {
      if (getName() != null) {
         tmpstr += getName();
      }
      if (getGroup() != null) {
         tmpstr += " (Group: " + getGroup() + ")";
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

// --------------------------------------------------------------------------
    
   /** Equality method for Property instance.
    * Equal only if name == obj.getName().
    * @param o Object - Must be Property instance.
    * @return boolean true if equal, false if not.
    */
   public boolean equals(Object o) {
      return (o instanceof vProperty && ((vProperty)o).getName().equals(getName()));
   }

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
   
// ==========================================================================
    
}