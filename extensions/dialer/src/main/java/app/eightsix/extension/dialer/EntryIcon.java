package app.eightsix.extension.dialer;

import android.content.Context;
import android.graphics.Path;
import android.graphics.drawable.Drawable;

import app.eightsix.extension.shared.PathIcon;

/** The icons of the entries in the settings. */
public final class EntryIcon {
    private EntryIcon() {
    }

    /** A shield. */
    public static Drawable spam(Context context) {
        Path path = new Path();
        path.moveTo(12, 3);
        path.lineTo(19, 6);
        path.lineTo(19, 11);
        path.cubicTo(19, 15.5f, 16, 19.5f, 12, 21);
        path.cubicTo(8, 19.5f, 5, 15.5f, 5, 11);
        path.lineTo(5, 6);
        path.close();
        return new PathIcon(context, path);
    }

    /** Four connected parts. */
    public static Drawable groups(Context context) {
        Path path = new Path();
        float round = 4;
        float sharp = 1;
        part(path, 4, 4, round, sharp, sharp, sharp);
        part(path, 13, 4, sharp, round, sharp, sharp);
        part(path, 13, 13, sharp, sharp, round, sharp);
        part(path, 4, 13, sharp, sharp, sharp, round);
        return new PathIcon(context, path);
    }

    private static void part(Path path, float left, float top, float topLeft, float topRight, float bottomRight,
                             float bottomLeft) {
        path.addRoundRect(left, top, left + 7, top + 7, new float[]{topLeft, topLeft, topRight, topRight,
                bottomRight, bottomRight, bottomLeft, bottomLeft}, Path.Direction.CW);
    }
}
