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
// $Id: CircularQueue.java,v 1.1 2003/10/30 00:11:10 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Tools;

// ==========================================================================

/** The Circular Queue class.
  * This class defines a circular queue.  A circular queue is an
  * array-based queue, where the entry-order wraps around the end
  * of the queue, back to the beginning, as elements are added and removed.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2003/10/30 00:11:10 $.
  * @version $Revision: 1.1 $
  */

public class CircularQueue {
   /** The array that will hold our circular queue.   */
   private Object[] queueArray;

   /** Holds the pointer to the start of the queue.   */
   private int queueStart = 0;

   /** Holds the pointer to the end of the queue.     */
   private int queueEnd = 0;

   /** The default queue length of 4.                 */
   public static final int DEFAULT_QUEUE_LENGTH = 4;

// --------------------------------------------------------------------------

   /** Constructs a new Circular Queue object with the default queue size.
     */
   public CircularQueue() {
      queueArray=new Object[DEFAULT_QUEUE_LENGTH];
   } // end-constructor

// --------------------------------------------------------------------------

   /** Constructs a new Circular Queue object with the specified queue size.
     * @param size the length to construct the queue with.
     */
   public CircularQueue(int size) {
      queueArray=new Object[size];
   } // end-constructor

// ==========================================================================

   /** Increment the end pointer for the queue.
     * If the end pointer's incrementation would cause it to overwrite the 
     * start pointer, a CircularQueueOverrunException will occur.
     * @return the new value for the queue end pointer.
     * @exception CircularQueueOverrunException if the input queue is overrun.
     */
   protected synchronized int incQueueEnd() throws CircularQueueOverrunException {
   	int i = queueEnd;
   	if((queueEnd + 1) % queueArray.length == queueStart) throw new CircularQueueOverrunException("Attempt to move queue end pointer over start pointer!");
   	queueEnd = (queueEnd + 1) % queueArray.length;
   	return i;
   } // end-method

// --------------------------------------------------------------------------

   /** Increment the start pointer for the queue.
     * If the start pointer's incrementation would cause it to pass the cell referenced by
     * to by the end pointer (ie:  an underrun occurs), a CircularQueueUnderrunException will occur.
     * @return the new value for the queue start pointer.
     * @exception CircularQueueUnderrunException if the queue is underrun.
     */
   protected synchronized int incQueueStart() throws CircularQueueUnderrunException {
   	int i = queueStart;
   	if(queueStart == queueEnd) throw new CircularQueueUnderrunException("Attempt to move start pointer beyond end pointer!");
   	queueStart = (queueStart + 1) % queueArray.length;
   	return i;
   } // end-method

// --------------------------------------------------------------------------

   /** Retreives the next element in the queue.
     * @return  the next element in the queue.
     * @throws CircularQueueUnderrunException if an underrun exception occurs (ie:  there is no data to return).
     */
   public synchronized Object getNextElement() throws CircularQueueUnderrunException {
      return queueArray[incQueueStart()];
   } // end-method

// --------------------------------------------------------------------------

   /** Adds an element to the queue.
     * @param obj the new element to add to the queue.
     * @throws CircularQueueOverrunException in an overrun condition occurs (ie:  the queue is full).
     */
   public synchronized void addElement(Object obj) throws CircularQueueOverrunException {
      queueArray[incQueueEnd()] = obj;
   } // end-method

// --------------------------------------------------------------------------

   /** Tests to see if the queue is empty.
     * @return <b>true</b> if the queue is empty, <b>false</b> otherwise.
     */
   public synchronized boolean isQueueEmpty() {
      return queueStart==queueEnd;
   } // end-method

// --------------------------------------------------------------------------

   /** Returns the capacity of the queue.
     * @return the capacity of the queue.
     */
   public synchronized int getQueueLength() {
      return queueArray.length;
   } // end-method

// --------------------------------------------------------------------------

   /** Clears the queue of all elements, and resets it.
     */
   public synchronized void clear() {
      for (int i=0;i<queueArray.length;i++) {
         queueArray[i]=null;
      } /* endfor */
      queueStart = 0;
      queueEnd = 0;
   } // end-method

// ==========================================================================

} // end-class

