package com.floralshadow.client.gui;

import com.floralshadow.FloralShadowMod;
import com.floralshadow.core.FlowerCoreType;
import com.floralshadow.item.BlossomPouchItem;
import com.floralshadow.item.FlowerDustItem;
import com.floralshadow.menu.BlossomPouchMenu;
import com.floralshadow.registry.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/**
 * 缀花囊「手工亚麻采花香囊 · 五彩花粉袋」2× 高精动态 GUI（176×196）：
 * - 温暖手工亚麻布 + 焦糖色皮革缝线 + 顶部翡翠绿绸带束口与蝴蝶结；
 * - 左侧「五色花尘弹药清点栏」实时统计 9 格内 5 种花尘余量，悬停可看名称；
 * - 右侧「主色压花花束」随囊内存量最多的花尘动态切换花色，下方显示总收纳量；
 * - 袋内常驻按囊内真实装入花尘比例实时变色的飘散彩粉微粒！
 */
public class BlossomPouchScreen extends AbstractContainerScreen<BlossomPouchMenu> {
	private static final Identifier TEXTURE = FloralShadowMod.id("textures/gui/container/blossom_pouch.png");
	private static final int GUI_W = 176;
	private static final int GUI_H = 196;
	private static final int BOOKMARK_X = 148;
	private static final int BOOKMARK_Y = 6;

	// 左侧 5 色花尘清点栏每行 Y 起点
	private static final int TALLY_X = 13;
	private static final int TALLY_START_Y = 30;
	private static final int TALLY_ROW_H = 11;

	private final int[] dustCounts = new int[FlowerCoreType.values().length];

	public BlossomPouchScreen(BlossomPouchMenu menu, Inventory playerInventory, Component title) {
		super(menu, playerInventory, title, GUI_W, GUI_H);
	}

	@Override
	protected void init() {
		super.init();
		this.titleLabelX = (this.imageWidth - this.font.width(this.title)) / 2;
		this.titleLabelY = 10;
		this.inventoryLabelX = 9;
		this.inventoryLabelY = 103;
	}

	@Override
	protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		graphics.text(this.font, this.title, this.titleLabelX, this.titleLabelY, 0xFF54361C, false);
		graphics.text(this.font, this.playerInventoryTitle, this.inventoryLabelX, this.inventoryLabelY, 0xFF604226, false);

		// 在背包/快捷栏中受保护的缀花囊槽位右下角绘制小巧金藤锁徽
		int locked = this.menu.getLockedSlotIndex();
		if (locked >= 0 && locked < 9) {
			FloralGuiArt.drawLockedSlotBadge(graphics, 8 + locked * 18, 172);
		} else if (locked >= 9 && locked < 36) {
			int row = (locked - 9) / 9;
			int col = (locked - 9) % 9;
			FloralGuiArt.drawLockedSlotBadge(graphics, 8 + col * 18, 114 + row * 18);
		}
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		super.extractBackground(graphics, mouseX, mouseY, partialTick);
		int x = this.leftPos;
		int y = this.topPos;
		float timeSec = (System.currentTimeMillis() % 3_600_000L) / 1000.0F;

		// 1. 绘制 2× 高精手工亚麻皮革束口香囊底板
		graphics.blit(
				RenderPipelines.GUI_TEXTURED, TEXTURE,
				x - 12, y - 10,
				0.0F, 0.0F,
				200, 216,
				400, 432,
				512, 512,
				0xFFFFFFFF
		);

		// 2. 实时统计囊内 5 种花尘余量与主色花尘
		int totalDust = 0;
		FlowerCoreType dominant = null;
		int maxCount = 0;
		for (int i = 0; i < this.dustCounts.length; i++) {
			this.dustCounts[i] = 0;
		}
		SimpleContainer pouch = this.menu.getPouchContainer();
		for (int s = 0; s < BlossomPouchItem.SLOT_COUNT; s++) {
			ItemStack st = pouch.getItem(s);
			if (!st.isEmpty() && st.getItem() instanceof FlowerDustItem dustItem) {
				int idx = dustItem.getCoreType().id();
				this.dustCounts[idx] += st.getCount();
				totalDust += st.getCount();
			}
		}
		List<Integer> activeColors = new ArrayList<>(5);
		for (FlowerCoreType type : FlowerCoreType.values()) {
			int c = this.dustCounts[type.id()];
			if (c > 0) {
				activeColors.add(type == FlowerCoreType.WITHER_CURSE ? 0x6EF4FF : type.primaryColor());
				if (c > maxCount) {
					maxCount = c;
					dominant = type;
				}
			}
		}

		// 3. 袋口内部飘散随囊内真实花尘种类变色的彩色香粉星粒！
		drawScentedDustParticles(graphics, x, y, timeSec, activeColors);

		// 4. 左侧「五色花尘弹药清点栏」
		FlowerCoreType[] types = FlowerCoreType.values();
		for (int i = 0; i < types.length; i++) {
			FlowerCoreType type = types[i];
			int count = this.dustCounts[type.id()];
			int rowY = y + TALLY_START_Y + i * TALLY_ROW_H;
			boolean hasDust = count > 0;
			int badgeRgb = hasDust ? (type == FlowerCoreType.WITHER_CURSE ? 0x8A56E8 : type.primaryColor()) : 0xB8AA96;
			float badgeAlpha = hasDust ? 0.96F : 0.42F;
			float spin = hasDust ? Mth.sin(timeSec * 1.6F + i) * 0.14F : 0.0F;

			FloralGuiArt.drawCenteredWidget(
					graphics,
					x + TALLY_X + 5.0F, rowY + 4.5F,
					spin, 8.2F, 8.2F,
					0, 128, 32, 32,
					FloralGuiArt.argb(badgeAlpha, badgeRgb)
			);

			String label = hasDust ? String.valueOf(count) : "-";
			int numColor = hasDust ? (0xFF000000 | darkenText(type.primaryColor())) : 0xFFA29482;
			graphics.text(this.font, label, x + TALLY_X + 12, rowY + 1, numColor, false);
		}

		// 5. 右侧「主色压花花束」随存量最多的花尘实时变色轻摇！
		float bx = x + 143.0F;
		float by = y + 50.0F;
		float sway = Mth.sin(timeSec * 1.8F) * 0.07F;
		int bouquetPrimary = dominant != null
				? (dominant == FlowerCoreType.WITHER_CURSE ? 0x8A56E8 : dominant.primaryColor())
				: 0xF5EFE0;
		int bouquetAccent = dominant != null
				? (dominant == FlowerCoreType.WITHER_CURSE ? 0x52F6FF : dominant.glowColor())
				: 0xFFE680;

		// 4 片扇形展开的压花绿叶底托
		FloralGuiArt.drawCenteredWidget(graphics, bx - 7.5F, by + 5.0F, -0.75F + sway, 12.0F, 12.0F, 64, 0, 64, 64, 0xD85AB064);
		FloralGuiArt.drawCenteredWidget(graphics, bx + 7.5F, by + 5.0F, 0.75F + sway, 12.0F, 12.0F, 64, 0, 64, 64, 0xD85AB064);
		FloralGuiArt.drawCenteredWidget(graphics, bx - 5.0F, by - 5.5F, -0.45F + sway, 10.0F, 10.0F, 64, 0, 64, 64, 0xD878CA7A);
		FloralGuiArt.drawCenteredWidget(graphics, bx + 5.0F, by - 5.5F, 0.45F + sway, 10.0F, 10.0F, 64, 0, 64, 64, 0xD878CA7A);
		// 3 朵错落盛开的压花束（左、右小花 + 中央主花）
		FloralGuiArt.drawCenteredWidget(graphics, bx - 5.5F, by + 2.0F, -0.25F + sway, 10.5F, 10.5F, 0, 128, 32, 32, FloralGuiArt.argb(0.92F, bouquetAccent));
		FloralGuiArt.drawCenteredWidget(graphics, bx + 5.5F, by + 2.0F, 0.25F + sway, 10.5F, 10.5F, 0, 128, 32, 32, FloralGuiArt.argb(0.92F, bouquetAccent));
		FloralGuiArt.drawCenteredWidget(graphics, bx, by - 3.0F, sway, 13.5F, 13.5F, 0, 128, 32, 32, FloralGuiArt.argb(0.98F, bouquetPrimary));

		// 右下角缝线总收纳量铭牌
		Component totalText = totalDust > 0
				? Component.translatable("gui.floral_shadow.pouch.total_short", totalDust)
				: Component.translatable("gui.floral_shadow.pouch.empty_short");
		int tw = this.font.width(totalText);
		graphics.text(this.font, totalText, x + 143 - tw / 2, y + 75, totalDust > 0 ? 0xFF563B20 : 0xFF8C7B68, false);

		// 6. 右上角悬停「缀花囊小贴士」嫩叶书签
		FloralGuiArt.drawGuideBookmark(graphics, x + BOOKMARK_X, y + BOOKMARK_Y, isGuideHovered(mouseX, mouseY), timeSec);
	}

	private void drawScentedDustParticles(
			GuiGraphicsExtractor graphics, int x, int y, float timeSec, List<Integer> activeColors
	) {
		graphics.enableScissor(x + 10, y + 22, x + 166, y + 94);
		int count = activeColors.isEmpty() ? 5 : 10;
		for (int i = 0; i < count; i++) {
			float period = 5.4F + (i % 4) * 1.4F;
			float phase = ((timeSec + i * 1.31F) % period) / period;
			float fade = Mth.sin(phase * (float) Math.PI);
			if (fade <= 0.03F) continue;

			float px = x + 18.0F + ((i * 23) % 140) + Mth.sin(timeSec * 1.1F + i * 1.7F) * 6.5F;
			float py = y + 90.0F - phase * 66.0F;
			int rgb = activeColors.isEmpty() ? 0xFFF4D4 : activeColors.get(i % activeColors.size());
			float alpha = fade * (activeColors.isEmpty() ? 0.30F : 0.44F);

			if (i % 3 == 0 && !activeColors.isEmpty()) {
				FloralGuiArt.drawCenteredWidget(graphics, px, py, timeSec * 0.7F + i, 5.2F, 5.2F, 0, 0, 64, 64, FloralGuiArt.argb(alpha, rgb));
			} else {
				float sz = 4.6F + 1.8F * Mth.sin(timeSec * 3.4F + i);
				FloralGuiArt.drawCenteredWidget(graphics, px, py, timeSec * 0.5F, sz, sz, 64, 64, 64, 64, FloralGuiArt.argb(alpha, rgb));
			}
		}
		graphics.disableScissor();
	}

	@Override
	protected void extractTooltip(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		super.extractTooltip(graphics, mouseX, mouseY);
		if (!this.menu.getCarried().isEmpty()) {
			return;
		}
		if (isGuideHovered(mouseX, mouseY)) {
			List<Component> lines = List.of(
					Component.translatable("gui.floral_shadow.pouch.guide.title").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD),
					Component.translatable("gui.floral_shadow.pouch.guide.feed").withStyle(ChatFormatting.GREEN),
					Component.translatable("gui.floral_shadow.pouch.guide.priority").withStyle(ChatFormatting.AQUA),
					Component.translatable("gui.floral_shadow.pouch.guide.tally").withStyle(ChatFormatting.GRAY)
			);
			graphics.setComponentTooltipForNextFrame(this.font, lines, mouseX, mouseY);
			return;
		}
		// 鼠标移到左侧某一行花尘计数时，显示该花尘完整名称与当前余量！
		int relX = mouseX - this.leftPos;
		int relY = mouseY - this.topPos;
		if (relX >= TALLY_X && relX <= TALLY_X + 40 && relY >= TALLY_START_Y && relY < TALLY_START_Y + 5 * TALLY_ROW_H) {
			int idx = (relY - TALLY_START_Y) / TALLY_ROW_H;
			FlowerCoreType[] types = FlowerCoreType.values();
			if (idx >= 0 && idx < types.length) {
				FlowerCoreType type = types[idx];
				Component dustName = ModItems.getDust(type).getDefaultInstance().getHoverName();
				int count = this.dustCounts[type.id()];
				Component line = dustName.copy().withColor(type.primaryColor())
						.append(Component.literal(" ×" + count).withStyle(count > 0 ? ChatFormatting.WHITE : ChatFormatting.DARK_GRAY));
				graphics.setComponentTooltipForNextFrame(this.font, List.of(line), mouseX, mouseY);
			}
		}
	}

	private boolean isGuideHovered(int mouseX, int mouseY) {
		int gx = this.leftPos + BOOKMARK_X;
		int gy = this.topPos + BOOKMARK_Y;
		return mouseX >= gx && mouseX <= gx + 16 && mouseY >= gy && mouseY <= gy + 16;
	}

	private static int darkenText(int rgb) {
		int r = (int) (((rgb >> 16) & 0xFF) * 0.72F);
		int g = (int) (((rgb >> 8) & 0xFF) * 0.72F);
		int b = (int) ((rgb & 0xFF) * 0.72F);
		return (r << 16) | (g << 8) | b;
	}
}
