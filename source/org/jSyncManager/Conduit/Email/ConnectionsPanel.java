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
// $Id: ConnectionsPanel.java,v 1.12 2003/09/13 19:08:28 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.Conduit.Email;
import java.awt.*;
import javax.swing.*;
import javax.mail.*;
import java.io.*;
import java.util.*;

// ==========================================================================

/** ConnectionsPanel.java
  *
  * @author  dingodave
  */
public class ConnectionsPanel extends javax.swing.JPanel {
   private javax.swing.JTextField txtHost;
   private javax.swing.JTextField txtPort;
   private javax.swing.JPanel connSettings;
   private javax.swing.JButton btnRem;
   private javax.swing.JButton btnAdd;
   private javax.swing.JPanel ButtonPanel;
   private javax.swing.JPasswordField txtPwd;
   private javax.swing.JPanel connSettingsPanel;
   private javax.swing.JTextField txtUser;
   private javax.swing.JButton btnMod;
   private javax.swing.JList connList;
   private javax.swing.JLabel lblHost;
   private javax.swing.JLabel lblName;
   private javax.swing.JLabel lblPort;
   private javax.swing.JPanel SettingsPanel;
   private javax.swing.JLabel lblUser;
   private javax.swing.JLabel lblPwd;
   private javax.swing.JTextField txtName;
   private javax.swing.JPanel ConnTypePanel;
   private javax.swing.ButtonGroup bgConnType;
   private javax.swing.JLabel lblFrom;
   private javax.swing.JRadioButton rbSmtp;
   private javax.swing.JRadioButton rbPop3;
   private javax.swing.JLabel lblConnType;
   private javax.swing.JTextField txtFrom;

   Vector conns = null;
    
// ==========================================================================

   /** Creates new form ConnectionsPanel.
     */
   public ConnectionsPanel() {
      initComponents();
      setConnsFromProperties();
   } // end-constructor
    
// --------------------------------------------------------------------------

   /**
    * Create new ConnectionsPanel with Vector of EmailBase types.
    * @param connections Vector of EmailBase types for inclusion into connections list.
    */   
   public ConnectionsPanel(Vector connections) {
      this();
      setConns(connections);
   } // end-constructor
    
// ==========================================================================

   private void initComponents() {
      bgConnType = new javax.swing.ButtonGroup();
      connSettings = new javax.swing.JPanel();
      connSettingsPanel = new javax.swing.JPanel();
      connList = new JList(new DefaultListModel());
      SettingsPanel = new javax.swing.JPanel();
      lblName = new javax.swing.JLabel();
      txtName = new javax.swing.JTextField();
      lblConnType = new javax.swing.JLabel();
      ConnTypePanel = new javax.swing.JPanel();
      rbPop3 = new javax.swing.JRadioButton();
      rbSmtp = new javax.swing.JRadioButton();
      lblHost = new javax.swing.JLabel();
      txtHost = new javax.swing.JTextField();
      lblPort = new javax.swing.JLabel();
      txtPort = new javax.swing.JTextField();
      lblUser = new javax.swing.JLabel();
      txtUser = new javax.swing.JTextField();
      lblPwd = new javax.swing.JLabel();
      txtPwd = new javax.swing.JPasswordField();
      lblFrom = new javax.swing.JLabel();
      txtFrom = new javax.swing.JTextField();
      ButtonPanel = new javax.swing.JPanel();
      btnAdd = new javax.swing.JButton();
      btnMod = new javax.swing.JButton();
      btnRem = new javax.swing.JButton();
        
      setLayout(new java.awt.GridBagLayout());
        
      connSettings.setLayout(new java.awt.GridBagLayout());
        
      connSettingsPanel.setLayout(new java.awt.GridBagLayout());

      connList.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
      connList.setToolTipText("List of Email Connections");
      connList.setSelectionModel(connList.getSelectionModel());
      connList.addListSelectionListener(new javax.swing.event.ListSelectionListener() {
         public void valueChanged(javax.swing.event.ListSelectionEvent evt) {
            ConnectionsPanel.this.connListValueChanged(evt);
         }
      });
        
      java.awt.GridBagConstraints constraints = new java.awt.GridBagConstraints();

      constraints.gridx = 0;
      constraints.gridy = 0;
      constraints.fill = java.awt.GridBagConstraints.BOTH;
      constraints.weightx = 1.0;
      constraints.weighty = 1.0;
      constraints.insets = new java.awt.Insets(0,0,0,0);
      connSettingsPanel.add(connList, constraints);

      SettingsPanel.setLayout(new GridBagLayout());
      lblName.setText("Connection Name");

      constraints.gridx = 0;
      constraints.gridy = 0;
      constraints.weightx = 0.5;
      constraints.weighty = 1.0;
      constraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
      SettingsPanel.add(lblName, constraints);
        
      txtName.setToolTipText("Name to list connection by");
      constraints.gridx = 1;
      constraints.gridy = 0;
      constraints.weightx = 1.0;
      SettingsPanel.add(txtName, constraints);
        
      lblConnType.setText("Connection Type");
      constraints.gridx = 0;
      constraints.gridy = 1;
      constraints.weightx = 0.5;
      SettingsPanel.add(lblConnType, constraints);
        
      ConnTypePanel.setLayout(new java.awt.GridBagLayout());
        
      rbPop3.setText("POP3");
      rbPop3.setToolTipText("Select to set as POP3 connection");
      bgConnType.add(rbPop3);
      rbPop3.addActionListener(new java.awt.event.ActionListener() {
         public void actionPerformed(java.awt.event.ActionEvent evt) {
            ConnectionsPanel.this.rbPop3ActionPerformed(evt);
         }
      });
        
      constraints.gridx = 0;
      constraints.gridy = 0;
      ConnTypePanel.add(rbPop3, constraints);
        
      rbSmtp.setText("SMTP");
      rbSmtp.setToolTipText("Select to set as SMTP connection");
      bgConnType.add(rbSmtp);
      rbSmtp.addActionListener(new java.awt.event.ActionListener() {
         public void actionPerformed(java.awt.event.ActionEvent evt) {
            ConnectionsPanel.this.rbSmtpActionPerformed(evt);
         }
      });
        
      constraints.gridx = 1;
      constraints.gridy = 0;
      ConnTypePanel.add(rbSmtp, constraints);
        
      constraints.gridx = 1;
      constraints.gridy = 1;
      constraints.weighty = 1.0;
      constraints.weightx = 1.0;
      SettingsPanel.add(ConnTypePanel, constraints);
        
      lblHost.setLabelFor(txtHost);
      lblHost.setText("Host Address");
      constraints.gridx = 0;
      constraints.gridy = 2;
      constraints.weighty = 1.0;
      constraints.weightx = 0.5;
      SettingsPanel.add(lblHost, constraints);
        
      txtHost.setToolTipText("Address (site name or IP) of mail server");
      constraints.gridx = 1;
      constraints.gridy = 2;
      constraints.weightx = 1.0;
      SettingsPanel.add(txtHost, constraints);
        
      lblPort.setLabelFor(txtPort);
      lblPort.setText("Port Number");
      constraints.gridx = 0;
      constraints.gridy = 3;
      constraints.weightx = 0.5;
      SettingsPanel.add(lblPort, constraints);
        
      txtPort.setToolTipText("Port number (POP3 default = 110, SMTP default = 25)");
      txtPort.addKeyListener(new java.awt.event.KeyAdapter() {
         public void keyTyped(java.awt.event.KeyEvent evt) {
            ConnectionsPanel.this.txtPortKeyTyped(evt);
         }
      });
        
      constraints.gridx = 1;
      constraints.gridy = 3;
      constraints.weightx = 1.0;
      SettingsPanel.add(txtPort, constraints);
        
      lblUser.setText("User Name");
      constraints.gridx = 0;
      constraints.gridy = 4;
      constraints.weightx = 0.5;
      SettingsPanel.add(lblUser, constraints);
        
      txtUser.setToolTipText("User ID of Email Server login");
      constraints.gridx = 1;
      constraints.gridy = 4;
      constraints.weightx = 1.0;
      SettingsPanel.add(txtUser, constraints);
        
      lblPwd.setText("User Password");
      constraints.gridx = 0;
      constraints.gridy = 5;
      constraints.weightx = 0.5;
      SettingsPanel.add(lblPwd, constraints);
        
      txtPwd.setToolTipText("Password of Email Server login");
      constraints.gridx = 1;
      constraints.gridy = 5;
      constraints.weightx = 1.0;
      SettingsPanel.add(txtPwd, constraints);
        
      lblFrom.setText("Email Address");
      constraints.gridx = 0;
      constraints.gridy = 6;
      constraints.weightx = 0.5;
      SettingsPanel.add(lblFrom, constraints);
        
      txtFrom.setToolTipText("Email address to show as \"From\" in sent message");
      constraints.gridx = 1;
      constraints.gridy = 6;
      constraints.weightx = 1.0;
      SettingsPanel.add(txtFrom, constraints);
        
      btnAdd.setText("Add");
      btnAdd.setPreferredSize(new java.awt.Dimension(83, 34));
      btnAdd.addActionListener(new java.awt.event.ActionListener() {
         public void actionPerformed(java.awt.event.ActionEvent evt) {
            ConnectionsPanel.this.btnAddActionPerformed(evt);
         }
      });
        
      ButtonPanel.add(btnAdd);
        
      btnMod.setText("Modify");
      btnMod.setPreferredSize(new java.awt.Dimension(83, 34));
      btnMod.addActionListener(new java.awt.event.ActionListener() {
         public void actionPerformed(java.awt.event.ActionEvent evt) {
            ConnectionsPanel.this.btnModActionPerformed(evt);
         }
      });
        
      ButtonPanel.add(btnMod);
        
      btnRem.setText("Remove");
      btnRem.setPreferredSize(new java.awt.Dimension(83, 34));
      btnRem.addActionListener(new java.awt.event.ActionListener() {
         public void actionPerformed(java.awt.event.ActionEvent evt) {
            ConnectionsPanel.this.btnRemActionPerformed(evt);
         }
      });
        
      constraints.gridx = 1;
      constraints.gridy = 1;
      constraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
      ButtonPanel.add(btnRem);
        
      constraints.gridx = 0;
      constraints.gridy = 7;
      constraints.gridwidth = 2;
      constraints.fill = java.awt.GridBagConstraints.BOTH;
      constraints.weightx = 0.5;
      constraints.weighty = 0.5;
      SettingsPanel.add(ButtonPanel, constraints);
        
      constraints.gridx = 1;
      constraints.gridy = 0;
      constraints.fill = java.awt.GridBagConstraints.BOTH;
      constraints.weightx = 1.0;
      constraints.weighty = 1.0;
      connSettingsPanel.add(SettingsPanel, constraints);
        
      constraints.gridx = 1;
      constraints.gridy = 0;
      constraints.gridheight = 5;
      constraints.fill = java.awt.GridBagConstraints.BOTH;
      constraints.weightx = 1.0;
      constraints.weighty = 1.0;
      connSettings.add(connSettingsPanel, constraints);
        
      constraints.gridx = 0;
      constraints.gridy = 0;
      constraints.fill = java.awt.GridBagConstraints.BOTH;
      constraints.weightx = 1.0;
      constraints.weighty = 1.0;
      constraints.insets = new java.awt.Insets(5, 5, 5, 5);
      add(connSettings, constraints);
   } // end-method
    
// --------------------------------------------------------------------------

   private void rbSmtpActionPerformed(java.awt.event.ActionEvent evt) {
      getTxtPort().setText("25");
   } // end-method
    
// --------------------------------------------------------------------------

   private void rbPop3ActionPerformed(java.awt.event.ActionEvent evt) {
      getTxtPort().setText("110");
   } // end-method
    
// --------------------------------------------------------------------------

   private void btnModActionPerformed(java.awt.event.ActionEvent evt) {
      int tmp = getConnList().getSelectedIndex();
      if (getConnList().getComponentCount() > 0 && tmp >= 0) {
         try {
            if (isPop3()) {
               PopMail popmail = new PopMail(new Email_Base(getTxtName().getText(), getTxtHost().getText(), getTxtPort().getText(), getTxtUser().getText(), new String(getTxtPwd().getPassword()), getTxtFrom().getText()));
               ((DefaultListModel)getConnList().getModel()).setElementAt(popmail.getName(), tmp);
               getConns().setElementAt(popmail, tmp);
            } else {
               SmtpMail smtpmail = new SmtpMail(new Email_Base(getTxtName().getText(), getTxtHost().getText(), getTxtPort().getText(), getTxtUser().getText(), new String(getTxtPwd().getPassword()), getTxtFrom().getText()));
               ((DefaultListModel)getConnList().getModel()).setElementAt(smtpmail.getName(), tmp);
               getConns().setElementAt(smtpmail, tmp);
            }
         } catch (javax.mail.NoSuchProviderException exc) {
            String message = new String("The activation.jar file is missing, or not in the CLASSPATH environment variable.\nPlease check to make sure the activation.jar is in $JRE_HOME/lib\n" + exc.getMessage());
            JOptionPane.showMessageDialog(null, message, "Missing ACTIVATION.JAR file", JOptionPane.ERROR_MESSAGE);
         } catch (javax.mail.MessagingException exc) {
            JOptionPane.showMessageDialog(null, exc.getMessage(), "Messaging Error", JOptionPane.ERROR_MESSAGE);
         }
         String outputfile = null;
         try {
            outputfile = writeEmailProperties();
         } catch (FileNotFoundException exc) {
            System.err.println("Unable to open file: " + outputfile + "\n" + exc.toString());
         } catch (IOException exc) {
            System.err.println("Unable to write to file: " + outputfile + "\n" + exc.toString());
         }
      }
      getConnList().setSelectedIndex(tmp);
   } // end-method
    
// --------------------------------------------------------------------------

   private void txtPortKeyTyped(java.awt.event.KeyEvent evt) {
      if (!evt.isActionKey() && !Character.isDigit(evt.getKeyChar()) && evt.getKeyChar() != evt.VK_BACK_SPACE) {
         evt.consume();
      }
   } // end-method
    
// --------------------------------------------------------------------------

   private void btnAddActionPerformed(java.awt.event.ActionEvent evt) {
      boolean found = false;
      try {
         if (isPop3()) {
            PopMail popmail = new PopMail(new Email_Base(getTxtName().getText(), getTxtHost().getText(), getTxtPort().getText(), getTxtUser().getText(), new String(getTxtPwd().getPassword()), getTxtFrom().getText()));
            for (int i = 0; i < getConns().size(); i++) {
               if (getConns().elementAt(i) instanceof PopMail && ((PopMail)getConns().elementAt(i)).getName().equals(popmail.getName())) {
                  found = true;
               }
            }
            if (!found) {
               getConns().addElement(popmail);
               ((javax.swing.DefaultListModel)getConnList().getModel()).addElement(popmail.getName());
            }
         } else {
            SmtpMail smtpmail = new SmtpMail(new Email_Base(getTxtName().getText(), getTxtHost().getText(), getTxtPort().getText(), getTxtUser().getText(), new String(getTxtPwd().getPassword()), getTxtFrom().getText()));
            for (int i = 0; i < getConns().size(); i++) {
               if (getConns().elementAt(i) instanceof SmtpMail && ((SmtpMail)getConns().elementAt(i)).getName().equals(smtpmail.getName())) {
                  found = true;
               }
            }
            if (!found) {
               getConns().addElement(smtpmail);
               ((javax.swing.DefaultListModel)getConnList().getModel()).addElement(smtpmail.getName());
            }
         }
      } catch (javax.mail.NoSuchProviderException exc) {
         String message = new String("The activation.jar file is missing, or not in the CLASSPATH environment variable.\nPlease check to make sure the activation.jar is in $JRE_HOME/lib");
         JOptionPane.showMessageDialog(null, message, "Missing ACTIVATION.JAR file", JOptionPane.ERROR_MESSAGE);
      } catch (javax.mail.MessagingException exc) {
         JOptionPane.showMessageDialog(null, exc.getMessage(), "Messaging Error", JOptionPane.ERROR_MESSAGE);
      }
      String outputfile = null;
      try {
         outputfile = writeEmailProperties();
      } catch (FileNotFoundException exc) {
         System.err.println("Unable to open file: " + outputfile + "\n" + exc.toString());
      } catch (IOException exc) {
         System.err.println("Unable to write to file: " + outputfile + "\n" + exc.toString());
      }
   } // end-method
    
// --------------------------------------------------------------------------

   private void btnRemActionPerformed(java.awt.event.ActionEvent evt) {
      int tmp = getConnList().getSelectedIndex();
      if (tmp >= 0) {
         ((javax.swing.DefaultListModel)getConnList().getModel()).remove(tmp);
         getConns().removeElementAt(tmp);
      }
      if (getConnList().getComponentCount() > 0) {
         Email_Base tmpbase = (Email_Base)getConns().elementAt(0);
         getTxtName().setText(tmpbase.getName());
         getTxtHost().setText(tmpbase.getHost());
         getTxtPort().setText(Integer.toString(tmpbase.getPort()));
         getTxtUser().setText(tmpbase.getUserid());
         getTxtPwd().setText(tmpbase.getPwd());
         getTxtFrom().setText(tmpbase.getFrom());
      } else {
         getTxtName().setText("");
         getRbPop3().setSelected(true);
         getTxtHost().setText("");
         getTxtPort().setText("110");
         getTxtUser().setText("");
         getTxtPwd().setText("");
         getTxtFrom().setText("");
      }
      getConnList().setSelectedIndex(0);
      String outputfile = null;
      try {
         outputfile = writeEmailProperties();
      } catch (FileNotFoundException exc) {
         System.err.println("Unable to open file: " + outputfile + "\n" + exc.toString());
      } catch (IOException exc) {
         System.err.println("Unable to write to file: " + outputfile + "\n" + exc.toString());
      }
   } // end-method
    
// --------------------------------------------------------------------------

   private void connListValueChanged(javax.swing.event.ListSelectionEvent evt) {
      int tmp = getConnList().getSelectedIndex();
      if (tmp >= 0) {
         Email_Base tmpbase = (Email_Base)getConns().elementAt(tmp);
         if (tmpbase instanceof PopMail) {
            getRbPop3().setSelected(true);
         } else if (tmpbase instanceof SmtpMail) {
            getRbSmtp().setSelected(true);
         } else {
            getRbPop3().setSelected(true);
         }
         getTxtName().setText(tmpbase.getName());
         getTxtHost().setText(tmpbase.getHost());
         getTxtPort().setText(Integer.toString(tmpbase.getPort()));
         getTxtUser().setText(tmpbase.getUserid());
         getTxtPwd().setText(tmpbase.getPwd());
         getTxtFrom().setText(tmpbase.getFrom());
      } else {
         getTxtName().setText("");
         getRbPop3().setSelected(true);
         getTxtHost().setText("");
         getTxtPort().setText("110");
         getTxtUser().setText("");
         getTxtPwd().setText("");
         getTxtFrom().setText("");
      }
   } // end-method
    
// --------------------------------------------------------------------------

   /** Getter for property bgConnType.
     * @return Value of property bgConnType.
     */
   public javax.swing.ButtonGroup getBgConnType() {
      return bgConnType;
   } // end-method
    
// --------------------------------------------------------------------------

   /** Setter for property bgConnType.
     * @param bgConnType New value of property bgConnType.
     */
   public void setBgConnType(javax.swing.ButtonGroup bgConnType) {
      this.bgConnType = bgConnType;
   } // end-method
    
// --------------------------------------------------------------------------

   /** Getter for property btnAdd.
     * @return Value of property btnAdd.
     */
   public javax.swing.JButton getBtnAdd() {
      return btnAdd;
   } // end-method
    
// --------------------------------------------------------------------------

   /** Setter for property btnAdd.
     * @param btnAdd New value of property btnAdd.
     */
   public void setBtnAdd(javax.swing.JButton btnAdd) {
      this.btnAdd = btnAdd;
   } // end-method
    
// --------------------------------------------------------------------------

   /** Getter for property ButtonPanel.
     * @return Value of property ButtonPanel.
     */
   public javax.swing.JPanel getButtonPanel() {
      return ButtonPanel;
   } // end-method
    
// --------------------------------------------------------------------------

   /** Setter for property ButtonPanel.
     * @param ButtonPanel New value of property ButtonPanel.
     */
   public void setButtonPanel(javax.swing.JPanel ButtonPanel) {
      this.ButtonPanel = ButtonPanel;
   } // end-method
    
// --------------------------------------------------------------------------

   /** Getter for property connList.
     * @return Value of property connList.
     */
   public javax.swing.JList getConnList() {
      return connList;
   } // end-method
    
// --------------------------------------------------------------------------

   /** Setter for property connList.
     * @param connList New value of property connList.
     */
   public void setConnList(javax.swing.JList connList) {
      this.connList = connList;
   } // end-method
    
// --------------------------------------------------------------------------

   /** Getter for property ConnTypePanel.
     * @return Value of property ConnTypePanel.
     */
   public javax.swing.JPanel getConnTypePanel() {
      return ConnTypePanel;
   } // end-method
    
// --------------------------------------------------------------------------

   /** Setter for property ConnTypePanel.
     * @param ConnTypePanel New value of property ConnTypePanel.
     */
   public void setConnTypePanel(javax.swing.JPanel ConnTypePanel) {
      this.ConnTypePanel = ConnTypePanel;
   } // end-method
    
// --------------------------------------------------------------------------

   /** Getter for property lblConnType.
     * @return Value of property lblConnType.
     */
   public javax.swing.JLabel getLblConnType() {
      return lblConnType;
   } // end-method
    
// --------------------------------------------------------------------------

   /** Setter for property lblConnType.
     * @param lblConnType New value of property lblConnType.
     */
   public void setLblConnType(javax.swing.JLabel lblConnType) {
      this.lblConnType = lblConnType;
   } // end-method
    
// --------------------------------------------------------------------------

   /** Getter for property lblHost.
     * @return Value of property lblHost.
     */
   public javax.swing.JLabel getLblHost() {
      return lblHost;
   } // end-method
    
// --------------------------------------------------------------------------

   /** Setter for property lblHost.
     * @param lblHost New value of property lblHost.
     */
   public void setLblHost(javax.swing.JLabel lblHost) {
      this.lblHost = lblHost;
   } // end-method
    
// --------------------------------------------------------------------------

   /** Getter for property lblName.
     * @return Value of property lblName.
     */
   public javax.swing.JLabel getLblName() {
      return lblName;
   } // end-method
    
// --------------------------------------------------------------------------

   /** Setter for property lblName.
     * @param lblName New value of property lblName.
     */
   public void setLblName(javax.swing.JLabel lblName) {
      this.lblName = lblName;
   } // end-method
    
// --------------------------------------------------------------------------

   /** Getter for property lblPort.
     * @return Value of property lblPort.
     */
   public javax.swing.JLabel getLblPort() {
      return lblPort;
   } // end-method
    
// --------------------------------------------------------------------------

   /** Setter for property lblPort.
     * @param lblPort New value of property lblPort.
     */
   public void setLblPort(javax.swing.JLabel lblPort) {
      this.lblPort = lblPort;
   } // end-method
    
// --------------------------------------------------------------------------

   /** Getter for property lblPwd.
     * @return Value of property lblPwd.
     */
   public javax.swing.JLabel getLblPwd() {
      return lblPwd;
   } // end-method
    
// --------------------------------------------------------------------------

   /** Setter for property lblPwd.
     * @param lblPwd New value of property lblPwd.
     */
   public void setLblPwd(javax.swing.JLabel lblPwd) {
      this.lblPwd = lblPwd;
   } // end-method
    
// --------------------------------------------------------------------------

   /** Getter for property lblUser.
     * @return Value of property lblUser.
     */
   public javax.swing.JLabel getLblUser() {
      return lblUser;
   } // end-method
    
// --------------------------------------------------------------------------

   /** Setter for property lblUser.
     * @param lblUser New value of property lblUser.
     */
   public void setLblUser(javax.swing.JLabel lblUser) {
      this.lblUser = lblUser;
   } // end-method
    
// --------------------------------------------------------------------------

   /** Getter for property rbPop3.
     * @return Value of property rbPop3.
     */
   public javax.swing.JRadioButton getRbPop3() {
      return rbPop3;
   } // end-method
    
// --------------------------------------------------------------------------

   /** Setter for property rbPop3.
     * @param rbPop3 New value of property rbPop3.
     */
   public void setRbPop3(javax.swing.JRadioButton rbPop3) {
      this.rbPop3 = rbPop3;
   } // end-method
    
// --------------------------------------------------------------------------

   /** Getter for property rbSmtp.
     * @return Value of property rbSmtp.
     */
   public javax.swing.JRadioButton getRbSmtp() {
      return rbSmtp;
   } // end-method
    
// --------------------------------------------------------------------------

   /** Setter for property rbSmtp.
     * @param rbSmtp New value of property rbSmtp.
     */
   public void setRbSmtp(javax.swing.JRadioButton rbSmtp) {
      this.rbSmtp = rbSmtp;
   } // end-method
    
// --------------------------------------------------------------------------

   /** Getter for property SettingsPanel.
     * @return Value of property SettingsPanel.
     */
   public javax.swing.JPanel getSettingsPanel() {
      return SettingsPanel;
   } // end-method
    
// --------------------------------------------------------------------------

   /** Setter for property SettingsPanel.
     * @param SettingsPanel New value of property SettingsPanel.
     */
   public void setSettingsPanel(javax.swing.JPanel SettingsPanel) {
      this.SettingsPanel = SettingsPanel;
   } // end-method
    
// --------------------------------------------------------------------------

   /** Getter for property txtHost.
     * @return Value of property txtHost.
     */
   public javax.swing.JTextField getTxtHost() {
      return txtHost;
   } // end-method
    
// --------------------------------------------------------------------------

   /** Setter for property txtHost.
     * @param txtHost New value of property txtHost.
     */
   public void setTxtHost(javax.swing.JTextField txtHost) {
      this.txtHost = txtHost;
   } // end-method
    
// --------------------------------------------------------------------------

   /** Getter for property txtName.
     * @return Value of property txtName.
     */
   public javax.swing.JTextField getTxtName() {
      return txtName;
   } // end-method
    
// --------------------------------------------------------------------------

   /** Setter for property txtName.
     * @param txtName New value of property txtName.
     */
   public void setTxtName(javax.swing.JTextField txtName) {
      this.txtName = txtName;
   } // end-method
    
// --------------------------------------------------------------------------

   /** Getter for property txtPort.
     * @return Value of property txtPort.
     */
   public javax.swing.JTextField getTxtPort() {
      return txtPort;
   } // end-method
    
// --------------------------------------------------------------------------

   /** Setter for property txtPort.
     * @param txtPort New value of property txtPort.
     */
   public void setTxtPort(javax.swing.JTextField txtPort) {
      this.txtPort = txtPort;
   } // end-method
    
// --------------------------------------------------------------------------

   /** Getter for property txtPwd.
     * @return Value of property txtPwd.
     */
   public javax.swing.JPasswordField getTxtPwd() {
      return txtPwd;
   } // end-method
    
// --------------------------------------------------------------------------

   /** Setter for property txtPwd.
     * @param txtPwd New value of property txtPwd.
     */
   public void setTxtPwd(javax.swing.JPasswordField txtPwd) {
      this.txtPwd = txtPwd;
   } // end-method
    
// --------------------------------------------------------------------------

   /** Getter for property txtUser.
     * @return Value of property txtUser.
     */
   public javax.swing.JTextField getTxtUser() {
      return txtUser;
   } // end-method
    
// --------------------------------------------------------------------------

   /** Setter for property txtUser.
     * @param txtUser New value of property txtUser.
     */
   public void setTxtUser(javax.swing.JTextField txtUser) {
      this.txtUser = txtUser;
   } // end-method
    
// --------------------------------------------------------------------------

   /** Getter for property btnMod.
     * @return Value of property btnMod.
     */
   public javax.swing.JButton getBtnMod() {
      return btnMod;
   } // end-method
    
// --------------------------------------------------------------------------

   /** Setter for property btnMod.
     * @param btnMod New value of property btnMod.
     */
   public void setBtnMod(javax.swing.JButton btnMod) {
      this.btnMod = btnMod;
   } // end-method
    
// --------------------------------------------------------------------------

   /** Getter for property btnRem.
     * @return Value of property btnRem.
     */
   public javax.swing.JButton getBtnRem() {
      return btnRem;
   } // end-method
    
// --------------------------------------------------------------------------

   /** Setter for property btnRem.
     * @param btnRem New value of property btnRem.
     */
   public void setBtnRem(javax.swing.JButton btnRem) {
      this.btnRem = btnRem;
   } // end-method
    
// --------------------------------------------------------------------------

   /** Getter for property conns.
     * @return Value of property conns.
     */
   public java.util.Vector getConns() {
      if (conns == null) {
         conns = new Vector(1,1);
         setConnsFromProperties();
      }
      return conns;
   } // end-method
    
// --------------------------------------------------------------------------

   /** Setter for property conns.
     */
   public void setConnsFromProperties() {
      java.util.Properties props = new java.util.Properties();
      Vector tmpvec = new Vector(1,1);
      String filename = org.jSyncManager.API.Threads.Synchronizer.getHomeDirectory() + System.getProperty("file.separator") +
      ResourceBundle.getBundle(getResourceBundleName()).getString("properties.file");
        
      try {
         props.load(new java.io.FileInputStream(filename));
      } catch (FileNotFoundException exc) {
         //System.err.println("ConnectionsPanel: No Connection Properties file found:\n\t" + filename + "\n" + exc.getMessage());
      } catch (IOException exc) {
         System.err.println("ConnectionsPanel: File not written:\n\t" + filename + "\n" + exc.getMessage());
      }
        
      int count = 0;
      try {
         count = Integer.parseInt(props.getProperty("connection.count"));
      } catch (NumberFormatException exc) {
         count = 0;
      }
      for (int i = 0; i < count; i++) {
         String type = props.getProperty("conntype." + i);
         if (type.equals("pop3")) {
            PopMail pop = null;
            try {
               pop = new PopMail(
               new Email_Base(props.getProperty("name." + i),
               props.getProperty("host." + i),
               props.getProperty("port." + i),
               props.getProperty("userid." + i),
               props.getProperty("pwd." + i),
               props.getProperty("from." + i)));
            } catch (NoSuchProviderException exc) {
               System.err.println("No Such Provider. Please ensure your ACTIVATION.JAR file is installed properly:\n" + exc.getMessage());
               continue;
            } catch (MessagingException exc) {
               System.err.println("Messaging Error: \n" + exc.getMessage());
               continue;
            }
            tmpvec.add(pop);
         } else if (type.equals("smtp")) {
            SmtpMail smtp = null;
            try {
               smtp = new SmtpMail(
               new Email_Base(props.getProperty("name." + i),
               props.getProperty("host." + i),
               props.getProperty("port." + i),
               props.getProperty("userid." + i),
               props.getProperty("pwd." + i),
               props.getProperty("from." + i)));
            } catch (NoSuchProviderException exc) {
               System.err.println("No Such Provider. Please ensure your ACTIVATION.JAR file is installed properly: \n" + exc.getMessage());
               continue;
            } catch (MessagingException exc) {
               System.err.println("Messaging error: \n" + exc.getMessage());
               continue;
            }
            tmpvec.add(smtp);
         } else {
            System.err.println("Invalid connection type in properties file");
         }
      }
        
      setConns(tmpvec);
   } // end-method
    
// --------------------------------------------------------------------------

   /** Setter for property conns.
     * @param newconns New value of property conns.
     */
   public void setConns(java.util.Vector newconns) {
      if (this.conns != null) {
         this.conns.removeAllElements();
         this.conns = newconns;
         for (int i = 0; i < this.conns.size(); i++) {
            if (((Email_Base)this.conns.elementAt(i)) instanceof PopMail) {
               ((DefaultListModel)getConnList().getModel()).addElement((PopMail)this.conns.elementAt(i));
            } else if (((Email_Base)conns.elementAt(i)) instanceof SmtpMail) {
               ((DefaultListModel)getConnList().getModel()).addElement((SmtpMail)this.conns.elementAt(i));
            }
         }
      } else {
         getConns();
      }
   } // end-method
    
// --------------------------------------------------------------------------

   /**
    * Checks whether this is a Pop3Mail object.
    * @return 1 if this is a Pop3Mail object, 0 if not.
    */   
   public boolean isPop3() {
      boolean ret = false;
      if (getRbPop3().isSelected()) {
         ret = true;
      }
        
      return ret;
   } // end-method
    
// --------------------------------------------------------------------------

   /**
    * Getter for property conns, with SMTP set.
    * @return SmtpMail connection, or null if none exists.
    */
   public SmtpMail getSMTPConn() {
      SmtpMail smtp = null;
      int size = ((javax.swing.DefaultListModel)getConnList().getModel()).size();
        
      for (int i = 0; i < size; i++) {
         Email_Base base = (Email_Base)((javax.swing.DefaultListModel)getConnList().getModel()).getElementAt(i);
         if (base instanceof SmtpMail) {
            smtp = (SmtpMail)base;
         }
      }
      return smtp;
   } // end-method
    
// --------------------------------------------------------------------------

   /**
    * Writer for property email_connections properties.
    * @return the name of the file we saved to.
    * @throws FileNotFoundException if the properties file cannot be found or written.
    * @throws IOException in case of I/O exception in the stream output.
    */
   public String writeEmailProperties() throws FileNotFoundException, IOException {
      int count = getConns().size();
      String filename = org.jSyncManager.API.Threads.Synchronizer.getHomeDirectory() + System.getProperty("file.separator") + ResourceBundle.getBundle(getResourceBundleName()).getString("properties.file");
      File newfile = new File(filename);
      if (newfile.exists()) {
         newfile.renameTo(new File(filename + ".bak"));
      }
      Properties props = new Properties();
        
      props.setProperty("connection.count", Integer.toString(count));
      for (int i = 0; i < count; i++) {
         Email_Base base = (Email_Base)getConns().elementAt(i);
         if (base instanceof PopMail) {
            props.setProperty("conntype." + i, "pop3");
         } else {
            props.setProperty("conntype." + i, "smtp");
         }
         props.setProperty("name." + i, base.getName());
         props.setProperty("host." + i, base.getHost());
         props.setProperty("port." + i, Integer.toString(base.getPort()));
         props.setProperty("userid." + i, base.getUserid());
         props.setProperty("pwd." + i, base.getPwd());
         props.setProperty("from." + i, base.getFrom());
      }
      props.store(new FileOutputStream(filename), null);
        
      return filename;
   } // end-method
    
// --------------------------------------------------------------------------

   /** Retrieves the name of the class to use as the Conduits Resource Bundle.
     * This method should return a String containing the fully-qualified classname
     * of the class to use for this jConduits textual resources.
     * You may return null from this method, however if you do so you're expected to
     * override the getConduitName and getConduitDescription methods to return suitable data.
     * We suggest using Resource Bundles to ensure that your jConduits can be translated to other
     * languages.
     * @return the fully-qualified classname of the class to use as this jConduits resource bundle.
     */
   protected String getResourceBundleName() {
      return "org.jSyncManager.Conduit.Resources.Text.EmailConduitResources";
   } // end-method
    
// --------------------------------------------------------------------------

   /**
    * main test function.
    * @param args No arguments necessary.
    */   
   public static void main(String args[]) {
      javax.swing.JFrame frame = new javax.swing.JFrame("Test");
      frame.getContentPane().add(new ConnectionsPanel());
      frame.setSize(400,400);
      frame.setVisible(true);
      frame.setDefaultCloseOperation(frame.DISPOSE_ON_CLOSE);
   } // end-method
    
// --------------------------------------------------------------------------

   /** Getter for property lblFrom.
     * @return Value of property lblFrom.
     */
   public javax.swing.JLabel getLblFrom() {
      return lblFrom;
   } // end-method
    
// --------------------------------------------------------------------------

   /** Setter for property lblFrom.
     * @param lblFrom New value of property lblFrom.
     */
   public void setLblFrom(javax.swing.JLabel lblFrom) {
      this.lblFrom = lblFrom;
   } // end-method
    
// --------------------------------------------------------------------------

   /** Getter for property txtFrom.
     * @return Value of property txtFrom.
     */
   public javax.swing.JTextField getTxtFrom() {
      return txtFrom;
   } // end-method
    
// --------------------------------------------------------------------------

   /** Setter for property txtFrom.
     * @param txtFrom New value of property txtFrom.
     */
   public void setTxtFrom(javax.swing.JTextField txtFrom) {
      this.txtFrom = txtFrom;
   } // end-method

// ==========================================================================

} // end-class

