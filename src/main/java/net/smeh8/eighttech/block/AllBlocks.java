package net.smeh8.eighttech.block;

import com.tterrag.registrate.util.entry.RegistryEntry;

import net.smeh8.eighttech.EightTech;
import net.smeh8.eighttech.block.material.MaterialBlock;
import net.smeh8.eighttech.element.Compound;
import net.smeh8.eighttech.element.Element;
import net.smeh8.eighttech.item.CreativeModeTabs;
import net.smeh8.eighttech.utils.MapFix;

import java.util.Map;

public class AllBlocks {
    static {
        EightTech.REGISTRATE.get().setCreativeTab(CreativeModeTabs.BLOCK_TAB);
    }

    public static final RegistryEntry<MaterialBlock> TEST_BLOCK = EightTech.REGISTRATE.get()
            .block("test_block", MaterialBlock::new)
            .properties(prop -> MaterialBlock.PROPERTIES)
            .simpleItem()
            .register();
}
