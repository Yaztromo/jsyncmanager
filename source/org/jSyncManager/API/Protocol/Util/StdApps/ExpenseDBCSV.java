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
// $Id: ExpenseDBCSV.java,v 1.5 2003/04/13 22:48:09 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util.StdApps;

import java.io.*;
import org.jSyncManager.API.Protocol.Util.JSCSVCell;
import org.jSyncManager.API.Protocol.Util.DLPRecordCSV;
import org.jSyncManager.API.Protocol.Util.StdApps.*;

// ==========================================================================

/**
 * This is a scanner of the ExpenseDB CSV tree.
 *
 * @see org.jSyncManager.API.Protocol.Util.JSCSVCell
 * @see org.jSyncManager.API.Protocol.Util.JSCSVDocument
 * @see org.jSyncManager.API.Protocol.Util.DLPRecordCSV
 *
 */
public class ExpenseDBCSV extends DLPRecordCSV {
   /** org.w3c.dom.Document document */
   public static String XMLNAME = "jSyncManagerExpenseDB";
   public transient ExpenseRecord record = null;
   private transient int phone_title_ctr = 0;
   private transient int phone_ctr = 0;
   private transient int custom_ctr = 0;

   private final static int typelist[] = {
      JSCSVCell.BYTE, 
      JSCSVCell.DATE, 
      JSCSVCell.BYTE, 
      JSCSVCell.BYTE, 
      JSCSVCell.FLOAT, 
      JSCSVCell.STRING, 
      JSCSVCell.STRING, 
      JSCSVCell.STRING
   };
    
   private static String titles[] = {
      "currencytype", 
      "expensedate", 
      "expensetype", 
      "paymenttype", 
      "expenseamount", 
      "attendees", 
      "expensecity", 
      "expensenote", 
      "expensevendor"    
   };

// ==========================================================================
    
/** Create new ExpenseDBScanner with org.w3c.dom.Document. */
public ExpenseDBCSV()  {
   super();
} // end-constructor

// --------------------------------------------------------------------------
    
/** Create new ExpenseDBScanner with org.w3c.dom.Document. */
public ExpenseDBCSV(ExpenseRecord rec)  {
   this.record = rec;
} // end-constructor

// --------------------------------------------------------------------------
    
/** Create new ExpenseDBScanner with org.w3c.dom.Document. */
public ExpenseDBCSV(File document) throws java.io.IOException {
   super(document);
} // end-constructor

// --------------------------------------------------------------------------
    
/** Create new ExpenseDBScanner with org.w3c.dom.Document. */
public ExpenseDBCSV(InputStreamReader inputfile) throws java.io.IOException {
   super(inputfile);
   readDocument(inputfile);
} // end-constructor

// ==========================================================================
    
public int insertTypes(ExpenseRecord rec) {
   record = rec;
   int col = 0;

   col = super.insertTypes(this.record);
        
   for (int i = 0; i < typelist.length; i++) {
      setElementAt(new JSCSVCell(typelist[i]), DATATYPE_ROW, col++);
   }
   return col;
} // end-method

// --------------------------------------------------------------------------
    
public int insertTitles(ExpenseRecord rec) {
   record = rec;
   int col = 0;
        
   col = super.insertTitles(this.record);

   for (int i = 0; i < titles.length; i++) {
      setElementAt(new JSCSVCell(titles[i]), TITLE_ROW, col++);
   }
        
   return col;
} // end-method

// --------------------------------------------------------------------------
    
public void insertRecord(ExpenseRecord rec) {
   this.record = rec;
   int col = 0;

   insertTitles(record);
   insertTypes(record);
        
   int row = getDocument().size();
        
   // Insert DLPRecord
   col = super.insertRecord(this.record);
        
   setElementAt(new JSCSVCell(record.getExpenseType()), row, col++);
   setElementAt(new JSCSVCell(record.getExpenseAmount()), row, col++);
   if (record.getExpenseAttendees() != null) {
      setElementAt(new JSCSVCell(record.getExpenseAttendees()), row, col++);
   } else {
      setElementAt(new JSCSVCell(""), row, col++);
   }
   if (record.getExpenseCity() != null) {
      setElementAt(new JSCSVCell(record.getExpenseCity()), row, col++);
   } else {
      setElementAt(new JSCSVCell(""), row, col++);
   }
   if (record.getExpenseNote() != null) {
      setElementAt(new JSCSVCell(record.getExpenseNote()), row, col++);
   } else {
      setElementAt(new JSCSVCell(""), row, col++);
   }
   if (record.getExpenseVendor() != null) {
      setElementAt(new JSCSVCell(record.getExpenseVendor()), row, col++);
   } else {
      setElementAt(new JSCSVCell(""), row, col++);
   }
   if (record.getExpenseDate() != null) {
      setElementAt(new JSCSVCell((java.util.GregorianCalendar)record.getExpenseDate()), row, col++);
   } else {
      setElementAt(new JSCSVCell(""), row, col++);
   }
   setElementAt(new JSCSVCell(record.getCurrencyType()), row, col++);
} // end-method

// --------------------------------------------------------------------------
    
/** Scan through JSCSVDocument document. */
public void readDocument(InputStreamReader inputfile) throws java.io.IOException {
   super.readDocument(inputfile);
} // end-method

// ==========================================================================

} // end-class

