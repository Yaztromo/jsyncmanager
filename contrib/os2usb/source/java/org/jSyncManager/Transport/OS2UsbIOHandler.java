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
// $Id$
// --------------------------------------------------------------------------

package org.jSyncManager.Transport;

import java.io.*;

// ==========================================================================

/** The native interface class for the OS/2 USB transport.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author$ on $Date$.
  * @version $Revision$
  */

class OS2UsbIOHandler {
   private OS2USBListenerInterface listener = null;
   private InputStream in = null;
   private OutputStream out = null;
   private static Throwable initError = null;
   protected int usbHandle = 0;

// --------------------------------------------------------------------------

   private class UsbInputStream extends InputStream {
      public int read() {
         return readByte();
      }
   };

// ..........................................................................

   private class UsbOutputStream extends OutputStream {
      public void write(int b) {
         writeByte(b);
      }
   };

// --------------------------------------------------------------------------

   static {
      try {
         System.loadLibrary("jsos2usb");
      } /* endtry */
      catch (Throwable t) {
         initError = t;
         System.err.println("OS/2 USB I/O Handler is unable to load its library:\n"+t.toString());
      } /* endcatch */
   } // end-static

// ==========================================================================

OS2UsbIOHandler() throws Throwable {
   super();
   if (initError!=null) throw initError;
} // end-constructor

// --------------------------------------------------------------------------

OS2UsbIOHandler(OS2USBListenerInterface in) throws Throwable {
   this();
   listener=in;
} // end-constructor

// ==========================================================================

void setListener(OS2USBListenerInterface in) {
   listener=in;
} // end-method

// --------------------------------------------------------------------------

native void listenForDevices();

// --------------------------------------------------------------------------

InputStream getInputStream() {
   if (in==null) in = new UsbInputStream();
   return in;
} // end-method

// --------------------------------------------------------------------------

OutputStream getOutputStream() {
   if (out==null) out = new UsbOutputStream(); 
   return out;
} // end-method

// --------------------------------------------------------------------------

int readByte() {
   return readByte(usbHandle);
} // end-method

// --------------------------------------------------------------------------

void writeByte(int b) {
   writeByte(b, usbHandle);
} // end-method

// --------------------------------------------------------------------------

private native int readByte(int usbHandle);

// --------------------------------------------------------------------------

private native void writeByte(int b, int usbHandle);

// --------------------------------------------------------------------------

void open(int vendorID, int productID) {
   usbHandle=openNative(vendorID, productID);
} // end-method

// --------------------------------------------------------------------------

void close() {
   close(usbHandle);
} // end-method

// --------------------------------------------------------------------------

private native int openNative(int vendorID, int productID);

// --------------------------------------------------------------------------

private native void close(int usbHandle);

// --------------------------------------------------------------------------

void alertListenerToAddition(int vendorID, int deviceID) {
   listener.usbDeviceAdded(vendorID, deviceID);
} // end-method

// --------------------------------------------------------------------------

void alertListenerToRemoval(int vendorID, int deviceID) {
   listener.usbDeviceRemoved(vendorID, deviceID);
} // end-method

// ==========================================================================

} // end-class

