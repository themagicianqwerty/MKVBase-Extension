package recloudstream

import com.lagradost.cloudstream3.plugins.BasePlugin
import com.lagradost.cloudstream3.plugins.CloudstreamPlugin

@CloudstreamPlugin
class MKVBasePlugin : BasePlugin() {
    override fun load() {
        registerMainAPI(MKVBaseProvider())
    }
}
