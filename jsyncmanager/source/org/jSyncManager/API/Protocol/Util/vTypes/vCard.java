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
// $Id: JSXMLDocument.java,v 3.2 2003/12/21 16:46:51 dingodave Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util.vTypes;

import java.io.BufferedReader;
import java.io.IOException;
import java.text.ParseException;
import java.util.Vector;
import org.jSyncManager.API.Protocol.Util.*;
import org.jSyncManager.API.Protocol.Util.StdApps.AddressRecord;
import org.jSyncManager.API.Protocol.Util.vTypes.vCommon.*;

/**
 * vCard specification implementation for the AddressRecord API class.
 *
 * @see org.jSyncManager.API.Protocol.Util.StdApps.AddressRecord
 *
 * @author David A. Bartmess &lt;dingodave@edingo.net&gt;
 * <br>Last modified by: $Author: dingodave $ on $Date: 2003/12/21 16:46:51 $.
 * @version $Revision: 3.2 $
 */
public class vCard extends vObject {
   private static java.util.ResourceBundle vObjectResources = java.util.ResourceBundle.getBundle("org.jSyncManager.API.Protocol.Util.vTypes.Resources.Text.JSyncManVObjectResources");
   public static String RECORDNAME = "jSyncManagerAddressRecord";
   
   private static String BEGIN = vObjectResources.getString("vobject.vCard.BEGIN");
   private static String END = vObjectResources.getString("vobject.vCard.END");
    
   AddressRecord record = null;
    
// ==========================================================================
    
   /**
    * CR-LF sequence from vCard specification
    */   
   public static final String CRLF = "\r\n";
   
// --------------------------------------------------------------------------
    
   /**
    * Creates a new default instance of vCard
    */
   public vCard() {
      super();
   } // end-constructor
   
// --------------------------------------------------------------------------
    
   /**
    * Creates a new instance of vCard using input from BufferedReader
    * @param reader BufferedReader input stream
    * @throws ParseException Text parsing exception
    * @throws IOException IOException from BufferedReader input
    */   
   public vCard(BufferedReader reader) throws ParseException, IOException {
      parseEntity(reader);
   } // end-constructor
   
// --------------------------------------------------------------------------
    
    /** Create new JSXMLDocument with given AddressRecord.
     * @param rec AddressRecord
     */
    public vCard(AddressRecord rec) throws ParseException, IOException {
        super(rec);
        insertRecord(rec);
    } // end-constructor
    
// --------------------------------------------------------------------------
    
   private void parseEntity(BufferedReader reader) throws ParseException, IOException {
      String line = null;
      vProperty tmpprop = null;
      
      super.parse(reader);
      
      while ((line = reader.readLine()) != null) {
         if (line.length() == 0) {
            continue;
         }
         if (!isStarted()) {
            continue;
         }
         if (line.trim().equalsIgnoreCase(END)) {
            setStarted(false);
            break;
         }
         
         if (line.trim().startsWith("AGENT:")) {
            tmpprop = new vAgent(reader);
         }
         else if (line.trim().startsWith("N:")) {
            tmpprop = new vName(line);
         }
         else if (line.trim().startsWith("ORG:")) {
            tmpprop = new vOrg(line);
         }
         else if (line.trim().startsWith("ADR:")) {
            tmpprop = new vAddress(line);
         }
         else {
            tmpprop = new vCardProperty(line);
         }
         
         if (tmpprop.isGrouped()) {
            vPropertyGroup group = findGroup(tmpprop.getGroup());
            boolean found = false;
            
            for (int i = 0; i < getProperties().size(); i++) {
               if (((vPropertyGroup)getProperties().elementAt(i)) instanceof vPropertyGroup &&
               ((vPropertyGroup)getProperties().elementAt(i)).getName().equals(group.getName())) {
                  ((vPropertyGroup)getProperties().elementAt(i)).addElement(tmpprop);
                  found = true;
                  break;
               }
            }
            if (!found) {
               group.add(tmpprop);
               getProperties().addElement(group);
            }
         }
         else {
            getProperties().addElement(tmpprop);
         }
      }
   } // end-method
   
// --------------------------------------------------------------------------
    
   private vPropertyGroup findGroup(String groupname) {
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
    
   private void setAddressRecord() {
      AddressRecord rec = new AddressRecord();
      vProperty tmp = null;
      String tmpnote = new String();
      
      if ((tmp = (vName)getProperty("N")) != null) {
         vName tmpname = (vName)tmp;
         if (tmpname.getSurname() != null) {
            rec.setSurname(tmpname.getSurname());
         }
         if (tmpname.getGivenName() != null) {
            if (tmpname.getMiddleName() != null) {
               rec.setGivenName(tmpname.getGivenName() + " " + tmpname.getMiddleName());
            }
            else {
               rec.setGivenName(tmpname.getGivenName());
            }
         }
      }
      if ((tmp = (vAddress)getProperty("ADR")) != null) {
         vAddress tmpaddr = (vAddress)tmp;
      }
      if ((tmp = (vOrg)getProperty("ORG")) != null) {
         vOrg tmporg = (vOrg)tmp;
         if (tmporg.getOrg() != null) {
            rec.setCompany(tmporg.getOrg());
         }
         if (tmporg.getUnits() != null && tmporg.getUnits().size() > 0) {
            for (int i = 0; i < tmporg.getUnits().size(); i++) {
               if (tmpnote.length() > 0) {
                  tmpnote += "\n";
               }
               tmpnote += "Org. Unit: " + (String)tmporg.getUnits().elementAt(i);
            }
         }
      }
      
   } // end-method
   
// --------------------------------------------------------------------------
    
   /**
    * Getter for property properties.
    * @return vProperty value of property.
    * @param key String key checked against resource list of type names for vCard
    */
   public vProperty getProperty(String key) {
      vProperty tmp = null;
      
      for (int i = 0; i < properties.size(); i++) {
         vProperty tmpprop = ((vProperty)getProperties().elementAt(i));
         if (tmpprop.getName().equals(key)) {
            tmp = (vProperty)getProperties().elementAt(i);
         }
      }
      return tmp;
   } // end-method
   
// --------------------------------------------------------------------------
    
   /**
    * Getter for property properties.
    * @return Value of property properties.
    */
   public java.util.Vector getProperties() {
      if (properties == null) {
         properties = new Vector(1,1);
      }
      return properties;
   } // end-method
   
// --------------------------------------------------------------------------
    
   /**
    * Setter for property properties.
    * @param properties New value of property properties.
    */
   public void setProperties(java.util.Vector properties) {
      this.properties = properties;
   } // end-method
   
// --------------------------------------------------------------------------
    
   /**
    * Format for vCard output according to vCard specifications
    * @return vCard formatted String representation
    */   
   public String format() {
      String tmpstr = BEGIN + ":" + CRLF;
      
      tmpstr += super.format();
      
      tmpstr += END;
      return tmpstr;
   } // end-method
   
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
            tmpstr += ((vProperty)tmpobj).toString() + "\n";
         }
         else {
            if (tmpobj instanceof vPropertyGroup) {
               vPropertyGroup tmpvec = (vPropertyGroup)tmpobj;
               tmpstr += tmpvec.getName() + "\n";
               for (int i = 0; i < tmpvec.size(); i++) {
                  tmpstr += ((vCardProperty)tmpvec.elementAt(i)).toString() + "\n";
               }
            }
         }
      }
      return tmpstr;
   } // end-method
   
// --------------------------------------------------------------------------
    
   /** Main test method
    * @param argv String[]
    */
   public static void main(String argv[]) {
      if (argv.length < 1) {
         System.out.println("Syntax error");
      }
      else {
         try {
            BufferedReader reader = new java.io.BufferedReader(new java.io.FileReader(argv[0]));
            while (reader.ready()) {
               vCard card = new vCard(reader);
               java.lang.System.out.println("FORMATTED:\n" + card.format() + "\n");
               java.lang.System.out.println("toString():\n" + card.toString());
            }
         }
         catch (java.text.ParseException exc) {
            System.err.println(exc.getMessage());
            exc.printStackTrace(System.err);
         }
         catch (java.io.IOException exc) {
            System.err.println(exc.getMessage());
            exc.printStackTrace(System.err);
         }
      }
   } // end-method

   /**
    * Getter for property record.
    * @return Value of property record.
    */
   public org.jSyncManager.API.Protocol.Util.StdApps.AddressRecord getRecord() {
      return record;
   }
   
   /**
    * Setter for property record.
    * @param record New value of property record.
    */
   public void setRecord(org.jSyncManager.API.Protocol.Util.StdApps.AddressRecord rec) {
      this.record = rec;
      ((vName)getProperty("N")).setRecord(rec);
      ((vAddress)getProperty("ADR")).setRecord(rec);
      ((vOrg)getProperty("ORG")).setRecord(rec);
   }
   
// ==========================================================================
    
}
