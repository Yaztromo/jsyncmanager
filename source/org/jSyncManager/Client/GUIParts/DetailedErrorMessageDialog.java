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
// $Id: DetailedErrorMessageDialog.java,v 1.8 2003/07/15 17:19:22 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.Client.GUIParts;

import javax.swing.*;
import java.awt.*;
import java.util.*;

// ==========================================================================

/** A class to provide an error dialog that can contain a detailed error message.
  * @author Ian Dallas 
  * @author Last modified by: $Author: yaztromo $ on $Date: 2003/07/15 17:19:22 $.
  * @version $Revision: 1.8 $
  */

public class DetailedErrorMessageDialog extends JDialog {
   private ResourceBundle resources = ResourceBundle.getBundle("org.jSyncManager.Client.Resources.Text.JSyncManClientResources");

   private String descriptionName = resources.getString("detailederror.description");   //"Description: ";
   private String errorName       = resources.getString("detailederror.error");         // "Error: ";
   private String showDetailsName = resources.getString("detailederror.showdetails");   // "Details >";
   private String hideDetailsName = resources.getString("detairederror.hidedetails");   // "< Details";
   private String okName          = resources.getString("ok_button");                   // "OK";

   private JLabel errorLabel;
   private JLabel descriptionLabel;
   private JTextArea detailedMessageTextArea;
   private JScrollPane detailedMessageTextAreaScrollPane;
   private JButton detailsButton;
   private JButton okButton;

   private String detailedMessage;
   private String description;
   private String error;

// ==========================================================================

   /** Constructs a new instance of the DetailedErrorMessageDialog.
     */
   public DetailedErrorMessageDialog() {
   } // end-constructor

// --------------------------------------------------------------------------

   /** Constructs a new instance of the DetailedErrorMessageDialog with the specified owner and title.
     * @param owner the JDialog that owns this dialog.
     * @param title the title to use on this dialog.
     */
   public DetailedErrorMessageDialog(JDialog owner, String title) {
      super(owner, title);
      createFields();
      createPanels();
      setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
   } // end-constructor

// ==========================================================================

   private void createFields() {
      // Create the fields, labels, and buttons
      errorLabel       = new JLabel();
      descriptionLabel = new JLabel();
      okButton         = new JButton(okName);
      detailsButton    = new JButton(showDetailsName);

      // Create the text area and scroll pane
      detailedMessageTextArea = new JTextArea();
      detailedMessageTextArea.setLineWrap(true);
      detailedMessageTextArea.setWrapStyleWord(true);
      detailedMessageTextAreaScrollPane = new JScrollPane(detailedMessageTextArea);
      detailedMessageTextAreaScrollPane.setBorder(new javax.swing.border.EmptyBorder(5,5,0,5));
      detailedMessageTextAreaScrollPane.setVisible(false);

      detailsButton.addActionListener(new java.awt.event.ActionListener() {
         public void actionPerformed(java.awt.event.ActionEvent event) {
            setDetailedMessageVisible(!detailedMessageTextAreaScrollPane.isVisible());
         }
      });

      okButton.addActionListener(new java.awt.event.ActionListener() {
         public void actionPerformed(java.awt.event.ActionEvent event) {
            dispose();
         }
      });

   } // end-method

// --------------------------------------------------------------------------

   private void createPanels() {
      // Create a root JPanel
      JPanel rootPanel = new JPanel();
      rootPanel.setLayout(new BorderLayout());

      // Create a labels JPanel
      JPanel labelPanel=new JPanel();
      labelPanel.setLayout(new GridLayout(0, 2));

      // Create a button JPanel
      JPanel buttonPanel = new JPanel();
      FlowLayout flowLayout = (FlowLayout) buttonPanel.getLayout();
      flowLayout.setAlignment(FlowLayout.RIGHT);

      // Set alignment for the JPanels
      labelPanel.setAlignmentX(JPanel.LEFT_ALIGNMENT);
      buttonPanel.setAlignmentX(JPanel.LEFT_ALIGNMENT);

      // Add fields to panels, and panels to parent panels
      buttonPanel.add(okButton);
      buttonPanel.add(detailsButton);
      labelPanel.add(errorLabel);
      labelPanel.add(Box.createVerticalStrut(10));
      labelPanel.add(descriptionLabel);
      labelPanel.add(Box.createVerticalStrut(10));

      // Add the panels to the root panel
      rootPanel.add(labelPanel, BorderLayout.NORTH);
      rootPanel.add(detailedMessageTextAreaScrollPane, BorderLayout.CENTER);
      rootPanel.add(buttonPanel, BorderLayout.SOUTH);
      getContentPane().add(rootPanel, BorderLayout.CENTER);
   } // end-method

// --------------------------------------------------------------------------

   /** Sets the text describing the details of the error.
     * @param message text describing the details of the error.
     */
   public void setDetailsText(String message) {
      detailedMessageTextArea.setText(message);
   } // end-method

// --------------------------------------------------------------------------

   /** Sets the text describing the details of the error.
     * @param t a Throwable object containing the details of the error.
     */
   public void setDetailsText(Throwable t) {
       setDetailsText(t.toString());
   } // end-method

// --------------------------------------------------------------------------

   /** Sets the text describing the description of the error.
     * @param message text describing the description of the error.
     */
   public void setDescriptionText(String description) {
      setLabelText(descriptionLabel, descriptionName, description);
   } // end-method

// --------------------------------------------------------------------------

   /** Sets the text describing the error message.
     * @param message text describing the error message.
     */
   public void setErrorText(String error) {
      setLabelText(errorLabel, errorName, error);
   } // end-method

// --------------------------------------------------------------------------

   /** Sets the text describing the error message.
     * @param t a Throwable object containing the error message.
     */
   public void setErrorText(Throwable error) {
      setLabelText(errorLabel, errorName, error.toString());
   } // end-method

// --------------------------------------------------------------------------

   private void setLabelText(JLabel label, String preface, String text) {
      text = addLineBreaks(text, preface);
      label.setText("<HTML><BODY>" + preface + text + "</BODY></HTML>");
   } // end-method

// --------------------------------------------------------------------------

   private String addLineBreaks(String text, String preface) {
      java.util.StringTokenizer tokenizer = new java.util.StringTokenizer(text, " ", true);
      StringBuffer buffer = new StringBuffer();
      StringBuffer line = new StringBuffer();

      boolean isFirstLine = true;
      int columnCount = 50 - preface.length();

      while (tokenizer.hasMoreTokens()) {
         String token = tokenizer.nextToken();

         if (line.length() + token.length() > columnCount && line.length() > 0) {
            buffer.append(line.toString() + "<BR>");
            line = new StringBuffer();
            if (isFirstLine) {
               columnCount = 50;
               isFirstLine = false;
            }
         }
         line.append(token);
      }

      buffer.append(line.toString());
      return buffer.toString();
   } // end-method

// --------------------------------------------------------------------------

   private void setDetailedMessageVisible(boolean show) {
      detailedMessageTextAreaScrollPane.setVisible(show);
      if (show) {
         setSize(getWidth(), getHeight() + 150);
         detailsButton.setText(hideDetailsName);
      } else {
         detailsButton.setText(showDetailsName);
         int oldWidth = getWidth();
         pack();
         setSize(oldWidth, getHeight());
      }
      validate();
   } // end-method

// --------------------------------------------------------------------------

   /** Sets the visibility of this dialog.
     * @param b <b>true</b> if this dialog should be visible, <b>false</b> otherwise.
   public void setVisible(boolean b) {
      super.setVisible(b);
      pack();
   } // end-method

// --------------------------------------------------------------------------

   /** A main entry point for testing this dialog class.
     * If you're not sure what will go where when you create this dialog class, run this method for a demo.
     * @param args this method ignores all arguments.
     */
   public static final void main(String args[]) {
      DetailedErrorMessageDialog demd=new DetailedErrorMessageDialog(new javax.swing.JDialog(), "Title");
      demd.setDetailsText("Details text.");
      demd.setDescriptionText("Description Text.");
      demd.setErrorText("Error Text.");
      demd.setVisible(true);
   } // end-static-method

// ==========================================================================

} // end-class

