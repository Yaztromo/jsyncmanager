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
// $Id: MailDBCSV.java,v 3.0001 2003/10/29 19:39:16 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util.StdApps;

import java.io.*;
import org.jSyncManager.API.Protocol.Util.JSCSVCell;
import org.jSyncManager.API.Protocol.Util.DLPRecordCSV;
import org.jSyncManager.API.Protocol.Util.StdApps.*;

// ==========================================================================

/** This is a synchronization JConduit for a CSV document from the MailDB database.
 * <p>
 * Each "cell" in the record will be a double-quoted String, escaped if necessary.
 * <p>
 * The output CSV document will be headed by a row containing the data type indicators,
 * and possibly a title name row.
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
public class MailDBCSV extends DLPRecordCSV {
    /** org.w3c.dom.Document document */
    public static String CSVNAME = "jSyncManagerMailDB";
    public transient MailRecord record = null;
    
    /** Type list for a row for this database record type */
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
    
    /** Title list for a row for this database record type */
    private static String titles[] = {
        "datetime",
        "flags",
        "subject",
        "from",
        "to",
        "cc",
        "bcc",
        "replyto",
        "sentto",
        "message"
    };
    
    // ==========================================================================
    
    /** Create new default, empty MailDBCSV
     */
    public MailDBCSV()  {
        super();
    } // end-constructor
    
    // --------------------------------------------------------------------------
    
    /** Create new MailDBCSV with given MailRecord.
     * @param rec MailRecord to be parsed into MailDBCSV instance.
     */
    public MailDBCSV(MailRecord rec)  {
        this.record = rec;
    } // end-constructor
    
    // --------------------------------------------------------------------------
    
    /** Create new MailDBCSV from File.
     * @param document CSV Document file
     * @exception IOException IOException thrown
     */
    public MailDBCSV(File document) throws java.io.IOException {
        super(document);
    } // end-constructor
    
    // --------------------------------------------------------------------------
    
    /** Create new MailDBCSV with InputStreamReader stream input.
     * @param inputfile InputStreamReader input
     * @exception IOException IOException thrown
     */
    public MailDBCSV(InputStreamReader inputfile) throws java.io.IOException {
        super(inputfile);
        readDocument(inputfile);
    } // end-constructor
    
    // ==========================================================================
    
    /** Insert column types from input MailRecord for CSV conversion and output.
     * @param rec MailRecord input
     * @return Number of columns in record
     */
    public int insertTypes(MailRecord rec) {
        record = rec;
        int col = 0;
        
        col = super.insertTypes(this.record);
        
        for (int i = 0; i < typelist.length; i++) {
            setElementAt(new JSCSVCell(typelist[i]), DATATYPE_ROW, col++);
        }
        return col;
    } // end-method
    
    // --------------------------------------------------------------------------
    
    /** Insert title row into document
     * @param rec MailRecord
     * @return Number of columns in titles
     */
    public int insertTitles(MailRecord rec) {
        record = rec;
        int col = 0;
        
        col = super.insertTitles(this.record);
        
        for (int i = 0; i < titles.length; i++) {
            setElementAt(new JSCSVCell(titles[i]), TITLE_ROW, col++);
        }
        
        return col;
    } // end-method
    
    // --------------------------------------------------------------------------
    
    /** Insert record into CSV row
     * @param rec MailRecord
     */
    public void insertRecord(MailRecord rec) {
        this.record = rec;
        int col = 0;
        
        insertTitles(record);
        insertTypes(record);
        
        int row = getDocument().size();
        
        // Insert DLPRecord
        col = super.insertRecord(this.record);
        
        setElementAt(new JSCSVCell((java.util.GregorianCalendar)record.getTime()), row, col++);
        setElementAt(new JSCSVCell(record.getFlags()), row, col++);
        if (record.getSubject() != null) {
            setElementAt(new JSCSVCell(record.getSubject()), row, col++);
        }
        if (record.getFrom() != null) {
            setElementAt(new JSCSVCell(record.getFrom()), row, col++);
        } else {
            setElementAt(new JSCSVCell(""), row, col++);
        }
        if (record.getTo() != null) {
            setElementAt(new JSCSVCell(record.getTo()), row, col++);
        } else {
            setElementAt(new JSCSVCell(""), row, col++);
        }
        if (record.getCC() != null) {
            setElementAt(new JSCSVCell(record.getCC()), row, col++);
        } else {
            setElementAt(new JSCSVCell(""), row, col++);
        }
        if (record.getBCC() != null) {
            setElementAt(new JSCSVCell(record.getBCC()), row, col++);
        } else {
            setElementAt(new JSCSVCell(""), row, col++);
        }
        if (record.getReplyTo() != null) {
            setElementAt(new JSCSVCell(record.getReplyTo()), row, col++);
        } else {
            setElementAt(new JSCSVCell(""), row, col++);
        }
        if (record.getSentTo() != null) {
            setElementAt(new JSCSVCell(record.getSentTo()), row, col++);
        } else {
            setElementAt(new JSCSVCell(""), row, col++);
        }
        setElementAt(new JSCSVCell(record.getMessageBody()), row, col++);
    } // end-method
    
    // --------------------------------------------------------------------------
    
    /** Read the InputStreadReader input and parse the contents into a JSCSVDocument document.
     * @param inputfile InputStreamReader
     * @exception IOException IOException
     */
    public void readDocument(InputStreamReader inputfile) throws java.io.IOException {
        super.readDocument(inputfile);
    } // end-method
    
    // ==========================================================================
    
} // end-class

