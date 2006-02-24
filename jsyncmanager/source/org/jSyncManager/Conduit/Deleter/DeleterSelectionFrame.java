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
// $Id: DeleterSelectionFrame.java,v 3.3 2004/11/18 04:37:44 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.Conduit.Deleter;

import java.awt.*;
import java.awt.event.*;
import java.util.ResourceBundle;
import javax.swing.*;

// ==========================================================================

/** Used by the Deleter jConduit to allow the user to select which databases to flag for deletion.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2004/11/18 04:37:44 $.
  * @version $Revision: 3.3 $
  */

final class DeleterSelectionFrame extends JDialog implements ActionListener, WindowListener {
   private JPanel ivjButtonPanel = null;
   private JButton ivjCancelButton = null;
   private JButton ivjDeleteSelected = null;
   private JList ivjList1 = null;
   private Deleter deleter = null;
   private boolean state=false;
   private DeleterConfirmDialog ivjConfirmDlg = null;
   private static java.util.ResourceBundle resEnglish = (java.util.ResourceBundle)java.util.ResourceBundle.getBundle("org.jSyncManager.Conduit.Resources.Text.DeleterConduitResources");

// ==========================================================================

/** Creates a new DeleterSelectionFrame object.
 * @param frame the frame object this dialog will use as it's parent.
 */

public DeleterSelectionFrame(Frame frame) {
   super(frame);
   initialize();
}

// --------------------------------------------------------------------------

/** Creates a new DeleterSelectionFrame object.
 * @param frame the frame object this dialog will use as it's parent.
 * @param language the ResourceBundle object to use to retrieve NLV strings.
 */

public DeleterSelectionFrame(Frame frame, ResourceBundle language) {
   super(frame);
   resEnglish=language;
   initialize();
}

// ==========================================================================

/** Method to handle events for the ActionListener interface. 
  * @param actionevent java.awt.event.ActionEvent.
  */

public void actionPerformed(ActionEvent actionevent) {
   if(actionevent.getSource() == getCancelButton()) {
      userFinished(false);
      return;
   } // end-if

   if(actionevent.getSource() == getDeleteSelected()) {
      getConfirmDlg().setListData(getList1().getSelectedValues());
      getConfirmDlg().show();
      userFinished(getConfirmDlg().getEndState());
      return;
   } // end-if
}

// --------------------------------------------------------------------------

/** Adds an entry to the selection frame JList.
 * @param s the String to add to the list.
 */

public synchronized void addEntry(String s) {
   int size = ((DefaultListModel)(getList1().getModel())).getSize();
   if (((DefaultListModel)(getList1().getModel())).getSize() == 0) {
      ((DefaultListModel)(getList1().getModel())).addElement(s);
   } else {
      int i=0;
      while(i<size && ((String)((DefaultListModel)(getList1().getModel())).elementAt(i)).compareTo(s)<=0) i++;
      if (i>((DefaultListModel)(getList1().getModel())).getSize()) ((DefaultListModel)(getList1().getModel())).addElement(s);
      else ((DefaultListModel)(getList1().getModel())).insertElementAt(s, i);
   } // end-if
} // end-method

// --------------------------------------------------------------------------

private JPanel getButtonPanel() {
   if(ivjButtonPanel == null) {
      try {
         ivjButtonPanel = new JPanel();
         ivjButtonPanel.setName("ButtonPanel");
         ivjButtonPanel.setLayout(getButtonPanelGridLayout());
         ivjButtonPanel.add(getDeleteSelected());
         getButtonPanel().add(getCancelButton(), getCancelButton().getName());
      } catch(Throwable throwable) {
         handleException(throwable);
      }
   }
   return ivjButtonPanel;
}

// --------------------------------------------------------------------------

private GridLayout getButtonPanelGridLayout() {
   GridLayout gridlayout = null;
   try {
      gridlayout = new GridLayout();
      gridlayout.setColumns(2);
   } catch(Throwable throwable) {
      handleException(throwable);
   }
   return gridlayout;
}

// --------------------------------------------------------------------------

private JButton getCancelButton() {
   if(ivjCancelButton == null) {
      try {
         ivjCancelButton = new JButton();
         ivjCancelButton.setName("CancelButton");
         ivjCancelButton.setText(resEnglish.getString("cancelButton"));
      } catch(Throwable throwable) {
         handleException(throwable);
      }
   }
   return ivjCancelButton;
}

// --------------------------------------------------------------------------

private DeleterConfirmDialog getConfirmDlg() {
   if(ivjConfirmDlg == null) {
      try {
         ivjConfirmDlg = new DeleterConfirmDialog(this);
         ivjConfirmDlg.setName("ConfirmDlg");
      } catch(Throwable throwable) {
         handleException(throwable);
      }
   }
   return ivjConfirmDlg;
}

// --------------------------------------------------------------------------

private void setupContentsPane() {
   getContentPane().setLayout(new BorderLayout());
   getContentPane().add(getButtonPanel(), "South");
   JScrollPane scrollPane = new JScrollPane();
   scrollPane.getViewport().setView(getList1());
   getContentPane().add(scrollPane, "Center");
}

// --------------------------------------------------------------------------

private JButton getDeleteSelected() {
   if(ivjDeleteSelected == null) {
      try {
         ivjDeleteSelected = new JButton();
         ivjDeleteSelected.setName("DeleteSelected");
         ivjDeleteSelected.setVisible(true);
         ivjDeleteSelected.setText(resEnglish.getString("Delete_SelectedButton"));
      } catch(Throwable throwable) {
         handleException(throwable);
      }
   }
   return ivjDeleteSelected;
}

// --------------------------------------------------------------------------

private JList getList1() {
   if(ivjList1 == null) {
      try {
         ivjList1 = new JList(new DefaultListModel());
         ivjList1.setName("List1");
      } catch(Throwable throwable) {
         handleException(throwable);
      }
   }
   return ivjList1;
}

// --------------------------------------------------------------------------

private Object[] getSelectedItems() {
   return getList1().getSelectedValues();
}

// --------------------------------------------------------------------------

/** Returns the state of the dialog.
  * @return <B>true</B> if the dialog has completed, <B>false</B> otherwise.
  */

public synchronized boolean getState() {
   return state;
}

// --------------------------------------------------------------------------

private void handleException(Throwable throwable) {
   throwable.printStackTrace(System.err);
}

// --------------------------------------------------------------------------

private void initConnections() {
   addWindowListener(this);
   getCancelButton().addActionListener(this);
   getDeleteSelected().addActionListener(this);
}

// --------------------------------------------------------------------------

private void initialize() {
   setName("DeleterSelectionFrame");
   getContentPane().setLayout(new BorderLayout());
   setupContentsPane();
   setSize(426, 240);
   setTitle(resEnglish.getString("Deleter_Selection_Frame"));
   initConnections();
   setModal(true);
   Dimension dimension = Toolkit.getDefaultToolkit().getScreenSize();
   setBounds((dimension.width - 426) / 2, (dimension.height - 240) / 2, 426, 240);
}

// --------------------------------------------------------------------------

/** Sets the Deleter jConduit object to be used to handle database deletions.
 * @param deleter the Deleter jConduit object used to delete the databases.
 */

public void setDeleter(Deleter deleter) {
   this.deleter = deleter;
}

// --------------------------------------------------------------------------

/** A method to specify when the user has finished making their deletion selections.
  * @param flag <B>true</B> if the user has verified the deletion process, <B>false</B> otherwise.
  */  

private void userFinished(boolean flag) {
   state = flag;
   deleter.setDbList(getSelectedItems());
   dispose();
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
   if(windowevent.getSource() == this) dispose();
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
