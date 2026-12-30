package app.eightsix.extension.gboard.groups;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;

/** Draws the parts of a group in a dialog, with the shape that they have on the keyboard. */
final class SegmentPainter {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();

    SegmentPainter(Context context) {
        paint.setColor(CardColor.get(context));
    }

    /** All sizes are in pixels. The corners go clockwise from the top left. */
    void draw(Canvas canvas, float left, float top, float right, float bottom, float gap, float inner, float outer,
              boolean... areOuter) {
        float half = gap / 2;
        float[] corners = new float[8];
        for (int i = 0; i < 8; i++) corners[i] = areOuter[i / 2] ? outer : inner;
        path.rewind();
        path.addRoundRect(left + half, top + half, right - half, bottom - half, corners, Path.Direction.CW);
        canvas.drawPath(path, paint);
    }
}
