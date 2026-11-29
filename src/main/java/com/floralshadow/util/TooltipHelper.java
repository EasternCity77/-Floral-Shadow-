package com.floralshadow.util;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;

import java.util.function.Consumer;

/**
 * Tooltip 自动换行工具：按中英文视觉宽度（中文/全角记 2 单位，ASCII 记 1 单位）自动折行，
 * 完整保留原文本样式与配色，避免超长单行描述撑爆屏幕。
 */
public final class TooltipHelper {
	/**
	 * 默认单行最大显示宽度：36 单位（约 18 个汉字或 36 个英文字符）。
	 */
	public static final int DEFAULT_MAX_WIDTH = 36;

	private TooltipHelper() {}

	public static void addWrapped(Consumer<Component> tooltipAdder, Component text) {
		addWrapped(tooltipAdder, text, DEFAULT_MAX_WIDTH);
	}

	public static void addWrapped(Consumer<Component> tooltipAdder, Component text, int maxWidth) {
		String raw = text.getString();
		Style style = text.getStyle();
		if (raw.isEmpty()) {
			tooltipAdder.accept(text);
			return;
		}

		// 支持显式换行符，再逐段按宽度折行
		for (String paragraph : raw.split("\n", -1)) {
			wrapParagraph(tooltipAdder, paragraph, style, maxWidth);
		}
	}

	private static void wrapParagraph(Consumer<Component> tooltipAdder, String text, Style style, int maxWidth) {
		if (visualWidth(text) <= maxWidth) {
			tooltipAdder.accept(Component.literal(text).withStyle(style));
			return;
		}

		StringBuilder current = new StringBuilder();
		int currentWidth = 0;
		int len = text.length();
		int i = 0;

		while (i < len) {
			char c = text.charAt(i);

			// 英文/数字连续单词尽量不拆断
			if (isAsciiWordChar(c)) {
				int start = i;
				int wordWidth = 0;
				while (i < len && isAsciiWordChar(text.charAt(i))) {
					wordWidth += charWidth(text.charAt(i));
					i++;
				}
				String word = text.substring(start, i);
				if (currentWidth > 0 && currentWidth + wordWidth > maxWidth) {
					tooltipAdder.accept(Component.literal(current.toString().stripTrailing()).withStyle(style));
					current.setLength(0);
					currentWidth = 0;
				}
				current.append(word);
				currentWidth += wordWidth;
				continue;
			}

			int w = charWidth(c);
			// 行首跳过普通空格
			if (currentWidth == 0 && c == ' ') {
				i++;
				continue;
			}

			// 避免把右括号/句号/逗号孤立推到下一行首
			if (currentWidth + w > maxWidth && !isLineEndPunctuation(c)) {
				tooltipAdder.accept(Component.literal(current.toString().stripTrailing()).withStyle(style));
				current.setLength(0);
				currentWidth = 0;
				if (c == ' ') {
					i++;
					continue;
				}
			}

			current.append(c);
			currentWidth += w;
			i++;
		}

		if (!current.isEmpty()) {
			tooltipAdder.accept(Component.literal(current.toString().stripTrailing()).withStyle(style));
		}
	}

	private static int visualWidth(String s) {
		int total = 0;
		for (int i = 0; i < s.length(); i++) {
			total += charWidth(s.charAt(i));
		}
		return total;
	}

	private static int charWidth(char c) {
		return c <= 0x007F ? 1 : 2;
	}

	private static boolean isAsciiWordChar(char c) {
		return (c >= 'A' && c <= 'Z')
				|| (c >= 'a' && c <= 'z')
				|| (c >= '0' && c <= '9')
				|| c == '_' || c == '%' || c == '.' || c == '+' || c == '-';
	}

	private static boolean isLineEndPunctuation(char c) {
		return c == '，' || c == '。' || c == '、' || c == '！' || c == '？'
				|| c == '）' || c == '】' || c == '》' || c == '：'
				|| c == ',' || c == '.' || c == ')' || c == '!' || c == '?';
	}
}
