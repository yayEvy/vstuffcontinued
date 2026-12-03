package dev.flarelog.vstuff.content.ropes.editor;

import dev.jcm.arbor.components.base.DynamicUIComponent;
import dev.jcm.arbor.components.base.UIComponent;
import dev.jcm.arbor.components.interactable.ListView;
import dev.jcm.arbor.components.utils.Sized;
import dev.jcm.arbor.components.utils.WidgetWrapper;
import dev.jcm.arbor.layout.Layout;
import dev.jcm.arbor.layout.LayoutSetting;
import dev.jcm.arbor.theme.Theme;
import dev.jcm.arbor.utils.Size;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;

public final class MultilineTextField extends DynamicUIComponent {

    private final List<String> lines;
    private final Consumer<String> onTextChanged;

    public MultilineTextField(String initialText, Consumer<String> onTextChanged) {
        this.lines = new ArrayList<>(Arrays.asList(initialText.split("\n", -1)));
        this.onTextChanged = onTextChanged;
    }

    @Override
    public UIComponent build(Layout layout, Theme theme) {
        List<UIComponent> lineComponents = new ArrayList<>();

        for (int i = 0; i < lines.size(); i++) {
            MultilineEditBox lineBox = getLineBox(i);

            lineComponents.add(
                    new Sized(
                            Size.staticSize(layout.getWidth() - 10, 18),
                            new WidgetWrapper(lineBox)
                    )
            );
        }

        return new ListView.Builder()
                .withSpacing(2)
                .withAlignment(LayoutSetting.START)
                .build(lineComponents);
    }

    private @NotNull MultilineEditBox getLineBox(int i) {
        final int index = i;

        // Custom EditBox that listens for the Enter key
        MultilineEditBox lineBox = new MultilineEditBox(
                Minecraft.getInstance().font,
                0, 0, 0, 18,
                Component.empty(),
                () -> insertNewLine(index)
        );

        lineBox.setValue(lines.get(index));
        lineBox.setMaxLength(512);
        lineBox.setResponder(text -> {
            lines.set(index, text);
            if (onTextChanged != null) {
                onTextChanged.accept(String.join("\n", lines));
            }
        });
        return lineBox;
    }

    private void insertNewLine(int currentIndex) {
        // Insert an empty line right below the current one and trigger a UI rebuild
        lines.add(currentIndex + 1, "");
        rebuild();
    }

    private static class MultilineEditBox extends EditBox {
        private final Runnable onEnter;

        public MultilineEditBox(net.minecraft.client.gui.Font font, int x, int y, int width, int height, Component message, Runnable onEnter) {
            super(font, x, y, width, height, message);
            this.onEnter = onEnter;
        }

        @Override
        public boolean keyPressed(int pKeyCode, int pScanCode, int pModifiers) {
            // Key codes 257 (Enter) and 335 (Numpad Enter)
            if (pKeyCode == 257 || pKeyCode == 335) {
                if (onEnter != null) {
                    onEnter.run();
                    return true;
                }
            }
            return super.keyPressed(pKeyCode, pScanCode, pModifiers);
        }
    }
}