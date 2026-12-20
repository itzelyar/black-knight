package com.blackknight.item;

import net.minecraft.network.chat.Component;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

import java.util.function.Consumer;

/**
 * The Black Knight's Axe. Only dropped by the Black Knight.
 *  - 2x a netherite axe: 20 attack damage (netherite axe: 10) and 2x the durability (4062)
 *  - but it mines only as fast as an iron axe
 */
public class KnightAxeItem extends AxeItem {
    /** Like netherite (what it can mine, repaired with netherite ingots), but double durability and iron-axe speed. */
    public static final ToolMaterial MATERIAL = new ToolMaterial(
            BlockTags.INCORRECT_FOR_NETHERITE_TOOL,
            4062,   // durability: 2x netherite (2031)
            6.0F,   // mining speed: same as iron (netherite is 9)
            4.0F,   // damage bonus: same as netherite
            15,     // enchantability: same as netherite
            ItemTags.NETHERITE_TOOL_MATERIALS);

    public KnightAxeItem(Item.Properties properties) {
        // netherite axe: 1 + 4 + 5 = 10 damage. This axe: 1 + 4 + 15 = 20 damage (2x). Same attack speed.
        super(MATERIAL, 15.0F, -3.0F, properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display,
                                Consumer<Component> tooltip, TooltipFlag flag) {
        tooltip.accept(Component.translatable("tooltip.blackknight.knight_axe").withStyle(s -> s.withColor(0x9A7FC0)));
    }
}
