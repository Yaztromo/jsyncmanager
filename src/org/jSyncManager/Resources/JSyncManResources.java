// --------------------------------------------------------------------------
// The jSyncManager Project -- Source File.
// Copyright (c) 1998 - 2002 Brad BARCLAY <bbarclay@acm.org>
// --------------------------------------------------------------------------
// OSI Certified Open Source Software
// --------------------------------------------------------------------------
//
// This program is free software; you can redistribute it and/or modify it 
// under the terms of the GNU General Public License as published by the Free 
// Software Foundation; either version 2 of the License, or (at your option) 
// any later version.
//
// This program is distributed in the hope that it will be useful, but WITHOUT
// ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or 
// FITNESS FOR A PARTICULAR PURPOSE. See the GNU General Public License for 
// more details.
//
// You should have received a copy of the GNU General Public License along 
// with this program; if not, write to the Free Software Foundation, Inc., 
// 59 Temple Place, Suite 330, Boston, MA 02111-1307 USA
//
// --------------------------------------------------------------------------
// $Id: JSyncManResources.java,v 1.7 2002/11/15 14:47:46 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.Resources;

/** The default (English) language resources file for the jSyncManager.
  * @author Brad BARCLAY &lt;bbarclay@acm.org&gt;
  * @author Lost modified by: $Author: yaztromo $ on $Date: 2002/11/15 14:47:46 $.
  * @version $Revision: 1.7 $
  */

public class JSyncManResources extends java.util.ListResourceBundle {
	static final Object[][] contents = {
		{"Language", "English"}, 
		{"Translator", "Brad BARCLAY"}, 
		{"Translator E-Mail", "bbarclay@acm.org"}, 
		{"jHotSyncTitle", "jSyncManager"}, 
		{"versionString", "Version "}, 
		{"jhsAuthorString", "Written by "}, 
		{"languageModuleAuthor", "Language Module by Brad BARCLAY <bbarclay@acm.org>"}, 
		{"setupMenu", "Setup"}, 
		{"serialPortMenuItemString", "Serial Port..."}, 
		{"syncMenuItemString", "Synchronization"}, 
		{"optionsMenuItemString", "Options"}, 
		{"quitMenuItemString", "Quit"}, 
		{"infoMenuString", "Info"}, 
		{"userInfoMenuItemString", "User Info..."}, 
		{"disablePopupsMenuItemString", "Disable Popups"}, 
		{"manualHideMenuItemString", "Manual Hide Popups"}, 
		{"installDatabaseMenuItemString", "Install Database"}, 
		{"syncConnectingString", "Connecting"}, 
		{"syncSynchronizingString", "Synchronizing"}, 
		{"syncFinishingString", "Done!"}, 
		{"uinfoUserNameString", "User Name:"}, 
		{"userInfoDlgString", "User Information"}, 
		{"uinfoLastSyncString", "Last Sync:"}, 
		{"uinfoLastGoodSyncString", "Last Successful Sync:"}, 
		{"uinfoIDNumString", "ID#:"}, 
		{"uinfoButtonString", "Ok"}, 
		{"syncHideBtnString", "Hide"}, 
		{"uinfoPressHSMsgString", "Please Press HotSync"}, 
		{"installDBDlgString", "Select Database to Install"}, 
		{"transportDlgTitle", "Transport Selection Dialog"}, 
		{"transportDlgMsg", "Please Select a Transport:"}, 
      {"transportSelection", "Selected Transport Settings:"},
		{"SyncWindowConnecting", "Connecting"}, 
		{"WelcomeString", "Welcome to jSyncManager!"}, 
		{"conduitsMenu", "Conduits"}, 
		{"backupMenu", "Backup"}, 
		{"backupMenuItem", "Backup PalmPilot"}, 
		{"restoreMenuItem", "Restore PalmPilot..."}, 
		{"dbInfoMenuItem", "Database Info..."}, 
		{"timeSyncMenuItem", "Synchronize Time/Date"}, 
		{"installConduit", "Install Conduit..."}, 
		{"removeConduit", "Remove Conduit..."}, 
		{"installLanguage", "Install Language PlugIn..."}, 
		{"addConduitDialogTitle", "Conduit Installer..."}, 
		{"addConduitDlgInstructions", "Please enter the name of the Conduit to Install:"}, 
		{"cancelButton", "Cancel"}, 
		{"addLanguageDialogTitle", "Language Installer..."}, 
		{"addLanguageDlgInstructions", "Please enter the name of the Language to Install:"}, 
		{"removeConduitDlgInstructions", "Please enter the name of the Conduit to Remove:"}, 
		{"highspeedMenuItem", "Synchronization Speed"}, 
		{"restoreDlgTitle", "Verify Restore..."}, 
		{"restoreDlgQuery", "Do you want to restore the database entitled:"}, 
		{"restoreDBYesBtn", "Yes"}, 
		{"restoreDlgNoBtn", "No"}, 
		{"restoreDBDlgAllBtn", "Restore All"}, 
		{"restoreDBDlgRemoveBtn", "Remove from Backup"}, 
		{"userNameDlgTitle", "Set User Name..."}, 
		{"userNameDlgQuery", "Please enter your full name:"}, 
		{"extractDBs", "Expand Database Set..."}, 
		{"Security_title", "Security Settings"}, 
		{"Security_enablement", "Allow only the following 4-digit User ID's to synchronize:"}, 
		{"Security_add", "Add ID"}, 
		{"Security_remove", "Remove Selected ID"}, 
		{"securityMenuItem", "Security..."}, 
		{"Security_button", "Close"}, 
		{"DeleterMenuString", "Run Delete jConduit during next Synchronization"}, 
		{"Deleter_Setup_Title", "Delete jConduit Setup"}, 
		{"Deleter_Selection_Frame", "Select the Databases to be Deleted:"}, 
		{"Delete_SelectedButton", "Delete Selected"}, 
		{"Deleter_Selection_Confirm", "Confirm deletion of Databases"}, 
		{"Deleter_Confirm_Msg", "Are you sure you wish to delete the selected databases?"}, 
		{"Security_AddLastID", "Add Last ID"}, 
		{"log_title", "Synchronization Log Viewer"}, 
		{"log_clear_button", "Clear"}, 
		{"log_close_button", "Close"}, 
		{"LogMenuLabel", "Log"}, 
		{"log_save_menuitem", "Save..."}, 
		{"log_copy_menuitem", "Copy"}, 
		{"log_filedlg_title", "Select Location to Save Log:"}, 
		{"logMenuItem", "Synchronization Log..."}, 
		{"Work_Phone", "Work Phone"}, 
		{"Home_Phone", "Home Phone"}, 
		{"Fax", "Fax"}, 
		{"Other", "Other"}, 
		{"E-Mail", "E-Mail"}, 
		{"Main_Phone", "Main Phone"}, 
		{"Pager", "Pager"}, 
		{"Mobile_Phone", "Mobile Phone"}, 
		{"Unknown", "Unknown"}, 
		{"Airfare", "Airfare"}, 
		{"Breakfast", "Breakfast"}, 
		{"Bus_Fare", "Bus Fare"}, 
		{"Business_Meal", "Business Meal"}, 
		{"Car_Rental", "Car Rental"}, 
		{"Dinner", "Dinner"}, 
		{"Entertainment", "Entertainment"}, 
		{"Gas", "Gas"}, 
		{"Gifts", "Gifts"}, 
		{"Hotel", "Hotel"}, 
		{"Incidentals", "Incidentals"}, 
		{"Laundry", "Laundry"}, 
		{"Limo", "Limo"}, 
		{"Lodging", "Lodging"}, 
		{"Lunch", "Lunch"}, 
		{"Milage", "Milage"}, 
		{"Parking", "Parking"}, 
		{"Postage", "Postage"}, 
		{"Snack", "Snack"}, 
		{"Subway", "Subway"}, 
		{"Supplies", "Supplies"}, 
		{"Taxi", "Taxi"}, 
		{"Telephone", "Telephone"}, 
		{"Tips", "Tips"}, 
		{"Tolls", "Tolls"}, 
		{"Train", "Train"}, 
		{"American_Express", "American Express"}, 
		{"Cash", "Cash"}, 
		{"Cheque", "Cheque"}, 
		{"Credit_Card", "Credit Card"}, 
		{"MasterCard", "MasterCard"}, 
		{"Prepaid", "Prepaid"}, 
		{"Visa", "Visa"}, 
		{"Unfiled", "Unfiled"}, 
		{"Australia", "Australia"}, 
		{"Austria", "Austria"}, 
		{"Belgium", "Belgium"}, 
		{"Brazil", "Brazil"}, 
		{"Canada", "Canada"}, 
		{"Denmark", "Denmark"}, 
		{"Finland", "Finland"}, 
		{"France", "France"}, 
		{"Germany", "Germany"}, 
		{"Hong_Kong", "Hong Kong"}, 
		{"Iceland", "Iceland"}, 
		{"Ireland", "Ireland"}, 
		{"Italy", "Italy"}, 
		{"Japan", "Japan"}, 
		{"Luxembourg", "Luxembourg"}, 
		{"Mexico", "Mexico"}, 
		{"Netherlands", "Netherlands"}, 
		{"New_Zealand", "New Zealand"}, 
		{"Norway", "Norway"}, 
		{"Spain", "Spain"}, 
		{"Sweden", "Sweden"}, 
		{"Switzerland", "Switzerland"}, 
		{"United_Kingdom", "United Kingdom"}, 
		{"United_States", "United States"}, 
		{"None", "None"}, 
		{"useDockString", "Connect via Docking Station on this Port"}, 
		{"useModem", "Connect via Modem on this Port"}, 
		{"initStringLabel", "Using Initialization String:"}, 
		{"UseSyncFrameMenuItem", "Use Frame Controls"}, 
		{"dbLoader_Restore", "Please Select the Database Set to Restore:"}, 
		{"dbLoader_Expand", "Please Select the Database Set to Expand:"}, 
		{"dblist_Title", "Database Set Selection"}, 
      // Newly added resources go below this line.
      {"comselect.transpropfoferr", "Transport Properties File Not Found!"},
      {"comselect.transpropfoftitle", "Transport Selection Dialog Error"},
      {"comselect.notransports", "Transport Properties file was found, but it contains no data."},
      {"comselect.notransportsfound", "We were unable to find any of the transports listed in the transport properties file."},
      {"detailederror.description", "Description:"},
      {"detailederror.error", "Error:"},
      {"detailederror.showdetails", "Details >"},
      {"detairederror.hidedetails", "< Details"},
	};

/** Returns the contents of this ListBundleResources class.
  * @see java.util.ListBundleResource
  * @return an Object array containing this classes resources.
  */

public Object[][] getContents() {
	return contents;
}
/** Returns the name of the language this class represents.
  * @return the name of the language this class represents.
  */

public String toString() {
	return "English";
}
}
