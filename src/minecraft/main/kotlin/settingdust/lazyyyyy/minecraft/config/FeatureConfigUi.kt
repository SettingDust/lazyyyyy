package settingdust.lazyyyyy.minecraft.config

import me.fzzyhmstrs.fzzy_config.api.ConfigApi
import me.fzzyhmstrs.fzzy_config.api.RegisterType
import me.fzzyhmstrs.fzzy_config.config.Config
import me.fzzyhmstrs.fzzy_config.util.TriState as UiTriState
import settingdust.lazyyyyy.bootstrap.Lazyyyyy
import settingdust.lazyyyyy.bootstrap.config.LazyyyyyEarlyConfig
import settingdust.lazyyyyy.bootstrap.util.LoaderAdapter
import settingdust.lazyyyyy.bootstrap.util.ServiceLoaderUtil
import settingdust.lazyyyyy.bootstrap.util.TriState
import settingdust.lazyyyyy.bootstrap.util.config.ConfigIO
import java.awt.HeadlessException
import java.io.IOException
import java.nio.file.NoSuchFileException
import java.util.Properties
import javax.swing.JOptionPane

interface FeatureConfigUiFactory {
    fun create(): Config
    fun translate(key: String, vararg args: Any): String
}

fun registerFeatureConfigUiIfAvailable() {
    if (LoaderAdapter.getInstance().isModLoaded("fzzy_config")) FeatureConfigUi.register()
}

object FeatureConfigUi {
    private val factory by lazy { ServiceLoaderUtil.findService(FeatureConfigUiFactory::class.java) }
    private val config = LazyyyyyEarlyConfig.instance()
    private val initial: MutableMap<String, TriState> by lazy {
        val path = config.filePath
        val properties = try {
            ConfigIO.readProperties(path)
        } catch (_: NoSuchFileException) {
            Properties()
        } catch (e: IOException) {
            Lazyyyyy.LOGGER.error("Failed to read early feature configuration from {}", path, e)
            Properties()
        }
        config.definitions.associate { definition ->
            val value = when (properties.getProperty(definition.name())?.lowercase()) {
                "true" -> TriState.TRUE
                "false" -> TriState.FALSE
                else -> TriState.DEFAULT
            }
            definition.name() to value
        }.toMutableMap()
    }
    private var pending: Map<String, TriState> = emptyMap()

    fun value(key: String): UiTriState = UiTriState.valueOf(initial.getValue(key).name)

    @Synchronized
    fun save(values: Map<String, UiTriState>) {
        pending = values.mapValues { TriState.valueOf(it.value.name) }.filter { (key, value) -> initial[key] != value }
        retry()
    }

    @Synchronized
    fun retry() {
        val changes = pending
        if (changes.isEmpty()) return
        while (true) {
            try {
                FeatureConfigEdits.save(config, changes)
                initial.putAll(changes)
                pending = emptyMap()
                return
            } catch (e: Exception) {
                Lazyyyyy.LOGGER.error("Failed to save early feature configuration", e)
                val detail = factory.translate("lazyyyyy.early_features.save_error", e.localizedMessage ?: e.javaClass.simpleName)
                if (!askRetry(detail)) return
            }
        }
    }

    private fun askRetry(message: String): Boolean = try {
        val retry = factory.translate("lazyyyyy.early_features.retry_save.button")
        JOptionPane.showOptionDialog(null, message, factory.translate("lazyyyyy.early_features"),
            JOptionPane.YES_NO_OPTION, JOptionPane.ERROR_MESSAGE, null,
            arrayOf(retry, factory.translate("gui.cancel")), retry) == 0
    } catch (e: HeadlessException) {
        Lazyyyyy.LOGGER.error("Cannot display configuration error dialog", e)
        false
    }

    @Suppress("DEPRECATION")
    fun register() {
        ConfigApi.registerConfig(factory.create(), { factory.create() }, RegisterType.CLIENT)
    }
}
