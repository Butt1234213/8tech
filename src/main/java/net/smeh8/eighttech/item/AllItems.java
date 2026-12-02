package net.smeh8.eighttech.item;

import com.tterrag.registrate.util.entry.RegistryEntry;

import net.smeh8.eighttech.EightTech;
import net.smeh8.eighttech.item.material.MaterialIngot;
import net.smeh8.eighttech.item.material.tool.MaterialCrowbar;

public class AllItems {
    static {
        EightTech.REGISTRATE.get().setCreativeTab(CreativeModeTabs.ITEM_TAB);
    }

    public static final RegistryEntry<MaterialIngot> TEST_ITEM = EightTech.REGISTRATE.get()
            .item("test_item", MaterialIngot::new)
            .lang("Test Item")
            .register();
    public static final RegistryEntry<MaterialIngot> POOP_FART = EightTech.REGISTRATE.get()
            .item("poop_fart", MaterialIngot::new)
            .lang("Poop Fart")
            .register();


    public static final RegistryEntry<MaterialCrowbar> CROWBAR = EightTech.REGISTRATE.get()
            .item("crowbar", MaterialCrowbar::new)
            .lang("Crowbar")
            .register();

    public static final RegistryEntry<HullModule> ULV_SCREEN = EightTech.REGISTRATE.get()
            .item("ulv_screen", HullModule::new)
            .lang("ULV Screen")
            .model((context, provider) -> provider.generated(context, provider.modLoc("item/ulv/ulv_screen")))
            .register();
}
