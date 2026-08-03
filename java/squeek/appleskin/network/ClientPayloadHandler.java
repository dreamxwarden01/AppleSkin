package squeek.appleskin.network;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;

/**
 * Client-only landing spot for the sync payloads.
 *
 * <p>Forge's {@code CustomPayloadEvent.Context} has no accessor for the receiving
 * player on clientbound packets - its {@code getSender()} is server-side only -
 * so the local player has to come from {@link Minecraft}. Keeping that reference
 * in a class of its own means a dedicated server never has to resolve the
 * client-only {@code Minecraft} class, because this class is not loaded until a
 * payload actually arrives on a client.</p>
 */
final class ClientPayloadHandler
{
	private ClientPayloadHandler()
	{
	}

	static void setSaturation(float saturationLevel)
	{
		Player player = Minecraft.getInstance().player;
		if (player != null)
			player.getFoodData().setSaturation(saturationLevel);
	}

	static void setExhaustion(float exhaustionLevel)
	{
		Player player = Minecraft.getInstance().player;
		if (player != null)
			player.getFoodData().setExhaustion(exhaustionLevel);
	}
}
