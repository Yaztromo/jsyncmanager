/*
 * PropertySet.java
 *
 * Created on July 7, 2004, 9:31 AM
 */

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
