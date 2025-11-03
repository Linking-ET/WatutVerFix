package let.xiaochen.watutverfix;

import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.connection.PluginMessageEvent;
import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.ServerConnection;
import let.xiaochen.watutverfix.util.NbtPatchUtil;
import let.xiaochen.watutverfix.util.ViaVer;
import net.kyori.adventure.nbt.BinaryTagIO;
import net.kyori.adventure.nbt.CompoundBinaryTag;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

public class PluginMessageListener {

    private static final String CHANNEL = "watut:nbt";
    private final WatutVerFix plugin;

    public PluginMessageListener(WatutVerFix plugin) {
        this.plugin = plugin;
    }

    @Subscribe
    public void onPluginMessage(PluginMessageEvent event) {
        if (!event.getIdentifier().getId().equals(CHANNEL)) return;

        if (event.getSource() instanceof ServerConnection serverConn
                && event.getTarget() instanceof Player player) {

            try {
                byte[] original = event.getData();

                /* 1. 取版本号：优先 ViaAPI，否则回退原生 */
                int serverVer;
                int clientVer;
                if (ViaVer.isAvailable()) {
                    try {
                        serverVer = ViaVer.serverVer(player);   // public 现在可访问
                    } catch (Exception e) {
                        plugin.logger().warn("Could not ping server for protocol, fallback to 767 (1.21.1)", e);
                        serverVer = 767;
                    } // 经过 Via 映射后的子服版本
                    clientVer = ViaVer.clientVer(player); // 原始客户端版本
                } else {
                    serverVer = fallbackServerVer(serverConn);   // 见下方方法
                    clientVer = player.getProtocolVersion().getProtocol();
                }

                byte[] patched = patch(original, serverVer, clientVer);
                if (patched != null) {
                    event.setResult(PluginMessageEvent.ForwardResult.handled());
                    player.sendPluginMessage(event.getIdentifier(), patched);
                }
            } catch (IOException e) {
                plugin.logger().warn("Failed to patch watut:nbt for {}", player.getUsername(), e);
            }
        }
    }

    /* 粗略拿到子服协议号：先 ping 一次，失败就默认 1.21.1 */
    private int fallbackServerVer(ServerConnection conn) {
        try {
            return conn.getServer()
                    .ping()
                    .toCompletableFuture()
                    .get()          // 同步等 1 秒
                    .getVersion()
                    .getProtocol();
        } catch (Exception e) {
            plugin.logger().warn("Could not ping {} for protocol version, fallback to 767 (1.21.1)",
                    conn.getServerInfo().getName());
            return 767; // 1.21.1
        }
    }

    /* 真正的转换逻辑：serverNew == clientNew 时无需处理 */
    private byte[] patch(byte[] src, int serverVer, int clientVer) throws IOException {
        boolean serverNew = serverVer >= NbtPatchUtil.V1_20_2; // 1.20.2+
        boolean clientNew = clientVer >= NbtPatchUtil.V1_20_2;

        if (serverNew == clientNew) return null;

        if (serverNew && !clientNew) {
            // 子服无头 -> 客户端要有头
            CompoundBinaryTag nbt = BinaryTagIO.reader().readNameless(new ByteArrayInputStream(src));
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            BinaryTagIO.writer().write(nbt, out);
            return out.toByteArray();
        }
        if (!serverNew && clientNew) {
            // 子服有头 -> 客户端要无头
            CompoundBinaryTag nbt = BinaryTagIO.reader().read(new ByteArrayInputStream(src));
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            BinaryTagIO.writer().writeNameless(nbt, out);
            return out.toByteArray();
        }
        return null;
    }
}