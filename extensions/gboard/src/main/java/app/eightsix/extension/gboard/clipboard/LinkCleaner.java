package app.eightsix.extension.gboard.clipboard;

import android.content.ClipData;
import android.content.ClipboardManager;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@SuppressWarnings("unused")
public final class LinkCleaner {
    private static final Pattern LINK = Pattern.compile(
            "(https?://([^/?#\\s]+)[^?#\\s]*)\\?([^#\\s]*)(#\\S*)?", Pattern.CASE_INSENSITIVE);

    private static final Set<String> PARAMETERS = Set.of(
            "_hsenc", "_hsmi", "dclid", "fbclid", "gad_source", "gbraid", "gclid", "gclsrc", "igsh", "igshid",
            "mc_cid", "mc_eid", "mibextid", "mkt_tok", "msclkid", "ttclid", "twclid", "wbraid", "yclid"
    );

    /** Other sites use this parameter for a different purpose. */
    private static final Set<String> SITES_WITH_SI = Set.of(
            "music.youtube.com", "open.spotify.com", "www.youtube.com", "youtu.be", "youtube.com"
    );

    private LinkCleaner() {
    }

    /** Called in place of the method of the same name. */
    public static ClipData getPrimaryClip(ClipboardManager manager) {
        ClipData clip = manager.getPrimaryClip();
        if (clip == null || clip.getItemCount() != 1) return clip;

        ClipData.Item item = clip.getItemAt(0);
        if (item.getText() == null || item.getHtmlText() != null || item.getUri() != null || item.getIntent() != null) {
            return clip;
        }

        String text = item.getText().toString();
        String cleaned = clean(text);
        // The new clip has the same description, because it tells if the text is sensitive.
        return cleaned.equals(text) ? clip : new ClipData(clip.getDescription(), new ClipData.Item(cleaned));
    }

    static String clean(String text) {
        Matcher link = LINK.matcher(text);
        StringBuffer result = new StringBuffer();
        while (link.find()) {
            String fragment = link.group(4) == null ? "" : link.group(4);
            String query = cleanQuery(link.group(2).toLowerCase(Locale.ROOT), link.group(3));
            String cleaned = link.group(1) + (query.isEmpty() ? "" : "?" + query) + fragment;
            link.appendReplacement(result, Matcher.quoteReplacement(cleaned));
        }
        return link.appendTail(result).toString();
    }

    private static String cleanQuery(String host, String query) {
        List<String> kept = new ArrayList<>();
        for (String parameter : query.split("&")) {
            String name = parameter.split("=", 2)[0].toLowerCase(Locale.ROOT);
            boolean isTracker = name.startsWith("utm_") || PARAMETERS.contains(name)
                    || name.equals("si") && SITES_WITH_SI.contains(host);
            if (!isTracker) kept.add(parameter);
        }
        return String.join("&", kept);
    }
}
