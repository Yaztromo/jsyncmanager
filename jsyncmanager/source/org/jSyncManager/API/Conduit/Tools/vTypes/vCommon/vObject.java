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
// $Id: vObject.java,v 1.11 2004/11/14 18:54:01 dingodave Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Conduit.Tools.vTypes.vCommon;

import java.beans.PropertyVetoException;
import java.io.IOException;
import java.text.ParseException;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Vector;

import org.jSyncManager.API.Protocol.Util.DLPRecord;

/** Base object class for vTypes.
 *
 * @author dingodave
 * <br>Last modified by: $Author: dingodave $ on $Date: 2004/11/14 18:54:01 $.
 * @version $Revision: 1.11 $
 */
public abstract class vObject extends org.jSyncManager.API.Protocol.Util.DLPRecord {
   /** Standard line terminator for .vcs files */
   public static final String CRLF = "\r\n";
   
   /** Designator for beginning of vObject instantiated class type. */
   public static final String BEGIN = "BEGIN";
   
   /** Designator for end of vObject instantiated class type. */
   public static final String END = "END";
   
   // ==========================================================================
   
   /** Vector of vProperty lines (vs actual vProperty instances). */
   private Vector lines = new Vector(1,1);
   
   private String name = this.getClass().getName().substring(this.getClass().getName().lastIndexOf((int)'.')+1);
   
   private vResource resources = new vResource(name + "Resources");
   
   private boolean started = false;
   
   private boolean singleInstance = false;
   
   protected vPropertyList properties = null;
   
   private String group = null;
   
   // ==========================================================================
   
   /** Creates a new instance of vCalendar */
   public vObject() {
      super();
   } //end-constructor
   
   // --------------------------------------------------------------------------
   
   public vObject(DLPRecord record) throws vParseException, IOException {
      super(record);
   } //end-constructor
   
   // --------------------------------------------------------------------------
   
   public vObject(vFoldedFile file) throws vParseException, IOException {
      this();
      parse(file);
   } //end-constructor
   
   // --------------------------------------------------------------------------
   
   /** Creates a new instance of vFoldedLine
    * @param inputfile java.io.InputStreamReader
    */
   public vObject(java.io.InputStreamReader inputfile) throws java.io.IOException, vParseException {
      this(new java.io.BufferedReader(inputfile));
   }   
   
   // --------------------------------------------------------------------------
   
   /** Creates a new instance of vFoldedLine.
    * @param reader java.io.BufferedReader
    */
   public vObject(java.io.BufferedReader reader) throws java.io.IOException, vParseException {
      this();
      parse(new vFoldedFile(reader));
   }   

// ==========================================================================
   
   protected void parse(vFoldedFile file) throws vParseException {
      String line = null;
      Vector objlines = null;

      try {
         line = (String)file.getLine();

         while (line != null) {
            if (line.startsWith(BEGIN)) {
               if (isStarted()) {
//                  setName(line.substring(line.indexOf(":") + 1));
                  vObject tmpobj = getVObjectClass(file);
                  if (tmpobj == null) {
                     getProperties().add(new vProperty(file));
                     file.incrementLineno();
                  }
                  else {
                     getProperties().add(tmpobj);
                  }
               }
               else {
                  setStarted(true);
                  setName(line.substring(line.indexOf(":") + 1));
                  file.incrementLineno();
               }
            }
            else {
               if (line.startsWith(END)) {
                  setStarted(false);
                  file.incrementLineno();
                  break;
               }
               else {
                  vObject tmpobj = getVObjectClass(file);
                  if (tmpobj == null) {
                     getProperties().add(new vProperty(file));
                     file.incrementLineno();
                  }
                  else {
                     getProperties().add(tmpobj);
                     file.incrementLineno();
                  }
               }
            }

            line = file.getLine();
         }
      }
      catch (java.io.EOFException exc) {
         //Do nothing
      }
      checkMandatory();
   } // end-method
   
   // --------------------------------------------------------------------------
   
   public vObject getVObjectClass(vFoldedFile file) throws vParseException {
      vObject obj = null;
      String tmpstr = null;
      
      try {
         Class params[] = {Class.forName("org.jSyncManager.API.Conduit.Tools.vTypes.vCommon.vFoldedFile")};
         Object paramobjs[] = {file};
         
         String tmpname = parseName(file.getLine());
         if (tmpname != null) {
            tmpstr = this.getResources().get("VOBJECT", tmpname.toUpperCase());
            if (tmpstr != null) {
               obj = (vObject)Class.forName(tmpstr).getConstructor(params).newInstance(paramobjs);
            }
         }
      }
      catch (java.io.EOFException exc) {
         // do nothing
      }
      catch (java.lang.ClassNotFoundException exc) {
         throw(new vParseException("Invalid object:\nNo such class found (" + tmpstr + "):\n" + exc.getMessage()));
      }
      catch (java.lang.NoSuchMethodException exc) {
         throw(new vParseException("Invalid object:\nNo such constructor found (" + exc.getMessage() + ")"));
      }
      catch (java.lang.InstantiationException exc) {
         throw(new vParseException("Invalid object: Instantiation Exception (" + tmpstr + "):\n" + exc.getMessage()));
      }
      catch (java.lang.IllegalAccessException exc) {
         throw(new vParseException("Invalid object: Illegal Access (" + tmpstr + "):\n" + exc.getMessage()));
      }
      catch (java.lang.reflect.InvocationTargetException exc) {
         throw(new vParseException(exc.getCause() != null ? exc.getCause() : exc));
      }
      
      return obj;
      
   } //end-method
   
   // --------------------------------------------------------------------------
   
   protected String parseName(String tmpline) throws vParseException {
      String tmpname = null;
      String line = tmpline;
      
      if (line.length() <= 0) {
         tmpname = null;
      }
      else {
         if ((line.indexOf(".") >= 0 && line.indexOf(".") < line.indexOf(";")) && line.indexOf(".") < line.indexOf(":")) {
            setGroup(line.substring(0, line.indexOf(".")));
            line = line.substring(line.indexOf(".") + 1);
         }
         if (line.indexOf(":") != -1) {
            if (line.indexOf(";") > 0) {
               /** Not doing grouping at this time */
               if (line.indexOf(".") >= 0 && line.indexOf(".") < line.indexOf(":") && line.indexOf(".") < line.indexOf(";")) {
                  line = line.substring(line.indexOf(".") + 1);
               }
               
               if (line.indexOf(";") >= 0 && line.indexOf(";") < line.indexOf(":")) {
                  tmpname = line.substring(0, line.indexOf(";"));
               }
               else {
                  tmpname = line.substring(0, line.indexOf(":"));
               }
            }
            else {
               if (line.substring(0, line.indexOf(":")).equals("BEGIN")) {
                  tmpname = line.substring(line.indexOf(":") + 1);
               }
               else {
                  tmpname = line.substring(0, line.indexOf(":"));
               }
            }
         }
         else {
            throw new vParseException(line, 3);
         }
      }
      
      return tmpname;
   } // end-method
   
// --------------------------------------------------------------------------
   
   protected void checkMandatory() throws vParseException {
   }
   
// --------------------------------------------------------------------------
   
   protected void checkMandatoryEntry(String entry) throws vParseException {
      if (getProperties().getProperty(entry) == null) {
         vParseException exc = new vParseException(entry, 4);
         throw exc;
      }
   }
   
// --------------------------------------------------------------------------

   public void checkSingleEntry(String entry) throws vParseException {
      if (getProperties().getProperties(entry).size() > 1) {
         Iterator iter = getProperties().getProperties(entry).iterator();
         while (iter.hasNext()) {
            vObject prop = (vObject)iter.next();
            if (prop instanceof vProperty) {
               System.out.println("DEBUG: vProperty: " + ((vProperty)prop).getName() + "=" + ((vProperty)prop).getValue());
            }
            else if (prop instanceof vObject) {
               System.out.println("DEBUG: vObject: " + prop.toString());
            }
         }
         vParseException exc = new vParseException(entry, 0);
         throw exc;
      }
   }
   
// --------------------------------------------------------------------------
   
   public String format() {
      String tmpstr = BEGIN + ":" + getName().toUpperCase() + CRLF;
      
      java.util.Enumeration iter = getProperties().elements();
      while (iter.hasMoreElements()) {
         vObject tmpobj = (vObject)iter.nextElement();
         if (tmpobj instanceof vProperty) {
            tmpstr += ((vProperty)tmpobj).format() + CRLF;
         }
         else if (tmpobj instanceof vObject) {
            tmpstr += tmpobj.format() + CRLF;
         }
      }
      tmpstr += END + ":" + getName().toUpperCase();
      
      return tmpstr;
   } // end-method
   
// --------------------------------------------------------------------------
   
   /**
    * Convert to String output format
    * @return String representation of vCard
    */
   public String toString() {
      String tmpstr = new String();
      
      tmpstr += getName();
      tmpstr += CRLF;
      
      java.util.Enumeration iter = getProperties().elements();
      while (iter.hasMoreElements()) {
         java.lang.Object tmpobj = iter.nextElement();
         if (tmpobj instanceof vProperty) {
            vProperty tmpobj2 = ((vProperty)tmpobj);
            String newstr = tmpobj2.toString();
            tmpstr += newstr + CRLF;
         }
         else if (tmpobj instanceof vObject) {
            vObject tmpvec = (vObject)tmpobj;
            if (getResources().get("NAME." + tmpvec.getName().toUpperCase()) == null) {
               tmpstr += tmpvec.getName();
            }
            else {
               tmpstr += getResources().get("NAME." + tmpvec.getName().toUpperCase());
            }
            if (getGroup() != null) {
               tmpstr += " (Group: " + getGroup() + ")";
            }
            tmpstr += CRLF;
            for (int i = 0; i < tmpvec.getProperties().size(); i++) {
               tmpstr += ((vObject)tmpvec.getProperties().elementAt(i)).toString() + CRLF;
            }
         }
      }
      return tmpstr;
   } // end-method
   
// --------------------------------------------------------------------------
   
   /* Insert DLPRecord contents into parent element.
    * @param rec DLPRecord to be inserted.
    */
   public void importRecord(DLPRecord rec) {
      this.setRecordID(rec.getRecordID());
      this.setRecordID(rec.getIndex());
      this.setRecordID(rec.getRecordSize());
      this.setRecordID(rec.getAttributes());
      this.setRecordID(rec.getCategory());
   } // end-method
   
// --------------------------------------------------------------------------

/** Generates a data array from a set of object fields.
  * Subclasses that parse record data should implement this method so they can
  * reconstruct the data byte array from their object fields so it can be written back
  * to the handheld.
  */
protected void generateData() {
   super.generateData();
} // end-method

// --------------------------------------------------------------------------
   
   /**
    * Getter for property getname.
    * @return Value of property name.
    */
   public java.lang.String getName() {
      return name;
   } // end-method
   
// --------------------------------------------------------------------------
   
   /**
    * Setter for property name.
    * @param name New value of property name.
    */
   public void setName(java.lang.String name) {
      this.name = name;
   } // end-method
   
// --------------------------------------------------------------------------
   
   /**
    * Getter for property properties.
    * @return Value of property properties.
    */
   public vPropertyList getProperties() {
      if (properties == null) {
         properties = new vPropertyList();
      }
      return properties;
   } // end-method
   
// --------------------------------------------------------------------------
   
   /**
    * Setter for property properties.
    * @param properties New value of property properties.
    *
    * @throws PropertyVetoException if some vetoable listeners reject the new value
    */
   public void setProperties(org.jSyncManager.API.Conduit.Tools.vTypes.vCommon.vPropertyList properties) {
      this.properties = properties;
   } // end-method
   
   // --------------------------------------------------------------------------
   
   /**
    * Getter for property started.
    * @return Value of property started.
    */
   public boolean isStarted() {
      return started;
   } // end-method
   
   // --------------------------------------------------------------------------
   
   /**
    * Getter for property singleInstance.
    * @return Value of property singleInstance.
    */
   public boolean isSingleInstance() {
      String res = getResources().get(getName(), "SINGLE." + getName());
      if  (res != null) {
         singleInstance = true;
      }
      return singleInstance;
   } //end-method
   
   // --------------------------------------------------------------------------
   
   /**
    * Setter for property started.
    * @param started New value of property started.
    *
    * @throws PropertyVetoException if some vetoable listeners reject the new value
    */
   public void setStarted(boolean started) {
      this.started = started;
   } // end-method
   
   // --------------------------------------------------------------------------
   
   /**
    * Getter for property resources.
    * @return Value of property resources.
    */
   public org.jSyncManager.API.Conduit.Tools.vTypes.vCommon.vResource getResources() {
      return resources;
   } // end-method
   
   // --------------------------------------------------------------------------
   
   /**
    * Setter for property resources.
    * @param resources New value of property resources.
    */
   public void setResources(org.jSyncManager.API.Conduit.Tools.vTypes.vCommon.vResource resources) {
      this.resources = resources;
   } // end-method
   
  /**
    * Getter for property group.
    * @return Value of property group.
    */
   public java.lang.String getGroup() {
      return group;
   }
   
   /**
    * Setter for property group.
    * @param group New value of property group.
    */
   public void setGroup(java.lang.String group) {
      this.group = group;
   }
   
   // end-method
   
   // ==========================================================================
   
}