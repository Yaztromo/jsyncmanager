@echo off
del *.obj
copy jsync_usb_native* l:
copy jsync_usb_native* h:
icc /c /gd- /gi+ /q /se /ss+ /g5 /Ge- /gm+ /Fl+ /Ti+ /Tm+ jsync_usb_native.c usbcalls.cpp jsos2usb.def javai.lib
ilink /SE /MAP /NOE /DLL /DEBUG jsync_usb_native.obj usbcalls.obj jsos2usb.DEF d:\java131\lib\javai.lib /O:jsos2usb.dll

