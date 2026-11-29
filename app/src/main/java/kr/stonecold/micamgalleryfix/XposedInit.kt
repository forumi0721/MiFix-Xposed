package kr.stonecold.micamgalleryfix

import io.github.libxposed.api.XposedModule
import io.github.libxposed.api.XposedModuleInterface.ModuleLoadedParam
import io.github.libxposed.api.XposedModuleInterface.PackageReadyParam
import kr.stonecold.micamgalleryfix.common.XposedUtil
import kr.stonecold.micamgalleryfix.hooks.*
import kr.stonecold.micamgalleryfix.hooks.HookMiGallery

@Suppress("unused")
class XposedInit : XposedModule() {
    private companion object {
        const val TAG = "XposedInit"
    }

    override fun onModuleLoaded(param: ModuleLoadedParam) {
        XposedUtil.attach(this)

        XposedUtil.xposedInfo(TAG, "Module loaded in process: ${param.processName}")
    }

    override fun onPackageReady(param: PackageReadyParam) {
        XposedUtil.attach(this)
        AppUpdater.installXposedHook(this, param)

        XposedUtil.xposedInfo(TAG, "Package ready: ${param.packageName}")

        if (param.packageName == "com.android.camera") {
            HookMiCamera.handlePackageReady(param, this)
        }
        if (param.packageName == "com.miui.gallery") {
            HookMiGallery.handlePackageReady(param, this)
        }
    }
}
