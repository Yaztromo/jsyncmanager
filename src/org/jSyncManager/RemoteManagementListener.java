package jSyncManager;

import java.rmi.*;

/** This interface defines the RMI Remote exposed methods for the 
  * jSyncManager Server.
  * @author Brad BARCLAY &lt;bbarclay@acm.org&gt;
  */

public interface RemoteManagementListener extends java.rmi.Remote {
/**
 * Informs the server to shutdown all operations.
 * @param the remote administration password.
 * @return a Boolean object representing the status of the request.
 * <b>true</b> == request accepted, <b>false</b> otherwise.
 * @exception java.rmi.RemoteException Any exception thrown while processing the request.
 */

Boolean stopServer(String password) throws java.rmi.RemoteException;
}
