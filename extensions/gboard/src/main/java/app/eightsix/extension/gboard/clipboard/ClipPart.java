package app.eightsix.extension.gboard.clipboard;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** A link, an email address or a number inside a longer text. */
final class ClipPart {
    private static final int MOST_PARTS = 4;
    private static final int LONGEST_TEXT = 20_000;
    private static final int FEWEST_DIGITS = 4;

    private static final Pattern EMAIL = Pattern.compile("[\\w.%+-]{1,64}@[\\w-]{1,63}(?:\\.[\\w-]{1,63})+");
    private static final Pattern LINK = Pattern.compile("(?:https?://|www\\.)[^\\s<>\"“”«»]+", Pattern.CASE_INSENSITIVE);
    /** A code can have letters, such as "G-482913" and "7F3K-92QX". A price or a telephone number has signs inside. */
    private static final Pattern NUMBER = Pattern.compile(
            "(?<![\\w.,-])(?:\\+?\\(?\\d[\\d ().,/-]*\\d|(?=[A-Z-]*\\d)[A-Z\\d]+(?:-[A-Z\\d]+)*)(?!\\w)");

    final String text;

    private ClipPart(String text) {
        this.text = text;
    }

    /** Returns the parts in the order of the text. A text that is one part has none, because it is already alone. */
    static List<ClipPart> find(String clip) {
        String text = clip.length() > LONGEST_TEXT ? clip.substring(0, LONGEST_TEXT) : clip;
        String[] found = new String[text.length()];
        // A number inside a link is not a part of its own.
        StringBuilder rest = new StringBuilder(text);
        take(EMAIL, rest, found);
        take(LINK, rest, found);
        take(NUMBER, rest, found);

        List<ClipPart> parts = new ArrayList<>();
        List<String> texts = new ArrayList<>();
        for (String part : found) {
            if (part == null || texts.contains(part) || part.equals(clip.trim())) continue;
            texts.add(part);
            parts.add(new ClipPart(part));
            if (parts.size() == MOST_PARTS) break;
        }
        return parts;
    }

    private static void take(Pattern pattern, StringBuilder rest, String[] found) {
        Matcher matcher = pattern.matcher(rest.toString());
        while (matcher.find()) {
            String part = pattern == LINK ? withoutPunctuation(matcher.group()) : matcher.group().trim();
            if (pattern == NUMBER && part.chars().filter(Character::isDigit).count() < FEWEST_DIGITS) continue;
            found[matcher.start()] = part;
            for (int i = matcher.start(); i < matcher.end(); i++) rest.setCharAt(i, ' ');
        }
    }

    /** The point at the end of a sentence and the parenthesis around a link are not in the link. */
    private static String withoutPunctuation(String link) {
        int end = link.length();
        while (end > 0) {
            char last = link.charAt(end - 1);
            boolean isOpened = last == ')' && link.lastIndexOf('(', end - 1) >= 0;
            if (isOpened || ".,;:!?'*)]}".indexOf(last) < 0) break;
            end--;
        }
        return link.substring(0, end);
    }
}
