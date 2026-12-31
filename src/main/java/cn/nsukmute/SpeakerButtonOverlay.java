package cn.nsukmute;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.sounds.SoundEvents;
import net.neoforged.neoforge.client.event.ScreenEvent;

/**
 * 在 NSUK 配置选择界面标题栏右侧画一个小喇叭按钮，点按切换 NPC 静音。
 * 不依赖 NSUK 或 LDLib2 的类，只按界面标题翻译键识别。
 */
final class SpeakerButtonOverlay {
    private static final String CONFIG_TITLE_KEY = "gui.simukraft.config.title";
    private static final int BUTTON_SIZE = 20;

    // NSUK 配置窗口尺寸：首选 280x320、最小 220x220、居中，标题栏高 40。
    private static final int WINDOW_PREFERRED_WIDTH = 280;
    private static final int WINDOW_PREFERRED_HEIGHT = 320;
    private static final int WINDOW_MIN_WIDTH = 220;
    private static final int WINDOW_MIN_HEIGHT = 220;

    private static final int BUTTON_BG = 0xFF3A5A6A;
    private static final int BUTTON_HOVER = 0xFF4A7A8A;
    private static final int BORDER = 0xFF4A90A4;
    private static final int BORDER_HOVER = 0xFF88CCFF;
    private static final int ICON = 0xFFFFFFFF;
    private static final int ICON_MUTED_X = 0xFFFF5555;

    private SpeakerButtonOverlay() {
    }

    static void onRender(ScreenEvent.Render.Post event) {
        Screen screen = event.getScreen();
        if (!isConfigScreen(screen)) {
            return;
        }
        GuiGraphics graphics = event.getGuiGraphics();
        int x = buttonX(screen);
        int y = buttonY(screen);
        boolean hovered = isInside(event.getMouseX(), event.getMouseY(), x, y);

        graphics.fill(x, y, x + BUTTON_SIZE, y + BUTTON_SIZE, hovered ? BUTTON_HOVER : BUTTON_BG);
        int border = hovered ? BORDER_HOVER : BORDER;
        graphics.fill(x, y, x + BUTTON_SIZE, y + 1, border);
        graphics.fill(x, y + BUTTON_SIZE - 1, x + BUTTON_SIZE, y + BUTTON_SIZE, border);
        graphics.fill(x, y, x + 1, y + BUTTON_SIZE, border);
        graphics.fill(x + BUTTON_SIZE - 1, y, x + BUTTON_SIZE, y + BUTTON_SIZE, border);

        drawSpeaker(graphics, x, y);
        if (MuteState.isMuted()) {
            drawLine(graphics, x + 12, y + 6, x + 17, y + 13, ICON_MUTED_X);
            drawLine(graphics, x + 12, y + 13, x + 17, y + 6, ICON_MUTED_X);
        } else {
            drawWaves(graphics, x, y);
        }

        if (hovered) {
            Component tooltip = Component.translatable(
                    MuteState.isMuted() ? "nsukmute.tooltip.muted" : "nsukmute.tooltip.unmuted");
            graphics.renderTooltip(Minecraft.getInstance().font, tooltip, event.getMouseX(), event.getMouseY());
        }
    }

    static void onMousePressed(ScreenEvent.MouseButtonPressed.Pre event) {
        if (event.getButton() != 0) {
            return;
        }
        Screen screen = event.getScreen();
        if (!isConfigScreen(screen)) {
            return;
        }
        if (!isInside(event.getMouseX(), event.getMouseY(), buttonX(screen), buttonY(screen))) {
            return;
        }
        MuteState.toggle();
        Minecraft.getInstance().getSoundManager()
                .play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
        event.setCanceled(true);
    }

    private static boolean isConfigScreen(Screen screen) {
        return screen != null
                && screen.getTitle() != null
                && screen.getTitle().getContents() instanceof TranslatableContents contents
                && CONFIG_TITLE_KEY.equals(contents.getKey());
    }

    private static int buttonX(Screen screen) {
        int windowWidth = scaledDimension(WINDOW_PREFERRED_WIDTH, WINDOW_MIN_WIDTH, screen.width);
        int windowLeft = (screen.width - windowWidth) / 2;
        return windowLeft + windowWidth - 26;
    }

    private static int buttonY(Screen screen) {
        int windowHeight = scaledDimension(WINDOW_PREFERRED_HEIGHT, WINDOW_MIN_HEIGHT, screen.height);
        int windowTop = (screen.height - windowHeight) / 2;
        return windowTop + 10;
    }

    // 与 NSUK 配置窗口相同的尺寸算法，保证按钮贴在窗口右上角内侧。
    private static int scaledDimension(int preferred, int min, int screenDimension) {
        int available = Math.max(1, screenDimension - 20);
        int boundedMin = Math.min(Math.max(1, min), available);
        return Math.max(boundedMin, Math.min(preferred, available));
    }

    private static boolean isInside(double mouseX, double mouseY, int x, int y) {
        return mouseX >= x && mouseX < x + BUTTON_SIZE
                && mouseY >= y && mouseY < y + BUTTON_SIZE;
    }

    // 喇叭本体：左侧小方块加向右张开的锥体。
    private static void drawSpeaker(GuiGraphics graphics, int x, int y) {
        graphics.fill(x + 4, y + 8, x + 7, y + 12, ICON);
        graphics.fill(x + 7, y + 7, x + 8, y + 13, ICON);
        graphics.fill(x + 8, y + 6, x + 9, y + 14, ICON);
        graphics.fill(x + 9, y + 5, x + 11, y + 15, ICON);
    }

    // 未静音时的两道声波弧线。
    private static void drawWaves(GuiGraphics graphics, int x, int y) {
        int[][] wave1 = {{13, 8}, {14, 9}, {14, 10}, {14, 11}, {13, 12}};
        int[][] wave2 = {{15, 6}, {16, 7}, {17, 8}, {17, 9}, {17, 10}, {17, 11}, {17, 12}, {16, 13}, {15, 14}};
        for (int[] pixel : wave1) {
            graphics.fill(x + pixel[0], y + pixel[1], x + pixel[0] + 1, y + pixel[1] + 1, ICON);
        }
        for (int[] pixel : wave2) {
            graphics.fill(x + pixel[0], y + pixel[1], x + pixel[0] + 1, y + pixel[1] + 1, ICON);
        }
    }

    // 2 像素宽的斜线，用于静音状态的 X。
    private static void drawLine(GuiGraphics graphics, int x1, int y1, int x2, int y2, int color) {
        int steps = Math.max(Math.abs(x2 - x1), Math.abs(y2 - y1));
        for (int i = 0; i <= steps; i++) {
            int px = x1 + Math.round((x2 - x1) * (float) i / steps);
            int py = y1 + Math.round((y2 - y1) * (float) i / steps);
            graphics.fill(px, py, px + 2, py + 1, color);
        }
    }
}
