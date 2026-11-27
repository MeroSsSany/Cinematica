package dev.merosssany.cinematica.networking.packet;

import dev.merosssany.cinematica.core.Cinematica;
import dev.merosssany.cinematica.core.data.CinematicaAsset;
import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

public record OpenScenePacket(
        String name,
        String settings
) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<OpenScenePacket> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(Cinematica.MODID, "open_scene"));
    
    public static final StreamCodec<FriendlyByteBuf, OpenScenePacket> CODEC =
    StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, OpenScenePacket::name,
            ByteBufCodecs.STRING_UTF8, OpenScenePacket::settings,
            OpenScenePacket::new
    );
    
    public OpenScenePacket(String loader, CinematicaAsset asset) {
        this(loader, Cinematica.getGsonBuilder().create().toJson(asset));
    }
    
    public void handle(IPayloadContext context) {
        context.enqueueWork(() -> {
            Minecraft.getInstance().setScreen(Cinematica.getSceneRegistry().get(name).open(settings));
        });
    }
    
    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
