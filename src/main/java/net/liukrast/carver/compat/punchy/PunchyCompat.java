package net.liukrast.carver.compat.punchy;

import net.liukrast.carver.CarverClientConfig;
import net.liukrast.carver.CarverConstants;
import net.liukrast.carver.client.renderer.SkiFirstPersonRenderer;
import net.liukrast.carver.world.item.SnowGearItem;
import net.liukrast.compat.Compat;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import punchy.api.PunchyApi;

@Compat(value = "punchy", dist = Dist.CLIENT)
public class PunchyCompat {
    public PunchyCompat() {
        PunchyApi.leaveHandsToMinecraft(CarverConstants.MOD_ID, (player, mainHand) -> player instanceof Player p
                && SkiFirstPersonRenderer.drawsHand(p, mainHand ? p.getMainHandItem() : p.getOffhandItem()));
        PunchyApi.itemDisplay(CarverConstants.MOD_ID, (stack, left) -> !CarverClientConfig.carriesOnShoulder()
                && stack instanceof ItemStack s && s.getItem() instanceof SnowGearItem ? "firstperson" : null);
    }
}
