package app.eightsix.extension.dialer;

import android.R;
import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.drawable.Drawable;

/** The icon of an entry in the settings. A patch cannot find the icons of Phone, because their names are obfuscated. */
public final class EntryIcon extends Drawable {
    private static final int SIZE = 24;

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path;
    private final int pixels;

    private EntryIcon(Context context, Path path) {
        this.path = path;
        pixels = Math.round(SIZE * context.getResources().getDisplayMetrics().density);
        TypedArray colors = context.obtainStyledAttributes(new int[]{R.attr.textColorSecondary});
        paint.setColor(colors.getColor(0, 0));
        colors.recycle();
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(2);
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
        return new EntryIcon(context, path);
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
        return new EntryIcon(context, path);
    }

    private static void part(Path path, float left, float top, float topLeft, float topRight, float bottomRight,
                             float bottomLeft) {
        path.addRoundRect(left, top, left + 7, top + 7, new float[]{topLeft, topLeft, topRight, topRight,
                bottomRight, bottomRight, bottomLeft, bottomLeft}, Path.Direction.CW);
    }

    @Override
    public void draw(Canvas canvas) {
        canvas.save();
        canvas.translate(getBounds().left, getBounds().top);
        canvas.scale((float) getBounds().width() / SIZE, (float) getBounds().height() / SIZE);
        canvas.drawPath(path, paint);
        canvas.restore();
    }

    @Override
    public int getIntrinsicWidth() {
        return pixels;
    }

    @Override
    public int getIntrinsicHeight() {
        return pixels;
    }

    @Override
    public void setAlpha(int alpha) {
        paint.setAlpha(alpha);
    }

    @Override
    public void setColorFilter(ColorFilter filter) {
        paint.setColorFilter(filter);
    }

    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }
}
