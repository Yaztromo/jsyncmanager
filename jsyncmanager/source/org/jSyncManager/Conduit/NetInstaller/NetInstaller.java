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
// $Id: NetInstaller.java,v 1.7 2005/03/09 05:17:23 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.Conduit.NetInstaller;

import org.jSyncManager.API.Conduit.*;
import org.jSyncManager.API.Protocol.NotConnectedException;
import org.jSyncManager.API.Protocol.Util.*;
import org.jSyncManager.API.Threads.Synchronizer;

import java.awt.event.*;
import java.net.*;
import java.util.*;
import javax.swing.*;
import java.io.*;
import java.awt.*;

// ==========================================================================

/** This jConduit allows for the installation of PRC and PDB files from URLs
  * described by a text file at the specified URL.
  * This jConduit works by reading a text file as retrieved from a URL, which is a simple
  * list of URLs pointing to PRC and/or PDB files.  Each file is downloaded and installed to the
  * handheld if the handheld doesn't already have the database, or only has an older 
  * version of the database available.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $.
  * @version $Revision: 1.7 $
  */

public class NetInstaller extends AbstractInstaller implements ActionListener {

   private transient JTextField tf = null;
   public static final String PROPERTY_FILENAME = "netinstaller.properties";

// ==========================================================================

/** Net Installer Constructor.
  */
public NetInstaller() {
	super();
} // end-constructor

// ==========================================================================

/** Returns a list of databases to be installed to the handheld at sync time.
  * This method will try to load the file "netinstaller.properties" in order to get the URL of the database list,
  * and then attempt to read each line from the database list and pass them into the DLPDatabase URL loader
  * to create the list of dataase to be installed.
  * @param handler the ConduitHandler object for this sync (so you can check handheld data if necessary)
  * @param userInfo the DLPUserInfo object for the currently synchronizing user.
  * @return an array of DLPDatabase objects.
  * @see org.jSyncManager.API.Protocol.Util.DLPDatabase
  */
protected DLPDatabase[] getDatabaseList(ConduitHandler handler, DLPUserInfo userInfo) {
   try {
      URL databaseList = getDatabaseListURL();
      if (databaseList == null) return null;
      
      InputStream is = databaseList.openStream();
      BufferedReader br = new BufferedReader(new InputStreamReader(is));
      Vector v = new Vector();
      String temp;
      
      while((temp=br.readLine())!=null) {
         try {
            v.addElement(new URL(temp));
         } catch (MalformedURLException e) {
            System.err.println("NetInstaller detected a malformed URL:");
            System.err.println("Input data was: \""+temp+"\"");
            System.err.println(e);
            e.printStackTrace(System.err);
         } // end-catch
      } // end-while
      
      if (v.size() == 0) return null;
         
      // We should now have a list of URLs in the vector.  Load each one.
      DLPDatabase[] dbs = new DLPDatabase[v.size()];
      for(int i=0;i<v.size();i++) {
         try {
            dbs[i]=DLPDatabase.importFromURL((URL)v.elementAt(i));
         } catch (DatabaseFormatException dfe) {
            // Mark the database as null.
            dbs[i] = null;
         } /* endcatch */
      } /* endfor */
         
      return dbs;         
   } catch (Exception e) {
      e.printStackTrace(System.err);
      return null;
   } /* endcatch */
} //end-method

// --------------------------------------------------------------------------

/** Determines whether or not this database should be installed.
  * This method will check to see if the database is already installed, and if so,
  * wether or not the database the be installed is newer than that present on the handheld.
  * If it's newer (or not present), we install it, otherwise we skip it.
  * @param db the database object to be installed.
  * @param handler the ConduitHandler object for this sync (so you can check handheld data if necessary)
  * @param user the DLPUserInfo object for the currently syncing user.
  * @return <b>true</b> if this database can be installed, <b>false</b> otherwise.
  */

protected boolean isDatabaseInstallAllowed(DLPDatabase db, ConduitHandler handler, DLPUserInfo user) throws NotConnectedException {
   try {
      // Compare the existing and to-be-installed database versions.
      DLPDatabaseInfo dbInfo = handler.getDatabaseInfo(db.getDatabaseInfo().getName());
      Calendar oldDBCreationTime = dbInfo.getCreationTime().convertToCalendar();
      Calendar newDBCreationTime = db.getDatabaseInfo().getCreationTime().convertToCalendar();

      return newDBCreationTime.after(oldDBCreationTime) || dbInfo.getVersion() < db.getDatabaseInfo().getVersion();
   } catch (ConduitHandlerException che) {
      // The database didn't exist at the start of sync, so we can return true
      return true;
   } /* endcatch */
} // end-method

// --------------------------------------------------------------------------

/** A method to clear the database list.
  * This class doesn't clear the list, as it may live on a non-writable network, and other users
  * may need it.  Besides which, this implementation skips databases which are already installed, so it's
  * unnecessary.  Calling this method is a no-op.
  */
protected void clearDatabaseList() {
   return;
} // end-method

// --------------------------------------------------------------------------

/** A method to handle when a database is to be installed.
  * You may use this method to provide an alert to the user when a database is about to be installed.
  * @param db the database that is about to be installed.
  */

protected void installingDatabase(DLPDatabase db, ConduitHandler handler) throws NotConnectedException {
   handler.postToLog(getConduitResourceBundle().getString("netinstall.sync.installing")+" "+db.getDatabaseInfo().getName());
} // end-method

// --------------------------------------------------------------------------

/** A method to handle when a database is to be skipped (ie: not installed).
  * You may use this method to provide an alert to the user when a database is about to be skipped.
  * @param db the database that is about to be skipped.
  */

protected void skippingDatabase(DLPDatabase db, ConduitHandler handler) throws NotConnectedException {
   try {
      handler.postToLog(getConduitResourceBundle().getString("netinstall.sync.skipping")+" "+db.getDatabaseInfo().getName());
   } catch (NullPointerException e) {
      handler.postToLog(getConduitResourceBundle().getString("netinstall.sync.skipping")+" \"????\"\n"+e.toString());
   } // end-catch
} // end-method

// --------------------------------------------------------------------------

/** A method to handle when an exception is encountered while trying to install a database.
  * You may use this method to provide an alert to the user when the installation of a database 
  * is aborted due to a ConduitHandlerException.  You may refer to the exception to determine why
  * the exception occurred, and to then display a message to the user.
  * @param db the database that was being installed when the exception occurred.
  */

protected void exceptionInstallingDatabase(DLPDatabase db, ConduitHandler handler, ConduitHandlerException e) throws NotConnectedException {
   handler.postToLog(getConduitResourceBundle().getString("netinstall.sync.skipping")+" "+db.getDatabaseInfo().getName()+":");
   handler.postToLog(e.toString());
} // end-method

// --------------------------------------------------------------------------

/** Retrieves the name of the class to use as the Conduits Resource Bundle.
  * @return the fully-qualified classname of the class to use as this jConduits resource bundle.
  */

protected String getResourceBundleName() {
   return "org.jSyncManager.Conduit.Resources.Text.NetInstallerResources";
} // end-method

// --------------------------------------------------------------------------

/** Constructs a configuration panel for this jConduit.
  * @return a JPanel containing the configuration widgets this jConduit requires.
  */
protected JPanel constructConfigPanel() {
   JPanel ret = new JPanel();
   JLabel label = new JLabel(getConduitResourceBundle().getString("netinstall.gui.label"));
   tf = new JTextField();
   tf.setColumns(14);
   JButton btn = new JButton(getConduitResourceBundle().getString("netinstall.gui.button"));
   btn.addActionListener(this);
   
   ret.setLayout(new FlowLayout());
   ret.add(label);
   ret.add(tf);
   ret.add(btn);

   URL loadURL = getDatabaseListURL();
   if (loadURL!=null) tf.setText(loadURL.toString());

   return ret;
} // end-method

// --------------------------------------------------------------------------

/** This method returns the jConduits priority byte.
  * This jConduit requires a very low priority in order to ensure the install is done towards the end.
  * @return the jConduits priority ordering byte.
  */

public byte getPriority() {
	return (byte) -128;
} // end-method

// --------------------------------------------------------------------------

/** This method handles events generated when the "Set" button is pressed in the GUI dialog.
  * @param ae the ActionEvent that triggered this method call.
  */
public void actionPerformed(ActionEvent ae) {
   // If the text field is empty, do nothing.
   if (tf==null || tf.getText()==null || tf.getText().equals("")) return;
   
   Properties props = new Properties();
   props.setProperty("netinstall.url", tf.getText());
   try {
      FileOutputStream fos = new FileOutputStream(Synchronizer.getHomeDirectory()+File.separator+PROPERTY_FILENAME);
      props.store(fos, "jSyncManager Net Installer Properties file.\n# Set the property \"netinstall.url\" to the URL to query for databases.");
      fos.close();
   } catch (Exception e) {
      System.err.println(e.toString());
   } /* endcatch */
} // end-method

// --------------------------------------------------------------------------

/** Get the URL containing the location of the database list file.
  * This method returns a URL object containing the URL of the file containing the database URL list.
  * @return the URL containing the database list file.
  */
protected URL getDatabaseListURL() {
   try {
      Properties propFile = new Properties();
      FileInputStream fis = new FileInputStream(Synchronizer.getHomeDirectory()+File.separator+PROPERTY_FILENAME);
      propFile.load(fis);
      fis.close();
         
      String loadURL = propFile.getProperty("netinstall.url");
      if (loadURL == null) return null;
         
      // We now have the URL as a String.  Make it into a URL object and load the data.
      return new URL(loadURL);
   } catch (Exception e) {
      return null;
   } /* endcatch */
} // end-method

// ==========================================================================

} // end-class
