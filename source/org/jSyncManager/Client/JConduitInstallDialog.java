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
// $Id$
// --------------------------------------------------------------------------

package org.jSyncManager.Client;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import java.util.ResourceBundle;

// ==========================================================================

/** The jConduit Install Dialog.
  * This class prompts the user to select the jConduit they wish to install.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author$ on $Date$.
  * @version $Revision$
  */

public class JConduitInstallDialog extends JDialog {
   private static ResourceBundle rb = ResourceBundle.getBundle("org.jSyncManager.Client.Resources.Text.JSyncManClientResources");
   private JLabel directionLabel = new JLabel(rb.getString("conduit.dlg.directuser"));
   JButton okButton      = new JButton(rb.getString("ok_button"));
   JButton cancelButton  = new JButton(rb.getString("cancel_button"));
   JTextField entryField = new JTextField();

// ==========================================================================

/** Construct a new JConduitInstallDialog using the specified owner Frame.
  * @param owner the owning Frame object for this dialog.
  */
public JConduitInstallDialog(Dialog owner) {
   super(owner, rb.getString("conduit.dlg.dlgtitle"), true);
   setupComponents();
} // end-constructor

// ==========================================================================

/** Setup and layout the components for this dialog.
  */
private void setupComponents() {
   Container cp=getContentPane();
   cp.add(directionLabel, BorderLayout.NORTH);
   cp.add(entryField, BorderLayout.CENTER);
   JPanel btnPanel=new JPanel();
   btnPanel.setLayout(new FlowLayout());
   btnPanel.add(okButton);
   btnPanel.add(cancelButton);
   cp.add(btnPanel, BorderLayout.SOUTH);
   pack();
   Rectangle rect=getBounds();
   Dimension dimension = java.awt.Toolkit.getDefaultToolkit().getScreenSize();
   setBounds((dimension.width - rect.width) / 2, (dimension.height - rect.height) / 2, rect.width, rect.height);
} // end-method

// --------------------------------------------------------------------------

public static void main(String args[]) {
   (new JConduitInstallDialog(new JDialog())).setVisible(true);
} // end-static-method

// ==========================================================================

} // end-class

