package com.weightloss.helper.data.local.storage;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;

import androidx.core.content.FileProvider;

import com.weightloss.helper.domain.model.ChatImageAttachment;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Stores chat images under app-private files so source URIs can expire safely.
 */
public final class LocalChatImageStore implements ChatImageStore {

    private static final String LEGACY_IMAGE_DIRECTORY = "chat_images";
    private static final String IMAGE_DIRECTORY = "chat_media";
    private static final int BUFFER_SIZE = 16 * 1024;

    private final Context context;
    private final File imageDirectory;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final AtomicInteger generation = new AtomicInteger();

    public LocalChatImageStore(Context context) {
        this.context = context.getApplicationContext();
        imageDirectory = new File(this.context.getFilesDir(), IMAGE_DIRECTORY);
    }

    @Override
    public void persistAll(List<Uri> sourceUris, PersistCallback callback) {
        int requestGeneration = generation.get();
        List<Uri> sources = new ArrayList<>(sourceUris);
        executor.execute(() -> {
            List<ChatImageAttachment> saved = new ArrayList<>(sources.size());
            List<File> createdFiles = new ArrayList<>(sources.size());
            try {
                if (!imageDirectory.exists() && !imageDirectory.mkdirs()) {
                    throw new IOException("Unable to create chat image directory.");
                }
                for (int index = 0; index < sources.size(); index++) {
                    if (requestGeneration != generation.get()) {
                        throw new IOException("Image storage was cleared.");
                    }
                    File destination = new File(
                            imageDirectory,
                            "chat_" + System.currentTimeMillis()
                                    + "_" + UUID.randomUUID().toString() + ".img");
                    createdFiles.add(destination);
                    copy(sourceUris.get(index), destination);
                    saved.add(new ChatImageAttachment(destination.getName(), index));
                }
                if (requestGeneration != generation.get()) {
                    throw new IOException("Image storage was cleared.");
                }
                List<ChatImageAttachment> result = saved;
                mainHandler.post(() -> callback.onSaved(result));
            } catch (IOException | RuntimeException error) {
                for (File file : createdFiles) {
                    deleteQuietly(file);
                }
                mainHandler.post(() -> callback.onError(error));
            }
        });
    }

    @Override
    public void loadThumbnail(
            String storageKey,
            int requestedSize,
            ThumbnailCallback callback) {
        executor.execute(() -> {
            File source = resolve(storageKey);
            Bitmap bitmap = null;
            if (source != null && source.isFile()) {
                BitmapFactory.Options bounds = new BitmapFactory.Options();
                bounds.inJustDecodeBounds = true;
                BitmapFactory.decodeFile(source.getAbsolutePath(), bounds);
                if (bounds.outWidth > 0 && bounds.outHeight > 0) {
                    int sampleSize = 1;
                    while (bounds.outWidth / sampleSize > requestedSize * 2
                            || bounds.outHeight / sampleSize > requestedSize * 2) {
                        sampleSize *= 2;
                    }
                    BitmapFactory.Options options = new BitmapFactory.Options();
                    options.inSampleSize = sampleSize;
                    bitmap = BitmapFactory.decodeFile(source.getAbsolutePath(), options);
                }
            }
            Bitmap result = bitmap;
            mainHandler.post(() -> callback.onLoaded(result));
        });
    }

    @Override
    public Uri uriFor(ChatImageAttachment image) {
        File file = resolve(image.getStorageKey());
        if (file == null) {
            throw new IllegalArgumentException("Invalid chat image storage key.");
        }
        return FileProvider.getUriForFile(
                context,
                context.getPackageName() + ".fileprovider",
                file);
    }

    @Override
    public void deleteAllSync() throws IOException {
        generation.incrementAndGet();
        File filesRoot = context.getFilesDir();
        deleteDirectory(imageDirectory, filesRoot);
        deleteDirectory(
                new File(filesRoot, LEGACY_IMAGE_DIRECTORY),
                filesRoot);
        deleteDirectory(
                new File(context.getCacheDir(), "chat_drafts"),
                context.getCacheDir());
    }

    private void copy(Uri sourceUri, File destination) throws IOException {
        try (InputStream input = context.getContentResolver().openInputStream(sourceUri)) {
            if (input == null) {
                throw new IOException("Unable to open selected image.");
            }
            try (FileOutputStream output = new FileOutputStream(destination)) {
                byte[] buffer = new byte[BUFFER_SIZE];
                int count;
                while ((count = input.read(buffer)) != -1) {
                    output.write(buffer, 0, count);
                }
            }
        }
        if (destination.length() == 0) {
            deleteQuietly(destination);
            throw new IOException("Selected image is empty.");
        }
    }

    private File resolve(String storageKey) {
        if (storageKey == null || storageKey.isEmpty()) {
            return null;
        }
        try {
            File root = imageDirectory.getCanonicalFile();
            File candidate = new File(root, storageKey).getCanonicalFile();
            String rootPath = root.getPath() + File.separator;
            return candidate.getPath().startsWith(rootPath) ? candidate : null;
        } catch (IOException error) {
            return null;
        }
    }

    private void deleteDirectory(File directory, File allowedRoot) throws IOException {
        if (!directory.exists()) {
            return;
        }
        File canonicalDirectory = directory.getCanonicalFile();
        File canonicalRoot = allowedRoot.getCanonicalFile();
        String rootPath = canonicalRoot.getPath() + File.separator;
        if (!canonicalDirectory.getPath().startsWith(rootPath)) {
            throw new IOException("Refusing to delete outside app storage.");
        }
        File[] children = canonicalDirectory.listFiles();
        if (children == null) {
            throw new IOException("Unable to list chat image directory.");
        }
        for (File child : children) {
            if (child.isDirectory()) {
                deleteDirectory(child, canonicalRoot);
            } else {
                deleteQuietly(child);
            }
        }
        if (!canonicalDirectory.delete() && canonicalDirectory.exists()) {
            throw new IOException("Unable to delete chat image directory.");
        }
    }

    private void deleteQuietly(File file) {
        if (file != null && file.exists()) {
            //noinspection ResultOfMethodCallIgnored
            file.delete();
        }
    }
}
