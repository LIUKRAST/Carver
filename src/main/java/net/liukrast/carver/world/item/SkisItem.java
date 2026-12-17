package net.liukrast.carver.world.item;

import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BannerItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.entity.BannerPatternLayers;
import org.lwjgl.system.NonnullDefault;

import java.util.List;

@NonnullDefault
public class SkisItem extends SnowGearItem {
    public SkisItem(Properties properties) {
        super(properties);
    }

    public static boolean isDecorated(ItemStack stack) {
        return stack.has(DataComponents.BASE_COLOR)
                || !stack.getOrDefault(DataComponents.BANNER_PATTERNS, BannerPatternLayers.EMPTY).layers().isEmpty();
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        BannerItem.appendHoverTextFromBannerBlockEntityTag(stack, tooltip);
    }
}
