package app.eightsix.extension.dialer.spam;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.regex.Pattern;
import java.util.stream.LongStream;

/** Reads the numbers from the answer of the server, which is a protocol buffer. */
final class SpamListReader {
    private static final int LIST_FIELD = 3;
    private static final int COMPLETE_LIST_FIELD = 3;
    private static final int NUMBER_FIELD = 1;

    /** The list has more than 100,000 numbers. */
    private static final Pattern NUMBER = Pattern.compile("\\+\\d{1,18}");

    private static final int VARINT = 0;
    private static final int BYTES = 2;

    private final LongStream.Builder numbers = LongStream.builder();

    private SpamListReader() {
    }

    /** Returns the numbers without the plus sign, in ascending order. */
    static long[] read(byte[] answer) {
        SpamListReader reader = new SpamListReader();
        reader.readFields(ByteBuffer.wrap(answer), LIST_FIELD, list ->
                reader.readFields(list, COMPLETE_LIST_FIELD, complete ->
                        reader.readFields(complete, NUMBER_FIELD, reader::add)));
        return reader.numbers.build().sorted().toArray();
    }

    private void add(ByteBuffer value) {
        String number = StandardCharsets.UTF_8.decode(value).toString();
        // The rest are service codes such as *100, which have no country.
        if (NUMBER.matcher(number).matches()) numbers.add(Long.parseLong(number.substring(1)));
    }

    private interface FieldReader {
        void read(ByteBuffer value);
    }

    private void readFields(ByteBuffer message, int wantedField, FieldReader reader) {
        while (message.hasRemaining()) {
            long tag = readVarint(message);
            int type = (int) (tag & 7);
            if (type == VARINT) {
                readVarint(message);
                continue;
            }
            if (type != BYTES) throw new IllegalArgumentException("Unknown type " + type);

            int length = Math.toIntExact(readVarint(message));
            ByteBuffer value = message.slice();
            value.limit(length);
            message.position(message.position() + length);
            if (tag >>> 3 == wantedField) reader.read(value);
        }
    }

    private static long readVarint(ByteBuffer message) {
        long value = 0;
        for (int shift = 0; shift < Long.SIZE; shift += 7) {
            byte part = message.get();
            value |= (long) (part & 0x7f) << shift;
            if (part >= 0) return value;
        }
        throw new IllegalArgumentException("The number is too long");
    }
}
