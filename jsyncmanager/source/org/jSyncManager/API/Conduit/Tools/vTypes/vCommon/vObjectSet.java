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
// $Id: vObjectSet.java,v 1.3 2004/08/07 05:59:25 dingodave Exp $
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
   public vObjectSet(String filepath) throws java.text.ParseException, IOException {
      vFoldedFile file = new vFoldedFile(filepath);
      int lineno = 0;
      parse(file, lineno);
   }
   
// ==========================================================================
   
   protected void parse(vFoldedFile file, int lineno) throws java.text.ParseException {
      String line = (String)file.get(lineno);
      
      line = (String)file.get(lineno);
      while (lineno < file.size() && line != null) {
         if (line.startsWith(vObject.BEGIN + ":")) {
//            System.err.println(lineno + ": " + line);
            vObject obj = getVObjectClass(file, lineno);
            lineno = obj.getLineno();
            this.add(obj);
         }
         else {
            if (line.startsWith(vObject.END + ":")) {
//               System.err.println(lineno + line);
               throw new java.text.ParseException("Invalid END line outside of vObject in vObjectSet", 0);
            }
            else {
               if (line.length() > 0) {
//                  System.err.println(lineno + line);
                  throw new java.text.ParseException("Invalid line outside of vObject in vObjectSet", 0);
               }
            }
         }
         
         if (lineno < file.size() - 1) {
            line = (String)file.get(lineno);
         }
         else {
            break;
         }
      }
   }
    
// --------------------------------------------------------------------------
   
   public vObject getVObjectClass(vFoldedFile file, int lineno) throws java.text.ParseException {
      vObject obj = null;
      String tmpstr = null;
      
      try {
         Class params[] = {Class.forName("org.jSyncManager.API.Conduit.Tools.vTypes.vCommon.vFoldedFile"), Class.forName("java.lang.Integer")};
         Object paramobjs[] = {file, new Integer(lineno)};

         String tmpname = parseVObjectName(file.getLine(lineno));
         tmpstr = resources.get(tmpname, "VOBJECT." + tmpname.toUpperCase());
         if (tmpstr != null) {
            obj = (vObject)Class.forName(tmpstr).getConstructor(params).newInstance(paramobjs);
//            System.out.println(obj.format());
         }
      }
      catch (java.lang.ClassNotFoundException exc) {
         throw(new java.text.ParseException("Invalid object:\nNo such class found (" + tmpstr + "):\n" + exc.getMessage(), 0));
      }
      catch (java.lang.NoSuchMethodException exc) {
         throw(new java.text.ParseException("Invalid object:\nNo such constructor found (" + exc.getMessage(), 0));
      }
      catch (java.lang.InstantiationException exc) {
         throw(new java.text.ParseException("Invalid object: Instantiation Exception (" + tmpstr + ":\n" + exc.getMessage(), 0));
      }
      catch (java.lang.IllegalAccessException exc) {
         throw(new java.text.ParseException("Invalid object: Illegal Access (" + tmpstr + ":\n" + exc.getMessage(), 0));
      }
      catch (java.lang.reflect.InvocationTargetException exc) {
         throw(new java.text.ParseException("Invalid invocation of " + tmpstr + ": " + exc.getTargetException().getMessage(), 0));
      }
      
      return obj;
      
   } //end-method

// --------------------------------------------------------------------------

   protected String parseVObjectName(String line) throws java.text.ParseException {
      String tmpname = null;
      if (line.indexOf(":") < 0) {
         throw new java.text.ParseException("Error parsing line: Invalid format\n(" + line + ")", 0);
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
