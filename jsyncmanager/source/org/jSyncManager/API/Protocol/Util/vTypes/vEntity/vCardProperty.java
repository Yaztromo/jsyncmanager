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
// $Id: vCardProperty.java,v 1.3 2004/06/17 05:45:20 dingodave Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util.vTypes.vEntity;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.util.Vector;
import java.util.GregorianCalendar;

import javax.mail.internet.InternetAddress;

import org.jSyncManager.API.Protocol.Util.vTypes.vCommon.*;

/**
 * Base vCard Property class. These properties make up the actual keys and values
 * of the vCard specification, per IETF RFC2425 and RFC2426.
 * @author dingodave
 */
public class vCardProperty extends vProperty {
   private static java.util.ResourceBundle vObjectResources = java.util.ResourceBundle.getBundle("org.jSyncManager.API.Protocol.Util.vTypes.Resources.Text.JSyncManVObjectResources");

   /** Phone parameter types */
   public static final String phoneTypes[] = {
      "PREF", "WORK", "HOME", "VOICE", "FAX", "MSG", "CELL", "PAGER", "BBS", "MODEM", "CAR", "ISDN", "VIDEO"
   };
   /** Logo Parameter types */
   public static final String photoLogoTypes[] = {
      "GIF", "CGM", "WMF", "BMP", "MET", "PMB", "DIB", "PICT", "TIFF", "PS", "PDF", "JPEG", "MPEG", "MPEG2", "AVI", "QTIME"
   };
   /** Address Parameter types */
   public static final String addressTypes[] = {
      "DOM", "INTL", "POSTAL", "PARCEL", "HOME", "WORK"
   };
   /** Email Parameter types */
   public static final String emailTypes[] = {
      "AOL", "AppleLink", "ATTMail", "CIS", "eWorld", "INTERNET", "IBMMail", "MCIMail", "POWERSHARE", "PRODIGY", "TLX", "X400"
   };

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
    
   /** Getter for property emailTypes.
    * @return Value of property emailTypes.
    *
    */
   public java.util.Enumeration getEmailTypes() {
      return getResources("vobject.vCard.EMAIL");
   } //end-method
   
   
// --------------------------------------------------------------------------
    
   /** Getter for property addressTypes.
    * @return Value of property addressTypes.
    *
    */
   public java.util.Enumeration getAddressTypes() {
      return getResources("vobject.vCard.ADR");
   } //end-method
   
// --------------------------------------------------------------------------
    
   /** Getter for property phoneTypes.
    * @return Value of property phoneTypes.
    *
    */
   public java.util.Enumeration getPhoneTypes() {
      return getResources("vobject.vCard.TEL");
   } //end-method
   
// --------------------------------------------------------------------------
    
   /** Getter for property photoLogoTypes.
    * @return Value of property photoLogoTypes.
    *
    */
   public java.util.Enumeration getLogoTypes() {
      return getResources("vobject.vCard.LOGO");
   } //end-method
   
// ==========================================================================
    
}