/*
 * vOrg.java
 *
 * Created on April 9, 2004, 10:46 AM
 */

package org.jSyncManager.API.Conduit.Tools.vTypes.vEntity;

import java.text.ParseException;
import java.io.*;

import org.jSyncManager.API.Conduit.Tools.vTypes.vCommon.*;
/**
 *
 * @author  dingodave
 */
public class vOrg extends org.jSyncManager.API.Conduit.Tools.vTypes.vCommon.vProperty {
   private String org = null;
   private java.util.Vector units = null;
   
   /** Creates a new instance of vOrg */
   public vOrg() {
      super();
   }
   
   public vOrg(vFoldedFile file, Integer tmplineno) throws ParseException, java.io.IOException {
		setLineno(tmplineno.intValue());
      parse(file, getLineno());
   }
   
   public vOrg(vOrg newname) throws ParseException {
      org = newname.getOrg();
      setUnits(newname.getUnits());
   }

   public vOrg(org.jSyncManager.API.Protocol.Util.StdApps.AddressRecord rec) {
      setRecord(rec);
   }

   protected void parse(vFoldedFile file, int tmplineno) throws java.text.ParseException {
      super.parse(file, tmplineno);
      String parts[] = ((String)getValue()).split(";");

      org = parts[0];
      
      for (int i = 1; i < parts.length; i++) {
         getUnits().addElement(parts[i]);
      }
   }
   
   /** Getter for property org.
    * @return Value of property org.
    *
    */
   public java.lang.String getOrg() {
      return org;
   }
   
   /** Setter for property org.
    * @param orgname New value of property org.
    *
    */
   public void setOrg(java.lang.String orgname) {
      this.org = orgname;
   }
   
   /** Indexed Getter for property units.
    * @return Indexed value of property units.
    *
    */
   public String getUnit(int index) {
      return (String)units.elementAt(index);
   }
   
   /** Getter for property units.
    * @return Value of property units.
    *
    */
   public java.util.Vector getUnits() {
      if (units == null) {
         units = new java.util.Vector(1,1);
      }
      return units;
   }
   
   /** Setter for property units.
    * @param units New value of property units.
    *
    */
   public void setUnits(java.util.Vector units) {
      this.units = units;
   }

   public String format() {
      String tmpstr = this.getName() + ":" + org;
      for (int i = 0; i < getUnits().size(); i++) {
         tmpstr += ", " + getUnit(i);
      }
      
      return tmpstr;
   }

   public String toString() {
      String tmpstr = "Organization: " + org;
      for (int i = 0; i < getUnits().size(); i++) {
         tmpstr += ", " + getUnit(i);
      }
      
      return tmpstr;
   }
   
   public void setRecord(org.jSyncManager.API.Protocol.Util.StdApps.AddressRecord rec) {
      if (rec.getCompany() != null) {
         this.setOrg(rec.getCompany());
      }
   }
}
