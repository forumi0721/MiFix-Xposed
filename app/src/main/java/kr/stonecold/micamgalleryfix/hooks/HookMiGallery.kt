package kr.stonecold.micamgalleryfix.hooks

import android.view.View
import io.github.libxposed.api.XposedInterface
import io.github.libxposed.api.XposedModuleInterface.PackageReadyParam
import kr.stonecold.micamgalleryfix.common.Util
import kr.stonecold.micamgalleryfix.common.XposedUtil
import java.lang.reflect.Field

object HookMiGallery {
    private const val TAG = "HookMiGallery"

    fun handlePackageReady(param: PackageReadyParam, xposed: XposedInterface) {
        if (param.packageName == "com.miui.gallery") {
            hookRefresh(param, xposed)
        }
    }

    private fun hookRefresh(param: PackageReadyParam, xposed: XposedInterface) {
        val className = "com.miui.gallery.ui.SyncTextLine"
        val methodName = "refresh"

        try {
            val syncTextLineClass = runCatching {
                Class.forName(className, false, param.classLoader)
            }.getOrNull() ?: run {
                XposedUtil.xposedInfo(TAG, "Skipping $className: class not found")
                return
            }

            val method = syncTextLineClass.declaredMethods.firstOrNull { m ->
                m.name == methodName &&
                m.parameterTypes.size == 3 &&
                m.parameterTypes[0].name.contains("TextLinkData") &&
                (m.parameterTypes[1] == Boolean::class.javaPrimitiveType || m.parameterTypes[1] == java.lang.Boolean::class.java) &&
                (m.parameterTypes[2] == Int::class.javaPrimitiveType || m.parameterTypes[2] == java.lang.Integer::class.java)
            }?.apply { isAccessible = true } ?: run {
                XposedUtil.xposedInfo(TAG, "Skipping $className.$methodName: method not found")
                return
            }

            xposed.hook(method).intercept { chain ->
                val textLinkData = chain.getArg(0) ?: return@intercept chain.proceed()
                val syncStatus = getFieldValue(textLinkData, "syncStatus")?.toString()

                if (syncStatus in BLOCKED_SYNC_STATUSES) {
                    val view = callNoArgMethod(chain.thisObject, "getView") as? View
                    view?.visibility = View.GONE

                    XposedUtil.xposedInfo(TAG, "Blocked SyncTextLine refresh for status=$syncStatus")
                    false
                } else {
                    chain.proceed()
                }
            }

            XposedUtil.xposedInfo(TAG, "Hooked $className.$methodName.")
        } catch (e: Throwable) {
            XposedUtil.xposedError(TAG, "Failed to hook $className.$methodName: ${e.message}")
        }
    }

    private fun getFieldValue(instance: Any, fieldName: String): Any? {
        return findField(instance.javaClass, fieldName)?.get(instance)
    }

    private fun findField(clazz: Class<*>, fieldName: String): Field? {
        var current: Class<*>? = clazz
        while (current != null) {
            val candidate = current
            runCatching {
                return candidate.getDeclaredField(fieldName).apply { isAccessible = true }
            }
            current = candidate.superclass
        }
        return null
    }

    private fun callNoArgMethod(instance: Any?, methodName: String): Any? {
        if (instance == null) {
            return null
        }

        return runCatching {
            instance.javaClass.getMethod(methodName).invoke(instance)
        }.getOrElse {
            runCatching {
                instance.javaClass.getDeclaredMethod(methodName)
                    .apply { isAccessible = true }
                    .invoke(instance)
            }.getOrNull()
        }
    }

    private val BLOCKED_SYNC_STATUSES = setOf(
        "NO_ACCOUNT",
        "MASTER_SYNC_OFF",
        "SYNC_OFF"
    )
}
