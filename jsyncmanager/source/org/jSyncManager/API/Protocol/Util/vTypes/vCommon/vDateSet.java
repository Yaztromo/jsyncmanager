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

package org.jSyncManager.API.Protocol.Util.vTypes.vCommon;

import java.util.GregorianCalendar;
import java.text.ParseException;
import java.io.*;

/** Implements the ISO 8601 representation for combinations of dates and times.
 *
 * @author  dingodave
 * <br>Last modified by: $Author: yaztromo $ on $Date: 2003/10/29 19:39:16 $.
 * @version $Revision: 3.0001 $
 */
public class vDateSet extends org.jSyncManager.API.Protocol.Util.vTypes.vCommon.vProperty {
   private java.util.Vector units = null;

// ==========================================================================
    
   /** Creates a new instance of vOrg */
   public vDateSet() {
      super();
   }
   
   public vDateSet(String datestr) throws ParseException {
      parse(datestr);
   }
   
// ==========================================================================
    
   private void parseEntity(String datestr) throws ParseException, IOException {
      GregorianCalendar date = new GregorianCalendar();
      
      if (datestr.length() == 0) {
         throw(new java.text.ParseException("Invalid Date/Time value", 0));
      }
      else {
         int pos = 0;
         while (pos < datestr.length()) {
            switch (datestr.charAt(pos)) {
               /* Duration type of date/time string */
               case 'P':
               {
                  int delimpos = datestr.substring(pos).indexOf(";");
                  String buffer = datestr.substring(pos);
                  
                  if (delimpos > 0) {
                     buffer = datestr.substring(pos, pos + delimpos);
                  }
                  vPeriod period = new vPeriod(buffer);
                  units.addElement(period);
                  pos += delimpos;
                  break;
               }
               /* Additional date/time string */
               case ';':
               {
                  pos++;
                  break;
               }
               /* Normal date/time string according to ISO 8601 */
               default:
               {
                  int delimpos = datestr.substring(pos).indexOf(";");
                  String buffer = datestr.substring(pos);
                  
                  if (delimpos > 0) {
                     buffer = datestr.substring(pos, pos + delimpos);
                  }
                  vDate tmpdate = new vDate(buffer);
                  units.addElement(tmpdate);
                  pos += delimpos;
                  break;
               }
            }
         }
      }
   } // end-method
   
// --------------------------------------------------------------------------
    
   /** Indexed Getter for property units.
    * @return Indexed value of property units.
    *
    */
   public String getUnit(int index) {
      return (String)units.elementAt(index);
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
    
   public String toString() {
      String tmpstr = new String();
      for (int i = 0; i < getUnits().size(); i++) {
         if (i > 0) {
            tmpstr += ";";
         }
         tmpstr += getUnit(i).toString();
      }
      
      return tmpstr;
   }

// ==========================================================================
    
}
