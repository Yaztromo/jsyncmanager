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
// $Id: vName.java,v 1.3 2004/08/07 06:01:32 dingodave Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Conduit.Tools.vTypes.vEntity;

import java.io.*;
import java.util.Vector;

import org.jSyncManager.API.Conduit.Tools.vTypes.vCommon.*;

/**
 * vCard Name specification implementation for the AddressRecord API class.
 *
 * @see org.jSyncManager.API.Protocol.Util.StdApps.AddressRecord
 *
 * @author David A. Bartmess &lt;dingodave@edingo.net&gt;
 * <br>Last modified by: $Author: dingodave $ on $Date: 2004/08/07 06:01:32 $.
 * @version $Revision: 1.3 $
 */
public class vName extends org.jSyncManager.API.Conduit.Tools.vTypes.vCommon.vProperty {
   private String formattedName = null;
   private String surname = null;
   private String givenName = null;
   private String middleName = null;
   private String prefix = null;
   private String suffix = null;
   
// ==========================================================================
    
   /** Creates a new instance of vName */
   public vName() throws java.text.ParseException {
      super();
   }
   
// --------------------------------------------------------------------------

   public vName(vFoldedFile file, Integer lineno) throws java.text.ParseException, java.io.IOException {
      parse(file, lineno.intValue());
   }
   
// --------------------------------------------------------------------------

   public vName(vName newname) throws java.text.ParseException {
      surname = newname.getSurname();
      givenName = newname.getGivenName();
      middleName = newname.getMiddleName();
      prefix = newname.getPrefix();
      suffix = newname.getSuffix();
   }
   
// --------------------------------------------------------------------------

   public vName(org.jSyncManager.API.Protocol.Util.StdApps.AddressRecord rec) throws java.text.ParseException {
      importRecord(rec);
   }
   
// ==========================================================================
    
   protected void parse(vFoldedFile file, int lineno) throws java.text.ParseException {
      super.parse(file, lineno);
      if (getName().equalsIgnoreCase("N")) {
         String parts[] = ((String)getValue()).split(";");

         switch (parts.length) {
            case 5:
               suffix = parts[4];
            case 4:
               prefix = parts[3];
            case 3:
               middleName = parts[2];
            case 2:
               givenName = parts[1];
            case 1:
               surname = parts[0];
         }
      }
      else {
         if (getName().equalsIgnoreCase("FN")) {
            setFormattedName((String)getValue());
         }
         else {
            throw(new java.text.ParseException("Invalid NAME vObject format", 0));
         }
      }
   }
   
// --------------------------------------------------------------------------

   /**
    * Getter for property formattedName.
    * @return Value of property formattedName.
    */
   public java.lang.String getFormattedName() {
      return formattedName;
   }
   
// --------------------------------------------------------------------------

   /**
    * Setter for property formattedName.
    * @param formattedName New value of property formattedName.
    */
   public void setFormattedName(java.lang.String formattedName) {
      this.formattedName = formattedName;
   }
   
// --------------------------------------------------------------------------

   /** Getter for property givenName.
    * @return Value of property givenName.
    *
    */
   public java.lang.String getGivenName() {
      return givenName;
   }
   
// --------------------------------------------------------------------------

   /** Setter for property givenName.
    * @param givenName New value of property givenName.
    *
    */
   public void setGivenName(java.lang.String givenName) {
      this.givenName = givenName;
   }
   
// --------------------------------------------------------------------------

   /** Getter for property middleName.
    * @return Value of property middleName.
    *
    */
   public java.lang.String getMiddleName() {
      return middleName;
   }
   
// --------------------------------------------------------------------------

   /** Setter for property middleName.
    * @param middleName New value of property middleName.
    *
    */
   public void setMiddleName(java.lang.String middleName) {
      this.middleName = middleName;
   }
   
// --------------------------------------------------------------------------

   /** Getter for property prefix.
    * @return Value of property prefix.
    *
    */
   public java.lang.String getPrefix() {
      return prefix;
   }
   
// --------------------------------------------------------------------------

   /** Setter for property prefix.
    * @param prefix New value of property prefix.
    *
    */
   public void setPrefix(java.lang.String prefix) {
      this.prefix = prefix;
   }
   
// --------------------------------------------------------------------------

   /** Getter for property suffix.
    * @return Value of property suffix.
    *
    */
   public java.lang.String getSuffix() {
      return suffix;
   }
   
// --------------------------------------------------------------------------

   /** Setter for property suffix.
    * @param suffix New value of property suffix.
    *
    */
   public void setSuffix(java.lang.String suffix) {
      this.suffix = suffix;
   }
   
// --------------------------------------------------------------------------

   /** Getter for property surname.
    * @return Value of property surname.
    *
    */
   public java.lang.String getSurname() {
      return surname;
   }
   
// --------------------------------------------------------------------------

   /** Setter for property surname.
    * @param surname New value of property surname.
    *
    */
   public void setSurname(java.lang.String surname) {
      this.surname = surname;
   }
   
// --------------------------------------------------------------------------

   /** Create String containing formatted version of vName for vCard output.
    * @return Value of formatted vName String
    */
   public String format() {
      String tmpstr = new String(getName() + ":");
      
      if (getName().equalsIgnoreCase("FN")) {
         tmpstr += this.getFormattedName();
      }
      if (getName().equalsIgnoreCase("N")) {
         if (getSurname() != null && getSurname().length() > 0) {
            tmpstr += getSurname();
            if (getGivenName() != null && getGivenName().length() > 0) {
               tmpstr += ";" + getGivenName();
               if (getMiddleName() != null && getMiddleName().length() > 0) {
                  tmpstr += ";" + getMiddleName();
                  if (getPrefix() != null && getPrefix().length() > 0) {
                     tmpstr += ";" + getPrefix();
                     if (getSuffix() != null && getSuffix().length() > 0) {
                        tmpstr += ";" + getSuffix();
                     }
                  }
               }
            }
         }
      }
      
      return tmpstr;
   }
   
// --------------------------------------------------------------------------

   public String toString() {
      String tmpstr = new String(getResources().get("NAME." + getName()) + ":");
      
      if (getName().equalsIgnoreCase("FN")) {
         tmpstr += getFormattedName();
      }
      if (getName().equalsIgnoreCase("N")) {
         if (getPrefix() != null && getPrefix().length() > 0) {
            if (tmpstr.length() > 0) {
               tmpstr += " ";
            }
            tmpstr += getPrefix();
         }
         if (getGivenName() != null && getGivenName().length() > 0) {
            if (tmpstr.length() > 0) {
               tmpstr += " ";
            }
            tmpstr += getGivenName();
         }
         if (getMiddleName() != null && getMiddleName().length() > 0) {
            if (tmpstr.length() > 0) {
               tmpstr += " ";
            }
            tmpstr += getMiddleName();
         }
         if (getSurname() != null && getSurname().length() > 0) {
            if (tmpstr.length() > 0) {
               tmpstr += " ";
            }
            tmpstr += getSurname();
         }
         if (getSuffix() != null && getSuffix().length() > 0) {
            if (tmpstr.length() > 0) {
               tmpstr += ", ";
            }
            tmpstr += getSuffix();
         }
      }
      
      return tmpstr;
   }
   
// --------------------------------------------------------------------------

   public org.jSyncManager.API.Protocol.Util.StdApps.AddressRecord getRecord(org.jSyncManager.API.Protocol.Util.StdApps.AddressRecord rec) {
      String tmpstr = new String();
      if (getName().equalsIgnoreCase("FN")) {
         givenName = getFormattedName();
         rec.setGivenName(tmpstr);
      }
      else {
         if (getSurname() != null && getSurname().length() > 0) {
            if (tmpstr.length() > 0) {
               tmpstr += " ";
            }
            tmpstr += getSurname();
         }
         if (getSuffix() != null && getSuffix().length() > 0) {
            if (tmpstr.length() > 0) {
               tmpstr += ", ";
            }
            tmpstr += getSuffix();
         }
         rec.setSurname(tmpstr);
         
         if (getPrefix() != null && getPrefix().length() > 0) {
            if (tmpstr.length() > 0) {
               tmpstr += " ";
            }
            tmpstr += getPrefix();
         }
         if (getGivenName() != null && getGivenName().length() > 0) {
            if (tmpstr.length() > 0) {
               tmpstr += " ";
            }
            tmpstr += getGivenName();
         }
         if (getMiddleName() != null && getMiddleName().length() > 0) {
            if (tmpstr.length() > 0) {
               tmpstr += " ";
            }
            tmpstr += getMiddleName();
         }
         rec.setGivenName(tmpstr);
      }
      
      return rec;
   }

// --------------------------------------------------------------------------

   public void importRecord(org.jSyncManager.API.Protocol.Util.StdApps.AddressRecord rec) {
      surname = rec.getSurname();
      givenName = rec.getGivenName();
   }

// ==========================================================================
    
}