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
// $Id: vCard.java,v 1.1 2004/07/26 21:38:53 dingodave Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Conduit.Tools.vTypes;

import java.io.BufferedReader;
import java.io.IOException;
import java.text.ParseException;
import java.util.*;
import org.jSyncManager.API.Protocol.Util.*;
import org.jSyncManager.API.Protocol.Util.StdApps.AddressRecord;
import org.jSyncManager.API.Conduit.Tools.vTypes.vCommon.*;
import org.jSyncManager.API.Conduit.Tools.vTypes.vEntity.*;

/**
 * vCard specification implementation for the AddressRecord API class.
 *
 * @see org.jSyncManager.API.Protocol.Util.StdApps.AddressRecord
 *
 * @author David A. Bartmess &lt;dingodave@edingo.net&gt;
 * <br>Last modified by: $Author: dingodave $ on $Date: 2004/07/26 21:38:53 $.
 * @version $Revision: 1.1 $
 */
public class vCard extends vObject {
   /**
    * Recordname type identifier for PDA database record.
    */   
   public static String RECORDNAME = "jSyncManagerAddressRecord";
    
   /**
    * AddressRecord variable.
    * @see org.jSyncManager.API.Protocol.Util.StdApps.AddressRecord
    */   
   public AddressRecord record = null;

// ==========================================================================
    
   /**
    * Creates a new default instance of vCard
    */
   public vCard() {
      super();
      getResources().setAddtlResources(java.util.ResourceBundle.getBundle("org.jSyncManager.API.Conduit.Tools.vTypes.Resources.Text.vCardResources", java.util.Locale.getDefault()));
   } // end-constructor
   
// --------------------------------------------------------------------------
    
   /**
    * Creates a new instance of vCard using input from BufferedReader
    * @param file a vFoldedFile object.
    * @param lineno the line number to use.
    * @throws ParseException Text parsing exception
    * @throws IOException IOException from BufferedReader input
    */   
   public vCard(vFoldedFile file, Integer lineno) throws ParseException {
      this();
      parse(file, lineno.intValue());
   } // end-constructor
   
// --------------------------------------------------------------------------
    
    /**
     * Create new JSXMLDocument with given AddressRecord.
     * @param rec AddressRecord
     * @throws ParseException in case of parsing exception from AddressRecord information.
     * @throws IOException in case of I/O exception.
     */
    public vCard(AddressRecord rec) throws ParseException, IOException {
        super(rec);
        insertRecord(rec);
    } // end-constructor
    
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
                  tmpnote += CRLF;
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
   public PropertyList getProperties() {
      if (properties == null) {
         properties = new PropertyList();
      }
      return properties;
   } // end-method
   
// --------------------------------------------------------------------------
    
   /**
    * Setter for property properties.
    * @param properties New value of property properties.
    */
   public void setProperties(PropertyList properties) {
      this.properties = properties;
   } // end-method
   
// --------------------------------------------------------------------------
    
   /**
    * Getter for property record.
    * @return Value of property record.
    */
   public org.jSyncManager.API.Protocol.Util.StdApps.AddressRecord getRecord() {
      return record;
   }
   
// --------------------------------------------------------------------------
    
   /**
    * Setter for property record.
    * @param rec New value of property record.
    */
   public void setRecord(org.jSyncManager.API.Protocol.Util.StdApps.AddressRecord rec) {
      this.record = rec;
      ((vName)getProperty("N")).setRecord(rec);
      ((vAddress)getProperty("ADR")).setRecord(rec);
      ((vOrg)getProperty("ORG")).setRecord(rec);
   }
   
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
            vObjectSet set = new vObjectSet(argv[0]);
            Iterator iter = set.iterator();
            while (iter.hasNext()) {
               vObject tmp = (vObject)iter.next();
               java.lang.System.out.println("FORMATTED:" + CRLF + tmp.format() + CRLF);
               java.lang.System.out.println("toString():" + CRLF + tmp.toString());
            }
         }
         catch (java.text.ParseException exc) {
            System.err.println(exc.getMessage());
            exc.printStackTrace(System.err);
         }
         catch (java.io.EOFException exc) {
            System.err.println(exc.getMessage());
            exc.printStackTrace(System.err);
         }
         catch (java.io.IOException exc) {
            System.err.println(exc.getMessage());
            exc.printStackTrace(System.err);
         }
      }
   } // end-method

// ==========================================================================
    
}
