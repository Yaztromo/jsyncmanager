// --------------------------------------------------------------------------
// The jSyncManager Project -- Source File.
// Copyright (c) 1998 - 2002 Brad BARCLAY <bbarclay@jsyncmanager.org>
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
// $Id: ApplicationJFrame.java,v 1.4 2003/03/01 06:49:08 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.Client;

import javax.swing.*;
import java.awt.event.*;
import java.awt.*;
import java.io.*;

import org.jSyncManager.API.Threads.*;

/** The main jSyncManager Frame.
  * This class contains the main jSyncManager Swing GUI frame.
  * @author Ian DALLAS &lt;occupant@iandallas.com&gt;
  * <br>Last modified by: $Author$ on $Date$.
  * @version $Revision$
  */

public class ApplicationJFrame extends JFrame implements WindowListener {

  private final static String LOGO_ICON = "org/jSyncManager/Client/Resources/Images/logo_small.png";
  private final static String BACKGROUND_IMAGE = "org/jSyncManager/Client/Resources/Images/background.png";
  private PrintWriter log = null;

  public ApplicationJFrame(UserPreferences preferences) throws Exception {
    addWindowListener(this);

    // This block loads from inside a jar
    // load the icon
    java.net.URL iconURL = AboutDialog.class.getClassLoader().getResource(LOGO_ICON);
    ImageIcon icon = new ImageIcon(iconURL);

    // load the background image
    java.net.URL backgroundURL = AboutDialog.class.getClassLoader().getResource(BACKGROUND_IMAGE);
    ImageIcon backgroundImage = new ImageIcon(backgroundURL);

//    This block loads images locally
//    ImageIcon backgroundImage = new ImageIcon(this.BACKGROUND_IMAGE);
//    ImageIcon icon = new ImageIcon(this.LOGO_ICON);

    this.getContentPane().setLayout(new java.awt.BorderLayout());
    this.getContentPane().add(new JLabel(backgroundImage), BorderLayout.CENTER);

    // Add the spacer
    this.getContentPane().add(Box.createVerticalStrut(18), java.awt.BorderLayout.SOUTH);

    // Frame settings
//    javax.swing.UIManager.setLookAndFeel(new com.incors.plaf.kunststoff.KunststoffLookAndFeel());
//    this.setLocationRelativeTo(null); // centers in screen

    ApplicationJMenuBar menuBar = new ApplicationJMenuBar(this);
    menuBar.setPreferences(preferences);

    // Pass this log object to the Synchronization engine once it's setup
    // to allow the Log TextArea to accept logging messages.
    log = new PrintWriter(new LogStream(menuBar), true);

    this.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
    this.setTitle("jSyncManager "+Synchronizer.getVersion());
    this.setIconImage(icon.getImage());
    this.setJMenuBar(menuBar);
    this.getContentPane().setBackground(java.awt.Color.black);
    this.pack();

  }

/** Method to handle events for the WindowListener interface. 
  * @param windowevent java.awt.event.WindowEvent.
  */

public void windowActivated(WindowEvent windowevent) {
}
/** Method to handle events for the WindowListener interface. 
  * @param windowevent java.awt.event.WindowEvent.
  */

public void windowClosed(WindowEvent windowevent) {
   System.exit(0);
}
/** Method to handle events for the WindowListener interface. 
  * @param windowevent java.awt.event.WindowEvent.
  */

public void windowClosing(WindowEvent windowevent) {
}
/** Method to handle events for the WindowListener interface. 
  * @param windowevent java.awt.event.WindowEvent.
  */

public void windowDeactivated(WindowEvent windowevent) {
}
/** Method to handle events for the WindowListener interface. 
  * @param windowevent java.awt.event.WindowEvent.
  */

public void windowDeiconified(WindowEvent windowevent) {
}
/** Method to handle events for the WindowListener interface. 
  * @param windowevent java.awt.event.WindowEvent.
  */

public void windowIconified(WindowEvent windowevent) {
}
/** Method to handle events for the WindowListener interface. 
  * @param windowevent java.awt.event.WindowEvent.
  */

public void windowOpened(WindowEvent windowevent) {
}

}