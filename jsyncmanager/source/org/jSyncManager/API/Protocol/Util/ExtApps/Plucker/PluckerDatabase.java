// --------------------------------------------------------------------------
// The jSyncManager Project -- Source File.
// Copyright (c) 1998 - 2004 Brad BARCLAY <bbarclay@jsyncmanager.org>
// --------------------------------------------------------------------------
// OSI Certified Open Source Software
// --------------------------------------------------------------------------
//
// This library is free software; you can redistribute it and/or modify it
// under the terms of the GNU Lesser General Public License as published 
// by the Free Software Foundation; either version 2.1 of the License, or 
// (at your option) any later version.
//
// This library is distributed in the hope that it will be useful, but
// WITHOUT ANY WARRANTY; without even the implied warranty of 
// MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU 
// Lesser General Public License for more details.
//
// You should have received a copy of the GNU Lesser General Public 
// License along with this library; if not, write to the Free Software
// Foundation, Inc., 59 Temple Place, Suite 330, Boston, MA 02111-1307 USA
//
// --------------------------------------------------------------------------
// $Id: PluckerMetadataRecord.java,v 1.2 2004/11/28 04:49:13 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util.ExtApps.Plucker;

import org.jSyncManager.API.Protocol.Util.*;
import org.jSyncManager.API.Protocol.Util.ParseException;
import org.jSyncManager.API.Tools.UnsignedByte;

import java.net.*;
import java.util.Vector;

// ==========================================================================

/** 
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2004/11/28 04:49:13 $.
  * @version $Revision: 1.2 $
  */

public class PluckerDatabase extends DLPDatabase {

// ==========================================================================

/** PluckerDatabase constructor.
  * @param dlpdatabaseinfo DLPDatabaseInfo block.
  */
public PluckerDatabase(DLPDatabaseInfo info) {
   super(false, info);
} // end-constructor

// --------------------------------------------------------------------------

public PluckerDatabase(DLPDatabase db) throws ParseException {
   setIsResourceDB(db.isResourceDB());
   setDatabaseInfo(db.getDatabaseInfo());
   
   setApplicationBlock(new PluckerAppBlock(db.getApplicationBlock()));

   // Parse all of the data elements.
   Vector v = new Vector();
   
   // The first record should always be the index record
   PluckerIndexRecord index = new PluckerIndexRecord((DLPRecord)db.getElement(0));
   v.addElement(index);
   
   // Parse the rest of the records accordingly
   for(int j=1;j<db.getElements();j++) {
      try {
         PluckerAbstractDataRecord tmp = parseRecord((DLPRecord)db.getElement(j), index);
         if (tmp==null) continue;
         else v.addElement(tmp);
      } catch (ParseException e) {
         //System.out.println(e);
         //e.printStackTrace(System.err);
         v.addElement(null);
         continue;
      } // end-catch
   } // end-for
   
   // Now use our new vector as our data vector.
   this.data = v;
   
   // Done!
} // end-constructor

// --------------------------------------------------------------------------

public PluckerDatabase(URL home, int depth) {

} // end-constructor

// ==========================================================================

private static PluckerAbstractDataRecord parseRecord(DLPRecord rec, PluckerIndexRecord index) throws ParseException {
   // Index 6 has the record type identifier
   switch (rec.getData()[6]) {
      case PluckerAbstractDataRecord.DATATYPE_PHTML:
      case PluckerAbstractDataRecord.DATATYPE_PHTML_COMPRESSED:
         return new PluckerTextRecord(rec, index);
      case PluckerAbstractDataRecord.DATATYPE_TBMP:
      case PluckerAbstractDataRecord.DATATYPE_TBMP_COMPRESSED:
         return new PluckerImageRecord(rec, index);
      case PluckerAbstractDataRecord.DATATYPE_MAILTO:
         return new PluckerMailtoRecord(rec, index);
      case PluckerAbstractDataRecord.DATATYPE_LINK_INDEX:
         return new PluckerURLHandlerRecord(rec, index);
      case PluckerAbstractDataRecord.DATATYPE_LINKS:
      case PluckerAbstractDataRecord.DATATYPE_LINKS_COMPRESSED:
         return new PluckerURLDataRecord(rec, index);
      case PluckerAbstractDataRecord.DATATYPE_BOOKMARKS:
         return new PluckerExternalBookmarkRecord(rec, index);
      case PluckerAbstractDataRecord.DATATYPE_CATEGORY:
         return new PluckerDefaultCategoryRecord(rec, index);
      case PluckerAbstractDataRecord.DATATYPE_METADATA:
         return new PluckerMetadataRecord(rec, index);
      case PluckerAbstractDataRecord.DATATYPE_TABLE:
      case PluckerAbstractDataRecord.DATATYPE_TABLE_COMPRESSED:
         return new PluckerTableDataRecord(rec, index);
      case PluckerAbstractDataRecord.DATATYPE_STYLE_SHEET:
      case PluckerAbstractDataRecord.DATATYPE_FONT_PAGE:
      default:
         System.err.println("Attempted to parse an unknown/unimplemented record type: "+rec.getData()[6]);
   } // end-switch
   
   return null;
} // end-method

// --------------------------------------------------------------------------

public static void main(String args[]) throws Exception {
   if (args==null || args.length==0) {
      System.err.println("Syntax: <plucker PDB filename>");
      System.exit(1);
   } // end-method
   
   String filename = args[0];
   
   System.out.print("*** Importing database.....................");

   DLPDatabase originalDB = null;
   try {
      originalDB = DLPDatabase.importFromFile(filename);
   } catch (Exception e) {
      System.out.println("failed!");
      e.printStackTrace(System.err);
      System.exit(1);
   } // end-catch
   System.out.println("passed! (Contains "+originalDB.getElements()+" records)");

   System.out.print("*** Parsing Database.......................");
   
   PluckerDatabase pluckerDB = null;
   try {
      pluckerDB = new PluckerDatabase(originalDB);
   } catch (Exception e) {
      System.out.println("failed!");
      e.printStackTrace(System.err);
      System.exit(1);
   } // end-catch
   System.out.println("passed! (Contains "+pluckerDB.getElements()+" records)");

   System.out.println("*** Comparing App Blocks:");
   System.out.print("      Comparing data sizes.................");

   byte[] originalAB = (originalDB.getApplicationBlock()).getData();
   byte[] pluckerAB = (pluckerDB.getApplicationBlock()).getData();
   
   if(originalAB.length == pluckerAB.length) {
      System.out.println("passed!");
      
      // Now test that the data matches
      System.out.print("      Comparing data blocks................");

      boolean match = true;
      for(int j=0;j<originalAB.length;j++) {
         if(originalAB[j]!=pluckerAB[j]) {
            // Records mismatch!
            match = false;
            break;
         } // end-if
      } // end-for
      
      if(match) System.out.println("passed!");
      else { 
         System.out.println("failed!");
      } // end-if
   } else {
      System.out.println("failed!");
   } // end-if
   

   System.out.println("*** Comparing records:");
   
   for(int i=0;i<originalDB.getElements();i++) {
      System.out.println("   Comparing records "+i+":");
      System.out.print("      Comparing data sizes.................");

      if(pluckerDB.getElement(i)==null) {
         System.out.println("skipping (Plucker record wasn't parsed successfully)");
         continue;
      } // end-if

      byte[] originalData = ((DLPRecord)originalDB.getElement(i)).getData();
      byte[] pluckerData = ((DLPRecord)pluckerDB.getElement(i)).getData();
      
      if(originalData.length == pluckerData.length || 
         (originalData.length == pluckerData.length-1 &&
          pluckerData[pluckerData.length-1]==(byte)0)) {
         System.out.println("passed!");
         
         // Now test that the data matches
         System.out.print("      Comparing data blocks................");

         boolean match = true;
         for(int j=0;j<originalData.length;j++) {
            if(originalData[j]!=pluckerData[j]) {
               // Records mismatch!
               match = false;
               break;
            } // end-if
         } // end-for
         
         if(match) System.out.println("passed!");
         else { 
            System.out.println("failed!");
         } // end-if
      } else {
         System.out.println("failed! (o = "+originalData.length+", p = "+pluckerData.length+")");
      } // end-if
   } // end-for
   

} // end-method

// ==========================================================================

} // end-class
