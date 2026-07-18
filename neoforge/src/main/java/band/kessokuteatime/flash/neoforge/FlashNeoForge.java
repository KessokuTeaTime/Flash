package band.kessokuteatime.flash.neoforge;

import band.kessokuteatime.flash.Flash;
import net.minecraft.client.KeyMapping;
import net.minecraft.core.registries.Registries;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

@Mod(value = Flash.ID, dist = Dist.CLIENT)
public final class FlashNeoForge {
	public FlashNeoForge(IEventBus modBus) {
		modBus.addListener(FlashNeoForge::registerSounds);
		modBus.addListener(FlashNeoForge::registerKeys);
	}

	private static void registerSounds(RegisterEvent event) {
		event.register(Registries.SOUND_EVENT, Flash.CAMERA_SHUTTER_ID, () -> Flash.CAMERA_SHUTTER);
	}

	private static void registerKeys(RegisterKeyMappingsEvent event) {
		KeyMapping.Category category = new KeyMapping.Category(Flash.KEY_CATEGORY_ID);
		KeyMapping clearKey = Flash.createClearKey(category);
		event.registerCategory(category);
		event.register(clearKey);
		Flash.setClearKey(clearKey);
	}
}
