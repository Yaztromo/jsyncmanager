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
// $Id: StatusDialog.java,v 1.8 2003/06/26 02:25:23 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.Client.GUIParts;

import java.awt.*;
import java.util.ResourceBundle;
import javax.swing.*;
import org.jSyncManager.Client.*;
import org.jSyncManager.API.Threads.Synchronizer;
import org.jSyncManager.Conduit.DefaultConduit;
import org.jSyncManager.API.Protocol.Util.DLPDatabaseSet;
import org.jSyncManager.API.Protocol.Util.DLPUserInfo;

// ==========================================================================

/** The synchronization status pop-up dialog class.
  * This class displays the synchronization status dialog during synchronization.
  * @author Dave BARTMESS &lt;dbartmess@jsyncmanager.org&gt;
  * <br>Last modified by: $Author$ on $Date$.
  * @version $Revision$
  */
public class StatusDialog extends javax.swing.JDialog implements LogStreamInterface {
   private ResourceBundle resEnglishStrings = (java.util.ResourceBundle)java.util.ResourceBundle.getBundle("org.jSyncManager.Client.GUIParts.Resources.Text.StatusDialogResources");
   private JPanel MainPanel;
   private JTextField txtTitle;
   private JTextField txtStatus;
   private ImageSetPanel imagePanel;
   private JPanel ButtonPanel;
   private JButton btnCancel;

   private JButton startSyncButton = null;
   private JButton midSyncButton = null;
   private JButton endSyncButton = null;
   private ImageIcon startSyncIcon = null;
   private ImageIcon midSyncIcon = null;
   private ImageIcon endSyncIcon = null;
    
// ==========================================================================

   /** Creates new StatusDialog object.
     * @param parent JFrame parent of dialog.
     * @param modal <b>true</b> if this dialog should be modal, <b>false</b> otherwise.
     */
   public StatusDialog(javax.swing.JFrame parent, boolean modal) {
      super(parent, modal);
      initComponents();
   } // end-constructor
    
// ==========================================================================

   /** This method is called from within the constructor to
     * initialize the form.
     */
   private void initComponents() {
      java.awt.GridBagConstraints gridBagConstraints;

      MainPanel = new javax.swing.JPanel();
      txtTitle = new javax.swing.JTextField();
      txtStatus = new javax.swing.JTextField();
      ButtonPanel = new javax.swing.JPanel();
      btnCancel = new javax.swing.JButton();
      imagePanel = new ImageSetPanel();

      setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
      setTitle(resEnglishStrings.getString("frame.title"));
      setCursor(new java.awt.Cursor(java.awt.Cursor.WAIT_CURSOR));
      setName("StatusDialog");
      setResizable(false);
      addWindowListener(new java.awt.event.WindowAdapter() {
         public void windowClosing(java.awt.event.WindowEvent evt) {
            closeDialog(evt);
         }
      });

      MainPanel.setLayout(new java.awt.GridBagLayout());

      txtTitle.setEditable(false);
      txtTitle.setHorizontalAlignment(javax.swing.JTextField.CENTER);
      txtTitle.setText(resEnglishStrings.getString("dialog.title"));
      txtTitle.setBorder(null);
      txtTitle.setFont(new java.awt.Font("Default", 3, 14));
      txtTitle.setPreferredSize(new java.awt.Dimension(150, 24));
      gridBagConstraints = new java.awt.GridBagConstraints();
      gridBagConstraints.gridx = 0;
      gridBagConstraints.gridy = 0;
      gridBagConstraints.gridwidth = 3;
      gridBagConstraints.gridheight = 1;
      gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
      gridBagConstraints.weightx = 1.0;
      gridBagConstraints.insets = new java.awt.Insets(5, 5, 5, 5);
      MainPanel.add(txtTitle, gridBagConstraints);

      txtStatus.setEditable(false);
      txtStatus.setBorder(new javax.swing.border.EtchedBorder());
      txtStatus.setMinimumSize(new java.awt.Dimension(200, 28));
      txtStatus.setPreferredSize(new java.awt.Dimension(250, 28));
      gridBagConstraints = new java.awt.GridBagConstraints();
      gridBagConstraints.gridx = 0;
      gridBagConstraints.gridy = 1;
      gridBagConstraints.gridwidth = 3;
      gridBagConstraints.gridheight = 1;
      gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
      gridBagConstraints.weightx = 1.0;
      gridBagConstraints.insets = new java.awt.Insets(5, 5, 5, 5);
      MainPanel.add(txtStatus, gridBagConstraints);

      gridBagConstraints = new java.awt.GridBagConstraints();
      gridBagConstraints.gridx = 0;
      gridBagConstraints.gridy = 2;
      gridBagConstraints.gridwidth = 3;
      gridBagConstraints.gridheight = 1;
      gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
      gridBagConstraints.weightx = 1.0;
      gridBagConstraints.weighty = 1.0;
      gridBagConstraints.insets = new java.awt.Insets(5, 5, 5, 5);
      MainPanel.add(imagePanel, gridBagConstraints);

      btnCancel.setText(resEnglishStrings.getString("button.cancel"));
      btnCancel.setPreferredSize(new java.awt.Dimension(75, 28));
      btnCancel.addActionListener(new java.awt.event.ActionListener() {
         public void actionPerformed(java.awt.event.ActionEvent evt) {
            btnCancelActionPerformed(evt);
         }
      });

      ButtonPanel.add(btnCancel);

      gridBagConstraints = new java.awt.GridBagConstraints();
      gridBagConstraints.gridx = 0;
      gridBagConstraints.gridy = 3;
      gridBagConstraints.gridwidth = 3;
      gridBagConstraints.gridheight = 1;
      gridBagConstraints.insets = new java.awt.Insets(5, 5, 5, 5);
      MainPanel.add(ButtonPanel, gridBagConstraints);

      getContentPane().add(MainPanel, java.awt.BorderLayout.CENTER);

      pack();
   } // end-method

// --------------------------------------------------------------------------

   private void btnCancelActionPerformed(java.awt.event.ActionEvent evt) {
      // Add your handling code here:
      setVisible(false);
      dispose();
   } // end-method
    
// --------------------------------------------------------------------------

   /** Closes the dialog.
     */
   private void closeDialog(java.awt.event.WindowEvent evt) {
      setVisible(false);
      dispose();
   } // end-method
    
// --------------------------------------------------------------------------

   /** Main (test) method
     * @param args the command line arguments
     */
   public static void main(String args[]) {
      new StatusDialog(new javax.swing.JFrame(), true).show();
      System.exit(0);
   } // end-method
    
// --------------------------------------------------------------------------

   /** Getter for property btnCancel.
     * @return Value of property btnCancel.
     *
     */
   public javax.swing.JButton getBtnCancel() {
      return btnCancel;
   } // end-method
    
// --------------------------------------------------------------------------

   /** Setter for property btnCancel.
     * @param btnCancel New value of property btnCancel.
     */
   public void setBtnCancel(javax.swing.JButton btnCancel) {
      this.btnCancel = btnCancel;
   } // end-method
    
// --------------------------------------------------------------------------

   /** Getter for property TextPanel.
     * @return Value of property TextPanel.
     */
   public javax.swing.JPanel getMainPanel() {
      return MainPanel;
   } // end-method
    
// --------------------------------------------------------------------------

   /** Setter for property TextPanel.
     * @param TextPanel New value of property TextPanel.
     */
   public void setMainPanel(javax.swing.JPanel mainPanel) {
      this.MainPanel = mainPanel;
   } // end-method
    
// --------------------------------------------------------------------------

   /** Getter for property txtStatus.
     * @return Value of property txtStatus.
     */
   public javax.swing.JTextField getTxtStatus() {
      return txtStatus;
   } // end-method
    
// --------------------------------------------------------------------------

   /** Setter for property txtStatus.
     * @param txtStatus New value of property txtStatus.
     */
   public void setTxtStatus(javax.swing.JTextField txtStatus) {
      this.txtStatus = txtStatus;
   } // end-method
    
// --------------------------------------------------------------------------

   /** Setter for property txtStatus.
     * @param txtStatus New value of property txtStatus.
     */
   public void setStatus(java.lang.String status) {
      this.getTxtStatus().setText(status);
   } // end-method
    
// --------------------------------------------------------------------------

   /** Getter for property txtTitle.
     * @return Value of property txtTitle.
     */
   public javax.swing.JTextField getTxtTitle() {
      return txtTitle;
   } // end-method
    
// --------------------------------------------------------------------------

   /** Setter for property txtTitle.
     * @param txtTitle New value of property txtTitle.
     */
   public void setTxtTitle(javax.swing.JTextField txtTitle) {
      this.txtTitle = txtTitle;
   } // end-method

// --------------------------------------------------------------------------

   /** Method callback from Synchornizer to set text field in dialog
     *  @param in String containing status text for display
     */
   public void postToLog(String in) {
      getTxtStatus().setText(in);
   } // end-method
    
// --------------------------------------------------------------------------

   /** Getter for property imagePanel.
     * @return Value of property imagePanel.
     */
   public org.jSyncManager.Client.GUIParts.ImageSetPanel getImagePanel() {
      return imagePanel;
   } // end-method
    
// --------------------------------------------------------------------------

   /** Setter for property imagePanel.
     * @param imagePanel New value of property imagePanel.
     */
   public void setImagePanel(org.jSyncManager.Client.GUIParts.ImageSetPanel imagePanel) {
      this.imagePanel = imagePanel;
   } // end-method

// --------------------------------------------------------------------------

   /** Sets the visibility of this dialog.
     * @param b <b>true</b> if this dialog should be visible, <b>false</b> otherwise.
     */
   public void setVisible(boolean b) {
      if (b) {
         java.awt.Rectangle rect=getBounds();
         java.awt.Dimension dimension = java.awt.Toolkit.getDefaultToolkit().getScreenSize();
         setBounds((dimension.width - rect.width) / 2, (dimension.height - rect.height) / 2, rect.width, rect.height);
      } /* endif */
      super.setVisible(b);
   } // end-method

// ==========================================================================

} // end-class

