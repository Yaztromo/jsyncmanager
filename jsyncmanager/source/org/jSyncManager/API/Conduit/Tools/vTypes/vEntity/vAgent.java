/*
 * vAgent.java
 *
 * Created on April 9, 2004, 11:54 AM
 */

package org.jSyncManager.API.Conduit.Tools.vTypes.vEntity;

import java.io.*;

import org.jSyncManager.API.Conduit.Tools.JSXMLElement;

import org.jSyncManager.API.Conduit.Tools.vTypes.vCommon.*;
import org.jSyncManager.API.Conduit.Tools.vTypes.vCard;

/**
 *
 * @author  dingodave
 */
public class vAgent extends vCard {
   
   /** Creates a new instance of vAgent */
   public vAgent() {
      super();
   }
   
   public vAgent(vFoldedFile file, Integer lineno) throws java.text.ParseException {
      setLineno(lineno.intValue());
      parse(file, lineno.intValue());
   }
   
   /** Getter for property agentcard.
    * @return Value of property agentcard.
    *
    */
   public vCard getAgentcard() {
      return (vCard)this;
   }
   
   protected void parse(vFoldedFile file, int lineno) throws java.text.ParseException {
      setName(parseName(file.getLine(lineno)));
      setLineno(getLineno() + 1);
      vCard agentCard = new vCard(file, new Integer(getLineno()));
      getProperties().add(agentCard);
      setLineno(agentCard.getLineno());
   }
   
   public String format() {
      String tmpstr = this.getName() + ":\n";

      java.util.Enumeration iter = getProperties().elements();
      while (iter.hasMoreElements()) {
         vObject tmpobj = (vObject)iter.nextElement();
         tmpstr += tmpobj.format();
      }
      
      return tmpstr;
   }
   
   public String toString() {
      String tmpstr = this.getName() + ":\n";
      
      java.util.Enumeration iter = getProperties().elements();
      while (iter.hasMoreElements()) {
         vObject tmpobj = (vObject)iter.nextElement();
         tmpstr += tmpobj.toString();
      }
      
      return tmpstr;
   }
}
