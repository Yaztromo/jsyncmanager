// --------------------------------------------------------------------------
// The jSyncManager Project -- Source File.
// Copyright (c) 1998 - 2003 Brad BARCLAY <bbarclay@jsyncmanager.org>
// --------------------------------------------------------------------------
// OSI Certified Open Source Software
// --------------------------------------------------------------------------
//
// This program is free software; you can redistribute it and/or modify it 
// under the terms of the GNU General Public License as published by the Free 
// Software Foundation; either version 2 of the License, or (at your option) 
// any later version.
//
// This program is distributed in the hope that it will be useful, but WITHOUT
// ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or 
// FITNESS FOR A PARTICULAR PURPOSE. See the GNU General Public License for 
// more details.
//
// You should have received a copy of the GNU General Public License along 
// with this program; if not, write to the Free Software Foundation, Inc., 
// 59 Temple Place, Suite 330, Boston, MA 02111-1307 USA
//
// --------------------------------------------------------------------------
// $Id: RegistrationData.java,v 1.5 2003/04/13 22:48:10 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.Client;

import org.jSyncManager.API.Conduit.AbstractConduit;
import org.jSyncManager.Conduit.DefaultConduit;
import java.awt.Rectangle;
import java.io.*;
import java.util.Vector;
import java.util.zip.DeflaterOutputStream;
import java.util.zip.InflaterInputStream;
import org.jSyncManager.Transport.*;
import org.jSyncManager.API.Transport.*;
import org.jSyncManager.API.Threads.Synchronizer;
import org.jSyncManager.API.Conduit.ConduitNotFoundException;

// ==========================================================================

/** The RegistrationData class.
  * This persistent, serializable class stores and manages the user-specified
  * program settings for the JSyncManager class.
  * This class can be used by developers for auto-installing jConduits
  * when the jSyncManager is not active.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2003/04/13 22:48:10 $.
  * @version $Revision: 1.5 $
  */

public final class RegistrationData implements Serializable {
   private String userName = null;
   private int userID = 0;
   private boolean disablePopups = false;
   private boolean manualHide = false;
   private transient Vector conduits = new Vector();
   private Rectangle windowPosition = null;
   private boolean syncTimeOption = false;
   private DefaultConduit defaultConduit = new DefaultConduit();
   private int allowedIDs[] = new int[64];
   private boolean securityEnabled = false;
   private int numAllowedIDs = 0;
   private boolean configured = false;
   private boolean useFrameFlag=false;
   private SLPTransportInterface transport=null;

// ==========================================================================

   public RegistrationData() {
   } // end-constructor

// ==========================================================================

   protected void finalize() throws Throwable {
      String s = Synchronizer.getHomeDirectory();
      String s1 = System.getProperty("file.separator");
      FileOutputStream fileoutputstream = new FileOutputStream(s + s1 + "jsyncman.prefs");
      DeflaterOutputStream deflateroutputstream = new DeflaterOutputStream(fileoutputstream);
      ObjectOutputStream objectoutputstream = new ObjectOutputStream(fileoutputstream);
      objectoutputstream.writeObject(this);
      objectoutputstream.flush();
      deflateroutputstream.close();
      fileoutputstream.close();
      super.finalize();
   } // end-method

// --------------------------------------------------------------------------

   public int[] getAllowedIDs() {
      return allowedIDs;
   } // end-method

// --------------------------------------------------------------------------

   public AbstractConduit getConduit(int i) {
      return (AbstractConduit)getConduits().elementAt(i);
   } // end-method

// --------------------------------------------------------------------------

   public AbstractConduit getConduit(String s) throws ConduitNotFoundException {
      for (int i = 0; i < getConduits().size(); i++) {
         if (s.equals(((AbstractConduit) getConduits().elementAt(i)).getConduitName())) {
            return (AbstractConduit) getConduits().elementAt(i);
         }
      }
      throw new ConduitNotFoundException("Conduit \"" + s + "\" not found.");
   } // end-method

// --------------------------------------------------------------------------

   public int getConduitCount() {
      return getConduits().size();
   } // end-method

// --------------------------------------------------------------------------

/**
 */
   public synchronized java.util.Vector getConduits() {
      return conduits;
   } // end-method

// --------------------------------------------------------------------------

   public DefaultConduit getDefaultConduit() {
      return defaultConduit;
   } // end-method

// --------------------------------------------------------------------------

   public boolean getDisablePopups() {
      return disablePopups;
   } // end-method

// --------------------------------------------------------------------------

   public boolean getManualHide() {
      return manualHide;
   } // end-method

// --------------------------------------------------------------------------

   /**
     * @return boolean
     */
   public boolean getModemFlag() {
      return (transport instanceof ModemTransport);
   } // end-method

// --------------------------------------------------------------------------

   public int getNumAllowedIDs() {
      return numAllowedIDs;
   } // end-method

// --------------------------------------------------------------------------

   public boolean getSecurityEnabled() {
      return securityEnabled;
   } // end-method

// --------------------------------------------------------------------------

   public boolean getSyncTimeOption() {
      return syncTimeOption;
   } // end-method

// --------------------------------------------------------------------------

   public Rectangle getWindowPosition() {
      return windowPosition;
   } // end-method

// --------------------------------------------------------------------------

   /**
     * @return boolean
     */
   public boolean isConfigured() {
      return configured;
   } // end-method

// --------------------------------------------------------------------------

   public static RegistrationData loadRegistrationData() {
      RegistrationData registrationdata = null;
      String s = Synchronizer.getHomeDirectory();
      String s1 = System.getProperty("file.separator");
   
      try {
         FileInputStream fis1 = new FileInputStream(s + s1 + "jsyncman.prefs");
         InflaterInputStream inflaterinputstream = new InflaterInputStream(fis1);
         ObjectInputStream objectinputstream = new ObjectInputStream(inflaterinputstream);
         registrationdata = (RegistrationData)objectinputstream.readObject();
         objectinputstream.close();
         inflaterinputstream.close();
         fis1.close();
      } catch(Exception ex) {
         registrationdata=new RegistrationData();
      }

      try {
         FileInputStream fis2 = new FileInputStream(s + s1 + "jsyncman.jconduits");
         InflaterInputStream inflaterinputstream = new InflaterInputStream(fis2);
         ObjectInputStream objectinputstream = new ObjectInputStream(inflaterinputstream);
         registrationdata.conduits = (Vector)objectinputstream.readObject();
         objectinputstream.close();
         inflaterinputstream.close();
         fis2.close();
      } catch(Exception ex) {
         registrationdata.conduits=new Vector();
      }

      return registrationdata;
   } // end-method

// --------------------------------------------------------------------------

   public void registerConduit(AbstractConduit conduit) {
      conduits.addElement(conduit);
   } // end-method

// --------------------------------------------------------------------------

   public void removeConduit(int i) {
      conduits.removeElementAt(i);
   } // end-method

// --------------------------------------------------------------------------

   public void removeConduit(AbstractConduit conduit) {
      conduits.removeElement(conduit);
   } // end-method

// --------------------------------------------------------------------------

   public void saveSettings() throws Exception {
      configured=true;
      String s = Synchronizer.getHomeDirectory();
      String s1 = System.getProperty("file.separator");
      FileOutputStream fis1 = new FileOutputStream(s + s1 + "jsyncman.prefs");
      DeflaterOutputStream deflateroutputstream = new DeflaterOutputStream(fis1);
      ObjectOutputStream objectoutputstream = new ObjectOutputStream(deflateroutputstream);
      objectoutputstream.writeObject(this);
      objectoutputstream.flush();
      deflateroutputstream.close();
      fis1.close();

      FileOutputStream fis2 = new FileOutputStream(s + s1 + "jsyncman.jconduits");
      deflateroutputstream = new DeflaterOutputStream(fis2);
      objectoutputstream = new ObjectOutputStream(deflateroutputstream);
      objectoutputstream.writeObject(conduits);
      objectoutputstream.flush();
      deflateroutputstream.close();
      fis2.close();
   } // end-method

// --------------------------------------------------------------------------

   public void setAllowedIDs(int ai[]) {
      allowedIDs = ai;
      setNumAllowedIDs(ai.length);
   } // end-method

// --------------------------------------------------------------------------

   public void setDisablePopups(boolean flag) {
      disablePopups = flag;
   } // end-method

// --------------------------------------------------------------------------

   /**
     * @param b boolean
     */
   public void setFrameFlag(boolean b) {
      useFrameFlag=b;
   } // end-method

// --------------------------------------------------------------------------

   public void setManualHide(boolean flag) {
      manualHide = flag;
   } // end-method

// --------------------------------------------------------------------------

   private void setNumAllowedIDs(int i) {
      numAllowedIDs = i;
   } // end-method

// --------------------------------------------------------------------------

   public void setSecurityEnabled(boolean flag) {
      securityEnabled = flag;
   } // end-method

// --------------------------------------------------------------------------

   public void setSyncTimeOption(boolean flag) {
      syncTimeOption = flag;
   } // end-method

// --------------------------------------------------------------------------

   public void setWindowPosition(Rectangle rectangle) {
      windowPosition = rectangle;
   } // end-method

// --------------------------------------------------------------------------

   /**
     */
   public boolean useFrame() {
      return useFrameFlag;
   } // end-method

// --------------------------------------------------------------------------

   public SLPTransportInterface getTransport() {
      return transport;
   } // end-method

// --------------------------------------------------------------------------

   public void setTransport(SLPTransportInterface t) {
      transport=t;
   } // end-method

// --------------------------------------------------------------------------

   public String toString() {
      StringBuffer sb=new StringBuffer();
      sb.append("==================================\n");
      sb.append("RegistrationData settings:\n");
      sb.append("==================================\n");
      sb.append("User Name:         "+userName+"\n");
      sb.append("User ID:           "+userID+"\n");
      sb.append("Disable Popups:    "+disablePopups+"\n");
      sb.append("Manual Hide:       "+manualHide+"\n");
      if (windowPosition!=null) sb.append("Window Position:   "+windowPosition.toString()+"\n");
      sb.append("Sync Time/Date:    "+syncTimeOption+"\n");
      sb.append("Security Enabled:  "+securityEnabled+"\n");
      sb.append("Transport:         ");
      if (transport!=null) sb.append("\n"+transport.toString());
      else sb.append("null\n");
      sb.append('\n');

      return sb.toString();
   } // end-method

// ==========================================================================

} // end-class

