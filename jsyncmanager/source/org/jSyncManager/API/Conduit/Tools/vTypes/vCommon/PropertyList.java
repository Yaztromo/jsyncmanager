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
// $Id: vProperty.java,v 1.1 2004/07/26 21:36:50 dingodave Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Conduit.Tools.vTypes.vCommon;

/**
 *
 * @author  dingodave
 */
public class PropertyList extends java.util.Vector {
   
   /** Creates a new instance of PropertySet */
   public PropertyList() {
      super(1,1);
   }

   public PropertyList(PropertyList newlist) {
      this();
      super.removeAllElements();
      super.addAll(newlist);
   }
   
   public boolean add(vProperty prop) {
      boolean result = true;
      if (prop.isSingleInstance() && this.contains(prop)) {
         result = false;
      }
      else {
         result = super.add(prop);
      }
      return result;
   }
   
   public boolean add(vObject prop) {
      boolean result = true;
      if (prop.isSingleInstance()) {
         if (this.contains(prop)) {
            result = false;
         }
      }
      else {
         result = super.add(prop);
      }
      return result;
   }
   
   public boolean contains(Object obj) {
      boolean result = false;
      
      for (int i = 0; i < this.size(); i++) {
         if (obj instanceof vObject) {
            if (((vObject)obj).getName().equals(((vObject)elementAt(i)).getName())) {
               result = true;
               break;
            }
         }
      }
      
      return result;
   }
}
