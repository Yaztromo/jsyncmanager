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
// $Id: vObject.java,v 1.4 2004/08/09 04:52:49 dingodave Exp $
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
 * <br>Last modified by: $Author: dingodave $ on $Date: 2004/08/09 04:52:49 $.
 * @version $Revision: 1.4 $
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
   
   protected PropertyList properties = null;
   
   private int lineno = -1;
   
   private String group = null;
   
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
   
   public vObject(vFoldedFile file, Integer tmplineno) throws ParseException, IOException {
      this();
      setLineno(tmplineno.intValue());
      parse(file, getLineno());
   } //end-constructor
   
   // ==========================================================================
   
   protected void parse(vFoldedFile file, int tmplineno) throws ParseException {
      String line = null;
      Vector objlines = null;
      
      setLineno(tmplineno);
      line = (String)file.get(getLineno());
      
      while (this.lineno < file.size()) {
         if (line.startsWith(BEGIN)) {
            if (isStarted()) {
               vProperty tmpobj = new vProperty(file, new Integer(getLineno()));
               break;
            }
            else {
               setStarted(true);
               setName(line.substring(line.indexOf(":") + 1));
               setLineno(getLineno() + 1);
            }
         }
         else {
            if (line.startsWith(END)) {
               setLineno(getLineno() + 1);
               break;
            }
            else {
               vObject tmpobj = getVObjectClass(file, lineno);
               if (tmpobj == null) {
                  getProperties().add(new vProperty(file, new Integer(lineno)));
                  setLineno(lineno + 1);
               }
               else {
                  getProperties().add(tmpobj);
                  setLineno(tmpobj.getLineno());
               }
            }
         }
         
         line = (String)file.get(getLineno());
      }
      if (!checkMandatory()) {
         throw(new ParseException("Mandatory properties not found", 0));
      }
      if (!checkExclusive()) {
         throw(new ParseException("Mutually exclusive properties found", 0));
      }
   } // end-method
   
   // --------------------------------------------------------------------------
   
   public vObject getVObjectClass(vFoldedFile file, int lineno) throws java.text.ParseException {
      vObject obj = null;
      String tmpstr = null;
      
      try {
         Class params[] = {Class.forName("org.jSyncManager.API.Conduit.Tools.vTypes.vCommon.vFoldedFile"), Class.forName("java.lang.Integer")};
         Object paramobjs[] = {file, new Integer(lineno)};
         
         String tmpname = parseName(file.getLine(lineno));
         if (tmpname != null) {
            tmpstr = this.resources.get(tmpname.toUpperCase(), "VOBJECT." + tmpname.toUpperCase());
            if (tmpstr != null) {
               obj = (vObject)Class.forName(tmpstr).getConstructor(params).newInstance(paramobjs);
            }
         }
      }
      catch (java.lang.ClassNotFoundException exc) {
         throw(new java.text.ParseException("Invalid object:\nNo such class found (" + tmpstr + "):\n" + exc.getMessage(), 0));
      }
      catch (java.lang.NoSuchMethodException exc) {
         throw(new java.text.ParseException("Invalid object:\nNo such constructor found (" + exc.getMessage(), 0));
      }
      catch (java.lang.InstantiationException exc) {
         throw(new java.text.ParseException("Invalid object: Instantiation Exception (" + tmpstr + ":\n" + exc.getMessage(), 0));
      }
      catch (java.lang.IllegalAccessException exc) {
         throw(new java.text.ParseException("Invalid object: Illegal Access (" + tmpstr + ":\n" + exc.getMessage(), 0));
      }
      catch (java.lang.reflect.InvocationTargetException exc) {
         throw(new java.text.ParseException("Invalid invocation of " + tmpstr, 0));
      }
      
      return obj;
      
   } //end-method
   
   // --------------------------------------------------------------------------
   
   protected String parseName(String tmpline) throws java.text.ParseException {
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
               tmpname = line.substring(0, line.indexOf(":"));
            }
         }
         else {
            throw new java.text.ParseException("Error parsing line: Invalid format\n(" + line + ")", 0);
         }
      }
      
      return tmpname;
   } // end-method
   
   // --------------------------------------------------------------------------
   
   protected boolean checkMandatory() {
      boolean result = true;
      
      HashMap res = getResources().getAll(getName().toUpperCase() + ".MANDATORY");
      if  (res != null && res.size() > 0) {
         Iterator iter = res.entrySet().iterator();
         while (iter.hasNext()) {
            Map.Entry entry = (Map.Entry)iter.next();
            String tmpname = (String)entry.getValue();
            boolean found = false;
            
            for (int i = 0; !found && i < this.getProperties().size(); i++) {
               vObject tmpobj = (vObject)getProperties().elementAt(i);
               // If comma-separated, at least ONE of the list must be present, but more than one
               // of the list MAY be present
               if (tmpname.indexOf(",") != -1) {
                  String names[] = tmpname.split(",");
                  for (int nameindex = 0; !found && nameindex < names.length; nameindex++) {
                     found = names[nameindex].equals(tmpobj.getName());
                  }
               }
               else {
                  if (tmpname.indexOf("|") != -1) {
                     // If "pipe"-separated, ONLY ONE of the list may be present.
                     String names[] = tmpname.split("|");
                     if (!found && names.length > 1) {
                        boolean found2 = false;
                        for (int nameindex = 0; nameindex < names.length; nameindex++) {
                           if (names[nameindex].equals(tmpobj.getName())) {
                              // If already found, this is an error...
                              if (found2) {
                                 found = false;
                                 break;
                              }
                              else {
                                 found = true;
                              }
                           }
                        }
                     }
                  }
                  else {
                     if (tmpname.equals(tmpobj.getName())) {
                        found = true;
                     }
                  }
               }
            }
            if (!found) {
               result = false;
               break;
            }
         }
      }
      
      return result;
   }
   
   // --------------------------------------------------------------------------
   
   protected boolean checkInclusiveMandatory() {
      boolean result = false;
      
      HashMap res = getResources().getAll(getName().toUpperCase() + ".MANDATORY");
      if  (res != null && res.size() > 0) {
         Iterator iter = res.entrySet().iterator();
         while (iter.hasNext()) {
            Map.Entry entry = (Map.Entry)iter.next();
            String tmpname = (String)res.get((String)entry.getValue());
            boolean found = false;
            for (int i = 0; !found && i < this.getProperties().size(); i++) {
               vObject tmpobj = ((vObject)getProperties().elementAt(i));
               found = tmpobj.getName().equals(tmpname);

               // If plus-separated, if at least ONE of the list is found, then ALL 
               // elements must be found.
               if (found && tmpname.indexOf("+") != -1) {
                  // If "pipe"-separated, ONLY ONE of the list may be present.
                  String names[] = tmpname.split("+");
                  if (names.length > 1) {
                     boolean found2 = false;
                     for (int nameindex = 0; nameindex < names.length; nameindex++) {
                        if (names[nameindex].equals(tmpobj.getName())) {
                           found2 = true;
                           break;
                        }
                     }
                     if (!found2) {
                        result = false;
                        break;
                     }
                  }
               }
            }
         }
      }
      
      return result;
   }
   
   // --------------------------------------------------------------------------
   
   protected boolean checkExclusive() {
      boolean result = false;
      
      HashMap res = getResources().getAll(getName().toUpperCase() + ".EXCLUSIVE");
      if  (res != null && res.size() > 0) {
         Iterator iter = res.entrySet().iterator();
         while (iter.hasNext()) {
            Map.Entry entry = (Map.Entry)iter.next();
            String tmpname = (String)res.get((String)entry.getValue());
            boolean found = false;
            
            for (int i = 0; !found && i < this.getProperties().size(); i++) {
               found = ((vObject)getProperties().elementAt(i)).getName().equals(tmpname);
            }
            if (found) {
               // if an exclusive property has not been found (result == false)
               // set result == true and keep scanning
               if (!result) {
                  result = true;
               }
               // If an exclusive property has already been found, this is an error
               else {
                  result = false;
                  break;
               }
            }
         }
      }
      else {
         result = true;
      }
      
      return result;
   }
   
   // --------------------------------------------------------------------------
   
   public String format() {
      String tmpstr = BEGIN + ":" + getName().toUpperCase() + CRLF;
      
      java.util.Enumeration iter = getProperties().elements();
      while (iter.hasMoreElements()) {
         java.lang.Object tmpobj = iter.nextElement();
         tmpstr += ((vObject)tmpobj).format() + CRLF;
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
               tmpstr += ((vObject)tmpvec.getProperties().elementAt(i)).toString();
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
   public PropertyList getProperties() {
      return properties;
   } // end-method
   
   // --------------------------------------------------------------------------
   
   /**
    * Setter for property properties.
    * @param properties New value of property properties.
    *
    * @throws PropertyVetoException if some vetoable listeners reject the new value
    */
   public void setProperties(org.jSyncManager.API.Conduit.Tools.vTypes.vCommon.PropertyList properties) {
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
   
   // --------------------------------------------------------------------------
   
   /**
    * Getter for property lineno.
    * @return Value of property lineno.
    */
   public int getLineno() {
      return lineno;
   } // end-method
   
   // --------------------------------------------------------------------------
   
   /**
    * Setter for property lineno.
    * @param lineno New value of property lineno.
    */
   protected void setLineno(int lineno) {
      this.lineno = lineno;
   }
   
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