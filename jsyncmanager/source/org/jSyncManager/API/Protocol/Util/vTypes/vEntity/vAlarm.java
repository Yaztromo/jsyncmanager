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

import java.io.BufferedReader;
import java.io.IOException;
import java.text.ParseException;

import java.sql.Time;
import java.util.GregorianCalendar;

import org.jSyncManager.API.Protocol.Util.vTypes.vCommon.*;

/** vAlarm class for the vCalendar class entity.
 *
 * @author  dingodave
 * <br>Last modified by: $Author: yaztromo $ on $Date: 2003/10/29 19:39:16 $.
 * @version $Revision: 3.0001 $
 */
public class vAlarm extends org.jSyncManager.API.Protocol.Util.vTypes.vCommon.vProperty {
   /** Audio Alarm designator */
   public static final int AALARM = 0;
   /** Display Alarm designator */
   public static final int DALARM = 1;
   /** Mail Alarm designator */
   public static final int MALARM = 2;
   /** Procedural Alarm designator */
   public static final int PALARM = 3;
   
   private GregorianCalendar runTime = null;
   private Time snoozeTime = null;
   private int repeatCount = 0;
   private int alarmType = 0;
   private String value = null;
   
// ==========================================================================
    
   /**
    * Creates a new instance of vCard using input from BufferedReader
    * @param reader BufferedReader input stream
    * @throws ParseException Text parsing exception
    * @throws IOException IOException from BufferedReader input
    */   
   public vAlarm(BufferedReader reader, int type) throws ParseException, IOException {
      setAlarmType(type);
      parse(reader);
   } // end-constructor
   
// ==========================================================================
    
   protected void parse(BufferedReader reader) throws ParseException, IOException {
      String line = null;
      vProperty tmpprop = null;
      
      super.parse(reader);
      
      while ((line = reader.readLine()) != null) {
         if (line.length() == 0) {
            continue;
         }
         if (!isStarted()) {
            continue;
         }
         if (line.trim().startsWith(END)) {
            setStarted(false);
            break;
         }
         
         if (line.trim().startsWith("CATEGORIES")) {
            String cats[] = line.trim().split(";");
            for (int i = 0; i < cats.length; i++) {
               
            }
         }
         else if (line.trim().startsWith("REPEAT")) {
            tmpprop = new vOrg(line);
         }
         else if (line.trim().startsWith("CLASS")) {
            tmpprop = new vOrg(line);
         }
         else if (line.trim().startsWith("EXDATE")) {
            tmpprop = new vDateSet(line);
         }
         else if (line.trim().startsWith("AALARM")) {
            tmpprop = new vAlarm(reader, AALARM);
         }
         else {
            tmpprop = new vCalProperty(line);
         }
         
         if (tmpprop.isGrouped()) {
            vPropertyGroup group = findGroup(tmpprop.getGroup());
            boolean found = false;
            
            for (int i = 0; i < getProperties().size(); i++) {
               if (((vPropertyGroup)getProperties().elementAt(i)) instanceof vPropertyGroup &&
               ((vPropertyGroup)getProperties().elementAt(i)).getName().equals(group.getName())) {
                  ((vPropertyGroup)getProperties().elementAt(i)).addElement(tmpprop);
                  found = true;
                  break;
               }
            }
            if (!found) {
               group.add(tmpprop);
               getProperties().addElement(group);
            }
         }
         else {
            getProperties().addElement(tmpprop);
         }
      }
   } // end-method
   
// --------------------------------------------------------------------------
    
   /**
    * Getter for property repeatCount.
    * @return Value of property repeatCount.
    */
   public int getRepeatCount() {
      return repeatCount;
   }
   
// --------------------------------------------------------------------------
    
   /**
    * Setter for property repeatCount.
    * @param repeatCount New value of property repeatCount.
    */
   public void setRepeatCount(int repeatCount) {
      this.repeatCount = repeatCount;
   }
   
// --------------------------------------------------------------------------
    
   /**
    * Getter for property runTime.
    * @return Value of property runTime.
    */
   public GregorianCalendar getRunTime() {
      return runTime;
   }
   
// --------------------------------------------------------------------------
    
   /**
    * Setter for property runTime.
    * @param runTime New value of property runTime.
    */
   public void setRunTime(GregorianCalendar runTime) {
      this.runTime = runTime;
   }
   
// --------------------------------------------------------------------------
    
   /**
    * Getter for property snoozeTime.
    * @return Value of property snoozeTime.
    */
   public Time getSnoozeTime() {
      return snoozeTime;
   }
   
// --------------------------------------------------------------------------
    
   /**
    * Setter for property snoozeTime.
    * @param snoozeTime New value of property snoozeTime.
    */
   public void setSnoozeTime(Time snoozeTime) {
      this.snoozeTime = snoozeTime;
   }
   
   /**
    * Getter for property alarmType.
    * @return Value of property alarmType.
    */
   public int getAlarmType() {
      return alarmType;
   }
   
   /**
    * Setter for property alarmType.
    * @param alarmType New value of property alarmType.
    */
   public void setAlarmType(int alarmType) {
      this.alarmType = alarmType;
   }
   
// ==========================================================================
    
}
