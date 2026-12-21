package net.liukrast.carver.gametest;

import net.liukrast.carver.CarverConstants;
import net.liukrast.carver.physics.SkiPhysics;
import net.liukrast.carver.registry.CarverEntityTypes;
import net.liukrast.carver.registry.CarverItems;
import net.liukrast.carver.world.entity.SledEntity;
import net.liukrast.carver.world.item.crafting.SkiDecorationRecipe;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.List;

@GameTestHolder(CarverConstants.MOD_ID)
@PrefixGameTestTemplate(false)
public class SnowGearTests {
    private static final String TEMPLATE = "empty";

    @GameTest(template = TEMPLATE)
    public static void sledSlidesDownSlope(GameTestHelper helper) {
        for(int x = 0; x < 8; x++) for(int z = 1; z <= 3; z++) slopeColumn(helper, x, z, 3.5 - 0.4 * x);
        SledEntity sled = CarverEntityTypes.SLED.get().create(helper.getLevel());
        if(sled == null) throw new IllegalStateException("Sled entity type returned null");
        Vec3 start = helper.absoluteVec(new Vec3(1.5, 3.5 - 0.4 + 0.05, 2.5));
        sled.moveTo(start.x, start.y, start.z, -90, 0);
        helper.getLevel().addFreshEntity(sled);
        helper.runAtTickTime(40, () -> {
            double moved = sled.getX() - start.x;
            if(moved < 1.5) helper.fail("Sled moved only " + moved + " blocks down the slope");
            helper.succeed();
        });
    }

    @GameTest(template = TEMPLATE)
    public static void sledSeatsTwo(GameTestHelper helper) {
        SledEntity sled = CarverEntityTypes.SLED.get().create(helper.getLevel());
        if(sled == null) throw new IllegalStateException("Sled entity type returned null");
        Vec3 pos = helper.absoluteVec(new Vec3(2.5, 1, 2.5));
        sled.moveTo(pos.x, pos.y, pos.z, 0, 0);
        helper.getLevel().addFreshEntity(sled);
        Player driver = helper.makeMockPlayer(GameType.SURVIVAL);
        Player second = helper.makeMockPlayer(GameType.SURVIVAL);
        Player third = helper.makeMockPlayer(GameType.SURVIVAL);
        for(Player p : new Player[]{driver, second, third}) p.moveTo(pos.x, pos.y, pos.z);
        if(!driver.startRiding(sled) || !second.startRiding(sled)) helper.fail("The sled did not seat two players");
        if(third.startRiding(sled)) helper.fail("The sled seated a third player");
        if(sled.getControllingPassenger() != driver) helper.fail("The first player to sit does not steer");
        sled.positionRider(driver);
        sled.positionRider(second);
        if(driver.getZ() <= second.getZ()) helper.fail("The driver sits behind the second player");
        var parts = sled.getParts();
        if(parts.length != 2 || parts[0].getId() != sled.getId() + 1 || parts[1].getId() != sled.getId() + 2)
            helper.fail("The sled parts do not have the ids after the sled");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void bannerDecoratesSnowboard(GameTestHelper helper) {
        var recipe = new SkiDecorationRecipe(CraftingBookCategory.MISC);
        ItemStack board = new ItemStack(CarverItems.SNOWBOARD.get());
        ItemStack banner = new ItemStack(Items.RED_BANNER);
        CraftingInput input = CraftingInput.of(2, 1, List.of(board, banner));
        if(!recipe.matches(input, helper.getLevel())) helper.fail("A snowboard and a banner do not match the decoration recipe");
        ItemStack result = recipe.assemble(input, helper.getLevel().registryAccess());
        if(!result.is(CarverItems.SNOWBOARD.get()) || result.get(DataComponents.BASE_COLOR) != DyeColor.RED)
            helper.fail("Decorating gave " + result + " instead of a red snowboard");
        if(recipe.matches(CraftingInput.of(2, 1, List.of(result, banner)), helper.getLevel()))
            helper.fail("An already decorated snowboard was decorated again");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void snowboardCannotPush(GameTestHelper helper) {
        if(pushSpeed(helper, CarverItems.SNOWBOARD.get(), 1) > 1.0E-3) helper.fail("The snowboard pushed forward");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void skisCanPush(GameTestHelper helper) {
        if(pushSpeed(helper, CarverItems.SKIS.get(), 1) <= 1.0E-3) helper.fail("The skis did not push forward");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void snowboardStandsSideways(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemSlot(EquipmentSlot.FEET, new ItemStack(CarverItems.SNOWBOARD.get()));
        if(!SkiPhysics.isWearingSkis(player)) helper.fail("The snowboard does not count as snow gear");
        float offset = Mth.wrapDegrees(SkiPhysics.bodyRot(player, 30) - 30);
        if(Math.abs(offset - SkiPhysics.SNOWBOARD_STANCE) > 0.01f) helper.fail("Snowboard body offset is " + offset);
        helper.succeed();
    }

    private static double pushSpeed(GameTestHelper helper, Item gear, int z) {
        for(int x = 0; x < 8; x++) helper.setBlock(new BlockPos(x, 0, z), Blocks.STONE);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemSlot(EquipmentSlot.FEET, new ItemStack(gear));
        player.setPos(helper.absoluteVec(new Vec3(2.5, 1, z + 0.5)));
        player.setOnGround(true);
        SkiPhysics.state(player).setInput(true, false, false, false, false, false);
        SkiPhysics.travel(player);
        return player.getDeltaMovement().horizontalDistance();
    }

    private static void slopeColumn(GameTestHelper helper, int x, int z, double top) {
        int base = Mth.floor(top);
        int k = (int) Math.round((top - base) * 8);
        for(int y = 0; y < base; y++) helper.setBlock(new BlockPos(x, y, z), Blocks.SNOW_BLOCK);
        if(k > 0) helper.setBlock(new BlockPos(x, base, z), Blocks.SNOW.defaultBlockState().setValue(SnowLayerBlock.LAYERS, Math.min(8, k + 1)));
    }
}
