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
// $Id: ModemTransport.java,v 3.3 2004/07/14 04:31:15 yaztromo Exp $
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

/**
  * Modem Communications Transport.
  * This transport, based on the Sun Communications API provides additional
  * connection and configuration methods required for synchronizing through
  * a modem connection.  It assumes a modem with a standard response set.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2004/07/14 04:31:15 $.
  * @version $Revision: 3.3 $
  */

public class ModemTransport extends SerialTransportInterface implements ActionListener {

   /** The default serial speed to use if none is specified.                  */
   public static final int DEFAULT_SPEED = 57600;

   /** The default init string to use if none is specified by the user.       */
   public static final String DEFAULT_INIT_STRING = "ATZ";


   /** Hold a handle to the underlying CommPortIdentifier object for the 
     * selected serial port.  
     */
   protected transient CommPortIdentifier port = null;

   /** The selected serial port object.                                       */
   protected transient SerialPort ser = null;

   /** The input data stream attached to the selected serial port.            */
   protected transient DataInputStream dis = null;

   /** The output data stream attached to the selected serial port.           */
   protected transient DataOutputStream dos = null;

   /** Serial connectivity flag.  <b>true</b> if we have an active serial port 
     * connection, <b>false</b> otherwise.
     */
   protected transient boolean connected = false;

   /** Modem connectivity flag.  <b>true</b> if we have an active modem 
     * connection, <b>false</b> otherwise.
     */
   protected transient boolean modemConnected = false;

   /** The platform-specific name of the serial port in use.                  */
   protected String portName = null;

   /** The initialization string used to setup the modem.                     */
   protected String initString = DEFAULT_INIT_STRING;

   /** The serial speed to use for the serial port connected to the modem.    */
   protected static int serialSpeed = DEFAULT_SPEED;

   /** A combo box to hold the communications port names.                     */
   protected transient JComboBox comSelectBox = null;

   /** A combo box to hold the serial port speeds.                            */
   protected transient JComboBox speedSelectBox = null;

   /** A GUI field to display/edit/modify the modem init string.              */
   protected transient JTextField initStringField = null;

// ==========================================================================

/** Creates a new instance of the ModemTransport class.
  * @exception TransportException any exception thrown by the underlying serial handler.
  */

public ModemTransport() throws TransportException {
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
   try {
      disconnect();
      dis.skip(dis.available());
      dis.close();
      dos.close();
      ser.close();
      connected = false;
   } /* endtry */
   catch (Exception e) {
      throw new TransportException(e);
   } /* endcatch */
} // end-method

// --------------------------------------------------------------------------

/** This method is used to flag that the modem is disconnected.
  * NOTE:  this method does not actually cause the modem to hang up.
  * It is currently assumed that the Palm will drop the connection, and
  * that the modem hardware will automatically hangup in response.
  */

public void disconnect() {
   modemConnected=false;
} // end-method

// --------------------------------------------------------------------------

/** Finalizes this ModemTransport object by closing it's connection.
  * @exception Throwable as per Object.finalize().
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
      }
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
   return getResourceBundle().getString("transport.modemapi.name");
} // end-method

// --------------------------------------------------------------------------

/** Returns an array of Strings representing the names of available ports. This method will return to the
  * caller an array of strings representing the serial ports available on this system. 
  * @return an array of String representing the names of the available ports.
  */

private static Vector getPortNames() {
   Vector v  = new Vector();
   Enumeration enumeration = null;

   try {
      enumeration = CommPortIdentifier.getPortIdentifiers();
   } catch(NoClassDefFoundError ex) {
      return null;
   }
   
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
   if(connected) return;
   else {
      try {
         ser = (SerialPort)port.open("SLP_Transport", 100);
         ser.setSerialPortParams(serialSpeed, 8, 1, 0);
         ser.setFlowControlMode(3);
         dis = new DataInputStream(ser.getInputStream());
         dos = new DataOutputStream(ser.getOutputStream());      
      
         // Send the modem INIT string
         dos.writeBytes(initString+"\n");
      
         connected = true;
      } /* endtry */
      catch (Exception e) {
         throw new TransportException(e);
      } /* endcatch */
   }
} // end-method

// --------------------------------------------------------------------------

/** Read a single byte from the Java COMM API port.
  * @return the byte read from the data input stream attached to the serial port.
  * @exception TransportException this class won't throw any exceptions, but maintains the superclasses
  * exception signature.
  */
public byte readByte() throws TransportException {
   waitForModemConnection();
   
   try {
      byte data = dis.readByte();
      return data;
   } catch(IOException ex) {
      return 0;
   }
} // end-method

// --------------------------------------------------------------------------

/** Waits for the modem to connect.
  */

private void waitForModemConnection() {
   int stage=0;
   char data=0;
   
   if(modemConnected) return;
   
   // Wait for the modem to connect
   while(true) {
      // Try to get the string "CONNECT"
      try {
         data=(char)dis.readByte();
      } catch (Exception e) {}

      switch(stage) {
         case 0:      if(data=='C') stage++;
                  break;
         case 1:      if(data=='O') stage++;
                  else stage=0;
                  break;
         case 2:      if(data=='N') stage++;
                  else stage=0;
                  break;
         case 3:      if(data=='N') stage++;
                  else stage=0;
                  break;
         case 4:      if(data=='E') stage++;
                  else stage=0;
                  break;
         case 5:      if(data=='C') stage++;
                  else stage=0;
                  break;
         case 6:      if(data=='T') stage++;
                  else stage=0;
                  break;
         default:   stage=0;
      }

      if (stage==7) break;
   }

   modemConnected=true;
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
   JLabel initStringLabel = new JLabel(getResourceBundle().getString("transport.commapimodem.initstringlabel"));
   initStringField = new JTextField(DEFAULT_INIT_STRING);

   Vector v=new Vector();
   v.addElement("9600");
   v.addElement("19200");
   v.addElement("57600");
   v.addElement("115200");

   comSelectBox = new JComboBox(getPortNames());
   speedSelectBox = new JComboBox(v);

   // Layout the components into the JPanel
   ret.setLayout(new GridLayout(7, 1));
   ret.add(comPortLabel);
   ret.add(comSelectBox);
   ret.add(comSpeedLabel);
   ret.add(speedSelectBox);
   ret.add(initStringLabel);
   ret.add(initStringField);

   // Setup the initial field values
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

/** Initialize the port.
  * @exception TransportException thrown if there isn't sufficient info to setup the transport,
  * or if another exception has occurred.
  */

public void initialize() throws TransportException {
   connected = false;

   // If the init string entry field has been changed, set it up here.
   // We do this here because we don't want to have to listen to events on the entry field itself.
   if (initStringField!=null && initStringField.getText()!=null && !initStringField.getText().equals("")) {
      initString=initStringField.getText();
   } /* endif */

   try {
      port = CommPortIdentifier.getPortIdentifier(portName);
      ser = (SerialPort)port.open("SLP_Transport", 100);
      ser.setSerialPortParams(serialSpeed, 8, 1, 0);
      ser.setFlowControlMode(3);
      dis = new DataInputStream(ser.getInputStream());
      dos = new DataOutputStream(ser.getOutputStream());
      connected = true;

      //Send the modem INIT string
      dos.writeBytes(initString+"\n\r");
   } /* endtry */
   catch (Exception e) {
      throw new TransportException(e);
   } /* endcatch */
} // end-method

// --------------------------------------------------------------------------

/** Initialize the port.
  * @param properties a reference to the properties file containing configuration information.
  * @param id the transport ID number to load data for.
  * @exception TransportException if there is a problem initializing the transport.
  */

public void initialize(Properties properties, int id) throws TransportException {
   int i=0;
   String portName=properties.getProperty("jsyncman.server.port."+id);

   // Check to see if the port selected by the user exists on the system.
   // We're going to force the comparison to use the same case in order to satisfy all platforms,
   // as Unix-like platforms require this.  DOS/Windows/OS/2 users will just have to suffer :).
   Vector v=getPortNames();
   boolean found=false;
   
   for (i=0;i<v.size();i++) {
      if (portName==null) break;
      if (((String)v.elementAt(i)).equals(portName)) {
         found=true;
         break;
      } /* endif */
   } /* endfor */
   
   if (!found) {
      StringBuffer sb=new StringBuffer(getResourceBundle().getString("transport.commapi.server.portname_error"));
      sb.append("jsyncman.server.port.");
      sb.append(id);
      sb.append("\n\n");
      sb.append(getResourceBundle().getString("transport.commapi.server.validports"));
      sb.append("\n");

      for (i=0;i<v.size();i++) {
         sb.append((String)v.elementAt(i));
         sb.append("\n");
      } /* endfor */

      throw new TransportException(new Exception(sb.toString()));
   } /* endif */

   try {
      serialSpeed = Integer.parseInt(properties.getProperty("jsyncman.server.speed."+id));
   } /* endtry */
   catch (NumberFormatException e) {
      // We're unable to parse the serial speed.
      throw new TransportException(new Exception(getResourceBundle().getString("transport.commapi.server.portspeed_error")
      +"jsyncman.server.speed."+id));
   } /* endcatch */

   // Get the init string for this port.
   initString = properties.getProperty("jsyncman.server.initString."+id);
   if (initString==null) initString="ATZ";

   initialize();
} // end-method

// --------------------------------------------------------------------------

/** Method that is called whenever an action is performed.
  * @param e the ActionEvent object for the event to be processed.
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
         // This should never happen, but if it does, we'll just use the default of 57600bps.
         System.err.println("*** A ModemTransport parse error has occurred. Forcing 57600bps..."); 
         serialSpeed=DEFAULT_SPEED;
      } /* endcatch */
   } /* endif */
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
   sb.append("  Init String:  ");sb.append(initString);sb.append("\n");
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
   return getResourceBundle().getString("transport.modemapi.description");
} // end-method

// --------------------------------------------------------------------------

/** Changes the speed of the underlying transport mechanism. 
  * This method is required by the parent class, however the implementation here is null.
  * @param speed - The speed to set the transport to.
  * @exception TransportException any exception the underlying code may throw.
  */

protected void setSpeed(int speed) throws TransportException {
   // Do nothing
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


// ==========================================================================

} // end-class
