/*
 * vDate.java
 *
 * Created on June 24, 2004, 7:17 AM
 */

package org.jSyncManager.API.Protocol.Util.vTypes.vCommon;

import java.util.GregorianCalendar;

/**
 *
 * @author  dingodave
 */
public class vDate extends GregorianCalendar {
   /** Creates a new instance of vDate */
   public vDate(String datestr) throws java.text.ParseException {
      super();
      int pos = 0;
      
      this.set(this.YEAR, Integer.parseInt(datestr.substring(pos, 4)));
      pos += 4;
      this.set(this.MONTH, Integer.parseInt(datestr.substring(pos, 2)) - 1);
      pos += 2;
      this.set(this.DAY_OF_MONTH, Integer.parseInt(datestr.substring(pos, 2)));
      pos += 2;
      if (datestr.charAt(0) == 'T') {
         this.set(this.HOUR_OF_DAY, Integer.parseInt(datestr.substring(pos, 2)));
         this.set(this.MINUTE, Integer.parseInt(datestr.substring(pos, 2)));
         this.set(this.SECOND, Integer.parseInt(datestr.substring(pos, 2)));
         pos += 6;
         if (datestr.length() > 0 && datestr.charAt(0) == 'Z') {
            this.setTimeZone(java.util.TimeZone.getTimeZone("GMT"));
            pos++;
         }
         else {
            if (datestr.charAt(0) != 'Z' && datestr.charAt(0) != ';') {
               throw(new java.text.ParseException("Invalid Date/Time format", pos));
            }
         }
      }
   }
   
   /** Return a String represenation of this class.
    * @return String represenation of this instantiation.
    */
   public String toString() {
      String tmpstr = new String();
      boolean time_val = false;
      tmpstr += this.get(this.YEAR);
      tmpstr += (this.get(this.MONTH) + 1);
      tmpstr += this.get(this.DAY_OF_MONTH);
      tmpstr += "T" + this.get(this.HOUR);
      tmpstr += this.get(this.MINUTE);
      tmpstr += this.get(this.SECOND);
      if (this.getTimeZone().getID().startsWith("GMT")) {
         tmpstr += "Z";
      }
      
      return tmpstr;
   }
}
