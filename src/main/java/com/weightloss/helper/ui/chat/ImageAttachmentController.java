package com.weightloss.helper.ui.chat;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.provider.MediaStore;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.content.FileProvider;

import com.weightloss.helper.R;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

/**
 * Owns image capture, gallery selection, and the pending-attachment strip.
 */
public final class ImageAttachmentController {

    public static final int REQUEST_CAMERA_PERMISSION = 1001;
    public static final int REQUEST_TAKE_PHOTO = 1002;
    public static final int REQUEST_PICK_IMAGE = 1003;
    private static final int MAX_IMAGES = 4;

    private final Activity activity;
    private final View attachmentPanel;
    private final LinearLayout pendingImagesContainer;
    private final TextView pendingImagesLabel;
    private final List<ImageAttachment> pendingImages = new ArrayList<>();
    private final List<File> pendingCameraFiles = new ArrayList<>();

    private boolean inputEnabled;
    private File pendingCameraFile;
    private Uri pendingCameraUri;

    public ImageAttachmentController(Activity activity, View root) {
        this.activity = activity;
        attachmentPanel = root.findViewById(R.id.chat_attachment_panel);
        pendingImagesContainer = root.findViewById(R.id.chat_pending_images);
        pendingImagesLabel = root.findViewById(R.id.chat_pending_label);

        root.findViewById(R.id.chat_camera)
                .setOnClickListener(view -> showImageSourceDialog());
        root.findViewById(R.id.chat_add_more_photo)
                .setOnClickListener(view -> showImageSourceDialog());
        root.findViewById(R.id.chat_cancel_attachments)
                .setOnClickListener(view -> clearPending(true));
    }

    public void setInputEnabled(boolean enabled) {
        inputEnabled = enabled;
        View camera = activity.findViewById(R.id.chat_camera);
        View addMore = activity.findViewById(R.id.chat_add_more_photo);
        camera.setEnabled(enabled);
        addMore.setEnabled(enabled);
        camera.setAlpha(enabled ? 1f : 0.45f);
        addMore.setAlpha(enabled ? 1f : 0.45f);
    }

    public boolean hasPendingImages() {
        return !pendingImages.isEmpty();
    }

    public List<ImageAttachment> takePendingImages() {
        List<ImageAttachment> result = new ArrayList<>(pendingImages);
        clearPending(false);
        return result;
    }

    public boolean onRequestPermissionsResult(
            int requestCode,
            int[] grantResults) {
        if (requestCode != REQUEST_CAMERA_PERMISSION) {
            return false;
        }
        if (grantResults.length > 0
                && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            openCamera();
        } else {
            Toast.makeText(
                    activity,
                    R.string.chat_camera_permission_denied,
                    Toast.LENGTH_SHORT).show();
        }
        return true;
    }

    public boolean onActivityResult(int requestCode, int resultCode, Intent data) {
        if (requestCode == REQUEST_TAKE_PHOTO) {
            Uri capturedUri = pendingCameraUri;
            File capturedFile = pendingCameraFile;
            pendingCameraUri = null;
            pendingCameraFile = null;
            if (resultCode == Activity.RESULT_OK && capturedUri != null) {
                if (!queueSelectedImage(capturedUri, capturedFile)) {
                    deleteFile(capturedFile);
                }
            } else {
                deleteFile(capturedFile);
            }
            return true;
        }

        if (requestCode == REQUEST_PICK_IMAGE
                && resultCode == Activity.RESULT_OK
                && data != null) {
            Uri selectedUri = data.getData();
            if (selectedUri == null) {
                return true;
            }
            if ((data.getFlags() & Intent.FLAG_GRANT_READ_URI_PERMISSION) != 0) {
                try {
                    activity.getContentResolver().takePersistableUriPermission(
                            selectedUri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
                } catch (SecurityException ignored) {
                    // The current runtime grant is sufficient for this session.
                }
            }
            queueSelectedImage(selectedUri, null);
            return true;
        }
        return false;
    }

    public void dispose() {
        clearPending(true);
        deleteFile(pendingCameraFile);
        pendingCameraFile = null;
        pendingCameraUri = null;
    }

    private void showImageSourceDialog() {
        if (!inputEnabled) {
            return;
        }
        if (pendingImages.size() >= MAX_IMAGES) {
            Toast.makeText(activity, R.string.chat_max_images, Toast.LENGTH_SHORT).show();
            return;
        }
        String[] options = {
                activity.getString(R.string.chat_take_photo),
                activity.getString(R.string.chat_choose_gallery)
        };
        new AlertDialog.Builder(activity)
                .setTitle(R.string.chat_add_image_title)
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        openCamera();
                    } else {
                        openGallery();
                    }
                })
                .setNegativeButton(R.string.api_cancel, null)
                .show();
    }

    private void openCamera() {
        if (activity.checkSelfPermission(Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {
            activity.requestPermissions(
                    new String[]{Manifest.permission.CAMERA},
                    REQUEST_CAMERA_PERMISSION);
            return;
        }

        File directory = new File(activity.getCacheDir(), "chat_drafts");
        if (!directory.exists() && !directory.mkdirs()) {
            Toast.makeText(activity, R.string.chat_image_failed, Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            pendingCameraFile = File.createTempFile("camera_", ".jpg", directory);
            pendingCameraUri = FileProvider.getUriForFile(
                    activity,
                    activity.getPackageName() + ".fileprovider",
                    pendingCameraFile);
            Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
            intent.putExtra(MediaStore.EXTRA_OUTPUT, pendingCameraUri);
            intent.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            activity.startActivityForResult(intent, REQUEST_TAKE_PHOTO);
        } catch (IOException | ActivityNotFoundException error) {
            deleteFile(pendingCameraFile);
            pendingCameraFile = null;
            pendingCameraUri = null;
            Toast.makeText(activity, R.string.chat_camera_unavailable, Toast.LENGTH_SHORT).show();
        }
    }

    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("image/*");
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        intent.addFlags(Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
        activity.startActivityForResult(intent, REQUEST_PICK_IMAGE);
    }

    private boolean queueSelectedImage(Uri imageUri, File cameraFile) {
        if (pendingImages.size() >= MAX_IMAGES) {
            Toast.makeText(activity, R.string.chat_max_images, Toast.LENGTH_SHORT).show();
            return false;
        }
        Bitmap bitmap = decodeSampledBitmap(imageUri, dp(180));
        if (bitmap == null) {
            Toast.makeText(activity, R.string.chat_image_failed, Toast.LENGTH_SHORT).show();
            return false;
        }

        ImageAttachment item = new ImageAttachment(imageUri, bitmap, cameraFile);
        pendingImages.add(item);
        if (cameraFile != null) {
            pendingCameraFiles.add(cameraFile);
        }

        ImageView thumbnail = new ImageView(activity);
        thumbnail.setImageBitmap(bitmap);
        thumbnail.setScaleType(ImageView.ScaleType.CENTER_CROP);
        thumbnail.setBackgroundResource(R.drawable.bg_chat_image);
        thumbnail.setClipToOutline(true);
        thumbnail.setContentDescription(
                activity.getString(R.string.chat_image_content_description));
        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(dp(64), dp(64));
        params.setMargins(0, 0, dp(8), 0);
        pendingImagesContainer.addView(thumbnail, params);

        attachmentPanel.setVisibility(View.VISIBLE);
        pendingImagesLabel.setText(activity.getString(
                R.string.chat_pending_images, pendingImages.size()));
        return true;
    }

    private void clearPending(boolean deleteCameraFiles) {
        pendingImages.clear();
        pendingImagesContainer.removeAllViews();
        pendingImagesLabel.setText("");
        attachmentPanel.setVisibility(View.GONE);
        if (deleteCameraFiles) {
            for (File file : pendingCameraFiles) {
                deleteFile(file);
            }
        }
        pendingCameraFiles.clear();
    }

    private Bitmap decodeSampledBitmap(Uri uri, int requestedSize) {
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        try (InputStream input = activity.getContentResolver().openInputStream(uri)) {
            BitmapFactory.decodeStream(input, null, bounds);
        } catch (IOException | SecurityException error) {
            return null;
        }
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
            return null;
        }

        int sampleSize = 1;
        while (bounds.outWidth / sampleSize > requestedSize * 2
                || bounds.outHeight / sampleSize > requestedSize * 2) {
            sampleSize *= 2;
        }
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inSampleSize = sampleSize;
        try (InputStream input = activity.getContentResolver().openInputStream(uri)) {
            return BitmapFactory.decodeStream(input, null, options);
        } catch (IOException | SecurityException error) {
            return null;
        }
    }

    private void deleteFile(File file) {
        if (file != null && file.exists()) {
            //noinspection ResultOfMethodCallIgnored
            file.delete();
        }
    }

    private int dp(int value) {
        return Math.round(value * activity.getResources().getDisplayMetrics().density);
    }

    public static final class ImageAttachment {
        private final Uri uri;
        private final Bitmap bitmap;
        private final File temporaryFile;

        private ImageAttachment(Uri uri, Bitmap bitmap, File temporaryFile) {
            this.uri = uri;
            this.bitmap = bitmap;
            this.temporaryFile = temporaryFile;
        }

        public Uri getUri() {
            return uri;
        }

        public Bitmap getBitmap() {
            return bitmap;
        }

        public void deleteTemporaryFile() {
            if (temporaryFile != null && temporaryFile.exists()) {
                //noinspection ResultOfMethodCallIgnored
                temporaryFile.delete();
            }
        }
    }
}
