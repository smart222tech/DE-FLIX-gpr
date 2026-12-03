package com.lagradost.cloudstream3.plugins

import android.content.Context
import android.util.Log
import com.lagradost.cloudstream3.MainActivity
import com.lagradost.cloudstream3.utils.DataStoreHelper
import com.lagradost.cloudstream3.utils.DataStore.setKey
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
            Log.e(TAG, "Could not create bundled plugin directory: ${pluginDirectory.absolutePath}")
            return 0
        }

        // Remove local extensions outside DE-FLIX's curated bundle directory.
        PluginManager.getPluginsLocal()
            .filter { !File(it.filePath).absolutePath.startsWith(pluginDirectory.absolutePath + File.separator) }
            .forEach { oldPlugin ->
                PluginManager.deletePlugin(File(oldPlugin.filePath))
            }
        // Remove every user-added/old online repository and its downloaded plugins.
        RepositoryManager.getRepositories().forEach { repository ->
            RepositoryManager.removeRepository(context, repository)
        }
        PluginManager.getPluginsOnline().forEach { onlinePlugin ->
            PluginManager.deletePlugin(File(onlinePlugin.filePath))
        }
        context.setKey(PLUGINS_KEY, emptyArray<PluginData>())
        // Remove extensions bundled by older DE-FLIX builds but no longer selected.
        val currentBundle = bundledFiles.toSet()
        pluginDirectory.listFiles()
            ?.filter { it.extension.equals("cs3", ignoreCase = true) && it.name !in currentBundle }
            ?.forEach { staleFile ->
                val removed = PluginManager.deletePlugin(staleFile)
                if (!removed && staleFile.exists()) staleFile.delete()
                Log.i(TAG, "Removed obsolete bundled extension: ${staleFile.name}")
            }

        var loadedCount = 0
        val loadedApiNames = mutableSetOf<String>()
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
                    loadedApiNames += when (internalName) {
                        "KellerKino" -> "Kellerkino"
                        "HuhuTo" -> "Huhu"
                        else -> internalName
                    }
                    Log.i(TAG, "Bundled extension loaded: $internalName")
                } else {
                    Log.e(TAG, "Bundled extension failed to load: $internalName")
                }
            } catch (error: Throwable) {
                Log.e(TAG, "Error installing bundled extension $internalName", error)
            }
        }

        // DE-FLIX always opens on EinschaltenIn, regardless of an older saved homepage.
        // This is applied after loading so the provider is available when the homepage refreshes.
        if ("EinschaltenIn" in loadedApiNames) {
            DataStoreHelper.currentHomePage = "EinschaltenIn"
            Log.i(TAG, "Default homepage set to EinschaltenIn")
        } else {
            Log.e(TAG, "EinschaltenIn did not load; available providers: $loadedApiNames")
        }

        val requiredBundles = setOf(
            "ARD", "Arte", "EinschaltenIn", "KellerKino", "ZDF",
            "FlixiTV", "FilmFrei24", "HuhuTo", "YoutubeProvider", "InternetArchiveProvider"
        )
        val missingBundles = requiredBundles - bundledFiles.toSet()
        if (missingBundles.isNotEmpty()) {
            Log.e(TAG, "Required bundled extensions missing from APK assets: $missingBundles")
        }

        if (loadedCount > 0) {
            MainActivity.afterPluginsLoadedEvent.invoke(true)
        }
        Log.i(TAG, "Bundled extensions loaded: $loadedCount/${bundledFiles.size}; providers: $loadedApiNames")
        return loadedCount
    }
}
