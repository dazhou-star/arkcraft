package com.arkcraft.event;

import com.arkcraft.item.ArkWeapon;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import static com.arkcraft.skill.PlayerSkillManager.getActiveSkill;

@Mod.EventBusSubscriber
public class WeaponTickHandler {

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Player player = event.player;

        if (getActiveSkill(player) != null) return;

        for (var stack : player.getInventory().items) {
            if (stack.getItem() instanceof ArkWeapon weapon) {
                weapon.tickSP(stack);
            }
        }
    }
}
