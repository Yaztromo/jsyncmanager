// --------------------------------------------------------------------------
// The jSyncManager Project -- Source File.
// Copyright (c) 1998 - 2004 Brad BARCLAY <bbarclay@jsyncmanager.org>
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
// $Id: PluckerDatabase.java,v 1.7 2005/01/17 23:08:29 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util.ExtApps.Plucker;

import org.jSyncManager.API.Protocol.Util.ExtApps.Plucker.Metadata.*;
import org.jSyncManager.API.Protocol.Util.ExtApps.Plucker.Paragraph.*;
import org.jSyncManager.API.Protocol.Util.*;
import org.jSyncManager.API.Protocol.Util.ParseException;
import org.jSyncManager.API.Tools.UnsignedByte;
import org.jSyncManager.API.Tools.PalmDataTypes.Bitmaps.*;

import java.net.*;
import java.util.Vector;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;

import javax.xml.parsers.*;
import org.w3c.dom.*;

// ==========================================================================

/** 
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2005/01/17 23:08:29 $.
  * @version $Revision: 1.7 $
  */

public class PluckerDatabase extends DLPDatabase {

   private PluckerURLDataRecord urlData = null;
   private PluckerURLHandlerRecord urlHandler = null;
   private PluckerExternalBookmarkRecord extBookmarks = null;
   private PluckerIndexRecord index = null;
   private int nextRecordIndex = 0;
   private int nextUniqueID = 0;
   
   private static final int NO_LIST = 0;
   private static final int UNORDERED_LIST = 1;
   private static final int ORDERED_LIST = 2;
   private static final int DETAILED_LIST = 3;

// ==========================================================================

/** PluckerDatabase constructor.
  * @param info DLPDatabaseInfo block.
  */
public PluckerDatabase(DLPDatabaseInfo info) {
   super(false, info);
} // end-constructor

// --------------------------------------------------------------------------

/** A constructor to cnstruct a new PluckerDatabase instance from the specified DLPDatabase instance.
  * Note that the passed DLPDatabase instance should be a Plucker format database.
  * @param db the Plucker formatted database to be parsed.
  * @exception ParseException thrown if we run into something we can't otherwise deal with.
  */
public PluckerDatabase(DLPDatabase db) throws ParseException {
   setIsResourceDB(db.isResourceDB());
   setDatabaseInfo(db.getDatabaseInfo());
   
   setApplicationBlock(new PluckerAppBlock(db.getApplicationBlock()));

   // Parse all of the data elements.
   Vector v = new Vector();
   
   // The first record should always be the index record
   PluckerIndexRecord index = new PluckerIndexRecord((DLPRecord)db.getElement(0));
   v.addElement(index);
   
   // Parse the rest of the records accordingly
   for(int j=1;j<db.getElements();j++) {
      try {
         PluckerAbstractDataRecord tmp = parseRecord((DLPRecord)db.getElement(j), index);
         if (tmp==null) continue;
         else v.addElement(tmp);
      } catch (ParseException e) {
         //System.out.println(e);
         //e.printStackTrace(System.err);
         v.addElement(null);
         continue;
      } // end-catch
   } // end-for
   
   // Now use our new vector as our data vector.
   this.data = v;
   
   // Done!
} // end-constructor

// --------------------------------------------------------------------------

/** A constructor to build a new PluckerDatabase instance from the data at the specified URL.
  * Note that this constructor currently has a number of limitations, including:
  * <UL>
  * <LI> Only HTML files are currently parsable.  RSS/XML files are not yet supported.
  * <LI> The depth value is currently ignored.  This will be implemented in an upcoming release.
  * <LI> Images are currently not supported as we haven't implemented GIF/JPG/PNG to Palm Image format conversion yet.
  * </UL>
  * @param home the URL of the root document to start parsing at.
  * @param depth the depth to parse down to.  A depth of 1 signifies parsing this document only, 2 includes all links, 3 includes all links of links, etc.
  * @param appBlock the Plucker App Block to use with this database.
  * @param defaultCategories the default categories to use for this database.
  * @param compressionType the type from PluckerIndexRecord denoting the type of compression to use for compressable records.
  * @exception Exception thrown if we run into something we can't otherwise deal with.
  */
public PluckerDatabase(URL home, int depth, PluckerAppBlock appBlock, String[] defaultCategories, char compressionType) throws Exception {
   initInstanceFromURL(home, depth, appBlock, defaultCategories, compressionType);
} // end-constructor

// --------------------------------------------------------------------------

/** A constructor to build a new PluckerDatabase instance from the data at the specified URL.
  * Note that this constructor currently has a number of limitations, including:
  * <UL>
  * <LI> Only HTML files are currently parsable.  RSS/XML files are not yet supported.
  * <LI> The depth value is currently ignored.  This will be implemented in an upcoming release.
  * <LI> Images are currently not supported as we haven't implemented GIF/JPG/PNG to Palm Image format conversion yet.
  * </UL>
  * @param home the URL of the root document to start parsing at.
  * @param depth the depth to parse down to.  A depth of 1 signifies parsing this document only, 2 includes all links, 3 includes all links of links, etc.
  * @param title the title for this database's icon.
  * @param version the version string for this database.
  * @param primaryIcon the primary icon for this database.
  * @param smallIcon the small icon for this database.
  * @param defaultCategories the default categories to use for this database.
  * @param compressionType the type from PluckerIndexRecord denoting the type of compression to use for compressable records.
  * @exception Exception thrown if we run into something we can't otherwise deal with.
  */
public PluckerDatabase(URL home, int depth, String title, String version, Bitmap primaryIcon, Bitmap smallIcon, String[] defaultCategories, char compressionType) throws Exception {
   // Put together all of the record objects we're going to need.
   PluckerAppBlock appBlock = new PluckerAppBlock();
   appBlock.setTitle(title);
   appBlock.setVersionInfo(version);
   appBlock.setPrimaryIcon(primaryIcon);
   appBlock.setSmallIcon(smallIcon);

   initInstanceFromURL(home, depth, appBlock, defaultCategories, compressionType);
} // end-constructor

// --------------------------------------------------------------------------

/** A constructor to build a new PluckerDatabase instance from the data at the specified URL.
  * This constructor will use the default compression type (Zlib compression).
  * Note that this constructor currently has a number of limitations, including:
  * <UL>
  * <LI> Only HTML files are currently parsable.  RSS/XML files are not yet supported.
  * <LI> The depth value is currently ignored.  This will be implemented in an upcoming release.
  * <LI> Images are currently not supported as we haven't implemented GIF/JPG/PNG to Palm Image format conversion yet.
  * </UL>
  * @param home the URL of the root document to start parsing at.
  * @param depth the depth to parse down to.  A depth of 1 signifies parsing this document only, 2 includes all links, 3 includes all links of links, etc.
  * @param appBlock the Plucker App Block to use with this database.
  * @param defaultCategories the default categories to use for this database.
  * @exception Exception thrown if we run into something we can't otherwise deal with.
  */
public PluckerDatabase(URL home, int depth, PluckerAppBlock appBlock, String[] defaultCategories) throws Exception {
   this(home, depth, appBlock, defaultCategories, PluckerIndexRecord.ZLIB_COMPRESSION);
} // end-constructor

// --------------------------------------------------------------------------

/** A constructor to build a new PluckerDatabase instance from the data at the specified URL.
  * This constructor will use the default compression type (Zlib compression).
  * Note that this constructor currently has a number of limitations, including:
  * <UL>
  * <LI> Only HTML files are currently parsable.  RSS/XML files are not yet supported.
  * <LI> The depth value is currently ignored.  This will be implemented in an upcoming release.
  * <LI> Images are currently not supported as we haven't implemented GIF/JPG/PNG to Palm Image format conversion yet.
  * </UL>
  * @param home the URL of the root document to start parsing at.
  * @param depth the depth to parse down to.  A depth of 1 signifies parsing this document only, 2 includes all links, 3 includes all links of links, etc.
  * @param title the title for this database's icon.
  * @param version the version string for this database.
  * @param primaryIcon the primary icon for this database.
  * @param smallIcon the small icon for this database.
  * @param defaultCategories the default categories to use for this database.
  * @exception Exception thrown if we run into something we can't otherwise deal with.
  */
public PluckerDatabase(URL home, int depth, String title, String version, Bitmap primaryIcon, Bitmap smallIcon, String[] defaultCategories) throws Exception {
   this(home, depth, title, version, primaryIcon, smallIcon, defaultCategories, PluckerIndexRecord.ZLIB_COMPRESSION);
} // end-constructor

// ==========================================================================

private static PluckerAbstractDataRecord parseRecord(DLPRecord rec, PluckerIndexRecord index) throws ParseException {
   // Index 6 has the record type identifier
   switch (rec.getData()[6]) {
      case PluckerAbstractDataRecord.DATATYPE_PHTML:
      case PluckerAbstractDataRecord.DATATYPE_PHTML_COMPRESSED:
         return new PluckerTextRecord(rec, index);
      case PluckerAbstractDataRecord.DATATYPE_TBMP:
      case PluckerAbstractDataRecord.DATATYPE_TBMP_COMPRESSED:
         return new PluckerImageRecord(rec, index);
      case PluckerAbstractDataRecord.DATATYPE_MAILTO:
         return new PluckerMailtoRecord(rec, index);
      case PluckerAbstractDataRecord.DATATYPE_LINK_INDEX:
         return new PluckerURLHandlerRecord(rec, index);
      case PluckerAbstractDataRecord.DATATYPE_LINKS:
      case PluckerAbstractDataRecord.DATATYPE_LINKS_COMPRESSED:
         return new PluckerURLDataRecord(rec, index);
      case PluckerAbstractDataRecord.DATATYPE_BOOKMARKS:
         return new PluckerExternalBookmarkRecord(rec, index);
      case PluckerAbstractDataRecord.DATATYPE_CATEGORY:
         return new PluckerDefaultCategoryRecord(rec, index);
      case PluckerAbstractDataRecord.DATATYPE_METADATA:
         return new PluckerMetadataRecord(rec, index);
      case PluckerAbstractDataRecord.DATATYPE_TABLE:
      case PluckerAbstractDataRecord.DATATYPE_TABLE_COMPRESSED:
         return new PluckerTableDataRecord(rec, index);
      case PluckerAbstractDataRecord.DATATYPE_STYLE_SHEET:
      case PluckerAbstractDataRecord.DATATYPE_FONT_PAGE:
      default:
         System.err.println("Attempted to parse an unknown/unimplemented record type: "+rec.getData()[6]);
   } // end-switch
   
   return null;
} // end-method

// --------------------------------------------------------------------------

public static void main(String args[]) throws Exception {
   if (args==null || args.length==0) {
      System.out.println("You must supply a URL or PDB filename as the parameter for this command.");
      System.exit(1);
   } // end-if

   if (args[0].endsWith("html")) {
      String[] cats = { "Test" };
      byte[] iconData = new byte[16*16];
      Bitmap icon = new Bitmap(iconData);

      PluckerDatabase pdb = new PluckerDatabase(new URL(args[0]), 0, "TestDoc", "1.0", icon, icon, cats, PluckerIndexRecord.NO_COMPRESSION);
      System.out.println(pdb.toString());

      pdb.exportDatabase(".");
   } else {
      DLPDatabase db = DLPDatabase.importFromFile(args[0]);
      PluckerDatabase pdb = new PluckerDatabase(db);
      System.out.println(pdb.toString());
   } // end-if
} // end-method

// --------------------------------------------------------------------------

/** Instantiate this instance from the data at the specified URL.
  * Note that this method currently has a number of limitations, including:
  * <UL>
  * <LI> Only HTML files are currently parsable.  RSS/XML files are not yet supported.
  * <LI> The depth value is currently ignored.  This will be implemented in an upcoming release.
  * <LI> Images are currently not supported as we haven't implemented GIF/JPG/PNG to Palm Image format conversion yet.
  * </UL>
  * @param home the URL of the root document to start parsing at.
  * @param depth the depth to parse down to.  A depth of 1 signifies parsing this document only, 2 includes all links, 3 includes all links of links, etc.
  * @param appBlock the Plucker App Block to use with this database.
  * @param defaultCategories the default categories to use for this database.
  * @param compressionType the type of compression to use (see PluckerIndexRecord for values).
  * @see org.jSyncManager.API.Protocol.Util.ExtApps.Plucker.PluckerIndexRecord#ZLIB_COMPRESSION
  * @see org.jSyncManager.API.Protocol.Util.ExtApps.Plucker.PluckerIndexRecord#DOC_COMPRESSION
  * @see org.jSyncManager.API.Protocol.Util.ExtApps.Plucker.PluckerIndexRecord#NO_COMPRESSION
  * @exception Exception thrown if anything goes awry that we can't otherwise deal with.
  */
protected void initInstanceFromURL(URL home, int depth, PluckerAppBlock appBlock, String[] defaultCategories, char compressionType) throws Exception {
   PluckerTextRecord homeRoot = initialize(appBlock, defaultCategories, compressionType);
   parseXHTMLData(home, homeRoot, 6, 8, depth);
} // end-method

// --------------------------------------------------------------------------

/** Instantiate this instance from the data at the specified URL.
  * Note that this method currently has a number of limitations, including:
  * <UL>
  * <LI> Only HTML files are currently parsable.  RSS/XML files are not yet supported.
  * <LI> The depth value is currently ignored.  This will be implemented in an upcoming release.
  * <LI> Images are currently not supported as we haven't implemented GIF/JPG/PNG to Palm Image format conversion yet.
  * </UL>
  * @param home the URL of the root document to start parsing at.
  * @param depth the depth to parse down to.  A depth of 1 signifies parsing this document only, 2 includes all links, 3 includes all links of links, etc.
  * @param appBlock the Plucker App Block to use with this database.
  * @param defaultCategories the default categories to use for this database.
  * @param compressionType the type of compression to use (see PluckerIndexRecord for values).
  * @see org.jSyncManager.API.Protocol.Util.ExtApps.Plucker.PluckerIndexRecord#ZLIB_COMPRESSION
  * @see org.jSyncManager.API.Protocol.Util.ExtApps.Plucker.PluckerIndexRecord#DOC_COMPRESSION
  * @see org.jSyncManager.API.Protocol.Util.ExtApps.Plucker.PluckerIndexRecord#NO_COMPRESSION
  * @exception Exception thrown if anything goes awry that we can't otherwise deal with.
  */
protected void initInstanceFromDOM(Document doc, int depth, PluckerAppBlock appBlock, String[] defaultCategories, char compressionType) throws Exception {
   PluckerTextRecord homeRoot = initialize(appBlock, defaultCategories, compressionType);
   parseDOMTree(doc, homeRoot, 6, 8, depth);
} // end-method

// --------------------------------------------------------------------------

protected PluckerTextRecord initialize(PluckerAppBlock appBlock, String[] defaultCategories, char compressionType) throws Exception {
   // Put together all of the record objects we're going to need.
   index = new PluckerIndexRecord();
   PluckerMetadataRecord metadata = new PluckerMetadataRecord();
   PluckerDefaultCategoryRecord categories = new PluckerDefaultCategoryRecord();
   urlHandler = new PluckerURLHandlerRecord();
   urlData = new PluckerURLDataRecord();
   extBookmarks = new PluckerExternalBookmarkRecord();
   
   DLPDatabaseInfo dbInfo = new DLPDatabaseInfo();
   
   int currDepth = 0;
   nextUniqueID = 2;

// ..........................................................................

   // Set the database info block
   dbInfo.setBackupTime(new DLP_Date());
   dbInfo.setCreationTime(new DLP_Date());
   dbInfo.setModificationTime(new DLP_Date());

   dbInfo.setCreatorID("Plkr");      // "Plkr"
   dbInfo.setTypeID("Data");         // "Data"
   dbInfo.setModificationNumber(0);
   dbInfo.setVersion(1);
   dbInfo.setName(appBlock.getTitle());
   dbInfo.setDatabaseFlags(DLPDatabase.BACKUP_FLAG);
   dbInfo.setDatabaseIndex(DLPDatabaseInfo.UNKNOWN_DB_INDEX);
   dbInfo.setMiscFlags(DLPDatabaseInfo.RAM_BASED);

   setDatabaseInfo(dbInfo);

// ..........................................................................

   // Set the application block
   setApplicationBlock(appBlock);

// ..........................................................................
   
   // Init the index record
   index.setIndex((char)0);
   index.setCompressionType(compressionType);
   index.setReservedRecordID(PluckerIndexRecord.DEFAULT_CATEGORY_RESERVED_TYPE, (char)2);
   index.setReservedRecordID(PluckerIndexRecord.METADATA_RESERVED_TYPE, (char)3);
   index.setReservedRecordID(PluckerIndexRecord.URL_HANDLING_RESERVED_TYPE, (char)4);
   index.setReservedRecordID(PluckerIndexRecord.EXTERNAL_BOOKMARKS_RESERVED_TYPE, (char)5);
   index.setReservedRecordID(PluckerIndexRecord.HOME_RESERVED_TYPE, (char)6);

   addElement(index);

// ..........................................................................

   // Init the default category record
   categories.setIndex((char)1);
   categories.setDefaultCategories(defaultCategories);
   categories.setIndexRecord(index);
   categories.setUniqueID((char)nextUniqueID++);
   addElement(categories);

// ..........................................................................
   
   // Init the metadata record
   metadata.setIndex((char)2);
   
   PublicationDateSubrecord pubDate = new PublicationDateSubrecord();
   pubDate.setDate();   // Sets the publication date to todays date.
   metadata.addSubRecord(pubDate);

   TitleSubrecord title = new TitleSubrecord();
   
   metadata.setIndexRecord(index);
   metadata.setUniqueID((char)nextUniqueID++);
   addElement(metadata);

// ..........................................................................

   // Init the URL handling record
   urlHandler.setIndex((char)3);

   urlHandler.setIndexRecord(index);
   urlHandler.setUniqueID((char)nextUniqueID++);
   addElement(urlHandler);

// ..........................................................................

   // Init the external bookmarks record
   extBookmarks.setIndex((char)4);

   extBookmarks.setIndexRecord(index);
   extBookmarks.setUniqueID((char)nextUniqueID++);
   addElement(extBookmarks);

// ..........................................................................

   // Set-up our root plucker document
   PluckerTextRecord homeRoot = new PluckerTextRecord(index);
   homeRoot.setIndex((char)5);
   homeRoot.setUniqueID((char)nextUniqueID++);
   addElement(homeRoot);
   
   return homeRoot;
} // end-method

// --------------------------------------------------------------------------

protected void parseXHTMLData(URL home, PluckerTextRecord homeRoot, int index, int id, int depth) throws Exception {
   // Parse the HTML and init the data records.
   DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
   dbf.setValidating(false);
   Document doc = dbf.newDocumentBuilder().parse(home.openStream());
   parseDOMDocument(doc, home, homeRoot, index, id, depth);
} // end-method

// --------------------------------------------------------------------------

protected void parseDOMTree(Document doc, PluckerTextRecord homeRoot, int index, int id, int depth) throws Exception {
   parseDOMDocument(doc, null, homeRoot, index, id, depth);
} // end-method

// --------------------------------------------------------------------------

protected void parseHTMLData(URL home, PluckerTextRecord homeRoot, int index, int id, int depth) throws Exception {

} // end-method

// --------------------------------------------------------------------------

protected void parseDOMDocument(Document doc, URL home, PluckerTextRecord homeRoot, int index, int id, int depth) throws Exception {
   int paragraphNum = 0;
   
   // Get the body and start parsing
   NodeList body = doc.getElementsByTagName("BODY");
   if (body==null || body.getLength()==0) body=doc.getElementsByTagName("body");
   if (body==null || body.getLength()==0) throw new Exception("Unable to find the body of the document!  Aborting...");
   
   NodeList bodyContents = body.item(0).getChildNodes();
   
   PluckerTextRecord nextTextRec = homeRoot;
   
   for(int i=0;i<bodyContents.getLength();i++) {
      Node n = bodyContents.item(i);
      n.normalize();
      ParagraphData pd = new ParagraphData();
      nextTextRec.addParagraph(pd);
      handleNode(n, pd, index, id, depth, paragraphNum++, home, 0, 0);
      
      if (nextTextRec.getTotalParagraphSize() > 32*1024) {
         // That last record took us over the limit.  Mark the current record as continued and start
         // a new record.
         
         nextTextRec.removeParagraph(pd);
         nextTextRec.setFlag(PluckerAbstractDataRecord.RECORD_CONTINUED_FLAG);

         nextTextRec = new PluckerTextRecord(this.index);
         nextTextRec.setIndex((char)nextRecordIndex++);
         nextTextRec.setUniqueID((char)nextUniqueID++);
         addElement(nextTextRec);
         nextTextRec.addParagraph(pd);
      } // end-if
   } // end-for
} // end-method

// --------------------------------------------------------------------------

protected String dumpNode(Node n) {
   StringBuffer sb = new StringBuffer();
   sb.append("NODE NAME:        ").append(n.getNodeName()).append('\n');
   sb.append("VALUE:            ").append(n.getNodeValue()).append('\n');
   NodeList nl = n.getChildNodes();
   
   for(int i=0;i<nl.getLength();i++) {
      sb.append(dumpNode(nl.item(i)));
   } // end-for
   
   return sb.toString();
} // end-method

// --------------------------------------------------------------------------

protected void handleText(Node n, FunctionAcceptorInterface pd) {
   String s = n.getNodeValue();
   if (s == null || s.equals("\n") || s.equals("\r") || s.equals("\n\r") || s.equals("\r\n")) return;
   pd.addFunction(new TextString(n.getNodeValue()));
} // end-method

// --------------------------------------------------------------------------

protected void handleH1(Node n, FunctionAcceptorInterface pd) {
   SetFontFunction ret = new SetFontFunction(SetFontFunction.HEADER_1_TEXT);
   pd.addFunction(ret);
} // end-method

// --------------------------------------------------------------------------

protected void handleH2(Node n, FunctionAcceptorInterface pd) {
   SetFontFunction ret = new SetFontFunction(SetFontFunction.HEADER_2_TEXT);
   pd.addFunction(ret);
} // end-method

// --------------------------------------------------------------------------

protected void handleH3(Node n, FunctionAcceptorInterface pd) {
   SetFontFunction ret = new SetFontFunction(SetFontFunction.HEADER_3_TEXT);
   pd.addFunction(ret);
} // end-method

// --------------------------------------------------------------------------

protected void handleH4(Node n, FunctionAcceptorInterface pd) {
   SetFontFunction ret = new SetFontFunction(SetFontFunction.HEADER_4_TEXT);
   pd.addFunction(ret);
} // end-method

// --------------------------------------------------------------------------

protected void handleH5(Node n, FunctionAcceptorInterface pd) {
   SetFontFunction ret = new SetFontFunction(SetFontFunction.HEADER_5_TEXT);
   pd.addFunction(ret);
} // end-method

// --------------------------------------------------------------------------

protected void handleH6(Node n, FunctionAcceptorInterface pd) {
   SetFontFunction ret = new SetFontFunction(SetFontFunction.HEADER_6_TEXT);
   pd.addFunction(ret);
} // end-method

// --------------------------------------------------------------------------

protected void handleB(Node n, FunctionAcceptorInterface pd) {
   SetFontFunction ret = new SetFontFunction(SetFontFunction.BOLD_TEXT);
   pd.addFunction(ret);
} // end-method

// --------------------------------------------------------------------------

protected void handleTT(Node n, FunctionAcceptorInterface pd) {
   SetFontFunction ret = new SetFontFunction(SetFontFunction.FIXED_WIDTH_TEXT);
   pd.addFunction(ret);
} // end-method

// --------------------------------------------------------------------------

protected void handleSmall(Node n, FunctionAcceptorInterface pd) {
   SetFontFunction ret = new SetFontFunction(SetFontFunction.SMALL_TEXT);
   pd.addFunction(ret);
} // end-method

// --------------------------------------------------------------------------

protected void handleSub(Node n, FunctionAcceptorInterface pd) {
   SetFontFunction ret = new SetFontFunction(SetFontFunction.SUBSCRIPT_TEXT);
   pd.addFunction(ret);
} // end-method

// --------------------------------------------------------------------------

protected void handleSup(Node n, FunctionAcceptorInterface pd) {
   SetFontFunction ret = new SetFontFunction(SetFontFunction.SUPERSCRIPT_TEXT);
   pd.addFunction(ret);
} // end-method

// --------------------------------------------------------------------------

protected void handleRegular(Node n, FunctionAcceptorInterface pd) {
   SetFontFunction ret = new SetFontFunction(SetFontFunction.REGULAR_TEXT);
   pd.addFunction(ret);
} // end-method

// --------------------------------------------------------------------------

protected void handleEndLink(Node n, FunctionAcceptorInterface pd) {
   EndLinkFunction ret = new EndLinkFunction();
   pd.addFunction(ret);
} // end-method

// --------------------------------------------------------------------------

protected void handleA(Node n, FunctionAcceptorInterface pd, int index, int id, int depth, int paragraphNum, URL url) throws Exception {
   // Find out if this is an internal or external link
   boolean paragraphLink = false;
   int myID = id;

   // Parse apart the HTML data
   NamedNodeMap attribs = n.getAttributes();
   Node hrefNode;
   hrefNode = attribs.getNamedItem("HREF");
   if(hrefNode == null) hrefNode = attribs.getNamedItem("href");
   if(hrefNode == null) {
      // There is no HREF, this must just be a named anchor.
      // FIXME -- we need to flag this position somehow so instances of the anchor links can find this point.
      return;
   } // end-if

   String addrStr = hrefNode.getNodeValue();
   URL addr;
   
   try {
      addr = new URL(addrStr);
   } catch (MalformedURLException e) {
      // Try to build the full URL
      if (url.getPort()==-1) {
         addr = new URL(url.getProtocol(), url.getHost(), url.getFile().concat(addrStr));
      }  else {
         addr = new URL(url.getProtocol(), url.getHost(), url.getPort(), url.getFile().concat(addrStr));
      } // end-if
   } // end-catch

   // Is this a paragraph link, or a regular link?
   paragraphLink = addr.getRef() == null && addr.getProtocol().equals("http");

   if (depth == 0) {
      // Add this as an external bookmark
      myID = extBookmarks.addBookmark(hrefNode.getNodeValue(), (char)id, (char)paragraphNum); // para#
   } else {
      // Parse this URL
      // Set-up our root plucker document
      PluckerTextRecord homeRoot = new PluckerTextRecord(this.index);
      homeRoot.setIndex((char)(index+1));
      homeRoot.setUniqueID((char)(id+1));
      addElement(homeRoot);

      parseXHTMLData(addr, homeRoot, index+1, id+1, depth-1);
   } // end-method

   if (paragraphLink) {
      pd.addFunction(new BeginPageLinkFunction((char)myID));
   } else {
      char paragraph = 0;
      pd.addFunction(new BeginParagraphLinkFunction((char)myID, (char)paragraph));
   } // end-if
} // end-method

// --------------------------------------------------------------------------

protected void handleImg(Node n, FunctionAcceptorInterface pd, URL url) throws Exception {
   char recID = (char)nextUniqueID++;
   EmbedImageFunction ret = new EmbedImageFunction(recID);
   pd.addFunction(ret);

   // Parse apart the HTML data
   NamedNodeMap attribs = n.getAttributes();
   Node srcNode;
   srcNode = attribs.getNamedItem("SRC");
   if(srcNode == null) srcNode = attribs.getNamedItem("src");

   String addrStr = srcNode.getNodeValue();
   URL addr;
   
   try {
      addr = new URL(addrStr);
   } catch (MalformedURLException e) {
      // Try to build the full URL
      if (url.getPort()==-1) {
         addr = new URL(url.getProtocol(), url.getHost(), url.getFile().concat(addrStr));
      }  else {
         addr = new URL(url.getProtocol(), url.getHost(), url.getPort(), url.getFile().concat(addrStr));
      } // end-if
   } // end-catch
   
   // Now, load and add in the image itself
   BufferedImage image = null;
   try {
      image = ImageIO.read(addr);
   } catch (IOException e) {
      System.out.println( "image missing" );
      return;
   } // end-catch

   PluckerImageRecord imgRec = new PluckerImageRecord();
   imgRec.setBitmap(ImageConverter.convert(image, 16));
   imgRec.setIndex((char)nextRecordIndex++);
   imgRec.setUniqueID(recID);
   imgRec.setIndexRecord(index);
   addElement(imgRec);
   
} // end-method

// --------------------------------------------------------------------------

protected void handleHR(Node n, FunctionAcceptorInterface pd) {
   pd.addFunction(new HorizontalRuleFunction((byte)2, (byte)0, (byte)100));
} // end-method

// --------------------------------------------------------------------------

protected void handleBR(Node n, FunctionAcceptorInterface pd) {
   pd.addFunction(new NewLineFunction());
} // end-method

// --------------------------------------------------------------------------

protected void handleI(Node n, FunctionAcceptorInterface pd) {
   pd.addFunction(new BeginItalicsFunction());
} // end-method

// --------------------------------------------------------------------------

protected void handleU(Node n, FunctionAcceptorInterface pd) {
   pd.addFunction(new BeginUnderlineFunction());
} // end-method

// --------------------------------------------------------------------------

protected void handleS(Node n, FunctionAcceptorInterface pd) {
   pd.addFunction(new BeginStrikethroughFunction());
} // end-method

// --------------------------------------------------------------------------

protected void handleTable(Node n, FunctionAcceptorInterface pd, int index, int id, int depth, int paragraphNum, URL url, int listType, int orderedListNextOrdinal) throws Exception {
   // Create a new PluckerTableDataRecord
   PluckerTableDataRecord tableData = new PluckerTableDataRecord(this.index);
   
   // Figure out how many rows/columns this table has
   System.out.println(dumpNode(n));

   int rows=0, cols=0;
   boolean flag = false;
   NodeList tempNodes = n.getChildNodes();

   for(int i=0;i<tempNodes.getLength();i++) {
      Node tmp = tempNodes.item(i);
      if (tmp.getNodeName().toLowerCase().equals("tr")) {
         rows++;
         if(!flag) {
            // Count the columns
            NodeList tempNodes2 = tmp.getChildNodes();
            for(int j=0;j<tempNodes2.getLength();j++) {
               if (tempNodes2.item(j).getNodeName().toLowerCase().equals("td")) cols++;
            } // end-for
            flag=true;
         } // end-if
      } // end-if
   } // end-for

   tableData.setRows((char)rows);
   tableData.setColumns((char)cols);
   tableData.setBitsPerPixel((byte)8);
   
   // Check if we want to use a border
   Node borderNode = n.getAttributes().getNamedItem("border");
   tableData.setDrawBorder(borderNode!=null && !borderNode.getNodeValue().equals("0"));
   
   tableData.setBorderColour(java.awt.Color.BLACK);
   tableData.setLinkColour(java.awt.Color.BLUE);
   
   NodeList rowNodes = n.getChildNodes();
   
   // For each row...
   for(int i=0;i<rowNodes.getLength();i++) {
      Node rowNode = rowNodes.item(i);
      if (!rowNode.getNodeName().equals("tr")) continue;
      
      // Create/add the BeginTableRowFunction
      tableData.addFunction(new BeginTableRowFunction());
   
      // For each column in row...
      NodeList columnNodes = rowNode.getChildNodes();
      for(int j=0;j<columnNodes.getLength();j++) {
         Node colNode = columnNodes.item(j);
         if (!colNode.getNodeName().toLowerCase().equals("td")) continue;

         // Create/add the TableCellDataFunction
         TableCellDataFunction dataFn = new TableCellDataFunction(TableCellDataFunction.ALIGN_CENTER, (char)0, (byte)1, (byte)1, (char)0);
         tableData.addFunction(dataFn);
         
         ParagraphData temp = new ParagraphData();
         // Add the data nodes inside the cell
         handleSubNode(colNode, temp, index, id, depth, paragraphNum, url, listType, orderedListNextOrdinal);
         
         // Update the TableCellDataFunctions's text length field
         dataFn.setTextLength((char)temp.getSize());
         for(int k=0;k<temp.getFunctionCount();k++) tableData.addFunction(temp.getFunctionByIndex(k));
      } // end-for
      
   } // end-for
   
   // Add the table record to the database
   char recID = (char)nextUniqueID++;
   tableData.setIndex((char)nextRecordIndex++);
   tableData.setUniqueID(recID);
   addElement(tableData);
   
   // Add the InsertTableFunction.
   pd.addFunction(new InsertTableFunction(recID));
} // end-method

// --------------------------------------------------------------------------

protected void handleLI(Node n, FunctionAcceptorInterface pd, int listType, int orderedListNextOrdinal) {
   String s = "";

   if (listType == UNORDERED_LIST) s = "*";
   else if (listType == ORDERED_LIST) s = " "+Integer.toString(orderedListNextOrdinal)+". ";
   else s = " ";
   
   pd.addFunction(new TextString(s));
} // end-method

// --------------------------------------------------------------------------

protected void handleNode(Node n, FunctionAcceptorInterface pd, int index, int id, int depth, int paragraphNum, URL url, int listType, int orderedListNextOrdinal) throws Exception {
   if (n.getNodeName().toUpperCase().equals("H1")) { 
      handleH1(n, pd);
      handleSubNode(n, pd, index, id, depth, paragraphNum, url, listType, orderedListNextOrdinal);
      handleRegular(n, pd);
      return;
   } // end-if
   
   if (n.getNodeName().toUpperCase().equals("H2")) { 
      handleH2(n, pd);
      handleSubNode(n, pd, index, id, depth, paragraphNum, url, listType, orderedListNextOrdinal);
      handleRegular(n, pd);
      return;
   } // end-if
   
   if (n.getNodeName().toUpperCase().equals("H3")) { 
      handleH3(n, pd);
      handleSubNode(n, pd, index, id, depth, paragraphNum, url, listType, orderedListNextOrdinal);
      handleRegular(n, pd);
      return;
   } // end-if
   
   if (n.getNodeName().toUpperCase().equals("H4")) { 
      handleH4(n, pd);
      handleSubNode(n, pd, index, id, depth, paragraphNum, url, listType, orderedListNextOrdinal);
      handleRegular(n, pd);
      return;
   } // end-if
   
   if (n.getNodeName().toUpperCase().equals("H5")) { 
      handleH5(n, pd);
      handleSubNode(n, pd, index, id, depth, paragraphNum, url, listType, orderedListNextOrdinal);
      handleRegular(n, pd);
      return;
   } // end-if
   
   if (n.getNodeName().toUpperCase().equals("H6")) { 
      handleH6(n, pd);
      handleSubNode(n, pd, index, id, depth, paragraphNum, url, listType, orderedListNextOrdinal);
      handleRegular(n, pd);
      return;
   } // end-if
   
   if (n.getNodeName().toUpperCase().equals("TT") || n.getNodeName().toUpperCase().equals("CODE") || n.getNodeName().toUpperCase().equals("PRE")) { 
      handleTT(n, pd);
      handleSubNode(n, pd, index, id, depth, paragraphNum, url, listType, orderedListNextOrdinal);
      handleRegular(n, pd);
      return;
   } // end-if
   
   if (n.getNodeName().toUpperCase().equals("SMALL")) { 
      handleS(n, pd);
      handleSubNode(n, pd, index, id, depth, paragraphNum, url, listType, orderedListNextOrdinal);
      handleRegular(n, pd);
      return;
   } // end-if
   
   if (n.getNodeName().toUpperCase().equals("SUP")) { 
      handleSup(n, pd);
      handleSubNode(n, pd, index, id, depth, paragraphNum, url, listType, orderedListNextOrdinal);
      handleRegular(n, pd);
      return;
   } // end-if
   
   if (n.getNodeName().toUpperCase().equals("SUB")) { 
      handleSub(n, pd);
      handleSubNode(n, pd, index, id, depth, paragraphNum, url, listType, orderedListNextOrdinal);
      handleRegular(n, pd);
      return;
   } // end-if

   if (n.getNodeName().toUpperCase().equals("A")) {
      handleA(n, pd, index, id, depth, paragraphNum, url);
      handleSubNode(n, pd, index, id, depth, paragraphNum, url, listType, orderedListNextOrdinal);
      handleEndLink(n, pd);
      return;
   } // end-if
   
   if (n.getNodeName().toUpperCase().equals("IMG")) {
      handleImg(n, pd, url);
      handleSubNode(n, pd, index, id, depth, paragraphNum, url, listType, orderedListNextOrdinal);
      return;
   } // end-if

   if (n.getNodeName().toUpperCase().equals("HR")) {
      handleBR(n, pd);
      handleHR(n, pd);
      return;
   } // end-if

   if (n.getNodeName().toUpperCase().equals("BR")) {
      handleBR(n, pd);
      return;
   } // end-if
   
   if (n.getNodeName().toUpperCase().equals("I") ||
       n.getNodeName().toUpperCase().equals("EM") || 
       n.getNodeName().toUpperCase().equals("CITE") || 
       n.getNodeName().toUpperCase().equals("SPAN")) {
       
      handleI(n, pd);
      handleSubNode(n, pd, index, id, depth, paragraphNum, url, listType, orderedListNextOrdinal);
      pd.addFunction(new EndItalicsFunction());
      return;
   } // end-if
   
   if (n.getNodeName().toUpperCase().equals("B") || n.getNodeName().toUpperCase().equals("STRONG")) {
      handleB(n, pd);
      handleSubNode(n, pd, index, id, depth, paragraphNum, url, listType, orderedListNextOrdinal);
      handleRegular(n, pd);
      return;
   } // end-if

   if (n.getNodeName().toUpperCase().equals("DT")) {
      handleBR(n, pd);
      handleB(n, pd);
      handleSubNode(n, pd, index, id, depth, paragraphNum, url, listType, orderedListNextOrdinal);
      handleRegular(n, pd);
      return;
   } // end-if
   
   if (n.getNodeName().toUpperCase().equals("U")) {
      handleU(n, pd);
      handleSubNode(n, pd, index, id, depth, paragraphNum, url, listType, orderedListNextOrdinal);
      pd.addFunction(new EndUnderlineFunction());
      return;
   } // end-if

   if (n.getNodeName().toUpperCase().equals("S") || n.getNodeName().toUpperCase().equals("STRIKE")) {
      handleS(n, pd);
      handleSubNode(n, pd, index, id, depth, paragraphNum, url, listType, orderedListNextOrdinal);
      pd.addFunction(new EndStrikethroughFunction());
      return;
   } // end-if

   if (n.getNodeName().toUpperCase().equals("TABLE")) {
      handleTable(n, pd, index, id, depth, paragraphNum, url, listType, orderedListNextOrdinal);
      return;
   } // end-if

   if (n.getNodeName().toUpperCase().equals("P") || n.getNodeName().toUpperCase().equals("DIV") || n.getNodeName().toUpperCase().equals("DD")) {
      handleBR(n, pd);
      handleSubNode(n, pd, index, id, depth, paragraphNum, url, listType, orderedListNextOrdinal);
      return;
   } // end-if

   if (n.getNodeName().toUpperCase().equals("ABBR") || n.getNodeName().toUpperCase().equals("ACRONYM")) {
      handleSubNode(n, pd, index, id, depth, paragraphNum, url, listType, orderedListNextOrdinal);
      return;
   } // end-if

   if (n.getNodeName().equals("#text")) {
      handleText(n, pd);
      return;
   } // end-if
   
   if (n.getNodeName().toUpperCase().equals("#COMMENT")) {
      // Skip this tag type -- no need to retain comments.
      return;
   } // end-method
   
   if (n.getNodeName().toUpperCase().equals("UL")) {
      handleBR(n, pd);
      handleSubNode(n, pd, index, id, depth, paragraphNum, url, UNORDERED_LIST, orderedListNextOrdinal);
      return;
   } // end-method

   if (n.getNodeName().toUpperCase().equals("OL")) {
      handleBR(n, pd);
      handleSubNode(n, pd, index, id, depth, paragraphNum, url, ORDERED_LIST, 1);
      return;
   } // end-method

   if (n.getNodeName().toUpperCase().equals("DL")) {
      handleBR(n, pd);
      handleSubNode(n, pd, index, id, depth, paragraphNum, url, DETAILED_LIST, orderedListNextOrdinal);
      return;
   } // end-method

   if (n.getNodeName().toUpperCase().equals("LI")) {
      handleBR(n, pd);
      handleLI(n, pd, listType, orderedListNextOrdinal);
      handleSubNode(n, pd, index, id, depth, paragraphNum, url, listType, orderedListNextOrdinal);
      return;
   } // end-method
   
   System.out.println("*** Skipping unknown tag type: "+n.getNodeName().toUpperCase());
   
} // end-method

// --------------------------------------------------------------------------

protected void handleSubNode(Node n, FunctionAcceptorInterface pd, int index, int id, int depth, int paragraphNum, URL url, int listType, int orderedListNextOrdinal) throws Exception {
   NodeList nl = n.getChildNodes();
   for(int i=0;i<nl.getLength();i++) handleNode(nl.item(i), pd, index, id, depth, paragraphNum, url, listType, orderedListNextOrdinal+1);
} // end-method

// ==========================================================================

} // end-class
