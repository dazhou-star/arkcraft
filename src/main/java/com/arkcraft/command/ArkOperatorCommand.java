package com.arkcraft.command;

import com.arkcraft.Arkcraft;
import com.arkcraft.client.skin.ArkSkins;
import com.arkcraft.entity.ModEntities;
import com.arkcraft.entity.OperatorEntity;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;

/**
 * 干员生成命令
 * 使用: /arkoperator <skinId>
 */
public class ArkOperatorCommand {

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {

        dispatcher.register(
                Commands.literal("arkoperator")
                        .requires(src -> src.hasPermission(2))
                        .then(
                                Commands.argument("skin", StringArgumentType.word())
                                        .executes(ctx -> {

                                            try {
                                                CommandSourceStack source = ctx.getSource();
                                                Player player = source.getPlayerOrException();
                                                ServerLevel level = source.getLevel();

                                                String skinId = StringArgumentType.getString(ctx, "skin");

                                                // 从 ArkSkins 获取皮肤贴图
                                                ResourceLocation skinLocation = ArkSkins.get(skinId);

                                                if (skinLocation == null) {
                                                    source.sendFailure(
                                                            Component.literal(
                                                                    "未知皮肤ID: " + skinId
                                                            )
                                                    );
                                                    return 0;
                                                }

                                                OperatorEntity op =
                                                        ModEntities.OPERATOR.get().create(level);

                                                if (op == null) return 0;

                                                Arkcraft.LOGGER.info("皮肤资源{}", skinLocation);

                                                op.moveTo(player.position());
                                                op.setSkin(skinLocation);

                                                level.addFreshEntity(op);

                                                source.sendSuccess(
                                                        () -> Component.literal(
                                                                "已生成 Operator，皮肤 = " + skinId
                                                        ),
                                                        true
                                                );

                                                return 1;
                                            } catch (CommandSyntaxException e) {
                                                throw new RuntimeException(e);
                                            }
                                        })
                        )
        );
    }
}
