package net.liukrast.carver.gametest;

import net.liukrast.carver.CarverConfig;
import net.liukrast.carver.CarverConstants;
import net.liukrast.carver.physics.SkiPhysics;
import net.liukrast.carver.registry.CarverItems;
import net.liukrast.carver.registry.CarverWood;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(CarverConstants.MOD_ID)
@PrefixGameTestTemplate(false)
public class SkiCrashTests {
    private static final String TEMPLATE = "empty";
    private static final int WALL_X = 6;
    private static final double TOUCHING_X = WALL_X - 0.31;

    @GameTest(template = TEMPLATE)
    public static void crashIntoWallHurts(GameTestHelper helper) {
        Player player = setup(helper, Blocks.STONE, 1);
        float damage = crash(helper, player, 1.0, 1.0f);
        if(damage <= 0) helper.fail("Crashing into stone at 1.0 b/t dealt no damage");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void crashDamageMatchesConfig(GameTestHelper helper) {
        Player player = setup(helper, Blocks.STONE, 1);
        float damage = crash(helper, player, 1.0, 1.0f);
        float expected = (float) ((1.0 - CarverConfig.CRASH_MIN_SPEED.get()) * CarverConfig.CRASH_DAMAGE_MULTIPLIER.get());
        if(Math.abs(damage - expected) > 0.01f) helper.fail("Expected " + expected + " damage, got " + damage);
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void softWallHurtsLess(GameTestHelper helper) {
        Player hard = setup(helper, Blocks.STONE, 1);
        Player soft = setup(helper, Blocks.HAY_BLOCK, 5);
        float hardDamage = crash(helper, hard, 1.0, 1.0f);
        float softDamage = crash(helper, soft, 1.0, 1.0f);
        if(softDamage <= 0) helper.fail("Soft wall dealt no damage");
        if(softDamage >= hardDamage) helper.fail("Soft wall dealt " + softDamage + ", hard wall " + hardDamage);
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void slowCrashIsHarmless(GameTestHelper helper) {
        Player player = setup(helper, Blocks.STONE, 1);
        float speed = (float) (CarverConfig.CRASH_MIN_SPEED.get() * 0.8);
        if(crash(helper, player, speed, speed) > 0) helper.fail("A crash below the threshold dealt damage");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void crashWithoutWallIsIgnored(GameTestHelper helper) {
        Player player = setup(helper, null, 1);
        if(crash(helper, player, 1.0, 1.0f) > 0) helper.fail("A crash with no wall nearby dealt damage");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void inflatedImpactIsClamped(GameTestHelper helper) {
        Player player = setup(helper, Blocks.STONE, 1);
        if(crash(helper, player, 0.2, 1.8f) > 0) helper.fail("A reported impact far above the real speed was trusted");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void wallCollisionReportsImpact(GameTestHelper helper) {
        Player player = setup(helper, Blocks.STONE, 1);
        Vec3 start = helper.absoluteVec(new Vec3(TOUCHING_X - 0.5, 1, 1.5));
        player.setPos(start);
        Vec3 velocity = new Vec3(1, 0, 0);
        player.setDeltaMovement(velocity);
        player.move(MoverType.SELF, velocity);
        if(!player.horizontalCollision) helper.fail("Moving into the wall caused no horizontal collision");
        float impact = SkiPhysics.crashImpact(SkiPhysics.state(player), velocity, player.getDeltaMovement());
        if(impact <= CarverConfig.CRASH_MIN_SPEED.get()) helper.fail("Wall collision reported impact " + impact);
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void badLandingHurts(GameTestHelper helper) {
        Player player = setup(helper, null, 1);
        SkiPhysics.tick(player);
        float health = player.getHealth();
        SkiPhysics.handleBail(player);
        float expected = CarverConfig.BAIL_DAMAGE.get().floatValue();
        if(Math.abs(health - player.getHealth() - expected) > 0.01f) helper.fail("Expected " + expected + " bail damage, got " + (health - player.getHealth()));
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void bailWithoutSkisIsIgnored(GameTestHelper helper) {
        Player player = setup(helper, null, 1);
        player.setItemSlot(EquipmentSlot.FEET, ItemStack.EMPTY);
        SkiPhysics.tick(player);
        float health = player.getHealth();
        SkiPhysics.handleBail(player);
        if(player.getHealth() != health) helper.fail("A bail without skis dealt damage");
        helper.succeed();
    }

    private static Player setup(GameTestHelper helper, Block wall, int z) {
        for(int x = 0; x <= WALL_X; x++) helper.setBlock(new BlockPos(x, 0, z), Blocks.STONE);
        if(wall != null) for(int y = 1; y <= 3; y++) helper.setBlock(new BlockPos(WALL_X, y, z), wall);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemSlot(EquipmentSlot.FEET, new ItemStack(CarverItems.SKIS.get(CarverWood.DEFAULT).get()));
        player.setPos(helper.absoluteVec(new Vec3(1.5, 1, z + 0.5)));
        return player;
    }

    private static float crash(GameTestHelper helper, Player player, double speed, float reportedImpact) {
        Vec3 end = new Vec3(helper.absoluteVec(new Vec3(TOUCHING_X, 1, 0)).x, player.getY(), player.getZ());
        player.setPos(end.add(-speed, 0, 0));
        SkiPhysics.tick(player);
        SkiPhysics.handleCrash(player, reportedImpact);
        player.setPos(end);
        float health = player.getHealth();
        SkiPhysics.tick(player);
        return health - player.getHealth();
    }
}
