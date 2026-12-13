package me.pajic.affogatocore.util;

import me.fzzyhmstrs.fzzy_config.validation.collection.ValidatedList;
import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedString;
import me.fzzyhmstrs.fzzy_config.validation.number.ValidatedInt;

import java.util.List;

public class BlockXpReplacement {

    public ValidatedList<String> blocks;
    public ValidatedInt minXp;
    public ValidatedInt maxXp;

    public BlockXpReplacement(List<String> blocks, int minXp, int maxXp) {
        this.blocks = new ValidatedString("").toList(blocks);
        this.minXp = new ValidatedInt(minXp, Integer.MAX_VALUE, 0);
        this.maxXp = new ValidatedInt(maxXp, Integer.MAX_VALUE, 0);
    }

    public BlockXpReplacement() {
        this(List.of(), 0, 0);
    }

    public static BlockXpReplacement of(int minXp, int maxXp, String... blocks) {
        return new BlockXpReplacement(List.of(blocks), minXp, maxXp);
    }
}
