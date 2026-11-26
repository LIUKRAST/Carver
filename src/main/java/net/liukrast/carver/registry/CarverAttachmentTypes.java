package net.liukrast.carver.registry;

import net.liukrast.carver.CarverConstants;
import net.liukrast.carver.physics.SkiState;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

public class CarverAttachmentTypes {
    private static final DeferredRegister<AttachmentType<?>> REGISTER = DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, CarverConstants.MOD_ID);

    public static final Supplier<AttachmentType<SkiState>> SKI_STATE = REGISTER.register("ski_state", () -> AttachmentType.builder(SkiState::new).build());

    private CarverAttachmentTypes() {}

    public static void init(IEventBus bus) {
        REGISTER.register(bus);
    }
}
