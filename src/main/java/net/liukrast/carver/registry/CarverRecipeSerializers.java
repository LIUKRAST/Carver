package net.liukrast.carver.registry;

import net.liukrast.carver.CarverConstants;
import net.liukrast.carver.world.item.crafting.SkiDecorationRecipe;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class CarverRecipeSerializers {
    private static final DeferredRegister<RecipeSerializer<?>> REGISTER = DeferredRegister.create(Registries.RECIPE_SERIALIZER, CarverConstants.MOD_ID);

    public static final DeferredHolder<RecipeSerializer<?>, SimpleCraftingRecipeSerializer<SkiDecorationRecipe>> SKI_DECORATION =
            REGISTER.register("ski_decoration", () -> new SimpleCraftingRecipeSerializer<>(SkiDecorationRecipe::new));

    private CarverRecipeSerializers() {}

    public static void init(IEventBus bus) {
        REGISTER.register(bus);
    }
}
