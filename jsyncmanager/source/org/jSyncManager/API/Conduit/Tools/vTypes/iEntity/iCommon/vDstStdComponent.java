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
// $Id: vDstStdComponent.java,v 1.1 2004/09/03 05:33:33 dingodave Exp $
// --------------------------------------------------------------------------
package org.jSyncManager.API.Conduit.Tools.vTypes.iEntity.iCommon;

import java.text.DateFormat;
import java.text.ParseException;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.Locale;
import java.util.ResourceBundle;
import org.jSyncManager.API.Conduit.Tools.vTypes.vCommon.*;

// ==========================================================================
    
/**
 * vDaylight specification implementation.
 * Specifies daylight savings time settings.
 *
 * @author David A. Bartmess &lt;dingodave@edingo.net&gt;
 * <br>Last modified by: $Author: dingodave $ on $Date: 2004/09/03 05:33:33 $.
 * @version $Revision: 1.1 $
 */
public class vDstStdComponent extends vObject {

// ==========================================================================

   /** Creates a new instance of vProperty
    */
   public vDstStdComponent() {
      super();
      getResources().setAddtlResources(ResourceBundle.getBundle("org.jSyncManager.API.Conduit.Tools.vTypes.Resources.Text.vDstStdComponentResources", Locale.getDefault()));
   } // end-constructor
   
// --------------------------------------------------------------------------
    
   /**
    * Creates a new instance of vProperty
    * @param file a vFoldedFile instance.
    * @param lineno the line number to start the property from.
    * @throws ParseException in case of String parsing not containing valid content.
    */
   public vDstStdComponent(vFoldedFile file) throws java.text.ParseException {
      this();
      parse(file);
   } // end-constructor

// ==========================================================================

   /** Create String containing formatted version of vvDate for iCalendar output.
    * @return Value of formatted vDate String
    */
   public String format() {
      StringBuffer tmpstr = new StringBuffer();

      if (getName() != null) {
         tmpstr.append(super.format());
      }
      
      return new String(tmpstr);
   } // end-method
   
// --------------------------------------------------------------------------
    
   /** checkMandatory() checks for mandatory elements, mutually exclusive elements,
    *  or mutually mandatory elements. 
    */
   protected void checkMandatory() throws ParseException {
      super.checkMandatory();

      HashMap res = getResources().getAll(getName().toUpperCase() + ".PROPERTY");
      
      if (getProperties().getProperty("DTSTART") == null) {
         throw(new ParseException("DTSTART not found (Mandatory Property)", 0));
      }
      if (getProperties().getProperty("TZOFFSETTO") == null) {
         throw(new ParseException("TZOFFSETTO not found (Mandatory Property)", 0));
      }
      if (getProperties().getProperty("TZOFFSETFROM") == null) {
         throw(new ParseException("TZOFFSETFROM not found (Mandatory Property)", 0));
      }
   }

// ==========================================================================
    
}
