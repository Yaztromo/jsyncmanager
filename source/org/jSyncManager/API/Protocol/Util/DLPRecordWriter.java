/*
 * DLPRecordOutputStream.java
 *
 * Created on December 18, 2002, 9:18 PM
 */

package org.jSyncManager.API.Protocol.Util;

import java.io.*;
import org.jSyncManager.API.Protocol.Util.DLPRecord;

/**
 *
 * @author  dingodave
 */
public class DLPRecordWriter extends Writer {
    
    private transient java.io.OutputStreamWriter os = null;
    private transient DLPRecord dlprecord = null;
    
    /** Creates a new instance of DLPRecordOutputStream */
    public DLPRecordWriter() {
    }
    
    /** Creates a new instance of DLPRecordOutputStream */
    public DLPRecordWriter(OutputStreamWriter out) {
        os = out;
    }
    
    /** Creates a new instance of DLPRecordOutputStream */
    public DLPRecordWriter(DLPRecord dlprec, OutputStreamWriter out) {
        this(out);
        dlprecord = dlprec;
    }
    
    public void close() throws java.io.IOException {
        if (os != null) {
            flush();
            os.close();
        }
    }
    
    public void flush() throws java.io.IOException {
        if (os != null) {
            os.flush();
        }
    }
    
    public String toString() {
        return super.toString() + ":DLPRecordOutputStream: " + (dlprecord != null ? dlprecord.toString() : "");
    }
    
    public void write(char[] values) throws java.io.IOException {
        if (os != null) {
            os.write(values, 0, values.length);
        }
    }
    
    public void write(int param) throws java.io.IOException {
        if (os != null) {
            os.write(param);
        }
    }
    
    /** Write a portion of an array of characters.
     *
     * @param  cbuf  Array of characters
     * @param  off   Offset from which to start writing characters
     * @param  len   Number of characters to write
     *
     * @exception  IOException  If an I/O error occurs
     *
     */
    public void write(char[] values, int offset, int length) throws java.io.IOException {
        if (length < 0 || values.length < (length + offset)) {
            throw(new IndexOutOfBoundsException("DLPRecordOutputStream.write(byte[], int, int)"));
        }
        if (os != null) {
            os.write(values, offset, length);
        }
    }
    
    public void write(StringBuffer buff) throws java.io.IOException {
        for (int i = 0; i < buff.length(); i++)
        {
            getOs().write(buff.charAt(i));
        }
    }
    
    public void write(String buff) throws java.io.IOException {
        getOs().write(buff);
    }
    
    /** Getter for property dlprecord.
     * @return Value of property dlprecord.
     *
     */
    public org.jSyncManager.API.Protocol.Util.DLPRecord getRecord() {
        return dlprecord;
    }
    
    /** Setter for property dlprecord.
     * @param dlprecord New value of property dlprecord.
     *
     */
    public void setRecord(org.jSyncManager.API.Protocol.Util.DLPRecord dlprecord) throws java.io.IOException  {
        this.dlprecord = dlprecord;
    }
    
    /** Getter for property os.
     * @return Value of property os.
     *
     */
    public java.io.OutputStreamWriter getOs() {
        return os;
    }
    
    /** Setter for property os.
     * @param os New value of property os.
     *
     */
    public void setOs(java.io.OutputStreamWriter os) {
        this.os = os;
    }
}
