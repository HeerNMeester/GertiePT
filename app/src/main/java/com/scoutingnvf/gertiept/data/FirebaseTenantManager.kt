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
        fun default(): FirebaseTenantConfig {
            val appOptions = try { FirebaseApp.getInstance().options } catch (_: Exception) { null }
            val projId = appOptions?.projectId?.takeIf { it.isNotBlank() } ?: "gertie-rswnvf"
            return FirebaseTenantConfig(
                name = "Scouting NVF (Standaard)",
                apiKey = appOptions?.apiKey.orEmpty(),
                projectId = projId,
                appId = appOptions?.applicationId.orEmpty(),
                authDomain = "$projId.firebaseapp.com",
                storageBucket = appOptions?.storageBucket?.takeIf { it.isNotBlank() } ?: "$projId.firebasestorage.app",
                isDefault = true
            )
        }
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
                val projId = obj.optString("projectId", "").trim()
                val apiKey = obj.optString("apiKey", "").trim()
                if (projId.isNotBlank() && apiKey.isNotBlank()) {
                    return FirebaseTenantConfig(
                        name = obj.optString("name", projId).ifBlank { projId },
                        apiKey = apiKey,
                        projectId = projId,
                        appId = obj.optString("appId", "").trim(),
                        authDomain = obj.optString("authDomain", "$projId.firebaseapp.com").ifBlank { "$projId.firebaseapp.com" },
                        storageBucket = obj.optString("storageBucket", "$projId.firebasestorage.app").ifBlank { "$projId.firebasestorage.app" },
                        isDefault = false
                    )
                }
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
        val existing = try { FirebaseApp.getInstance(appName) } catch (_: Exception) { null }
        if (existing != null) {
            if (existing.options.apiKey != config.apiKey) {
                try { existing.delete() } catch (_: Exception) {}
            } else {
                return existing
            }
        }

        val options = FirebaseOptions.Builder()
            .setApiKey(config.apiKey)
            .setApplicationId(if (config.appId.isNotBlank()) config.appId else "1:123456789:android:abcdef123456")
            .setProjectId(config.projectId)
            .setDatabaseUrl("https://${config.projectId}.firebaseio.com")
            .setStorageBucket(config.storageBucket)
            .build()
        return FirebaseApp.initializeApp(context.applicationContext, options, appName)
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
                val rawConnect = jsonStr.substringAfter("?connect=").substringBefore("&").substringBefore("#")
                val decodedUrl = URLDecoder.decode(rawConnect, "UTF-8")
                jsonStr = try {
                    String(Base64.decode(decodedUrl, Base64.URL_SAFE or Base64.NO_WRAP or Base64.DEFAULT))
                } catch (_: Exception) {
                    String(Base64.decode(rawConnect, Base64.URL_SAFE or Base64.NO_WRAP or Base64.DEFAULT))
                }
            }

            // Probeer direct als geldige JSON te parsen
            val obj: JSONObject = try {
                JSONObject(jsonStr)
            } catch (_: Exception) {
                // Als direct JSON parsen mislukt, probeer veilige JS-object schoonmaak
                var cleaned = jsonStr
                    .replace(Regex("(?m)(^|\\s)//.*"), "$1")
                    .replace(Regex("/\\*.*?\\*/", RegexOption.DOT_MATCHES_ALL), "")
                    .replace(Regex("([{,\\n]\\s*)([a-zA-Z0-9_]+)\\s*:"), "$1\"$2\":")
                    .replace(Regex("'([^'\\\\]*(\\\\.[^'\\\\]*)*)'"), "\"$1\"")
                    .replace(Regex(",\\s*([}\\]])"), "$1")

                val match = Regex("\\{[^}]+\\}").find(cleaned)
                if (match != null) {
                    cleaned = match.value
                }
                JSONObject(cleaned)
            }

            val projId = obj.optString("projectId", "").trim()
            val apiKey = obj.optString("apiKey", "").trim()
            if (projId.isNotBlank() && apiKey.isNotBlank()) {
                return FirebaseTenantConfig(
                    name = obj.optString("name", projId).ifBlank { projId },
                    apiKey = apiKey,
                    projectId = projId,
                    appId = obj.optString("appId", "").trim(),
                    authDomain = obj.optString("authDomain", "$projId.firebaseapp.com").ifBlank { "$projId.firebaseapp.com" },
                    storageBucket = obj.optString("storageBucket", "$projId.firebasestorage.app").ifBlank { "$projId.firebasestorage.app" },
                    isDefault = false
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return null
    }
}
