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
// $Id: PluckerDatabase.java,v 1.2 2004/12/16 03:21:01 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util.ExtApps.Plucker;

import org.jSyncManager.API.Protocol.Util.ExtApps.Plucker.Metadata.*;
import org.jSyncManager.API.Protocol.Util.*;
import org.jSyncManager.API.Protocol.Util.ParseException;
import org.jSyncManager.API.Tools.UnsignedByte;
import org.jSyncManager.API.Tools.PalmDataTypes.AbstractBitmap;

import java.net.*;
import java.util.Vector;

import javax.xml.parsers.*;
import org.w3c.dom.*;

// ==========================================================================

/** 
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2004/12/16 03:21:01 $.
  * @version $Revision: 1.2 $
  */

public class PluckerDatabase extends DLPDatabase {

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
public PluckerDatabase(URL home, int depth, String title, String version, AbstractBitmap primaryIcon, AbstractBitmap smallIcon, String[] defaultCategories, char compressionType) throws Exception {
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
public PluckerDatabase(URL home, int depth, String title, String version, AbstractBitmap primaryIcon, AbstractBitmap smallIcon, String[] defaultCategories) throws Exception {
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
      System.err.println("Syntax: <plucker PDB filename>");
      System.exit(1);
   } // end-method
   
   String filename = args[0];
   
   System.out.print("*** Importing database.....................");

   DLPDatabase originalDB = null;
   try {
      originalDB = DLPDatabase.importFromFile(filename);
   } catch (Exception e) {
      System.out.println("failed!");
      e.printStackTrace(System.err);
      System.exit(1);
   } // end-catch
   System.out.println("passed! (Contains "+originalDB.getElements()+" records)");

   System.out.print("*** Parsing Database.......................");
   
   PluckerDatabase pluckerDB = null;
   try {
      pluckerDB = new PluckerDatabase(originalDB);
   } catch (Exception e) {
      System.out.println("failed!");
      e.printStackTrace(System.err);
      System.exit(1);
   } // end-catch
   System.out.println("passed! (Contains "+pluckerDB.getElements()+" records)");

   System.out.print("*** Writing Plucker Database to file.......");

   try {
      pluckerDB.exportDatabase("/Users/yaztromo/temp");
   } catch (Throwable t) {
      System.out.println("failed!");
      t.printStackTrace(System.err);
   } // end-catch
   System.out.println("passed!");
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
   // Put together all of the record objects we're going to need.
   PluckerIndexRecord index = new PluckerIndexRecord();
   PluckerMetadataRecord metadata = new PluckerMetadataRecord();
   PluckerDefaultCategoryRecord categories = new PluckerDefaultCategoryRecord();
   PluckerURLHandlerRecord urlHandler = new PluckerURLHandlerRecord();
   PluckerURLDataRecord urlData = new PluckerURLDataRecord();
   PluckerExternalBookmarkRecord extBookmarks = new PluckerExternalBookmarkRecord();
   char nextRecordID = 0;
   int currDepth = 0;

// ..........................................................................

   // Set the application block
   setApplicationBlock(appBlock);

// ..........................................................................
   
   // Init the index record
   index.setIndex((char)0);
   index.setCompressionType(compressionType);
   index.setReservedRecordID(PluckerIndexRecord.DEFAULT_CATEGORY_RESERVED_TYPE, (char)1);
   index.setReservedRecordID(PluckerIndexRecord.METADATA_RESERVED_TYPE, (char)2);
   index.setReservedRecordID(PluckerIndexRecord.URL_HANDLING_RESERVED_TYPE, (char)3);
   index.setReservedRecordID(PluckerIndexRecord.EXTERNAL_BOOKMARKS_RESERVED_TYPE, (char)4);
   index.setReservedRecordID(PluckerIndexRecord.HOME_RESERVED_TYPE, (char)5);

   addElement(index);

// ..........................................................................

   // Init the default category record
   categories.setIndex((char)1);
   categories.setDefaultCategories(defaultCategories);
   categories.setIndexRecord(index);
   addElement(categories);

// ..........................................................................
   
   // Init the metadata record
   metadata.setIndex((char)2);
   
   PublicationDateSubrecord pubDate = new PublicationDateSubrecord();
   pubDate.setDate();   // Sets the publication date to todays date.
   metadata.addSubRecord(pubDate);

   TitleSubrecord title = new TitleSubrecord();
   
   metadata.setIndexRecord(index);
   addElement(metadata);

// ..........................................................................

   // Init the URL handling record
   urlHandler.setIndex((char)3);

   urlHandler.setIndexRecord(index);
   addElement(urlHandler);

// ..........................................................................
   
   // Init the external bookmarks record
   extBookmarks.setIndex((char)4);

   extBookmarks.setIndexRecord(index);
   addElement(extBookmarks);

// ..........................................................................
   
   // Set the next available record ID.
   nextRecordID = (char)6;

// ..........................................................................

   // Set-up our root plucker document
   PluckerTextRecord homeRoot = new PluckerTextRecord();
   homeRoot.setIndex((char)5);
   homeRoot.setIndexRecord(index);
   addElement(homeRoot);

   
   // Parse the HTML and init the data records.
   Document doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(home.openStream());
   
   // Get the document title
   NodeList titleNodes = doc.getElementsByTagName("TITLE");
   title.setTitle(titleNodes.item(0).getNodeValue());
   metadata.addSubRecord(title);

   // Get the body and start parsing
   NodeList body = doc.getElementsByTagName("BODY");
   NodeList bodyContents = body.item(0).getChildNodes();
   
   for(int i=0;i<bodyContents.getLength();i++) {
      Node n = bodyContents.item(i);
      
      
   } // end-for

} // end-method

// ==========================================================================

} // end-class
