package com.example.assignment_1.util;

import android.content.ContentResolver;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.media.ExifInterface;
import android.net.Uri;

import androidx.annotation.Nullable;
import androidx.annotation.WorkerThread;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.UUID;

/**
 * Copies picked photos into the app's private storage and loads them back at a size that
 * fits the screen. A gallery Uri can lose its read permission after the app restarts, so the
 * database stores the path of our own copy instead of the Uri.
 */
public final class ImageUtils {

    private static final int MAX_SAVED_SIZE = 1280;
    private static final String IMAGES_DIR = "task_images";

    private ImageUtils() {}

    /** Saves a downscaled, correctly rotated JPEG copy of {@code uri}; returns its path or null. */
    @WorkerThread
    @Nullable
    public static String copyToAppStorage(Context context, Uri uri) {
        ContentResolver resolver = context.getContentResolver();
        try {
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            try (InputStream in = resolver.openInputStream(uri)) {
                BitmapFactory.decodeStream(in, null, bounds);
            }
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null;

            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inSampleSize = sampleSize(bounds.outWidth, bounds.outHeight, MAX_SAVED_SIZE);
            Bitmap bitmap;
            try (InputStream in = resolver.openInputStream(uri)) {
                bitmap = BitmapFactory.decodeStream(in, null, options);
            }
            if (bitmap == null) return null;

            int rotation;
            try (InputStream in = resolver.openInputStream(uri)) {
                rotation = in == null ? 0 : rotationDegrees(new ExifInterface(in));
            } catch (IOException e) {
                rotation = 0;
            }
            if (rotation != 0) {
                Matrix matrix = new Matrix();
                matrix.postRotate(rotation);
                Bitmap rotated = Bitmap.createBitmap(bitmap, 0, 0,
                        bitmap.getWidth(), bitmap.getHeight(), matrix, true);
                if (rotated != bitmap) bitmap.recycle();
                bitmap = rotated;
            }

            File dir = new File(context.getFilesDir(), IMAGES_DIR);
            if (!dir.exists() && !dir.mkdirs()) return null;
            File out = new File(dir, UUID.randomUUID() + ".jpg");
            try (OutputStream os = new FileOutputStream(out)) {
                bitmap.compress(Bitmap.CompressFormat.JPEG, 85, os);
            } finally {
                bitmap.recycle();
            }
            return out.getAbsolutePath();
        } catch (IOException | SecurityException e) {
            return null;
        }
    }

    /** Decodes a saved image at roughly {@code reqSize} pixels on its longest side. */
    @Nullable
    public static Bitmap loadScaled(@Nullable String path, int reqSize) {
        if (path == null || !new File(path).exists()) return null;
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(path, bounds);
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inSampleSize = sampleSize(bounds.outWidth, bounds.outHeight, reqSize);
        return BitmapFactory.decodeFile(path, options);
    }

    private static int sampleSize(int width, int height, int reqSize) {
        int sample = 1;
        while (Math.max(width, height) / (sample * 2) >= reqSize) {
            sample *= 2;
        }
        return sample;
    }

    private static int rotationDegrees(ExifInterface exif) {
        switch (exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
            case ExifInterface.ORIENTATION_ROTATE_90: return 90;
            case ExifInterface.ORIENTATION_ROTATE_180: return 180;
            case ExifInterface.ORIENTATION_ROTATE_270: return 270;
            default: return 0;
        }
    }
}
