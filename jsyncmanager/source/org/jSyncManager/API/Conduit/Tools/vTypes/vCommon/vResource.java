/*
 * vResource.java
 *
 * Created on July 24, 2004, 4:47 PM
 */

package org.jSyncManager.API.Conduit.Tools.vTypes.vCommon;

import java.util.*;
import java.net.URL;

/**
 *
 * @author  dingodave
 */
public class vResource extends java.util.HashMap {
   // Static variables
   private static String basepath = "org.jSyncManager.API.Conduit.Tools.vTypes.Resources.Text.";
   private static java.util.ResourceBundle vResources = java.util.ResourceBundle.getBundle(basepath + "vObjectResources", java.util.Locale.getDefault());
   
   /** Additional resourceBundle file to pull into resource list for each 
    *  instantiation, can be null or non-existent in subclasses. */
   public java.util.ResourceBundle addtlResources = null;

   /** Creates a new instance of vResource */
   public vResource() {
   }
    
   /** Creates a new instance of vResource */
   public vResource(String newResource) {
      URL tmpurl = null;
      setAddtlResources(newResource);
      getAll();
   }
    
   /**
    * Retrieves all resources.
    * This method should be overridden in each subclass of vObject to look in 
    * class-specific resource files for additional non-generic resources.
    */
   protected void getAll() {
      java.util.Enumeration en = null;
      en = vResources.getKeys();
      if (!en.hasMoreElements()) {
         throw(new java.util.MissingResourceException("Missing base Resources","org.jSyncManager.API.Conduit.Tools.vTypes.Resources.Text.vResources", ""));
      }
      while (en.hasMoreElements()) {
         String key = (String)en.nextElement();
         Object value = vResources.getObject(key);
         put(key, value);
      }

      if (addtlResources != null) {
         en = addtlResources.getKeys();
         while (en.hasMoreElements()) {
            String key = (String)en.nextElement();
            Object value = addtlResources.getObject(key);
            put(key, value);
         }
      }
   } // end-method
   
// --------------------------------------------------------------------------
    
    /** Finds all resources starting with the given partial key.
    * @param partialkey String value of partial key to be searched for.
    * @return Enumeration of key values found. This can be an empty Enumeration, but not equal
    * to null.
    */
    
   public HashMap getAll(String partialkey) {
      HashMap map = new HashMap();
      String key = null;
      
      getAll();
      Iterator iter = entrySet().iterator();
      
      while (iter.hasNext()) {
         Map.Entry entry = (Map.Entry)iter.next();
         key = (String)entry.getKey();
         if (key.startsWith(partialkey)) {
            map.put(key, entry.getValue());
         }
      }
      return map;
   } //end-method
   
// --------------------------------------------------------------------------
    
   /**
    * Finds the first resource value with the given key.
    * @param key String value of key to be searched for.
    * @return String value of found key, or null if not found.
    */   
   public String get(String key) {
      String value = null;
      HashMap tmphash = getAll(key);
      
      if (!tmphash.isEmpty()) {
         Iterator iter = tmphash.entrySet().iterator();
         Map.Entry entry = (Map.Entry)iter.next();
         if (((String)entry.getKey()).equalsIgnoreCase(key)) {
            value = (String)entry.getValue();
         }
      }
      return value;
   }
   
   /**
    * Getter for property addtlResources.
    * @return Value of property addtlResources.
    */
   public java.util.ResourceBundle getAddtlResources() {
      return addtlResources;
   }
   
   /**
    * Setter for property addtlResources.
    * @param addtlResources New value of property addtlResources.
    *
    * @throws PropertyVetoException if some vetoable listeners reject the new value
    */
   public void setAddtlResources(java.util.ResourceBundle addtlResources) {
      this.addtlResources = addtlResources;
   } //end-method
   
   /**
    * Setter for property addtlResources.
    * @param addtlResources New value of property addtlResources.
    *
    * @throws PropertyVetoException if some vetoable listeners reject the new value
    */
   public void setAddtlResources(String addtlResources) {
      if (!addtlResources.startsWith(basepath)) {
         addtlResources = basepath + addtlResources;
      }
      try {
         this.addtlResources = java.util.ResourceBundle.getBundle(addtlResources, java.util.Locale.getDefault());
      }
      catch (MissingResourceException exc) {
      }
      catch (NullPointerException exc) {
      }
   } //end-method
}
