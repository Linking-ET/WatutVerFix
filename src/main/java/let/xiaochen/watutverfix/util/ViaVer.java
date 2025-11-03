package let.xiaochen.watutverfix.util;

import com.viaversion.viaversion.api.Via;
import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.plugin.Plugin;

import java.util.concurrent.ExecutionException;

public final class ViaVer {
    private ViaVer() {}

    /* 当前子服经 Via 映射后的协议号 */
    public static int serverVer(Player player) {
        try {
            return player.getCurrentServer()
                    .orElseThrow()
                    .getServer()
                    .ping()
                    .toCompletableFuture()
                    .get()          // 同步等 1s 内返回
                    .getVersion()
                    .getProtocol();
        } catch (InterruptedException | ExecutionException e) {
            throw new RuntimeException(e);
        }
    }

    /* 客户端原始协议号 */
    public static int clientVer(Player player) {
        return Via.getAPI().getPlayerVersion(player.getUniqueId());
    }

    /* 运行时是否存在 ViaAPI */
    public static boolean isAvailable() {
        try {
            Class.forName("com.viaversion.viaversion.api.Via");
            return true;
        } catch (ClassNotFoundException e) {
            return false;
        }
    }
}