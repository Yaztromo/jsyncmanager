package jSyncManager.Threads;

import java.awt.*;
import jSyncManager.GUIParts.*;
import jSyncManager.Conduit.*;
import jSyncManager.Protocol.Util.*;

/**
 * An interface to be implemented by classes that wish to implement
 * Synchronizer callback functionality.
 * @author: Brad BARCLAY &lt;bbarclay@acm.org&gt;
 */

public interface SynchronizerListener {
/**
 * Insert the method's description here.
 * Creation date: (04/03/00 5:58:10 PM)
 */
void endOfSync(Synchronizer s);
/**
 * Insert the method's description here.
 * Creation date: (04/03/00 8:10:20 PM)
 * @return java.util.Vector
 */
java.util.Vector getConduits(Synchronizer s);
/**
 * Insert the method's description here.
 * Creation date: (05/03/00 4:00:46 AM)
 * @return com.ibm.jSyncManager.Conduit.DefaultConduit
 */
DefaultConduit getDefaultConduit(Synchronizer s);
/**
 * Insert the method's description here.
 * Creation date: (04/03/00 2:03:45 AM)
 * @return java.util.ResourceBundle
 */
java.util.ListResourceBundle getLanguageBundle();
/**
 * Insert the method's description here.
 * Creation date: (04/03/00 8:03:12 PM)
 * @return com.ibm.jSyncManager.Protocol.Util.DLPUserInfo
 */
DLPUserInfo getNewUserInfo(Synchronizer s);
/**
 * Insert the method's description here.
 * Creation date: (04/03/00 2:15:04 AM)
 * @return int
 */
int getSyncType(Synchronizer s);
/**
 * Insert the method's description here.
 * Creation date: (04/03/00 7:59:07 PM)
 */
void midSync(Synchronizer s);
/**
 * Insert the method's description here.
 * Creation date: (04/03/00 6:34:24 PM)
 * @param userInfo com.ibm.jSyncManager.Protocol.Util.DLPUserInfo
 */
void processUser(DLPUserInfo userInfo, Synchronizer s);
/**
 * Insert the method's description here.
 * Creation date: (04/03/00 5:57:57 PM)
 */
void startOfSync(Synchronizer s);
/**
 * Insert the method's description here.
 * Creation date: (04/03/00 8:11:27 PM)
 * @return boolean
 */
boolean useTimeSync(Synchronizer s);
/**
 * Insert the method's description here.
 * Creation date: (04/03/00 2:09:48 AM)
 * @return boolean
 * @param userID int
 */
boolean validateUser(int userID, Synchronizer s);
}
