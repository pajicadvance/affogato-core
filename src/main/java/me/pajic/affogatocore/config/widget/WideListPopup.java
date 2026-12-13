package me.pajic.affogatocore.config.widget;

import me.fzzyhmstrs.fzzy_config.entry.Entry;
import me.fzzyhmstrs.fzzy_config.screen.widget.DynamicListWidget;
import me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget;
import me.fzzyhmstrs.fzzy_config.screen.widget.PopupWidget;
import me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomButtonWidget;
import me.fzzyhmstrs.fzzy_config.validation.ValidatedField;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;

@SuppressWarnings("UnstableApiUsage")
public class WideListPopup {

    private static final int LIST_HEIGHT = 160;
    private static final int SCREEN_MARGIN = 16;
    private static final int VERTICAL_MARGIN = 80;
    private static final int BUTTON_WIDTH = 100;

    public static AbstractWidget createButton(ValidatedWideList<?> field) {
        return CustomButtonWidget.Companion.builder(Component.translatable("fc.validated_field.list"), _ -> open(field))
                .size(110, 20)
                .build();
    }

    @SuppressWarnings("deprecation")
    public static <T> void open(ValidatedWideList<T> field) {
        List<WideListEntry<T>> rows = new ArrayList<>();
        int[] nextId = {0};
        List<BiFunction<DynamicListWidget, Integer, ? extends DynamicListWidget.Entry>> entries = new ArrayList<>();
        for (T value : field.get()) {
            Entry<T, ?> entry = newEntry(field);
            entry.accept(value);
            entries.add((list, _) -> existingRow(list, entry, rows, nextId));
        }
        List<WideListEntry<T>> adderHolder = new ArrayList<>(1);
        entries.add((list, _) -> {
            WideListEntry<T> adder = WideListEntry.adder(list, "add", self -> addRow(field, list, self, rows, nextId));
            adderHolder.add(adder);
            return adder;
        });
        int height = Minecraft.getInstance().getWindow().getGuiScaledHeight() - VERTICAL_MARGIN;
        DynamicListWidget list = new DynamicListWidget(
                Minecraft.getInstance(),
                entries,
                0, 0,
                144,
                Math.clamp(height, 40, LIST_HEIGHT),
                new DynamicListWidget.ListSpec()
        );
        PopupWidget popup = new PopupWidget.Builder(field.translation(""), 4, 4)
                .add("list", list, LayoutWidget.Position.Impl.getBELOW(), LayoutWidget.Position.Impl.getALIGN_JUSTIFY())
                .add("add", CustomButtonWidget.Companion.builder(Component.translatable("affogatocore.widget.list.add"), _ -> addRow(field, list, adderHolder.getFirst(), rows, nextId))
                        .size(BUTTON_WIDTH, 20)
                        .build(), "list", LayoutWidget.Position.Impl.getBELOW(), LayoutWidget.Position.Impl.getALIGN_LEFT())
                .add("done", CustomButtonWidget.Companion.builder(CommonComponents.GUI_DONE, _ -> PopupWidget.Api.pop())
                        .size(BUTTON_WIDTH, 20)
                        .build(), "list", LayoutWidget.Position.Impl.getBELOW(), LayoutWidget.Position.Impl.getALIGN_RIGHT())
                .widthFunction((screenWidth, width) -> Math.max(width, screenWidth - SCREEN_MARGIN))
                .onClose(() -> field.setAndUpdate(rows.stream().map(WideListEntry::get).toList()))
                .build();
        PopupWidget.Api.push(popup);
    }

    private static <T> void addRow(ValidatedWideList<T> field, DynamicListWidget list, WideListEntry<T> adder, List<WideListEntry<T>> rows, int[] nextId) {
        Entry<T, ?> entry = newEntry(field);
        list.addEntryBefore((l, _) -> existingRow(l, entry, rows, nextId), adder);
        list.ensureVisible(adder);
    }

    private static <T> Entry<T, ?> newEntry(ValidatedWideList<T> field) {
        ValidatedField<T> entry = field.entryHandler().instanceEntry();
        entry.setEntryKey(field.getEntryKey());
        return entry;
    }

    private static <T> WideListEntry<T> existingRow(DynamicListWidget list, Entry<T, ?> entry, List<WideListEntry<T>> rows, int[] nextId) {
        WideListEntry<T> row = WideListEntry.existing(list, "entry" + nextId[0]++, entry, self -> {
            rows.remove(self);
            list.removeEntry(self);
        });
        rows.add(row);
        return row;
    }
}
