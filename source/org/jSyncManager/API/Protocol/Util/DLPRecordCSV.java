// --------------------------------------------------------------------------
// The jSyncManager Project -- Source File.
// Copyright (c) 1998 - 2003 Brad BARCLAY <bbarclay@jsyncmanager.org>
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
// $Id: DLPRecordCSV.java,v 1.5 2003/04/13 22:48:09 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util;

import java.io.*;
import org.jSyncManager.API.Protocol.Util.DLPRecord;
import org.jSyncManager.API.Protocol.Util.StdApps.*;


// ==========================================================================

/**
 * This is a scanner of the AddressDB DOM tree.
 *
 * @see <A HREF="http://www.w3.org/DOM/2000/12/dom2-javadoc/org/w3c/dom/Document.html">org.w3c.dom.Document</A>
 * @see JSCSVCell
 * @see <A HREF="http://www.w3.org/DOM/2000/12/dom2-javadoc/org/w3c/dom/NamedNodeMap.html">org.w3c.dom.NamedNodeMap</A>
 */
public class DLPRecordCSV extends org.jSyncManager.API.Protocol.Util.JSCSVDocument {
    private transient DLPRecord record = null;
    
    private final static int dlprecordtypes[] = {
        JSCSVCell.INT,
        JSCSVCell.CHAR,
        JSCSVCell.CHAR,
        JSCSVCell.BYTE,
        JSCSVCell.BYTE
    };

    private final static String dlprecordtitles[] = {
        "DLPRecord_RecordID", 
        "DLPRecord_Index", 
        "DLPRecord_RecordSize", 
        "DLPRecord_Attributes", 
        "DLPRecord_Category"
    };
    

// ==========================================================================

/** Create new AddressDBScanner with org.w3c.dom.Document. */
public DLPRecordCSV()  {
   super();
} // end-constructor
    
// --------------------------------------------------------------------------

/** Create new DLPRecordCSV with java.io.File. */
public DLPRecordCSV(DLPRecord rec)  {
   this.record = rec;
   insertRecord(record);
} // end-constructor
    
// --------------------------------------------------------------------------

/** Create new DLPRecordCSV with java.io.File. */
public DLPRecordCSV(File document) throws java.io.IOException {
   super(document);
} // end-constructor

// --------------------------------------------------------------------------

/** Create new AddressDBScanner with org.w3c.dom.Document. */
public DLPRecordCSV(InputStreamReader inputfile) throws java.io.IOException {
   super(inputfile);
} // end-constructor

// ==========================================================================

/** Scan through JSCSVDocument document. */
public void readDocument(InputStreamReader inputfile) throws java.io.IOException {
   super.readDocument(inputfile);
} // end-method

// --------------------------------------------------------------------------

/** Scan through CSV document. */
public void readDocument(int row) {
   record.setRecordID(((JSCSVCell)elementAt(row, 0)).unescapeInt());
   record.setIndex(((JSCSVCell)elementAt(row, 0)).unescapeChar());
   record.setRecordSize(((JSCSVCell)elementAt(row, 0)).unescapeChar());
   record.setAttributes(((JSCSVCell)elementAt(row, 0)).unescapeByte());
   record.setCategory(((JSCSVCell)elementAt(row, 0)).unescapeByte());
} // end-method

// --------------------------------------------------------------------------

public int insertRecord(DLPRecord rec) {
   record = rec;
   int col = 0;
   int row = getDocument().size();
   if (row <= 0) {
      insertTypes(record);
      row++;
      if (isShowtitles()) {
         insertTitles(record);
         row++;
      }
   }
        
   setElementAt(new JSCSVCell(record.getRecordID()), row, col++);
   setElementAt(new JSCSVCell(record.getIndex()), row, col++);
   setElementAt(new JSCSVCell(record.getRecordSize()), row, col++);
   setElementAt(new JSCSVCell(record.getAttributes()), row, col++);
   setElementAt(new JSCSVCell(record.getCategory()), row, col++);
        
   return col;
} // end-method

// --------------------------------------------------------------------------

public int insertTypes(DLPRecord rec) {
   record = rec;
   int col = 0;

   for (int i = 0; i < dlprecordtypes.length; i++) {
      setElementAt(new JSCSVCell(dlprecordtypes[i]), DATATYPE_ROW, col++);
   }
   return col;
} // end-method

// --------------------------------------------------------------------------

public int insertTitles(DLPRecord rec) {
   record = rec;
   int col = 0;
        
   for (int i = 0; i < dlprecordtitles.length; i++) {
      setElementAt(new JSCSVCell(dlprecordtitles[i]), TITLE_ROW, col++);
   }
        
   return col;
} // end-method

// ==========================================================================

} // end-class
