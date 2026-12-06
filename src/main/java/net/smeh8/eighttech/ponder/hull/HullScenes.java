package net.smeh8.eighttech.ponder.hull;

import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.api.scene.Selection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

import net.smeh8.eighttech.ponder.EightTechSceneBuilder;

public class HullScenes {
    public static void baseHullScene(SceneBuilder builder, SceneBuildingUtil util) {
        EightTechSceneBuilder scene = new EightTechSceneBuilder(builder);
        scene.title("base_hull", "How to make and use a Machine Hull");
        scene.configureBasePlate(0, 0, 5);

        scene.showBasePlate();
        scene.idle(10);

//        scene.world().showSection(util.select().layersFrom(1), Direction.DOWN);
//
//        BlockPos hullPos = util.grid().at(0, 1, 2);
//        Selection hull = util.select().position(hullPos);
//
//        scene.world().showSection(hull, Direction.UP);
//
//        scene.idle(5);
//        scene.world().showSection(util.select().position(5, 1, 2), Direction.DOWN);
//        scene.idle(10);

        scene.markAsFinished();
    }
}
