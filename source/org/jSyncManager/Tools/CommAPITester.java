// --------------------------------------------------------------------------
// The jSyncManager Project -- Source File.
// Copyright (c) 1998 - 2003 Brad BARCLAY <bbarclay@jsyncmanager.org>
// --------------------------------------------------------------------------
// OSI Certified Open Source Software
// --------------------------------------------------------------------------
//
// This program is free software; you can redistribute it and/or modify it 
// under the terms of the GNU General Public License as published by the Free 
// Software Foundation; either version 2 of the License, or (at your option) 
// any later version.
//
// This program is distributed in the hope that it will be useful, but WITHOUT
// ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or 
// FITNESS FOR A PARTICULAR PURPOSE. See the GNU General Public License for 
// more details.
//
// You should have received a copy of the GNU General Public License along 
// with this program; if not, write to the Free Software Foundation, Inc., 
// 59 Temple Place, Suite 330, Boston, MA 02111-1307 USA
//
// --------------------------------------------------------------------------
// $Id$
// --------------------------------------------------------------------------

package org.jSyncManager.Tools;

import org.jSyncManager.API.Transport.*;
import org.jSyncManager.API.Protocol.*;
import org.jSyncManager.Transport.*;
import java.io.*;
import java.util.*;
import javax.comm.*;

// ==========================================================================

/** An executable class for testing the Java Comm API.
  * This class can be run to ensure that the Java Comm API is correctly installed on a users system.
  * This information may prove valuable when a user asks for Comm API related tech support.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author$ on $Date$.
  * @version $Revision$
  */

public class CommAPITester {
   static int[] G1={0, 1};

// --------------------------------------------------------------------------

   /** Tests to see if the Java Comm API classes are loadable.
     * @return <b>true</b> if we can load the Java Comm API classes, <b>false</b> otherwise.
     */
   static boolean testIsInClasspath() {
      try {
         // The two Java Comm API classes we directly reference.
         Class.forName("javax.comm.SerialPort");
         Class.forName("javax.comm.CommPortIdentifier");
         return true;
      } /* endtry */
      catch (Throwable t) {
         t.printStackTrace(getExceptionWriter());
         return false;
      } /* endcatch */
   } // end-static-method

// --------------------------------------------------------------------------

   static Vector getPortNames() {
      Vector v = new Vector();
      Enumeration enumeration = null;

      enumeration = CommPortIdentifier.getPortIdentifiers();
   
      while(enumeration.hasMoreElements()) {
         CommPortIdentifier cpi=(CommPortIdentifier)enumeration.nextElement();
         if (cpi.getPortType()==CommPortIdentifier.PORT_SERIAL) v.addElement(cpi.getName());
      }

      return v;
   } // end-static-method

// --------------------------------------------------------------------------

   static boolean isPortListEmpty() {
      Vector v=getPortNames();
      if (v.size()==0) {
         return true;
      } else {
         return false;
      } /* endif */
   } // end-static-method

// --------------------------------------------------------------------------

   static boolean testIfPortExists(String portName) {
      Vector v=getPortNames();

      for (Enumeration e=v.elements();e.hasMoreElements();) { 
         if (portName.equals((String)e.nextElement())) return true;
      } /* endfor */

      return false;
   } // end-static-method

// --------------------------------------------------------------------------

   static SerialPort createSerialPort(String portName, int serialSpeed) {
      CommPortIdentifier port=null;
      SerialPort ret=null;
      try {
         port = CommPortIdentifier.getPortIdentifier(portName);
         ret = (SerialPort)port.open("CommAPITester", 100);
         ret.setSerialPortParams(serialSpeed, 8, 1, 0);
         ret.setFlowControlMode(3);
         return ret;
      } /* endtry */
      catch (Throwable t) {
         t.printStackTrace(getExceptionWriter());
         return null;
      } /* endcatch */
   } // end-static-method

// --------------------------------------------------------------------------

   static boolean testLinearAscendingBytes(SerialPort s) {
      InputStream in;
      OutputStream out;
      try {
         in = s.getInputStream();
         out = s.getOutputStream();
      } /* endtry */
      catch (Throwable t) {
         t.printStackTrace(getExceptionWriter());
         return false;
      } /* endcatch */

      try {
         for (int i=0;i<256;i++) {
            out.write(i);
            if (i!=in.read()) return false;
         } /* endfor */
         return true;
      } /* endtry */
      catch (Throwable t) {
         t.printStackTrace(getExceptionWriter());
         return false;
      } /* endcatch */
   } // end-static-method

// --------------------------------------------------------------------------

   static boolean testLinearDescendingBytes(SerialPort s) {
      InputStream in;
      OutputStream out;
      try {
         in = s.getInputStream();
         out = s.getOutputStream();
      } /* endtry */
      catch (Throwable t) {
         t.printStackTrace(getExceptionWriter());
         return false;
      } /* endcatch */

      try {
         for (int i=255;i>=0;--i) {
            out.write(i);
            if (i!=in.read()) return false;
         } /* endfor */
         return true;
      } /* endtry */
      catch (Throwable t) {
         t.printStackTrace(getExceptionWriter());
         return false;
      } /* endcatch */
   } // end-static-method

// --------------------------------------------------------------------------

   static boolean testButterflyBytes(SerialPort s) {
      InputStream in;
      OutputStream out;
      try {
         in = s.getInputStream();
         out = s.getOutputStream();
      } /* endtry */
      catch (Throwable t) {
         t.printStackTrace(getExceptionWriter());
         return false;
      } /* endcatch */

      int low=127;
      int high=128;

      try {
         while (high<256) {
            out.write(low);
            if (low!=in.read()) return false;
            out.write(high);
            if (high!=in.read()) return false;
            --low;
            high++;
         } /* endwhile */
         return true;
      } /* endtry */
      catch (Throwable t) {
         t.printStackTrace(getExceptionWriter());
         return false;
      } /* endcatch */
   } // end-static-method

// --------------------------------------------------------------------------

   static int[] generateGrayCode(int n) {
      if (n==1) return G1;
      int[] Gprev=generateGrayCode(n-1);

      // Init the result array
      int size=(int)Math.pow(2.0, (double)n);
      int[] result=new int[size];
      int k=0;

      for (int i=0;i<size/2;result[k++]=Gprev[i++]);
      for (int j=1;j<=size/2;result[k++]=(size/2)+Gprev[Gprev.length-j++]);
      return result;
   } // end-static-method

// --------------------------------------------------------------------------

   static boolean testGrayCodeBytes(SerialPort s) {
      int[] data=generateGrayCode(8);

      InputStream in;
      OutputStream out;
      try {
         in = s.getInputStream();
         out = s.getOutputStream();
      } /* endtry */
      catch (Throwable t) {
         t.printStackTrace(getExceptionWriter());
         return false;
      } /* endcatch */

      try {
         for (int i=0;i<256;i++) {
            out.write(data[i]);
            if (data[i]!=in.read()) return false;
         } /* endfor */
         return true;
      } /* endtry */
      catch (Throwable t) {
         t.printStackTrace(getExceptionWriter());
         return false;
      } /* endcatch */
   } // end-static-method

// --------------------------------------------------------------------------

   static boolean testBasicSync(String portName, int serialSpeed) {
      Properties p=new Properties();
      p.setProperty("jsyncman.server.port.0", portName);
      p.setProperty("jsyncman.server.speed.0", Integer.toString(serialSpeed));
      
      try {
         CommAPITransport trans=new CommAPITransport();
         trans.initialize(p, 0);
         JHotSync jhs=new JHotSync(trans);
         jhs.connect();
         jhs.suspend();
         return true;
      } /* endtry */
      catch (Throwable t) {
         t.printStackTrace(getExceptionWriter());
         t.printStackTrace(System.err);
         return false;
      } /* endcatch */
   } // end-static-method

// --------------------------------------------------------------------------

   private static PrintWriter getExceptionWriter() {
      try {
         FileWriter fw=new FileWriter("jsyncman_commapitest_exception.log");
         return new PrintWriter(fw);
      } /* endtry */
      catch (Exception e) {
         System.out.println("Unable to open file \"jsyncman_commapitest_exception.log\".  Aborting.");
         System.exit(99);
      } /* endcatch */
      return null;
   } // end-static-method

// --------------------------------------------------------------------------


   public static final void main(String args[]) {
      System.out.println("\njSyncManager Java Comm API Test Tool.");
      System.out.println("=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=");
      System.out.println("Written by Brad BARCLAY <bbarclay@jsyncmanager.org>");
      System.out.println("Copyright (c) 2003 Brad BARCLAY.\n");

      // setup the user input stream
      InputStreamReader isr=new InputStreamReader(System.in);
      BufferedReader br=new BufferedReader(isr);
      String comPort = null;
      int serSpeed = 9600;
      boolean doLoopbackTests = false;

      // Query the user for a COM port to test, serial test speed, and wether or not to attempt the loopback tests.
      try {
         System.out.print(" Please enter the serial port name to test: ");
         comPort=br.readLine();
      } /* endtry */
      catch (IOException e) {
         System.out.println("An I/O error occured while processing your input.  Please send the contents of the");
         System.out.println("\"jsyncman_commapitest_exception.log\" file to <support@jsyncmanager.org>.");
         e.printStackTrace(getExceptionWriter());
         System.exit(99);
      } /* endcatch */

      try {
         System.out.print(" Please enter the serial speed to test: ");
         String temp=br.readLine();
         serSpeed=Integer.parseInt(temp);
      } /* endtry */
      catch (Exception e) {
         System.out.println("An error occurred while parsing your input.  This is not fatal -- testing ");
         System.out.println("will continue at 9600 bits per second.");
         serSpeed=9600;
      } /* endcatch */

      try {
         System.out.print(" Do you have a local loopback adapter (Y/N)? ");
         String respStr=br.readLine();
         char resp=respStr.charAt(0);
         doLoopbackTests=(resp=='y' || resp=='Y');

         if (doLoopbackTests) {
            System.out.print(" Please plug in your loopback adapter, and press [Enter] to continue.");
            resp=(char)br.read();
         } /* endif */
      } /* endtry */
      catch (Exception e) {
         System.out.println("An error occurred while parsing your input.  This is not fatal -- testing ");
         System.out.println("will continue, however all loopback tests will be bypassed.");
      } /* endcatch */

      System.out.print("    Searching for Java Comm API classes.........................");
      // Test the class loadability...
      if (testIsInClasspath()) System.out.println("Passed");
      else {
         System.out.println("FAILED!\n");
         System.out.println("The Java Communications API could not be loaded.  It is either not installed, ");
         System.out.println("not installed correctly, isn't in your CLASSPATH, or you don't have the ");
         System.out.println("necessary read permissions to the library and/or one of its files.  Please ");
         System.out.println("ensure that the Java Communications API is correctly installed, and try again.");
         System.exit(1);
      } /* endif */

      // Test that the port list isn't empty
      System.out.print("    Testing for detectable serial ports.........................");
      if (!isPortListEmpty()) System.out.println("Passed");
      else {
         System.out.println("FAILED!\n");
         System.out.println("The Java Communications API reports that no serial ports exist on your system. ");
         System.out.println("This fault can be caused by your BIOS serial port settings, your operating ");
         System.out.println("systems serial device driver settings, or a missing or misconfigured Java ");
         System.out.println("Communication API properties file.  Please ensure that your system has its ");
         System.out.println("serial ports enabled, your operating system is configured to use these ports, ");
         System.out.println("and that the Java Communications API is correctly installed, and try again.");
         System.exit(2);
      } /* endif */

      // Test to see if the specified serial port exists
      System.out.print("    Testing if specified port exists............................");
      if (testIfPortExists(comPort)) System.out.println("Passed");
      else {
         System.out.println("FAILED!\n");
         System.out.println("The serial port you specified does not appear to exist according to the Java ");
         System.out.println("Communications API.  Please be sure that the port name hasn't been mistyped, ");
         System.out.println("and that it matches one of the expected values listed:\n");

         Vector v=getPortNames();
         for (Enumeration e=v.elements();e.hasMoreElements();) { 
            System.out.println(e.nextElement());
         } /* endfor */

         System.exit(3);
      } /* endif */
   
      if (doLoopbackTests) {
         boolean portTestFailure=false;
         // do the local loopback tests

         // Create a serial port
         System.out.print("    Initializing selected serial port...........................");
         SerialPort sp=createSerialPort(comPort, serSpeed);

         if (sp!=null) System.out.println("Passed");
         else {
            System.out.println("FAILED!\n");
            System.out.println("The Java Communications API was unable to initialize your serial port.  Please");
            System.out.println("ensure that it is not in use by another application (particularily another ");
            System.out.println("handheld data synchronization application), and try again.  If this problem ");
            System.out.println("persists, please see the \"jsyncman_commapitest_exception.log\" file for ");
            System.out.println("details on the error.");
            System.exit(4);
         } /* endif */

         System.out.print("    Attempting Linear Ascending Bytes Test......................");
         if (testLinearAscendingBytes(sp)) System.out.println("Passed");
         else {
            System.out.println("FAILED!\n");
            portTestFailure=true;
         } /* endif */

         System.out.print("    Attempting Linear Descending Bytes Test.....................");
         if (testLinearDescendingBytes(sp)) System.out.println("Passed");
         else {
            System.out.println("FAILED!\n");
            portTestFailure=true;
         } /* endif */

         System.out.print("    Attempting Butterfly Bytes Test.............................");
         if (testButterflyBytes(sp)) System.out.println("Passed");
         else {
            System.out.println("FAILED!\n");
            portTestFailure=true;
         } /* endif */

         System.out.print("    Attempting Gray Code Bytes Test.............................");
         if (testGrayCodeBytes(sp)) System.out.println("Passed");
         else {
            System.out.println("FAILED!\n");
            portTestFailure=true;
         } /* endif */

         if (portTestFailure) {
            System.out.println("One or more of the loopback tests have failed.  This mean that either your ");
            System.out.println("local loopback adapter is faulty, that you've attempted a higher speed test ");
            System.out.println("than your hardware is capable of, or that you have a serial hardware problem.");
            System.out.println("A serial hardware problem will affect handheld synchronization in different ");
            System.out.println("ways, depending on its severity.  Please verify that your local loopback ");
            System.out.println("adapter is functional, and then try running these tests again at a lower ");
            System.out.println("serial speed.");
            System.exit(5);
         } /* endif */
         sp.close();
      } /* endif */

      // Attempt the protocol stack serialization test.
      System.out.print("    Handheld Sync Test (please press HotSync on your handheld)..");
      if (testBasicSync(comPort, serSpeed)) System.out.println("Passed");
      else {
         System.out.println("FAILED!\n");
         System.out.println("Your handheld failed to synchronize.  Please send this message, and a copy of ");
         System.out.println("your \"jsyncman_commapitest_exception.log\" to <support@jsyncmanager.org>.");
         System.exit(6);
      } /* endif */

      System.out.println("Testing complete!");

      System.exit(0);
   } // end-static-method

// ==========================================================================

} // end-class

