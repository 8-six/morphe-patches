package app.eightsix.extension.shared;

import android.R;
import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.drawable.Drawable;

/** An icon that is drawn in code. A patch cannot find the icons of an app, because their names are obfuscated. */
public final class PathIcon extends Drawable {
    private static final int SIZE = 24;

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path;
    private final int pixels;

    /** The path is on a grid of 24 by 24. */
    public PathIcon(Context context, Path path) {
        this.path = path;
        pixels = Math.round(SIZE * context.getResources().getDisplayMetrics().density);
        TypedArray colors = context.obtainStyledAttributes(new int[]{R.attr.textColorSecondary});
        paint.setColor(colors.getColor(0, 0));
        colors.recycle();
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(2);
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
