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
// $Id: vAgent.java,v 1.2 2004/07/26 23:30:40 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Conduit.Tools.vTypes.vEntity;

import java.io.*;

import org.jSyncManager.API.Protocol.Util.StdApps.AddressRecord;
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
   
   public AddressRecord getRecord(AddressRecord rec) {
      rec.setNote(toString());
      return rec;
   }
}
