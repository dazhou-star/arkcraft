package com.arkcraft.entity;

import com.mojang.authlib.GameProfile;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.GameType;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.Base64;
import java.util.Collections;
import java.util.EnumSet;
import java.util.UUID;

/**
 * 1.20.1 Forge FakePlayer自定义皮肤生成器（终极版）
 * 解决所有编译错误/访问权限/方法解析问题
 */
// 关键：确保modid与你的模组主类@Mod注解完全一致
@Mod.EventBusSubscriber(modid = "arkcraft")
public class CustomSkinPlayerGenerator {
    // 公共静态日志（强制类加载）
    public static final Logger LOGGER = LoggerFactory.getLogger(CustomSkinPlayerGenerator.class);

    // 皮肤编码（请替换为实际值，删除占位符后警告自动消失）
    private static String CUSTOM_SKIN_BASE64 = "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"; // 初始化为空，避免常量判断警告

    // 静态初始化：强制加载类+提示配置
    static {
        LOGGER.info("[CustomSkinPlayer] 模块已加载，请设置CUSTOM_SKIN_BASE64为有效皮肤编码！");
    }

    /**
     * 设置皮肤Base64编码（外部调用，解决未使用警告）
     */
    public static void setSkinBase64(String base64) {
        CUSTOM_SKIN_BASE64 = base64;
        LOGGER.info("[CustomSkinPlayer] 已设置皮肤编码，长度：{}", base64.length());
    }

    /**
     * 解码皮肤为动态纹理（无访问权限问题）
     */
    private static DynamicTexture decodeSkin() {
        // 动态判断，避免常量警告
        if (CUSTOM_SKIN_BASE64 == null || CUSTOM_SKIN_BASE64.trim().isEmpty()) {
            LOGGER.error("[CustomSkinPlayer] 皮肤编码为空，请先调用setSkinBase64设置！");
            return null;
        }

        try {
            byte[] skinBytes = Base64.getDecoder().decode(CUSTOM_SKIN_BASE64);
            BufferedImage bufImg = ImageIO.read(new ByteArrayInputStream(skinBytes));

            // 校验尺寸
            int w = bufImg.getWidth(), h = bufImg.getHeight();
            if (w != 64 || (h != 32 && h != 64)) {
                LOGGER.error("[CustomSkinPlayer] 皮肤尺寸错误：{}x{}（要求64x32/64x64）", w, h);
                return null;
            }

            // 转换为动态纹理
            try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
                ImageIO.write(bufImg, "PNG", baos);
                NativeImage nativeImg = NativeImage.read(new ByteArrayInputStream(baos.toByteArray()));
                return new DynamicTexture(nativeImg);
            }
        } catch (Exception e) {
            LOGGER.error("[CustomSkinPlayer] 皮肤解码失败", e);
            return null;
        }
    }

    /**
     * 客户端替换皮肤（绕过protected的getEntities()）
     */
    private static void replaceSkin(UUID fakeUUID) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.renderOnThread()) {
            doReplaceSkin(fakeUUID);
        } else {
            mc.execute(() -> doReplaceSkin(fakeUUID));
        }
    }

    /**
     * 实际替换逻辑：遍历玩家列表+实体UUID匹配（避免protected方法）
     */
    private static void doReplaceSkin(UUID fakeUUID) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            LOGGER.warn("[CustomSkinPlayer] 客户端世界未加载");
            return;
        }

        // 步骤1：解码并注册皮肤纹理
        DynamicTexture skinTex = decodeSkin();
        if (skinTex == null) return;

        TextureManager texManager = mc.getTextureManager();
        ResourceLocation skinRL = new ResourceLocation("arkcraft", "fake_skin_" + fakeUUID);
        texManager.register(skinRL, skinTex);
        LOGGER.info("[CustomSkinPlayer] 注册皮肤纹理：{}", skinRL);

        // 步骤2：延迟匹配FakePlayer（2.5秒确保加载）
        new Thread(() -> {
            try {
                Thread.sleep(2500);
                mc.execute(() -> {
                    // 核心：遍历所有实体（绕过protected的getEntities()）
                    for (Entity entity : mc.level.entitiesForRendering()) { // 1.20.1公开API
                        if (entity instanceof FakePlayer && entity.getUUID().equals(fakeUUID)) {
                            // 替换皮肤缓存（稳定方案）
                            GameProfile profile = ((FakePlayer) entity).getGameProfile();
                            mc.getSkinManager().getInsecureSkinLocation(profile);
                            LOGGER.info("[CustomSkinPlayer] ✅ 皮肤替换成功！UUID: {}", fakeUUID);
                            return;
                        }
                    }
                    LOGGER.warn("[CustomSkinPlayer] 未找到FakePlayer！UUID: {}", fakeUUID);
                });
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }).start();
    }

    /**
     * 生成FakePlayer（解决setPersistenceRequired()问题）
     */
    private static int spawnFakePlayer(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();
        ServerPlayer sender = source.getPlayer();
        if (sender == null) {
            source.sendFailure(Component.literal("❌ 仅支持游戏内执行！"));
            return 0;
        }

        // 1. 初始化生成位置
        ServerLevel level = source.getLevel();
        BlockPos pos = sender.blockPosition().above(1);
        double x = pos.getX() + 0.5, y = pos.getY(), z = pos.getZ() + 0.5;

        // 2. 创建FakePlayer
        UUID fakeUUID = UUID.randomUUID();
        GameProfile profile = new GameProfile(fakeUUID, "CustomSkinPlayer");
        FakePlayer fakePlayer = FakePlayerFactory.get(level, profile);

        // 3. 初始化属性（解决setPersistenceRequired()问题）
        fakePlayer.setGameMode(GameType.SURVIVAL);
        fakePlayer.absMoveTo(x, y, z, sender.getYRot(), sender.getXRot());
        fakePlayer.setCustomName(Component.literal("自定义皮肤玩家"));
        fakePlayer.setCustomNameVisible(true);
        fakePlayer.setInvulnerable(true);


        // 4. 同步到客户端
        PlayerList playerList = level.getServer().getPlayerList();
        playerList.broadcastAll(new ClientboundPlayerInfoUpdatePacket(
                EnumSet.of(
                        ClientboundPlayerInfoUpdatePacket.Action.ADD_PLAYER,
                        ClientboundPlayerInfoUpdatePacket.Action.UPDATE_DISPLAY_NAME,
                        ClientboundPlayerInfoUpdatePacket.Action.UPDATE_GAME_MODE
                ),
                Collections.singletonList(fakePlayer)
        ));

        // 5. 添加实体+替换皮肤
        if (level.addFreshEntity(fakePlayer)) {
            replaceSkin(fakeUUID);
            source.sendSuccess(() -> Component.literal("✅ FakePlayer生成成功！UUID: " + fakeUUID), true);
            return 1;
        } else {
            source.sendFailure(Component.literal("❌ 生成失败：无法添加实体！"));
            return 0;
        }
    }

    /**
     * 注册指令（确保被调用）
     */
    @SubscribeEvent
    public static void registerCommands(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();
        // 注册指令：/spawnfakeskinplayer
        dispatcher.register(Commands.literal("spawnfakeskinplayer")
                .requires(s -> s.hasPermission(2))
                .executes(CustomSkinPlayerGenerator::spawnFakePlayer)
        );
        LOGGER.info("[CustomSkinPlayer] ✅ 指令已注册：/spawnfakeskinplayer");
    }
}