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
// $Id: DLPRecordCSV.java,v 3.0001 2003/10/29 19:39:16 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util;

import java.io.*;
import org.jSyncManager.API.Protocol.Util.StdApps.*;


// ==========================================================================

/**
 * A container for the CSV representation of the DLPRecord.
 *
 * @see org.jSyncManager.API.Protocol.Util.JSCSVDocument
 * @see DLPRecord
 * @see <A HREF="http://www.w3.org/DOM/2000/12/dom2-javadoc/org/w3c/dom/Document.html">org.w3c.dom.Document</A>
 * @see <A HREF="http://www.w3.org/DOM/2000/12/dom2-javadoc/org/w3c/dom/NamedNodeMap.html">org.w3c.dom.NamedNodeMap</A>
 * @deprecated This class has been moved to the org.jSyncManager.API.Conduit.Tools package.
 * Please update your code to use this new package instead.
 *
 * @author David A. Bartmess &lt;dingodave@edingo.net&gt;
 * <br>Last modified by: $Author: yaztromo $ on $Date: 2003/10/29 19:39:16 $.
 * @version $Revision: 3.0001 $
 */
public class DLPRecordCSV extends JSCSVDocument {
    private transient DLPRecord record = null;

    /** Array of DLPRecord types for columns */
    private final static int dlprecordtypes[] = {
        JSCSVCell.INT,
        JSCSVCell.CHAR,
        JSCSVCell.CHAR,
        JSCSVCell.BYTE,
        JSCSVCell.BYTE
    };

    /** Array of DLPRecord column titles */
    private final static String dlprecordtitles[] = {
        "DLPRecord_RecordID", 
        "DLPRecord_Index", 
        "DLPRecord_RecordSize", 
        "DLPRecord_Attributes", 
        "DLPRecord_Category"
    };

// ==========================================================================

/** Create new DLPRecordCSV with default name. */
public DLPRecordCSV()  {
   super();
} // end-constructor
    
// --------------------------------------------------------------------------

/** Create new DLPRecordCSV from given DLPRecord.
 * @param rec DLPRecord to be parsed into element.
 */
public DLPRecordCSV(DLPRecord rec)  {
   this.record = rec;
   insertRecord(record);
} // end-constructor
    
// --------------------------------------------------------------------------

/** Create new DLPRecordCSV from given java.io.File input.
 * @param document java.io.File object to be parsed into element.
 * @exception java.io.IOException
 */
public DLPRecordCSV(File document) throws java.io.IOException {
   super(document);
} // end-constructor

// --------------------------------------------------------------------------

/** Create new DLPRecordCSV from given InputStreamReader stream input.
 * @param inputfile InputStreamReader stream to be parsed into element.
 * @exception java.io.IOException
 */
public DLPRecordCSV(InputStreamReader inputfile) throws java.io.IOException {
   super(inputfile);
} // end-constructor

// ==========================================================================

/** Read document from an InputStreamReader stream and parse.
 * @param inputfile InputStreamReader to parse document from.
 * @exception IOException
 */
public void readDocument(InputStreamReader inputfile) throws java.io.IOException {
   super.readDocument(inputfile);
} // end-method

// --------------------------------------------------------------------------

/** Read document from the given row number.
 * @param row Row number to parse into DLPRecord.
 */
public void readDocument(int row) {
   record.setRecordID(((JSCSVCell)elementAt(row, 0)).unescapeInt());
   record.setIndex(((JSCSVCell)elementAt(row, 0)).unescapeChar());
   record.setRecordSize(((JSCSVCell)elementAt(row, 0)).unescapeChar());
   record.setAttributes(((JSCSVCell)elementAt(row, 0)).unescapeByte());
   record.setCategory(((JSCSVCell)elementAt(row, 0)).unescapeByte());
} // end-method

// --------------------------------------------------------------------------

/* Insert DLPRecord contents into document.
 * @param rec DLPRecord to be inserted.
 * @return int Number of columns in record.
 */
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

/** Insert DATATYPE_ROW into document from DLPRecordCSX.dlprecordtypes.
 * @param rec DLPRecord to be inserted.
 * @return int number of columns inserted.
 */
public int insertTypes(DLPRecord rec) {
   record = rec;
   int col = 0;

   for (int i = 0; i < dlprecordtypes.length; i++) {
      setElementAt(new JSCSVCell(dlprecordtypes[i]), DATATYPE_ROW, col++);
   }
   return col;
} // end-method

// --------------------------------------------------------------------------

/** Insert TITLE_ROW into document from DLPRecordCSX.dlprecordtitles.
 * @param rec DLPRecord to be inserted.
 * @return int number of columns inserted.
 */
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
