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
// $Id: CommAPITransport.java,v 3.5 2004/11/08 14:25:43 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.Transport;

import java.io.*;
import java.util.*;
import javax.comm.*;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import org.jSyncManager.API.Transport.*;

// ==========================================================================

/** Sun Communications API Transport. This class provides a bridge between Sun Microsystem's Java
  * Communications API and the SLP Protocol class. 
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2004/11/08 14:25:43 $.
  * @version $Revision: 3.5 $
  */

public class CommAPITransport extends SerialTransportInterface implements ActionListener {

   /** A handle to hold the communications port identifier object.   */
	protected transient CommPortIdentifier port = null;

   /** A handle to hold the serial port object.                      */
	protected transient SerialPort ser = null;

   /** The port data input stream.                                   */
	protected transient DataInputStream dis = null;

   /** The port data output stream.                                  */
	protected transient DataOutputStream dos = null;

   /** A combo box to hold the communications port names.            */
   protected transient JComboBox comSelectBox = null;

   /** A combo box to hold the serial port speeds.                   */
   protected transient JComboBox speedSelectBox = null;

   /** The name of the port selected for I/O.                        */
   protected String portName = null;
   
   /** A flag to denote whether or not we should flush the transport during speed change. */
   protected transient boolean noflush = false;

// ==========================================================================

/** Create a new instance of the Comm API Transport. This constructor creates a new instance of the
  * Comm API Transport. 
  * @exception TransportException thrown if the Java Comm API cannot be found,
  * or if the Java Comm API can't find any serial ports on the users system.
  */

public CommAPITransport() throws TransportException {
	super();
   try {
      Class.forName("javax.comm.SerialPort");
      getPortNames().elementAt(0);
   } /* endtry */
   catch (Exception e) {
      throw new TransportException(e);
   } /* endcatch */
} // end-constructor

// ==========================================================================

/** Closes the Java COMM API port.
  * @exception TransportException any exception encountered is rethrown.
  */

public void close() throws TransportException {
   TransportException ex=null;

   if (dis==null || dos==null || ser==null) {
      // The transport wasn't initialized in the first place.  If we get here.
      // it's indicitive of an error in coding, but isn't actually fatal.
      // We won't bother warning anyone of this condition, as this method is called by finalize(),
      // and we don't want to terminate the finalization.  So we just return.
      return;
   } /* endif */

   try {
      dis.skip(dis.available());
      dis.close();
      dos.close();
   } /* endtry */
   catch (Exception e) {
      ex=new TransportException(e);
   } finally {
      ser.close();
      connected = false;
   } /* endcatch */
   if (ex!=null) throw ex;
} // end-method

// --------------------------------------------------------------------------

/** This method overrides Object.finalize() in order to ensure that the underlying 
  * Java Comm API connection to the serial handler is properly shut down.
  * @exception Throwable a Throwable as per Object.finalize().
  * @see Object#finalize
  */

protected void finalize() throws Throwable {
	close();
} // end-method

// --------------------------------------------------------------------------

/** Flushes the input buffer of any remaining data. 
  * @exception TransportException thrown when a problem occurs with flushing the stream.
  */

public void flush() throws TransportException {
   try {
      while (dis.available() > 0) { 
         dis.read();
      } // end-while
   } /* endtry */
   catch (IOException e) {
      throw new TransportException(e);
   } /* endcatch */
} // end-method

// --------------------------------------------------------------------------

/** Returns the name of this Transport Interface. This method will return a string containing the name of
  * this transport interface. This is used when searching for and selecting from one of many available
  * transport interfaces that are installed on the system. 
  * @return the name of this transport interface.
  */

public String getTransportName() {
	return getResourceBundle().getString("transport.commapi.name");
} // end-method

// --------------------------------------------------------------------------

/** Returns an array of Strings representing the names of available ports. This method will return to the
  * caller an array of strings representing the serial ports available on this system. 
  * @return an array of String representing the names of the available ports.
  * @exception NoClassDefFoundError thrown if the Java Comm API isn't installed correctly.
  */

protected static Vector getPortNames() throws NoClassDefFoundError {
	Vector v = new Vector();
	Enumeration enumeration = null;

	enumeration = CommPortIdentifier.getPortIdentifiers();
	
	while(enumeration.hasMoreElements()) {
      CommPortIdentifier cpi=(CommPortIdentifier)enumeration.nextElement();
		if (cpi.getPortType()==CommPortIdentifier.PORT_SERIAL) v.addElement(cpi.getName());
	}

	return v;
} // end-method

// --------------------------------------------------------------------------

/** Opens a read/write connection to the implemented transport. This method should open the transport
  * device being implemented using default parameters.
  * @exception TransportException thrown when a problem occurs with flushing the stream.
  */

public void open() throws TransportException {
	if(connected) {
		return;
	} else {
    initialize();
	}
} // end-method

// --------------------------------------------------------------------------

/** Read a single byte from the Java COMM API port.
  * @exception TransportException this class won't throw any exceptions, but maintains the superclasses
  * exception signature.
  */

public byte readByte()  throws TransportException {
	try {
		return dis.readByte();
	} catch(IOException ex) {
		return 0;
	}
} // end-method

// --------------------------------------------------------------------------

/** Sets the speed of the underlying Java COMM API port.
  * @param speed The speed to set the transport to.
  * @exception TransportException thrown when a problem occurs with flushing the stream.
  */

protected void setSpeed(int speed) throws TransportException {
   TransportException ex = null;

   try {
      if (!noflush) flush();
   } /* endtry */
   catch (TransportException e) {
      // The flush caused an IO exception.  This shouldn't be fatal, but we'll rethrow it after
      // changing the serial speed if necessary.
      ex=new TransportException(e);
   } /* endcatch */

   try {
	  ser.setSerialPortParams(speed, 8, 1, 0);
   } /* endtry */
   catch (UnsupportedCommOperationException e) {
      // This is more serious.  It means the port in question doesn't support changing its parameters.
      throw new TransportException(e); 
   } /* endcatch */

   if (ex!=null) throw ex;
} // end-method

// --------------------------------------------------------------------------

/** Writes an array of bytes to the Java COMM API port.
  * @param data the bytes to be written to the serial port.
  * @exception TransportException this class won't throw any exceptions, but maintains the superclasses
  * exception signature.
  */

public void writeBytes(byte data[]) throws TransportException {
	try {
		dos.write(data, 0, data.length);
	} catch(IOException ex) {}
} // end-method

// --------------------------------------------------------------------------

/** Constructs this transports configuration panel.
  * @return a javax.swing.JPanel containing the transports settings panel.
  */

protected JPanel constructConfigPanel() {
   JPanel ret=new JPanel();

   // Settings for this panel:   - a JComboBox containing the COM ports.
   //                            - a JComboBox containing the serial speeds.
   //                            - a JLabel for the COM port selection.
   //                            - a JLabel for the serial speed selection.
   
   JLabel comPortLabel = new JLabel(getResourceBundle().getString("transport.commapi.portlabel"));
   JLabel comSpeedLabel = new JLabel(getResourceBundle().getString("transport.commapi.speedlabel"));

   Vector v=new Vector();
   v.addElement("9600");
   v.addElement("19200");
   v.addElement("57600");
   v.addElement("115200");
   v.addElement("230400");

   Vector pnV=getPortNames();

   comSelectBox = new JComboBox(pnV);
   speedSelectBox = new JComboBox(v);

   comSelectBox.addActionListener(this);
   speedSelectBox.addActionListener(this);

   // Layout the components into the JPanel
   ret.setLayout(new GridLayout(5, 1));
   ret.add(comPortLabel);
   ret.add(comSelectBox);
   ret.add(comSpeedLabel);
   ret.add(speedSelectBox);

   // Initialize the fields
   if (portName==null && getPortNames().size()>0) portName=(String)getPortNames().elementAt(0);

   for (int i=0;i<speedSelectBox.getItemCount();i++) {
      try {
         if (Integer.parseInt((String)speedSelectBox.getItemAt(i))==serialSpeed) {
            speedSelectBox.setSelectedIndex(i);
         } /* endif */
      } /* endtry */
      catch (NumberFormatException e) {
         // Won't ever happen
      } /* endcatch */
   } /* endfor */

   for (int i=0;i<comSelectBox.getItemCount();i++) {
      try {
         if (((String)comSelectBox.getItemAt(i)).equals(portName)) {
            comSelectBox.setSelectedIndex(i);
         } /* endif */
      } /* endtry */
      catch (NumberFormatException e) {
         // Won't ever happen
      } /* endcatch */
   } /* endfor */

   return ret;
} // end-method

// --------------------------------------------------------------------------

/** Method that is called whenever an action is performed.
  * @param e the action that was performed.
  */

public void actionPerformed(ActionEvent e) {
   if (!(e.getSource() instanceof JComboBox)) return;
   JComboBox cb = (JComboBox)e.getSource();

   if (cb==comSelectBox) {
      portName=(String)comSelectBox.getSelectedItem();
      return;
   } /* endif */

   if (cb==speedSelectBox) {
      try {
         serialSpeed = Integer.parseInt((String)speedSelectBox.getSelectedItem());
      } /* endtry */
      catch (NumberFormatException ex) {
         // This should never happen, but if it does, we'll just use the default of 9600bps.
         System.err.println("*** A CommAPITransport parse error has occurred. Forcing 9600bps..."); 
         serialSpeed=INITIAL_SERIAL_SPEED;
      } /* endcatch */
   } /* endif */
} // end-method

// --------------------------------------------------------------------------

/** Initialize the port.
  * @exception TransportException thrown if there isn't sufficient info to setup the transport,
  * or if another exception has occurred.
  */

public synchronized void initialize() throws TransportException {
   String noFlushProp = System.getProperty("jsyncman.noflush");
   if (noFlushProp !=null) noflush = noFlushProp.toLowerCase().equals("true");

   if (portName==null) {
      // If the port name isn't set, tell the implementing application that 
      // it should request the user to setup the transport.
      throw new TransportException(TransportException.TRANSPORT_NOT_ENOUGH_INFO);
   } /* endif */

   try {
      if (connected) close();
      connected=false;
      port = CommPortIdentifier.getPortIdentifier(portName);
      ser = (SerialPort)port.open("SLP_Transport", 100);
      ser.setSerialPortParams(INITIAL_SERIAL_SPEED, 8, 1, 0);
      ser.setFlowControlMode(3);
      dis = new DataInputStream(ser.getInputStream());
      dos = new DataOutputStream(ser.getOutputStream());
      connected = true;
   } /* endtry */
   catch (Exception e) {
      // We ran into an error -- rethrow the exception so the calling app can process.
      throw new TransportException(e);
   } /* endcatch */
} // end-method

// --------------------------------------------------------------------------

/** A method to retreive the users preferred sync speed.
  * As the transport takes care of storing user selections on its own, and as the
  * CMP layer negotiates the speed for the transfer after connecting, it needs a way to
  * determine at what speed the user prefers to sync at.
  * @return the maximum serial rate the user has selected to sync at.
  */

public int getPreferredSyncSpeed() {
   return serialSpeed;
} // end-method

// --------------------------------------------------------------------------

/** Initialize the port.
  * @param properties a reference to the properties file containing configuration information.
  * @param id the transport ID number to load data for.
  * @exception TransportException if there is a problem initializing the transport.
  */

public void initialize(Properties properties, int id) throws TransportException {
   // First, get the port name.
   portName=properties.getProperty("jsyncman.server.port."+id);

   try {
      serialSpeed = Integer.parseInt(properties.getProperty("jsyncman.server.speed."+id));
   } /* endtry */
   catch (NumberFormatException e) {
      // We're unable to parse the serial speed.
      throw new TransportException(new Exception(getResourceBundle().getString("transport.commapi.server.portspeed_error")
      +"jsyncman.server.speed."+id));
   } /* endcatch */

   initialize();
} // end-method

// --------------------------------------------------------------------------

/** Retrieves error information for a given TransportException.
  * @param ex the TransportException to be inspected.
  * @return a String object containing a text explaination for the exception.
  */

public String getTransportExceptionText(TransportException ex) {
   if (ex==null) return null;

   if (ex.getReasonCode()==TransportException.TRANSPORT_NOT_ENOUGH_INFO) {
      // This exception was thrown due to insufficient transport information.
      return getResourceBundle().getString("transport.commapi.insufficientinfo");
   } /* endif */

   if (ex.getReasonCode()==TransportException.TRANSPORT_EXCEPTION_OCCURRED) {
      // If we get here, it's because something threw an exception.
      if (ex.getException() instanceof IOException) {
         // We got here because we encountered an IOException in the close or flush method.
         return getResourceBundle().getString("transport.commapi.ioexceptiontext");
      } /* endif */

      if (ex.getException() instanceof NoClassDefFoundError) {
         // This one is serious.  It will generally mean that the Java Comm API can't be located at all.
         return getResourceBundle().getString("transport.commapi.noapiexceptiontext");
      } /* endif */

      if (ex.getException() instanceof UnsupportedCommOperationException) {
         // We got here because we tried to do something to a serial port that isn't 
         // supported on this platform.
         return getResourceBundle().getString("transport.commapi.badcommoperation");
      } /* endif */

      if (ex.getException() instanceof NoSuchPortException) {
         // We get here if the selected port doesn't exist.
         return getResourceBundle().getString("transport.commapi.nosuchport");
      } /* endif */

      if (ex.getException() instanceof PortInUseException) {
         // We get here if the selected port is being used by another application
         return getResourceBundle().getString("transport.commapi.portinuse");
      } /* endif */

      // If we get here. it's because we've encountered an unknown exception.
      return getResourceBundle().getString("transport.commapi.unknownexception");
   } /* endif */

   // If we get here, it's for an unknown reason.  This should never happen.
   return getResourceBundle().getString("transport.commapi.undefinederror");
} // end-method

// --------------------------------------------------------------------------

/** Returns the fully-qualified classname for the resources package to use for this transport.
  * @return a String object containing the fully qualified classname for the ResoureBundle 
  * class to use for this transport.
  */

public String getResourceBundleName() {
   return "org.jSyncManager.Transport.Resources.Text.CommAPITransportResources";
} // end-method

// --------------------------------------------------------------------------

/** Returns settings information on this transport as a String.
  * @return settings information on this transport as a String.
  */

public String toString() {
   StringBuffer sb=new StringBuffer();
   sb.append("====================================\n");
   sb.append("CommAPI Transport Instance Settings:\n");
   sb.append("------------------------------------\n");
   sb.append("  Port Name:    ");sb.append(portName);sb.append("\n");
   sb.append("  Serial Speed: ");sb.append(serialSpeed);sb.append("\n");
   sb.append("====================================\n\n");
   return sb.toString();
} // end-method

// --------------------------------------------------------------------------

/** Returns the description for this Transport Interface. 
  * This method will return a string containing the description for
  * this transport interface.
  * @return the description for this transport interface.
  */

public String getTransportDescription() {
	return getResourceBundle().getString("transport.commapi.description");
} // end-method

// ==========================================================================

} // end-class
