// --------------------------------------------------------------------------
// The jSyncManager Project -- Source File.
// Copyright (c) 1998 - 2002 Brad BARCLAY <bbarclay@acm.org>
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
// $Id$
// --------------------------------------------------------------------------

package org.jSyncManager.Conduit.TextDump;

import org.jSyncManager.API.Conduit.*;
import org.jSyncManager.API.Protocol.*;
import org.jSyncManager.API.Protocol.Util.*;
import org.jSyncManager.API.Protocol.Util.StdApps.*;
import org.jSyncManager.API.Threads.Synchronizer;
import org.jSyncManager.API.Tools.UnsignedByte;

import java.io.*;
import java.awt.*;
import javax.swing.*;

// ==========================================================================

/** This jConduit simply dumps the contents of the standard Palm application
  * databases to nicely formatted text files in the users home directory.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * @author Last modified by: $Author$.
  * @version $Revision$
  */
 
public class JConduit extends AbstractConduit {
   protected transient JCheckBox toHRF_CB = null;  // CheckBox for human-readable format
   protected transient JCheckBox toCSV_CB = null;  // CheckBox for comma seperated value format
   protected transient JCheckBox toXML_CB = null;  // CheckBox for XML format
   protected transient JCheckBox toHex_CB = null;  // CheckBox for hex dump format
   protected transient FileOutputStream hrffos = null;
   protected transient DataOutputStream hrfdos = null;
   protected transient FileOutputStream csvfos = null;
   protected transient DataOutputStream csvdos = null;
   protected transient FileOutputStream xmlfos = null;
   protected transient DataOutputStream xmldos = null;
   protected transient FileOutputStream hexfos = null;
   protected transient DataOutputStream hexdos = null;
   public static final String DUMP_DIRNAME = "TextDump";

// ==========================================================================

/**
 * Create a new AddressTextDump object.
 */
public JConduit() {
	super();
} // end-constructor

// ==========================================================================

/** This method is called when this jConduit is given the opportunity to synchronize.
  * @param conduitHandler he handle to the active ConduitHandler to use for synchronization.
  * @exception NotConnectedException thrown if the connection to the Palm is lost.
  */

public void startSync(ConduitHandler conduitHandler, DLPUserInfo user) throws NotConnectedException {
	String[] databases={"AddressDB", "MemoDB", "ExpenseDB", "ToDoDB", "DatebookDB", "MailDB"};
	AddressAppBlock addrAppBlock=null;
	DLPRecord dlpRec=null;
	byte dbHandle=0;

   (new File(Synchronizer.getHomeDirectory()+System.getProperty("file.separator")+DUMP_DIRNAME)).mkdirs();

	for(int x=0;x<databases.length;x++) {
		try {
			dlpRec=null;
			conduitHandler.postToLog("\n");
			conduitHandler.setStatus("Dumping "+databases[x]);
         openStreams(databases[x]);

			dbHandle=conduitHandler.openDatabase(databases[x], DLPDatabase.READ_MODE);
			int count=conduitHandler.getOpenDatabaseInfo(dbHandle);

			DLPBlock appBlock=conduitHandler.getApplicationBlock(dbHandle);

			if (x==0) addrAppBlock=new AddressAppBlock(appBlock);
		
			for(int i=0;i<count;i++) {
			   conduitHandler.postToLog("Record #"+i);
            dlpRec=conduitHandler.readRecordByIndex(dbHandle, (char)i);

				switch(x) {
					case 0: AddressRecord addrRec=new AddressRecord(dlpRec);
                       writeRecord(addrRec);
							break;
					case 1: MemoRecord memoRec=new MemoRecord(dlpRec);
                       writeRecord(memoRec);
							break;
					case 2: ExpenseRecord expRec=new ExpenseRecord(dlpRec);
                       writeRecord(expRec);
							break;
					case 3: ToDoListRecord todoRec=new ToDoListRecord(dlpRec);
                       writeRecord(todoRec);
							break;
               case 4: DateBookRecord dbRec=new DateBookRecord(dlpRec);
                       writeRecord(dbRec);
                       break;
               case 5: MailRecord mailRec=new MailRecord(dlpRec);
                       writeRecord(mailRec);
                       break;
					default:break;
				}
			}
         closeStreams();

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
		} catch (Exception e) {
			conduitHandler.postToLog("\n2>Caught exception: "+e.toString());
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
   JPanel ret = new JPanel();
   JLabel dirLabel = new JLabel(getConduitResourceBundle().getString("textdump.dirlabel"));
   JTextField dirField = new JTextField(Synchronizer.getHomeDirectory());

   toHRF_CB = new JCheckBox(getConduitResourceBundle().getString("textdump.tohrf"));
   toCSV_CB = new JCheckBox(getConduitResourceBundle().getString("textdump.tocsv"));
   toXML_CB = new JCheckBox(getConduitResourceBundle().getString("textdump.toxml"));
   toHex_CB = new JCheckBox(getConduitResourceBundle().getString("textdump.tohex"));
   
   ret.setLayout(new GridLayout(0, 1));
   dirField.setEditable(false);

   // Not implemented yet -- disable these two options.
   toCSV_CB.setEnabled(false);
   toXML_CB.setEnabled(false);

   // Setup the panel
   ret.add(toHRF_CB);
   ret.add(toCSV_CB);
   ret.add(toXML_CB);
   ret.add(toHex_CB);
   ret.add(dirLabel);
   ret.add(dirField);

   return ret;
} // end-method

// --------------------------------------------------------------------------

protected void writeRecord(DLPRecord record) {
   String seperator = "-----------------------------------------------------------------------------\n";

   try {
      if (toHRF_CB.isSelected()) {
         hrfdos.writeBytes(seperator);
         hrfdos.writeBytes(record.toString());
      } /* endif */
   } /* endtry */
   catch (Throwable e) {
      try {
         hrfdos.writeBytes(e.toString());
      } /* endtry */
      catch (IOException e1) {
         // Do Nothing
      } /* endcatch */
   } /* endcatch */

   if (toCSV_CB.isSelected()) {
      // Not implemented yet
   } /* endif */

   if (toXML_CB.isSelected()) {
      // Not implemented yet
   } /* endif */

   try {
      if (toHex_CB.isSelected()) {
         hexdos.writeBytes(seperator);
         hexdos.writeBytes(UnsignedByte.toString(record.getData(), record.getData().length));
      } /* endif */
   } /* endtry */
   catch (Throwable e) {
      try {
         hexdos.writeBytes(e.toString());
      } /* endtry */
      catch (IOException e1) {
         // Do Nothing
      } /* endcatch */
   } /* endcatch */
} // end-method

// --------------------------------------------------------------------------

protected void openStreams(String rootName) throws FileNotFoundException {
	String s1 = System.getProperty("file.separator");

   if (toHRF_CB.isSelected()) {
      hrffos=new FileOutputStream(Synchronizer.getHomeDirectory()+s1+DUMP_DIRNAME+s1+rootName+".TXT");
      hrfdos=new DataOutputStream(hrffos);
   } /* endif */

   if (toCSV_CB.isSelected()) {
      csvfos=new FileOutputStream(Synchronizer.getHomeDirectory()+s1+DUMP_DIRNAME+s1+rootName+".CSV");
      csvdos=new DataOutputStream(csvfos);
   } /* endif */

   if (toXML_CB.isSelected()) {
      xmlfos=new FileOutputStream(Synchronizer.getHomeDirectory()+s1+DUMP_DIRNAME+s1+rootName+".XML");
      xmldos=new DataOutputStream(xmlfos);
   } /* endif */

   if (toHex_CB.isSelected()) {
      hexfos=new FileOutputStream(Synchronizer.getHomeDirectory()+s1+DUMP_DIRNAME+s1+rootName+".HEX");
      hexdos=new DataOutputStream(hexfos);
   } /* endif */
} // end-method

// --------------------------------------------------------------------------

protected void closeStreams() throws IOException {
   if (toHRF_CB.isSelected()) {
      hrfdos.flush();
      hrffos.close();
      hrfdos=null;
      hrffos=null;
   } /* endif */

   if (toCSV_CB.isSelected()) {
      csvdos.flush();
      csvfos.close();
      csvdos=null;
      csvfos=null;
   } /* endif */

   if (toXML_CB.isSelected()) {
      xmldos.flush();
      xmlfos.close();
      xmldos=null;
      xmlfos=null;
   } /* endif */

   if (toHex_CB.isSelected()) {
      hexdos.flush();
      hexfos.close();
      hexdos=null;
      hexfos=null;
   } /* endif */
} // end-method

// ==========================================================================

} // end-class
