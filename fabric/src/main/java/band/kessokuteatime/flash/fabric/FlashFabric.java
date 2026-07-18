package band.kessokuteatime.flash.fabric;

import band.kessokuteatime.flash.Flash;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;

public final class FlashFabric implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		KeyMapping.Category category = KeyMapping.Category.register(Flash.KEY_CATEGORY_ID);
		Flash.setClearKey(KeyMappingHelper.registerKeyMapping(Flash.createClearKey(category)));
		Registry.register(BuiltInRegistries.SOUND_EVENT, Flash.CAMERA_SHUTTER_ID, Flash.CAMERA_SHUTTER);
	}
}
