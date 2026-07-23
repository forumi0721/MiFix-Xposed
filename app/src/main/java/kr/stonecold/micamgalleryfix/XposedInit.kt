package kr.stonecold.micamgalleryfix

import de.robv.android.xposed.IXposedHookLoadPackage
import de.robv.android.xposed.XposedBridge
import de.robv.android.xposed.callbacks.XC_LoadPackage
import kr.stonecold.micamgalleryfix.hooks.*

@Suppress("unused")
class XposedInit : IXposedHookLoadPackage {
    private var tag: String = this::class.java.simpleName

    override fun handleLoadPackage(lpparam: XC_LoadPackage.LoadPackageParam?) {
        if (lpparam == null) {
            return
        }

        XposedBridge.log("Loaded App: " + lpparam.packageName)

        // MiuiCamera
        if (lpparam.packageName == "com.android.camera") {
            HookMiCamera.handleLoadPackage(lpparam)
        }
    }
}
