package com.arkcraft.item;

import com.arkcraft.skill.ArkSkill;
import com.arkcraft.skill.ArkSkillTriggerType;
import com.arkcraft.skill.SkillContext;
import com.arkcraft.sp.ISPWeapon;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.TextColor;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;

public abstract class ArkWeapon extends ArkcraftItem implements ISPWeapon {

    protected String name;

    protected float attack;
    protected float attackSpeed;

    protected List<String> talents = new ArrayList<>();
    protected ArkSkill skill;

    protected int spInitial = 0;
    protected int spMax = 30;
    protected float spRegen = 1f;

    protected String skillTrigger = "手动触发";
    protected String spRegenType = "自动回复";
    protected String skillDescription = "";

    public ArkWeapon(String name, float attack, float attackSpeed, Item.Properties properties, ArkcraftItemRarity rarity) {
        super(properties, ArkcraftItemCategory.WEAPON, rarity);
        this.name = name;
        this.attack = attack;
        this.attackSpeed = attackSpeed;
    }


    // ===== SP =====
    @Override
    public float getSpCurrent(ItemStack stack) {
        return stack.getOrCreateTag().getFloat("SP");
    }

    @Override
    public int getMaxSP(ItemStack stack) {
        return spMax;
    }

    @Override
    public void setSP(ItemStack stack, float value) {
        stack.getOrCreateTag().putFloat("SP", value);
    }

    protected void ensureSP(ItemStack stack) {
        if (!stack.getOrCreateTag().contains("SP")) {
            setSP(stack, spInitial);
        }
    }

    public void tickSP(ItemStack stack) {
        ensureSP(stack);
        setSP(stack, Math.min(spMax, getSpCurrent(stack) + spRegen / 20f));
    }

    // ===== 技能触发（所有武器通用）=====
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        ensureSP(stack);

        if (!level.isClientSide && skill != null) {
            if (getSpCurrent(stack) >= skill.getCost()
                    && com.arkcraft.skill.PlayerSkillManager.getActiveSkill(player) == null) {

                if (com.arkcraft.skill.PlayerSkillManager.startSkill(player, skill,
                        new com.arkcraft.skill.SkillContext())) {
                    setSP(stack, getSpCurrent(stack) - skill.getCost());
                }
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    /**
     * 尝试触发技能
     * @param player 施法者
     * @param stack 手持武器
     * @return true 表示技能成功触发
     */
    protected boolean tryStartSkill(Player player, ItemStack stack) {
        if (skill == null || skill.getTriggerType() != ArkSkillTriggerType.MANUAL) return false;
        ensureSP(stack);

        // SP 不够 或 已有技能在进行中
        if (getSpCurrent(stack) < skill.getCost() ||
                com.arkcraft.skill.PlayerSkillManager.getActiveSkill(player) != null) {
            return false;
        }

        // 创建技能上下文
        SkillContext ctx = new SkillContext();
        ctx.setCaster(player);
        ctx.setWeapon(stack);
        ctx.setLevel(player.level());


        // 尝试启动技能
        boolean started = com.arkcraft.skill.PlayerSkillManager.startSkill(player, skill, ctx);
        if (started) {
            // 扣除 SP
            setSP(stack, getSpCurrent(stack) - skill.getCost());
        }
        return started;
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        // 2. SP 显示
        tooltip.add(Component.literal("SP: " + Math.round(getSpCurrent(stack)) + " / " + Math.round(spMax)));

        // 3. 天赋：数字染浅蓝
        for (String talent : talents) {
            tooltip.add(buildTextWithBlueNumbers(talent, "[天赋] "));
        }

        // 4. 技能
        if (skill != null) {
            String skillName = skill.getName();
            String costText = !"被动".equals(skillTrigger) ? " [⚡" + skill.getCost() + "]" : "";
            String durationText = skill.getDuration() > 0 ? " [⏱" + skill.getDuration() / 20 + "]" : "";

            // 回复方式染色
            int typeColor;
            switch (spRegenType) {
                case "攻击回复" -> typeColor = 0xFFA500; // 橙色
                case "受击回复" -> typeColor = 0xFFFF00; // 黄色
                case "自动回复" -> typeColor = 0x00FF00; // 绿色
                case "被动" -> typeColor = 0xAAAAAA; // 灰色
                default -> typeColor = 0xFFFFFF; // 白色备用
            }

            // 触发方式染色
            int triggerColor;
            switch (skillTrigger) {
                case "自动触发" -> triggerColor = 0x00FF00; // 绿色
                case "手动触发" -> triggerColor = 0x1E90FF; // 深蓝色
                case "被动" -> triggerColor = 0xAAAAAA; // 灰色
                default -> triggerColor = 0xFFFFFF;
            }

            // 构建技能行组件
            tooltip.add(
                    Component.literal("[技能] " + skillName + " [")
                            .append(Component.literal(spRegenType).withStyle(s -> s.withColor(TextColor.fromRgb(typeColor))))
                            .append(Component.literal("|"))
                            .append(Component.literal(skillTrigger).withStyle(s -> s.withColor(TextColor.fromRgb(triggerColor))))
                            .append(Component.literal("]"))
                            .append(Component.literal(costText))
                            .append(Component.literal(durationText))
            );

            // 技能描述：数字染蓝
            tooltip.add(buildTextWithBlueNumbers(skillDescription, ""));
        }
        super.appendHoverText(stack, level, tooltip, flag);
    }

    @Override
    public Component getName(ItemStack stack) {
        return Component.literal(name)
                .setStyle(rarity.getStyle().withBold(true));
    }
    /**
     * 辅助方法：把字符串中的数字染浅蓝
     */
    private static MutableComponent buildTextWithBlueNumbers(String text, String prefix) {
        MutableComponent result = Component.literal(prefix);
        int lastIndex = 0;
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("([+-]?\\d+(?:\\.\\d+)?%?)").matcher(text);
        while (m.find()) {
            if (m.start() > lastIndex) {
                result.append(Component.literal(text.substring(lastIndex, m.start())));
            }
            result.append(Component.literal(m.group(1)).withStyle(s -> s.withColor(TextColor.fromRgb(0x00BFFF))));
            lastIndex = m.end();
        }
        if (lastIndex < text.length()) {
            result.append(Component.literal(text.substring(lastIndex)));
        }
        return result;
    }



    public void addTalent(String talent) { talents.add(talent); }

    public void setSkill(ArkSkill skill, String spRegenType, String skillTrigger, String skillDescription) {
        this.skill = skill;
        this.spRegenType = spRegenType;
        this.skillTrigger = skillTrigger;
        this.skillDescription = skillDescription;
    }
}
