/*
 * JSM_XMLOutputStream.java
 *
 * Created on December 18, 2002, 10:29 PM
 */

package org.jSyncManager.API.Protocol.Util;

import java.io.OutputStreamWriter;
import java.lang.StringBuffer;

/**
 *
 * @author  dingodave
 */
public class XMLWriter extends org.jSyncManager.API.Protocol.Util.DLPRecordWriter {
    private boolean headerwritten = false;
    private StringBuffer xmltrailer = null;
    
    /** Creates a new instance of DLPRecordOutputStream */
    public XMLWriter(OutputStreamWriter out) {
        setOs(out);
    }
    
    /** Getter for property dlprecord.
     * @return Value of property dlprecord.
     *
     */
    public org.jSyncManager.API.Protocol.Util.DLPRecord getRecord() {
        return super.getRecord();
    }
    
    /** Setter for property dlprecord.
     * @param dlprecord New value of property dlprecord.
     *
     */
    public void setRecord(org.jSyncManager.API.Protocol.Util.DLPRecord dlprecord) throws java.io.IOException {
        super.setRecord(dlprecord);
        if (!headerwritten) {
            write(getRecord().getXMLHeader());
            headerwritten = true;
            xmltrailer = getRecord().getXMLTrailer();
        }
    }
    
    public void close() throws java.io.IOException {
        write(xmltrailer);
        super.close();
    }
    
}
