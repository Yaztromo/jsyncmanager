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
// $Id: USBTransportInterface.java,v 3.3 2004/11/21 21:20:31 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Transport;

// ==========================================================================

/**
 * USBTransportInterface.java
 * USB Transport Class.
 * This class provides a bridge between the Java USB API
 * and the SLP Protocol class.
 * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
 * @author Last modified by: $Author: yaztromo $ on $Date: 2004/11/21 21:20:31 $.
 * @version $Revision: 3.3 $
 */

public abstract class USBTransportInterface extends SLPTransportInterface {

   /** The vendor ID for HandSpring devices.                */
	public static final int HANDSPRING_VENDOR_ID = 0x082d;

   /** The vendor ID for Palm devices.                      */
	public static final int PALM_VENDOR_ID = 0x0830;

   /** The vendor ID for Sony Clie devices.                 */
	public static final int CLIE_VENDOR_ID = 0x054c;

   /** The vendor ID for Samsung devices.                   */
	public static final int SAMSUNG_VENDOR_ID = 0x04E8;

   /** The Handspring Visor Device ID.                      */
	public static final int HANDSPRING_VISOR_ID = 0x0100;
   /** The Handspring Treo Device ID.                       */
	public static final int HANDSPRING_TREO_ID = 0x0200;
   /** The PalmOne Treo 600 Device ID.                      */
   public static final int PALM_TREO_600_ID = 0x0300;

   /** The Palm m500 Device ID.                             */
	public static final int PALM_M500_ID = 0x0001;
   /** The Palm m505 Device ID.                             */
	public static final int PALM_M505_ID = 0x0002;
   /** The Palm m515 Device ID.                             */
	public static final int PALM_M515_ID = 0x0003;
   /** The Palm i705 Device ID.                             */
	public static final int PALM_I705_ID = 0x0020;
   /** The Palm m100 Device ID.                             */
	public static final int PALM_M100_ID = 0x0080;
   /** The Palm m125 Device ID.                             */
	public static final int PALM_M125_ID = 0x0040;
   /** The Palm m130 Device ID.                             */
	public static final int PALM_M130_ID = 0x0050;
   /** The Palm Tungsten T Device ID.                       */
	public static final int PALM_TUNGSTEN_T_ID = 0x0060;
   /** The Palm Tungsten Z Device ID.                       */
	public static final int PALM_TUNGSTEN_Z_ID = 0x0031;
   /** The Palm Zire Device ID.                             */
	public static final int PALM_ZIRE_ID = 0x0070;
   /** The Palm Tungsten T5 Device ID.                      */
	public static final int PALM_TUNGSTEN_T5_ID = 0x0061;


   /** The Sony Clie 3.5 Device ID.                         */
	public static final int SONY_CLIE_3_5_ID = 0x0038;
   /** The Sony Clie 4.0 Device ID.                         */
	public static final int SONY_CLIE_4_0_ID = 0x0066;
   /** The Sony Clie s360 Device ID.                        */
	public static final int SONY_CLIE_S360_ID = 0x0095;
   /** The Sony Clie 4.1 Device ID.                         */
	public static final int SONY_CLIE_4_1_ID = 0x009A;
   /** The Sony Clie NX60 Device ID.                        */
	public static final int SONY_CLIE_NX60_ID = 0x00DA;
   /** The Sony Clie NZ90V Device ID.                       */
	public static final int SONY_CLIE_NZ90V_ID = 0x00E9;

   /** The Sumsung SCH i330 Device ID.                      */
	public static final int SAMSUNG_SCH_I330_ID = 0x8001;

   /** An array containing all the HandSpring device IDs.   */
   public static final int[] HANDSPRING_DEVICE_IDS =  {  HANDSPRING_VISOR_ID, HANDSPRING_TREO_ID, PALM_TREO_600_ID};

   /** An array containing all the Palm device IDs.   */
   public static final int[] PALM_DEVICE_IDS =  {  PALM_M500_ID, PALM_M505_ID, PALM_M515_ID, PALM_I705_ID, 
                                                   PALM_M125_ID, PALM_M130_ID, PALM_TUNGSTEN_T_ID, 
                                                   PALM_TUNGSTEN_Z_ID, PALM_ZIRE_ID, PALM_M100_ID,
                                                   PALM_TUNGSTEN_T5_ID };

   /** An array containing all the Sony device IDs.   */
   public static final int[] SONY_DEVICE_IDS =  {  SONY_CLIE_3_5_ID, SONY_CLIE_4_0_ID, SONY_CLIE_S360_ID,
                                                   SONY_CLIE_4_1_ID, SONY_CLIE_NX60_ID,SONY_CLIE_NZ90V_ID };


   /** An array containing all the Samsung device IDs.   */
   public static final int[] SAMSUNG_DEVICE_IDS =  {  SAMSUNG_SCH_I330_ID  };

// ==========================================================================

/** Constructor for the USBTransportInterface class.
  * @exception TransportException any exception thrown by the parent classes constructor
  * is rethrown by this constructor.
  */

public USBTransportInterface() throws TransportException { 
   super();
} // end-constructor

// ==========================================================================

/** Method to test wether or not the given device is a known PDA.
  * This method will test to see if the PDA described by the given vendor and device ID
  * is a PDA known by the jSyncManager.
  * @param vendor the USB Vendor ID of the device to test.
  * @param deviceID the USB device ID of the device to test.
  * @return <B>true</b> if this is a known and supported PDA device, <b>false</b> otherwise.
  */
protected boolean isKnownPDA(int vendor, int deviceID) {
   int[] searchArray = null;
   switch (vendor) {
   case HANDSPRING_VENDOR_ID:
      searchArray=HANDSPRING_DEVICE_IDS;
      break;
   case PALM_VENDOR_ID:
      searchArray=PALM_DEVICE_IDS;
      break;
   case CLIE_VENDOR_ID:
      searchArray=SONY_DEVICE_IDS;
      break;
   case SAMSUNG_VENDOR_ID:
      searchArray=SAMSUNG_DEVICE_IDS;
      break;
   default: 
      // Unknown vendor ID.
      return false;
   } /* endswitch */

   for (int i=0;i<searchArray.length;i++) {
      // Check to see if this matches the device ID.
      if (deviceID==searchArray[i]) return true;
   } /* endfor */

   // No matches -- return false.
   return false;

} // end-method

// ==========================================================================

} // end-class

