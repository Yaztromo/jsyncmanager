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

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.util.Vector;
import java.util.GregorianCalendar;

import javax.mail.internet.InternetAddress;

/**
 * Base vCard Property class. These properties make up the actual keys and values
 * of the vCard specification, per IETF RFC2425 and RFC2426.
 * @author dingodave
 */
public class vCardProperty extends vProperty {
   private static java.util.ResourceBundle vObjectResources = java.util.ResourceBundle.getBundle("org.jSyncManager.API.Protocol.Util.vTypes.Resources.Text.JSyncManVObjectResources");

// ==========================================================================
    
   /**
    * Creates a new instance of vParameter.
    */
   public vCardProperty() {
      super();
   }
   
// --------------------------------------------------------------------------
    
   /**
    * Creates a new instance of vParameter.
    * @param line String representation to be parsed into a vCard Property type.
    * @throws ParseException in case of String not containing valid content.
    * @throws IOException in case of low-level I/O exceptions.
    */   
   public vCardProperty(String line) throws java.text.ParseException, java.io.IOException {
      parse(line);
   }

// --------------------------------------------------------------------------
    
   /**
    * Creates a new instance of vParameter.
    * @param prop vCardProperty class to be copied into this object.
    */   
   public vCardProperty(vCardProperty prop) {
      setName(prop.getName());
      setParams(prop.getParams());
      setValue(prop.getValue());
      setGroup(prop.getGroup());
      setGrouped(prop.isGrouped());
   }
   
// ==========================================================================
    
   /**
    * Parse the String representation of this vCard Property type.
    * @param line String representation of a vCardProperty type to be parsed.
    * @throws ParseException case of String not containing valid content.
    */   
   protected void parse(String line) throws java.text.ParseException {
      super.parse(line);
   }

// ==========================================================================
    
}