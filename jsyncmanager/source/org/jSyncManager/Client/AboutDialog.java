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
// $Id: AboutDialog.java,v 3.4 2004/10/08 05:51:17 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.Client;

import javax.swing.*;
import java.awt.Frame;
import java.awt.BorderLayout;
import java.util.ResourceBundle;

import org.jSyncManager.API.Threads.VersionInfo;

// ==========================================================================

/** The About Dialog.
  * This class contains the data from the jSyncManager About Dialog.
  * @author Ian DALLAS 
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2004/10/08 05:51:17 $.
  * @version $Revision: 3.4 $
  */

public final class AboutDialog extends JDialog {
   private String LOGO_LARGE = "org/jSyncManager/Client/Resources/Images/logo_large.gif";
   private static ResourceBundle rb = ResourceBundle.getBundle("org.jSyncManager.Client.Resources.Text.JSyncManClientResources");

// ==========================================================================

   /** Constructs a new About Dialog with the specified parent frame.
     * @param frame the parent frame for this dialog.
     */
   public AboutDialog(Frame frame) {
      super(frame);

      // load the icon
      java.net.URL logoURL = AboutDialog.class.getClassLoader().getResource(LOGO_LARGE);
      ImageIcon logo = new ImageIcon(logoURL);

      JEditorPane textPane = new JEditorPane("text/html", "<html></html>");
      textPane.setEditable(false);
      textPane.setOpaque(false);

      textPane.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
      textPane.setSize(500,500);

      String aboutText = "jSyncManager,"+VersionInfo.getCurrentVersion().toString()+rb.getString("version.info");
      textPane.setText(aboutText);

      this.getContentPane().setLayout(new BorderLayout());
      this.getContentPane().add(new JLabel(logo),BorderLayout.NORTH);

      this.getContentPane().add(textPane,BorderLayout.SOUTH);
      this.setResizable(false);
      this.pack();

      this.getContentPane().setBackground(java.awt.Color.white);
      this.setTitle(rb.getString("jsyncman.about"));
      pack();
   } // end-constructor

// ==========================================================================

} // end-class

