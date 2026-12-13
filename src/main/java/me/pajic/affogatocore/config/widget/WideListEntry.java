package me.pajic.affogatocore.config.widget;

import me.fzzyhmstrs.fzzy_config.entry.Entry;
import me.fzzyhmstrs.fzzy_config.screen.widget.DynamicListWidget;
import me.fzzyhmstrs.fzzy_config.screen.widget.TextureIds;
import me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomButtonWidget;
import me.fzzyhmstrs.fzzy_config.util.Translatable;
import me.fzzyhmstrs.fzzy_config.validation.misc.ChoiceValidator;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Consumer;

public class WideListEntry<T> extends DynamicListWidget.Entry {

    private static final int HEIGHT = 20;
    private static final int BUTTON_SIZE = 20;
    private static final int GAP = 2;

    private final @Nullable Entry<T, ?> entry;
    private final @Nullable AbstractWidget entryWidget;
    private final CustomButtonWidget button;

    private WideListEntry(DynamicListWidget parent, String scope, @Nullable Entry<T, ?> entry, CustomButtonWidget button) {
        super(
                parent,
                Translatable.createScopedResult(scope, Component.empty()),
                new DynamicListWidget.Scope(scope, "", List.of()),
                DynamicListWidget.Visibility.VISIBLE
        );
        this.entry = entry;
        this.entryWidget = entry == null ? null : entry.widgetAndTooltipEntry(ChoiceValidator.Companion.any());
        this.button = button;
    }

    @SuppressWarnings("unchecked")
    public static <T> WideListEntry<T> existing(DynamicListWidget parent, String scope, Entry<T, ?> entry, Consumer<WideListEntry<T>> onDelete) {
        WideListEntry<T>[] self = new WideListEntry[1];
        CustomButtonWidget delete = CustomButtonWidget.Companion.builder(_ -> onDelete.accept(self[0]))
                .textures(TextureIds.INSTANCE.getDELETE(), TextureIds.INSTANCE.getDELETE_INACTIVE(), TextureIds.INSTANCE.getDELETE_HIGHLIGHTED())
                .tooltip(TextureIds.INSTANCE.getDELETE_LANG())
                .size(BUTTON_SIZE, BUTTON_SIZE)
                .build();
        self[0] = new WideListEntry<>(parent, scope, entry, delete);
        return self[0];
    }

    @SuppressWarnings("unchecked")
    public static <T> WideListEntry<T> adder(DynamicListWidget parent, String scope, Consumer<WideListEntry<T>> onAdd) {
        WideListEntry<T>[] self = new WideListEntry[1];
        CustomButtonWidget add = CustomButtonWidget.Companion.builder(_ -> onAdd.accept(self[0]))
                .textures(TextureIds.INSTANCE.getADD(), TextureIds.INSTANCE.getADD_INACTIVE(), TextureIds.INSTANCE.getADD_HIGHLIGHTED())
                .tooltip(TextureIds.INSTANCE.getADD_LANG())
                .size(BUTTON_SIZE, BUTTON_SIZE)
                .build();
        self[0] = new WideListEntry<>(parent, scope, null, add);
        return self[0];
    }

    public @Nullable T get() {
        return entry == null ? null : entry.get();
    }

    @Override
    protected int getH() {
        return HEIGHT;
    }

    @Override
    protected void setH(int h) {}

    @SuppressWarnings("unchecked")
    @Override
    public @NotNull List<SelectableElement> selectableChildren() {
        return (List<SelectableElement>) children();
    }

    @Override
    public @NotNull List<? extends GuiEventListener> children() {
        return entryWidget == null ? List.of(button) : List.of(entryWidget, button);
    }

    @Override
    public void renderEntry(
            @NotNull GuiGraphicsExtractor context,
            int x,
            int y,
            int width,
            int height,
            int mouseX,
            int mouseY,
            boolean hovered,
            boolean focused,
            float delta
    ) {
        if (entryWidget != null) {
            entryWidget.setWidth(width - BUTTON_SIZE - GAP);
            entryWidget.setPosition(x, y);
            entryWidget.extractRenderState(context);
            button.setPosition(x + width - BUTTON_SIZE, y);
        } else {
            button.setPosition(x, y);
        }
        button.extractRenderState(context);
    }
}
