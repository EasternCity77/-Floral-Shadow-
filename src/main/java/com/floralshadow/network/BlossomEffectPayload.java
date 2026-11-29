package com.floralshadow.network;

import com.floralshadow.FloralShadowMod;
import com.floralshadow.core.FlowerCoreType;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.util.ByIdMap;

import java.util.function.IntFunction;

/**
 * S2C 特效广播数据包：由服务端广播至追踪/附近所有客户端，保证单人与多人联机特效完全同步。
 */
public record BlossomEffectPayload(
		EffectKind kind,
		FlowerCoreType coreType,
		double x,
		double y,
		double z
) implements CustomPacketPayload {
	public static final CustomPacketPayload.Type<BlossomEffectPayload> TYPE =
			new CustomPacketPayload.Type<>(FloralShadowMod.id("blossom_effect"));

	public static final StreamCodec<ByteBuf, BlossomEffectPayload> STREAM_CODEC = StreamCodec.composite(
			EffectKind.STREAM_CODEC, BlossomEffectPayload::kind,
			FlowerCoreType.STREAM_CODEC, BlossomEffectPayload::coreType,
			ByteBufCodecs.DOUBLE, BlossomEffectPayload::x,
			ByteBufCodecs.DOUBLE, BlossomEffectPayload::y,
			ByteBufCodecs.DOUBLE, BlossomEffectPayload::z,
			BlossomEffectPayload::new
	);

	@Override
	public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}

	public enum EffectKind {
		FULL_CHARGE(0),
		ARROW_HIT(1),
		ARROW_CRIT_HIT(2),
		CORE_DEPLETED(3);

		public static final IntFunction<EffectKind> BY_ID = ByIdMap.continuous(
				EffectKind::id, values(), ByIdMap.OutOfBoundsStrategy.ZERO
		);
		public static final StreamCodec<ByteBuf, EffectKind> STREAM_CODEC =
				ByteBufCodecs.idMapper(BY_ID, EffectKind::id);

		private final int id;

		EffectKind(int id) {
			this.id = id;
		}

		public int id() {
			return this.id;
		}
	}
}
