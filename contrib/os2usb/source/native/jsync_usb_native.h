#include <jni.h>
#define INCL_DOSERRORS
#define INCL_DOSMEMMGR
#define INCL_DOSSEMAPHORES
#define INCL_DOSDEVICES
#define INCL_DOSDEVIOCTL
#include <os2.h>

// ==========================================================================

// Event thread parameter block
struct EventThreadParams {
   JNIEnv *env;
   jobject obj;
   HEV semaphore;
   BOOL isConnectListener;
};

