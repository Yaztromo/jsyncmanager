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
// $Id: FotoReader.java,v 1.2 2004/07/14 04:31:15 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.Conduit.FotoReader;

import org.jSyncManager.API.Conduit.*;
import org.jSyncManager.API.Threads.Synchronizer;
import org.jSyncManager.API.Protocol.Util.*;
import org.jSyncManager.API.Protocol.NotConnectedException;
import javax.swing.*;
import java.util.*;
import java.io.*;

// ==========================================================================

/** A jConduit for reading and saving images taken by the handhelds camera.
  * This jConduit works with the Photo app built into some handhelds such as
  * the Zire 71.  It will read each photograph present, decode it, and then save it to
  * local storage for viewing and/or manipulation in the users favorite program.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2004/07/14 04:31:15 $.
  * @version $Revision: 1.2 $
  */

public class FotoReader extends AbstractConduit {
   private String savePath = null;

// ==========================================================================

public FotoReader() {
   super();
   savePath = Synchronizer.getHomeDirectory()+java.io.File.separator+"Photos";
} // end-constructor

// ==========================================================================

protected JPanel constructConfigPanel() {
   return null;   
} // end-method

// --------------------------------------------------------------------------

protected String getResourceBundleName() {
   return "org.jSyncManager.Conduit.Resources.Text.FotoReaderResources";
} // end-method

// --------------------------------------------------------------------------

public void startSync(ConduitHandler conduitHandler, DLPUserInfo user) throws NotConnectedException {
   // Find all of the record databases with the creator "Foto" and a name ending with ".jpg".
   File saveDir = new File(savePath);
   if (!saveDir.exists()) saveDir.mkdirs();

   try {
      Vector foundDBNames = new Vector();
      Vector dbs = conduitHandler.getDatabaseInfoList();

      for (int i=0;i<dbs.size();i++) {
         DLPDatabaseInfo temp = (DLPDatabaseInfo)dbs.elementAt(i);
         if (temp.getCreatorID().equals("Foto") && temp.getName().endsWith(".jpg") && temp.checkMiscFlag(DLPDatabaseInfo.RAM_BASED)) {
            // Flag this database for processing
            foundDBNames.addElement(temp.getName());
         } /* endif */
      } /* endfor */

      for (int i=0;i<foundDBNames.size();i++) {
         try {
            conduitHandler.postToLog(getConduitResourceBundle().getString("fotoreader.saving")+" "+(String)foundDBNames.elementAt(i));
            processDB(conduitHandler.readDatabase((String)foundDBNames.elementAt(i)));
         } /* endtry */
         catch (IOException ioe) {
            conduitHandler.postToLog(ioe.toString());
         } /* endcatch */
      } /* endfor */

   } /* endtry */
   catch (ConduitHandlerException che) {
      conduitHandler.postToLog("FotoReader caught exception:\n"+che);
   } /* endcatch */
} // end-method

// --------------------------------------------------------------------------

private void processDB(DLPDatabase db) throws IOException, FileNotFoundException {
   if (db==null) return;
   int numRecs = db.getElements();
   
   FileOutputStream fos = new FileOutputStream(savePath+java.io.File.separator+db.getDatabaseInfo().getName());

   for (int i=0;i<numRecs;i++) {
      byte[] data=((DLPRecord)db.getElement(i)).getData();
      if (data.length<=8) continue;
      fos.write(data, 8, data.length-8);
   } /* endfor */

   fos.close();
} // end-method

// ==========================================================================

} // end-method

