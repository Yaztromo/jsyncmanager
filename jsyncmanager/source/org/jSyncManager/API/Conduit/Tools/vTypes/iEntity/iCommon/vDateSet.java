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
// $Id: vDateSet.java,v 1.3 2004/07/06 01:06:31 dingodave Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Conduit.Tools.vTypes.iEntity.iCommon;

import java.util.GregorianCalendar;
import java.io.*;

import org.jSyncManager.API.Conduit.Tools.vTypes.vCommon.vObject;
import org.jSyncManager.API.Conduit.Tools.vTypes.vCommon.vParseException;

/** Implements the ISO 8601 representation for combinations of dates and times.
 *
 * @author  dingodave
 * <br>Last modified by: $Author: dingodave $ on $Date: 2004/07/06 01:06:31 $.
 * @version $Revision: 1.3 $
 */
public class vDateSet extends org.jSyncManager.API.Conduit.Tools.vTypes.vCommon.vProperty {
   private java.util.Vector units = null;

// ==========================================================================
    
   /** Creates a new instance of vOrg */
   public vDateSet() {
      super();
   }
   
   public vDateSet(String datestr) throws vParseException {
      parse(datestr);
   }
   
// ==========================================================================
    
   private void parse(String datestr) throws vParseException {
      GregorianCalendar date = new GregorianCalendar();
      
      if (datestr.length() == 0) {
         throw(new vParseException("Invalid Date/Time or Period value"));
      }
      else {
         String paramvalues[] = datestr.split(",");
         for (int i = 0; i < paramvalues.length; i++) {
            String tmpstr = paramvalues[i];
            if (((tmpstr.charAt(0) == '+' ||
               tmpstr.charAt(0) == '-') &&
               tmpstr.charAt(1) == 'P') ||
               tmpstr.charAt(0) == 'P') {
                  units.add(new vPeriod(tmpstr));
            }
            else {
               units.add(new vDate(tmpstr));
            }
         }
      }
   } // end-method
   
// --------------------------------------------------------------------------
    
   /** Indexed Getter for property units.
    * @return Indexed value of property units.
    *
    */
   public vObject getUnit(int index) {
      return (vObject)units.elementAt(index);
   }
   
// --------------------------------------------------------------------------
    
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
   
// --------------------------------------------------------------------------
    
   /** Setter for property units.
    * @param units New value of property units.
    *
    */
   public void setUnits(java.util.Vector units) {
      this.units = units;
   }

// --------------------------------------------------------------------------
    
   public String format() {
      String tmpstr = new String();
      for (int i = 0; i < getUnits().size(); i++) {
         if (i > 0) {
            tmpstr += ",";
         }
         tmpstr += getUnit(i).format();
      }
      
      return tmpstr;
   }

// --------------------------------------------------------------------------
    
   public String toString() {
      String tmpstr = new String();
      for (int i = 0; i < getUnits().size(); i++) {
         if (i > 0) {
            tmpstr += "/";
         }
         tmpstr += getUnit(i).toString();
      }
      
      return tmpstr;
   }

// ==========================================================================
    
}
