package com.example.biztogether;

import android.content.Context;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.Locale;

public class PartnerShareAdapter {
    private PartnerShareAdapter() {
    }

    public static LinearLayout createRow(Context context, String name, double capital, double total,
                                         double netProfit, boolean showPayout) {
        LinearLayout row = ScreenUtils.horizontal(context);
        row.setMinimumHeight(ScreenUtils.dp(context, 52));

        TextView avatar = ScreenUtils.text(context,
                name.isEmpty() ? "?" : name.substring(0, 1).toUpperCase(Locale.ROOT),
                14, context.getColor(R.color.purple_primary), true);
        avatar.setGravity(Gravity.CENTER);
        avatar.setBackgroundResource(R.drawable.bg_pill_badge);
        LinearLayout.LayoutParams avatarParams = new LinearLayout.LayoutParams(
                ScreenUtils.dp(context, 34), ScreenUtils.dp(context, 34));
        avatarParams.setMarginEnd(ScreenUtils.dp(context, 10));
        row.addView(avatar, avatarParams);

        double ratio = total > 0 ? capital / total : 0;
        LinearLayout details = new LinearLayout(context);
        details.setOrientation(LinearLayout.VERTICAL);
        details.addView(ScreenUtils.text(context, name, 13,
                context.getColor(R.color.text_primary), true));
        details.addView(ScreenUtils.text(context, ScreenUtils.money(capital), 11,
                context.getColor(R.color.text_secondary), false));
        row.addView(details, ScreenUtils.weightedRowParam());

        TextView percent = ScreenUtils.text(context, String.format(Locale.US, "%.1f%%", ratio * 100),
                11, context.getColor(R.color.purple_primary), true);
        percent.setPadding(ScreenUtils.dp(context, 9), ScreenUtils.dp(context, 5),
                ScreenUtils.dp(context, 9), ScreenUtils.dp(context, 5));
        percent.setBackgroundResource(R.drawable.bg_pill_badge);
        row.addView(percent);

        if (showPayout) {
            TextView payout = ScreenUtils.text(context,
                    ScreenUtils.money(netProfit * ratio), 13,
                    context.getColor(R.color.text_primary), true);
            payout.setGravity(Gravity.END);
            payout.setFontFeatureSettings("tnum");
            LinearLayout.LayoutParams payoutParams = new LinearLayout.LayoutParams(
                    ScreenUtils.dp(context, 100), LinearLayout.LayoutParams.WRAP_CONTENT);
            payoutParams.setMarginStart(ScreenUtils.dp(context, 8));
            row.addView(payout, payoutParams);
        }
        return row;
    }
}
