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
// $Id: DeleterConfirmDialog.java,v 1.2 2003/09/09 22:42:42 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.Conduit.Deleter;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

// ==========================================================================

/** A simple dialog used by the Deleter jConduit to confirm the deletion of a given database.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2003/09/09 22:42:42 $.
  * @version $Revision: 1.2 $
  */

final class DeleterConfirmDialog extends JDialog implements ActionListener, WindowListener {
   private JLabel ivjLabel1 = null;
   private JButton ivjNoButton = null;
   private JPanel ivjPanel1 = null;

   private JList ivjSelectedList = null;
   private JButton ivjYesButton = null;
   private static java.util.ResourceBundle resEnglish = (java.util.ResourceBundle)java.util.ResourceBundle.getBundle("org.jSyncManager.Client.LegacyClient.Resources.Text.JSyncManLegacyClientResources");
   private boolean endState=false;

// ==========================================================================

/** Creates a new Deleter jConduit Confirm JDialog.
  * @param parent the parent frame.
  * @param language the Language object to use when displaying this dialog.
  */

public DeleterConfirmDialog(Dialog parent) {
   super(parent);
   initialize();
}

// ==========================================================================

/** Method to handle events for the ActionListener interface. 
  * @param actionevent java.awt.event.ActionEvent.
  */

public void actionPerformed(ActionEvent actionevent) {
   if(actionevent.getSource() == getYesButton())  {
      setEndState(true);
      return;
   } // end-if

   if(actionevent.getSource() == getNoButton()) {
      setEndState(false);
      return;
   } // end-if

   if(actionevent.getSource() == getYesButton()) {
      dispose();
      return;
   } // end-if

   if(actionevent.getSource() == getNoButton()) {
      dispose();
      return;
   } // end-if
}

// --------------------------------------------------------------------------

private void setupContentsPane() {
   getContentPane().setLayout(new BorderLayout());
   getContentPane().add(getLabel1(), "North");
   getContentPane().add(getPanel1(), "South");
   JScrollPane scrollPane = new JScrollPane();
   scrollPane.getViewport().setView(getSelectedList());
   getContentPane().add(scrollPane, "Center");
}

// --------------------------------------------------------------------------

/** Used to retrieve wether the user wishes to delete the selected database.
  * @return <B>true</B> if the user wishes to delete the selected database, <B>false</B> otherwise.
  */

public boolean getEndState() {
   return endState;
}

// --------------------------------------------------------------------------

private JLabel getLabel1() {
   if(ivjLabel1 == null) {
      ivjLabel1 = new JLabel();
      ivjLabel1.setName("Label1");
      ivjLabel1.setText(resEnglish.getString("Deleter_Confirm_Msg"));
      ivjLabel1.setForeground(Color.red);
   }
   return ivjLabel1;
}

// --------------------------------------------------------------------------

private JButton getNoButton() {
   if(ivjNoButton == null) {
      ivjNoButton = new JButton();
      ivjNoButton.setName("NoButton");
      ivjNoButton.setText(resEnglish.getString("restoreDlgNoBtn"));
   }
   return ivjNoButton;
}

// --------------------------------------------------------------------------

private JPanel getPanel1() {
   if(ivjPanel1 == null) {
      ivjPanel1 = new JPanel();
      ivjPanel1.setName("Panel1");
      ivjPanel1.setLayout(getPanel1GridLayout());
      ivjPanel1.add(getYesButton());
      getPanel1().add(getNoButton(), getNoButton().getName());
   }
   return ivjPanel1;
}

// --------------------------------------------------------------------------

private GridLayout getPanel1GridLayout() {
   GridLayout gridlayout = new GridLayout();
   gridlayout.setColumns(2);
   return gridlayout;
}

// --------------------------------------------------------------------------

private JList getSelectedList() {
   if(ivjSelectedList == null) {
      ivjSelectedList = new JList(new DefaultListModel());
      ivjSelectedList.setName("SelectedList");
   }
   return ivjSelectedList;
}

// --------------------------------------------------------------------------

private JButton getYesButton() {
   if(ivjYesButton == null) {
      ivjYesButton = new JButton();
      ivjYesButton.setName("YesButton");
      ivjYesButton.setText(resEnglish.getString("restoreDBYesBtn"));
   }
   return ivjYesButton;
}

// --------------------------------------------------------------------------

private void initConnections() {
   addWindowListener(this);
   getYesButton().addActionListener(this);
   getNoButton().addActionListener(this);
}

// --------------------------------------------------------------------------

private void initialize() {
   setName("DeleterConfirmDialog");
   setupContentsPane();
   setSize(426, 163);
   setModal(true);
   setTitle(resEnglish.getString("Deleter_Selection_Confirm"));
   initConnections();
   Dimension dimension = Toolkit.getDefaultToolkit().getScreenSize();
   setBounds((dimension.width - 426) / 2, (dimension.height - 163) / 2, 426, 163);
}

// --------------------------------------------------------------------------

private void setEndState(boolean flag) {
   endState = flag;
}

// --------------------------------------------------------------------------

/** Sets the list of data to be displayed to the user.
  * @param data an array of strings containing the data to be displayed.
  */

public void setListData(Object data[]) {
   for(int i = 0; i < data.length; i++) ((DefaultListModel)(getSelectedList().getModel())).addElement(data[i]);
}

// --------------------------------------------------------------------------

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
}

// --------------------------------------------------------------------------

/** Method to handle events for the WindowListener interface. 
  * @param windowevent java.awt.event.WindowEvent.
  */

public void windowClosing(WindowEvent windowevent) {
   if(windowevent.getSource() == this) {
      dispose();
   }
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

// ==========================================================================

} // end-class
