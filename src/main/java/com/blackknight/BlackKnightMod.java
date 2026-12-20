package com.blackknight;

import com.blackknight.entity.BlackKnight;
import com.blackknight.item.KnightAxeItem;
import com.mojang.logging.LogUtils;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.slf4j.Logger;

@Mod(BlackKnightMod.MODID)
public final class BlackKnightMod {
    public static final String MODID = "blackknight";
    public static final Logger LOGGER = LogUtils.getLogger();

    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MODID);
    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, MODID);

    /** The boss. Size at scale 1.0; the scale attribute makes him 1.6x bigger (about 3.4 blocks tall with horns). */
    public static final RegistryObject<EntityType<BlackKnight>> BLACK_KNIGHT = ENTITIES.register("black_knight",
            () -> EntityType.Builder.of(BlackKnight::new, MobCategory.MONSTER)
                    .sized(0.9F, 2.0F)
                    .fireImmune()
                    .clientTrackingRange(10)
                    .build(ENTITIES.key("black_knight")));

    /** The Black Knight's Axe: only dropped by the Black Knight. */
    public static final RegistryObject<Item> KNIGHT_AXE = ITEMS.register("knight_axe",
            () -> new KnightAxeItem(new Item.Properties()
                    .setId(ITEMS.key("knight_axe"))
                    .fireResistant()
                    .rarity(Rarity.EPIC)));

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MODID, path);
    }

    public BlackKnightMod(FMLJavaModLoadingContext context) {
        var modBusGroup = context.getModBusGroup();
        ITEMS.register(modBusGroup);
        ENTITIES.register(modBusGroup);

        EntityAttributeCreationEvent.BUS.addListener(e -> e.put(BLACK_KNIGHT.get(), BlackKnight.createAttributes().build()));
        BuildCreativeModeTabContentsEvent.BUS.addListener(BlackKnightMod::addCreative);
    }

    private static void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.COMBAT) {
            event.accept(KNIGHT_AXE);
        }
    }
}
