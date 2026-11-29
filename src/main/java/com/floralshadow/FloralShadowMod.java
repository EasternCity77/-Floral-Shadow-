package com.floralshadow;

import com.floralshadow.core.FlowerCoreType;
import com.floralshadow.entity.BlossomArrowEntity;
import com.floralshadow.entity.SummonedMinionEntity;
import com.floralshadow.item.FallingBlossomBowItem;
import com.floralshadow.network.ModNetworking;
import com.floralshadow.registry.ModBlockEntities;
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
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalEntityTypeTags;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 《花弓箭影》主入口（通用/服务端安全，严禁直接引用客户端渲染类）。
 */
public class FloralShadowMod implements ModInitializer {
	public static final String MOD_ID = "floral_shadow";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	private static final Item[] BOUNTY_FLOWERS = {
			Items.POPPY, Items.DANDELION, Items.BLUE_ORCHID, Items.ALLIUM,
			Items.AZURE_BLUET, Items.OXEYE_DAISY, Items.CORNFLOWER,
			Items.LILY_OF_THE_VALLEY, Items.SUNFLOWER, Items.ROSE_BUSH
	};

	@Override
	public void onInitialize() {
		ModDataComponents.initialize();
		ModMobEffects.initialize();
		ModBlocks.initialize();
		ModBlockEntities.initialize();
		ModItems.initialize();
		ModEntities.initialize();
		ModMenus.initialize();
		ModCreativeTabs.initialize();
		ModNetworking.initialize();

		// 生物死亡事件监听：红棘心击杀暴击成长、幽兰魄赏金落花、枯荣咒亡者复苏
		ServerLivingEntityEvents.AFTER_DEATH.register((victim, damageSource) -> {
			if (!(victim.level() instanceof ServerLevel serverLevel)) {
				return;
			}

			boolean isBoss = victim.is(ConventionalEntityTypeTags.BOSSES);

			// 1. 幽兰魄「赏金标记」：非 Boss 目标带标记死亡时额外掉落 1~2 朵随机原版花
			if (!isBoss && victim.hasEffect(ModMobEffects.BOUNTY_MARK)) {
				int count = 1 + serverLevel.getRandom().nextInt(2);
				for (int i = 0; i < count; i++) {
					Item flower = BOUNTY_FLOWERS[serverLevel.getRandom().nextInt(BOUNTY_FLOWERS.length)];
					serverLevel.addFreshEntity(new ItemEntity(
							serverLevel, victim.getX(), victim.getY() + 0.3, victim.getZ(), new ItemStack(flower)
					));
				}
			}

			if (damageSource.getEntity() instanceof ServerPlayer killer) {
				BlossomArrowEntity arrow = damageSource.getDirectEntity() instanceof BlossomArrowEntity a ? a : null;
				boolean killedByBleeding = damageSource.is(ModDamageTypes.BLEEDING);

				// 2. 红棘心击杀暴击成长
				if ((arrow != null && arrow.getCoreType() == FlowerCoreType.REDTHORN) || killedByBleeding) {
					FallingBlossomBowItem.recordRedthornKill(killer);
				}

				// 3. 枯荣咒「亡者复苏」：击杀非亡灵非 Boss 生物时召唤专属小僵尸（上限 2 只，存在 30 秒）
				boolean witherKill = (arrow != null && arrow.getCoreType() == FlowerCoreType.WITHER_CURSE)
						|| isHoldingActiveCore(killer, FlowerCoreType.WITHER_CURSE);
				if (witherKill && !isBoss && !victim.is(EntityTypeTags.UNDEAD) && !(victim instanceof SummonedMinionEntity)) {
					SummonedMinionEntity.spawnForOwner(serverLevel, killer, victim.getX(), victim.getY(), victim.getZ());
				}
			}
		});

		LOGGER.info("花弓箭影 (Floral Shadow) 通用模块初始化完成！");
	}

	private static boolean isHoldingActiveCore(ServerPlayer player, FlowerCoreType target) {
		ItemStack main = player.getMainHandItem();
		if (main.getItem() instanceof FallingBlossomBowItem
				&& FallingBlossomBowItem.getActiveCoreType(main) == target) {
			return true;
		}
		ItemStack off = player.getOffhandItem();
		return off.getItem() instanceof FallingBlossomBowItem
				&& FallingBlossomBowItem.getActiveCoreType(off) == target;
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
