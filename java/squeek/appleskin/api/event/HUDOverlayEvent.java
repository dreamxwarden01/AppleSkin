package squeek.appleskin.api.event;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.Cancelable;
import net.minecraftforge.eventbus.api.Event;

/**
 * Note for anyone porting listeners from the NeoForge build of AppleSkin: Forge's
 * event bus expresses cancellability through the {@link Cancelable} annotation
 * rather than NeoForge's {@code ICancellableEvent} interface. The annotation is
 * repeated on every subclass so that cancellability does not depend on how the
 * event bus resolves annotations across a class hierarchy.
 */
@Cancelable
public class HUDOverlayEvent extends Event
{
	/**
	 * If cancelled, will stop all rendering of the exhaustion meter.
	 */
	@Cancelable
	public static class Exhaustion extends HUDOverlayEvent
	{
		public Exhaustion(float exhaustion, int x, int y, GuiGraphics guiGraphics)
		{
			super(x, y, guiGraphics);
			this.exhaustion = exhaustion;
		}

		public final float exhaustion;
	}

	/**
	 * If cancelled, will stop all rendering of the saturation overlay.
	 */
	@Cancelable
	public static class Saturation extends HUDOverlayEvent
	{
		public Saturation(float saturationLevel, int x, int y, GuiGraphics guiGraphics)
		{
			super(x, y, guiGraphics);
			this.saturationLevel = saturationLevel;
		}

		public final float saturationLevel;
	}

	/**
	 * If cancelled, will stop all rendering of the hunger restored overlay.
	 */
	@Cancelable
	public static class HungerRestored extends HUDOverlayEvent
	{
		public HungerRestored(int foodLevel, ItemStack itemStack, FoodProperties foodProperties, int x, int y, GuiGraphics guiGraphics)
		{
			super(x, y, guiGraphics);
			this.currentFoodLevel = foodLevel;
			this.itemStack = itemStack;
			this.foodProperties = foodProperties;
		}

		public final FoodProperties foodProperties;
		public final ItemStack itemStack;
		public final int currentFoodLevel;
	}

	/**
	 * If cancelled, will stop all rendering of the estimated health overlay.
	 */
	@Cancelable
	public static class HealthRestored extends HUDOverlayEvent
	{
		public HealthRestored(float modifiedHealth, ItemStack itemStack, FoodProperties foodProperties, int x, int y, GuiGraphics guiGraphics)
		{
			super(x, y, guiGraphics);
			this.modifiedHealth = modifiedHealth;
			this.itemStack = itemStack;
			this.foodProperties = foodProperties;
		}

		public final FoodProperties foodProperties;
		public final ItemStack itemStack;
		public final float modifiedHealth;
	}

	private HUDOverlayEvent(int x, int y, GuiGraphics guiGraphics)
	{
		this.x = x;
		this.y = y;
		this.guiGraphics = guiGraphics;
	}

	public int x;
	public int y;
	public GuiGraphics guiGraphics;
}
