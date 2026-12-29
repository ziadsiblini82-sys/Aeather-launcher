package com.aether.os.app.provider

import android.content.ContentProvider
import android.content.ContentValues
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri
import com.aether.os.core.model.AetherThemeContract

/**
 * Read-only Theme Bridge ContentProvider allowing standalone Aether apps
 * (Aether Weather, Aether Notes, Aether Flow) to read the active Aether Studio
 * theme state without requiring root or shared user IDs.
 */
class AetherThemeProvider : ContentProvider() {

    companion object {
        @Volatile
        private var cachedThemeId: String = "midnight"

        @Volatile
        private var cachedBundleJson: String = "{}"

        @Volatile
        private var cachedUpdatedAt: Long = 0L

        fun publishActiveTheme(themeId: String, bundleJson: String) {
            cachedThemeId = themeId
            cachedBundleJson = bundleJson
            cachedUpdatedAt = System.currentTimeMillis()
        }
    }

    override fun onCreate(): Boolean = true

    override fun query(
        uri: Uri,
        projection: Array<out String>?,
        selection: String?,
        selectionArgs: Array<out String>?,
        sortOrder: String?
    ): Cursor {
        val cursor = MatrixCursor(
            arrayOf(
                AetherThemeContract.COLUMN_THEME_ID,
                AetherThemeContract.COLUMN_BUNDLE_JSON,
                AetherThemeContract.COLUMN_UPDATED_AT
            )
        )
        cursor.addRow(arrayOf(cachedThemeId, cachedBundleJson, cachedUpdatedAt))
        return cursor
    }

    override fun getType(uri: Uri): String = AetherThemeContract.MIME_TYPE

    override fun insert(uri: Uri, values: ContentValues?): Uri? = null

    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?): Int = 0

    override fun update(
        uri: Uri,
        values: ContentValues?,
        selection: String?,
        selectionArgs: Array<out String>?
    ): Int = 0
}
