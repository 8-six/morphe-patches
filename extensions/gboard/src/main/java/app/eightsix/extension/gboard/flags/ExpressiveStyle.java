package app.eightsix.extension.gboard.flags;

import java.util.Set;

@SuppressWarnings("unused")
public final class ExpressiveStyle {
    private static final Set<String> FLAGS = Set.of(
            "enable_rounded_key_by_default",
            "gm3_expressive",
            "more_pill_keys"
    );

    private ExpressiveStyle() {
    }

    /** Called when Gboard creates a flag. */
    public static boolean isPart(String flag) {
        return FLAGS.contains(flag);
    }
}
