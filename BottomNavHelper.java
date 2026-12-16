package com.example.biztogether;

import android.app.Activity;
import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.view.View;

import androidx.appcompat.widget.AppCompatButton;
import androidx.core.content.ContextCompat;

public class BottomNavHelper {
    public static final int DASHBOARD = 0;
    public static final int FINANCES = 1;
    public static final int CAPITAL = 2;
    public static final int TASKS = 3;

    private static final int[] BUTTON_IDS = {
            R.id.navDashboard, R.id.navFinances, R.id.navCapital, R.id.navTasks
    };
    private static final int[] INDICATOR_IDS = {
            R.id.navDashboardIndicator, R.id.navFinancesIndicator,
            R.id.navCapitalIndicator, R.id.navTasksIndicator
    };
    private static final int[] ICONS = {
            R.drawable.ic_nav_dashboard, R.drawable.ic_nav_finances,
            R.drawable.ic_nav_capital, R.drawable.ic_nav_tasks
    };
    private static final int[] ACTIVE_ICONS = {
            R.drawable.ic_nav_dashboard_active, R.drawable.ic_nav_finances_active,
            R.drawable.ic_nav_capital_active, R.drawable.ic_nav_tasks_active
    };
    private static final Class<?>[] ACTIVITIES = {
            DashboardActivity.class, FinancesActivity.class, CapitalActivity.class, TasksActivity.class
    };

    private BottomNavHelper() {
    }

    public static void setup(Activity activity, int selectedTab) {
        int activeColor = ContextCompat.getColor(activity, R.color.purple_primary);
        int inactiveColor = ContextCompat.getColor(activity, R.color.text_secondary);
        for (int i = 0; i < BUTTON_IDS.length; i++) {
            final int tab = i;
            AppCompatButton button = activity.findViewById(BUTTON_IDS[i]);
            View indicator = activity.findViewById(INDICATOR_IDS[i]);
            if (button == null || indicator == null) {
                continue;
            }

            boolean selected = i == selectedTab;
            indicator.bringToFront();
            Drawable icon = ContextCompat.getDrawable(activity, selected ? ACTIVE_ICONS[i] : ICONS[i]);
            if (icon != null) {
                int iconSize = (int) (20 * activity.getResources().getDisplayMetrics().density + 0.5f);
                icon.setBounds(0, 0, iconSize, iconSize);
                button.setCompoundDrawables(null, icon, null, null);
            }
            button.setSupportBackgroundTintList(null);
            button.setTextColor(selected ? activeColor : inactiveColor);
            indicator.setVisibility(selected ? View.VISIBLE : View.INVISIBLE);
            AnimationUtils.applyPressScale(button);
            button.setOnClickListener(view -> openTab(activity, tab, selectedTab));
        }
    }

    private static void openTab(Activity activity, int tab, int selectedTab) {
        if (tab == selectedTab) {
            return;
        }
        Intent intent = new Intent(activity, ACTIVITIES[tab]);
        activity.startActivity(intent);
        activity.overridePendingTransition(R.anim.fade_in_tab, R.anim.fade_out_tab);
    }
}
