package twilightforest.network;

import net.minecraft.advancements.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.toasts.AdvancementToast;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStackTemplate;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import twilightforest.TwilightForestMod;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public record ShowDebugAdvancementToastPacket(Component title, Component description, ItemStackTemplate icon, AdvancementType advancementType) implements CustomPacketPayload {

	public static final Type<ShowDebugAdvancementToastPacket> TYPE = new Type<>(TwilightForestMod.prefix("show_debug_advancement_toast"));
	public static final StreamCodec<RegistryFriendlyByteBuf, ShowDebugAdvancementToastPacket> STREAM_CODEC = StreamCodec.composite(
		ComponentSerialization.STREAM_CODEC, ShowDebugAdvancementToastPacket::title,
		ComponentSerialization.STREAM_CODEC, ShowDebugAdvancementToastPacket::description,
		ItemStackTemplate.STREAM_CODEC, ShowDebugAdvancementToastPacket::icon,
		AdvancementType.STREAM_CODEC, ShowDebugAdvancementToastPacket::advancementType,
		ShowDebugAdvancementToastPacket::new
	);
	private static final Identifier MOCK_ADVANCEMENT_ID = TwilightForestMod.prefix("mock_advancement");

	public static void handle(ShowDebugAdvancementToastPacket message, IPayloadContext ctx) {
		ctx.enqueueWork(() -> ClientHandler.showToast(message));
	}

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}

	@OnlyIn(Dist.CLIENT)
	private static final class ClientHandler {
		private static void showToast(ShowDebugAdvancementToastPacket message) {
			Minecraft minecraft = Minecraft.getInstance();
			if (minecraft.level == null) {
				return;
			}
			DisplayInfo display = new DisplayInfo(message.icon(), message.title(), message.description(), Optional.empty(), message.advancementType(), true, false, false);
			Advancement mockAdvancement = new Advancement(Optional.empty(), Optional.of(display), AdvancementRewards.EMPTY, Map.of(), new AdvancementRequirements(List.of()), false);
			AdvancementHolder holder = new AdvancementHolder(MOCK_ADVANCEMENT_ID, mockAdvancement);
			minecraft.gui.toastManager().addToast(new AdvancementToast(holder));
		}
	}
}
