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
// $Id: AbstractConduit.java,v 3.2 2003/11/20 18:16:38 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Conduit;

import java.io.Serializable;
import org.jSyncManager.API.Protocol.NotConnectedException;
import org.jSyncManager.API.Protocol.Util.DLPUserInfo;
import java.util.*;
import javax.swing.JPanel;

// ==========================================================================

/** The abstract class representing a jConduit. All jConduits are derived from this class. 
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2003/11/20 18:16:38 $.
  * @version $Revision: 3.2 $
  */

public abstract class AbstractConduit implements Serializable {
   /** A field to hold a resource bundle for this conduit, if available.   */
   protected transient ResourceBundle resources=null;

   /** A useful constant denoting high jConduit priority.                  */
   public static final byte HIGH_PRIORITY =     (byte)100;

   /** A useful constant denoting normal jConduit priority.                */
   public static final byte NORMAL_PRIORITY =     (byte)0;

   /** A useful constant denoting low jConduit priority.                   */
   public static final byte LOW_PRIORITY =     (byte)-100;

   /** Used to hold a local handle to a conduit configuration panel.       */
   protected transient JPanel configurationPanel = null;

   /** Used to track wether or not this jConduit has been initialized.     */
   private transient boolean initialized = false;

   /** A useful constant to denote when the parent settings dialogs
     * Cancel or Close buttons have been pressed.                         */
   public static final int CANCEL_BUTTON_PRESSED = 0; 

   /** A useful constant to denote when the parent settings dialogs 
     * OK button has been pressed.                                        */
   public static final int OK_BUTTON_PRESSED = 1;

   /** A useful constant to denote when the parent settings dialogs
     * Cancel or Close buttons have been pressed.                         */
   public static final int HELP_BUTTON_PRESSED = 2; 

// ==========================================================================

/** The constructor used to initialize new jConduits.
  * The default implementation does nothing.  You should ensure that if your jConduit
  * requires initialization when it is first installed, that this constructor is overridden.
  * Note that the default implementation of the jConduit loader will only call the no-parameter
  * constructor.  if you provide constructors that take parameters, they will not be called by 
  * the jConduit initializer.
  */

public AbstractConduit() {
   super();
} // end-constructor

// ==========================================================================

/** Returns the name of this jConduit for display.
  * The name should be a single line of text, with no breaks.
  * The text will be used by GUI applications for menus, tab labels, etc.
  * Hence, it should be short but descriptive.  For a longer description, use
  * getConduitDescription().  Note that this method will use the 
  * provided resource class to retreive the name, using the "conduit.name" key.
  * @see AbstractConduit#getConduitDescription
  * @return the name of this jConduit.
  * @exception MissingResourceException if the resource bundle can't be loaded.
  */

public final String getConduitName() throws MissingResourceException {
   if (resources==null) getConduitResourceBundle();
   return resources.getString("conduit.name");
} // end-method

// --------------------------------------------------------------------------

/** Returns the description of this jConduit for display.
  * The description should be a single line of text, with no breaks.
  * It is up to the displaying application to provide proper word-wrapping.
  * @return the description of this jConduit.  Note that this method will use the
  * jConduit provided resource class to retreive the description, using the "conduit.description" key.
  * @exception MissingResourceException if the resource bundle can't be loaded.
  */

public final String getConduitDescription() throws MissingResourceException {
   if (resources==null) getConduitResourceBundle();
   return resources.getString("conduit.description");
} // end-method

// --------------------------------------------------------------------------

/** Retrieves the name of the class to use as the Conduits Resource Bundle.
  * This method should return a String containing the fully-qualified classname
  * of the class to use for this jConduits textual resources.
  * You may return null from this method, however if you do so you're expected to 
  * override the getConduitName and getConduitDescription methods to return suitable data.
  * We suggest using Resource Bundles to ensure that your jConduits can be translated to other 
  * languages.
  * @return the fully-qualified classname of the class to use as this jConduits resource bundle.
  */

protected abstract String getResourceBundleName();

// --------------------------------------------------------------------------

/** Loads the resource bundle named by the getResourceBundleName method.
  * If the getResourceBundleName method returns null, or if it can't be loaded,
  * this method will throw a MissingResourceException.
  * @return the ResourceBundle object for this conduits resources.
  * @exception MissingResourceException thown if the ResourceBundle can't be loaded.
  */

protected final ResourceBundle getConduitResourceBundle() throws MissingResourceException {
   if (resources==null) resources=ResourceBundle.getBundle(getResourceBundleName());
   return resources;
} // end-method

// --------------------------------------------------------------------------

/** This method returns the jConduits priority byte.
  * The priority byte is used to determine when a jConduit should be run during synchronization.
  * The value is a signed byte, with 127 being highest priority, and -128 the lowest.
  * jConduits with a higher priority will be run first.  jConduits with the same priority are run in
  * an undefined order.  By default, jConduits will have priority 0.
  * Conduits that are a part of a suite of conduits should implement descending priority values to ensure
  * they are run in a predetermined ordes.
  * Please resist the temptation to use priority 127 and -128.  These should be reserved for 
  * core jSyncManager conduits which do maintenence tasks (such as Installer and Deleter).
  * Using the maximum and minimum priorities may interfere with correct operation of these tools.
  * For convienence, AbstractConduit defines constants HIGH_PRIORITY, NORMAL_PRIORITY, and LOW_PRIORITY.
  * @return the jConduits priority ordering byte.
  */

public byte getPriority() {
	return (byte) 0;
} // end-method

// --------------------------------------------------------------------------

/** This method is called when this jConduit is given the opportunity to synchronize.
  * The contents of this method should use the provided ConduitHandler object to perform
  * any necessary data IO between the host and the handheld.  If necessary, you may use the passed
  * DLPUserInfo object to distinguish between users.
  * @param conduitHandler the handle to the active ConduitHandler to use for synchronization.
  * @param user the user information object for the handhelds owner.
  * @exception NotConnectedException thrown if the connection to the Palm is lost during sync.
  */

public abstract void startSync(ConduitHandler conduitHandler, DLPUserInfo user) throws NotConnectedException;

// --------------------------------------------------------------------------

/** Returns the name of this jConduit.
  * @return the name of this jConduit.
  * @see AbstractConduit#getConduitName
  */

public String toString() {
	return getConduitName();
} // end-method

// --------------------------------------------------------------------------

/** Retrieves the configuration panel for this jConduit.
  * This configuration panel should be constructed by the constructConfigPanel method.
  * This method will call constructConfigPanel if the configurationPanel field is null.
  * This is done as configurationPanel is a transient field, so as to prevent it from being
  * serialized.  This will cause the constructConfigPanel method to be called
  * every time this method is called if constructConfigPanel returns null, however
  * this behaviour won't impact performance due to the very few instructions added to accomplish
  * this.  We'll save instructions in the long run for jConduits that do provide a configuration panel.
  * @return a JPanel containing whatever configuration widgets your jConduit requires.
  */

public final JPanel getConfigurationPanel() {
   if (configurationPanel==null) {
      configurationPanel=constructConfigPanel();
   }
   return configurationPanel;
} // end-method

// --------------------------------------------------------------------------

/** Constructs a configuration panel for this jConduit.
  * If your jConduit requires user supplied configuration information, you may
  * construct a JPanel here to be associated with your jConduit, which GUI applications can use
  * to display to the user prior to synchronization.  How this panel is accessed will be
  * application specific.  You may return null here to signify that no setting panel is required.
  * @return a JPanel containing whatever configuration widgets your jConduit requires.
  */

protected abstract JPanel constructConfigPanel();

// --------------------------------------------------------------------------

/** Cause this conduit to be initialized.
  * Initialization is done when a jConduit is loaded after serialization, and
  * gives the jConduit developer the opportunity to open files, prepare data sources,
  * or perform other tasks prior to synchronization.
  * Initialization is done just once per jConduit, either after it's been constructed,
  * or after it's been deserialized.
  */
public final void initialize() {
   if (!initialized) doInitialization();
} // end-method

// --------------------------------------------------------------------------

/** Perform this jconduit's initialization tasks.
  * Initialization is done when a jConduit is loaded after serialization, and
  * gives the jConduit developer the opportunity to open files, prepare data sources,
  * or perform other tasks prior to synchronization.
  * Initialization is done just once per jConduit, either after it's been constructed,
  * or after it's been deserialized.  jConduit developers should override this method if they
  * wish to perform any initialization tasks, otherwise the default is to do nothing.
  */
protected void doInitialization() {
   // Default -- do nothing.
} // end-method

// --------------------------------------------------------------------------

/** Informs the jConduit of when the jConduit dialogs action buttons were pressed.
  * By default, this method has a null implementation, but jConduit developers can override
  * this in order to be informed of when one of the dialog buttons are pressed.
  * @param action the action that was performed.
  * @see AbstractConduit#OK_BUTTON_PRESSED
  * @see AbstractConduit#CANCEL_BUTTON_PRESSED
  */
public void jConduitDialogActionPerformed(int action) {
   // Do nothing
} // end-method

// ==========================================================================

} // end-class

