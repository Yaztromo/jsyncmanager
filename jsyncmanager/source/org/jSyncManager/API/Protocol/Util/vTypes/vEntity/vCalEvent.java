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
// $Id: vObject.java,v 1.1 2004/06/11 18:53:35 dingodave Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util.vTypes.vEntity;

import java.text.ParseException;
import java.io.*;

import org.jSyncManager.API.Protocol.Util.vTypes.vCommon.*;

/** Implements the EVENT type for the vCalendar class, according to 
 *
 * @author  dingodave
 * <br>Last modified by: $Author: yaztromo $ on $Date: 2003/10/29 19:39:16 $.
 * @version $Revision: 3.0001 $
 */
public class vCalEvent extends org.jSyncManager.API.Protocol.Util.vTypes.vEntity.vCalProperty {
   public final static String type = "EVENT:";
   private String entity = null;
   private java.util.Vector units = null;
   
   /** Creates a new instance of vOrg */
   public vCalEvent() {
      super();
   }
   
   public vCalEvent(String line) throws ParseException {
      parse(line);
   }
   
   public vCalEvent(vOrg newname) throws ParseException {
      entity = newname.getOrg();
   }

   public vCalEvent(org.jSyncManager.API.Protocol.Util.StdApps.DateBookRecord rec) {
      setRecord(rec);
   }

   protected void parse(String newline) throws java.text.ParseException {
      super.parse(newline);
      String parts[] = ((String)getValue()).split(";");

      entity = parts[0];
      
      for (int i = 1; i < parts.length; i++) {
         units.addElement(parts[i]);
      }
   }
   
   /** Getter for property entity.
    * @return Value of property entity.
    *
    */
   public java.lang.String getEntity() {
      return entity;
   }
   
   /** Setter for property entity.
    * @param entityname New value of property entity.
    *
    */
   public void setEntity(java.lang.String entityname) {
      this.entity = entityname;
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
      String tmpstr = type + entity;
      for (int i = 0; i < getUnits().size(); i++) {
         tmpstr += ", " + getUnit(i);
      }
      
      return tmpstr;
   }

   public String toString() {
      String tmpstr = entity;
      for (int i = 0; i < getUnits().size(); i++) {
         tmpstr += ", " + getUnit(i);
      }
      
      return tmpstr;
   }
   
   public void setRecord(org.jSyncManager.API.Protocol.Util.StdApps.DateBookRecord rec) {
   }
}
