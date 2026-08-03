package squeek.appleskin.mixin;

import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import squeek.appleskin.client.HUDOverlayHandler;

/**
 * Drives AppleSkin's HUD overlays.
 *
 * <p>The NeoForge build of AppleSkin registers four GUI layers against
 * {@code VanillaGuiLayers.PLAYER_HEALTH}/{@code FOOD_LEVEL} and reads the icon
 * offsets out of NeoForge's patched {@code gui.leftHeight}/{@code gui.rightHeight}
 * fields. Forge 52.0.26 has neither: the entire
 * {@code net.minecraftforge.client.gui.overlay} package is absent from this build,
 * and vanilla {@code Gui} has no left/right height fields at all. Health and food
 * are drawn inside vanilla's {@code renderHotbarAndDecorations}, so there is no
 * loader-provided seam to hook.</p>
 *
 * <p>Injecting directly is actually a closer fit than the upstream mechanism:
 * {@code renderHearts} and {@code renderFood} are handed the exact y coordinate
 * they are about to draw at, which is the offset AppleSkin wants, so no field
 * reading or layout guesswork is involved.</p>
 *
 * <p>Call order inside {@code renderPlayerHealth} is
 * renderArmor -> renderHearts -> renderFood -> air bubbles, so injecting the
 * overlays at RETURN puts them on top of both bars, while exhaustion - which is an
 * underlay - goes in at the head of {@code renderFood}.</p>
 */
@Mixin(Gui.class)
public class GuiMixin
{
	@Inject(method = "renderHearts", at = @At("HEAD"))
	private void appleskin$captureHealthOffset(
		GuiGraphics guiGraphics, Player player, int x, int y, int height, int offsetHeartIndex,
		float maxHealth, int currentHealth, int displayHealth, int absorptionAmount,
		boolean renderHighlight, CallbackInfo ci)
	{
		HUDOverlayHandler.captureHealthOffset(guiGraphics, y);
	}

	@Inject(method = "renderFood", at = @At("HEAD"))
	private void appleskin$renderExhaustionUnderlay(
		GuiGraphics guiGraphics, Player player, int y, int x, CallbackInfo ci)
	{
		HUDOverlayHandler.captureFoodOffset(guiGraphics, y);
		HUDOverlayHandler.renderUnderlays(guiGraphics);
	}

	@Inject(method = "renderPlayerHealth", at = @At("RETURN"))
	private void appleskin$renderOverlays(GuiGraphics guiGraphics, CallbackInfo ci)
	{
		HUDOverlayHandler.renderOverlays(guiGraphics);
	}
}
