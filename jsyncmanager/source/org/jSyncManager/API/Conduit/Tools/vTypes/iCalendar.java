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
// $Id: vCalendar.java,v 1.2 2004/06/15 01:38:05 dingodave Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Conduit.Tools.vTypes;

import java.io.*;
import java.util.*;

import org.jSyncManager.API.Protocol.Util.*;
import org.jSyncManager.API.Protocol.Util.StdApps.DateBookRecord;
import org.jSyncManager.API.Conduit.Tools.vTypes.vCommon.*;
import org.jSyncManager.API.Conduit.Tools.vTypes.iEntity.*;

/**
 * vCalendar specification implementation for the DateBookRecord API class.
 *
 * @see org.jSyncManager.API.Protocol.Util.StdApps.DateBookRecord
 *
 * @author David A. Bartmess &lt;dingodave@edingo.net&gt;
 * <br>Last modified by: $Author: dingodave $ on $Date: 2004/06/15 01:38:05 $.
 * @version $Revision: 1.2 $
 */
public class iCalendar extends vObject {
   private static java.util.ResourceBundle iCalendarResources = java.util.ResourceBundle.getBundle("org.jSyncManager.API.Conduit.Tools.vTypes.Resources.Text.iCalendarResources");
   public static String RECORDNAME = "jSyncManagerDateBookRecord";
   
   DateBookRecord record = null;
    
// ==========================================================================
    
   /**
    * Creates a new default instance of vCard
    */
   public iCalendar() {
      super();
      getResources();
   } // end-constructor
   
// --------------------------------------------------------------------------
    
   /**
    * Creates a new instance of vCard using input from a vFoldedFile instance.
    * @param file vFoldedFile from which the parser gets each line.
    * @throws ParseException Text parsing exception
    * @throws vParseException from <code>parse(vFoldedFile)</code>.
    */   
   public iCalendar(vFoldedFile file) throws vParseException {
      parse(file);
   } // end-constructor
   
// --------------------------------------------------------------------------
    
    /** Create new JSXMLDocument with given DateBookRecord.
     * @param rec DateBookRecord
     */
    public iCalendar(DateBookRecord rec) throws vParseException, java.io.IOException {
        super(rec);
        importRecord(rec);
    } // end-constructor
    
// ==========================================================================
    
   protected void parse(vFoldedFile file) throws vParseException {
//      String line = null;
//      vObject tmpprop = null;
      
      super.parse(file);
      
//      while (line != null) {
//         if (line.length() == 0) {
//             lineno++;
//             line = file.getLine(lineno);
//            continue;
//         }
//         if (!isStarted()) {
//            continue;
//         }
//         if (line.trim().equalsIgnoreCase(END)) {
//            setStarted(false);
//            break;
//         }
//         
//         if (line.trim().startsWith(BEGIN + ":VEVENT")) {
//            tmpprop = new iEvent(file, lineno);
//         }
//         else if (line.trim().startsWith(BEGIN + ":VTODO")) {
//            tmpprop = new iTodo(file, lineno);
//         }
//         else if (line.trim().startsWith(BEGIN + ":VJOURNAL")) {
//            tmpprop = new iJournal(file, lineno);
//         }
//         else if (line.trim().startsWith(BEGIN + ":VFREEBUSY")) {
//            tmpprop = new iFreeBusy(file, lineno);
//         }
//         else if (line.trim().startsWith(BEGIN + ":VTIMEZONE")) {
//            tmpprop = new iTimezone(file, lineno);
//         }
//         else {
//            tmpprop = new vProperty(reader);
//         }
//         
//         getProperties().addElement(tmpprop);
//      }
      
      checkMandatory();
   } // end-method
   
// --------------------------------------------------------------------------
    
   private void setDateBookRecord() {
      DateBookRecord rec = new DateBookRecord();
      vProperty tmp = null;
      String tmpnote = new String();
      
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
    * Format for vCard output according to vCard specifications
    * @return vCard formatted String representation
    */   
   public String format() {
      String tmpstr = BEGIN + ":" + CRLF;
      
      tmpstr += super.format();
      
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
                  tmpstr += ((vProperty)tmpvec.elementAt(i)).toString() + "\n";
               }
            }
         }
      }
      return tmpstr;
   } // end-method
   
   /**
    * Getter for property record.
    * @return Value of property record.
    */
   public org.jSyncManager.API.Protocol.Util.StdApps.DateBookRecord getRecord() {
      return record;
   }
   
   /**
    * Setter for property record.
    * @param rec New value of property record.
    */
   public void importRecord(org.jSyncManager.API.Protocol.Util.StdApps.DateBookRecord rec) {
      this.record = rec;
   }
   
   protected vObject parse(String line) throws java.text.ParseException, java.io.IOException {
      vObject tmpobj = null;
      
      return tmpobj;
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
        catch (vParseException exc) {
           System.err.println(exc.getMessage());
           exc.printStackTrace(System.err);
        }
        catch (EOFException exc) {
           System.err.println(exc.getMessage());
           exc.printStackTrace(System.err);
        }
        catch (IOException exc) {
           System.err.println(exc.getMessage());
           exc.printStackTrace(System.err);
        }
     }
  } // end-method

// ==========================================================================
    
}
