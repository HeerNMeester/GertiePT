package com.scoutingnvf.gertiept.data

import android.content.Context
import android.util.Base64
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import org.json.JSONObject
import java.net.URLDecoder

data class FirebaseTenantConfig(
    val name: String,
    val apiKey: String,
    val projectId: String,
    val appId: String,
    val authDomain: String,
    val storageBucket: String,
    val isDefault: Boolean = false
) {
    companion object {
        fun default() = FirebaseTenantConfig(
            name = "Scouting NVF (Standaard)",
            apiKey = "",
            projectId = "gertie-rswnvf",
            appId = "",
            authDomain = "gertie-rswnvf.firebaseapp.com",
            storageBucket = "gertie-rswnvf.firebasestorage.app",
            isDefault = true
        )
    }
}

object FirebaseTenantManager {
    private const val PREFS_NAME = "gertie_tenant_config"
    private const val KEY_CONFIG = "active_config_json"

    fun getActiveConfig(context: Context): FirebaseTenantConfig {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val json = prefs.getString(KEY_CONFIG, null)
        if (json != null) {
            try {
                val obj = JSONObject(json)
                return FirebaseTenantConfig(
                    name = obj.optString("name", obj.getString("projectId")),
                    apiKey = obj.getString("apiKey"),
                    projectId = obj.getString("projectId"),
                    appId = obj.optString("appId", ""),
                    authDomain = obj.optString("authDomain", "${obj.getString("projectId")}.firebaseapp.com"),
                    storageBucket = obj.optString("storageBucket", "${obj.getString("projectId")}.firebasestorage.app"),
                    isDefault = false
                )
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        return FirebaseTenantConfig.default()
    }

    fun saveConfig(context: Context, config: FirebaseTenantConfig?) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        if (config == null || config.isDefault) {
            prefs.edit().remove(KEY_CONFIG).apply()
        } else {
            val json = JSONObject().apply {
                put("name", config.name)
                put("apiKey", config.apiKey)
                put("projectId", config.projectId)
                put("appId", config.appId)
                put("authDomain", config.authDomain)
                put("storageBucket", config.storageBucket)
            }
            prefs.edit().putString(KEY_CONFIG, json.toString()).apply()
        }
    }

    fun getActiveApp(context: Context): FirebaseApp {
        val config = getActiveConfig(context)
        if (config.isDefault) {
            return FirebaseApp.getInstance()
        }

        val appName = "tenant_${config.projectId}"
        return try {
            FirebaseApp.getInstance(appName)
        } catch (e: IllegalStateException) {
            val options = FirebaseOptions.Builder()
                .setApiKey(config.apiKey)
                .setApplicationId(if (config.appId.isNotEmpty()) config.appId else "1:123456789:android:abcdef123456")
                .setProjectId(config.projectId)
                .setDatabaseUrl("https://${config.projectId}.firebaseio.com")
                .setStorageBucket(config.storageBucket)
                .build()
            FirebaseApp.initializeApp(context.applicationContext, options, appName)
        }
    }

    fun getAuth(context: Context): FirebaseAuth {
        return FirebaseAuth.getInstance(getActiveApp(context))
    }

    fun getFirestore(context: Context): FirebaseFirestore {
        return FirebaseFirestore.getInstance(getActiveApp(context))
    }

    fun parseConfigString(input: String): FirebaseTenantConfig? {
        try {
            var jsonStr = input.trim()
            if (jsonStr.contains("?connect=")) {
                val base64 = jsonStr.substringAfter("?connect=")
                jsonStr = String(Base64.decode(URLDecoder.decode(base64, "UTF-8"), Base64.DEFAULT))
            } else if (!jsonStr.startsWith("{")) {
                // Try parsing JS object
                jsonStr = jsonStr.replace(Regex("([a-zA-Z0-9_]+)\\s*:"), "\"$1\":").replace("'", "\"")
                val match = Regex("\\{[^}]+\\}").find(jsonStr)
                if (match != null) {
                    jsonStr = match.value
                }
            }

            val obj = JSONObject(jsonStr)
            if (obj.has("projectId") && obj.has("apiKey")) {
                return FirebaseTenantConfig(
                    name = obj.optString("name", obj.getString("projectId")),
                    apiKey = obj.getString("apiKey"),
                    projectId = obj.getString("projectId"),
                    appId = obj.optString("appId", ""),
                    authDomain = obj.optString("authDomain", "${obj.getString("projectId")}.firebaseapp.com"),
                    storageBucket = obj.optString("storageBucket", "${obj.getString("projectId")}.firebasestorage.app"),
                    isDefault = false
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return null
    }
}
