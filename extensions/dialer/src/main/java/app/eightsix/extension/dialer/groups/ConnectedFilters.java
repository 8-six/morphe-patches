package app.eightsix.extension.dialer.groups;

import android.content.Context;

import java.util.HashMap;
import java.util.Map;

/** Connects the filters above the list of calls. The sizes are in dp. */
@SuppressWarnings("unused")
public final class ConnectedFilters {
    /** Half of the height of a filter. */
    private static final float ROUND = 16;

    private static final int FIRST = 1;
    private static final int LAST = 2;

    /** The key is the resource of the name, because a filter does not know its position when it is drawn. */
    private static final Map<Integer, Integer> EDGES = new HashMap<>();

    private ConnectedFilters() {
    }

    /** Called before a filter is drawn. */
    public static void place(int name, int position, int count) {
        EDGES.put(name, (position == 0 ? FIRST : 0) | (position == count - 1 ? LAST : 0));
    }

    public static float gap(Context context) {
        GroupSettings settings = new GroupSettings(context);
        return settings.isOn(GroupSettings.FILTERS) ? settings.size(GroupSettings.GAP) : 8;
    }

    public static float startCorner(Context context, int name, boolean isSelected) {
        return corner(context, name, isSelected, FIRST);
    }

    public static float endCorner(Context context, int name, boolean isSelected) {
        return corner(context, name, isSelected, LAST);
    }

    private static float corner(Context context, int name, boolean isSelected, int edge) {
        GroupSettings settings = new GroupSettings(context);
        // The original filter has corners of 8 dp.
        if (!settings.isOn(GroupSettings.FILTERS)) return 8;

        boolean isEdge = (EDGES.getOrDefault(name, 0) & edge) != 0;
        return isSelected || isEdge ? ROUND : Math.min(settings.size(GroupSettings.INNER), ROUND);
    }
}
