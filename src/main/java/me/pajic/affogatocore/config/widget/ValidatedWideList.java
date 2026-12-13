package me.pajic.affogatocore.config.widget;

import me.fzzyhmstrs.fzzy_config.entry.EntryOpener;
import me.fzzyhmstrs.fzzy_config.entry.EntryValidator;
import me.fzzyhmstrs.fzzy_config.util.ValidationResult;
import me.fzzyhmstrs.fzzy_config.validation.ValidatedField;
import me.fzzyhmstrs.fzzy_config.validation.collection.ValidatedList;
import me.fzzyhmstrs.fzzy_config.validation.misc.ChoiceValidator;
import net.minecraft.client.gui.components.AbstractWidget;
import net.peanuuutz.tomlkt.TomlElement;
import org.jetbrains.annotations.NotNull;

import java.util.List;

@SuppressWarnings("UnstableApiUsage")
public class ValidatedWideList<T> extends ValidatedField<List<T>> implements EntryOpener {

    private final ValidatedField<T> entryHandler;
    private final ValidatedList<T> delegate;

    public ValidatedWideList(List<T> defaultValue, ValidatedField<T> entryHandler) {
        super(defaultValue, defaultValue);
        this.entryHandler = entryHandler;
        this.delegate = entryHandler.toList(List.of());
    }

    public ValidatedField<T> entryHandler() {
        return entryHandler;
    }

    @Override @NotNull
    public ValidationResult<List<T>> deserialize(@NotNull TomlElement toml, @NotNull String fieldName) {
        return delegate.deserialize(toml, fieldName);
    }

    @Override @NotNull
    public ValidationResult<TomlElement> serialize(List<T> input) {
        return delegate.serialize(input);
    }

    @Override @NotNull
    public ValidationResult<List<T>> correctEntry(List<T> input, @NotNull EntryValidator.ValidationType type) {
        return delegate.correctEntry(input, type);
    }

    @Override @NotNull
    public ValidationResult<List<T>> validateEntry(List<T> input, @NotNull EntryValidator.ValidationType type) {
        return delegate.validateEntry(input, type);
    }

    @Override
    public List<T> copyStoredValue() {
        return delegate.copyValue(get());
    }

    @Override
    public boolean isValidEntry(Object input) {
        return delegate.isValidEntry(input);
    }

    @Override @NotNull
    public ValidatedWideList<T> instanceEntry() {
        return copyProvidersTo(this, new ValidatedWideList<>(copyStoredValue(), entryHandler));
    }

    @Override @NotNull
    public AbstractWidget widgetEntry(@NotNull ChoiceValidator<List<T>> choicePredicate) {
        return WideListPopup.createButton(this);
    }

    @Override
    public void open(@NotNull List<String> args) {
        WideListPopup.open(this);
    }
}
