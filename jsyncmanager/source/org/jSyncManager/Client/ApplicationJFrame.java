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
// $Id: ApplicationJFrame.java,v 3.0001 2003/10/29 19:39:17 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.Client;

import javax.swing.*;
import java.awt.event.*;
import java.awt.*;
import java.io.*;
import java.util.ResourceBundle;

import org.jSyncManager.API.Threads.*;
import org.jSyncManager.Conduit.DefaultConduit;
import org.jSyncManager.API.Conduit.AbstractConduit;
import org.jSyncManager.API.Protocol.Util.*;
import org.jSyncManager.API.Transport.SLPTransportInterface;
import org.jSyncManager.Client.GUIParts.*;

// ==========================================================================

/** The main jSyncManager Frame.
  * This class contains the main jSyncManager Swing GUI frame.
  * @author Ian DALLAS
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2003/10/29 19:39:17 $.
  * @version $Revision: 3.0001 $
  */

public final class ApplicationJFrame extends JFrame implements WindowListener, SynchronizerListener, TransportChangedListener, ActionListener {

   private final static String LOGO_ICON = "org/jSyncManager/Client/Resources/Images/logo_small.png";
   private final static String BACKGROUND_IMAGE = "org/jSyncManager/Client/Resources/Images/background.png";
   private PrintWriter log = null;
   private DefaultConduit defConduit = null;
   private ApplicationJMenuBar menuBar = null;
   private Synchronizer syncEngine = null;
   private Thread syncThread = null;
   private RegistrationData prefs = null;
   private StatusDialog statusdlg = new StatusDialog(this, false);
   private PrintWriter statusStream=new PrintWriter(new org.jSyncManager.Client.LogStream(statusdlg));
   private RestoreDialog restoreDlg = null;
   private ResourceBundle rb=ResourceBundle.getBundle("org.jSyncManager.Client.Resources.Text.JSyncManClientResources");

// ==========================================================================

/** Creates the main jSyncManager application frame, using the specified user preferences object.
  * @param preferences the user application preferences object to use.
   */
public ApplicationJFrame(RegistrationData preferences) throws Exception {
      addWindowListener(this);
      prefs = preferences;

      // This block loads from inside a jar
      // load the icon
      java.net.URL iconURL = AboutDialog.class.getClassLoader().getResource(LOGO_ICON);
      ImageIcon icon = new ImageIcon(iconURL);

      // load the background image
      java.net.URL backgroundURL = AboutDialog.class.getClassLoader().getResource(BACKGROUND_IMAGE);
      ImageIcon backgroundImage = new ImageIcon(backgroundURL);

      this.getContentPane().setLayout(new java.awt.BorderLayout());
      this.getContentPane().add(new JLabel(backgroundImage), BorderLayout.CENTER);

      // Add the spacer
      this.getContentPane().add(Box.createVerticalStrut(18), java.awt.BorderLayout.SOUTH);

      // Frame settings
      menuBar = new ApplicationJMenuBar(this, preferences);

      restoreDlg = new RestoreDialog(this);

      this.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
      this.setTitle("jSyncManager "+Synchronizer.getVersion());
      this.setIconImage(icon.getImage());
      this.setJMenuBar(menuBar);
      this.getContentPane().setBackground(java.awt.Color.black);
      this.pack();
      if (preferences.getWindowPosition()!=null) setBounds(preferences.getWindowPosition());
      setVisible(true);
      menuBar.setTransportListener(this);
} // end-constructor

// ==========================================================================

/** Method to handle events for the WindowListener interface. 
  * @param windowevent java.awt.event.WindowEvent.
  */
public void windowActivated(WindowEvent windowevent) {
}

// --------------------------------------------------------------------------

/** Method to handle events for the WindowListener interface. 
  * @param windowevent java.awt.event.WindowEvent.
  */
public void windowClosed(WindowEvent windowevent) {
   prefs.setWindowPosition(this.getBounds());
   try {
      prefs.saveSettings();
   } /* endtry */
   catch (Throwable t) {
      t.printStackTrace(System.err);
   } /* endcatch */
   System.exit(0);
}

// --------------------------------------------------------------------------

/** Method to handle events for the WindowListener interface. 
  * @param windowevent java.awt.event.WindowEvent.
  */
public void windowClosing(WindowEvent windowevent) {
}

// --------------------------------------------------------------------------

/** Method to handle events for the WindowListener interface. 
  * @param windowevent java.awt.event.WindowEvent.
  */
public void windowDeactivated(WindowEvent windowevent) {
}

// --------------------------------------------------------------------------

/** Method to handle events for the WindowListener interface. 
  * @param windowevent java.awt.event.WindowEvent.
  */
public void windowDeiconified(WindowEvent windowevent) {
}

// --------------------------------------------------------------------------

/** Method to handle events for the WindowListener interface. 
  * @param windowevent java.awt.event.WindowEvent.
  */
public void windowIconified(WindowEvent windowevent) {
}

// --------------------------------------------------------------------------

/** Method to handle events for the WindowListener interface. 
  * @param windowevent java.awt.event.WindowEvent.
  */
public void windowOpened(WindowEvent windowevent) {
}

// --------------------------------------------------------------------------

/** This message is called by the Synchronizer instance specified when it has completed
  * a synchronization.
  * @param s a reference to the Synchronizer that has completed a sync job.
  */
public void endOfSync(Synchronizer s) {
   // This method should be implemented to do any necessary GUI tasks when the sync ends.
   // Examples include dismissing the "synchronizing" dialog, re-enabling menu items, etc.
   menuBar.changeMenuItemVisibility(true);
   statusdlg.getImagePanel().setEndImages();
    synchronized(this) {
        try {
            wait(2500L);
            menuBar.resetSyncType();
            wait(2000L);
        } catch(InterruptedException ex2) {}
    }
   statusdlg.dispose();
} // end-method 

// --------------------------------------------------------------------------

/** Retrieves a Vector object containing the active instances of the conduits to be synchronized.
  * Conduits are only used during a standard sync.  This method is not called for a backup or restore sync.
  * @return a Vector object containing the active instances of the conduits to be synchronized.
  * @param s a reference to the Synchronizer that has completed a sync job.
  */
public java.util.Vector getConduits(Synchronizer s) {
   // This method should return a Vector containing the selected jConduits.
   return prefs.getConduits();
} // end-method

// --------------------------------------------------------------------------

/** Retrieves the DefaultConduit object to be used at the end of a standard sync.
  * @param s a reference to the Synchronizer that has completed a sync job.
  * @return the DefaultConduit object to be used at the end of a standard sync.
  */
public AbstractConduit getDefaultConduit(Synchronizer s) {
   if (defConduit==null) defConduit=new DefaultConduit();
   return defConduit;
} // end-method

// --------------------------------------------------------------------------

/** Requests new user information from the sync application.
  * If the Synchronizer engine determines that the handheld contains no user information,
  * it will request that the application provide the necessary information so it may be written
  * to the handheld.  For applications that can't handle this (such as remote servers), return null
  * to inform the Synchronizer that it should reject this user.
  * @param s a reference to the Synchronizer that has completed a sync job.
  * @return a DLPUserInfo object describing the new user, or null.
  */
public DLPUserInfo getNewUserInfo(Synchronizer s) {
   // This method should display a message to the user, requesting that they enter a user name,
   // Blocking until they have done so.
   String name=JOptionPane.showInputDialog(this, rb.getString("username.query"));
	int j = Math.abs(name.hashCode() % 10000);
   DLPUserInfo ret = new DLPUserInfo(j, 1123, 1597, name);
	return ret;
} // end-method

// --------------------------------------------------------------------------

/** Retrieves the type of synchronization to perform.
  * Valid return values include Synchronizer.NORMAL_SYNC, Synchronizer.BACKUP_SYNC, and Synchronizer.RESTORE_SYNC. 
  * @param s a reference to the Synchronizer that has completed a sync job.
  * @return the type of synchronization to perform.
  */
public int getSyncType(Synchronizer s) {
   return menuBar.getSyncTypeSelection();
} // end-method

// --------------------------------------------------------------------------

/** This message is called by the Synchronizer instance specified when it has reached
  * the mid-point of a synchronization job.  The mid-point is defined to be after all user, system,
  * and database info has been read, date and time synchronized (as requested), but before the
  * main synchronization task has begun.
  * @param s a reference to the Synchronizer that has reached the mid-point of a sync job.
  */
public void midSync(Synchronizer s) {
   // Do any mid-sync tasks here.  These can include updating the synchronization dialog to show
   // That we've hit the next stage of the sync process.
   statusdlg.getImagePanel().setSyncImages();
} // end-method

// --------------------------------------------------------------------------

/** Gives the application a chance to process the user info for the handhelds owner.
  * Processing of this information is application-specific.  An application
  * may simply return from this method with no penalty.
  * @param userInfo the DLPUserInfo object for the currently synchronizing handheld.
  * @param s a reference to the Synchronizer that has completed a sync job.
  */
public void processUser(DLPUserInfo userInfo, Synchronizer s) {
   return;
} // end-method

// --------------------------------------------------------------------------

/** This message is called by the Synchronizer instance specified when it has began
  * a synchronization job.
  * @param s a reference to the Synchronizer that has started a sync job.
  */
public void startOfSync(Synchronizer s) {
   menuBar.changeMenuItemVisibility(false);
   statusdlg.setVisible(true);
   statusdlg.getImagePanel().setStartImages();
   syncEngine.setStatusStream(statusStream);
} // end-method

// --------------------------------------------------------------------------

/** Requests wether or not date and time synchronization should be used at sync time.
  * Date and Time sync will write the sync hosts current date and time to the handheld.
  * Note however that some users may not desire this functionality, particularily if their
  * handheld is in a different timezone than the system they're syncing against.
  * This method allows the application to provide the user with such a choice.  Note that
  * the user shouldn't be interrupted at sync time with this question -- it should be something they
  * are required to set/unset prior to synchronization.
  * @param s a reference to the Synchronizer that has completed a sync job.
  * @return <b>true</b> if the date/time should be synchronized, <b>false</b> otherwise.
  */
public boolean useTimeSync(Synchronizer s) {
   // This method should be implemented once the time sync option has been 
   // added to the preferences panel.
   return menuBar.isDateTimeSyncEnabled();
} // end-method

// --------------------------------------------------------------------------

/** Requests user validation from the implementing application.
  * An application implementing synchronization functionality through the Synchronizer class
  * has the option of accepting or rejecting users based on their user ID.
  * Note that it is perfectly acceptable to hard-code this call to return <b>true</b> to allow anyone to sync.
  * However, hard-coding to always return <b>false</b> will prevent anyone from ever synchronizing.
  * @param userID int
  * @param s a reference to the Synchronizer that has completed a sync job.
  * @return <b>true</b> if the application is willing to allow this user to sync, <b>false</b> otherwise.
  */
public boolean validateUser(int userID, Synchronizer s) {
   return true;
} // end-method

// --------------------------------------------------------------------------

/** Gets the database set to be used for the restore operation.
  * If the sync type equals Synchronizer.RESTORE_SYNC, this method will be called at sync time
  * to retreive the DLPDatabaseSet containing the databases to be restored.
  * @return the DLPDatabaseSet object containing the databases to be restored.
  */
public File getRestoreDatabasePath() {
   return restoreDlg.getSelectedBackupSet();
} // end-method

// --------------------------------------------------------------------------

/** This method will be called when the used has changed their transport class.
  * @param t the new Transport instance to be used.
  */
public void changeTransport(SLPTransportInterface t) {
   if (syncThread!=null) syncThread.interrupt();
   if (log==null) log = new PrintWriter(new LogStream(menuBar), true);
   syncEngine = new Synchronizer(t, this);
   syncEngine.setLogStream(log);
   syncThread = new Thread(syncEngine);
   syncThread.start();
} // end-method

// --------------------------------------------------------------------------

/** The action event handler method.
  * @param ae the ActionEvent to be handled.
  */
public void actionPerformed(ActionEvent ae) {
   if (!(ae.getSource() instanceof JRadioButtonMenuItem)) return;
   
   if (ae.getSource()==menuBar.restore) {
      // The restore button was pressed -- display the restore dialog
      restoreDlg.setVisible(true);
      if (restoreDlg.getSelectedBackupSet()==null) {
         // Switch back to "normal" sync mode.
         menuBar.resetSyncType();
      } /* endif */
   } /* endif */
} // end-method

// ==========================================================================

} // end-class
