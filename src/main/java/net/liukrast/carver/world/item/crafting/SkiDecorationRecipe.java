package net.liukrast.carver.world.item.crafting;

import net.liukrast.carver.registry.CarverRecipeSerializers;
import net.liukrast.carver.world.item.SnowGearItem;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.BannerItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BannerPatternLayers;
import org.lwjgl.system.NonnullDefault;

@NonnullDefault
public class SkiDecorationRecipe extends CustomRecipe {
    public SkiDecorationRecipe(CraftingBookCategory category) {
        super(category);
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        ItemStack skis = ItemStack.EMPTY;
        ItemStack banner = ItemStack.EMPTY;
        for(int i = 0; i < input.size(); i++) {
            ItemStack stack = input.getItem(i);
            if(stack.isEmpty()) continue;
            if(stack.getItem() instanceof BannerItem) {
                if(!banner.isEmpty()) return false;
                banner = stack;
            } else if(stack.getItem() instanceof SnowGearItem) {
                if(!skis.isEmpty() || SnowGearItem.isDecorated(stack)) return false;
                skis = stack;
            } else return false;
        }
        return !skis.isEmpty() && !banner.isEmpty();
    }

    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        ItemStack skis = ItemStack.EMPTY;
        ItemStack banner = ItemStack.EMPTY;
        for(int i = 0; i < input.size(); i++) {
            ItemStack stack = input.getItem(i);
            if(stack.getItem() instanceof BannerItem) banner = stack;
            else if(stack.getItem() instanceof SnowGearItem) skis = stack.copy();
        }
        if(skis.isEmpty() || banner.isEmpty()) return ItemStack.EMPTY;
        skis.set(DataComponents.BANNER_PATTERNS, banner.getOrDefault(DataComponents.BANNER_PATTERNS, BannerPatternLayers.EMPTY));
        skis.set(DataComponents.BASE_COLOR, ((BannerItem) banner.getItem()).getColor());
        return skis;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 2;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return CarverRecipeSerializers.SKI_DECORATION.get();
    }
}
