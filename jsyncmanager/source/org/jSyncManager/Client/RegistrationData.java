// --------------------------------------------------------------------------
// The jSyncManager Project -- Source File.
// Copyright (c) 1998 - 2004 Brad BARCLAY <bbarclay@jsyncmanager.org>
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
// $Id: RegistrationData.java,v 3.4 2004/08/12 21:43:48 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.Client;

import org.jSyncManager.API.Conduit.AbstractConduit;
import org.jSyncManager.Conduit.DefaultConduit;
import java.awt.Rectangle;
import java.io.*;
import java.util.*;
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
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2004/08/12 21:43:48 $.
  * @version $Revision: 3.4 $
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
   
   /** The name of the default jConduit storage file.                */
   public static String JCONDUIT_FILE = "jsyncman.jconduits";

   /** The name off the ddefault preferences file.                   */
   public static String PREFERENCES_FILE = "jsyncman.prefs";
   
   /** The name of the jConduit file being used by this instance.    */
   private transient String jConduitFile = JCONDUIT_FILE;

   /** The fixed serial version for this class.                      */
   static final long serialVersionUID = 1060745276708352687L;

// ==========================================================================

   /** Creates a new instance of the Registration Data user application preferences object.
     */
   public RegistrationData() {
   } // end-constructor

// ==========================================================================

   /** Finalizes this object by ensuring its values are properly saved.
     * @exception Throwable thrown in the event any un-handleable throwables are generated during finalization.
     */
   protected void finalize() throws Throwable {
      String s = Synchronizer.getHomeDirectory();
      String s1 = System.getProperty("file.separator");
      FileOutputStream fileoutputstream = new FileOutputStream(s + s1 + PREFERENCES_FILE);
      DeflaterOutputStream deflateroutputstream = new DeflaterOutputStream(fileoutputstream);
      ObjectOutputStream objectoutputstream = new ObjectOutputStream(fileoutputstream);
      objectoutputstream.writeObject(this);
      objectoutputstream.flush();
      deflateroutputstream.close();
      fileoutputstream.close();
      super.finalize();
   } // end-method

// --------------------------------------------------------------------------

   /** Retreives a list of the IDs allowed to synchronize with this jSyncManager instance.
     * @return an array of Palm user ID numbers representing the values allowed to synchronize.
     */
   public int[] getAllowedIDs() {
      return allowedIDs;
   } // end-method

// --------------------------------------------------------------------------

   /** Retreives the specified installed jConduit.
     * @param i the jConduit index to retreive.
     * @return the jConduit from the specified index.
     */
   public AbstractConduit getConduit(int i) {
      return (AbstractConduit)getConduits().elementAt(i);
   } // end-method

// --------------------------------------------------------------------------

   /** Retreives an installed jConduit by name.
     * @param s the name of the jConduit to retreive.
     * @return the jConduit with the specified name.
     * @exception ConduitNotFoundException thrown if the named jConduit isn't installed.
     */
   public AbstractConduit getConduit(String s) throws ConduitNotFoundException {
      for (int i = 0; i < getConduits().size(); i++) {
         if (s.equals(((AbstractConduit) getConduits().elementAt(i)).getConduitName())) {
            return (AbstractConduit) getConduits().elementAt(i);
         }
      }
      throw new ConduitNotFoundException("Conduit \"" + s + "\" not found.");
   } // end-method

// --------------------------------------------------------------------------

   /** Gets the count of installed jConduits.
     * @return the count of installed jConduits.
     */
   public int getConduitCount() {
      return getConduits().size();
   } // end-method

// --------------------------------------------------------------------------

   /** Gets all installed jConduits as a Vector object.
     * @return all installed jConduits as a Vector object.
     */
   public synchronized java.util.Vector getConduits() {
      return conduits;
   } // end-method

// --------------------------------------------------------------------------

   /** Retreives the default jConduit.
     * @deprecated the Synchronization engine now takes care of this.  This method only exists 
     * to satisfy the LegacyClient, and will be removed in the next release.
     * @return the default jConduit.
     */
   public DefaultConduit getDefaultConduit() {
      return defaultConduit;
   } // end-method

// --------------------------------------------------------------------------

   /** Checks to see if popups are enabled or disabled.
     * @return <b>true</b> if popups are allowed, <b>false</b> otherwise.
     */
   public boolean getDisablePopups() {
      return disablePopups;
   } // end-method

// --------------------------------------------------------------------------

   /** Checks to see if the manual hide option is enabled.
     * @return <b>true</b> if manual hide is enabled, <b>false</b> otherwise.
     */
   public boolean getManualHide() {
      return manualHide;
   } // end-method

// --------------------------------------------------------------------------

   /** Checks to see if the active transport is a modem transport.
     * @return <b>true</b> if this transport is an instance of ModemTransport, <b>false</b> otherwise.
     */
   public boolean getModemFlag() {
      return (transport instanceof ModemTransport);
   } // end-method

// --------------------------------------------------------------------------

   /** Retreives the number of IDs allowed to synchronize with this system.
     * @return the number of IDs allowed to synchronize with this system.
     */
   public int getNumAllowedIDs() {
      return numAllowedIDs;
   } // end-method

// --------------------------------------------------------------------------

   /** Tests to see if security is enabled or not.
     * @return <b>true</b> if security is enabled, <b>false</b> otherwise.
     */
   public boolean getSecurityEnabled() {
      return securityEnabled;
   } // end-method

// --------------------------------------------------------------------------

   /** Tests to see if date/time synchronization is enabled or not.
     * @return <b>true</b> if date/time synchronization is enabled, <b>false</b> otherwise.
     */
   public boolean getSyncTimeOption() {
      return syncTimeOption;
   } // end-method

// --------------------------------------------------------------------------

   /** Retreives the saved window position for the jSyncManager frame.
     * @return the Rectangle object representing the co-ordinates for the frames corners.
     */
   public Rectangle getWindowPosition() {
      return windowPosition;
   } // end-method

// --------------------------------------------------------------------------

   /** Tests to see if this instance is configured.
     * @return <b>true</b> if this instance is configured, <b>false</b> otherwise.
     */
   public boolean isConfigured() {
      return configured;
   } // end-method

// --------------------------------------------------------------------------

   /** Loads an existing RegistrationData instance from disk.
     * @param server <B>true</B> if we should work with the server jConduit file, <B>false</B> otherwise.
     * @return the loaded RegistrationData instance.
     */
   public static RegistrationData loadRegistrationData(boolean server) {
      RegistrationData registrationdata = null;
      String s = Synchronizer.getHomeDirectory();
      String s1 = System.getProperty("file.separator");
      
      String jConduitFile;
      if (server) jConduitFile = org.jSyncManager.Server.Server.JCONDUIT_FILE;
      else jConduitFile = RegistrationData.JCONDUIT_FILE;
   
      try {
         FileInputStream fis1 = new FileInputStream(s + s1 + PREFERENCES_FILE);
         InflaterInputStream inflaterinputstream = new InflaterInputStream(fis1);
         ObjectInputStream objectinputstream = new ObjectInputStream(inflaterinputstream);
         registrationdata = (RegistrationData)objectinputstream.readObject();
         objectinputstream.close();
         inflaterinputstream.close();
         fis1.close();
      } catch(Exception ex) {
         registrationdata=new RegistrationData();
      }

      if (server) registrationdata.jConduitFile = RegistrationData.JCONDUIT_FILE;

      try {
         FileInputStream fis2 = new FileInputStream(s + s1 + jConduitFile);
         InflaterInputStream inflaterinputstream = new InflaterInputStream(fis2);
         ObjectInputStream objectinputstream = new ObjectInputStream(inflaterinputstream);
         registrationdata.conduits = (Vector)objectinputstream.readObject();
         objectinputstream.close();
         inflaterinputstream.close();
         fis2.close();
      } catch(Exception ex) {
         registrationdata.conduits=new Vector();
      }

      registrationdata.initConduits();

      return registrationdata;
   } // end-method

// --------------------------------------------------------------------------

   /** Registers (adds) a jConduit to the installed list.
     * @param conduit the jConduit instance to add.
     */
   public void registerConduit(AbstractConduit conduit) {
      conduits.addElement(conduit);
   } // end-method

// --------------------------------------------------------------------------

   /** Removes the jConduit at the specified index.
     * @param i the index of the jConduit to remove.
     */
   public void removeConduit(int i) {
      conduits.removeElementAt(i);
   } // end-method

// --------------------------------------------------------------------------

   /** Removes the specified jConduit from the installed list.
     * @param conduit the jConduit to remove.
     */
   public void removeConduit(AbstractConduit conduit) {
      conduits.removeElement(conduit);
   } // end-method

// --------------------------------------------------------------------------

   /** Saves this user application properties object to its file.
     * @exception Exception thrown if any exceptions occur during write.
     */
   public void saveSettings() throws Exception {
      configured=true;
      String s = Synchronizer.getHomeDirectory();
      String s1 = System.getProperty("file.separator");
      FileOutputStream fis1 = new FileOutputStream(s + s1 + PREFERENCES_FILE);
      DeflaterOutputStream deflateroutputstream = new DeflaterOutputStream(fis1);
      ObjectOutputStream objectoutputstream = new ObjectOutputStream(deflateroutputstream);
      objectoutputstream.writeObject(this);
      objectoutputstream.flush();
      deflateroutputstream.close();
      fis1.close();

      FileOutputStream fis2 = new FileOutputStream(s + s1 + jConduitFile);
      deflateroutputstream = new DeflaterOutputStream(fis2);
      objectoutputstream = new ObjectOutputStream(deflateroutputstream);
      objectoutputstream.writeObject(conduits);
      objectoutputstream.flush();
      deflateroutputstream.close();
      fis2.close();
   } // end-method

// --------------------------------------------------------------------------

   /** Sets the IDs allowed to synchronize.
     * @param ai an array of allowed IDs.
     */
   public void setAllowedIDs(int ai[]) {
      allowedIDs = ai;
      setNumAllowedIDs(ai.length);
   } // end-method

// --------------------------------------------------------------------------

   /** Sets the disable popup flag.
     * @param flag set to <b>true</b> to disable popups, <b>false</b> otherwise.
     */
   public void setDisablePopups(boolean flag) {
      disablePopups = flag;
   } // end-method

// --------------------------------------------------------------------------

   /** Sets the frame flag for the synchronization dialog.
     * @param b set to <b>true</b> to use a frame, <b>false</b> otherwise.
     */
   public void setFrameFlag(boolean b) {
      useFrameFlag=b;
   } // end-method

// --------------------------------------------------------------------------

   /** Sets the manual hide flag for the synchronization dialog.
     * @param flag set to <b>true</b> to use manual hide, <b>false</b> otherwise.
     */
   public void setManualHide(boolean flag) {
      manualHide = flag;
   } // end-method

// --------------------------------------------------------------------------

   /** Sets the number of allowed IDs.
     * @param i the number of allowed IDs.
     */
   private void setNumAllowedIDs(int i) {
      numAllowedIDs = i;
   } // end-method

// --------------------------------------------------------------------------

   /** Sets the security enablement state flag.
     * @param flag set to <b>true</b> to enable security, <b>false</b> otherwise.
     */
   public void setSecurityEnabled(boolean flag) {
      securityEnabled = flag;
   } // end-method

// --------------------------------------------------------------------------

   /** Sets the date/time sync option.
     * @param flag set to <b>true</b> to enable date/time synchronization, <b>false</b> otherwise.
     */
   public void setSyncTimeOption(boolean flag) {
      syncTimeOption = flag;
   } // end-method

// --------------------------------------------------------------------------

   /** Sets the window position to the specified rectangle.
     * @param rectangle the window position for the main jSyncManager frame.
     */
   public void setWindowPosition(Rectangle rectangle) {
      windowPosition = rectangle;
   } // end-method

// --------------------------------------------------------------------------

   /** Tests to see if the synchronizing dialog should use a frame.
     * @return <b>true</b> if we should use a frame, <b>false</b> otherwise.
     */
   public boolean useFrame() {
      return useFrameFlag;
   } // end-method

// --------------------------------------------------------------------------

   /** Retreives the active transport instance.
     * @return the active transport instance.
     */
   public SLPTransportInterface getTransport() {
      return transport;
   } // end-method

// --------------------------------------------------------------------------

   /** Sets the active transport instance.
     * @param t the active transport instance.
     */
   public void setTransport(SLPTransportInterface t) {
      transport=t;
   } // end-method

// --------------------------------------------------------------------------

/** Initializes all of the loaded jConduits.
  */
private void initConduits() {
   for (Enumeration e = conduits.elements() ; e.hasMoreElements() ;) {
      ((AbstractConduit)e.nextElement()).initialize();
   } /* endfor */
} // end-method

// --------------------------------------------------------------------------

   /** Retreive this user application preferences object as a String.
     * @return  this user application preferences object as a String.
     */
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

