package semicoloncolonel.mobilestream.patches.straitstimes.misc

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import semicoloncolonel.mobilestream.patches.straitstimes.shared.Constants
import semicoloncolonel.mobilestream.patches.straitstimes.shared.HTML_LOADS
import semicoloncolonel.mobilestream.patches.straitstimes.shared.filterWebViewLoads

// The Straits Times 11.12.0 is a Flutter app. Two sections at the end of an article
// are removed:
//
//   "From around the web"  Taboola's widget. Flutter writes a small HTML page that
//                          loads Taboola's script and hands it to a WebView. The page
//                          is replaced with an empty one before the WebView loads it,
//                          and the WebView stays a few pixels tall.
//
//   "Recommended buys"     SPH's shopping widget. It is switched by
//                          enable_shopping_widget inside retail_link_converter_config,
//                          a Remote Config value. A patched app cannot fetch Remote
//                          Config, because Firebase refuses the new signature, so the
//                          app uses the defaults bundled in its assets. The switch is
//                          turned off there.

private val REMOTE_CONFIG_DEFAULTS = listOf(
    "assets/flutter_assets/assets/remote-config/prod/remote_config_defaults.xml",
    "assets/flutter_assets/assets/remote-config/uat/remote_config_defaults.xml",
)
private const val SHOPPING_WIDGET_ON = "\"enable_shopping_widget\":true"
private const val SHOPPING_WIDGET_OFF = "\"enable_shopping_widget\":false"

private val hideShoppingWidgetPatch = resourcePatch {
    execute {
        REMOTE_CONFIG_DEFAULTS.forEach { path ->
            val file = get(path)
            if (!file.exists()) throw PatchException("The Straits Times: $path not found")
            val text = file.readText()
            if (SHOPPING_WIDGET_ON !in text) {
                throw PatchException("The Straits Times: the shopping widget switch was not found in $path")
            }
            file.writeText(text.replace(SHOPPING_WIDGET_ON, SHOPPING_WIDGET_OFF))
        }
    }
}

@Suppress("unused")
val hideArticleSectionsPatch = bytecodePatch(
    name = "Hide article sections",
    description = "Hides the Taboola \"From around the web\" section and the \"Recommended buys\" section at the end of articles.",
) {
    category("Interface")
    compatibleWith(Constants.COMPATIBILITY)
    dependsOn(hideShoppingWidgetPatch)
    extendWith("extensions/extension.mpe")

    execute {
        if (filterWebViewLoads(HTML_LOADS, "filterHtml") == 0) {
            throw PatchException("The Straits Times: Flutter WebView HTML loads not found")
        }
    }
}
