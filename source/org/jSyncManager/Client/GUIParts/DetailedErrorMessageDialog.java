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
// $Id: DetailedErrorMessageDialog.java,v 1.2 2003/01/06 04:15:19 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.Client.GUIParts;

import javax.swing.*;
import java.awt.*;
import java.util.*;

// ==========================================================================

/** A class to provide an error dialog that can contain a detailed error message.
  * @author Ian Dallas &lt;occupant@iandallas.com&gt;
  * @author Last modified by: $Author: yaztromo $ on $Date: 2003/01/06 04:15:19 $.
  * @version $Revision: 1.2 $
  */

public class DetailedErrorMessageDialog extends JDialog {
  private ResourceBundle resources = ResourceBundle.getBundle("org.jSyncManager.Client.Resources.Text.JSyncManClientResources");

  private String descriptionName = resources.getString("detailederror.description");   //"Description: ";
  private String errorName       = resources.getString("detailederror.error");         // "Error: ";
  private String showDetailsName = resources.getString("detailederror.showdetails");   // "Details >";
  private String hideDetailsName = resources.getString("detairederror.hidedetails");   // "< Details";
  private String okName          = resources.getString("ok_button");           // "OK";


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
    this.createFields();
    this.createPanels();
    //this.setSize(350,300);
    this.pack();
    this.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
  } // end-constructor

// --------------------------------------------------------------------------

  public DetailedErrorMessageDialog(String title) {
    this();
    setTitle(title);
  } // end-constructor

// ==========================================================================

  private void createFields() {
    // Create the fields, labels, and buttons
    this.errorLabel       = new JLabel();
    this.descriptionLabel = new JLabel();
    this.okButton         = new JButton(okName);
    this.detailsButton    = new JButton(showDetailsName);

    // Create the text area and scroll pane
    this.detailedMessageTextArea = new JTextArea();
    this.detailedMessageTextArea.setLineWrap(true);
    this.detailedMessageTextArea.setWrapStyleWord(true);
    this.detailedMessageTextAreaScrollPane = new JScrollPane(detailedMessageTextArea);
    this.detailedMessageTextAreaScrollPane.setBorder(new javax.swing.border.EmptyBorder(5,5,0,5));
    this.detailedMessageTextAreaScrollPane.setVisible(false);

    this.detailsButton.addActionListener(new java.awt.event.ActionListener() {
      public void actionPerformed(java.awt.event.ActionEvent event) {
        setDetailedMessageVisible(!detailedMessageTextAreaScrollPane.isVisible());
      }
    });

    this.okButton.addActionListener(new java.awt.event.ActionListener() {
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
    this.getContentPane().add(rootPanel);

    // Create a main JPanel for the labels and buttons
    JPanel mainPanel = new JPanel();
    BoxLayout layout = new BoxLayout(mainPanel, BoxLayout.Y_AXIS);
    mainPanel.setLayout(layout);
    mainPanel.setBorder(new javax.swing.border.EmptyBorder(5,5,0,5));

    // Create a labels JPanel
    JPanel labelPanel = new JPanel();
    BoxLayout labelLayout = new BoxLayout(labelPanel, BoxLayout.Y_AXIS);
    labelPanel.setLayout(labelLayout);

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
    mainPanel.add(labelPanel);
    mainPanel.add(buttonPanel);

    // Add the panels to the root panel
    rootPanel.add(mainPanel, BorderLayout.NORTH);
    rootPanel.add(detailedMessageTextAreaScrollPane, BorderLayout.CENTER);
  } // end-method

// --------------------------------------------------------------------------

  private void refresh() {
    this.pack();
    this.validate();
  } // end-method

// --------------------------------------------------------------------------

  public void setDetailsText(String message) {
    this.detailedMessageTextArea.setText(message);
    this.refresh();
  } // end-method

// --------------------------------------------------------------------------

  public void setDetailsText(Throwable t) {
     setDetailsText(t.toString());
  } // end-method

// --------------------------------------------------------------------------

  public void setDescriptionText(String description) {
    setLabelText(this.descriptionLabel, this.descriptionName, description);
  } // end-method

// --------------------------------------------------------------------------

  public void setErrorText(String error) {
    setLabelText(this.errorLabel, this.errorName, error);
  } // end-method

// --------------------------------------------------------------------------

  public void setErrorText(Throwable error) {
    setLabelText(this.errorLabel, this.errorName, error.toString());
  } // end-method

// --------------------------------------------------------------------------

  private void setLabelText(JLabel label, String preface, String text) {
    text = this.addLineBreaks(text, preface);
    label.setText("<HTML><BODY>" + preface + text + "</BODY></HTML>");
    this.refresh();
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
      this.setSize(this.getWidth(), this.getHeight() + 150);
      this.detailsButton.setText(this.hideDetailsName);
    }
    else {
      this.detailsButton.setText(this.showDetailsName);
      int oldWidth = this.getWidth();
      this.pack();
      this.setSize(oldWidth, this.getHeight());
    }
    this.validate();
  } // end-method

// ==========================================================================

} // end-class
