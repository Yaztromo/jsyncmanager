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
// $Id: TextDump.java,v 3.3 2004/04/12 10:32:15 dingodave Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.Conduit.TextDump;

import org.jSyncManager.API.Conduit.*;
import org.jSyncManager.API.Protocol.*;
import org.jSyncManager.API.Conduit.Tools.*;
import org.jSyncManager.API.Protocol.Util.DLPUserInfo;
import org.jSyncManager.API.Protocol.Util.DLPRecord;
import org.jSyncManager.API.Protocol.Util.DLPDatabase;
import org.jSyncManager.API.Protocol.Util.DLPBlock;

import org.jSyncManager.API.Protocol.Util.StdApps.AddressRecord;
import org.jSyncManager.API.Protocol.Util.StdApps.DateBookRecord;
import org.jSyncManager.API.Protocol.Util.StdApps.ExpenseRecord;
import org.jSyncManager.API.Protocol.Util.StdApps.MemoRecord;
import org.jSyncManager.API.Protocol.Util.StdApps.ToDoListRecord;
import org.jSyncManager.API.Protocol.Util.StdApps.AddressAppBlock;
import org.jSyncManager.API.Protocol.Util.StdApps.MailRecord;

import org.jSyncManager.API.Threads.Synchronizer;

import java.io.*;
import java.awt.*;
import javax.swing.*;
import javax.swing.border.*;
import java.util.Properties;

// ==========================================================================

/** This jConduit simply dumps the contents of the standard Palm application
 * databases to nicely formatted text files in the users home directory.
 * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
 * @author Last modified by: $Author: dingodave $.
 * @version $Revision: 3.3 $
 */

public final class TextDump extends AbstractConduit {
   private transient JPanel ret = null; // ConfigPanel main panel
   private transient JCheckBox toHRF_CB = null;  // CheckBox for human-readable format
   private transient JCheckBox toCSV_CB = null;  // CheckBox for comma seperated value format
   private transient JCheckBox toXML_CB = null;  // CheckBox for XML format
   private transient JCheckBox toHex_CB = null;  // CheckBox for hex dump format
   private transient JCheckBox clean_CB = null;  // CheckBox for cleanup database option.
   private transient JCheckBox showDeleted_CB = null;  // CheckBox show deleted records option
   private transient JCheckBox showArchived_CB = null; // CheckBox show archived records option
   private transient JCheckBox dirtyOnly_CB = null;    // CheckBox sync only dirty records option
   private transient JCheckBox includeSecret_CB = null;   // CheckBox include secret records
   private transient JCheckBox resetDirty_CB = null;      // CheckBox reset all dirty flags
   private transient JList databaseList = null;  // A JList object to hold the databases for selection
    
   private transient JTextField dirField = null;   // A JTextField to hold the destination directory for the output files
   private transient JButton dirChgBtn = null;  // A JButton object to call a directory-selection method

   private transient JPanel dumpTypePanel  = null;  // Used to hold the dump type checkboxes
   private transient JPanel listPanel      = null;  // Used to hold the database list
   private transient JPanel optionsPanel   = null;  // Used to hold the sync options
    
   private transient TitledBorder dumpPanelBorder = null;
   private transient TitledBorder listPanelBorder = null;
   private transient TitledBorder optionsPanelBorder = null;
    
   private transient FileWriter hrffos = null;
   private transient PrintWriter hrfdos = null;
   private transient FileWriter csvfos = null;
   private transient BufferedWriter csvdos = null;
   private transient FileWriter xmlfos = null;
   private transient OutputStreamWriter xmldos = null;
   private transient FileWriter hexfos = null;
   private transient PrintWriter hexdos = null;
   private static String[] databases={"AddressDB", "DatebookDB", "ExpenseDB", "MailDB", "MemoDB", "ToDoDB"};
    
   private transient boolean xmlheader = true;
   private transient boolean xmltrailer = false;
   private transient AddressDBXML addressxml = null;
   private transient DateBookDBXML datebookxml = null;
   private transient ToDoListDBXML todolistxml = null;
   private transient MemoDBXML memoxml = null;
   private transient MailDBXML mailxml = null;
   private transient ExpenseDBXML expensexml = null;

   private transient AddressDBCSV addresscsv = null;
   private transient DateBookDBCSV datebookcsv = null;
   private transient ToDoListDBCSV todolistcsv = null;
   private transient MemoDBCSV memocsv = null;
   private transient MailDBCSV mailcsv = null;
   private transient ExpenseDBCSV expensecsv = null;

   private transient Properties props = null;
   
   private transient String outputdir = null;
   
   private static final long serialVersionUID = 2124995205542701392L;

   /** The name for the dump directory.               */
   public static final String DUMP_DIRNAME = "TextDump";

// ==========================================================================
    
   /** Create a new AddressTextDump object.
     */
   public TextDump() {
      super();
      getProperties();
   } // end-constructor
    
// ==========================================================================
    
   /** This method is called when this jConduit is given the opportunity to synchronize.
     * @param conduitHandler he handle to the active ConduitHandler to use for synchronization.
     * @exception NotConnectedException thrown if the connection to the Palm is lost.
     */
   public void startSync(ConduitHandler conduitHandler, DLPUserInfo user) throws NotConnectedException {
      Object[] databases=databaseList.getSelectedValues();
      AddressAppBlock addrAppBlock=null;
      DLPRecord dlpRec=null;
      byte dbHandle=0;
      int pos;
      StringWriter sw=new StringWriter();
      PrintWriter pw=new PrintWriter(sw, true);
        
      (new File(getOutputdir())).mkdirs();
        
      for(int x=0;x<databases.length;x++) {
         try {
            dlpRec=null;
            conduitHandler.postToLog("\n");
            conduitHandler.setStatus("Dumping "+(String)databases[x]);
            openStreams((String)databases[x]);
                
            byte mode=DLPDatabase.READ_MODE;
            if (clean_CB.isSelected()) mode|=DLPDatabase.WRITE_MODE;
            if (includeSecret_CB.isSelected()) mode|=DLPDatabase.SHOW_SECRET;
                
            dbHandle=conduitHandler.openDatabase((String)databases[x], mode);
            conduitHandler.openConduit();
                
            int count=conduitHandler.getOpenDatabaseInfo(dbHandle);
            conduitHandler.postToLog("Database claims "+count+" records.");
                
            DLPBlock appBlock=conduitHandler.getApplicationBlock(dbHandle);
                
            pos=getDBNamePos((String)databases[x]);
            if (pos==0) addrAppBlock=new AddressAppBlock(appBlock);
                
            if (toXML_CB.isSelected()) {
               xmlheader = true;
            }
                
            for(int i=0;i<count;i++) {
               dlpRec=conduitHandler.readRecordByIndex(dbHandle, (char)i);
               if (i == count-1) {
                  xmltrailer = true;
               }
                    
               switch(pos) {
                  case 0:  AddressRecord addrRec=new AddressRecord(dlpRec);
                           writeRecord(addrRec, dlpRec);
                           break;
                  case 1:  DateBookRecord dbRec=new DateBookRecord(dlpRec);
                           writeRecord(dbRec, dlpRec);
                           break;
                  case 2:  ExpenseRecord expRec=new ExpenseRecord(dlpRec);
                           writeRecord(expRec, dlpRec);
                           break;
                  case 3:  MailRecord mailRec=new MailRecord(dlpRec);
                           writeRecord(mailRec, dlpRec);
                           break;
                  case 4:  MemoRecord memoRec=new MemoRecord(dlpRec);
                           writeRecord(memoRec, dlpRec);
                           break;
                  case 5:  ToDoListRecord todoRec=new ToDoListRecord(dlpRec);
                           writeRecord(todoRec, dlpRec);
                           break;
                           default:break;
               }
            }
                    
            switch (pos) {
               case 0:  if (addressxml != null) {
                           addressxml.writeDocument(xmldos);
                        }
                        if (addresscsv != null) {
                           addresscsv.writeDocument(csvdos);
                        }
                        break;
               case 1:  if (datebookxml != null) {
                           datebookxml.writeDocument(xmldos);
                        }
                        if (datebookcsv != null) {
                           datebookcsv.writeDocument(csvdos);
                        }
                        break;
               case 2:  if (expensexml != null) {
                           expensexml.writeDocument(xmldos);
                        }
                        if (expensecsv != null) {
                           expensecsv.writeDocument(csvdos);
                        }
                        break;
               case 3:  if (mailxml != null) {
                           mailxml.writeDocument(xmldos);
                        }
                        if (mailcsv != null) {
                           mailcsv.writeDocument(csvdos);
                        }
                        break;
               case 4:  if (memoxml != null) {
                           memoxml.writeDocument(xmldos);
                        }
                        if (memocsv != null) {
                           memocsv.writeDocument(csvdos);
                        }
                        break;
               case 5:  if (todolistxml != null) {
                           todolistxml.writeDocument(xmldos);
                        }
                        if (todolistcsv != null) {
                           todolistcsv.writeDocument(csvdos);
                        }
                        break;
            }
                
            closeStreams();
                
            if (clean_CB.isSelected()) conduitHandler.cleanupDatabase(dbHandle);
            if (resetDirty_CB.isSelected()) conduitHandler.resetSyncFlags(dbHandle);
               
            conduitHandler.closeDatabase(dbHandle);
         } catch (ConduitHandlerException e) {
            conduitHandler.postToLog("\n1> Caught exception: "+e.toString());
            if (dlpRec!=null) {
               conduitHandler.postToLog("Failed on record: \n"+dlpRec.toString()+"\n");
               conduitHandler.postToLog("Record size: "+dlpRec.getData().length+"\n\n");
               e.printStackTrace();
            }
            try {
               conduitHandler.closeDatabase(dbHandle);
            } catch (Exception e1) {
               // Ignore
            }
            continue;
         } catch (Throwable e) {
            e.printStackTrace(pw);
            conduitHandler.postToLog("\nTextDump 2>Caught exception: "+e.toString());
            conduitHandler.postToLog(sw.toString());
            if (dlpRec!=null) {
               conduitHandler.postToLog("Failed on record: \n"+dlpRec.toString()+"\n");
               conduitHandler.postToLog("Record size: "+dlpRec.getData().length+"\n\n");
               e.printStackTrace();
            }
            try {
               conduitHandler.closeDatabase(dbHandle);
            } catch (Exception e1) {
               // Ignore
            }
            continue;
         }
      }
        
      try {
         pw.close();
         sw.close();
      } /* endtry */
      catch (Exception e) {
         // Ignore.
      } /* endcatch */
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
      return "org.jSyncManager.Conduit.Resources.Text.TextDumpConduitResources";
   } // end-method
    
// --------------------------------------------------------------------------
    
   /** Constructs a configuration panel for this jConduit.
     * If your jConduit requires user supplied configuration information, you may
     * construct a JPanel here to be associated with your jConduit, which GUI applications can use
     * to display to the user prior to synchronization.  How this panel is accessed will be
     * application specific.  You may return null here to signify that no setting panel is required.
     * @return a JPanel containing whatever configuration widgets your jConduit requires.
     */
   protected JPanel constructConfigPanel() {
      ret = new JPanel(new GridBagLayout());
      GridBagConstraints constraints = new GridBagConstraints();

      JLabel dirLabel = new JLabel(getConduitResourceBundle().getString("textdump.dirlabel"));
      Properties props = getProperties();
      if (props.getProperty("textdump.outputdir") == null) {
         setOutputdir(Synchronizer.getHomeDirectory()+System.getProperty("file.separator")+DUMP_DIRNAME);
         dirField = new JTextField(getOutputdir());
      }
      else {
         dirField = new JTextField(props.getProperty("textdump.outputdir"));
      }
      dirChgBtn = new JButton(getConduitResourceBundle().getString("textdump.dirchgbutton"));
        
      databaseList = new JList(databases);
      databaseList.setAutoscrolls(true);
      databaseList.setVisibleRowCount(Math.min(6, databases.length));
      databaseList.setFixedCellHeight(databaseList.getFontMetrics(databaseList.getFont()).getHeight());
      JScrollPane scrollPane = new JScrollPane(databaseList);
        
      toHRF_CB = new JCheckBox(getConduitResourceBundle().getString("textdump.tohrf"));
      toCSV_CB = new JCheckBox(getConduitResourceBundle().getString("textdump.tocsv"));
      toXML_CB = new JCheckBox(getConduitResourceBundle().getString("textdump.toxml"));
      toHex_CB = new JCheckBox(getConduitResourceBundle().getString("textdump.tohex"));
      clean_CB = new JCheckBox(getConduitResourceBundle().getString("textdump.cleanupdb"));
      showDeleted_CB = new JCheckBox(getConduitResourceBundle().getString("textdump.dumpdeleted"));
      showArchived_CB = new JCheckBox(getConduitResourceBundle().getString("textdump.dumparchived"));
      dirtyOnly_CB = new JCheckBox(getConduitResourceBundle().getString("textdump.dirtyonly"));
      includeSecret_CB = new JCheckBox(getConduitResourceBundle().getString("textdump.incsecret"));
      resetDirty_CB =  new JCheckBox(getConduitResourceBundle().getString("textdump.resetdirty"));
        
      dumpTypePanel  = new JPanel();
      listPanel      = new JPanel();
      optionsPanel   = new JPanel();
        
      dumpPanelBorder=BorderFactory.createTitledBorder(getConduitResourceBundle().getString("textdump.dumpPanelBorder"));
      listPanelBorder=BorderFactory.createTitledBorder(getConduitResourceBundle().getString("textdump.listPanelBorder"));
      optionsPanelBorder=BorderFactory.createTitledBorder(getConduitResourceBundle().getString("textdump.optionsPanelBorder"));
      
      dumpTypePanel.setBorder(dumpPanelBorder);
      listPanel.setBorder(listPanelBorder);
      optionsPanel.setBorder(optionsPanelBorder);
        
      dumpTypePanel.setLayout(new GridBagLayout());
      optionsPanel.setLayout(new GridBagLayout());
      listPanel.setLayout(new GridBagLayout());
        
      dirField.setEditable(false);
        
      // Setup the panel
      constraints.insets = new Insets(0, 0, 0, 0);
      constraints.gridx = 0;
      constraints.gridy = 0;
      constraints.fill = GridBagConstraints.HORIZONTAL;
      constraints.anchor = GridBagConstraints.NORTHWEST;
      constraints.weightx = 1.0;
      constraints.weighty = 1.0;
      dumpTypePanel.add(toHRF_CB, constraints);
      constraints.gridy = 1;
      dumpTypePanel.add(toCSV_CB, constraints);
      constraints.gridy = 2;
      dumpTypePanel.add(toXML_CB, constraints);
      constraints.gridy = 3;
      dumpTypePanel.add(toHex_CB, constraints);

      constraints.gridx = 0;
      constraints.gridy = 0;
      optionsPanel.add(dirtyOnly_CB, constraints);
      constraints.gridy = 1;
      optionsPanel.add(resetDirty_CB, constraints);
      constraints.gridy = 2;
      optionsPanel.add(includeSecret_CB, constraints);

      JPanel directoryPanel = new JPanel(new GridBagLayout());
        
      constraints.gridx = 0;
      constraints.gridy = 0;
      constraints.weightx = 0.7;
      constraints.fill = GridBagConstraints.BOTH;
      directoryPanel.add(dirLabel, constraints);
      constraints.gridx = 1;
      constraints.gridy = 0;
      constraints.weightx = 1.0;
      directoryPanel.add(dirField, constraints);
      constraints.gridx = 2;
      constraints.gridy = 0;
      constraints.weightx = 0.7;
      directoryPanel.add(dirChgBtn, constraints);
      dirChgBtn.addActionListener(new java.awt.event.ActionListener() {
         public void actionPerformed(java.awt.event.ActionEvent evt) {
            chgDirBtnActionPerformed(evt);
         }
      });

      constraints.gridx = 0;
      constraints.gridy = 3;
      constraints.gridwidth = 2;
      constraints.weightx = 1.0;
      constraints.fill = GridBagConstraints.HORIZONTAL;
      constraints.anchor = GridBagConstraints.NORTHWEST;
      optionsPanel.add(directoryPanel, constraints);

      constraints.gridwidth = 1;
      constraints.gridx = 1;
      constraints.gridy = 0;
      optionsPanel.add(showDeleted_CB, constraints);
      constraints.gridy = 1;
      optionsPanel.add(showArchived_CB, constraints);
      constraints.gridy = 2;
      optionsPanel.add(clean_CB, constraints);

      constraints.gridx = 0;
      constraints.gridy = 0;
      listPanel.add(scrollPane, constraints);

      constraints.gridx = 0;
      constraints.gridy = 0;
      constraints.fill = java.awt.GridBagConstraints.BOTH;
      constraints.insets = new java.awt.Insets(5, 0, 5, 0);
      constraints.weightx = 0.5;
      constraints.weighty = 0.0;
      ret.add(dumpTypePanel, constraints);
      constraints.gridx = 1;
      constraints.gridy = 0;
      constraints.fill = java.awt.GridBagConstraints.BOTH;
      constraints.insets = new java.awt.Insets(5, 0, 5, 0);
      constraints.weightx = 0.0;
      constraints.weighty = 1.0;
      ret.add(listPanel, constraints);
      constraints.gridx = 0;
      constraints.gridy = 1;
      constraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
      constraints.insets = new java.awt.Insets(5, 0, 5, 0);
      constraints.gridwidth = 2;
      constraints.weightx = 0.0;
      constraints.weighty = 0.0;
      ret.add(optionsPanel, constraints);

      return ret;
   } // end-method
    
// --------------------------------------------------------------------------

   /** Write the specified record in the approperiate manner.
     * @param record the record to be written.
     * @param the record in its raw byte format as read from the handheld device.
     */
   private void chgDirBtnActionPerformed(java.awt.event.ActionEvent evt) {
      if (evt.getSource() == dirChgBtn) {
         JFileChooser filechoice = new JFileChooser(dirField.getText());
         filechoice.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
         filechoice.setFileHidingEnabled(false);
         int result = filechoice.showOpenDialog(ret);
         if (result == JFileChooser.APPROVE_OPTION) {
            try {
               setOutputdir(filechoice.getSelectedFile().getCanonicalPath());
               getProperties().setProperty("textdump.outputdir", getOutputdir());
               getProperties().store(new FileOutputStream(new File(Synchronizer.getHomeDirectory()+System.getProperty("file.separator")+"jsyncman_"+DUMP_DIRNAME+".properties")), "TextDump JConduit properties");
               dirField.setText(getOutputdir());
            }
            catch (IOException exc) {
               JOptionPane.showMessageDialog(null, "Exception thrown while accessing selected file:\n" + exc.getMessage(), "Error accessing output directory", JOptionPane.ERROR_MESSAGE);
            }
         }
      }
   }
// --------------------------------------------------------------------------

   /** Write the specified record in the approperiate manner.
     * @param record the record to be written.
     * @param the record in its raw byte format as read from the handheld device.
     */
   private void writeRecord(DLPRecord record, DLPRecord rawRecord) {
      String seperator = "-----------------------------------------------------------------------------\n";
        
      // Don't write the record if it has been deleted or is flagged as archived.
      if ((rawRecord.checkAttribute(DLPRecord.DELETED) && !showDeleted_CB.isSelected())
           ||(rawRecord.checkAttribute(DLPRecord.ARCHIVED) && !showArchived_CB.isSelected())) return;
        
      // Skip this record if the user has selected to sync dirty records only, and this record isn't dirty.
      if (dirtyOnly_CB.isSelected() && !rawRecord.checkAttribute(DLPRecord.DIRTY)) return;
        
      try {
         if (toHRF_CB.isSelected()) {
            hrfdos.println(seperator);
            hrfdos.println(record.toString());
            hrfdos.flush();
         } /* endif */
      } /* endtry */
      catch (Throwable e) {
         hrfdos.println(e.toString()+"\n");
         e.printStackTrace(hrfdos);
      } /* endcatch */
        
      try {
         if (toXML_CB.isSelected()) {
            if (record.getClass().getName().endsWith("AddressRecord")) {
               if (addressxml == null) {
                  addressxml = new AddressDBXML();
               }
               addressxml.insertRecord((AddressRecord)record);
            }
            if (record.getClass().getName().endsWith("MemoRecord")) {
               if (memoxml == null) {
                  memoxml = new MemoDBXML();
               }
               memoxml.insertRecord((MemoRecord)record);
            }
            if (record.getClass().getName().endsWith("MailRecord")) {
               if (mailxml == null) {
                  mailxml = new MailDBXML();
               }
               mailxml.insertRecord((MailRecord)record);
            }
            if (record.getClass().getName().endsWith("DateBookRecord")) {
               if (datebookxml == null) {
                  datebookxml = new DateBookDBXML();
               }
               datebookxml.insertRecord((DateBookRecord)record);
            }
            if (record.getClass().getName().endsWith("ToDoListRecord")) {
               if (todolistxml == null) {
                  todolistxml = new ToDoListDBXML();
               }
               todolistxml.insertRecord((ToDoListRecord)record);
            }
            if (record.getClass().getName().endsWith("ExpenseRecord")) {
               if (expensexml == null) {
                  expensexml = new ExpenseDBXML();
               }
               expensexml.insertRecord((ExpenseRecord)record);
            }
                
            xmldos.flush();
         } /* endif */
            
         if (toCSV_CB.isSelected()) {
            if (record.getClass().getName().endsWith("AddressRecord")) {
               if (addresscsv == null) {
                  addresscsv = new AddressDBCSV();
               }
               addresscsv.insertRecord((AddressRecord)record);
            }
            if (record.getClass().getName().endsWith("DateBookRecord")) {
               if (datebookcsv == null) {
                  datebookcsv = new DateBookDBCSV();
               }
               datebookcsv.insertRecord((DateBookRecord)record);
            }
            if (record.getClass().getName().endsWith("ExpenseRecord")) {
               if (expensecsv == null) {
                  expensecsv = new ExpenseDBCSV();
               }
               expensecsv.insertRecord((ExpenseRecord)record);
            }
            if (record.getClass().getName().endsWith("MemoRecord")) {
               if (memocsv == null) {
                  memocsv = new MemoDBCSV();
               }
               memocsv.insertRecord((MemoRecord)record);
            }
            if (record.getClass().getName().endsWith("MailRecord")) {
               if (mailcsv == null) {
                  mailcsv = new MailDBCSV();
               }
               mailcsv.insertRecord((MailRecord)record);
            }
            if (record.getClass().getName().endsWith("ToDoListRecord")) {
               if (todolistcsv == null) {
                  todolistcsv = new ToDoListDBCSV();
               }
               todolistcsv.insertRecord((ToDoListRecord)record);
            }
         } /* endif */
      } /* endtry */
      catch (Throwable e) {
         try {
            if (toXML_CB.isSelected()) {
               xmldos.write(e.toString()+"\n");
               e.printStackTrace(new java.io.PrintWriter(xmldos));
            }
            if (toCSV_CB.isSelected()) {
               csvdos.write(e.toString()+"\n");
               e.printStackTrace(new java.io.PrintWriter(csvdos));
            }
         } catch (IOException exc) {
            // do nothing
         }
      } /* endcatch */
        
      try {
         if (toHex_CB.isSelected()) {
            hexdos.println(seperator);
            hexdos.println(rawRecord.toString());
            hexdos.flush();
         } /* endif */
      } /* endtry */
      catch (Throwable e) {
         hexdos.println(e.toString()+"\n");
         e.printStackTrace(hexdos);
      } /* endcatch */
   } // end-method
    
// --------------------------------------------------------------------------
    
   private void openStreams(String rootName) throws IOException {
      String s1 = System.getProperty("file.separator");
        
      if (toHRF_CB.isSelected()) {
         hrffos=new FileWriter(getOutputdir() +s1+rootName+".TXT");
         hrfdos=new PrintWriter(hrffos);
      } /* endif */
        
      if (toCSV_CB.isSelected()) {
         csvfos=new FileWriter(getOutputdir() +s1+rootName+".CSV");
         csvdos=new BufferedWriter(csvfos);
      } /* endif */
        
      if (toXML_CB.isSelected()) {
         xmlfos=new FileWriter(getOutputdir() +s1+rootName+".XML");
         xmldos = new OutputStreamWriter(new FileOutputStream(getOutputdir() + s1 + rootName + ".XML"));
      } /* endif */
        
      if (toHex_CB.isSelected()) {
         hexfos=new FileWriter(getOutputdir() +s1+rootName+".HEX");
         hexdos=new PrintWriter(hexfos);
      } /* endif */
   } // end-method
    
// --------------------------------------------------------------------------
    
   private void openStreams(OutputStreamWriter out) throws FileNotFoundException {
      if (toHRF_CB.isSelected()) {
         hrfdos=new PrintWriter(out);
      } /* endif */
        
      if (toCSV_CB.isSelected()) {
         csvdos=new BufferedWriter(out);
      } /* endif */
        
      if (toXML_CB.isSelected()) {
         xmldos = out;
      } /* endif */
        
      if (toHex_CB.isSelected()) {
         hexdos=new PrintWriter(out);
      } /* endif */
   } // end-method
    
// --------------------------------------------------------------------------
    
   private void closeStreams() throws IOException {
      if (toHRF_CB.isSelected()) {
         hrfdos.close();
         hrfdos=null;
      } /* endif */
        
      if (toCSV_CB.isSelected()) {
         csvdos.close();
         csvdos=null;
      } /* endif */
        
      if (toXML_CB.isSelected()) {
         xmldos.close();
         xmldos=null;
      } /* endif */
        
      if (toHex_CB.isSelected()) {
         hexdos.flush();
         hexdos.close();
         hexdos=null;
      } /* endif */
   } // end-method
    
// --------------------------------------------------------------------------
    
   /** This method returns the integer position for the specified database in the database array.
     * @param dbName the name of the database.
     * @return the databases position in the databases array.
     */
   private int getDBNamePos(String dbName) {
      for (int i=0;i<databases.length;i++) if (databases[i].equals(dbName)) return i;
      return -1;
   } // end-method
    
// --------------------------------------------------------------------------
    
   /** This method retrieves the Properties file for the TextDump settings
    * @return props Properties file for the TextDump JConduit
    */
   private Properties getProperties() {
      if (props == null) {
         props = new Properties();
         try {
            props.load(new FileInputStream(Synchronizer.getHomeDirectory()+System.getProperty("file.separator")+"jsyncman_"+DUMP_DIRNAME+".properties"));
         }
         catch (IOException exc) {
            if (getOutputdir() == null) {
               props.setProperty("textdump.outputdir", Synchronizer.getHomeDirectory()+System.getProperty("file.separator")+DUMP_DIRNAME);
            }
            else {
               props.setProperty("textdump.outputdir", getOutputdir());
            }
            try {
               props.store(new FileOutputStream(Synchronizer.getHomeDirectory()+System.getProperty("file.separator")+"jsyncman_"+DUMP_DIRNAME+".properties"), "TextDump JConduit properties");
            }
            catch (FileNotFoundException exc2) {
               JOptionPane.showMessageDialog(null, "Directory selected was not found:\n" + exc.getMessage(), "Error accessing output directory", JOptionPane.ERROR_MESSAGE);
            }
            catch (IOException exc2) {
               JOptionPane.showMessageDialog(null, "Error accessing selected directory:\n" + exc.getMessage(), "Error accessing output directory", JOptionPane.ERROR_MESSAGE);
            }
         }
      }
      
      return props;
   }
   
   /** Getter for property outputdir.
    * @return Value of property outputdir.
    *
    */
   public java.lang.String getOutputdir() {
      if (outputdir == null) {
         outputdir = getProperties().getProperty("textdump.outputdir");
      }
      return outputdir;
   }
   
   /** Setter for property outputdir.
    * @param outputdir New value of property outputdir.
    *
    */
   public void setOutputdir(java.lang.String outputdir) {
      this.outputdir = outputdir;
   }
   
// ==========================================================================
    
} // end-class

