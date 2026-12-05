package com.example.modobozu.animals;

import com.example.modobozu.ModAttachments;
import com.example.modobozu.ModObozu;
import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.Cow;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record CowSkinSyncPayload(int entityId, int stage) implements CustomPacketPayload {
    public static final Type<CowSkinSyncPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(ModObozu.MODID, "cow_skin_sync"));

    public static final StreamCodec<ByteBuf, CowSkinSyncPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, CowSkinSyncPayload::entityId,
            ByteBufCodecs.VAR_INT, CowSkinSyncPayload::stage,
            CowSkinSyncPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handleClient(CowSkinSyncPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (Minecraft.getInstance().level != null) {
                Entity entity = Minecraft.getInstance().level.getEntity(payload.entityId());
                if (entity instanceof Cow cow) {
                    cow.setData(ModAttachments.SKIN_STAGE, payload.stage());
                }
            }
        });
    }
}