package net.liukrast.carver;

import net.minecraft.resources.ResourceLocation;

public class CarverConstants {
    public static final String MOD_ID = "carver";
    public static final String PROTOCOL_VERSION = "1.1.0";

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }

    private CarverConstants() {}
}
