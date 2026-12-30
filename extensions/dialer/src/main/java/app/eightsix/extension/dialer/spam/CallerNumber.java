package app.eightsix.extension.dialer.spam;

import android.telephony.PhoneNumberUtils;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

/** The number of a caller, in each of the forms that a network can send it. */
final class CallerNumber {
    /** Has the country code if the number is valid in the country of the phone. */
    final String international;
    private final String original;
    private final String national;

    private CallerNumber(String original, String international, String national) {
        this.original = original;
        this.international = international;
        this.national = national;
    }

    static CallerNumber of(String number, String country) {
        String region = country.toUpperCase(Locale.ROOT);
        String original = normalize(number);
        String e164 = PhoneNumberUtils.formatNumberToE164(number, region);
        String international = e164 == null ? original : e164;
        return new CallerNumber(original, international, withoutCountryCode(international, region));
    }

    /** Returns the same number if it is not of the region. */
    private static String withoutCountryCode(String international, String region) {
        String formatted = PhoneNumberUtils.formatNumber(international, region);
        if (formatted == null || !formatted.startsWith("+")) return international;

        // Android has no method for this, but puts a space after the country code.
        String national = normalize(formatted.substring(formatted.indexOf(' ') + 1));
        String complete = PhoneNumberUtils.formatNumberToE164(national, region);
        return international.equals(complete) ? national : international;
    }

    boolean startsWithAny(List<String> prefixes) {
        return prefixes.stream().anyMatch(this::startsWith);
    }

    private boolean startsWith(String prefix) {
        return original.startsWith(prefix)
                || international.startsWith(prefix)
                || national.startsWith(prefix)
                // People write the area code with and without the zero.
                || ("0" + national).startsWith(prefix);
    }

    /** Reads the prefixes that the user writes, which are separated by a comma or a new line. */
    static List<String> parsePrefixes(String text) {
        return Arrays.stream(text.split("[,;\n]"))
                .map(CallerNumber::normalize)
                .filter(prefix -> !prefix.isEmpty() && !prefix.equals("+"))
                .collect(Collectors.toList());
    }

    private static String normalize(String number) {
        return PhoneNumberUtils.normalizeNumber(number.trim());
    }
}
