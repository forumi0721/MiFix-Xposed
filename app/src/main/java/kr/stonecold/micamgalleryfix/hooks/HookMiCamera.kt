package kr.stonecold.micamgalleryfix.hooks

import io.github.libxposed.api.XposedInterface
import io.github.libxposed.api.XposedModuleInterface.PackageReadyParam
import kr.stonecold.micamgalleryfix.common.Util
import kr.stonecold.micamgalleryfix.common.XposedUtil

object HookMiCamera {
    private const val TAG = "HookMiCamera"

    fun handlePackageReady(param: PackageReadyParam, xposed: XposedInterface) {
        if (param.packageName == "com.android.camera") {
            //hookGalleryGo(param, xposed)
            hookGPhotos(param, xposed)
        }
    }

    private fun hookGalleryGo(param: PackageReadyParam, xposed: XposedInterface) {
        hookReturnTrueIfExists(param, xposed, "bb.c", "F2")
    }

    private fun hookGPhotos(param: PackageReadyParam, xposed: XposedInterface) {
        hookReturnTrueIfExists(param, xposed, "bb.c", "E2")
    }

    private fun hookReturnTrueIfExists(
        param: PackageReadyParam,
        xposed: XposedInterface,
        className: String,
        methodName: String,
        vararg parameterTypes: Class<*>
    ) {
        try {
            val method = Util.findDeclaredMethodIfExists(
                className,
                param.classLoader,
                methodName,
                *parameterTypes
            ) ?: run {
                XposedUtil.xposedWarning(TAG, "Skipping $className.$methodName: method not found (hook not applied)")
                return
            }

            xposed.hook(method).intercept { true }

            XposedUtil.xposedInfo(TAG, "Hooked $className.$methodName.")
        } catch (e: Throwable) {
            XposedUtil.xposedError(TAG, "Failed to hook $className.$methodName: ${e.message}")
        }
    }
}
