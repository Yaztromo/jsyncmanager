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
// $Id: vAddress.java,v 1.2 2004/07/26 23:30:40 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Conduit.Tools.vTypes.vEntity;

import java.io.*;
import org.jSyncManager.API.Conduit.Tools.vTypes.vCommon.*;
import org.jSyncManager.API.Protocol.Util.StdApps.AddressRecord;

/**
 *
 * @author  dingodave
 */
public class vAddress extends org.jSyncManager.API.Conduit.Tools.vTypes.vCommon.vProperty {
   private String poAddress = null;
   private String extAddress = null;
   private String street = null;
   private String locality = null;
   private String region = null;
   private String postalCode = null;
   private String country = null;
   
   /** Creates a new instance of vAddress */
   public vAddress() throws java.text.ParseException {
      super();
   }
   
   public vAddress(vFoldedFile file, Integer lineno) throws java.text.ParseException {
      parse(file, lineno.intValue());
   }
   
   public vAddress(org.jSyncManager.API.Protocol.Util.StdApps.AddressRecord rec) {
      importRecord(rec);
   }
   
   public vAddress(vAddress newname) throws java.text.ParseException {
      poAddress = newname.getPoAddress();
      extAddress = newname.getExtAddress();
      street = newname.getStreet();
      locality = newname.getLocality();
      region = newname.getRegion();
      postalCode = newname.getPostalCode();
      country = newname.getCountry();
   }
   
   protected void parse(vFoldedFile file, int lineno) throws java.text.ParseException {
      super.parse(file, lineno);
      String parts[] = ((String)getValue()).split(";");
      
      switch (parts.length) {
         case 7:
            country = parts[6];
         case 6:
            postalCode = parts[5];
         case 5:
            region = parts[4];
         case 4:
            locality = parts[3];
         case 3:
            street = parts[2];
         case 2:
            extAddress = parts[1];
         case 1:
            poAddress = parts[0];
      }
   }
   
   /** Getter for property country.
    * @return Value of property country.
    *
    */
   public java.lang.String getCountry() {
      return country;
   }
   
   /** Setter for property country.
    * @param country New value of property country.
    *
    */
   public void setCountry(java.lang.String country) {
      this.country = country;
   }
   
   /** Getter for property extAddress.
    * @return Value of property extAddress.
    *
    */
   public java.lang.String getExtAddress() {
      return extAddress;
   }
   
   /** Setter for property extAddress.
    * @param extAddress New value of property extAddress.
    *
    */
   public void setExtAddress(java.lang.String extAddress) {
      this.extAddress = extAddress;
   }
   
   /** Getter for property locality.
    * @return Value of property locality.
    *
    */
   public java.lang.String getLocality() {
      return locality;
   }
   
   /** Setter for property locality.
    * @param locality New value of property locality.
    *
    */
   public void setLocality(java.lang.String locality) {
      this.locality = locality;
   }
   
   /** Getter for property poAddress.
    * @return Value of property poAddress.
    *
    */
   public java.lang.String getPoAddress() {
      return poAddress;
   }
   
   /** Setter for property poAddress.
    * @param poAddress New value of property poAddress.
    *
    */
   public void setPoAddress(java.lang.String poAddress) {
      this.poAddress = poAddress;
   }
   
   /** Getter for property postalCode.
    * @return Value of property postalCode.
    *
    */
   public java.lang.String getPostalCode() {
      return postalCode;
   }
   
   /** Setter for property postalCode.
    * @param postalCode New value of property postalCode.
    *
    */
   public void setPostalCode(java.lang.String postalCode) {
      this.postalCode = postalCode;
   }
   
   /** Getter for property region.
    * @return Value of property region.
    *
    */
   public java.lang.String getRegion() {
      return region;
   }
   
   /** Setter for property region.
    * @param region New value of property region.
    *
    */
   public void setRegion(java.lang.String region) {
      this.region = region;
   }
   
   /** Getter for property street.
    * @return Value of property street.
    *
    */
   public java.lang.String getStreet() {
      return street;
   }
   
   /** Setter for property street.
    * @param street New value of property street.
    *
    */
   public void setStreet(java.lang.String street) {
      this.street = street;
   }
   
   public String format() {
      String tmpstr = new String(getName() + ":");
      if (getPoAddress() != null && getPoAddress().length() > 0) {
         tmpstr += getPoAddress();
      }
      if (getExtAddress() != null && getExtAddress().length() > 0) {
         if (tmpstr.length() > 0) {
            tmpstr += ", ";
         }
         tmpstr += getExtAddress();
      }
      if (getStreet() != null && getStreet().length() > 0) {
         if (tmpstr.length() > 0) {
            tmpstr += ", ";
         }
         tmpstr += getStreet();
      }
      if (getLocality() != null && getLocality().length() > 0) {
         if (tmpstr.length() > 0) {
            tmpstr += ", ";
         }
         tmpstr += getLocality();
      }
      if (getRegion() != null && getRegion().length() > 0) {
         if (tmpstr.length() > 0) {
            tmpstr += ", ";
         }
         tmpstr += getRegion();
      }
      if (getPostalCode() != null && getPostalCode().length() > 0) {
         if (tmpstr.length() > 0) {
            tmpstr += ", ";
         }
         tmpstr += getPostalCode();
      }
      if (getCountry() != null && getCountry().length() > 0) {
         if (tmpstr.length() > 0) {
            tmpstr += ", ";
         }
         tmpstr += getCountry();
      }
      
      return tmpstr;
   }

   public AddressRecord getRecord(AddressRecord rec) {
      String tmpstr = new String();
      if (getPoAddress() != null && getPoAddress().length() > 0) {
         tmpstr = getPoAddress();
      }
      if (getExtAddress() != null && getExtAddress().length() > 0) {
         if (tmpstr.length() > 0) {
            tmpstr += ", ";
         }
         tmpstr += getExtAddress();
      }
      if (getStreet() != null && getStreet().length() > 0) {
         if (tmpstr.length() > 0) {
            tmpstr += ", ";
         }
         tmpstr += getStreet();
      }
      rec.setAddress(tmpstr);
      rec.setCity(getLocality());
      rec.setProvince(getRegion());
      rec.setPostalCode(getPostalCode());
      rec.setCountry(getCountry());
      
      return rec;
   }
   
   public void importRecord(AddressRecord rec) {
      super.importRecord(rec);
      if (getPoAddress() != null) {
         if (getExtAddress() != null) {
            rec.setAddress(getPoAddress() + " " + getExtAddress());
         }
         else {
            rec.setAddress(getPoAddress());
         }
      }
      if (getStreet() != null) {
         rec.setAddress(rec.getAddress() + "\n" + getStreet());
      }
      if (getLocality() != null) {
         rec.setCity(getLocality());
      }
      if (this.getRegion() != null) {
         this.setRegion(rec.getProvince());
      }
      if (this.getPostalCode() != null) {
         this.setPostalCode(rec.getPostalCode());
      }
      if (this.getCountry() != null) {
         this.setCountry(rec.getCountry());
      }
   }
}
