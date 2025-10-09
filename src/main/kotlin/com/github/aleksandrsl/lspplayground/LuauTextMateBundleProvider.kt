import com.intellij.openapi.application.PluginPathManager
import org.jetbrains.plugins.textmate.api.TextMateBundleProvider

class LuauTextMateBundleProvider : TextMateBundleProvider {
    override fun getBundles(): List<TextMateBundleProvider.PluginBundle> {
        return PluginPathManager.getPluginResource(javaClass, "textmate/luau")?.toPath()?.let {
            listOf(
                TextMateBundleProvider.PluginBundle(
                    "Luau",
                    it
                )
            )
        } ?: emptyList()
    }
}
