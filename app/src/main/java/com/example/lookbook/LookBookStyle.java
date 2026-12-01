package com.example.lookbook;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.widget.Button;
import android.widget.TextView;
import androidx.core.content.res.ResourcesCompat;

/** Shared palette and view styling used across the LookBook screens. */
public final class LookBookStyle {
    private LookBookStyle() { }
    public static int ink(Context c) { return c.getColor(R.color.lb_ink); }
    public static int muted(Context c) { return c.getColor(R.color.lb_muted); }
    public static int rose(Context c) { return c.getColor(R.color.lb_rose); }
    public static int pink(Context c) { return c.getColor(R.color.lb_pink); }
    public static int paper(Context c) { return c.getColor(R.color.lb_paper); }
    public static int line(Context c) { return c.getColor(R.color.lb_line); }
    public static int dp(Context c, float value) { return (int)(c.getResources().getDisplayMetrics().density * value + .5f); }
    public static TextView text(Context c, String value, int size, int color, boolean bold) {
        TextView view = new TextView(c); view.setText(value); view.setTextSize(size); view.setTextColor(color);
        if (bold) {
            Typeface jua = ResourcesCompat.getFont(c, R.font.jua_regular);
            if (jua != null) view.setTypeface(jua);
        }
        return view;
    }
    public static Button primaryButton(Context c, String value, int rose) {
        Button button = new Button(c); button.setText(value); button.setTextSize(15); button.setAllCaps(false);
        Typeface jua = ResourcesCompat.getFont(c, R.font.jua_regular);
        if (jua != null) button.setTypeface(jua);
        button.setTextColor(Color.WHITE); button.setBackground(rounded(c, rose, 15)); return button;
    }
    public static GradientDrawable rounded(Context c, int color, int radiusDp) {
        GradientDrawable shape = new GradientDrawable(); shape.setColor(color); shape.setCornerRadius(dp(c, radiusDp)); return shape;
    }
    public static GradientDrawable outlined(Context c, int color, int stroke, int radiusDp) {
        GradientDrawable shape = rounded(c, color, radiusDp); shape.setStroke(dp(c, 1), stroke); return shape;
    }
}
