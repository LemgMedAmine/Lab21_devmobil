package ensa.ma.sensors.utils;

import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import ensa.ma.sensors.R;

/**
 * Commentaire Mohammed Amine Lemghili :
 * Helper central pour appliquer une interface bleu/vert coherente dans tous les fragments.
 */
public final class UiStyles {

    private UiStyles() {
        // Commentaire Mohammed Amine Lemghili : classe utilitaire, pas besoin d'instance.
    }

    public static LinearLayout createScreen(Context context) {
        LinearLayout layout = new LinearLayout(context);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(dp(context, 18), dp(context, 18), dp(context, 18), dp(context, 18));
        layout.setBackgroundResource(R.drawable.content_background);
        layout.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        return layout;
    }

    public static TextView createTitle(Context context, String title) {
        TextView titleView = new TextView(context);
        titleView.setText(title);
        titleView.setTextSize(22);
        titleView.setTypeface(Typeface.DEFAULT_BOLD);
        titleView.setTextColor(ContextCompat.getColor(context, R.color.blue_900));
        titleView.setPadding(0, 0, 0, dp(context, 14));
        return titleView;
    }

    public static TextView createBodyText(Context context) {
        TextView textView = new TextView(context);
        textView.setTextSize(17);
        textView.setTextColor(ContextCompat.getColor(context, R.color.text_primary));
        textView.setLineSpacing(dp(context, 3), 1.0f);
        return textView;
    }

    public static TextView createMutedText(Context context) {
        TextView textView = createBodyText(context);
        textView.setTextSize(14);
        textView.setTextColor(ContextCompat.getColor(context, R.color.text_secondary));
        return textView;
    }

    public static LinearLayout createCard(Context context) {
        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(context, 16), dp(context, 16), dp(context, 16), dp(context, 16));
        card.setBackground(createCardBackground(context));

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            card.setElevation(dp(context, 2));
        }

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        params.setMargins(0, 0, 0, dp(context, 14));
        card.setLayoutParams(params);

        return card;
    }

    public static void styleChart(View chart) {
        chart.setBackground(createCardBackground(chart.getContext()));
        chart.setPadding(dp(chart.getContext(), 8), dp(chart.getContext(), 8),
                dp(chart.getContext(), 8), dp(chart.getContext(), 8));

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            chart.setElevation(dp(chart.getContext(), 2));
        }
    }

    private static GradientDrawable createCardBackground(Context context) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(ContextCompat.getColor(context, R.color.card_background));
        drawable.setCornerRadius(dp(context, 8));
        drawable.setStroke(dp(context, 1), ContextCompat.getColor(context, R.color.divider_soft));
        return drawable;
    }

    public static int dp(Context context, int value) {
        return (int) (value * context.getResources().getDisplayMetrics().density + 0.5f);
    }
}
