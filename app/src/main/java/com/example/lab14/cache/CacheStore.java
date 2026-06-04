package com.example.lab14.cache;

import android.content.Context;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;

public final class CacheStore {

    private CacheStore() {}

    public static void write(Context context, String fileName, String content) throws Exception {
        File file = new File(context.getCacheDir(), fileName);

        try (FileOutputStream fos = new FileOutputStream(file)) {
            fos.write(content.getBytes(StandardCharsets.UTF_8));
        }
    }

    public static String read(Context context, String fileName) throws Exception {
        File file = new File(context.getCacheDir(), fileName);

        if (!file.exists()) {
            return null;
        }

        try (FileInputStream fis = new FileInputStream(file);
             ByteArrayOutputStream bos = new ByteArrayOutputStream()) {

            byte[] buffer = new byte[1024];
            int count;

            while ((count = fis.read(buffer)) != -1) {
                bos.write(buffer, 0, count);
            }

            return new String(bos.toByteArray(), StandardCharsets.UTF_8);
        }
    }

    public static int purge(Context context) {
        File[] files = context.getCacheDir().listFiles();

        if (files == null) {
            return 0;
        }

        int deleted = 0;

        for (File f : files) {
            if (deleteRecursive(f)) {
                deleted++;
            }
        }

        return deleted;
    }

    private static boolean deleteRecursive(File file) {
        if (file == null || !file.exists()) {
            return false;
        }

        if (file.isDirectory()) {
            File[] children = file.listFiles();

            if (children != null) {
                for (File child : children) {
                    deleteRecursive(child);
                }
            }
        }

        return file.delete();
    }
}