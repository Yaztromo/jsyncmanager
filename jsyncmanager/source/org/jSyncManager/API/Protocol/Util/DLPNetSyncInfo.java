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
// $Id: DLPNetSyncInfo.java,v 1.2 2004/07/14 04:31:14 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util;

import org.jSyncManager.API.Tools.UnsignedByte;
import java.io.Serializable;

// ==========================================================================

/** The Network Sync Information class.
  * This class is used to contains a handhelds network synchronization information.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2004/07/14 04:31:14 $.
  * @version $Revision: 1.2 $
  */

public class DLPNetSyncInfo implements Serializable {
   /** A flag to denote wethor or not LAN sync is enabled on the handheld.
     * Set to <b>true</b> if LANSync is enabled, <b>false</b> otherwise.
     */
   private boolean lanSyncEnabled = false;

   /** A field to store the LANSync hostname, if set.                */
   private String hostName = null;

   /** A field to store the LANSync host address, if set.            */
   private String hostIP = null;

   /** A field to store the LANSync netmask, if set.                 */
   private String netmask = null;

   /** A flag to denote wether or not the lanSyncEnabled field has been modified.
     * Set to <b>true</b> if it's been modified, <b>false</b> otherwise.
     */
   private boolean lanSyncEnabledModified = false;

   /** A flag to denote wether or not the hostName field has been modified.
     * Set to <b>true</b> if it's been modified, <b>false</b> otherwise.
     */
   private boolean hostNameModified = false;

   /** A flag to denote wether or not the hostIP field has been modified.
     * Set to <b>true</b> if it's been modified, <b>false</b> otherwise.
     */
   private boolean hostIPModified = false;

   /** A flag to denote wether or not the netMask field has been modified.
     * Set to <b>true</b> if it's been modified, <b>false</b> otherwise.
     */
   private boolean netmaskModified = false;

   private static final byte LAN_SYNC_ENABLED_MODIFIED_FLAG  = (byte)0x80;
   private static final byte HOST_NAME_MODIFIED_FLAG         = (byte)0x40;
   private static final byte HOST_IP_MODIFIED_FLAG           = (byte)0x20;
   private static final byte NETMASK_MODIFIED_FLAG           = (byte)0x10;

// ==========================================================================

/** Create a new, empty Net Sync Info object.
  * By default, all fields will be set to null.
  */
public DLPNetSyncInfo() {
   //noop
} // end-constructor

// --------------------------------------------------------------------------

/** Creates a new Net Sync Info object based on the byte array read from the handheld.
  * @param data the LANSync information as read from the handheld.
  */
public DLPNetSyncInfo(byte[] data) {
   int i=0;

   if (data[0]!=0) lanSyncEnabled = true;

   // Get the sizes of the appended Strings, including their null!
   i=18;   
   int hostNameSize = (int)UnsignedByte.unsignedBytes2Char(data[i++], data[i++]);
   int hostIPSize = (int)UnsignedByte.unsignedBytes2Char(data[i++], data[i++]);
   int netmaskSize = (int)UnsignedByte.unsignedBytes2Char(data[i++], data[i++]);

   // Get/set the strings themselves.
   if (hostNameSize!=0) {
      byte[] temp=new byte[hostNameSize];
      System.arraycopy(data, i, temp, 0, hostNameSize);
      hostName = new String(temp);
   } /* endif */

   if (hostIPSize!=0) {
      byte[] temp=new byte[hostIPSize];
      System.arraycopy(data, i, temp, 0, hostIPSize);
      hostIP = new String(temp);
   } /* endif */

   if (netmaskSize!=0) {
      byte[] temp=new byte[netmaskSize];
      System.arraycopy(data, i, temp, 0, netmaskSize);
      netmask = new String(temp);
   } /* endif */
} // end-constructor

// ==========================================================================

/** Gets the hostname for LANSync, or null if not set.
  * @return the hostname for LANSync, or null if not set.
  */
public String getHostName() {
   return hostName;
} // end-method

// --------------------------------------------------------------------------

/** Gets the host IP for LANSync, or null if not set.
  * @return the hostIP for LANSync, or null if not set.
  */
public String getHostIP() {
   return hostIP;
} // end-method

// --------------------------------------------------------------------------

/** Gets the netmask for LANSync, or null if not set.
  * @return the netmask for LANSync, or null if not set.
  */
public String getNetmask() {
   return netmask;
} // end-method

// --------------------------------------------------------------------------

/** Sets the hostname for LANSync.
  * @param host the hostname to use for LANSync.
  */
public void setHostName(String host) {
   hostName=host;
   hostNameModified=true;
} // end-method

// --------------------------------------------------------------------------

/** Sets the hostIP for LANSync.
  * @param ip the hostIP to use for LANSync.
  */
public void setHostIP(String ip) {
   hostIP=ip;
   hostIPModified=true;
} // end-method

// --------------------------------------------------------------------------

/** Sets the netmask for LANSync.
  * @param netmask the netmask to use for LANSync.
  */
public void setNetmask(String netmask) {
   this.netmask=netmask;
   netmaskModified=true;
} // end-method

// --------------------------------------------------------------------------

/** Tests to see if LANSync is enabled.
  * @return <b>true</b> if LANSync is enabled, <b>false</b> otherwise.
  */
public boolean isLANSyncEnabled() {
   return lanSyncEnabled;
} // end-method

// --------------------------------------------------------------------------

/** Sets the LANSync-enabled state.
  * @param state set to <b>true</b> if LANSync is to be enabled, <b>false</b> otherwise.
  */
public void setLANSyncEnabled(boolean state) {
   lanSyncEnabled=state;
   lanSyncEnabledModified=true;
} // end-method

// --------------------------------------------------------------------------

/** Converts this object to a series of bytes for writing to the handheld.
  * @return a series of bytes representing this object.
  */
public byte[] object2Bytes() {
   int size=22;
   if (hostName!=null) {
      size+=hostName.length();
      if (!hostName.endsWith("\0")) size+=1;
   } /* endif */

   if (hostIP!=null) {
      size+=hostIP.length();
      if (!hostIP.endsWith("\0")) size+=1;
   } /* endif */

   if (netmask!=null) {
      size+=netmask.length();
      if (!netmask.endsWith("\0")) size+=1;
   } /* endif */

   byte[] ret=new byte[size];
   int i=0;

   // Set the modification flags
   byte modFlags = 0;
   if (lanSyncEnabledModified) modFlags&=LAN_SYNC_ENABLED_MODIFIED_FLAG;
   if (hostNameModified) modFlags&=HOST_NAME_MODIFIED_FLAG;
   if (hostIPModified) modFlags&=HOST_IP_MODIFIED_FLAG;
   if (netmaskModified) modFlags&=NETMASK_MODIFIED_FLAG;

   ret[0]=modFlags;

   if (isLANSyncEnabled()) { 
      ret[1]=1;
   } else {
      ret[1]=0;
   } /* endif */

   for (i=2;i<18;i++) ret[i]=0;

   // Set the PC name size bytes
   ret[i++]=0;
   if (hostName==null) {
      ret[i++]=0;
   } else {
      ret[i++]=(byte)(hostName.length()+(hostName.endsWith("\0")?0:1));
   } /* endif */

   ret[i++]=0;
   if (hostIP==null) {
      ret[i++]=0;
   } else {
      ret[i++]=(byte)(hostIP.length()+(hostIP.endsWith("\0")?0:1));
   } /* endif */

   ret[i++]=0;
   if (netmask==null) {
      ret[i++]=0;
   } else {
      ret[i++]=(byte)(netmask.length()+(netmask.endsWith("\0")?0:1));
   } /* endif */

   // Now append the actual Strings, and their nulls if necessary.
   byte[] temp;
   
   if (hostName!=null) {
      temp=hostName.getBytes();
      System.arraycopy(temp, 0, ret, i, temp.length);
      i+=temp.length;
      if (!hostName.endsWith("\0")) ret[i++]=0;
   } /* endif */

   if (hostIP!=null) {
      temp=hostIP.getBytes();
      System.arraycopy(temp, 0, ret, i, temp.length);
      i+=temp.length;
      if (!hostIP.endsWith("\0")) ret[i++]=0;
   } /* endif */

   if (netmask!=null) {
      temp=netmask.getBytes();
      System.arraycopy(temp, 0, ret, i, temp.length);
      i+=temp.length;
      if (!netmask.endsWith("\0")) ret[i++]=0;
   } /* endif */

   return ret;
} // end-method

// ==========================================================================

} // end-class

