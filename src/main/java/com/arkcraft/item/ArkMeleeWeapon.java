package com.arkcraft.item;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;

public abstract class ArkMeleeWeapon extends ArkWeapon {

    private final Multimap<Attribute, AttributeModifier> attributes;

    protected ArkMeleeWeapon(String name, float attack, float attackSpeed, Item.Properties properties, ArkcraftItemRarity rarity) {
        super(name, attack, attackSpeed, properties, rarity);

        attributes = ImmutableMultimap.of(
                Attributes.ATTACK_DAMAGE,
                new AttributeModifier(BASE_ATTACK_DAMAGE_UUID, "Ark melee damage",
                        attack, AttributeModifier.Operation.ADDITION),
                Attributes.ATTACK_SPEED,
                new AttributeModifier(BASE_ATTACK_SPEED_UUID, "Ark melee speed",
                        attackSpeed, AttributeModifier.Operation.ADDITION)
        );
    }

    @Override
    public Multimap<Attribute, AttributeModifier>
    getDefaultAttributeModifiers(EquipmentSlot slot) {
        return slot == EquipmentSlot.MAINHAND
                ? attributes
                : super.getDefaultAttributeModifiers(slot);
    }
}
