package net.smeh8.eighttech.material;

import com.simibubi.create.api.data.recipe.MechanicalCraftingRecipeBuilder;
import com.simibubi.create.content.kinetics.crusher.CrushingRecipe;
import com.simibubi.create.content.kinetics.millstone.MillingRecipe;
import com.simibubi.create.content.kinetics.mixer.CompactingRecipe;
import com.simibubi.create.content.kinetics.press.PressingRecipe;
import com.simibubi.create.content.kinetics.saw.CuttingRecipe;
import com.simibubi.create.content.processing.recipe.ProcessingRecipeBuilder;
import com.tterrag.registrate.providers.ProviderType;
import com.tterrag.registrate.providers.RegistrateRecipeProvider;
import com.tterrag.registrate.util.entry.BlockEntityEntry;
import com.tterrag.registrate.util.entry.BlockEntry;
import com.tterrag.registrate.util.entry.ItemEntry;
import com.tterrag.registrate.util.entry.MenuEntry;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.data.recipes.SimpleCookingRecipeBuilder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.client.model.generators.ModelFile;
import net.minecraftforge.client.model.generators.MultiPartBlockStateBuilder;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.smeh8.eighttech.block.material.hull.EncasedHull;
import net.smeh8.eighttech.block.material.hull.MaterialHull;
import net.smeh8.eighttech.item.material.tool.MaterialCrowbar;
import net.smeh8.eighttech.screen.material.hull.ScreenMenu;
import net.smeh8.eighttech.screen.material.hull.ScreenScreen;
import org.jetbrains.annotations.Nullable;

import net.smeh8.eighttech.EightTech;
import net.smeh8.eighttech.element.Compound;
import net.smeh8.eighttech.item.CreativeModeTabs;
import net.smeh8.eighttech.block.material.*;
import net.smeh8.eighttech.item.material.*;
import net.smeh8.eighttech.tags.EightTechTags;
import net.smeh8.eighttech.tags.ForgeTags;
import net.smeh8.eighttech.tier.VoltageTier;
import net.smeh8.eighttech.utils.BlockOrItemVariant;
import net.smeh8.eighttech.screen.material.hull.MaterialHullMenu;
import net.smeh8.eighttech.screen.material.hull.MaterialHullScreen;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class Material {
    public static Map<String, Material> MATERIALS = new HashMap<>();

    private final String name;
    private final String name_lang;
    private final MaterialProperties properties;

    public final Compound formula;

    public @Nullable Map<String, RegistryObject<? extends Block>> existingBlockRegistries;
    public @Nullable Map<String, RegistryObject<? extends Item>> existingItemRegistries;

    // I'll add different properties to the items when needed
    public Map<String, BlockEntry<?>> blockRegistries;
    public Map<String, ItemEntry<?>> itemRegistries;

    // I tried to make a Map<BlockEntityEntry<?>> but it didn't work
    public BlockEntityEntry<MaterialHull.Entity> hullBlockEntity;
    public @Nullable MenuEntry<MaterialHullMenu> hullMenuRegistry;
    public @Nullable Map<VoltageTier, MenuEntry<ScreenMenu>> screenMenuRegistry;

    public static ResourceKey<CreativeModeTab> ITEM_TAB_KEY = CreativeModeTabs.ITEM_TAB.getKey();
    public static ResourceKey<CreativeModeTab> BLOCK_TAB_KEY = CreativeModeTabs.BLOCK_TAB.getKey();

    public static Map<Item, Compound> ITEM_FORMULAS = new HashMap<>();

    /**
     * Public constructor for a Material
     *
     * @param name
     *      The name to be referenced in the registry
     * @param name_lang
     *      The name to be referenced in the lang files
     * @param formula
     *      The formula of the material, this is required because the item/block constructors require it
     * @param pProperties
     *      The properties of the material, look at the {@link MaterialProperties} constructor
     */
    public Material(String name, String name_lang, Compound formula, MaterialProperties pProperties) {
        EightTech.LOGGER.info("8tech: Registering material {}", name_lang);

        this.name = name;
        this.name_lang = name_lang;
        this.properties = pProperties;

        this.formula = formula;

        this.blockRegistries = new HashMap<>();
        this.itemRegistries = new HashMap<>();

        this.existingBlockRegistries = null;
        this.existingItemRegistries = null;

        this.build();
        this.buildRecipes();

        MATERIALS.put(this.name, this);
    }
    /**
     * Constructor for a material with existing items
     *
     * @param name
     *      The name to be referenced in the registry
     * @param name_lang
     *      The name to be referenced in the lang files
     * @param formula
     *      The formula of the material, this is required because the item/block constructors require it
     * @param existing_items
     *      For materials like Iron, this is here so that the Material.build() method doesn't make a duplicate of an Iron Ingot or an Iron Block
     *      <p>
     *      Format: Map.entry(type, Map.entry(block/item, ResourceLocation))
     * @param pProperties
     *      The properties of the material, look at the {@link MaterialProperties} constructor
     */
    public Material(String name, String name_lang, Compound formula, Map<String, Map<BlockOrItemVariant.BlockOrItem, ResourceLocation>> existing_items, MaterialProperties pProperties) {
        EightTech.LOGGER.info("8tech: Registering material {} with existing item/block entries", name_lang);

        this.name = name;
        this.name_lang = name_lang;
        this.properties = pProperties;

        this.formula = formula;

        this.existingBlockRegistries = new HashMap<>();
        this.existingItemRegistries = new HashMap<>();

        // Uses a workaround for Java not having C++'s std::variant,
        // which funny enough is easier to work with than std::variant :)
        for (Map.Entry<String, Map<BlockOrItemVariant.BlockOrItem, ResourceLocation>> entry : existing_items.entrySet()) {
            for (Map.Entry<BlockOrItemVariant.BlockOrItem, ResourceLocation> itemIsh : entry.getValue().entrySet()) {
                if (itemIsh.getKey() instanceof BlockOrItemVariant.ItemVal) {
                    this.existingItemRegistries.put(entry.getKey(), RegistryObject.create(itemIsh.getValue(), ForgeRegistries.ITEMS));
                } else if (itemIsh.getKey() instanceof BlockOrItemVariant.BlockVal) {
                    this.existingBlockRegistries.put(entry.getKey(), RegistryObject.create(itemIsh.getValue(), ForgeRegistries.BLOCKS));
                }
            }
        }

        this.blockRegistries = new HashMap<>();
        this.itemRegistries = new HashMap<>();

        this.build();
        this.buildRecipes();

        MATERIALS.put(this.name, this);
    }

    public void build() {
        if (this.properties.hasNoItemTargets()) return;

        if (this.properties.hasBlock && (this.existingBlockRegistries == null || !this.existingBlockRegistries.containsKey("block"))) {
            this.blockRegistries.put("block", EightTech.REGISTRATE.get()
                .block(this.name + "_block", MaterialBlock::new)
                .properties(properties1 -> MaterialCasing.PROPERTIES)
                .blockstate((context, provider) -> provider.simpleBlock(
                        context.getEntry(),
                        provider.models().getExistingFile(provider.modLoc("block/material/block"))
                ))
                .defaultLoot()
                .item()
                        .tag(
                                TagKey.create(
                                        Registries.ITEM,
                                        new ResourceLocation("forge", "storage_blocks/" + this.name)
                                )
                        )
                        .transform(builder -> BLOCK_TAB_KEY != null ? builder.tab(BLOCK_TAB_KEY) : builder)
                        .color(() -> () -> (stack, tintIndex) -> this.properties.color)
                        .onRegister(item -> ITEM_FORMULAS.put(item, this.formula))
                        .build()
                .color(() -> () -> (state, getter, pos, index) -> this.properties.color)
                .lang(this.name_lang + " Block")
                .tag(
                        BlockTags.MINEABLE_WITH_PICKAXE,
                        BlockTags.NEEDS_STONE_TOOL,
                        ForgeTags.STORAGE_BLOCKS,
                        TagKey.create(
                                Registries.BLOCK,
                                new ResourceLocation("forge", "storage_blocks/" + this.name)
                        ),
                        EightTechTags.block_tier_material(this.properties.tier)
                )
                .register()
            );
        }
        if (this.properties.hasCasing && (this.existingBlockRegistries == null || !this.existingBlockRegistries.containsKey("casing"))) {
            this.blockRegistries.put("casing", EightTech.REGISTRATE.get()
                .block(this.name + "_casing", provider -> new MaterialCasing(provider, this))
                .properties(properties1 -> MaterialCasing.PROPERTIES)
                .blockstate((context, provider) -> provider.simpleBlock(
                        context.getEntry(),
                        provider.models().getExistingFile(provider.modLoc("block/material/casing"))
                ))
                .defaultLoot()
                .item()
                        .tag(
                                TagKey.create(
                                        Registries.ITEM,
                                        new ResourceLocation("eighttech", "casing/" + this.name)
                                )
                        )
                        .transform(builder -> BLOCK_TAB_KEY != null ? builder.tab(BLOCK_TAB_KEY) : builder)
                        .color(() -> () -> (stack, tintIndex) -> this.properties.color)
                        .onRegister(item -> ITEM_FORMULAS.put(item, this.formula))
                        .build()
                .color(() -> () -> (state, getter, pos, index) -> this.properties.color)
                .lang(this.name_lang + " Casing")
                .tag(
                        BlockTags.MINEABLE_WITH_PICKAXE,
                        BlockTags.NEEDS_STONE_TOOL,
                        EightTechTags.block_tier_material(this.properties.tier),
                        EightTechTags.CASING,
                        TagKey.create(
                                Registries.BLOCK,
                                new ResourceLocation("eighttech", "casing/" + this.name)
                        )
                )
                .register()
            );
        }
        if (this.properties.hasHull && (this.existingBlockRegistries == null || !this.existingBlockRegistries.containsKey("hull"))) {
            BlockEntry<MaterialHull> hull = EightTech.REGISTRATE.get()
                    .block(this.name + "_hull", provider -> new MaterialHull(provider, this))
                    .properties(properties1 -> MaterialHull.PROPERTIES)
                    .blockstate((context, provider) -> {
                        ModelFile frameModel = provider.models().getExistingFile(provider.modLoc("block/material/hull/hull"));
                        ModelFile sheetModel = provider.models().getExistingFile(provider.modLoc("block/material/hull/hull_sheet"));
                        ModelFile glassPaneModel = provider.models().getExistingFile(provider.modLoc("block/material/hull/hull_glass_pane"));
                        ModelFile screenModel = provider.models().getExistingFile(provider.modLoc("block/material/hull/hull_screen"));

                        ModelFile createPipeCoreModel = provider.models().getExistingFile(provider.modLoc("block/pipe/pipe_core"));

                        MultiPartBlockStateBuilder builder = provider.getMultipartBuilder(context.getEntry())
                                .part()
                                .modelFile(frameModel)
                                .addModel()
                                .end();

                        for (Direction d : Direction.values()) {
                            int rotX = switch (d) {
                                case UP -> 270;
                                case DOWN -> 90;
                                default -> 0;
                            };
                            int rotY = switch (d) {
                                case EAST -> 90;
                                case SOUTH -> 180;
                                case WEST -> 270;
                                default -> 0;
                            };

                            builder.part()
                                    .modelFile(sheetModel)
                                    .rotationX(rotX)
                                    .rotationY(rotY)
                                    .addModel()
                                    .condition(MaterialHull.HullProperties.FACE_PROPERTIES.get(d), MaterialHull.HullProperties.FaceState.CLOSED)
                                    .end();

                            builder.part()
                                    .modelFile(glassPaneModel)
                                    .rotationX(rotX)
                                    .rotationY(rotY)
                                    .addModel()
                                    .condition(MaterialHull.HullProperties.FACE_PROPERTIES.get(d), MaterialHull.HullProperties.FaceState.PANE)
                                    .end();

                            builder.part()
                                    .modelFile(screenModel)
                                    .rotationX(rotX)
                                    .rotationY(rotY)
                                    .addModel()
                                    .condition(MaterialHull.HullProperties.FACE_PROPERTIES.get(d), MaterialHull.HullProperties.FaceState.SCREEN)
                                    .end();
                        }

                        builder.part()
                                .modelFile(createPipeCoreModel)
                                .addModel()
                                .condition(EncasedHull.ENCASED, MaterialHull.HullProperties.EncasedState.ULV_FLUID_PIPE)
                                .end();
                    })
                    .defaultLoot()
                    .item()
                            .tag(
                                    TagKey.create(
                                            Registries.ITEM,
                                            new ResourceLocation("eighttech", "hull/" + this.name)
                                    )
                            )
                            .model((context, provider) -> provider.withExistingParent(context.getName(), provider.modLoc("block/material/hull/hull")))
                            .transform(builder -> BLOCK_TAB_KEY != null ? builder.tab(BLOCK_TAB_KEY) : builder)
                            .color(() -> () -> (stack, tintIndex) -> this.properties.color)
                            .onRegister(item -> ITEM_FORMULAS.put(item, this.formula))
                            .build()
                    .color(() -> () -> (state, getter, pos, index) -> this.properties.color)
                    .lang(this.name_lang + " Hull")
                    .tag(
                            BlockTags.MINEABLE_WITH_PICKAXE,
                            BlockTags.NEEDS_STONE_TOOL,
                            EightTechTags.block_tier_material(this.properties.tier),
                            EightTechTags.HULL,
                            TagKey.create(
                                    Registries.BLOCK,
                                    new ResourceLocation("eighttech", "hull/" + this.name)
                            )
                    )
                    .register();

            this.blockRegistries.put("hull", hull);
            this.hullBlockEntity = EightTech.REGISTRATE.get()
                    .<MaterialHull.Entity>blockEntity(this.name + "_hull", (type, pos, state) -> new MaterialHull.Entity(type, pos, state, this))
                    .validBlock(hull)
                    .register();
            this.hullMenuRegistry = EightTech.REGISTRATE.get()
                    .menu(
                            this.name + "_hull",
                            (type, windowId, inv, buf) -> new MaterialHullMenu(type, windowId, inv, buf, this),
                            () -> MaterialHullScreen::new
                    )
                    .register();

            this.screenMenuRegistry = new HashMap<>();
            this.screenMenuRegistry.put(VoltageTier.ULV, EightTech.REGISTRATE.get()
                    .menu(
                            this.name + "_hull_" + VoltageTier.ULV.name().toLowerCase(Locale.ROOT) + "_screen",
                            (type, windowID, inv, buf) -> new ScreenMenu(type, windowID, inv, buf, this),
                            () -> (ScreenMenu pMenu, Inventory inv, Component title) -> new ScreenScreen((ScreenMenu) pMenu, inv, title, VoltageTier.ULV)
                    )
                    .register()
            );
        }

        if (this.properties.hasIngot && (this.existingItemRegistries == null || !this.existingItemRegistries.containsKey("ingot"))) {
            this.itemRegistries.put("ingot", EightTech.REGISTRATE.get()
                .item(this.name + "_ingot", MaterialIngot::new)
                .model((context, provider) -> provider.generated(context, provider.modLoc("item/material/" + this.properties.sprite.toString().toLowerCase(Locale.ROOT) + "/ingot")))
                .color(() -> () -> (stack, tintIndex) -> this.properties.color)
                .lang(this.name_lang + " Ingot")
                .transform(builder -> ITEM_TAB_KEY != null ? builder.tab(ITEM_TAB_KEY) : builder)
                .tag(
                        EightTechTags.item_tier_material(this.properties.tier),
                        ForgeTags.INGOTS,
                        TagKey.create(
                                Registries.ITEM,
                                new ResourceLocation("forge", "ingots/" + this.name)
                        )
                )
                .onRegister(item -> ITEM_FORMULAS.put(item, this.formula))
                .register()
            );
        }
        if (this.properties.hasPlate && (this.existingItemRegistries == null || !this.existingItemRegistries.containsKey("plate"))) {
            this.itemRegistries.put("plate", EightTech.REGISTRATE.get()
                .item(this.name + "_plate", MaterialPlate::new)
                .model((context, provider) -> provider.generated(context, provider.modLoc("item/material/plate")))
                .color(() -> () -> (stack, tintIndex) -> this.properties.color)
                .lang(this.name_lang + " Plate")
                .transform(builder -> ITEM_TAB_KEY != null ? builder.tab(ITEM_TAB_KEY) : builder)
                .tag(
                        EightTechTags.item_tier_material(this.properties.tier),
                        ForgeTags.PLATES,
                        TagKey.create(
                                Registries.ITEM,
                                new ResourceLocation("forge", "plates/" + this.name)
                        )
                )
                .onRegister(item -> ITEM_FORMULAS.put(item, this.formula))
                .register()
            );
        }
        if (this.properties.hasDensePlate && (this.existingItemRegistries == null || !this.existingItemRegistries.containsKey("dense_plate"))) {
            this.itemRegistries.put("dense_plate", EightTech.REGISTRATE.get()
                .item(this.name + "_dense_plate", MaterialDensePlate::new)
                .model((context, provider) -> provider.generated(context, provider.modLoc("item/material/dense_plate")))
                .color(() -> () -> (stack, tintIndex) -> this.properties.color)
                .lang(this.name_lang + " Dense Plate")
                .transform(builder -> ITEM_TAB_KEY != null ? builder.tab(ITEM_TAB_KEY) : builder)
                .tag(
                        EightTechTags.item_tier_material(this.properties.tier),
                        ForgeTags.DENSE_PLATES,
                        TagKey.create(
                                Registries.ITEM,
                                new ResourceLocation("forge", "dense_plates/" + this.name)
                        )
                )
                .onRegister(item -> ITEM_FORMULAS.put(item, this.formula))
                .register()
            );
        }
        if (this.properties.hasSheet && (this.existingItemRegistries == null || !this.existingItemRegistries.containsKey("sheet"))) {
            this.itemRegistries.put("sheet", EightTech.REGISTRATE.get()
                .item(this.name + "_sheet", MaterialSheet::new)
                .model((context, provider) -> provider.generated(context, provider.modLoc("item/material/sheet")))
                .color(() -> () -> (stack, tintIndex) -> this.properties.color)
                .lang(this.name_lang + " Sheet")
                .transform(builder -> ITEM_TAB_KEY != null ? builder.tab(ITEM_TAB_KEY) : builder)
                .tag(
                        EightTechTags.item_tier_material(this.properties.tier),
                        ForgeTags.SHEETS,
                        TagKey.create(
                                Registries.ITEM,
                                new ResourceLocation("forge", "sheets/" + this.name)
                        )
                )
                .onRegister(item -> ITEM_FORMULAS.put(item, this.formula))
                .register()
            );
        }
        if (this.properties.hasRod && (this.existingItemRegistries == null || !this.existingItemRegistries.containsKey("rod"))) {
            this.itemRegistries.put("rod", EightTech.REGISTRATE.get()
                    .item(this.name + "_rod", MaterialRod::new)
                    .model((context, provider) -> provider.generated(context, provider.modLoc("item/material/rod")))
                    .color(() -> () -> (stack, tintIndex) -> this.properties.color)
                    .lang(this.name_lang + " Rod")
                    .transform(builder -> ITEM_TAB_KEY != null ? builder.tab(ITEM_TAB_KEY) : builder)
                    .tag(
                            EightTechTags.item_tier_material(this.properties.tier),
                            ForgeTags.RODS,
                            TagKey.create(
                                    Registries.ITEM,
                                    new ResourceLocation("forge", "rods/" + this.name)
                            )
                    )
                    .onRegister(item -> ITEM_FORMULAS.put(item, this.formula))
                    .register()
            );
        }
        if (this.properties.hasGear && (this.existingItemRegistries == null || !this.existingItemRegistries.containsKey("gear"))) {
            this.itemRegistries.put("gear", EightTech.REGISTRATE.get()
                .item(this.name + "_gear", MaterialGear::new)
                .model((context, provider) -> provider.generated(context, provider.modLoc("item/material/gear")))
                .color(() -> () -> (stack, tintIndex) -> this.properties.color)
                .lang(this.name_lang + " Gear")
                .transform(builder -> ITEM_TAB_KEY != null ? builder.tab(ITEM_TAB_KEY) : builder)
                .tag(
                        EightTechTags.item_tier_material(this.properties.tier),
                        ForgeTags.GEARS,
                        TagKey.create(
                                Registries.ITEM,
                                new ResourceLocation("forge", "gears/" + this.name)
                        )
                )
                .onRegister(item -> ITEM_FORMULAS.put(item, this.formula))
                .register()
            );
        }
        if (this.properties.hasSmallGear && (this.existingItemRegistries == null || !this.existingItemRegistries.containsKey("small_gear"))) {
            this.itemRegistries.put("small_gear", EightTech.REGISTRATE.get()
                .item(this.name + "_small_gear",  MaterialSmallGear::new)
                .model((context, provider) -> provider.generated(context, provider.modLoc("item/material/small_gear")))
                .color(() -> () -> (stack, tintIndex) -> this.properties.color)
                .lang(this.name_lang + " Small Gear")
                .transform(builder -> ITEM_TAB_KEY != null ? builder.tab(ITEM_TAB_KEY) : builder)
                .tag(
                        EightTechTags.item_tier_material(this.properties.tier),
                        ForgeTags.SMALL_GEARS,
                        TagKey.create(
                                Registries.ITEM,
                                new ResourceLocation("forge", "small_gears/" + this.name)
                        )
                )
                .onRegister(item -> ITEM_FORMULAS.put(item, this.formula))
                .register()
            );
        }
        if (this.properties.hasDust && (this.existingItemRegistries == null || !this.existingItemRegistries.containsKey("dust"))) {
            this.itemRegistries.put("dust", EightTech.REGISTRATE.get()
                .item(this.name + "_dust",  MaterialDust::new)
                .model((context, provider) -> provider.generated(context, provider.modLoc("item/material/dust")))
                .color(() -> () -> (stack, tintIndex) -> this.properties.color)
                .lang(this.name_lang + " Dust")
                .transform(builder -> ITEM_TAB_KEY != null ? builder.tab(ITEM_TAB_KEY) : builder)
                .tag(
                        EightTechTags.item_tier_material(this.properties.tier),
                        ForgeTags.DUSTS,
                        TagKey.create(
                                Registries.ITEM,
                                new ResourceLocation("forge", "dusts/" + this.name)
                        )
                )
                .onRegister(item -> ITEM_FORMULAS.put(item, this.formula))
                .register()
            );
        }
        
        if (this.properties.hasCrowbar && (this.existingItemRegistries == null || !this.existingItemRegistries.containsKey("crowbar"))) {
            this.itemRegistries.put("crowbar", EightTech.REGISTRATE.get()
                    .item(this.name + "_crowbar",  MaterialCrowbar::new)
                    .model((context, provider) -> provider.generated(context, provider.modLoc("item/material/crowbar")))
                    .color(() -> () -> (stack, tintIndex) -> this.properties.color)
                    .lang(this.name_lang + " Crowbar")
                    .transform(builder -> ITEM_TAB_KEY != null ? builder.tab(ITEM_TAB_KEY) : builder)
                    .tag(
                            EightTechTags.item_tier_material(this.properties.tier),
                            EightTechTags.CROWBAR,
                            TagKey.create(
                                    Registries.ITEM,
                                    new ResourceLocation("eighttech", "crowbar/" + this.name)
                            )
                    )
                    .onRegister(item -> ITEM_FORMULAS.put(item, this.formula))
                    .register()
            );
        }
    }

    public void buildRecipes() {
        EightTech.REGISTRATE.get().addDataGenerator(ProviderType.RECIPE, provider -> {
            if (this.properties.hasBlock && this.properties.hasIngot && (this.existingItemRegistries == null || !this.existingItemRegistries.containsKey("ingot")) && (this.existingBlockRegistries == null || !this.existingBlockRegistries.containsKey("block"))) {
                ShapedRecipeBuilder.shaped(RecipeCategory.MISC, this.blockRegistries.get("block").getSibling(ForgeRegistries.ITEMS).get())
                        .pattern("###")
                        .pattern("###")
                        .pattern("###")
                        .define('#', this.itemRegistries.get("ingot").get())
                        .unlockedBy("has_ingot", RegistrateRecipeProvider.has(this.itemRegistries.get("ingot").get()))
                        .save(provider, new ResourceLocation(EightTech.MOD_ID, this.name + "_block_from_ingot"));

                ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, this.itemRegistries.get("ingot").get(), 9)
                        .requires(this.blockRegistries.get("block").getSibling(ForgeRegistries.ITEMS).get())
                        .unlockedBy("has_block", RegistrateRecipeProvider.has(this.blockRegistries.get("block").getSibling(ForgeRegistries.ITEMS).get()))
                        .save(provider, new ResourceLocation(EightTech.MOD_ID, this.name + "_ingot_from_block"));
            }

            if (this.properties.tier == VoltageTier.ULV) {
                if (this.properties.hasDust && this.properties.hasIngot && ((this.existingItemRegistries == null) || !(this.existingItemRegistries.containsKey("dust") && this.existingItemRegistries.containsKey("ingot")))) {
                    Item dust = ((this.existingItemRegistries != null) && this.existingItemRegistries.containsKey("dust")) ? this.existingItemRegistries.get("dust").get() : this.itemRegistries.get("dust").get();
                    new ProcessingRecipeBuilder<>(MillingRecipe::new, new ResourceLocation(EightTech.MOD_ID, "ulv_" + this.name + "_dust_from_ingot"))
                            .require(TagKey.create(Registries.ITEM, new ResourceLocation("forge", "ingots/" + this.name)))
                            .output(dust)
                            .build(provider);
                    new ProcessingRecipeBuilder<>(CrushingRecipe::new, new ResourceLocation(EightTech.MOD_ID, "ulv_" + this.name + "_dust_from_ingot"))
                            .require(TagKey.create(Registries.ITEM, new ResourceLocation("forge", "ingots/" + this.name)))
                            .output(dust)
                            .build(provider);
                }
                if (this.properties.hasDust && this.properties.hasPlate && ((this.existingItemRegistries == null) || !(this.existingItemRegistries.containsKey("dust") && this.existingItemRegistries.containsKey("plate")))) {
                    Item dust = ((this.existingItemRegistries != null) && this.existingItemRegistries.containsKey("dust")) ? this.existingItemRegistries.get("dust").get() : this.itemRegistries.get("dust").get();
                    new ProcessingRecipeBuilder<>(MillingRecipe::new, new ResourceLocation(EightTech.MOD_ID, "ulv_" + this.name + "_dust_from_plate"))
                            .require(TagKey.create(Registries.ITEM, new ResourceLocation("forge", "ingots/" + this.name)))
                            .output(dust)
                            .build(provider);
                    new ProcessingRecipeBuilder<>(CrushingRecipe::new, new ResourceLocation(EightTech.MOD_ID, "ulv_" + this.name + "_dust_from_plate"))
                            .require(TagKey.create(Registries.ITEM, new ResourceLocation("forge", "plates/" + this.name)))
                            .output(dust)
                            .build(provider);
                }
                if (this.properties.hasDust && this.properties.hasBlock && ((this.existingItemRegistries == null || this.existingBlockRegistries == null) || !(this.existingItemRegistries.containsKey("dust") && this.existingBlockRegistries.containsKey("block")))) {
                    Item dust = ((this.existingItemRegistries != null) && this.existingItemRegistries.containsKey("dust")) ? this.existingItemRegistries.get("dust").get() : this.itemRegistries.get("dust").get();
                    new ProcessingRecipeBuilder<>(MillingRecipe::new, new ResourceLocation(EightTech.MOD_ID, "ulv_" + this.name + "_dust_from_block"))
                            .require(TagKey.create(Registries.ITEM, new ResourceLocation("forge", "storage_blocks/" + this.name)))
                            .output(dust, 9)
                            .build(provider);
                    new ProcessingRecipeBuilder<>(CrushingRecipe::new, new ResourceLocation(EightTech.MOD_ID, "ulv_" + this.name + "_dust_from_block"))
                            .require(TagKey.create(Registries.ITEM, new ResourceLocation("forge", "storage_blocks/" + this.name)))
                            .output(dust, 9)
                            .build(provider);
                }
                if (this.properties.hasDust && this.properties.hasGear && ((this.existingItemRegistries == null) || !(this.existingItemRegistries.containsKey("dust") && this.existingItemRegistries.containsKey("gear")))) {
                    Item dust = ((this.existingItemRegistries != null) && this.existingItemRegistries.containsKey("dust")) ? this.existingItemRegistries.get("dust").get() : this.itemRegistries.get("dust").get();
                    new ProcessingRecipeBuilder<>(MillingRecipe::new, new ResourceLocation(EightTech.MOD_ID, "ulv_" + this.name + "_dust_from_gear"))
                            .require(TagKey.create(Registries.ITEM, new ResourceLocation("forge", "gears/" + this.name)))
                            .output(dust, 4)
                            .build(provider);
                    new ProcessingRecipeBuilder<>(CrushingRecipe::new, new ResourceLocation(EightTech.MOD_ID, "ulv_" + this.name + "_dust_from_gear"))
                            .require(TagKey.create(Registries.ITEM, new ResourceLocation("forge", "gears/" + this.name)))
                            .output(dust, 4)
                            .build(provider);
                }
                if (this.properties.hasDust && this.properties.hasDensePlate && ((this.existingItemRegistries == null) || !(this.existingItemRegistries.containsKey("dust") && this.existingItemRegistries.containsKey("dense_plate")))) {
                    Item dust = ((this.existingItemRegistries != null) && this.existingItemRegistries.containsKey("dust")) ? this.existingItemRegistries.get("dust").get() : this.itemRegistries.get("dust").get();
                    new ProcessingRecipeBuilder<>(MillingRecipe::new, new ResourceLocation(EightTech.MOD_ID, "ulv_" + this.name + "_dust_from_dense_plate"))
                            .require(TagKey.create(Registries.ITEM, new ResourceLocation("forge", "dense_plates/" + this.name)))
                            .output(dust, 4)
                            .build(provider);
                    new ProcessingRecipeBuilder<>(CrushingRecipe::new, new ResourceLocation(EightTech.MOD_ID, "ulv_" + this.name + "_dust_from_dense_plate"))
                            .require(TagKey.create(Registries.ITEM, new ResourceLocation("forge", "dense_plates/" + this.name)))
                            .output(dust, 4)
                            .build(provider);
                }
                if (this.properties.hasDust && this.properties.hasSmallGear && ((this.existingItemRegistries == null) || !(this.existingItemRegistries.containsKey("dust") && this.existingItemRegistries.containsKey("small_gear")))) {
                    Item dust = ((this.existingItemRegistries != null) && this.existingItemRegistries.containsKey("dust")) ? this.existingItemRegistries.get("dust").get() : this.itemRegistries.get("dust").get();
                    new ProcessingRecipeBuilder<>(MillingRecipe::new, new ResourceLocation(EightTech.MOD_ID, "ulv_" + this.name + "_dust_from_small_gear"))
                            .require(TagKey.create(Registries.ITEM, new ResourceLocation("forge", "small_gears/" + this.name)))
                            .output(dust, 2)
                            .build(provider);
                    new ProcessingRecipeBuilder<>(CrushingRecipe::new, new ResourceLocation(EightTech.MOD_ID, "ulv_" + this.name + "_dust_from_small_gear"))
                            .require(TagKey.create(Registries.ITEM, new ResourceLocation("forge", "small_gears/" + this.name)))
                            .output(dust, 2)
                            .build(provider);
                }
                if (this.properties.hasDust && this.properties.hasIngot && ((this.existingItemRegistries == null) || !(this.existingItemRegistries.containsKey("dust") && this.existingItemRegistries.containsKey("ingot")))) {
                    Item dust = ((this.existingItemRegistries != null) && this.existingItemRegistries.containsKey("dust")) ? this.existingItemRegistries.get("dust").get() : this.itemRegistries.get("dust").get();
                    Item ingot = ((this.existingItemRegistries != null) && this.existingItemRegistries.containsKey("ingot")) ? this.existingItemRegistries.get("ingot").get() : this.itemRegistries.get("ingot").get();
                    SimpleCookingRecipeBuilder.smelting(
                            Ingredient.of(dust),
                            RecipeCategory.MISC,
                            ingot,
                            0,
                            200
                            )
                            .unlockedBy("hasDust", RegistrateRecipeProvider.has(this.itemRegistries.get("dust").get()))
                            .save(provider, new ResourceLocation(EightTech.MOD_ID, "smelting/ulv_" + this.name + "_ingot_from_dust"));
                }
                if (this.properties.hasPlate && this.properties.hasIngot && ((this.existingItemRegistries == null) || !(this.existingItemRegistries.containsKey("plate") && this.existingItemRegistries.containsKey("ingot")))) {
                    Item plate = ((this.existingItemRegistries != null) && this.existingItemRegistries.containsKey("plate")) ? this.existingItemRegistries.get("plate").get() : this.itemRegistries.get("plate").get();
                    new ProcessingRecipeBuilder<>(PressingRecipe::new, new ResourceLocation(EightTech.MOD_ID, "ulv_" + this.name + "_plate_from_ingot"))
                            .require(TagKey.create(Registries.ITEM, new ResourceLocation("forge", "ingots/" + this.name)))
                            .output(plate)
                            .build(provider);
                }
                if (this.properties.hasDensePlate && this.properties.hasBlock && ((this.existingItemRegistries == null || this.existingBlockRegistries == null) || !(this.existingItemRegistries.containsKey("dense_plate") && this.existingBlockRegistries.containsKey("block")))) {
                    Item dense_plate = ((this.existingItemRegistries != null) && this.existingItemRegistries.containsKey("dense_plate")) ? this.existingItemRegistries.get("dense_plate").get() : this.itemRegistries.get("dense_plate").get();
                    new ProcessingRecipeBuilder<>(CompactingRecipe::new, new ResourceLocation(EightTech.MOD_ID, "ulv_" + this.name + "_dense_plate_from_block"))
                            .require(TagKey.create(Registries.ITEM, new ResourceLocation("forge", "storage_blocks/" + this.name)))
                            .output(dense_plate)
                            .build(provider);
                }
                if (this.properties.hasSheet && this.properties.hasBlock && ((this.existingItemRegistries == null || this.existingBlockRegistries == null) || !(this.existingItemRegistries.containsKey("sheet") && this.existingBlockRegistries.containsKey("block")))) {
                    Item sheet = ((this.existingItemRegistries != null) && this.existingItemRegistries.containsKey("sheet")) ? this.existingItemRegistries.get("sheet").get() : this.itemRegistries.get("sheet").get();
                    new ProcessingRecipeBuilder<>(CuttingRecipe::new, new ResourceLocation(EightTech.MOD_ID, "ulv_" + this.name + "_sheet_from_block"))
                            .require(TagKey.create(Registries.ITEM, new ResourceLocation("forge", "storage_blocks/" + this.name)))
                            .output(sheet, 12)
                            .build(provider);
                }
                if (this.properties.hasCasing && this.properties.hasPlate && this.properties.hasSheet && ((this.existingItemRegistries == null || this.existingBlockRegistries == null) || !(this.existingItemRegistries.containsKey("sheet") && this.existingItemRegistries.containsKey("plate") && this.existingBlockRegistries.containsKey("casing")))) {
                    Item casing = ((this.existingBlockRegistries != null) && this.existingBlockRegistries.containsKey("casing")) ? this.existingBlockRegistries.get("casing").get().asItem() : this.blockRegistries.get("casing").getSibling(ForgeRegistries.ITEMS).get();
                    MechanicalCraftingRecipeBuilder.shapedRecipe(casing, 1)
                            .patternLine("#__#")
                            .patternLine("_  _")
                            .patternLine("_  _")
                            .patternLine("#__#")
                            .key('_', TagKey.create(Registries.ITEM, new ResourceLocation("forge", "sheets/" + this.name)))
                            .key('#', TagKey.create(Registries.ITEM, new ResourceLocation("forge", "plates/" + this.name)))
                            .build(provider, new ResourceLocation(EightTech.MOD_ID, "mechanical_crafting/ulv_" + this.name + "_casing"));
                }
            }
        });
    }
}
