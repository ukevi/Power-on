# Experimental AOSP / System-Level Reference Files (Separated from Standard APK)

These files are NOT compiled or packaged into the standard `Power On` Android APK (`app/`).
They are kept strictly separate as experimental AOSP ROM / platform-build references and are not required to build or install the standard APK on Samsung Galaxy A03.

- `Android.bp`: Soong build definition for ROM integration.
- `AndroidManifest.system.xml`: Privileged system manifest (`android.uid.system`).
- `privapp-permissions-com.aistudio.poweron.xml`: Privileged permissions allowlist.
- `init.poweron.rc`: Reference vendor `init` charger trigger.
- `samsung_lpm_wrapper.sh`: Reference offline charger script.
