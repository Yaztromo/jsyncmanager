/*
 * vAgent.java
 *
 * Created on April 9, 2004, 11:54 AM
 */

package org.jSyncManager.API.Protocol.Util.vTypes.vCommon;

import java.io.*;

import org.jSyncManager.API.Protocol.Util.JSXMLElement;

import org.jSyncManager.API.Protocol.Util.vTypes.vCard;

/**
 *
 * @author  dingodave
 */
public class vAgent extends org.jSyncManager.API.Protocol.Util.vTypes.vCommon.vCardProperty {
   public final static String type = "AGENT:";
   private vCard agentcard = null;
   
   /** Creates a new instance of vAgent */
   public vAgent() {
      super();
   }
   
   public vAgent(java.io.BufferedReader reader) throws java.text.ParseException, java.io.IOException {
      agentcard = new vCard(reader);
   }
   
   /** Getter for property agentcard.
    * @return Value of property agentcard.
    *
    */
   public vCard getAgentcard() {
      return agentcard;
   }
   
   /** Setter for property agentcard.
    * @param agentcard New value of property agentcard.
    *
    */
   public void setAgentcard(vCard agentcard) {
      this.agentcard = agentcard;
   }
   
   public String format() {
      String tmpstr = type + "\n";
      tmpstr += getAgentcard().format();
      
      return tmpstr;
   }
   
   public String toString() {
      String tmpstr = type + "\n";
      tmpstr += getAgentcard().toString();
      
      return tmpstr;
   }
}
