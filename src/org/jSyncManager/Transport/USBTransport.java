// --------------------------------------------------------------------------
// The jSyncManager Project -- Source File.
// Copyright (c) 1998 - 2002 Brad BARCLAY <bbarclay@acm.org>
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
// $Id: USBTransport.java,v 1.5 2002/11/15 15:48:52 dingodave Exp $
// --------------------------------------------------------------------------

package jSyncManager.Transport;

import java.io.*;
import java.util.*;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

import usb.core.*;
import usb.devices.*;
import usb.remote.*;

// ==========================================================================

/**
 * USBTransportInterface.java
 * USB Transport Class.
 * This class provides a bridge between the Java USB API
 * and the SLP Protocol class.
 * @author David Bartmess &lt;dingodave@edingo.net&gt;
 * @author Lost modified by: $Author: dingodave $ on $Date: 2002/11/15 15:48:52 $.
 * @version $Revision: 1.5 $
 */

public class USBTransport extends jSyncManager.Transport.SLPTransportInterface implements USBListener, ActionListener
{
	private static final int HANDSPRING_VENDOR_ID = 0x082d;
	private static final int PALM_VENDOR_ID = 0x0830;
	
	private transient Host		host = null;
	private transient Bus			busses [];
	private transient Hub			hubs [];
	
	private transient Device		dev = null;
	private transient usb.core.Configuration conf = null;
	
	private transient DataInputStream dis = null;
	private transient DataOutputStream dos = null;
	
	/** A button for the user to press when they want settings to take effect. */
	protected transient JButton okButton = null;
	
	/** Creates a new instance of USBTransportInterface */
	public USBTransport() throws TransportException
	{
		super();
	}
	
	public void showInfo()
	{
		try
		{
			if (dev != null)
			{
				if (dev.getDeviceDescriptor().getVendorId() == 2096)
				{
					System.err.println("\nDevice: " + dev.toString());
					//									System.err.println("Port: " + dev.getPortIdentifier());
					System.err.println("Descriptor: ");
					System.err.println("\tVendor ID: " + dev.getDeviceDescriptor().getVendorId());
					System.err.println("\tDevice ID: " + dev.getDeviceDescriptor().getDeviceId());
					System.err.println("\tDevice Subclass: " + dev.getDeviceDescriptor().getDeviceSubClass());
					
					System.err.println("Address: " + dev.getAddress());
					System.err.println("Hub Port Num: " + dev.getHubPortNum());
					
					usb.core.Configuration tmpconf = getConf();
					int numInterfaces = tmpconf.getNumInterfaces();
					System.err.println("Num Interfaces: " + numInterfaces);
					for (int z = 0; z < numInterfaces; z++)
					{
						int numEnds= tmpconf.getInterface(z, 0).getNumEndpoints();
						System.err.println("Num Endpoints: " + numEnds);
						for (int endno = 0; endno < numEnds; endno++)
						{
							Endpoint end = tmpconf.getInterface(z,0).getEndpoint(endno);
							System.err.println("\nEndpoint #" + endno + ": ");
							System.err.println("Address: " + end.getEndpointAddress() + ": ");
							if (end.isInput())
							{
								System.err.println("Input");
							}
							System.err.println("Max Packet Size: " + end.getMaxPacketSize());
							System.err.println("Type: " + end.getType());
						}
					}
				}
			}
		}
		catch (java.io.IOException exc)
		{
			System.err.println(exc);
		}
	}
	
	public static void main(java.lang.String[] args)
	{
		try
		{
			USBTransport usb = new USBTransport();
		}
		catch (TransportException exc)
		{
			System.err.println(exc);
		}
	}

	/** Returns the fully-qualified classname for the resources package to use for this transport.
	 * Your Transport implementation should return a String containing the name of your ResourceBundle
	 * class here.
	 * @return a String object containing the fully qualified classname for a ResoureBundle
	 * class to use for this transport.
	 *
	 */
	public String getResourceBundleName()
	{
		return "jSyncManager.Resources.Transport.USBTransportResources";
	}
	
	/** Retrieves error information for a given TransportInitException.
	 * To ensure that we can keep code that uses the transport subclasses as generic as possible,
	 * this method should take a TransportInitException instance, inspect it, and provide a plaintext
	 * explaination for the error that can be shown to the user.
	 * @param ex the TransportInitException to be inspected.
	 * @return a String object containing a text explaination for the exception.
	 *
	 */
	public String getTransportExceptionText(TransportException ex)
	{
		return null;
	}
	
	/** Returns the name of this Transport Interface. This method will return a string containing the name of
	 * this transport interface. This is used when searching for and selecting from one of many available
	 * transport interfaces that are installed on the system.
	 * @return the name of this transport interface.
	 *
	 */
	public String getTransportName()
	{
		return resBundle.getString("transport.usb.name");
	}
	
	/** Initialize the port.
	 * This method is called to initialize this transport using the objects stored settings.
	 * You should perform whatever setup you require here.  These objects may be serialized,
	 * however it isn't guaranteed that the underlying API classes are also serializable.
	 * As such you should store any user settings as non-transient fields, and setup the transport
	 * based on those settings here.  This method will be called whenever the port requires initialization.
	 * Note you may also call this method in your event handlers for when the user changes the
	 * transport settings.
	 * Your implementation should throw a TransportInitException if there isn't sufficient information
	 * to setup the transport.  Applications can catch this exception and use it to display the necessary
	 * settings dialog to the use.
	 * @exception TransportException thrown if there isn't sufficient info to setup the transport,
	 * or if another exception has occurred.
	 *
	 */
	public void initialize() throws TransportException
	{
		System.err.println("Beginning USBTransport.initialize()");
		if (connected)
		{
			close();
		}
		
		try
		{
			if ((host = HostFactory.getHost()) == null)
			{
				throw new RuntimeException("transport.usb.usbunavailable");
			}
			busses = new Bus [0];	// NPE guard
			host.addUSBListener(this);
			busses = host.getBusses();
			
			hubs = new Hub[busses.length];
			for (int i = 0; i < hubs.length; i++)
			{
				hubs[i] = new Hub(busses [i].getRootHub());
				for (int y = 1; y < 128; y++)
				{
					if (hubs[i].getDevice().getBus().getDevice(y) != null)
					{
						Device tmpdev = hubs[i].getDevice().getBus().getDevice(y);
						if (checkPDAType(tmpdev))
						{
							dev = tmpdev;
							conf = dev.getConfiguration();
							int numInterfaces = conf.getNumInterfaces();
							System.err.println("Num Interfaces: " + numInterfaces);
							int numEnds= conf.getInterface(0, 0).getNumEndpoints();
							System.err.println("Num Endpoints: " + numEnds);
							
							// Endpoints 2 & 3 are the correct ones to use!
							for (int endno = 2; endno < numEnds; endno++)
							{
								Endpoint end = conf.getInterface(0,0).getEndpoint(endno);
								System.err.println("\nEndpoint #" + endno + ": ");
								System.err.println("Address: " + end.getEndpointAddress() + ": ");
								if (end.isInput())
								{
									System.err.println("Input endpoint");
								}
								System.err.println("Max Packet Size: " + end.getMaxPacketSize());
								System.err.println("Type: " + end.getType());
							}
							
							break;
						}
					}
				}
			}
			
//			if (dev == null)
//			{
//				throw(new TransportException(new IOException(resBundle.getString("transport.usb.nosuchport")), TransportException.TRANSPORT_NOT_INITIALIZED));
//			}
//			else
			if (dev != null)
			{
				for (int i = 0; i < conf.getInterface(0,0).getNumEndpoints(); i++)
				{
					Endpoint end_tmp = conf.getInterface(0,0).getEndpoint(2);
					if (!"bulk".equals(end_tmp.getType()))
					{
						throw(new TransportException(new IOException("Endpoint(" + i + ") is not a bulk-capable endpoint"), TransportException.TRANSPORT_NOT_INITIALIZED));
					}
					if (end_tmp.isInput())
					{
						dis = new DataInputStream(end_tmp.getInputStream());
					}
					else
					{
						dos = new DataOutputStream(end_tmp.getOutputStream());
					}
				}

				connected = true;
				System.err.println("Socket and in/out-put streams created");
			}
		}
		catch (Throwable e)
		{
			throw (new TransportException(e));
		}
	}
	
	public boolean checkPDAType(Device dev1)
	{
		boolean test = false;
		
		if (dev1.getDeviceDescriptor().getVendorId() == PALM_VENDOR_ID ||
		dev1.getDeviceDescriptor().getVendorId() == HANDSPRING_VENDOR_ID)
		{
			test = true;
		}
		
		return test;
	}
	
	/** Initialize the port.
	 * This initializer is called when the port needs to be configured from a properties
	 * file.  This is necessary for when the jConduit is constructed in a text-only or daemon application,
	 * which is unable to display the GUI configuration panel.  The method accepts a transport ID number 'id',
	 * which should be used to differentiate the different ports defined in the properties file by using keys
	 * of the form "header.property.<id>".  This is necessary as such a property file may contain
	 * multiple sets of properties for different ports.
	 * Once the properties have been loaded, it is acceptable to call the initialize() method from within
	 * this method to initialize the connection, so long as the initialize() method contains no GUI code.
	 * @param properties a reference to the properties file containing configuration information.
	 * @param id the transport ID number to load data for.
	 * @exception TransportException if there is a problem initializing the transport.
	 *
	 */
	public void initialize(Properties properties, int id) throws TransportException
	{
		initialize();
	}
	
	/** Opens a read/write connection to the implemented transport. This method should open the transport
	 * device being implemented using default parameters.
	 * @exception TransportException any exception the underlying code may throw.
	 *
	 */
	public void open() throws TransportException
	{
		System.err.println("Opening USBTransport");
		initialize();
	}
	
	/** Completed on garbage removal of the implemented transport. This method should call close() on the
	 * transport device being implemented.
	 * @exception TransportException throws any required exception.
	 *
	 */
	public void finalize() throws TransportException
	{
		if (isConnected())
		{
			close();
		}
	}
	
	/** Closes the implemented transport. This method should close the transport device being implemented.
	 * @exception TransportException throws any required exception.
	 *
	 */
	public void close() throws TransportException
	{
		if (isConnected())
		{
			flush();
			System.err.println("Closing USBTransport");
			try
			{
				dis.close();
				dos.close();
				connected = false;
			}
			catch (java.io.IOException exc)
			{
				throw(new TransportException(exc));
			}
		}
	}
	
	/** Flushes the input buffer of any remaining data.
	 * @exception thrown when a problem occurs with flushing the stream.
	 *
	 */
	public void flush() throws TransportException
	{
		System.err.println("Flushing USBTransport");
		try
		{
			while (dis.available() > 0)
			{
				dis.read();
			}
			dos.flush();
		}
		catch (java.io.IOException exc)
		{
			throw(new TransportException(exc));
		}
	}
	
	/** Read a single byte from the underlying data stream. This method call should abstract the underlying
	 * data connection stream to allow the SLP protocol to read a single byte from the stream.
	 *
	 */
	public byte readByte()
	{
		try
		{
			return dis.readByte();
		}
		catch (NullPointerException exc)
		{
			// This is thrown because the transport is not initialized before the hotsync button is pressed!
			return 0;
		}
		catch(IOException exc)
		{
			return 0;
		}
	}
	
	/** Write an array of bytes to the underlying data stream. This method call should abstract the underlying
	 * data connection stream to allow the SLP protocol to write an array of bytes to the stream.
	 * @param data the bytes to be written to the underlying stream.
	 *
	 */
	public void writeBytes(byte[] data)
	{
		try
		{
			dos.write(data, 0, data.length);
		}
		catch (IOException exc)
		{
		}
	}
	
	private Hub getBusOf(Device dev) throws IOException
	{
		Bus		bus = dev.getBus();
		
		for (int i = 0; i < busses.length; i++)
		{
			if (bus == busses [i])
				return hubs [i];
		}
		System.err.println("what bus ??");
		return null;
	}
	
	public void busAdded(Bus bus) throws IOException
	{
		synchronized (busses)
		{
			Bus		newBusses [] = new Bus [busses.length + 1];
			Hub		newHubs [] = new Hub[newBusses.length];
			
			// old busses first
			System.arraycopy(busses, 0, newBusses, 0, busses.length);
			System.arraycopy(hubs, 0, newHubs, 0, busses.length);
			
			// new one always at the end (simpler)
			newBusses [busses.length] = bus;
			try
			{
				newHubs [busses.length] = new Hub(bus.getRootHub());
			} catch (IOException e)
			{
				// why?
				e.printStackTrace();
			}
			
			System.err.println("new bus: " + newHubs [busses.length]);
			
			busses = newBusses;
			hubs = newHubs;
		}
	}
	
	public void busRemoved(Bus bus) throws IOException
	{
		synchronized (busses)
		{
			Bus		newBusses [] = new Bus[busses.length - 1];
			Hub		newHubs [] = new Hub[newBusses.length];
			int		index, nodeIndex = -1;
			Hub		node = null;
			
			// which one went?
			for (int i = index = 0; i < busses.length; i++)
			{
				if (busses [i] == bus)
				{
					nodeIndex = i;
					node = hubs [i];
				} else
				{
					newBusses [index] = busses [i];
					newHubs [index] = hubs [i];
					index++;
				}
			}
			
			System.err.println("rm bus: " + node);
			
			busses = newBusses;
			hubs = newHubs;
		}
	}
	
	/** New device added.  */
	public void deviceAdded(Device dev)
	{
		try
		{
			open();
		}
		catch (TransportException exc)
		{
			System.err.println(exc);
		}
	}
	
	/** Device removed. */
	public void deviceRemoved(Device dev) throws IOException
	{
		try
		{
			close();
		}
		catch (TransportException exc)
		{
			System.err.println(exc);
		}
	}
	
	/** Getter for property busses.
	 * @return Value of property busses.
	 *
	 */
	public usb.core.Bus[] getBusses()
	{
		return this.busses;
	}
	
	/** Setter for property busses.
	 * @param busses New value of property busses.
	 *
	 */
	public void setBusses(usb.core.Bus[] busses)
	{
		this.busses = busses;
	}
	
	/** Getter for property host.
	 * @return Value of property host.
	 *
	 */
	public usb.core.Host getHost()
	{
		return host;
	}
	
	/** Setter for property host.
	 * @param host New value of property host.
	 *
	 */
	public void setHost(usb.core.Host host)
	{
		this.host = host;
	}
	
	/** Getter for property dis.
	 * @return Value of property dis.
	 *
	 */
	public java.io.DataInputStream getDis()
	{
		return dis;
	}
	
	/** Setter for property dis.
	 * @param dis New value of property dis.
	 *
	 */
	public void setDis(java.io.DataInputStream dis)
	{
		this.dis = dis;
	}
	
	/** Getter for property dos.
	 * @return Value of property dos.
	 *
	 */
	public java.io.DataOutputStream getDos()
	{
		return dos;
	}
	
	/** Setter for property dos.
	 * @param dos New value of property dos.
	 *
	 */
	public void setDos(java.io.DataOutputStream dos)
	{
		this.dos = dos;
	}
	
	/** Getter for property conf.
	 * @return Value of property conf.
	 *
	 */
	public usb.core.Configuration getConf()
	{
		return conf;
	}
	
	/** Setter for property conf.
	 * @param conf New value of property conf.
	 *
	 */
	public void setConf(usb.core.Configuration conf)
	{
		this.conf = conf;
	}
	
	/** Getter for property dev.
	 * @return Value of property dev.
	 *
	 */
	public usb.core.Device getDev()
	{
		return dev;
	}
	
	/** Setter for property dev.
	 * @param dev New value of property dev.
	 *
	 */
	public void setDev(usb.core.Device dev)
	{
		this.dev = dev;
	}
	
	/** Getter for property hubs.
	 * @return Value of property hubs.
	 *
	 */
	public usb.core.Hub[] getHubs()
	{
		return this.hubs;
	}
	
	/** Setter for property hubs.
	 * @param hubs New value of property hubs.
	 *
	 */
	public void setHubs(usb.core.Hub[] hubs)
	{
		this.hubs = hubs;
	}
	
	// --------------------------------------------------------------------------
	
	/** Constructs this transports configuration panel.
	 * @return a javax.swing.JPanel containing the transports settings panel.
	 */
	
	protected JPanel constructConfigPanel()
	{
		JPanel ret=new JPanel();
		
		// Settings for this panel:   - None
		JLabel usbLabel = new JLabel(resBundle.getString("transport.usb.usblabel"));
		okButton = new JButton(resBundle.getString("transport.usb.okbutton"));
		
		okButton.addActionListener(this);
		
		// Layout the components into the JPanel
		ret.setLayout(new GridLayout(2, 1));
		ret.add(usbLabel);
		
		return ret;
	} // end-method
	
	// --------------------------------------------------------------------------
	
	/** Method that is called whenever an action is performed.
	 * @param the action that was performed.
	 */
	
	public void actionPerformed(ActionEvent e)
	{
		if (e.getSource() instanceof JButton)
		{
			JButton btn = (JButton)e.getSource();

			if (btn == okButton)
			{
				try
				{
					initialize();
				}
				catch (TransportException ex)
				{
					// Display a dialog warning the user of the error.
					jSyncManager.GUIParts.DetailedErrorMessageDialog errdlg = new jSyncManager.GUIParts.DetailedErrorMessageDialog("Transport Exception");
				}
			}
		}
	}
}