package com.floralshadow;

import com.floralshadow.entity.BlossomArrowEntity;
import com.floralshadow.item.FallingBlossomBowItem;
import com.floralshadow.network.ModNetworking;
import com.floralshadow.registry.ModBlocks;
import com.floralshadow.registry.ModCreativeTabs;
import com.floralshadow.registry.ModDamageTypes;
import com.floralshadow.registry.ModDataComponents;
import com.floralshadow.registry.ModEntities;
import com.floralshadow.registry.ModItems;
import com.floralshadow.registry.ModMenus;
import com.floralshadow.registry.ModMobEffects;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 《花弓箭影》主入口（通用/服务端安全，严禁直接引用客户端渲染类）。
 */
public class FloralShadowMod implements ModInitializer {
	public static final String MOD_ID = "floral_shadow";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		// 按依赖顺序初始化各注册表与网络
		ModDataComponents.initialize();
		ModMobEffects.initialize();
		ModBlocks.initialize();
		ModItems.initialize();
		ModEntities.initialize();
		ModMenus.initialize();
		ModCreativeTabs.initialize();
		ModNetworking.initialize();

		// 击杀事件监听：红棘心箭矢或红棘流血击杀生物时累计暴击成长
		ServerLivingEntityEvents.AFTER_DEATH.register((victim, damageSource) -> {
			if (damageSource.getEntity() instanceof ServerPlayer killer) {
				boolean killedByBlossomArrow = damageSource.getDirectEntity() instanceof BlossomArrowEntity;
				boolean killedByBleeding = damageSource.is(ModDamageTypes.BLEEDING);
				if (killedByBlossomArrow || killedByBleeding) {
					FallingBlossomBowItem.recordRedthornKill(killer);
				}
			}
		});

		LOGGER.info("花弓箭影 (Floral Shadow) 通用模块初始化完成！");
	}

	/**
	 * 统一构造本模组的资源标识符（Minecraft 26.3 原生 Identifier）。
	 */
	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
