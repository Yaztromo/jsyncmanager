/*
 * vPropertyGroup.java
 *
 * Created on April 6, 2004, 12:42 AM
 */

package org.jSyncManager.API.Protocol.Util.vTypes.vCommon;

import org.jSyncManager.API.Protocol.Util.JSXMLElement;

import org.jSyncManager.API.Protocol.Util.vTypes.vEntity.*;

/**
 *
 * @author  dingodave
 */
public class vPropertyGroup extends java.util.Vector {
   
   private String name = null;
   
   /** Creates a new instance of vPropertyGroup */
   public vPropertyGroup() {
      super(1,1);
   }
   
   public vPropertyGroup(String name) {
      this();
      setName(name);
   }
   
   public vPropertyGroup(String name, vProperty prop) {
      this(name);
      addElement(prop);
   }
   
   /** Getter for property name.
    * @return Value of property name.
    *
    */
   public java.lang.String getName() {
      return name;
   }
   
   /** Setter for property name.
    * @param name New value of property name.
    *
    */
   public void setName(java.lang.String name) {
      this.name = name;
   }

   public String format() {
      String tmpstr = new String();
      for (int i = 0; i < size(); i++) {
         tmpstr += getName() + "." + ((vProperty)elementAt(i)).format() + "\n";
      }
      
      return tmpstr;
   }

   public String toString() {
      String tmpstr = "Group: " + getName() + "\n";
      for (int i = 0; i < size(); i++) {
         tmpstr += ((vProperty)elementAt(i)).toString();
      }
      
      return tmpstr;
   }
}
