package net.liukrast.carver.datagen;

import net.liukrast.carver.registry.CarverItems;
import net.liukrast.carver.registry.CarverWood;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import org.lwjgl.system.NonnullDefault;

import java.util.concurrent.CompletableFuture;

@NonnullDefault
public class CarverRecipes extends RecipeProvider {
    public CarverRecipes(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    protected void buildRecipes(RecipeOutput output) {
        for(CarverWood wood : CarverWood.values()) {
            wooden(RecipeCategory.TRANSPORTATION, CarverItems.SKIS.get(wood), wood, "skis")
                    .pattern("S S").pattern("P P").pattern("P P")
                    .define('S', Items.STICK)
                    .save(output);
            wooden(RecipeCategory.TRANSPORTATION, CarverItems.SNOWBOARDS.get(wood), wood, "snowboard")
                    .pattern(" PP").pattern("SPS").pattern("PP ")
                    .define('S', Items.STRING)
                    .save(output);
            wooden(RecipeCategory.TRANSPORTATION, CarverItems.SLEDS.get(wood), wood, "sled")
                    .pattern("  S").pattern("PPP").pattern("I I")
                    .define('S', Items.STRING)
                    .define('I', Items.IRON_INGOT)
                    .save(output);
            wooden(RecipeCategory.DECORATIONS, CarverItems.STANDS.get(wood), wood, "stand")
                    .pattern("PPP").pattern("S S").pattern("S S")
                    .define('S', Items.STICK)
                    .save(output);
        }
    }

    private static ShapedRecipeBuilder wooden(RecipeCategory category, ItemLike result, CarverWood wood, String group) {
        return ShapedRecipeBuilder.shaped(category, result)
                .group("carver:" + group)
                .define('P', wood.planks())
                .unlockedBy("has_planks", has(wood.planks()));
    }
}
