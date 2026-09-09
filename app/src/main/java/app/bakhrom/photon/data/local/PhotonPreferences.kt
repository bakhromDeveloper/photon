package app.bakhrom.photon.data.local

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit

/** SharedPreferences ustidagi yagona past darajali qatlam. */
class PhotonPreferences(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)

    fun getString(key: String): String? = prefs.getString(key, null)

    fun putString(key: String, value: String) = prefs.edit { putString(key, value) }

    fun getBoolean(key: String, default: Boolean): Boolean = prefs.getBoolean(key, default)

    fun putBoolean(key: String, value: Boolean) = prefs.edit { putBoolean(key, value) }

    fun getInt(key: String, default: Int): Int = prefs.getInt(key, default)

    fun putInt(key: String, value: Int) = prefs.edit { putInt(key, value) }

    fun getLong(key: String, default: Long): Long = prefs.getLong(key, default)

    fun putLong(key: String, value: Long) = prefs.edit { putLong(key, value) }

    fun remove(vararg keys: String) = prefs.edit { keys.forEach(::remove) }

    fun edit(block: SharedPreferences.Editor.() -> Unit) = prefs.edit(action = block)

    private companion object {
        const val FILE_NAME = "photon_store"
    }
}
