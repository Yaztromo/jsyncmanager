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
// $Id: JSyncManResources_eo.java,v 1.5 2002/11/15 14:47:46 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.Resources;

/** The Esperanto language resources file for the jSyncManager.
  * @author Brad BARCLAY &lt;bbarclay@acm.org&gt;
  * @author Lost modified by: $Author: yaztromo $ on $Date: 2002/11/15 14:47:46 $.
  * @version $Revision: 1.5 $
  */

public class JSyncManResources_eo extends java.util.ListResourceBundle {
	static final Object contents[][] = {
		{"Language", "Esperanto"},
		{"Translator", "Brad BARCLAY"},
		{"Translator E-Mail", "bbarclay@acm.org"},
		{"jHotSyncTitle", "\"jSyncManager\""},
		{"versionString", "Versio "},
		{"jhsAuthorString", "Skribulo: "},
		{"languageModuleAuthor", "Brad BARCLAY <bbarclay@acm.org>"},
		{"setupMenu", "Stariga"},
		{"serialPortMenuItemString", "Aperturo"},
		{"syncMenuItemString", "Sinkroniga"}, 
		{"optionsMenuItemString", "Elektoj"},
		{"quitMenuItemString", "Forlasi"},
		{"infoMenuString", "Informo"},
		{"userInfoMenuItemString", "Uzelo Informo"},
		{"disablePopupsMenuItemString", "Malkapabliga Dialogo"},
		{"manualHideMenuItemString", "Mana Ka\u015Da Dialogo"},
		{"installDatabaseMenuItemString", "Instala Informejo"},
		{"syncConnectingString", "Ligas..."},
		{"syncSynchronizingString", "Sinkronigas"},
		{"syncFinishingString", "Finigxas..."}, 
		{"uinfoUserNameString", "Uselo Nomo:"},
		{"userInfoDlgString", "Uselo Informo"},
		{"uinfoLastSyncString", "Lasta Sinkronigo:"},
		{"uinfoLastGoodSyncString", "Lasta Bona Sinkronigo:"},
		{"uinfoIDNumString", "N-ro:"},
		{"uinfoButtonString", "Jes"},
		{"syncHideBtnString", "Ka\u015Das"},
		{"uinfoPressHSMsgString", "Premas Sinkoronbutono"},
		{"installDBDlgString", "Selektas Informejo por Instali"},
		{"transportDlgTitle", "Selektas Transporto Dialogo"},
		{"transportDlgMsg", "Selektas Transporto kaj Porto por Uzi:"},
		{"jSerialTransport", "JSerial Transporto:"},
		{"commAPITransport", "Comm API Transporto:"},
		{"SyncWindowConnecting", "Ligas..."},
		{"WelcomeString", "Bonvolu a\u016D \"jSyncManager\"!"},
		{"conduitsMenu", "Akvokondukiloj"},
		{"backupMenu", "Dorseco"},
		{"backupMenuItem", "Dorsecho \"PalmPilot\""},
		{"restoreMenuItem", "Revigligas \"PalmPilot\""},
		{"dbInfoMenuItem", "Informejo Informo"}, 
		{"timeSyncMenuItem", "Sinkronigas Tempo"},
		{"installConduit", "Instala Akvokondukilo..."},
		{"removeConduit", "Malinstala Akvokondukilo..."},
		{"installLanguage", "Instala Lingvo"},
		{"addConduitDialogTitle", "Akvokondukilo Instalo..."},
		{"addConduitDlgInstructions", "Nome de la akvokondukilo por instali:"},
		{"cancelButton", "Nuligas"},
		{"addLanguageDialogTitle", "Lingvo Instalo..."},
		{"addLanguageDlgInstructions", "Nomo de la Lingvo por Instali:"},
		{"removeConduitDlgInstructions", "Nomo de la akvokondukilo por malinstali:"}, 
		{"highspeedMenuItem", "Altarapido"}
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
	return "Esperanto";
}
}
