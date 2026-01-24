package com.arkcraft.client.skin;

import net.minecraft.resources.ResourceLocation;

import java.util.*;

/**
 * 干员皮肤贴图映射表
 */
public class ArkSkins {

    /** 英文ID -> 贴图 */
    private static final Map<String, ResourceLocation> SKINS = new HashMap<>();

    /** 别名 -> 英文ID（用于中文召唤） */
    private static final Map<String, String> ALIAS_TO_ID = new HashMap<>();

    // ====== 英文 ID 常量 ======
    public static final String WEEDY  = "weedy";
    public static final String BLKKGT = "blkkgt";
    public static final String SLCHAN = "slchan";

    static {
        // ===== 注册皮肤 =====
        register(
                WEEDY,
                "温蒂", "weedy",
                new ResourceLocation("arkcraft", "textures/entity/operator/weedy.png")
        );

        register(
                BLKKGT,
                "锏", "blkkgt",
                new ResourceLocation("arkcraft", "textures/entity/operator/blkkgt.png")
        );

        register(
                SLCHAN,
                "崖心", "slchan",
                new ResourceLocation("arkcraft", "textures/entity/operator/slchan.png")
        );
    }

    /** 注册一个皮肤 + 多个别名 */
    private static void register(String id, String zhName, String enName, ResourceLocation texture) {
        SKINS.put(id, texture);

        // 别名映射
        ALIAS_TO_ID.put(id.toLowerCase(), id);
        ALIAS_TO_ID.put(zhName, id);
        ALIAS_TO_ID.put(enName.toLowerCase(), id);
    }

    /** 根据任意输入（中/英）获取贴图 */
    public static ResourceLocation get(String input) {
        String id = resolveId(input);
        return id == null ? null : SKINS.get(id);
    }

    /** 解析输入 -> 英文ID */
    public static String resolveId(String input) {
        if (input == null) return null;
        return ALIAS_TO_ID.get(input.toLowerCase());
    }

    /** Tab 补全用（返回所有可用输入） */
    public static Collection<String> getAllKeys() {
        return ALIAS_TO_ID.keySet();
    }
}
