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
// $Id: vParseException.java,v 1.4 2004/10/22 05:24:46 dingodave Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Conduit.Tools.vTypes.vCommon;

import java.util.Vector;

import org.jSyncManager.API.Conduit.Tools.vTypes.vCommon.vResource;

/** Exception class for vTypes.
 * Accepts keys for use in localized output messages.
 *
 * @author  dingodave
 * <br>Last modified by: $Author: dingodave $ on $Date: 2004/10/22 05:24:46 $.
 * @version $Revision: 1.4 $
 */
public class vParseException extends java.lang.Exception {
   private static vResource vObjectResources = new vResource();

   /** Exception type mapped to <code>vObjectResournces.EXCEPTION.*</code> index. */
   private int error_type = -1;
   /** Vector holding item names for use in localized exception message. */
   private Vector names = null;
   
   /**
    * Creates a new instance of <code>vParseException</code> without detail message.
    */
   public vParseException() {
      super();
   }
   
   /**
    * Constructs an instance of <code>vParseException</code> with the specified detail message.
    * @param msg the detail message.
    */
   public vParseException(String msg) {
      super(msg);
   }
   
   /**
    * Constructs an instance of <code>vParseException</code> with the specified detail message.
    * @param type the type of error found.
    */
   public vParseException(int type) {
      super();
      error_type = type;
   }

   /**
    * Constructs an instance of <code>vParseException</code> with the specified detail message.
    * @param keyname The Property name which caused the exception.
    * @param type The type of exception message to be displayed.
    */
   public vParseException(String keyname, int type) {
      super();
      addKey(keyname);
      error_type = type;
   }
   
   /**
    * Constructs an instance of <code>vParseException</code> with the specified <code>Exception</code>.
    * @param cause The cause of the exception being thrown.
    */
   public vParseException(Throwable cause) {
      super(cause.getMessage());
      if (cause instanceof vParseException) {
         setError_type(((vParseException)cause).getError_type());
         setNames(((vParseException)cause).getNames());
      }
   }

   /** Adds a String representing the KEY name of the Property
    *  to the list of names for display in the message.
    * @param keyname String represetnation of the name of the Property 
    *  which caused the exception.
    */
   public void addKey(String keyname) {
      getNames().add(keyname);
   }
   
   /** Gets a localized exception message from vObjectResources.
    *  This message MUST exist in the current language reference.
    * @return String Localized message.
    */
   public String getMessage() {
      String msg = new String();
      
      msg += (String)vObjectResources.get("EXCEPTION.PARSE");
      if (error_type != -1 && error_type < vObjectResources.getAll("EXCEPTION").size()) {
         msg += ":\n";
         for (int i = 0; i < getNames().size(); i++) {
            if (i > 0) {
               msg += ", ";
            }
            msg += getName(i);
         }
         
         msg += " " + (String)vObjectResources.get("EXCEPTION", Integer.toString(getError_type()));
      }
      
      return msg;
   }
   
   /**
    * Getter for property error_type.
    * @return Value of property error_type.
    */
   public int getError_type() {
      return error_type;
   }
   
   /**
    * Setter for property error_type.
    * @param error_type New value of property error_type.
    */
   public void setError_type(int error_type) {
      this.error_type = error_type;
   }
   
   /**
    * Indexed Getter for property names.
    * @return Value of property names.
    */
   public String getName(int index) {
      return (String)names.elementAt(index);
   }
   
   /**
    * Getter for property names.
    * @return Value of property names.
    */
   public Vector getNames() {
      if (names == null) {
         names = new Vector(1,1);
      }
      return names;
   }
   
   /**
    * Setter for property names.
    * @param names New value of property names.
    */
   public void setNames(Vector names) {
      this.names = names;
   }
   
}
