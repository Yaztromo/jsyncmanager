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
// $Id: DateBookDBCSV.java,v 3.0001 2003/10/29 19:39:16 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util.StdApps;

import java.io.*;
import java.util.GregorianCalendar;
import org.jSyncManager.API.Protocol.Util.JSCSVCell;
import org.jSyncManager.API.Protocol.Util.DLPRecordCSV;
import org.jSyncManager.API.Protocol.Util.StdApps.*;

// ==========================================================================

/** This is a synchronization JConduit for a CSV document from the DateBookDB database.
 * <p>
 * The records are repeated in the case of the record.hasExceptions(), because
 * the CSV document cannot be more than 2-dimensional. Therefore, the complete
 * record is repeated for each exception.
 * <p>
 * When the document is read into the DateBookCSV object, a check is made on the
 * next record through the exceptionno column, to see if the next record should
 * be included as an exception within the first record of its type. If the
 * exceptionno column is 0, a new record is begun.
 *
 * @see org.jSyncManager.API.Protocol.Util.JSCSVCell
 * @see org.jSyncManager.API.Protocol.Util.JSCSVDocument
 * @see org.jSyncManager.API.Protocol.Util.DLPRecordCSV
 * @deprecated This class has been moved to the org.jSyncManager.API.Conduit.Tools package.
 * Please update your code to use this new package instead.
 *
 * @author David A. Bartmess &lt;dingodave@edingo.net&gt;
 * <br>Last modified by: $Author: yaztromo $ on $Date: 2003/10/29 19:39:16 $.
 * @version $Revision: 3.0001 $
 */
public class DateBookDBCSV extends DLPRecordCSV {
    /** Name of CSV record type. */
    public static String CSVNAME = "jSyncManagerDateBookDB";
    /** Transient copy of DateBookRecord input. */
    public transient DateBookRecord record = null;
    
    /** Type list for a row for this database record type */
    private final static int typelist[] = {
        JSCSVCell.STRING,
        JSCSVCell.STRING,
        JSCSVCell.DATE,
        JSCSVCell.DATE,
        JSCSVCell.BYTE,
        JSCSVCell.BYTE,
        JSCSVCell.BYTE,
        JSCSVCell.DATE,
        JSCSVCell.BYTE,
        JSCSVCell.BYTE,
        JSCSVCell.BYTE,
        JSCSVCell.BOOLEAN,
        JSCSVCell.DATE
    };
    
    /** Title list for a row for this database record type */
    private static String titles[] = {
        "note",
        "description",
        "starttime",
        "endtime",
        "alarmunittype",
        "alarmadvance",
        "repeattype",
        "repeatenddate",
        "repeatfrequency",
        "repeaton",
        "repeatstartofweek",
        "hasexceptions",
        "exceptionentry"
    };
    
    // ==========================================================================
    
    /** Create new default, empty DateBookDBCSV
     */
    public DateBookDBCSV()  {
        super();
    } // end-constructor
    
    // --------------------------------------------------------------------------
    
    /** Create new DateBookDBCSV with DateBookRecord input.
     * @param rec DateBookRecord
     */
    public DateBookDBCSV(DateBookRecord rec)  {
        this.record = rec;
    } // end-constructor
    
    // --------------------------------------------------------------------------
    
    /** Create new DateBookDBSCSV from File document.
     * @param document File input.
     * @exception IOException IOException thrown.
     */
    public DateBookDBCSV(File document) throws java.io.IOException {
        super(document);
    } // end-constructor
    
    // --------------------------------------------------------------------------
    
    /** Create new DateBookDBCSV with InputStreamReader stream input.
     * @exception IOException IOException thrown.
     * @param inputfile InputStreamReader input stream.
     */
    public DateBookDBCSV(InputStreamReader inputfile) throws java.io.IOException {
        super(inputfile);
        readDocument(inputfile);
    } // end-constructor
    
    // ==========================================================================
    
    /** Insert column data types.
     * @param rec DateBookRecord input.
     * @return Number of columns in the record.
     */
    public int insertTypes(DateBookRecord rec) {
        record = rec;
        int col = 0;
        
        col = super.insertTypes(this.record);
        
        for (int i = 0; i < typelist.length; i++) {
            setElementAt(new JSCSVCell(typelist[i]), DATATYPE_ROW, col++);
        }
        return col;
    } // end-method
    
    // --------------------------------------------------------------------------
    
    /** Insert titles columns from the DateBookRecord.
     * @param rec DateBookRecord input.
     * @return Number of columns in the record.
     */
    public int insertTitles(DateBookRecord rec) {
        record = rec;
        int col = 0;
        
        col = super.insertTitles(this.record);
        
        for (int i = 0; i < titles.length; i++) {
            setElementAt(new JSCSVCell(titles[i]), TITLE_ROW, col++);
        }
        
        return col;
    } // end-method
    
    // --------------------------------------------------------------------------
    
    /** Insert record into the CSV document.
     * @param rec DateBookRecord input.
     */
    public void insertRecord(DateBookRecord rec) {
        this.record = rec;
        int col = 0;
        
        insertTitles(record);
        insertTypes(record);
        
        int row = getDocument().size();
        
        // Insert DLPRecord
        col = super.insertRecord(this.record);
        
        if (record.getNote() != null && record.getNote().length() != 0) {
            setElementAt(new JSCSVCell(record.getNote()), row, col++);
        }
        if (record.getDescription() != null && record.getDescription().length() != 0) {
            setElementAt(new JSCSVCell(record.getDescription()), row, col++);
        }
        
        DateBookRecordEntry tmp = record.getFirstEntry();
        if (record.getFirstEntry() != null) {
            setElementAt(new JSCSVCell((GregorianCalendar)tmp.getStartTime()), row, col++);
            setElementAt(new JSCSVCell((GregorianCalendar)tmp.getEndTime()), row, col++);
            setElementAt(new JSCSVCell(tmp.getApptFlags()), row, col++);
            if (tmp.hasAlarmSet()) {
                setElementAt(new JSCSVCell(tmp.getAlarmUnitType()), row, col++);
                setElementAt(new JSCSVCell(tmp.getAlarmAdvance()), row, col++);
            } else {
                setElementAt(new JSCSVCell(""), row, col++);
                setElementAt(new JSCSVCell(""), row, col++);
            }
            if (tmp.isRepeating()) {
                setElementAt(new JSCSVCell(tmp.getRepeatType()), row, col++);
                setElementAt(new JSCSVCell((GregorianCalendar)tmp.getRepeatEndDate()), row, col++);
                setElementAt(new JSCSVCell(tmp.getRepeatFrequency()), row, col++);
                setElementAt(new JSCSVCell(tmp.getRepeatOn()), row, col++);
                setElementAt(new JSCSVCell(tmp.getRepeatStartOfWeek()), row, col++);
                if (tmp.hasExceptionList()) {
                    int excno = 0;
                    for (; excno < tmp.getExceptionEntryCount(); excno++) {
                        if (excno != 0) {
                            for (int newrowcolumn = 0; newrowcolumn < col; newrowcolumn++) {
                                setElementAt(getCell(row,  col), row + excno, newrowcolumn);
                            }
                        }
                        setElementAt(new JSCSVCell((GregorianCalendar)tmp.getExceptionEntry(excno)), row + excno, col);
                    }
                    col++;
                } else {
                    setElementAt(new JSCSVCell(""), row, col++);
                }
            } else {
                setElementAt(new JSCSVCell(""), row, col++);
                setElementAt(new JSCSVCell(""), row, col++);
                setElementAt(new JSCSVCell(""), row, col++);
                setElementAt(new JSCSVCell(""), row, col++);
                setElementAt(new JSCSVCell(""), row, col++);
                setElementAt(new JSCSVCell(""), row, col++);
            }
        }
    } // end-method
    
    // --------------------------------------------------------------------------
    
    /** Read JSCSVDocument document contents into the CSV document.
     * @param inputfile InputStreamReader stream input.
     * @exception IOException IOException thrown.
     */
    public void readDocument(InputStreamReader inputfile) throws java.io.IOException {
        super.readDocument(inputfile);
    } // end-method
    
    // ==========================================================================
    
} // end-class

