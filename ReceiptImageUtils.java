package com.example.biztogether;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.widget.ImageView;

import java.io.IOException;
import java.io.InputStream;

public class ReceiptImageUtils {
    private ReceiptImageUtils() {
    }

    public static boolean display(Context context, ImageView imageView, Uri uri) {
        if (uri == null) {
            imageView.setImageDrawable(null);
            return false;
        }
        try (InputStream boundsStream = context.getContentResolver().openInputStream(uri)) {
            if (boundsStream == null) {
                return false;
            }
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            BitmapFactory.decodeStream(boundsStream, null, bounds);
            int width = Math.max(imageView.getWidth(), 512);
            int height = Math.max(imageView.getHeight(), 512);
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inSampleSize = sampleSize(bounds, width, height);
            options.inPreferredConfig = Bitmap.Config.RGB_565;
            try (InputStream imageStream = context.getContentResolver().openInputStream(uri)) {
                if (imageStream == null) {
                    return false;
                }
                Bitmap bitmap = BitmapFactory.decodeStream(imageStream, null, options);
                if (bitmap == null) {
                    return false;
                }
                imageView.setImageBitmap(bitmap);
                return true;
            }
        } catch (IOException exception) {
            return false;
        }
    }

    private static int sampleSize(BitmapFactory.Options bounds, int requestedWidth, int requestedHeight) {
        int sample = 1;
        if (bounds.outHeight > requestedHeight || bounds.outWidth > requestedWidth) {
            int halfHeight = bounds.outHeight / 2;
            int halfWidth = bounds.outWidth / 2;
            while (halfHeight / sample >= requestedHeight && halfWidth / sample >= requestedWidth) {
                sample *= 2;
            }
        }
        return Math.max(sample, 1);
    }
}
