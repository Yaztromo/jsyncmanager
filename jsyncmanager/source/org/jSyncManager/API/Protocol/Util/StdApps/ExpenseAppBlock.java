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
// $Id: ExpenseAppBlock.java,v 1.1 2003/10/29 18:11:09 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util.StdApps;

import org.jSyncManager.API.Protocol.Util.DLPBlock;
import org.jSyncManager.API.Tools.StringManipulator;

// ==========================================================================

/** Application information block for the Palm Expense database.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2003/10/29 18:11:09 $.
  * @version $Revision: 1.1 $
  */
public class ExpenseAppBlock extends DLPBlock {

// ==========================================================================

    /** Internal class for currency information.
     */
   class CurrencyInfo {
      /** The country name.               */
      String country;
      /** The currency symbol.            */
      String symbol;

      /** The currency exchange rate.     */
      String exchangeRate;

      /** Converts this currency info object to a byte array.
        * @return a byte array representation of this object.
        */
      byte[] toBytes() {
         byte data[] = new byte[28];
         int l1 = 0;
         byte abyte1[] = country.getBytes();
         int k1 = abyte1.length <= 16 ? abyte1.length : 16;
         for(int i = 0; i < k1; i++) data[l1++] = abyte1[i];

         if(abyte1.length < 16) {
            for(int j = 0; j < 16 - abyte1.length; j++) data[l1++] = 0;
         }

         abyte1 = symbol.getBytes();
         k1 = abyte1.length <= 4 ? abyte1.length : 4;
         for(int k = 0; k < k1; k++) data[l1++] = abyte1[k];

         if(abyte1.length < 4) {
            for(int l = 0; l < 4 - abyte1.length; l++) data[l1++] = 0;
         }

         abyte1 = exchangeRate.getBytes();
         k1 = abyte1.length <= 8 ? abyte1.length : 8;
         for(int i1 = 0; i1 < k1; i1++) data[l1++] = abyte1[i1];

         if(abyte1.length < 8) {
            for(int j1 = 0; j1 < 8 - abyte1.length; j1++) data[l1++] = 0;
         }
         
         return data;
      }

      /** Construct a new currency info with the specified information.
        * @param data the byte array containing currency info.
        * @param i the start position in the array of the currency info.
        */
      CurrencyInfo(byte data[], int i) {
         int i1 = i;
         byte abyte1[] = new byte[16];
         for(int j = 0; j < 16; j++) abyte1[j] = data[i1++];

         country = new String(abyte1);
         i1++;
         abyte1 = new byte[4];
         for(int k = 16; k < 20; k++) abyte1[k] = data[i1++];

         symbol = new String(abyte1);
         i1++;
         abyte1 = new byte[8];
         for(int l = 20; l < 28; l++) abyte1[l] = data[i1++];

         exchangeRate = new String(abyte1);
         i1++;
      }
   } // end-inner-class

// ..........................................................................

   private CategoryInfo categories[];
   private byte lastUniqueID;
   private byte sortOrder;
   private CurrencyInfo currencies[];

   /** A value to denote this database is to be sorted by date.            */
   public static final byte SORT_BY_DATE = 0;

   /** A value to denote this database is to be sorted by type.            */
   public static final byte SORT_BY_TYPE = 1;

   /** A value representing the maximum number of custom currencies.       */
   public static final byte MAX_CUSTOM_CURRENCIES = 4;

   /** A value for the COUNTRY field.                                      */
   public static final byte COUNTRY = 10;

   /** A value for the SYMBOL field.                                       */
   public static final byte SYMBOL = 11;

   /** A value for the EXCHANGE RATE field.                                */
   public static final byte EXCHANGE_RATE = 12;

   private int numCategories=0;

// ==========================================================================
/** ExpenseAppBlock default constructor.
 */
public ExpenseAppBlock() {
   categories = new CategoryInfo[16];
   currencies = new CurrencyInfo[4];
} // end-constructor

// --------------------------------------------------------------------------

/** Construct an ExpenseAppBlock with the given DLPBlock.
  * @param block a DLPAppBlock object containing app block information from the Expense database.
  */
public ExpenseAppBlock(DLPBlock block) {
   this.data=block.getData();
   this.blockSize=block.getBlockSize();
   parseFields();
} // end-constructor

// ==========================================================================

/** Find the category info block given the category ID.
  * @param i requested category ID.
  * @return index of requested category.
  */
public int findCategoryInfo(int i) {
   for(int j = 0; j < 16; j++) {
      if(categories[j].getCategoryID() == i) {
         return j;
      }
   }
   return 0;
} // end-method

// --------------------------------------------------------------------------

/** Generate the raw data block from the existing fields.
 */
protected void generateData() {
   data = new byte[392];
   int j1 = 0;
   data[j1++] = 0;
   data[j1++] = 0;
   data[j1++] = 0;
   data[j1++] = 0;

   for(int i = 0; i < 16; i++) {
      byte abyte0[] = categories[i].getCategoryName().getBytes();
      int l = abyte0.length <= 16 ? abyte0.length : 16;
      for(int k1 = 0; k1 < l; k1++) data[j1++] = abyte0[k1];

      if(abyte0.length < 16) {
         for(int l1 = 0; l1 < 16 - abyte0.length; l1++) {
            data[j1++] = 0;
         }
      }
   }

   for(int j = 0; j < 16; j++) data[j1++] = categories[j].getCategoryID();

   data[j1++] = lastUniqueID;
   data[j1++] = 0;
   data[j1++] = 0;
   data[j1++] = 0;
   data[j1++] = sortOrder;

   for(int k = 0; k < 4; k++) {
         byte abyte1[] = currencies[k].toBytes();
         for(int i1 = 0; i1 < abyte1.length; i1++) data[j1++] = abyte1[i1];
   }
} // end-method

// --------------------------------------------------------------------------

/** Get the category info block given the category index.
  * @param i index to the desired category info.
  * @return the requested category information object.
  */
public CategoryInfo getCategoryInfo(int i) {
   try {
      return categories[i];
   } catch(Throwable ex) {
      return null;
   }
} // end-method

// --------------------------------------------------------------------------

/** Return a String representation of the currency info block.
  * @param type byte data of information type requested.
  * @param i int index to currency info block.
  * @return the requested currency information.
  */
public String getCurrencyInfo(byte type, int i) {
   switch(type) {
      case COUNTRY:         return currencies[i].country;

      case SYMBOL:          return currencies[i].symbol;

      case EXCHANGE_RATE:   return currencies[i].exchangeRate;
   }

   return null;
} // end-method

// --------------------------------------------------------------------------

/** Return the last unique ID.
  * @return the last unique ID.
  */
public byte getLastUniqueID() {
   return lastUniqueID;
} // end-method

// --------------------------------------------------------------------------

/** Return the number of categories.
  * @return the number of categories.
  */
public int getNumCategories() {
   return numCategories;
} // end-method

// --------------------------------------------------------------------------

/** Get the sort order for the data records.
  * @return the sort order used by this database.
  */
public byte getSortOrder() {
   return sortOrder;
} // end-method

// --------------------------------------------------------------------------

/** Parse the data fields.
 */
protected void parseFields() {
   int count1 = 0;

   for(int i = 0; i < 16; i++) {
      categories[i] = new CategoryInfo();
      categories[i].setModifiedFlag((data[count1++] >> i & 0x1) != 0);
   }

   for(int j = 0; j < 16; j++) {
      byte temp[] = new byte[16];
      for(int m = 0; m < 16; m++) temp[m] = data[count1++];
      categories[j].setCategoryName(StringManipulator.strip(new String(temp)));
      if (categories[j].getCategoryName().length()>0) numCategories++;
   }

   for(int k = 0; k < 16; k++) categories[k].setCategoryID(data[count1++]);

   lastUniqueID = data[count1++];
   count1 += 3;
   sortOrder = data[count1++];

   for(int l = 0; l < 4; l++) {
      currencies[l] = new CurrencyInfo(data, count1);
      count1 += 28;
   }
} // end-method

// --------------------------------------------------------------------------

/** Set the category info block, given the index.
  * @param i the index of the category info slot.
  */
public void setCategoryInfo(CategoryInfo categoryinfo, int i) {
   categories[i] = categoryinfo;
} // end-method

// --------------------------------------------------------------------------

/** Set the category info field value <code>s</code> for the type 
  * <code>type</code> and index <code>i</code> given.
  * @param type byte value of the currency field type.
  * @param i int value of the index for the requested category info block.
  * @param s String value of the data to set.
  */
public void setCurrencyInfo(byte type, int i, String s) {
   switch(type) {
      case COUNTRY:
         currencies[i].country = s;
         break;
      case SYMBOL:
         currencies[i].symbol = s;
         break;
      case EXCHANGE_RATE:  
         currencies[i].exchangeRate = s;
         break;
      default:
         return;
   }
} // end-method

// --------------------------------------------------------------------------

/** Set the number of categories.
  * @param newValue the number of categories.
  */
private void setNumCategories(int newValue) {
   this.numCategories = newValue;
} // end-method

// --------------------------------------------------------------------------
/** Set the sort order of this application block.
  * @param order byte representation of the sort order.
  */
public void setSortOrder(byte order) {
   sortOrder = order;
} // end-method

// ==========================================================================

} // end-class

