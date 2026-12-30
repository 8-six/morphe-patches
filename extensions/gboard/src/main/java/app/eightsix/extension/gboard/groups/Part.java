package app.eightsix.extension.gboard.groups;

/** A part of the keyboard that has its own switch in the settings. */
enum Part {
    KEYS("keys", "Keys"),
    POPUPS("popups", "Letters of a long press"),
    TOOLBAR("toolbar", "Toolbar"),
    SUGGESTIONS("suggestions", "Suggestions"),
    MENU("menu", "Feature menu"),
    CLIPBOARD("clipboard", "Clipboard"),
    CLIPBOARD_BAR("clipboard_bar", "Buttons above the clipboard"),
    EMOJIS("emojis", "Emojis"),
    EMOJI_CATEGORIES("emoji_categories", "Bar above the emojis"),
    EMOJI_TABS("emoji_tabs", "Bar below the emojis");

    final String key;
    final String title;

    Part(String key, String title) {
        this.key = key;
        this.title = title;
    }
}
