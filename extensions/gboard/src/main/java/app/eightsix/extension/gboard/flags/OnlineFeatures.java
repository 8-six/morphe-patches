package app.eightsix.extension.gboard.flags;

import java.util.Set;

/** Turns off the switches of features that need the servers of Google. */
@SuppressWarnings("unused")
public final class OnlineFeatures {
    private static final Set<String> FLAGS = Set.of(
            "active_emoji_kitchen_browse",
            "auto_show_translate",
            "config_translate",
            "enable_contextual_gif_search_query_suggestion",
            "enable_custom_gif_categories",
            "enable_custom_sticker_tab",
            "enable_emoji_kitchen_browse_entry_point_v2",
            "enable_emoji_kitchen_for_zero_state_emojis",
            "enable_expression_moment",
            "enable_nga",
            "enable_nga_data_share",
            "enable_nga_lab_modeless_smartedit",
            "enable_nga_lab_smartedit_promo_banner",
            "enable_on_device_proofread",
            "enable_proactive_emoji_kitchen",
            "enable_proactive_gif_categories_with_icon",
            "enable_sticker_predictions_while_typing",
            "enable_tenor_trending_categories",
            "enable_tenor_trending_gifs"
    );

    private OnlineFeatures() {
    }

    /** Called with every flag that Gboard reads. */
    public static Object filter(String flag, Object value) {
        return Boolean.TRUE.equals(value) && FLAGS.contains(flag) ? Boolean.FALSE : value;
    }
}
