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
// $Id: RestoreDialog.java,v 1.1 2003/07/09 09:09:39 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.Client.GUIParts;

import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.io.*;
import javax.swing.*;
import javax.swing.event.*;

import org.jSyncManager.API.Threads.Synchronizer;

// ==========================================================================

/** The Restore Dialog class.
  * This class extends JDialog to create a dialog that can detect available
  * backup sets, and allow the user to select through them for one to use during
  * a backup procedure.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2003/07/09 09:09:39 $.
  * @version $Revision: 1.1 $
  */

public class RestoreDialog extends JDialog implements ActionListener, ListSelectionListener {
   private JButton okButton = null;
   private JButton cancelButton = null;
   private JLabel directionsLabel = null;
   private JList backupSetList = null;
   private JPanel buttonPanel = null;
   private String selectedElement = null;
   private JPanel mainPanel = null;
   private ResourceBundle rb = ResourceBundle.getBundle("org.jSyncManager.Client.Resources.Text.JSyncManClientResources");
   private DefaultListModel listModel = null;

// ..........................................................................

   private class RestoreSetListElement {
      File setPath = null;
      String setName = null;

      RestoreSetListElement(File f, String s) {
         setPath = f;
         setName = s;
      } // end-constructor

      public String toString() {
         return setName;
      } // end-method
   } // end-inner-class

// ..........................................................................

   private class BackupSetFilter implements FileFilter {
      public boolean accept(File f) {
         return (f.isDirectory() && f.getPath().endsWith(".backup"));
      } // end-method

      public String getDescription() {      
         return rb.getString("restoredlg.filter.desc");
      } // end-method
   } // end-inner-class

// ==========================================================================

   /** Constructs a new Restore Dialog instance.
     * Note that this dialog is automatically modal.
     * @param owner the frame object that owns this dialog.
     */
   public RestoreDialog(Frame owner) {
      super(owner, true);
      initPanel();
   } // end-constructor

// ==========================================================================

   /** Initialize the restore dialog's inner panel.
     */
   private void initPanel() {
      // Init the panels
      mainPanel = new JPanel();
      mainPanel.setLayout(new BorderLayout());
      buttonPanel = new JPanel();
      buttonPanel.setLayout(new FlowLayout());
      
      // Init the buttons
      okButton = new JButton(rb.getString("ok_button"));
      cancelButton = new JButton(rb.getString("cancel_button"));
      okButton.setEnabled(false);

      // Init the label and frame title
      setTitle(rb.getString("restoredlg.title"));
      directionsLabel=new JLabel(rb.getString("restoredlg.desc"));

      // Init the list model
      listModel = new DefaultListModel();

      // Init the list of backup sets
      backupSetList = new JList(listModel);
      JScrollPane scrollPane = new JScrollPane(backupSetList);
      backupSetList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
      backupSetList.addListSelectionListener(this);

      // Setup the button listeners
      okButton.addActionListener(this);
      cancelButton.addActionListener(this);

      // Put the button panel together
      buttonPanel.add(okButton);
      buttonPanel.add(cancelButton);

      // Put together the main panel
      mainPanel.add(directionsLabel, BorderLayout.NORTH);
      mainPanel.add(scrollPane, BorderLayout.CENTER);
      mainPanel.add(buttonPanel, BorderLayout.SOUTH);
      getContentPane().add(mainPanel);

      // Pack and center the dialog
      pack();
      // Done!
   } // end-method

// --------------------------------------------------------------------------

   private void getBackupSets() {
      listModel.clear();
      File[] backupDirs = new File(Synchronizer.getHomeDirectory()).listFiles(new BackupSetFilter());
      for (int i=0;i<backupDirs.length;i++) {
         String temp1=backupDirs[i].getPath();
         String temp2=temp1.replace('_', ' ').substring(temp1.lastIndexOf(File.separator)+1, temp1.indexOf(".backup"));
         listModel.addElement(new RestoreSetListElement(backupDirs[i], temp2));
      } /* endfor */
   } // end-method

// --------------------------------------------------------------------------

   /** The action listener for the dialogs buttons.
     * @param ae the ActionEvent item to process.
     */
   public void actionPerformed(ActionEvent ae) {
      if (!(ae.getSource() instanceof JButton)) return;
      JButton button = (JButton)ae.getSource();

      if (button==cancelButton) {
         backupSetList.clearSelection();
         setVisible(false);
         return;
      } /* endif */

      if (button == okButton) {
         // Do stuff for ok button press here
         setVisible(false);
         return;
      } /* endif */
   } // end-method

// --------------------------------------------------------------------------

   /** This method is called whenever a registered JList is modified.
     * @param e the ListSelectionEvent item to process.
     */
   public void valueChanged(ListSelectionEvent e) {
      if (e.getSource()!=backupSetList) return;

      // If an element is selected, enable the ok button
      if (backupSetList.getSelectedIndex()!=-1) {
         okButton.setEnabled(true);
      } else {
         okButton.setEnabled(false);
      } /* endif */
   } // end-method

// --------------------------------------------------------------------------

   /** Retreives the currently selected backup set element, if available.
     * If no backup set has been selected, this method returns null;
     * @return the File object containing the path to the backup set.
     */
   public File getSelectedBackupSet() {
      if ((RestoreSetListElement)backupSetList.getSelectedValue()==null) return null;
      else return ((RestoreSetListElement)backupSetList.getSelectedValue()).setPath;
   } // end-method

// --------------------------------------------------------------------------

   /** Overrides JDialog.setVisible in order to force the centering of the dialog.
     * @param b <b>true</b> if this dialog should be visible, <b>false</b> otherwise.
     */
   public void setVisible(boolean b) {
      if (b) {
         Rectangle rect=getBounds();
         Dimension dimension = Toolkit.getDefaultToolkit().getScreenSize();
         setBounds((dimension.width - rect.width) / 2, (dimension.height - rect.height) / 2, rect.width, rect.height);

         // Rescan the database set list
         getBackupSets();
         okButton.setEnabled(false);       
      } /* endif */
      super.setVisible(b);
   } // end-method

// ==========================================================================

} // end-class

