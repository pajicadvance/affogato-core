package me.pajic.affogatocore.util;

import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedString;
import me.fzzyhmstrs.fzzy_config.validation.number.ValidatedInt;

public class LootEntryReplacement {

    public ValidatedString originalItem;
    public ValidatedString replacementItem;
    public ValidatedInt replacementCount;

    public LootEntryReplacement(String originalItem, String replacementItem, int replacementCount) {
        this.originalItem = new ValidatedString(originalItem);
        this.replacementItem = new ValidatedString(replacementItem);
        this.replacementCount = new ValidatedInt(replacementCount);
    }

    public LootEntryReplacement() {
        this("", "", 1);
    }
}
