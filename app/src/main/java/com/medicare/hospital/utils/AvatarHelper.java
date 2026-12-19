package com.medicare.hospital.utils;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.text.TextUtils;
import android.widget.ImageView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.bitmap.CircleCrop;

public final class AvatarHelper {
    private static final int[] PALETTE = {
            0xFF2563EB, 0xFF0D9488, 0xFF4F46E5, 0xFF0284C7,
            0xFF7C3AED, 0xFF059669, 0xFFDC2626, 0xFFD97706
    };

    private AvatarHelper() {}

    public static void loadAvatar(Context context, ImageView imageView, String url, String displayName) {
        Drawable placeholder = createInitialsDrawable(context, displayName, 160);
        if (!TextUtils.isEmpty(url)) {
            Glide.with(context)
                    .load(url)
                    .transform(new CircleCrop())
                    .placeholder(placeholder)
                    .error(placeholder)
                    .into(imageView);
        } else {
            imageView.setImageDrawable(placeholder);
        }
    }

    public static Drawable createInitialsDrawable(Context context, String name, int sizePx) {
        Bitmap bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);

        String safe = (name == null || name.trim().isEmpty()) ? "M" : name.trim();
        int bgColor = PALETTE[Math.abs(safe.hashCode()) % PALETTE.length];

        Paint bg = new Paint(Paint.ANTI_ALIAS_FLAG);
        bg.setColor(bgColor);
        canvas.drawCircle(sizePx / 2f, sizePx / 2f, sizePx / 2f, bg);

        String initials = extractInitials(safe);
        Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
        text.setColor(Color.WHITE);
        text.setTextSize(sizePx * 0.38f);
        text.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD));
        text.setTextAlign(Paint.Align.CENTER);
        Paint.FontMetrics fm = text.getFontMetrics();
        float baseline = sizePx / 2f - (fm.ascent + fm.descent) / 2f;
        canvas.drawText(initials, sizePx / 2f, baseline, text);

        return new BitmapDrawable(context.getResources(), bitmap);
    }

    private static String extractInitials(String name) {
        String cleaned = name.replace("Dr.", "").replace("Dr ", "").trim();
        if (cleaned.isEmpty()) return "MC";
        String[] parts = cleaned.split("\\s+");
        if (parts.length == 1) {
            return parts[0].substring(0, Math.min(2, parts[0].length())).toUpperCase();
        }
        return ("" + parts[0].charAt(0) + parts[parts.length - 1].charAt(0)).toUpperCase();
    }
}
