package app.eightsix.extension.gboard.groups;

import android.content.Context;
import android.content.res.Configuration;
import android.content.res.TypedArray;
import android.os.Build;

final class CardColor {
    private CardColor() {
    }

    /** Returns the color of the parts in a dialog. The text of the theme is readable on it. */
    static int get(Context context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return attribute(context, android.R.attr.colorButtonNormal);
        int mode = context.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        return context.getColor(mode == Configuration.UI_MODE_NIGHT_YES
                ? android.R.color.system_accent2_700
                : android.R.color.system_accent2_100);
    }

    static int attribute(Context context, int attribute) {
        TypedArray values = context.obtainStyledAttributes(new int[]{attribute});
        try {
            return values.getColor(0, 0);
        } finally {
            values.recycle();
        }
    }
}
