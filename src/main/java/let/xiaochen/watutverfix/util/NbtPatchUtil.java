package let.xiaochen.watutverfix.util;

import net.kyori.adventure.nbt.BinaryTagIO;
import net.kyori.adventure.nbt.CompoundBinaryTag;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;



public final class NbtPatchUtil {
    public enum PatchDir {
        NOOP,      // 无需转换
        TO_OLD,    // 子服新格式 → 客户端旧格式（加头）
        TO_NEW     // 子服旧格式 → 客户端新格式（剥头）
    }

    /* =============== 常量 =============== */
    public static final int V1_20_2 = 764; // 1.20.2 协议号分界线

    /* =============== 工具方法 =============== */

    /**
     * 根据「服务端映射后协议号」和「客户端原始协议号」决定是否需要 patch，
     * 返回 null 表示无需转换，否则返回新字节数组。
     */
    public static byte[] tryPatch(byte[] src, int serverVer, int clientVer) throws IOException {
        boolean serverNew = serverVer >= V1_20_2;
        boolean clientNew = clientVer >= V1_20_2;

        if (serverNew == clientNew) return null; // 格式一致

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

    private NbtPatchUtil() {}
}