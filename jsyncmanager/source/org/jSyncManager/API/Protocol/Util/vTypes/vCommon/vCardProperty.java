/*
 * vParameter.java
 *
 * Created on April 5, 2004, 10:56 PM
 */

package org.jSyncManager.API.Protocol.Util.vTypes.vCommon;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.util.Vector;
import java.util.GregorianCalendar;

import javax.mail.internet.InternetAddress;

/**
 *
 * @author  dingodave
 */
public class vCardProperty extends vProperty {
   private static java.util.ResourceBundle vObjectResources = java.util.ResourceBundle.getBundle("org.jSyncManager.API.Protocol.Util.vTypes.Resources.Text.JSyncManVObjectResources");

   /** Creates a new instance of vParameter */
   public vCardProperty() {
      super();
   }
   
   public vCardProperty(String line) throws java.text.ParseException, java.io.IOException {
      parse(line);
   }

   public vCardProperty(vCardProperty prop) {
      setName(prop.getName());
      setParams(prop.getParams());
      setValue(prop.getValue());
      setGroup(prop.getGroup());
      setGrouped(prop.isGrouped());
   }
   
   protected void parse(String line) throws java.text.ParseException {
      super.parse(line);
   }

   // Get and Set methods
   
   /** Getter for property emailTypes.
    * @return Value of property emailTypes.
    *
    */
   public java.util.Enumeration getEmailTypes() {
      return getResources("vobject.vCard.EMAIL");
   }   
   
   /** Getter for property encodingTypes.
    * @return Value of property encodingTypes.
    *
    */
   public java.util.Enumeration getEncodingTypes() {
      return getResources("vobject.ENCODING");
   }
   
   /** Getter for property addressTypes.
    * @return Value of property addressTypes.
    *
    */
   public java.util.Enumeration getAddressTypes() {
      return getResources("vobject.vCard.ADR");
   }
   
   /** Getter for property phoneTypes.
    * @return Value of property phoneTypes.
    *
    */
   public java.util.Enumeration getPhoneTypes() {
      return getResources("vobject.vCard.TEL");
   }
   
   /** Getter for property photoLogoTypes.
    * @return Value of property photoLogoTypes.
    *
    */
   public java.util.Enumeration getLogoTypes() {
      return getResources("vobject.vCard.LOGO");
   }
   
   /** Getter for property keyTypes.
    * @return Value of property keyTypes.
    *
    */
   public java.util.Enumeration getKeyTypes() {
      return getResources("vobject.vCard.KEY");
   }
   
   /** Getter for property soundTypes.
    * @return Value of property soundTypes.
    *
    */
   public java.util.Enumeration getSoundTypes() {
      return getResources("vobject.vCard.SOUND");
   }
   
   /** Getter for property valueTypes.
    * @return Value of property valueTypes.
    *
    */
   public java.util.Enumeration getValueTypes() {
      return getResources("vobject.VALUE");
   }
}