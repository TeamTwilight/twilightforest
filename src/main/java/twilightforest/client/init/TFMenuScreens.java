package twilightforest.client.init;

import net.minecraft.client.gui.screens.MenuScreens;
import net.neoforged.neoforge.client.registries.DependentDeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;
import twilightforest.TwilightForestMod;
import twilightforest.client.UncraftingScreen;
import twilightforest.init.TFMenuTypes;
import twilightforest.inventory.UncraftingMenu;

public final class TFMenuScreens {

	public static final DependentDeferredRegister.MenuScreen MENU_SCREENS = DependentDeferredRegister.createMenuScreens(TwilightForestMod.ID);

	public static final DeferredHolder<MenuScreens.ScreenConstructor<?, ?>, MenuScreens.ScreenConstructor<UncraftingMenu, UncraftingScreen>> UNCRAFTING = MENU_SCREENS.registerScreen(TFMenuTypes.UNCRAFTING, UncraftingScreen::new);
}
