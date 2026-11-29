package com.floralshadow.network;

import com.floralshadow.core.FlowerCoreType;
import com.floralshadow.item.FallingBlossomBowItem;
import com.floralshadow.menu.BowCoreMenu;
import net.fabricmc.fabric.api.menu.v1.ExtendedMenuProvider;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/**
 * 模组网络通道注册与服务端接收器。
 */
public final class ModNetworking {
	private ModNetworking() {}

	public static void initialize() {
		// 注册 C2S 与 S2C 负载类型
		PayloadTypeRegistry.serverboundPlay().register(OpenBowCoreGuiPayload.TYPE, OpenBowCoreGuiPayload.STREAM_CODEC);
		PayloadTypeRegistry.clientboundPlay().register(BlossomEffectPayload.TYPE, BlossomEffectPayload.STREAM_CODEC);

		// 服务端接收：玩家主手持落芳弓按 G 键请求打开核心槽 GUI
		ServerPlayNetworking.registerGlobalReceiver(OpenBowCoreGuiPayload.TYPE, (payload, context) -> {
			ServerPlayer player = context.player();
			context.server().execute(() -> {
				ItemStack mainHand = player.getMainHandItem();
				if (!(mainHand.getItem() instanceof FallingBlossomBowItem)) {
					return;
				}
				int selectedSlot = player.getInventory().getSelectedSlot();
				player.openMenu(new ExtendedMenuProvider<Integer>() {
					@Override
					public Integer getScreenOpeningData(ServerPlayer serverPlayer) {
						return selectedSlot;
					}

					@Override
					public Component getDisplayName() {
						return Component.translatable("container.floral_shadow.bow_core");
					}

					@Override
					public AbstractContainerMenu createMenu(int syncId, Inventory playerInv, Player p) {
						return new BowCoreMenu(syncId, playerInv, selectedSlot);
					}
				});
			});
		});
	}

	/**
	 * 向附近 64 格内的玩家广播无方向客户端视觉/粒子特效。
	 */
	public static void broadcastEffect(
			ServerLevel level,
			BlossomEffectPayload.EffectKind kind,
			FlowerCoreType coreType,
			Vec3 pos
	) {
		broadcastDirectionalEffect(level, kind, coreType, pos, Vec3.ZERO);
	}

	/**
	 * 向附近 64 格内的玩家广播带朝向的客户端特效（如沿瞄准轴线展开的满蓄螺旋风洞）。
	 */
	public static void broadcastDirectionalEffect(
			ServerLevel level,
			BlossomEffectPayload.EffectKind kind,
			FlowerCoreType coreType,
			Vec3 pos,
			Vec3 direction
	) {
		BlossomEffectPayload payload = new BlossomEffectPayload(kind, coreType, pos, direction);
		for (ServerPlayer watcher : PlayerLookup.around(level, pos, 64.0)) {
			ServerPlayNetworking.send(watcher, payload);
		}
	}
}
