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
}