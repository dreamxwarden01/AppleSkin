package squeek.appleskin.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.event.network.CustomPayloadEvent;
import squeek.appleskin.ModInfo;

public record MessageSaturationSync(float saturationLevel) implements CustomPacketPayload
{
	public static final Type<MessageSaturationSync> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(ModInfo.MODID, "saturation"));
	public static final StreamCodec<RegistryFriendlyByteBuf, MessageSaturationSync> CODEC = StreamCodec.composite(
		ByteBufCodecs.FLOAT,
		MessageSaturationSync::saturationLevel,
		MessageSaturationSync::new
	);


	@Override
	public Type<? extends CustomPacketPayload> type()
	{
		return TYPE;
	}

	// Registered via PayloadFlow#addMain, so this already runs on the main client
	// thread and the packet is marked handled for us.
	public static void handle(final MessageSaturationSync message, final CustomPayloadEvent.Context ctx)
	{
		ClientPayloadHandler.setSaturation(message.saturationLevel());
	}
}
