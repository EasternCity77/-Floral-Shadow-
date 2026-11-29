package com.floralshadow.network;

import com.floralshadow.FloralShadowMod;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * C2S 网络包：客户端按下核心插槽快捷键（默认 G）时通知服务端打开落芳弓核心槽 GUI。
 */
public record OpenBowCoreGuiPayload() implements CustomPacketPayload {
	public static final CustomPacketPayload.Type<OpenBowCoreGuiPayload> TYPE =
			new CustomPacketPayload.Type<>(FloralShadowMod.id("open_bow_core_gui"));

	public static final StreamCodec<ByteBuf, OpenBowCoreGuiPayload> STREAM_CODEC =
			StreamCodec.unit(new OpenBowCoreGuiPayload());

	@Override
	public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
