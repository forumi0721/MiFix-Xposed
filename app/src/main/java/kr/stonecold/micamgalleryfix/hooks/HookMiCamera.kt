package kr.stonecold.micamgalleryfix.hooks

import de.robv.android.xposed.XC_MethodReplacement
import de.robv.android.xposed.XposedHelpers
import de.robv.android.xposed.callbacks.XC_LoadPackage
import kr.stonecold.micamgalleryfix.common.Util
import kr.stonecold.micamgalleryfix.common.XposedUtil

object HookMiCamera {
    private var tag: String = this::class.java.simpleName

    private val methodExistenceMap = mutableMapOf<String, Boolean?>()

    fun handleLoadPackage(lpparam: XC_LoadPackage.LoadPackageParam?) {
        if (lpparam == null) {
            return
        }

        if (lpparam.packageName == "com.android.camera") {
            //hookGalleryGo(lpparam)
            hookGPhotos(lpparam)
        }
    }

    private fun hookGalleryGo(lpparam: XC_LoadPackage.LoadPackageParam?) {
        if (lpparam == null) {
            return
        }

        val className = "bb.c"
        val methodName = "F2"
        val parameterTypes = emptyArray<Class<*>>()

        val methodKey = Util.buildMethodKey(className, methodName, *parameterTypes)
        if (methodExistenceMap[methodKey] == null) {
            Util.doesMethodExist(className, lpparam.classLoader, methodName, *parameterTypes).also {
                methodExistenceMap[methodKey] = it
                XposedUtil.xposedInfo(tag, "Method existence check for $className.$methodName: $it")
            }
        }
        if (methodExistenceMap[methodKey] != true) {
            return
        }

        try {
			XposedHelpers.findAndHookMethod(
				className,
				lpparam.classLoader,
				methodName,
				*parameterTypes,
				XC_MethodReplacement.returnConstant(true)
			)

			XposedUtil.xposedInfo(tag, "Successfully registered $className.$methodName.")
        } catch (e: Throwable) {
            XposedUtil.xposedError(tag, "Error hooking $className.$methodName: ${e.message}")
        }
    }

    private fun hookGPhotos(lpparam: XC_LoadPackage.LoadPackageParam?) {
        if (lpparam == null) {
            return
        }

        val className = "bb.c"
        val methodName = "E2"
        val parameterTypes = emptyArray<Class<*>>()

        val methodKey = Util.buildMethodKey(className, methodName, *parameterTypes)
        if (methodExistenceMap[methodKey] == null) {
            Util.doesMethodExist(className, lpparam.classLoader, methodName, *parameterTypes).also {
                methodExistenceMap[methodKey] = it
                XposedUtil.xposedInfo(tag, "Method existence check for $className.$methodName: $it")
            }
        }
        if (methodExistenceMap[methodKey] != true) {
            return
        }

        try {
			XposedHelpers.findAndHookMethod(
				className,
				lpparam.classLoader,
				methodName,
				*parameterTypes,
				XC_MethodReplacement.returnConstant(true)
			)

			XposedUtil.xposedInfo(tag, "Successfully registered $className.$methodName.")
        } catch (e: Throwable) {
            XposedUtil.xposedError(tag, "Error hooking $className.$methodName: ${e.message}")
        }
    }
}
