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
// $Id: Deleter.java,v 1.10 2003/09/09 22:08:36 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.Conduit.Deleter;

import org.jSyncManager.API.Conduit.*;
import org.jSyncManager.API.Protocol.Util.*;
import org.jSyncManager.API.Conduit.ConduitHandler;
import org.jSyncManager.API.Conduit.ConduitHandlerException;
import java.util.Vector;
import org.jSyncManager.API.Protocol.NotConnectedException;
import org.jSyncManager.API.Conduit.AbstractConduit;
import javax.swing.*;
import java.awt.event.*;
import java.awt.BorderLayout;

// ==========================================================================

/** The Deleter jConduit.  This jConduit allows the user to delete 
  * selected databases.  It is particularily useful in deleting the
  * data databases for ROM based application, which are otherwise
  * non-deletable.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2003/09/09 22:08:36 $.
  * @version $Revision: 1.10 $
  */

public final class Deleter extends AbstractConduit implements ItemListener {
   private transient boolean useNextSync=false;
   private transient Object dbList[]=null;
   private transient JCheckBox checkbox=null;

   private static final long serialVersionUID= 177539444703608152L;

// ==========================================================================

   /** Constructs a new instance of the Deleter jConduit.
     */
   public Deleter() {
   } // end-constructor

// ==========================================================================

   /** Retrieves the name of the class to use as the Conduits Resource Bundle.
     * @return the fully-qualified classname of the class to use as this jConduits resource bundle.
     */
   protected String getResourceBundleName() {
      return "org.jSyncManager.Conduit.Resources.Text.DeleterConduitResources";
   } // end-method

// --------------------------------------------------------------------------

   /** Returns the Deleter jConduits priority byte (-126).
     * @return the Deleter jConduits priority byte (-126).
     */
   public byte getPriority() {
      return (byte)-126;
   } // end-method

// --------------------------------------------------------------------------

   private void setState(boolean flag) {
      useNextSync = flag;
   } // end-method

// --------------------------------------------------------------------------

   /** This method is called when this jConduit is given the opportunity to synchronize.
     * @param conduithandler he handle to the active ConduitHandler to use for synchronization.
     * @exception NotConnectedException thrown if the connection to the Palm is lost.
     */
   public void startSync(ConduitHandler conduithandler, DLPUserInfo user) throws NotConnectedException {
      // This jConduit does nothing if this is a modem sync - log it and exit.
      if (conduithandler.isModemSync()) {
         conduithandler.postToLog(getConduitResourceBundle().getString("deleter.bypassmodemsync"));
         useNextSync=false;
         return;
      }
   
      DeleterSelectionFrame deleterselectionframe = null;
      if(!useNextSync) return;
      conduithandler.startTickles();
      if(deleterselectionframe == null) {
         deleterselectionframe = new DeleterSelectionFrame(conduithandler.getFrameHandle());
      }

      deleterselectionframe.setDeleter(this);

      for(int i = 0; i < conduithandler.getDatabaseInfoList().size(); i++) {
         if(!((DLPDatabaseInfo)conduithandler.getDatabaseInfoList().elementAt(i)).checkDatabaseFlag('\002')) {
            deleterselectionframe.addEntry(((DLPDatabaseInfo)conduithandler.getDatabaseInfoList().elementAt(i)).getName());
         }
      }

      deleterselectionframe.setVisible(true);
      conduithandler.stopTickles();

      if(deleterselectionframe.getState()) {
         for(int j = 0; j < dbList.length; j++) {
            try {
               conduithandler.setStatus(getConduitResourceBundle().getString("deleter.deletedb") + (String)dbList[j]);
               conduithandler.deleteDatabase((String)dbList[j]);
            } catch(ConduitHandlerException ex) {}
         }
      }
      setState(false);
      checkbox.setSelected(false);
   } // end-method

// --------------------------------------------------------------------------

   /** Constructs the configuration panel for this jConduit.
     * @return a JPanel containing the configuration widgets for the Deleter jConduit.
     */
   protected JPanel constructConfigPanel() {
      JPanel ret=new JPanel();
      checkbox=new JCheckBox(getConduitResourceBundle().getString("deleter.onoff.text"));
      checkbox.setSelected(false);
      checkbox.addItemListener(this);
      ret.setLayout(new BorderLayout());
      ret.add(checkbox, BorderLayout.CENTER);

      return ret;
   } // end-method

// --------------------------------------------------------------------------

   /** Sets the database list set for use during synchronization.
     * @param as the database list set to use during synchronization.
     */
   void setDbList(Object as[]) {
      dbList = as;
   } // end-method

// --------------------------------------------------------------------------

   /** ItemListener interface method.
     * @param e the ItemEvent to be processed.
     */
   public void itemStateChanged(ItemEvent e) {
      if (e.getItemSelectable()==checkbox) {
         setState(checkbox.isSelected());
      } /* endif */
   } // end-method

// ==========================================================================

} // end-class

