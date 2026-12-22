package net.liukrast.carver.gametest;

import net.liukrast.carver.CarverConstants;
import net.liukrast.carver.physics.SkiFrost;
import net.liukrast.carver.physics.SkiPhysics;
import net.liukrast.carver.registry.CarverBlocks;
import net.liukrast.carver.registry.CarverEntityTypes;
import net.liukrast.carver.registry.CarverItems;
import net.liukrast.carver.world.entity.SledEntity;
import net.liukrast.carver.world.item.crafting.SkiDecorationRecipe;
import net.liukrast.carver.world.level.block.entity.StandBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.phys.BlockHitResult;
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

    @GameTest(template = TEMPLATE)
    public static void standHoldsSnowGear(GameTestHelper helper) {
        BlockPos pos = new BlockPos(2, 1, 2);
        helper.setBlock(pos, CarverBlocks.STAND.get());
        StandBlockEntity stand = helper.getBlockEntity(pos);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);

        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.STICK));
        helper.useBlock(pos, player);
        if(stand.findSlot(0, false) != -1) helper.fail("The stand accepted a stick");

        ItemStack skis = new ItemStack(CarverItems.SKIS.get());
        skis.setDamageValue(7);
        ItemStack board = new ItemStack(CarverItems.SNOWBOARD.get());
        for(ItemStack gear : List.of(skis, board, board)) {
            player.setItemInHand(InteractionHand.MAIN_HAND, gear.copy());
            useStand(helper, pos, player, 0.9);
            if(!player.getMainHandItem().isEmpty()) helper.fail(gear + " stayed in the hand of the player");
        }
        if(!ItemStack.matches(stand.getItem(2), skis)) helper.fail("The clicked slot holds " + stand.getItem(2) + " instead of the skis");
        if(stand.findSlot(0, true) != -1) helper.fail("The stand did not fill up");

        useStand(helper, pos, player, 0.9);
        if(!ItemStack.matches(player.getMainHandItem(), skis)) helper.fail("The player got back " + player.getMainHandItem());
        if(!stand.getItem(2).isEmpty() || stand.getItem(0).isEmpty() || stand.getItem(1).isEmpty()) helper.fail("The wrong slot was emptied");

        var registries = helper.getLevel().registryAccess();
        stand.loadWithComponents(stand.getUpdateTag(registries), registries);
        if(!stand.getItem(2).isEmpty() || !stand.getItem(0).is(board.getItem())) helper.fail("The slots changed after a sync");

        useStand(helper, pos, player, 0.9);
        helper.getLevel().destroyBlock(helper.absolutePos(pos), true);
        helper.assertItemEntityCountIs(CarverItems.SKIS.get(), pos, 2, 1);
        helper.assertItemEntityCountIs(CarverItems.SNOWBOARD.get(), pos, 2, 2);
        helper.assertItemEntityPresent(CarverItems.STAND.get(), pos, 2);
        helper.succeed();
    }

    private static void useStand(GameTestHelper helper, BlockPos pos, Player player, double x) {
        BlockPos absolute = helper.absolutePos(pos);
        helper.useBlock(pos, player, new BlockHitResult(Vec3.atLowerCornerWithOffset(absolute, x, 0.5, 0.25), Direction.NORTH, absolute, false));
    }

    @GameTest(template = TEMPLATE)
    public static void gearFloatsOnPowderSnow(GameTestHelper helper) {
        for(int x = 0; x < 3; x++) for(int z = 0; z < 3; z++) for(int y = 0; y < 3; y++) helper.setBlock(new BlockPos(x, y, z), Blocks.POWDER_SNOW);
        for(Item gear : List.of(CarverItems.SKIS.get(), CarverItems.SNOWBOARD.get())) {
            if(dropOnPowderSnow(helper, gear, false, 0) < -1.0E-3) helper.fail(gear + " sank in powder snow");
            if(dropOnPowderSnow(helper, gear, true, 0) < -1.0E-3) helper.fail(gear + " sank in powder snow while tucking");
            if(dropOnPowderSnow(helper, gear, false, 10) < -1.0E-3) helper.fail(gear + " sank in powder snow after a jump");
        }
        if(dropOnPowderSnow(helper, Items.IRON_BOOTS, false, 0) > -0.1) helper.fail("Iron boots do not sink in powder snow anymore");
        helper.succeed();
    }

    private static double dropOnPowderSnow(GameTestHelper helper, Item boots, boolean sneaking, float fallDistance) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemSlot(EquipmentSlot.FEET, new ItemStack(boots));
        player.setPos(helper.absoluteVec(new Vec3(1.5, 3, 1.5)));
        player.setShiftKeyDown(sneaking);
        player.fallDistance = fallDistance;
        double start = player.getY();
        player.move(MoverType.SELF, new Vec3(0, -0.5, 0));
        return player.getY() - start;
    }

    @GameTest(template = TEMPLATE)
    public static void frostWalkerCrossesWater(GameTestHelper helper) {
        for(int x = 0; x < 8; x++) for(int z = 0; z < 5; z++) {
            boolean water = x > 1 && x < 7 && z > 0 && z < 4;
            helper.setBlock(new BlockPos(x, 0, z), water ? Blocks.WATER : Blocks.STONE);
        }
        var frostWalker = helper.getLevel().registryAccess().registryOrThrow(Registries.ENCHANTMENT).getHolderOrThrow(Enchantments.FROST_WALKER);
        ItemStack skis = new ItemStack(CarverItems.SKIS.get());
        if(!skis.supportsEnchantment(frostWalker)) helper.fail("The skis do not support Frost Walker");

        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemSlot(EquipmentSlot.FEET, skis);
        Vec3 start = helper.absoluteVec(new Vec3(1.5, 1, 2.5));
        player.setPos(start);
        SkiFrost.freezePath(player, new Vec3(1, 0, 0));
        helper.assertBlockPresent(Blocks.WATER, new BlockPos(2, 0, 2));

        skis.enchant(frostWalker, 1);
        player.setOnGround(true);
        player.setDeltaMovement(1.5, 0, 0);
        player.setYRot(-90);
        for(int i = 0; i < 3; i++) SkiPhysics.travel(player);
        double moved = player.getX() - start.x;
        if(moved < 3) helper.fail("The skier only moved " + moved + " blocks");
        if(player.getY() < start.y - 1.0E-3) helper.fail("The skier sank by " + (start.y - player.getY()));
        helper.assertBlockPresent(Blocks.FROSTED_ICE, new BlockPos(3, 0, 2));

        player.setPos(start);
        player.setOnGround(true);
        EnchantmentHelper.runLocationChangedEffects(helper.getLevel(), player);
        helper.assertBlockPresent(Blocks.FROSTED_ICE, new BlockPos(2, 0, 1));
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
