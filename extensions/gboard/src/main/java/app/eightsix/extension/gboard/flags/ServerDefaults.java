package app.eightsix.extension.gboard.flags;

import java.math.BigInteger;
import java.util.Map;

/**
 * What the servers of Google send to a fresh Gboard 18.8.4 in place of its built-in values, which are often only
 * placeholders. Values that need a model from the servers are left out.
 *
 * <p>The values come from <a href="https://github.com/ImNoammm/Noams-Morphe-Patches">Noam's Morphe Patches</a>, GPL-3.0.
 */
@SuppressWarnings("unused")
public final class ServerDefaults {
    private static final Map<String, String> VALUES = Map.ofEntries(
            Map.entry("access_points_order",
                    "search;sticker;gif_search;clipboard;settings;theme_setting;one_handed;textediting;share;translate;floating_keyboard;keyboard_resize;undo;language_switcher;smiley;split"),
            Map.entry("adaptive_language_switching_cost_scale", "0.5"),
            Map.entry("add_literal_hypothesis_for_post_correction", "true"),
            Map.entry("apps_to_respect_type_text_flag_no_suggestions",
                    "com.google.android.apps.searchlite,com.duolingo.devel,com.google.android.virtualization.terminal,com.android.virtualization.terminal"),
            Map.entry("auto_edge_to_edge_keyboard", "true"),
            Map.entry("check_time_before_populate_kc", "true"),
            Map.entry("default_lm_score_for_emoji_key", "2.0E-13"),
            Map.entry("default_lm_score_for_globe_key", "2.0E-13"),
            Map.entry("edge_to_edge_app_list", "-com.android.chrome"),
            Map.entry("emoji_suggestion_punctuation_allowlist", "?,!"),
            Map.entry("enable_auto_capitalization_on_pk", "true"),
            Map.entry("enable_emoji_group_candidate_ui", "true"),
            Map.entry("enable_emoji_mistap", "true"),
            Map.entry("enable_emoji_suggestion_from_top_candidate", "true"),
            Map.entry("enable_emoji_variant_mapping_for_emoji_candidates", "true"),
            Map.entry("enable_floating_dock_hint_v2", "true"),
            Map.entry("enable_language_order_menu", "true"),
            Map.entry("enable_merge_dup_key_score", "true"),
            Map.entry("enable_ngram_emoji_shortcuts_by_spans", "true"),
            Map.entry("enable_pk_auto_correction_locales",
                    "en-AU,en-CA,en-GB,en-US,de,es-ES,es-MX,es-US,fr,it,pl,pt-BR,pt-PT"),
            Map.entry("enable_pk_indicator", "true"),
            Map.entry("enable_predictions_from_emoji_shortcuts", "true"),
            Map.entry("enable_settle_gesture_end_before_reset", "true"),
            Map.entry("enable_space_transposition_post_correction", "true"),
            Map.entry("enable_spell_checker_extension", "true"),
            Map.entry("enable_spellchecker_chips_ui", "true"),
            Map.entry("enable_tflite_triggering_model", "true"),
            Map.entry("enable_tflite_triggering_model_on_all_keys", "true"),
            Map.entry("enable_triggering_model", "true"),
            Map.entry("enable_variants_indicator_in_emoji_search_filter_view", "true"),
            Map.entry("enable_variants_indicator_in_emoji_search_result", "true"),
            Map.entry("force_reset_streaming_after_no_states", "true"),
            Map.entry("gesture_distance_threshold", "2.0"),
            Map.entry("gesture_first_key_align_score_scale", "1.5"),
            Map.entry("gesture_key_error_sigma", "0.7"),
            Map.entry("gesture_spatial_score_scale_decay_base", "0.8"),
            Map.entry("gesture_spatial_score_scale_decay_mode", "5"),
            Map.entry("gesture_spatial_score_scale_decay_ratio", "1.0"),
            Map.entry("gesture_start_non_char_key_allowance_zone_size_mm", "100.0"),
            Map.entry("gesture_worst_align_score", "-7.0"),
            Map.entry("globe_key_ignore_time_interval", "300"),
            Map.entry("higher_ranked_emoji_candidates_at_end", "true"),
            Map.entry("ignore_post_correction_for_single_letter_word", "true"),
            Map.entry("ignore_word_separators_for_prediction_context", "false"),
            Map.entry("ja_qwerty_enable_always_symbol_key", "true"),
            Map.entry("kc_history_sample_size", "15"),
            Map.entry("kc_keycenter_offset_weight", "0.7"),
            Map.entry("kc_trigger_threshold", "0.5"),
            Map.entry("keep_dynamic_lm_settings_on_reload", "true"),
            Map.entry("key_correction_speed_limit_millis", "2000"),
            Map.entry("key_edge_distance_threshold", "0.05"),
            Map.entry("key_gaussian_height_multiplier", "0.3"),
            Map.entry("key_gaussian_width_multiplier", "1.1"),
            Map.entry("language_kernel_param", "0.25"),
            Map.entry("layout_ar_transliteration", "true"),
            Map.entry("max_chars_to_read_before_and_after_cursor", "600"),
            Map.entry("max_emoji_shortcut_candidates", "2"),
            Map.entry("max_lm_score_for_tapped_first_key", "0.005"),
            Map.entry("max_time_interval_for_tapped_key_on_suggestion_bar", "500"),
            Map.entry("min_gesture_distance_threshold", "2.0"),
            Map.entry("min_gesture_time_threshold", "150"),
            Map.entry("min_lm_score_for_best_key_consideration", "0.005"),
            Map.entry("min_lm_score_for_first_key", "0.15"),
            Map.entry("min_lm_score_for_tapped_key_on_suggestion_bar", "0.2"),
            Map.entry("min_tap_gesture_interval", "300"),
            Map.entry("multiword_candidate_language_tags", "en-US"),
            Map.entry("ngram_language_switching_num_words_used", "2"),
            Map.entry("normalize_key_distance", "true"),
            Map.entry("num_of_first_key_correction_predictions", "100"),
            Map.entry("parser_support_multiple_words_span", "true"),
            Map.entry("populate_lm_scores_for_top_k_candidates", "5"),
            Map.entry("populate_preemptive_next_key_predictions", "true"),
            Map.entry("post_correction_language_score_threshold_offset", "-8.0"),
            Map.entry("post_correction_language_score_threshold_slope", "-4.0"),
            Map.entry("post_correction_min_improvement_for_nontrivial", "2.0"),
            Map.entry("post_correction_min_lm_score_improvement", "9.0"),
            Map.entry("postcorrect_autocorrections_score_boost", "1.0"),
            Map.entry("prediction_branching_limit", "1"),
            Map.entry("preserve_context_in_dynamic_lm_compute_history", "true"),
            Map.entry("pruning_max_chars_to_read_before_or_after_cursor", "600"),
            Map.entry("pruning_num_chars_to_trigger_pruning", "1200"),
            Map.entry("ranker_additional_weight_intercept_emoji", "-0.4"),
            Map.entry("reject_nontrivial_postcorrections", "false"),
            Map.entry("repeat_key_max_time_delta", "100"),
            Map.entry("retain_emoji_shortcut_candidates_on_selection", "true"),
            Map.entry("search_radius_weight", "0.2"),
            Map.entry("secondary_emoji_shortcut_candidates_score", "-25.0"),
            Map.entry("spellchecker_max_suggestion_count", "3"),
            Map.entry("strip_left_context_trailing_whitespace_for_last_punctuation", "true"),
            Map.entry("support_auto_float_in_landscape_in_apps", "-com.android.systemui"),
            Map.entry("tap_beam_adjustment", "3.0"),
            Map.entry("tap_key_error_sigma_mean", "0.23"),
            Map.entry("tap_key_error_sigma_var", "2.0"),
            Map.entry("tap_spatial_rescore_params", "48045801"),
            Map.entry("tflite_model_feature_num", "10"),
            Map.entry("threshold_for_candidates_from_user_history", "-1.05"),
            Map.entry("threshold_for_single_word_predictions", "-0.867"),
            Map.entry("time_to_restore_keyboard_when_screen_rotating", "1000"),
            Map.entry("trivial_post_correction_language_score_threshold_offset", "-12.0"),
            Map.entry("trivial_post_correction_language_score_threshold_slope", "-4.0"),
            Map.entry("use_non_breaking_emoticon", "true"),
            Map.entry("use_replace_text_api_in_apps",
                    "-com.google.android.apps.docs*,-com.microsoft.office*,-com.whatsapp*"),
            Map.entry("use_replace_text_api_in_webview_apps", "*"),
            Map.entry("use_replace_text_api_in_webview_apps_min_version", "755905999")
    );

    private ServerDefaults() {
    }

    /** Called when Gboard creates a flag. Returns the value it has until something sets another. */
    public static Object get(String flag, Object builtIn) {
        String value = VALUES.get(flag);
        if (value == null) return builtIn;
        if (builtIn instanceof Boolean) return Boolean.valueOf(value);
        if (builtIn instanceof Long) return Long.valueOf(value);
        if (builtIn instanceof Double) return Double.valueOf(value);
        if (builtIn instanceof String) return value;
        if (builtIn instanceof byte[]) return new BigInteger(value, 16).toByteArray();
        throw new IllegalStateException(flag + " is a " + builtIn.getClass());
    }

    public static boolean get(String flag, boolean builtIn) {
        return (Boolean) get(flag, (Object) builtIn);
    }
}
