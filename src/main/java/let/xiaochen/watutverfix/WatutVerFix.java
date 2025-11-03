package let.xiaochen.watutverfix;

import com.google.inject.Inject;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.proxy.ProxyInitializeEvent;
import com.velocitypowered.api.plugin.Plugin;
import com.velocitypowered.api.proxy.ProxyServer;
import org.slf4j.Logger;

@Plugin(id = "watutverfix",
        name = "WatutVerFix",
        version = "0.1",
        description = "Fix watut:nbt format mismatch between 1.20.1 and 1.20.2+",
        authors = {"xiaochen"})
public class WatutVerFix {

    private final ProxyServer server;
    private final Logger logger;

    @Inject
    public WatutVerFix(ProxyServer server, Logger logger) {
        this.server = server;
        this.logger = logger;
    }

    @Subscribe
    public void onInit(ProxyInitializeEvent e) {
        server.getEventManager().register(this, new PluginMessageListener(this));
        logger.info("WatutVerFix loaded — watut:nbt patch applied.");
    }

    public ProxyServer server() { return server; }
    public Logger logger() { return logger; }
}