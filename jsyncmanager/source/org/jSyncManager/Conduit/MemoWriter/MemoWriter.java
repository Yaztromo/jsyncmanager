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
// $Id: MemoWriter.java,v 3.6 2004/10/12 14:46:13 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.Conduit.MemoWriter;

import org.jSyncManager.API.Conduit.*;
import org.jSyncManager.API.Protocol.NotConnectedException;
import org.jSyncManager.API.Protocol.Util.*;
import org.jSyncManager.API.Protocol.Util.StdApps.MemoRecord;
import org.jSyncManager.API.Protocol.Util.StdApps.MemoAppBlock;

import java.util.*;
import javax.swing.*;
import java.io.*;
import java.awt.*;
import java.awt.event.*;
import java.net.URL;

// ==========================================================================

/** 
  * 
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $.
  * @version $Revision: 3.6 $
  */

public final class MemoWriter extends AbstractConduit implements ActionListener {
   private Vector memoList=null;
   private transient JButton addFromDisk=null;
   private transient JButton addFromURL=null;
   private transient JButton removeMemo=null;
   private transient JList dblist=null;
   private transient DefaultListModel dlm=null;
   private transient JDialog loadFromURLDlg=null;
   private transient JButton urlOkButton=null;
   private transient JButton urlCancelButton=null;
   private transient JTextField urlEntryField=null;

// ..........................................................................
   
   private class TextFileFilter extends javax.swing.filechooser.FileFilter {
      public boolean accept(File file) {
         // Accept only PRC and PDB files
         if (file.getName().toUpperCase().endsWith("TXT") ||
             file.isDirectory()) {
            return true;
         } else {
            return false;
         } /* endif */
      } // end-method
        
      public String getDescription() {
         return getChooserDescription();
      } // end-method
   } // end-class

// ..........................................................................

   private class MemoFileRecord implements Serializable {
      String fileName;
      MemoRecord memo;
   
      MemoFileRecord(String f, MemoRecord rec) {
         fileName = f;
         memo = rec;
      } // end-constructor
   } // end-class

// ..........................................................................
    
   private transient TextFileFilter dbFileFilter=null;

// ==========================================================================

   /** The constructor used to initialize a new MemoWriter jConduit.
     */
   public MemoWriter() {
      memoList = new Vector();
   } // end-constructor

// ==========================================================================

   /** Retrieves the name of the class to use as the Conduits Resource Bundle.
     * @return the fully-qualified classname of the class to use as this jConduits resource bundle.
     */
   protected String getResourceBundleName() {
      return "org.jSyncManager.Conduit.Resources.Text.MemoWriterConduitResources";
   } // end-method

// --------------------------------------------------------------------------

   /** This method is called when this jConduit is given the opportunity to synchronize.
     * @param ch the handle to the active ConduitHandler to use for synchronization.
     * @param user the user information object for the handhelds owner.
     * @exception NotConnectedException thrown if the connection to the Palm is lost during sync.
     */
   public void startSync(ConduitHandler ch, DLPUserInfo user) throws NotConnectedException {
      // Open the Memo database
      byte dbid = 0;
      try {
         dbid = ch.openDatabase(MemoAppBlock.getDatabaseName(), (byte)(DLPDatabase.READ_MODE | DLPDatabase.WRITE_MODE));
      } catch (ConduitHandlerException e) {
         // Can't open the database!
         ch.postToLog(getConduitResourceBundle().getString("memowriter.writingmemo"));
         ch.postToLog(e.toString());
         return;
      } // end-catch
      
      // Write in all of the records.
      for(int i=0;i<memoList.size();i++) {
         try {
            MemoFileRecord rec = (MemoFileRecord)memoList.elementAt(i);
            ch.postToLog(getConduitResourceBundle().getString("memowriter.writingmemo")+" "+rec.fileName);
            int id = ch.writeRecord(dbid, (byte)0, rec.memo);
         } catch (ConduitHandlerException e) {
            // Can't write the record!
            ch.postToLog(getConduitResourceBundle().getString("memowriter.memoopenerror")+((MemoFileRecord)(memoList.elementAt(i))).fileName);
            ch.postToLog(e.toString());
            continue;
         } // end-catch
      } // end-for

      try {
         ch.closeDatabase(dbid);
      } catch (ConduitHandlerException e) {
         // Can't write the record!
         ch.postToLog(getConduitResourceBundle().getString("memowriter.memodbcloseerror"));
         ch.postToLog(e.toString());
         return;
      } // end-catch
      clearTextList();
         
   } // end-method

// --------------------------------------------------------------------------

   /** Constructs a configuration panel for this jConduit.
     * @return a JPanel containing whatever configuration widgets this jConduit requires.
     */
   protected JPanel constructConfigPanel() {
      // Init our components
      JPanel ret=null;
      JLabel topLabel=null;
      JScrollPane scrollPane=null;
      JPanel buttonPanel=null;
        
      ret=new JPanel();
      topLabel=new JLabel(getConduitResourceBundle().getString("memowriter.toplabel"));
      dlm=new DefaultListModel();
      dblist=new JList(dlm);
      scrollPane = new JScrollPane(dblist);
      buttonPanel=new JPanel();
      addFromDisk=new JButton(getConduitResourceBundle().getString("memowriter.addfromdisk"));
      addFromURL=new JButton(getConduitResourceBundle().getString("memowriter.addfromURL"));
      removeMemo=new JButton(getConduitResourceBundle().getString("memowriter.removedb"));
        
      // Init our layouts
      //   ret.setLayout(new BorderLayout());
      ret.setLayout(new GridBagLayout());
      GridBagConstraints constraints = new GridBagConstraints();
      buttonPanel.setLayout(new FlowLayout());
        
      // Init the button listeners
      addFromDisk.addActionListener(this);
      addFromURL.addActionListener(this);
      removeMemo.addActionListener(this);
        
      // Put the components into their panels
      buttonPanel.add(addFromDisk);
      buttonPanel.add(addFromURL);
      buttonPanel.add(removeMemo);
        
      constraints.gridx = 0;
      constraints.gridy = 0;
      constraints.insets = new Insets(5, 0, 0, 5);
      constraints.weightx = 0.0;
      constraints.weighty = 0.0;
      constraints.fill = GridBagConstraints.HORIZONTAL;
      ret.add(topLabel, constraints);
      constraints.gridx = 0;
      constraints.gridy = 1;
      constraints.insets = new Insets(5, 0, 0, 5);
      constraints.weighty = 1.0;
      constraints.weighty = 1.0;
      constraints.fill = GridBagConstraints.BOTH;
      ret.add(scrollPane, constraints);
      constraints.gridx = 0;
      constraints.gridy = 2;
      constraints.insets = new Insets(5, 0, 5, 5);
      constraints.weightx = 0.1;
      constraints.weighty = 0.1;
      constraints.fill = GridBagConstraints.HORIZONTAL;
      ret.add(buttonPanel, constraints);
        
      // Done!
      return ret;
   } // end-method
    
// --------------------------------------------------------------------------
    
   /** Implementation of ActionListener.actionPerformed(ActionEvent).
     * Whenever one of the config buttons is pressed, this method will be called.
     * @param e the incoming action event.
     */
   public void actionPerformed(ActionEvent e) {
      Object source=e.getSource();
        
      if (source==addFromDisk) {
         // Bring up a file dialog, and get the selected file
         JFileChooser chooser=new JFileChooser();
         if (dbFileFilter==null) dbFileFilter=new TextFileFilter();
         chooser.setFileFilter(dbFileFilter);
         chooser.setMultiSelectionEnabled(true);
         int ret_val=chooser.showOpenDialog(getConfigurationPanel());
            
         if (ret_val==JFileChooser.APPROVE_OPTION) {
            // Get the file object selected, and attempt to load it.
            File[] selected=chooser.getSelectedFiles();
            for (int i=0;i<selected.length;i++) addTextFromFile(selected[i]);
         } /* endif */
         return;
      } /* endif */
        
      if (source==addFromURL) {
         // Bring up the add from URL input dialog.
         getLoadFromURLDialog().setVisible(true);
         return;
      } /* endif */
        
      if (source==removeMemo) {
         // Remove the selected database.
         int index=dblist.getSelectedIndex();
         if (index==-1) return;
         String dbname=(String)dlm.getElementAt(index);
         dlm.remove(index);
         removeText(dbname);
         return;
      } /* endif */
        
      if (source==urlOkButton) {
         // User hit "Ok" on the URL selection dialog.
         try {
            addTextFromURL(new URL(urlEntryField.getText()));
         } /* endtry */
         catch (Throwable t) {
            // Eventually we should display an error dialog.  But for now, do nothing.
            // We get here if the entry field has no text, if the URL is invalid, or if any errors occur.
         } finally {
            // Hide the dialog
            getLoadFromURLDialog().setVisible(false);
         } /* endcatch */
         return;
      } /* endif */
        
      if (source==urlCancelButton) {
         // User hit "Cancel" on the URL selection dialog.
         getLoadFromURLDialog().setVisible(false);
         return;
      } /* endif */
   } // end-method
    
// --------------------------------------------------------------------------
    
   private JDialog getLoadFromURLDialog() {
      //urlEntryField=null;
        
      if (loadFromURLDlg==null) {
         // Init the dialog.
         urlOkButton=new JButton(getConduitResourceBundle().getString("memowriter.urldlg.okbtn"));
         urlCancelButton=new JButton(getConduitResourceBundle().getString("memowriter.urldlg.cancelbtn"));
         JLabel urlLabel=new JLabel(getConduitResourceBundle().getString("memowriter.urldlg.label"));
         urlEntryField=new JTextField();
         loadFromURLDlg=new JDialog();
         loadFromURLDlg.setLocationRelativeTo(getConfigurationPanel());
         loadFromURLDlg.setTitle(getConduitResourceBundle().getString("memowriter.urldlg.title"));
            
         // Setup button panel
         JPanel btnPane=new JPanel();
         btnPane.setLayout(new FlowLayout());
         btnPane.add(urlOkButton);
         btnPane.add(urlCancelButton);
            
         // Add the button listener
         urlOkButton.addActionListener(this);
         urlCancelButton.addActionListener(this);
            
         // Setup dialog
         loadFromURLDlg.getContentPane().setLayout(new BorderLayout());
         loadFromURLDlg.getContentPane().add(urlLabel, BorderLayout.NORTH);
         loadFromURLDlg.getContentPane().add(urlEntryField, BorderLayout.CENTER);
         loadFromURLDlg.getContentPane().add(btnPane, BorderLayout.SOUTH);
            
         // Pack it up
         loadFromURLDlg.pack();
      } /* endif */
        
      return loadFromURLDlg;
   } // end-method
    
// --------------------------------------------------------------------------

   /** A method to clear the database list vector.
     */
   protected void clearTextList() {
      memoList.removeAllElements();
      dlm.clear();
   } // end-method

// --------------------------------------------------------------------------

   protected void addTextFromFile(File textFile) {
      String name = textFile.getName();
      FileReader fr = null;
      try {
         fr = new FileReader(textFile);
      } catch (FileNotFoundException e) {
         // The selected file wasn't found.
         // FIXME -- display an error fialog here
         System.err.println("*** MemoWriter was unable to open the file named "+textFile);
         e.printStackTrace(System.err);
      } // end-catch
      addText(name, fr);
   } // end-method

// --------------------------------------------------------------------------

   protected void addTextFromURL(URL url) {
      String name = url.toString();
      InputStreamReader isr = null;
      
      try {
         isr = new InputStreamReader(url.openStream());
      } catch (IOException e) {
         // The selected file wasn't found.
         // FIXME -- display an error fialog here
         System.err.println("*** MemoWriter was unable to open the URL named "+name);
         e.printStackTrace(System.err);
      } // end-catch         
      addText(name, isr);
   } // end-method

// --------------------------------------------------------------------------

   protected void addText(String fileName, Reader reader) {
      MemoRecord memo = new MemoRecord();
      
      // Read in the memo text
      BufferedReader br = new BufferedReader(reader);
      StringBuffer sb = new StringBuffer();
      String lastLine;
      
      try {
         while((lastLine = br.readLine())!=null) sb.append(lastLine).append('\n');
      } catch (IOException e) {
         // Something went wrong...
         // FIXME -- add an error dialog here.
         System.err.println("*** MemoWriter caught the following exception importing a text file:");
         e.printStackTrace(System.err);
         return;
      } finally {
         try {
            br.close();
            reader.close();
         } catch (IOException ioe) {
            // Not much we can do, so we'll ignore this.
         } // end-catch
      } // end-finally
      
      memo.setMemoText(sb.toString());
      
      MemoFileRecord mfr = new MemoFileRecord(fileName, memo);
      System.out.println("Adding file: "+fileName);
      memoList.addElement(mfr);
      dlm.addElement(fileName);
   } // end-method

// --------------------------------------------------------------------------
    
   /** Gets the description for the file chooser dialog.
     * This is here to satisfy those compiling under Java 1.1, as the previous
     * direct retreival of this in the inner class confused the 1.1 Java compiler.
     * @return the title to use for the file chooser dialog.
     */
   private String getChooserDescription() {
      return getConduitResourceBundle().getString("memowriter.chooser.description");
   } // end-method

// --------------------------------------------------------------------------

   private void removeText(String name) {
      for(int i = 0; i < memoList.size(); i++) {
         if(((MemoFileRecord)memoList.elementAt(i)).fileName.equals(name)) {
            memoList.removeElementAt(i);
         } // end-if
      } // end-for
   } // end-method
   
// ==========================================================================

} // end-class
