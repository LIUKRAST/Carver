package net.liukrast.carver.datagen;

import net.liukrast.carver.CarverConstants;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.data.event.GatherDataEvent;

import java.util.List;
import java.util.Set;

@EventBusSubscriber(modid = CarverConstants.MOD_ID)
public class CarverDatagen {
    @SubscribeEvent
    public static void gatherData(GatherDataEvent event) {
        var generator = event.getGenerator();
        var output = generator.getPackOutput();
        var registries = event.getLookupProvider();
        var files = event.getExistingFileHelper();

        generator.addProvider(event.includeClient(), new CarverBlockStates(output, files));
        generator.addProvider(event.includeClient(), new CarverItemModels(output, files));
        generator.addProvider(event.includeServer(), new CarverRecipes(output, registries));
        var blockTags = generator.addProvider(event.includeServer(), new CarverBlockTags(output, registries, files));
        generator.addProvider(event.includeServer(), new CarverItemTags(output, registries, blockTags.contentsGetter(), files));
        generator.addProvider(event.includeServer(), new LootTableProvider(output, Set.of(),
                List.of(new LootTableProvider.SubProviderEntry(CarverBlockLoot::new, LootContextParamSets.BLOCK)), registries));
    }
}
