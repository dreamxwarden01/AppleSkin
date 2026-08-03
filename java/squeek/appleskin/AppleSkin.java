package squeek.appleskin;

import net.minecraftforge.client.event.RegisterClientTooltipComponentFactoriesEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import squeek.appleskin.client.DebugInfoHandler;
import squeek.appleskin.client.HUDOverlayHandler;
import squeek.appleskin.client.TooltipOverlayHandler;
import squeek.appleskin.network.SyncHandler;

@Mod(ModInfo.MODID)
public class AppleSkin
{
	public static Logger Log = LogManager.getLogger(ModInfo.MODID);

	// Forge's FMLModContainer only injects FMLJavaModLoadingContext (or nothing)
	// into a mod constructor - it has no equivalent of NeoForge's
	// (IEventBus, ModContainer) form.
	public AppleSkin(FMLJavaModLoadingContext context)
	{
		IEventBus modEventBus = context.getModEventBus();

		if (FMLEnvironment.dist.isClient())
		{
			modEventBus.addListener(this::preInitClient);
			modEventBus.addListener(this::onRegisterClientTooltipComponentFactories);
		}

		context.registerConfig(
			net.minecraftforge.fml.config.ModConfig.Type.CLIENT,
			ModConfig.SPEC
		);

		// Forge builds network channels eagerly during mod construction rather
		// than from a registration event like NeoForge does.
		SyncHandler.register();

		// Note: unlike the NeoForge build, no config screen is registered here.
		// Forge ships no equivalent of NeoForge's generated ConfigurationScreen,
		// so settings are changed by editing config/appleskin-client.toml.
	}

	private void preInitClient(final FMLClientSetupEvent event)
	{
		DebugInfoHandler.init();
		TooltipOverlayHandler.init();
		// The HUD overlays themselves are invoked from GuiMixin; this only wires up
		// the client tick listener that drives the flashing animation.
		HUDOverlayHandler.init();
	}

	private void onRegisterClientTooltipComponentFactories(RegisterClientTooltipComponentFactoriesEvent event)
	{
		TooltipOverlayHandler.register(event);
	}
}
