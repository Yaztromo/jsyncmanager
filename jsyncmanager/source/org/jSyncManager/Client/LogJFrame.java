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
// $Id: LogJFrame.java,v 3.0001 2003/10/29 19:39:17 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.Client;

import javax.swing.*;
import java.io.IOException;
import java.io.File;
import java.io.FileWriter;
import java.awt.Dimension;
import java.awt.Color;
import java.awt.event.ActionEvent;
import java.util.ResourceBundle;

import org.jSyncManager.Client.GUIParts.*;
import org.jSyncManager.API.Threads.Synchronizer;

// ==========================================================================

/** The Log Frame.
  * This class contains the frame for the sync log.
  * @author Ian DALLAS 
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2003/10/29 19:39:17 $.
  * @version $Revision: 3.0001 $
  */

public final class LogJFrame extends JFrame {
   //private JEditorPane textArea;
   private JTextArea textArea = null;
   private RegistrationData preferences = null;
   private JScrollPane scrollPane = null;
   private static ResourceBundle rb = ResourceBundle.getBundle("org.jSyncManager.Client.Resources.Text.JSyncManClientResources");

// ==========================================================================

   /** Creates a new Log Frame instance.
     * @param parent the parent JFrame class for this frame.
     * @param preferences the user application preferences object.
     */
   public LogJFrame(JFrame parent, RegistrationData preferences) {
      this.preferences = preferences;
      textArea = new JTextArea();
      textArea.setLineWrap(true);
      textArea.setEditable(false);
      scrollPane = new JScrollPane(textArea);
      scrollPane.setBorder(BorderFactory.createEmptyBorder(5,5,5,5));
      this.setBackground(Color.white);
      scrollPane.setBackground(Color.white);

      this.getContentPane().add(scrollPane);

      setSizeTo95PercentOfParent(parent);
      this.setJMenuBar(this.buildJMenuBar());
      this.setIconImage(parent.getIconImage());
      this.setTitle(rb.getString("sync_log"));
      textArea.setColumns(40);
      textArea.setRows(16);
      pack();
   } // end-constructor

// ==========================================================================

   private void setSizeTo95PercentOfParent(JFrame parent) {
      Dimension parentSize = parent.getSize();
      int width = (int)(parentSize.width *.95);
      int height = (int)(parentSize.height * .95);
      Dimension childSize = new Dimension(width, height);
      this.setSize(childSize );
   } // end-method

// --------------------------------------------------------------------------

   /** Sets the text for this log frame's display.
     * @param text the text to display.
     */
   public void setText(String text) {
      textArea.setText(text);
   } // end-method

// --------------------------------------------------------------------------

   /** Retreives the text contained in this log.
     * @return the text contained in this log.
     */
   public String getText() {
      return textArea.getText();
   } // end-method

// --------------------------------------------------------------------------

   private JMenuBar buildJMenuBar() {
      JMenuBar menuBar = new JMenuBar();

      JMenu file = new JMenu(rb.getString("file_option"));
      JMenu edit = new JMenu(rb.getString("edit_option"));

      AbstractAction exitAction = new AbstractAction() {
         public void actionPerformed(ActionEvent e) {
            dispose();
         }
      };

      AbstractAction copyAction = new AbstractAction() {
         public void actionPerformed(ActionEvent e) {
            textArea.copy();
         }
      };

      AbstractAction saveAction = new AbstractAction() {
         public void actionPerformed(ActionEvent e) {
            save();
         }
      };

      AbstractAction clearAction = new AbstractAction() {
         public void actionPerformed(ActionEvent e) {
            clear();
         }
      };

      exitAction.putValue(AbstractAction.NAME, rb.getString("exit_option"));
      saveAction.putValue(AbstractAction.NAME, rb.getString("save_option"));
      copyAction.putValue(AbstractAction.NAME, rb.getString("copy_option"));
      clearAction.putValue(AbstractAction.NAME, rb.getString("clear_option"));

      menuBar.add(file);
      menuBar.add(edit);

      file.add(saveAction);
      file.add(exitAction);
      edit.add(copyAction);
      edit.add(clearAction);

      menuBar.setBackground(java.awt.Color.black);
      file.setBackground(java.awt.Color.black);
      edit.setBackground(java.awt.Color.black);
      file.setForeground(java.awt.Color.white);
      edit.setForeground(java.awt.Color.white);

      return menuBar;
   } // end-method

// --------------------------------------------------------------------------

   private void save() {
      JFileChooser chooser = new JFileChooser(new File(Synchronizer.getHomeDirectory()));
      chooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
      int returnValue = chooser.showSaveDialog(this);

      if (returnValue == JFileChooser.APPROVE_OPTION) {
         try {
            // Save the log file to disk
            File file = chooser.getSelectedFile();
            FileWriter out = new FileWriter(file);
            out.write(this.getText());
            out.flush();
         } catch (IOException e) {
            // We should use our own detailed error message dialog here.
            JOptionPane.showMessageDialog(this, rb.getString("logfile.saveerror")+" " + e.getMessage(), rb.getString("logfile.saveerror2"), JOptionPane.ERROR_MESSAGE);
         }
      }
   } // end-method

// --------------------------------------------------------------------------

   /** Appends the specified text to the end of this log display.
     * @param s the text to append to the log.
     */
   public void appendText(String s) {
      textArea.append(s+"\n");

      // If necessary, scroll the vertical scroller to the bottom
      if (scrollPane.getVerticalScrollBar().isVisible()) {
         scrollPane.getVerticalScrollBar().setValue(Integer.MAX_VALUE);
      } /* endif */
   } // end-method

// --------------------------------------------------------------------------

   private void clear() {
      // Clear the text area
      textArea.setText("");
   } // end-method

// ==========================================================================

} // end-class

