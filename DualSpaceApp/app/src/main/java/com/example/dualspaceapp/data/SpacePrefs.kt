package com.example.dualspaceapp.data

import android.content.Context
import org.json.JSONArray

/**
 * Simple JSON-backed storage that remembers which apps are pinned to each space.
 */
class SpacePrefs(context: Context) {

    private val prefs = context.getSharedPreferences("dual_space_prefs", Context.MODE_PRIVATE)

    fun getPackages(spaceId: Int): Set<String> {
        val raw = prefs.getString(key(spaceId), null) ?: return emptySet()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { arr.getString(it) }.toSet()
        }.getOrDefault(emptySet())
    }

    fun setPackages(spaceId: Int, packages: Set<String>) {
        val arr = JSONArray()
        packages.forEach { arr.put(it) }
        prefs.edit().putString(key(spaceId), arr.toString()).apply()
    }

    fun addPackage(spaceId: Int, pkg: String) {
        val current = getPackages(spaceId).toMutableSet()
        if (current.add(pkg)) setPackages(spaceId, current)
    }

    fun removePackage(spaceId: Int, pkg: String) {
        val current = getPackages(spaceId).toMutableSet()
        if (current.remove(pkg)) setPackages(spaceId, current)
    }

    fun isLocked(spaceId: Int): Boolean =
        prefs.getBoolean("lock_$spaceId", false)

    fun setLocked(spaceId: Int, locked: Boolean) {
        prefs.edit().putBoolean("lock_$spaceId", locked).apply()
    }

    /** Persist a small note per space (e.g. workspace name / description). */
    fun getNote(spaceId: Int): String =
        prefs.getString("note_$spaceId", "") ?: ""

    fun setNote(spaceId: Int, note: String) {
        prefs.edit().putString("note_$spaceId", note).apply()
    }

    private fun key(spaceId: Int) = "packages_$spaceId"
}
