package com.digitaldan68.createmodrollerploughfix.ponder;

import com.digitaldan68.createmodrollerploughfix.mixin.WheelMountBlockEntityAccessor;
import com.simibubi.create.content.contraptions.actors.roller.RollerBlockEntity;
import net.createmod.ponder.api.element.ElementLink;
import net.createmod.ponder.api.element.WorldSectionElement;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.api.scene.Selection;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import java.util.List;



public final class ModPonderScenes {

    private ModPonderScenes() {

    }

    public static void roller(
            SceneBuilder scene,
            SceneBuildingUtil util
    ) {

        BlockState cutTuff = BuiltInRegistries.BLOCK.get(
                ResourceLocation.fromNamespaceAndPath("create", "cut_tuff")
        ).defaultBlockState();
        scene.title(
                "roller_simulated",
                "Mechanical Rollers on Simulated Contraptions"
        );

        scene.configureBasePlate(0, 0, 9);
        scene.scaleSceneView(0.65F);
        scene.showBasePlate();

        /*
         * Important positions within the saved structure.
         */
        BlockPos roller1 = util.grid().at(4, 2, 3);
        BlockPos roller2 = util.grid().at(4, 2, 4);
        BlockPos roller3 = util.grid().at(4, 2, 5);

        BlockPos rightWheelMount = util.grid().at(6, 2,3);
        BlockPos leftWheelMount = util.grid().at(6, 2,5);

        Selection rollers = util.select().fromTo(roller1, roller3);

        Selection wheels = util.select().position(rightWheelMount)
                .add(util.select().position(leftWheelMount));

        /*
         * Blocks belonging to the moving contraption.
         *
         * Corner 1: (3, 1, 3)
         * Corner 2: (7, 3, 6)
         */
        Selection completeContraption =
                util.select().fromTo(3, 1, 3, 7, 3, 6);

        Selection contraptionBody =
                completeContraption.substract(rollers);

        /*
         * The three-wide path underneath the Rollers.
         *
         * Corner 1: (0, 0, 3)
         * Corner 2: (2, 0, 5)
         */
        Selection path =
                util.select().fromTo(0, 0, 3, 2, 0, 5);

        /*
         * Show the stationary terrain first.
         *
         * The contraption is excluded because it will be shown separately
         * as a movable section.
         */
        Selection stationaryBlocks =
                util.select().everywhere().substract(completeContraption);

        scene.world().showSection(
                stationaryBlocks,
                Direction.DOWN
        );

        scene.idle(5);

        /*
         * Turn the contraption into an independent Ponder section.
         * Independent sections can be moved and rotated.
         */
        ElementLink<WorldSectionElement> movingContraption =
                scene.world().showIndependentSection(
                        contraptionBody,
                        Direction.DOWN
                );

        ElementLink<WorldSectionElement> movingRollers =
                scene.world().showIndependentSection(
                        rollers,
                        Direction.DOWN
                );

        scene.idle(5);

        /*
         * Point out the three Rollers.
         */
        scene.overlay()
                .showOutlineWithText(
                        util.select().fromTo(roller1, roller3),
                        15
                )
                .text("These Mechanical Rollers are mounted on a simulated contraption")
                .pointAt(util.vector().centerOf(roller2))
                .placeNearTarget();

        scene.idle(25);

        scene.addKeyframe();



        /*
         * Move the entire contraption three blocks toward negative X.
         *
         * The animation lasts 60 ticks, or three seconds.
         */



        scene.world().modifyBlockEntity(
                roller1,
                RollerBlockEntity.class,
                roller -> roller.setAnimatedSpeed(-240)
        );

        scene.world().modifyBlockEntity(
                roller2,
                RollerBlockEntity.class,
                roller -> roller.setAnimatedSpeed(-240)
        );

        scene.world().modifyBlockEntity(
                roller3,
                RollerBlockEntity.class,
                roller -> roller.setAnimatedSpeed(-240)
        );

        WheelMountPonderAnimation.rotate(
                scene,
                List.of(leftWheelMount, rightWheelMount),
                0.12,
                25
        );


        scene.world().moveSection(
                movingContraption,
                util.vector().of(-3, 0, 0),
                25
        );

        scene.world().moveSection(
                movingRollers,
                util.vector().of(-3, 0 ,0),
                25
        );




        scene.idle(8);

        scene.world().setBlocks(
                util.select().fromTo(2, 0, 3, 2, 0, 5),
                cutTuff,
                true
        );

        scene.idle(8);

        scene.world().setBlocks(
                util.select().fromTo(1, 0, 3, 1, 0, 5),
                cutTuff,
                true
        );

        scene.idle(8);

        scene.world().setBlocks(
                util.select().fromTo(0, 0, 3, 0, 0, 5),
                cutTuff,
                true
        );

        /*
         * One final tick completes the 25-tick movement.
         */
        scene.idle(1);



        scene.world().modifyBlockEntity(
                roller1,
                RollerBlockEntity.class,
                roller -> roller.setAnimatedSpeed(0)
        );

        scene.world().modifyBlockEntity(
                roller2,
                RollerBlockEntity.class,
                roller -> roller.setAnimatedSpeed(0)
        );

        scene.world().modifyBlockEntity(
                roller3,
                RollerBlockEntity.class,
                roller -> roller.setAnimatedSpeed(0)
        );

        scene.idle(25);

        int endingPassTicks = 50;
        int captionTicks = 75;
        int captionLeadIn = 12;
        int captionClearance = 10;
        double wheelRadiansPerTick = 3.0 / endingPassTicks;

        scene.addKeyframe();

        scene.overlay()
                .showText(captionTicks)
                .text("Rollers pave only when moving in the direction they face.")
                .pointAt(util.vector().centerOf(roller2.west(3)))
                .placeNearTarget();

        scene.idle(captionLeadIn);

        WheelMountPonderAnimation.rotate(
                scene,
                List.of(leftWheelMount, rightWheelMount),
                -wheelRadiansPerTick,
                endingPassTicks
        );

        scene.world().moveSection(
                movingContraption,
                util.vector().of(3, 0, 0),
                endingPassTicks
        );

        scene.world().moveSection(
                movingRollers,
                util.vector().of(3, 0, 0),
                endingPassTicks
        );

        scene.idle(captionTicks - captionLeadIn + captionClearance);

        scene.addKeyframe();

        scene.overlay()
                .showText(captionTicks)
                .text("A Redstone lock stops the Rollers while the contraption keeps moving.")
                .pointAt(util.vector().centerOf(roller2))
                .placeNearTarget();

        scene.idle(captionLeadIn);

        /*
         * Move forward once more with the Rollers visually stopped. This is
         * the locked pass: the contraption still travels, but the Roller
         * animation and paving instructions are deliberately not run.
         */
        WheelMountPonderAnimation.rotate(
                scene,
                List.of(leftWheelMount, rightWheelMount),
                wheelRadiansPerTick,
                endingPassTicks
        );

        scene.world().moveSection(
                movingContraption,
                util.vector().of(-3, 0, 0),
                endingPassTicks
        );

        scene.world().moveSection(
                movingRollers,
                util.vector().of(-3, 0, 0),
                endingPassTicks
        );

        scene.idle(captionTicks - captionLeadIn + captionClearance);


        scene.markAsFinished();
    }
}
