package me.steven.indrev;

import io.github.cottonmc.cotton.gui.client.BackgroundPainter;
import io.github.cottonmc.cotton.gui.client.LibGui;
import io.github.cottonmc.cotton.gui.client.ScreenDrawing;
import io.github.cottonmc.cotton.gui.widget.WLabel;
import io.github.cottonmc.cotton.gui.widget.WWidget;
import io.github.cottonmc.cotton.gui.widget.data.HorizontalAlignment;
import io.github.cottonmc.cotton.gui.widget.icon.Icon;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public class WCustomTabPanelClient {
    public static void playClickSound() {
        MinecraftClient.getInstance().getSoundManager().play(PositionedSoundInstance.master(SoundEvents.UI_BUTTON_CLICK, 1.0F));
    }

    public static void paintTab(WWidget tab, MatrixStack matrices, int x, int y, int mouseX, int mouseY, boolean selected, boolean focused, int width, int height, WCustomTabPanel.Tab data, int TAB_WIDTH, int ICON_SIZE, int TAB_PADDING) {
        TextRenderer renderer = MinecraftClient.getInstance().textRenderer;
        Text title = data.getTitle();
        Icon icon = data.getIcon();

        if (title != null) {
            int newWidth = TAB_WIDTH + renderer.getWidth(title);
            if (icon == null) newWidth = Math.max(TAB_WIDTH, newWidth - ICON_SIZE);

            if (width != newWidth) {
                tab.setSize(newWidth, height);
                tab.getParent().layout();
            }
        }

        (selected ? Painters.SELECTED_TAB : Painters.UNSELECTED_TAB).paintBackground(matrices, x, y, tab);
        if (focused) {
            (selected ? Painters.SELECTED_TAB_FOCUS_BORDER : Painters.UNSELECTED_TAB_FOCUS_BORDER).paintBackground(matrices, x, y, tab);
        }

        int iconX = 6;

        if (title != null) {
            int titleX = (icon != null) ? iconX + ICON_SIZE + 1 : 0;
            int titleY = (height - TAB_PADDING - renderer.fontHeight) / 2 + 1;
            int textWidth = (icon != null) ? tab.getWidth() - iconX - ICON_SIZE : tab.getWidth();
            HorizontalAlignment align = (icon != null) ? HorizontalAlignment.LEFT : HorizontalAlignment.CENTER;

            int color;
            if (LibGui.isDarkMode()) {
                color = WLabel.DEFAULT_DARKMODE_TEXT_COLOR;
            } else {
                color = selected ? WLabel.DEFAULT_TEXT_COLOR : 0xEEEEEE;
            }

            ScreenDrawing.drawString(matrices, title.asOrderedText(), align, x + titleX, y + titleY, textWidth, color);
        }

        if (icon != null) {
            icon.paint(matrices, x + iconX, (y + (height - TAB_PADDING - ICON_SIZE) / 2) + 1, ICON_SIZE);
        }
    }

    static final class Painters {
        static final BackgroundPainter SELECTED_TAB = BackgroundPainter.createLightDarkVariants(
                BackgroundPainter.createNinePatch(new Identifier("indrev", "textures/gui/selected_light.png")).setTopPadding(2),
                BackgroundPainter.createNinePatch(new Identifier("libgui", "textures/widget/tab/selected_dark.png")).setTopPadding(2)
        );

        static final BackgroundPainter UNSELECTED_TAB = BackgroundPainter.createLightDarkVariants(
                BackgroundPainter.createNinePatch(new Identifier("indrev", "textures/gui/unselected_light.png")),
                BackgroundPainter.createNinePatch(new Identifier("libgui", "textures/widget/tab/unselected_dark.png"))
        );

        static final BackgroundPainter SELECTED_TAB_FOCUS_BORDER = BackgroundPainter.createNinePatch(new Identifier("libgui", "textures/widget/tab/focus.png")).setTopPadding(2);
        static final BackgroundPainter UNSELECTED_TAB_FOCUS_BORDER = BackgroundPainter.createNinePatch(new Identifier("libgui", "textures/widget/tab/focus.png"));
    }
}
