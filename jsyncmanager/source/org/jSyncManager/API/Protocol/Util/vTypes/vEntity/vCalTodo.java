/*
 * vOrg.java
 *
 * Created on April 9, 2004, 10:46 AM
 */

package org.jSyncManager.API.Protocol.Util.vTypes.vCommon;

import java.text.ParseException;
import java.io.*;

import org.jSyncManager.API.Protocol.Util.JSXMLElement;
/**
 *
 * @author  dingodave
 */
public class vCalTodo extends org.jSyncManager.API.Protocol.Util.vTypes.vEntity.vCalProperty {
   public final static String type = "TODO:";
   private String org = null;
   private java.util.Vector units = null;
   
   /** Creates a new instance of vOrg */
   public vCalTodo() {
      super();
   }
   
   public vCalTodo(String line) throws ParseException {
      parse(line);
   }
   
   public vCalTodo(vCalTodo newname) throws ParseException {
      org = newname.getOrg();
   }

   public vCalTodo(org.jSyncManager.API.Protocol.Util.StdApps.AddressRecord rec) {
      setRecord(rec);
   }

   protected void parse(String newline) throws java.text.ParseException {
      super.parse(newline);
      String parts[] = ((String)getValue()).split(";");

      org = parts[0];
      
      for (int i = 1; i < parts.length; i++) {
         units.addElement(parts[i]);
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

   public JSXMLElement toXML() {
      JSXMLElement elem = new JSXMLElement("ORG");
      elem.setAttribute("org", getOrg());
      for (int index = 0; index < getUnits().size(); index++) {
         JSXMLElement elem2 = new JSXMLElement("unit");
         elem2.addContent((String)getUnits().elementAt(index));
         elem.addContent(elem2);
      }
      
      return elem;
   }
   
   public String format() {
      String tmpstr = type + org;
      for (int i = 0; i < getUnits().size(); i++) {
         tmpstr += ", " + getUnit(i);
      }
      
      return tmpstr;
   }

   public String toString() {
      String tmpstr = org;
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
