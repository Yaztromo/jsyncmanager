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
// $Id: NotepadViewer.java,v 1.2 2003/04/13 22:48:10 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.Conduit.NotepadViewer;

import org.jSyncManager.API.Protocol.Util.*;
import org.jSyncManager.API.Protocol.Util.StdApps.*;
import org.jSyncManager.API.Protocol.NotConnectedException;
import org.jSyncManager.API.Conduit.*;
import org.jSyncManager.API.Threads.Synchronizer;

import java.io.*;
import java.util.*;
import javax.swing.*;
import java.awt.*;
import java.awt.image.*;

// ==========================================================================

/** The jConduit will take the contents of the Notepad, and will dump them to disk 
  * in a standard graphic format.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $.
  * @version $Revision: 1.2 $
  */

public class NotepadViewer extends AbstractConduit {

   class ImagePanel extends JPanel {
      Image image=null;
      public ImagePanel(Image img) {
         super();
         image=img;
      } // end-inner-constructor

      // --------------------------------------------------------------------

      public ImagePanel() {
         super();
      } // end-inner-constructor

      // --------------------------------------------------------------------

      public void setImage(Image i) {
         image=i;
      } // end-inner-method

      // --------------------------------------------------------------------

      public void paintComponent(Graphics g) {
         super.paintComponent(g); //paint background
         g.drawImage(image, 0, 0, this);
      } // end-inner-method
   }; // end-class

// ==========================================================================

/** The constructor used to initialize this jConduit.
  */

public NotepadViewer() {
   super();
} // end-constructor

// ==========================================================================

/** Retrieves the name of the properties file to use as the Conduits Resource Bundle.
  * @return the fully-qualified property file name to use as this jConduits resource bundle.
  */

protected String getResourceBundleName() {
   return "org.jSyncManager.Conduit.Resources.Text.NotepadViewerConduitResources";
} // end-method

// --------------------------------------------------------------------------

/** This method is called when this jConduit is given the opportunity to synchronize.
  * @param conduitHandler the handle to the active ConduitHandler to use for synchronization.
  * @param user the user information object for the handhelds owner.
  * @exception NotConnectedException thrown if the connection to the Palm is lost during sync.
  */

public void startSync(ConduitHandler ch, DLPUserInfo user) throws NotConnectedException {
   try {
      byte dbID=ch.openDatabase("npadDB", (byte)(DLPDatabase.READ_MODE | DLPDatabase.WRITE_MODE));

      int c=ch.getOpenDatabaseInfo(dbID);
      DLPRecord temp;
      File outputDir=new File(Synchronizer.getHomeDirectory()+File.separator+"NotepadDump");
      if (!outputDir.exists()) outputDir.mkdirs();
      File outputFile;
      PrintWriter pw;
      FileWriter fw;
      JDialog jd;

      for (int i=0;i<c;i++) {
         try{
            DLPRecord r=ch.readRecordByIndex(dbID, (char)i);
            NotepadRecord npr=new NotepadRecord(r);
            ImageProducer imgP=npr.getImage();
            jd=new JDialog();
            jd.setTitle(npr.getTitle());
            ImagePanel ip=new ImagePanel();
            ip.setImage(ip.createImage(imgP));
            ip.setSize(npr.getWidth(), npr.getHeight());
            jd.getContentPane().setLayout(new BorderLayout());
            jd.getContentPane().add(ip, BorderLayout.CENTER);
            jd.setBounds(20*(i+1), 20*(i+1), npr.getWidth(), npr.getHeight());
            jd.setVisible(true);
         } /* endtry */
         catch (Throwable e) {
            e.printStackTrace(System.err);
         } /* endcatch */
      } /* endfor */ 

      ch.cleanupDatabase(dbID);
      ch.closeDatabase(dbID);
   } /* endtry */
   catch (ConduitHandlerException e) {
      // Handle exceptions here.
      e.printStackTrace(System.err);
   } /* endcatch */
} // end-method

// --------------------------------------------------------------------------

/** Constructs a configuration panel for this jConduit.
  * @return a JPanel containing whatever configuration widgets this jConduit requires.
  */

protected JPanel constructConfigPanel() {
   return new JPanel();
} // end-method

// ==========================================================================

} // end-class
