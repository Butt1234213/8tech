package net.smeh8.eighttech.material;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllItems;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.eventbus.api.IEventBus;

import net.smeh8.eighttech.element.Compound;
import net.smeh8.eighttech.element.Element;
import net.smeh8.eighttech.tier.VoltageTier;
import net.smeh8.eighttech.utils.BlockOrItemVariant;
import net.smeh8.eighttech.utils.MapFix;

import java.util.Map;

public class AllMaterials {
    public static Material TEST_MATERIAL;
    public static Material TEST_COLOR_MATERIAL;

    public static Material IRON;
    public static Material COPPER;
    public static Material TIN;
    public static Material ZINC;
    public static Material NICKEL;
    public static Material LEAD;
    public static Material SILVER;
    public static Material GOLD;
    public static Material REDSTONE;
    public static Material GLOWSTONE;
    public static Material BRONZE;
    public static Material BRASS;

    public static Material TUNGSTEN_CARBIDE;

    public static void register(IEventBus eventBus) {
        TEST_MATERIAL = new Material("test_material", "Test Material",
                new Compound(MapFix.ordered_mapOfEntries(
                        Map.entry(new Compound.ElementVal(Element.Iron), 6),
                        Map.entry(new Compound.ElementVal(Element.Nickel), 1),
                        Map.entry(new Compound.ElementVal(Element.Manganese), 1),
                        Map.entry(new Compound.ElementVal(Element.Chromium), 1)
                )),
                new MaterialProperties().set_hasAll(true).set_tier(VoltageTier.HV)
        );
        TEST_COLOR_MATERIAL = new Material("test_color_material", "Test Color Material",
                new Compound(MapFix.ordered_mapOfEntries(
                         Map.entry(new Compound.ElementVal(Element.Tungsten), 1),
                         Map.entry(new Compound.ElementVal(Element.Aluminum), 2)
                )),
                new MaterialProperties().set_color(0x34BF49).set_hasAll(true).set_tier(VoltageTier.IV)
        );

        IRON = new Material("iron", "Iron",
                new Compound(MapFix.ordered_mapOfEntries(
                        Map.entry(new Compound.ElementVal(Element.Iron), 1)
                )),
                Map.ofEntries(
                        Map.entry("ingot", Map.ofEntries(Map.entry(
                                        new BlockOrItemVariant.ItemVal(() -> Items.IRON_INGOT),
                                        new ResourceLocation("minecraft", "iron_ingot")
                                ))
                        ),
                        Map.entry("plate", Map.ofEntries(Map.entry(
                                        new BlockOrItemVariant.ItemVal(AllItems.IRON_SHEET),
                                        new ResourceLocation("create", "iron_sheet")
                                ))
                        ),
                        Map.entry("block", Map.ofEntries(Map.entry(
                                        new BlockOrItemVariant.BlockVal(() -> Blocks.IRON_BLOCK),
                                        new ResourceLocation("minecraft", "iron_block")
                                ))
                        )
                ),
                new MaterialProperties().set_color(0xD8D8D8).set_hasAll(true).set_tier(VoltageTier.ULV)
        );
        COPPER = new Material("copper", "Copper",
                new Compound(MapFix.ordered_mapOfEntries(
                        Map.entry(new Compound.ElementVal(Element.Copper), 1)
                )),
                Map.ofEntries(
                        Map.entry("ingot", Map.ofEntries(Map.entry(
                                        new BlockOrItemVariant.ItemVal(() -> Items.COPPER_INGOT),
                                        new ResourceLocation("minecraft", "copper_ingot")
                                ))
                        ),
                        Map.entry("plate", Map.ofEntries(Map.entry(
                                        new BlockOrItemVariant.ItemVal(AllItems.COPPER_SHEET),
                                        new ResourceLocation("create", "copper_sheet")
                                ))
                        ),
                        Map.entry("block", Map.ofEntries(Map.entry(
                                        new BlockOrItemVariant.BlockVal(() -> Blocks.COPPER_BLOCK),
                                        new ResourceLocation("minecraft", "copper_block")
                                ))
                        )
                ),
                new MaterialProperties().set_color(0xE77B57).set_hasAll(true).set_tier(VoltageTier.ULV)
        );
        TIN = new Material("tin", "Tin",
                new Compound(MapFix.ordered_mapOfEntries(
                        Map.entry(new Compound.ElementVal(Element.Tin), 1)
                )),
                new MaterialProperties().set_color(0xAACFE6).set_hasAll(true).set_tier(VoltageTier.ULV)
        );
        ZINC = new Material("zinc", "Zinc",
                new Compound(MapFix.ordered_mapOfEntries(
                        Map.entry(new Compound.ElementVal(Element.Zinc), 1)
                )),
                Map.ofEntries(
                        Map.entry("ingot", Map.ofEntries(Map.entry(
                                        new BlockOrItemVariant.ItemVal(AllItems.ZINC_INGOT),
                                        new ResourceLocation("create", "zinc_ingot")
                                ))
                        ),
                        Map.entry("block", Map.ofEntries(Map.entry(
                                        new BlockOrItemVariant.BlockVal(AllBlocks.ZINC_BLOCK),
                                        new ResourceLocation("create", "zinc_block")
                                ))
                        )
                ),
                new MaterialProperties().set_color(0xCEFFDA).set_hasAll(true).set_tier(VoltageTier.ULV)
        );
        NICKEL = new Material("nickel", "Nickel",
                new Compound(MapFix.ordered_mapOfEntries(
                        Map.entry(new Compound.ElementVal(Element.Nickel), 1)
                )),
                new MaterialProperties().set_color(0xB0A075).set_hasAll(true).set_tier(VoltageTier.ULV)
        );
        LEAD = new Material("lead", "Lead",
                new Compound(MapFix.ordered_mapOfEntries(
                        Map.entry(new Compound.ElementVal(Element.Lead), 1)
                )),
                new MaterialProperties().set_color(0x575E79).set_hasAll(true).set_tier(VoltageTier.ULV)
        );
        SILVER = new Material("silver", "Silver",
                new Compound(MapFix.ordered_mapOfEntries(
                        Map.entry(new Compound.ElementVal(Element.Silver), 1)
                )),
                new MaterialProperties().set_color(0xB3BEC9).set_hasAll(true).set_sprite(MaterialProperties.MaterialSprite.Shiny).set_tier(VoltageTier.ULV)
        );
        GOLD = new Material("gold", "Gold",
                new Compound(MapFix.ordered_mapOfEntries(
                        Map.entry(new Compound.ElementVal(Element.Gold), 1)
                )),
                Map.ofEntries(
                        Map.entry("ingot", Map.ofEntries(Map.entry(
                                        new BlockOrItemVariant.ItemVal(() -> Items.GOLD_INGOT),
                                        new ResourceLocation("minecraft", "gold_ingot")
                                ))
                        ),
                        Map.entry("plate", Map.ofEntries(Map.entry(
                                        new BlockOrItemVariant.ItemVal(AllItems.GOLDEN_SHEET),
                                        new ResourceLocation("create", "golden_sheet")
                                ))
                        ),
                        Map.entry("block", Map.ofEntries(Map.entry(
                                        new BlockOrItemVariant.BlockVal(() -> Blocks.GOLD_BLOCK),
                                        new ResourceLocation("minecraft", "gold_block")
                                ))
                        )
                ),
                new MaterialProperties().set_color(0xFDF55F).set_hasAll(true).set_tier(VoltageTier.ULV)
        );
        REDSTONE = new Material("redstone", "Redstone",
                new Compound(MapFix.ordered_mapOfEntries(
                        Map.entry(new Compound.ElementVal(Element.Silicon), 1),
                        Map.entry(new Compound.CompoundVal(
                                new Compound(MapFix.ordered_mapOfEntries(
                                        Map.entry(new Compound.ElementVal(Element.Iron), 1),
                                        Map.entry(new Compound.ElementVal(Element.Sulfur), 2)
                                ))
                        ), 5),
                        Map.entry(new Compound.ElementVal(Element.Chromium), 1),
                        Map.entry(new Compound.ElementVal(Element.Aluminum), 2),
                        Map.entry(new Compound.ElementVal(Element.Oxygen), 3),
                        Map.entry(new Compound.ElementVal(Element.Mercury), 3)
                )),
                Map.ofEntries(
                        Map.entry("dust", Map.ofEntries(Map.entry(
                                        new BlockOrItemVariant.ItemVal(() -> Items.REDSTONE),
                                        new ResourceLocation("minecraft", "redstone")
                                ))
                        ),
                        Map.entry("block", Map.ofEntries(Map.entry(
                                        new BlockOrItemVariant.BlockVal(() -> Blocks.REDSTONE_BLOCK),
                                        new ResourceLocation("minecraft", "redstone_block")
                                ))
                        )
                ),
                new MaterialProperties().set_color(0xB81818).set_hasIngot(false).set_hasSheet(true).set_tier(VoltageTier.ULV)
        );
        GLOWSTONE = new Material("glowstone", "Glowstone",
                new Compound(MapFix.ordered_mapOfEntries(
                        Map.entry(new Compound.ElementVal(Element.Phosphorus), 4)
                )),
                Map.ofEntries(
                        Map.entry("dust", Map.ofEntries(Map.entry(
                                        new BlockOrItemVariant.ItemVal(() -> Items.GLOWSTONE_DUST),
                                        new ResourceLocation("minecraft", "glowstone_dust")
                                ))
                        ),
                        Map.entry("block", Map.ofEntries(Map.entry(
                                        new BlockOrItemVariant.BlockVal(() -> Blocks.GLOWSTONE),
                                        new ResourceLocation("minecraft", "glowstone")
                                ))
                        )
                ),
                new MaterialProperties().set_color(0xFFE380).set_hasIngot(false).set_hasSheet(true).set_tier(VoltageTier.ULV)
        );
        BRONZE = new Material("bronze", "Bronze",
                new Compound(MapFix.ordered_mapOfEntries(
                        Map.entry(new Compound.ElementVal(Element.Tin), 1),
                        Map.entry(new Compound.ElementVal(Element.Copper), 3)
                )),
                new MaterialProperties().set_color(0xF4AA2E).set_hasAll(true).set_sprite(MaterialProperties.MaterialSprite.Shiny).set_tier(VoltageTier.ULV)
        );
        BRASS = new Material("brass", "Brass",
                new Compound(MapFix.ordered_mapOfEntries(
                        Map.entry(new Compound.ElementVal(Element.Zinc), 1),
                        Map.entry(new Compound.ElementVal(Element.Copper), 3)
                )),
                Map.ofEntries(
                        Map.entry("ingot", Map.ofEntries(Map.entry(
                                        new BlockOrItemVariant.ItemVal(AllItems.BRASS_INGOT),
                                        new ResourceLocation("create", "brass_ingot")
                                ))
                        ),
                        Map.entry("plate", Map.ofEntries(Map.entry(
                                        new BlockOrItemVariant.ItemVal(AllItems.BRASS_SHEET),
                                        new ResourceLocation("create", "brass_sheet")
                                ))
                        ),
                        Map.entry("block", Map.ofEntries(Map.entry(
                                        new BlockOrItemVariant.BlockVal(AllBlocks.BRASS_BLOCK),
                                        new ResourceLocation("create", "brass_block")
                                ))
                        )
                ),
                new MaterialProperties().set_color(0xFFEB94).set_hasAll(true).set_sprite(MaterialProperties.MaterialSprite.Shiny).set_tier(VoltageTier.ULV)
        );

        TUNGSTEN_CARBIDE = new Material("tungsten_carbide", "Tungsten Carbide",
                new Compound(MapFix.ordered_mapOfEntries(
                        Map.entry(new Compound.ElementVal(Element.Tungsten), 1),
                        Map.entry(new Compound.ElementVal(Element.Carbon), 4)
                )),
                new MaterialProperties().set_color(0x1A1F2B).set_hasAll(true).set_tier(VoltageTier.IV)
        );
    }
}
