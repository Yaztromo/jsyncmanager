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
// $Id: vObjectSet.java,v 1.8 2004/10/23 06:07:46 dingodave Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Conduit.Tools.vTypes.vCommon;

import java.io.*;
import java.util.*;

/**
 *
 * @author  dingodave
 */
public class vObjectSet extends LinkedList {
   private vResource resources = new vResource();
   
// ==========================================================================
    
   /** Creates a new instance of vObjectSet */
   public vObjectSet() {
   }
   
// --------------------------------------------------------------------------

   /** Creates a new instance of vObjectSet */
   public vObjectSet(String filepath) throws vParseException, IOException {
      vFoldedFile file = new vFoldedFile(filepath);
      parse(file);
   }

// --------------------------------------------------------------------------

   /** Creates a new instance of vObjectSet using an InputStreamReader for input.
     * @param reader the InputStreamReader to use for input.
     */
   public vObjectSet(InputStreamReader reader) throws vParseException, IOException {
      vFoldedFile file = new vFoldedFile(reader);
      parse(file);
   } // end-constructor

// --------------------------------------------------------------------------

   /** Creates a new instance of vObjectSet using an InputStream for input.
     * @param reader the InputStream to use for input.
     */
   public vObjectSet(InputStream reader) throws vParseException, IOException {
      this(new InputStreamReader(reader));
   } // end-constructor
   
// ==========================================================================
   
   protected void parse(vFoldedFile file) throws vParseException {
      try {
         String line = (String)file.getLine();

         while (line != null) {
//            if (line.startsWith(vObject.BEGIN + ":")) {
            vObject obj = getVObjectClass(file);
            if (obj != null) {
               this.add(obj);
            }
//            }
//            else {
//               if (line.startsWith(vObject.END + ":")) {
//                  file.incrementLineno();
//                  break;
//               }
//               else {
//                  if (line.length() > 0) {
//                     throw new vParseException("Invalid line outside of vObject in vObjectSet", 3);
//                  }
//               }
//            }

            file.incrementLineno();
            line = (String)file.getLine();
         }
      }
      catch (EOFException exc) {
         //Do nothing
      }
   }
    
// --------------------------------------------------------------------------
   
   public vObject getVObjectClass(vFoldedFile file) throws vParseException {
      vObject obj = null;
      String tmpstr = null;
      
      try {
         Class params[] = {Class.forName("org.jSyncManager.API.Conduit.Tools.vTypes.vCommon.vFoldedFile")};
         Object paramobjs[] = {file};

         String line = file.getLine();
         String tmpname = parseVObjectName(line);
         tmpstr = resources.get(tmpname, "VOBJECT." + tmpname.toUpperCase());
         if (tmpstr != null) {
            obj = (vObject)Class.forName(tmpstr).getConstructor(params).newInstance(paramobjs);
//            System.out.println(obj.format());
         }
      }
      catch (java.lang.ClassNotFoundException exc) {
         throw(new vParseException("Invalid object:\nNo such class found (" + tmpstr + "):\n" + exc.getMessage(), 3));
      }
      catch (java.lang.NoSuchMethodException exc) {
         throw(new vParseException("Invalid object:\nNo such constructor found (" + exc.getMessage(), 3));
      }
      catch (java.lang.InstantiationException exc) {
         throw(new vParseException("Invalid object: Instantiation Exception (" + tmpstr + ":\n" + exc.getMessage(), 3));
      }
      catch (java.lang.IllegalAccessException exc) {
         throw(new vParseException("Invalid object: Illegal Access (" + tmpstr + ":\n" + exc.getMessage(), 3));
      }
      catch (java.lang.reflect.InvocationTargetException exc) {
         throw(new vParseException(exc.getTargetException()));
      }
      catch (EOFException exc) {
         // Do nothing
      }
      
      return obj;
      
   } //end-method

// --------------------------------------------------------------------------

   protected String parseVObjectName(String line) throws vParseException {
      String tmpname = null;
      if (line.indexOf(":") < 0) {
         throw new vParseException(line, 3);
      }
      else {
         tmpname = line.substring(line.indexOf(":") + 1);
      }
      
      return tmpname;
   } // end-method

// ==========================================================================
    
   /** Getter for property emailTypes.
    * @return Value of property emailTypes.
    *
    */
   public HashMap getEmailTypes() {
      return resources.getAll("EMAIL");
   } //end-method
   
   
// --------------------------------------------------------------------------
    
   /** Getter for property addressTypes.
    * @return Value of property addressTypes.
    *
    */
   public HashMap getAddressTypes() {
      return resources.getAll("ADR");
   } //end-method
   
// --------------------------------------------------------------------------
    
   /** Getter for property phoneTypes.
    * @return Value of property phoneTypes.
    *
    */
   public HashMap getPhoneTypes() {
      return resources.getAll("TEL");
   } //end-method
   
// --------------------------------------------------------------------------
    
   /** Getter for property photoLogoTypes.
    * @return Value of property photoLogoTypes.
    *
    */
   public HashMap getLogoTypes() {
      return resources.getAll("LOGO");
   } //end-method
   
// --------------------------------------------------------------------------
    
   /** Getter for property photoLogoTypes.
    * @return Value of property photoLogoTypes.
    *
    */
   public HashMap getSoundTypes() {
      return resources.getAll("SOUND");
   } //end-method
   
// --------------------------------------------------------------------------
    
   /** Getter for property labelTypes.
    * @return Value of property labelTypes.
    *
    */
   public HashMap getLabelTypes() {
      return resources.getAll("LABEL");
   } //end-method
   
// --------------------------------------------------------------------------
    
   /** Getter for property keyTypes.
    * @return Value of property keyTypes.
    *
    */
   public HashMap getKeyTypes() {
      return resources.getAll("KEY");
   } //end-method
   
// --------------------------------------------------------------------------
    
   /** Getter for property photoLogoTypes.
    * @return Value of property photoLogoTypes.
    *
    */
   public HashMap getParamTypes() {
      return resources.getAll("PARAM");
   } //end-method
   
// --------------------------------------------------------------------------
    
   /** Getter for property photoLogoTypes.
    * @return Value of property photoLogoTypes.
    *
    */
   public HashMap getValueTypes() {
      return resources.getAll("VALUE");
   } //end-method
   
// --------------------------------------------------------------------------
    
   /** Getter for property photoLogoTypes.
    * @return Value of property photoLogoTypes.
    *
    */
   public HashMap getEncodingTypes() {
      return resources.getAll("ENCODING");
   } //end-method
   
// --------------------------------------------------------------------------
    
   /** Getter for property photoLogoTypes.
    * @return Value of property photoLogoTypes.
    *
    */
   public HashMap getNameTypes() {
      return resources.getAll("NAME");
   } //end-method
// ==========================================================================
    
}
