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
// $Id$
// --------------------------------------------------------------------------

package org.jSyncManager.Tools;

import org.jSyncManager.API.Protocol.Util.*;

public class DatabaseInspector {
   
   public static void main(String[] args) {
      if (args==null || args.length==0) {
         System.err.println("The Database Inspector expects a PRC/PDB/PQA path and filename to function.\nPlease try again.");
         System.exit(1);
      } else {
         System.out.println("Trying to load: \""+args[0]+"\"...");
      } // end-if
      
      String filename = args[0];
      DLPDatabase db = null;
      
      try {
         db = DLPDatabase.importFromFile(filename);
      } catch (Exception e) {
         e.printStackTrace(System.err);
         System.exit(2);
      } // end-catch
      
      System.out.println("Opened database: \""+db.getDatabaseInfo().getName()+"\":\n");
      System.out.println(db.getDatabaseInfo().toString());
      System.out.println("  Number of records:  "+db.getElements()+"\n");
      System.out.println("\n");
      System.out.println(db.toString());
      
      System.exit(0);
   } // end-method
   
} // end-class
