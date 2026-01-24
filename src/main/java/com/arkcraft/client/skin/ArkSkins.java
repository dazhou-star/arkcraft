package com.arkcraft.client.skin;

import net.minecraft.resources.ResourceLocation;

import java.util.HashMap;
import java.util.Map;

/**
 * 干员皮肤贴图映射表
 * 存储本地贴图的 ResourceLocation
 */
public class ArkSkins {

    private static final Map<String, ResourceLocation> SKINS = new HashMap<>();

    // 干员皮肤 ID 常量
    public static final String WEEDY = "weedy";
    public static final String BLKKGT = "blkkgt";
    public static final String SLCHAN = "slchan";

    static {
        // 注册皮肤贴图路径
        SKINS.put(
                WEEDY,
                new ResourceLocation(
                        "arkcraft",
                        "textures/entity/operator/weedy.png"
                )
        );
        SKINS.put(
                BLKKGT,
                new ResourceLocation(
                        "arkcraft",
                        "textures/entity/operator/blkkgt.png")
        );
        SKINS.put(
                SLCHAN,
                new ResourceLocation(
                        "arkcraft",
                        "textures/entity/operator/slchan.png")
        );
    }

    /**
     * 获取皮肤贴图
     * @param id 皮肤 ID
     * @return ResourceLocation 贴图路径，不存在则返回 null
     */
    public static ResourceLocation get(String id) {
        return SKINS.get(id);
    }
}
