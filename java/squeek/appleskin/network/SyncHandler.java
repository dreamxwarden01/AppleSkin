package squeek.appleskin.network;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.network.Channel;
import net.minecraftforge.network.ChannelBuilder;
import net.minecraftforge.network.PacketDistributor;
import squeek.appleskin.ModInfo;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class SyncHandler
{
	// Forge's channel versions are ints, unlike NeoForge's version strings.
	private static final int PROTOCOL_VERSION = 1;

	private static Channel<CustomPacketPayload> CHANNEL;

	public static void register()
	{
		CHANNEL = ChannelBuilder
			.named(ResourceLocation.fromNamespaceAndPath(ModInfo.MODID, "sync"))
			.networkProtocolVersion(PROTOCOL_VERSION)
			// Optional, so an AppleSkin client can still join servers without it.
			// The HUD then just falls back to vanilla's coarser saturation data.
			.optional()
			.payloadChannel()
			.play()
			.clientbound()
			.addMain(MessageExhaustionSync.TYPE, MessageExhaustionSync.CODEC, MessageExhaustionSync::handle)
			.addMain(MessageSaturationSync.TYPE, MessageSaturationSync.CODEC, MessageSaturationSync::handle)
			.build();

		MinecraftForge.EVENT_BUS.register(new SyncHandler());
	}

	/*
	 * Sync saturation (vanilla MC only syncs when it hits 0)
	 * Sync exhaustion (vanilla MC does not sync it at all)
	 */
	private static final Map<UUID, Float> lastSaturationLevels = new HashMap<>();
	private static final Map<UUID, Float> lastExhaustionLevels = new HashMap<>();

	@SubscribeEvent
	public void onPlayerTickEvent(TickEvent.PlayerTickEvent.Pre event)
	{
		if (!(event.player instanceof ServerPlayer))
			return;

		ServerPlayer player = (ServerPlayer) event.player;
		Float lastSaturationLevel = lastSaturationLevels.get(player.getUUID());
		Float lastExhaustionLevel = lastExhaustionLevels.get(player.getUUID());

		if (lastSaturationLevel == null || lastSaturationLevel != player.getFoodData().getSaturationLevel())
		{
			var msg = new MessageSaturationSync(player.getFoodData().getSaturationLevel());
			sendOptionalPayloadToPlayer(player, msg);
			lastSaturationLevels.put(player.getUUID(), player.getFoodData().getSaturationLevel());
		}

		float exhaustionLevel = player.getFoodData().getExhaustionLevel();
		if (lastExhaustionLevel == null || Math.abs(lastExhaustionLevel - exhaustionLevel) >= 0.01f)
		{
			var msg = new MessageExhaustionSync(exhaustionLevel);
			sendOptionalPayloadToPlayer(player, msg);
			lastExhaustionLevels.put(player.getUUID(), exhaustionLevel);
		}
	}

	@SubscribeEvent
	public void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event)
	{
		if (!(event.getEntity() instanceof ServerPlayer))
			return;

		lastSaturationLevels.remove(event.getEntity().getUUID());
		lastExhaustionLevels.remove(event.getEntity().getUUID());
	}

	private static void sendOptionalPayloadToPlayer(ServerPlayer player, CustomPacketPayload payload)
	{
		// The channel being optional means the receiver may not have it at all,
		// and sending into a channel the remote does not know about is an error,
		// so check for it explicitly first.
		if (!CHANNEL.isRemotePresent(player.connection.getConnection()))
			return;
		CHANNEL.send(payload, PacketDistributor.PLAYER.with(player));
	}

	private static void sendOptionalPayloadToAllPlayers(MinecraftServer server, CustomPacketPayload payload)
	{
		for (var player : server.getPlayerList().getPlayers())
		{
			sendOptionalPayloadToPlayer(player, payload);
		}
	}
}
