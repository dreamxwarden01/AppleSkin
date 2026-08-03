package squeek.appleskin.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.event.network.CustomPayloadEvent;
import squeek.appleskin.ModInfo;

public record MessageExhaustionSync(float exhaustionLevel) implements CustomPacketPayload
{
	public static final Type<MessageExhaustionSync> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(ModInfo.MODID, "exhaustion"));
	public static final StreamCodec<RegistryFriendlyByteBuf, MessageExhaustionSync> CODEC = StreamCodec.composite(
		ByteBufCodecs.FLOAT,
		MessageExhaustionSync::exhaustionLevel,
		MessageExhaustionSync::new
	);

	@Override
	public Type<? extends CustomPacketPayload> type()
	{
		return TYPE;
	}

	// Registered via PayloadFlow#addMain, so this already runs on the main client
	// thread and the packet is marked handled for us.
	public static void handle(final MessageExhaustionSync message, final CustomPayloadEvent.Context ctx)
	{
		ClientPayloadHandler.setExhaustion(message.exhaustionLevel());
	}
}
