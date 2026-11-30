package com.lagradost.cloudstream3.plugins

import android.content.Context
import android.util.Log
import com.lagradost.cloudstream3.MainActivity
import java.io.File

/**
 * Installs the selected GermanProviders into the app-specific plugin directory.
 * The .cs3 files are bundled into the APK by the DE-FLIX GitHub Actions workflow.
 */
object BundledExtensions {
    private const val TAG = "DEFLIX-Extensions"
    private const val ASSET_DIRECTORY = "bundled-plugins"

    suspend fun install(context: Context): Int {
        val bundledFiles = context.assets.list(ASSET_DIRECTORY)
            ?.filter { it.endsWith(".cs3", ignoreCase = true) }
            ?.sorted()
            .orEmpty()

        if (bundledFiles.isEmpty()) {
            Log.e(TAG, "No bundled extensions found in assets/$ASSET_DIRECTORY")
            return 0
        }

        val externalFiles = context.getExternalFilesDir(null)
        val pluginDirectory = File(externalFiles ?: context.filesDir, "plugins/DE-FLIX")
        if (!pluginDirectory.exists() && !pluginDirectory.mkdirs()) {
            Log.e(TAG, "Could not create bundled plugin directory: \${pluginDirectory.absolutePath}")
            return 0
        }

        var loadedCount = 0
        for (assetName in bundledFiles) {
            val internalName = assetName.removeSuffix(".cs3")
            try {
                val bytes = context.assets.open("$ASSET_DIRECTORY/$assetName").use { it.readBytes() }
                val pluginFile = File(pluginDirectory, assetName)
                val unchanged = pluginFile.exists() && pluginFile.readBytes().contentEquals(bytes)

                if (!unchanged) {
                    pluginFile.setWritable(true)
                    pluginFile.writeBytes(bytes)
                }

                val loaded = PluginManager.loadPlugin(
                    context,
                    pluginFile,
                    PluginData(
                        internalName = internalName,
                        url = null,
                        isOnline = false,
                        filePath = pluginFile.absolutePath,
                        version = PLUGIN_VERSION_NOT_SET
                    )
                )

                if (loaded) {
                    loadedCount++
                    Log.i(TAG, "Bundled extension loaded: $internalName")
                } else {
                    Log.e(TAG, "Bundled extension failed to load: $internalName")
                }
            } catch (error: Throwable) {
                Log.e(TAG, "Error installing bundled extension $internalName", error)
            }
        }

        if (loadedCount > 0) {
            MainActivity.afterPluginsLoadedEvent.invoke(true)
        }
        Log.i(TAG, "Bundled extensions loaded: $loadedCount/\${bundledFiles.size}")
        return loadedCount
    }
}
