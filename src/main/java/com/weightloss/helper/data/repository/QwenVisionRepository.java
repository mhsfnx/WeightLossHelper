package com.weightloss.helper.data.repository;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.util.Base64;
import android.util.Log;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.weightloss.helper.data.remote.qwen.QwenClient;
import com.weightloss.helper.data.remote.qwen.QwenVisionRequest;
import com.weightloss.helper.data.remote.qwen.QwenVisionResponse;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Compresses selected images locally and sends their data URIs to Qwen-VL.
 */
public final class QwenVisionRepository {

    private static final String TAG = "QwenVision";
    private static final String PRIMARY_MODEL = "qwen3-vl-plus";
    private static final String FALLBACK_MODEL = "qwen-vl-plus";
    private static final int MAX_IMAGE_EDGE = 1024;
    private static final ExecutorService IMAGE_EXECUTOR =
            Executors.newSingleThreadExecutor();

    private final Context context;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private volatile Call<QwenVisionResponse> activeCall;
    private volatile int generation;

    public QwenVisionRepository(Context context) {
        this.context = context.getApplicationContext();
    }

    public void analyze(
            String apiKey,
            List<Uri> imageUris,
            String userText,
            VisionCallback callback) {
        cancel();
        int requestGeneration = generation;
        IMAGE_EXECUTOR.execute(() -> {
            List<String> dataUris = new ArrayList<>(imageUris.size());
            try {
                for (Uri uri : imageUris) {
                    dataUris.add(toJpegDataUri(uri));
                }
            } catch (IOException | RuntimeException error) {
                if (requestGeneration == generation) {
                    mainHandler.post(() -> callback.onFailure(
                            VisionCallback.IMAGE_ERROR,
                            error.getMessage() == null ? "" : error.getMessage()));
                }
                return;
            }
            if (requestGeneration != generation) {
                return;
            }

            sendRequest(
                    apiKey,
                    dataUris,
                    userText,
                    PRIMARY_MODEL,
                    true,
                    requestGeneration,
                    callback);
        });
    }

    private void sendRequest(
            String apiKey,
            List<String> dataUris,
            String userText,
            String model,
            boolean allowFallback,
            int requestGeneration,
            VisionCallback callback) {
        if (requestGeneration != generation) {
            return;
        }
        QwenVisionRequest request = new QwenVisionRequest(model, dataUris, userText);
        Call<QwenVisionResponse> call = QwenClient.getApi()
                .analyze("Bearer " + apiKey, request);
        activeCall = call;
        call.enqueue(new Callback<QwenVisionResponse>() {
            @Override
            public void onResponse(
                    Call<QwenVisionResponse> ignored,
                    Response<QwenVisionResponse> response) {
                if (activeCall == call) {
                    activeCall = null;
                }
                if (requestGeneration != generation) {
                    return;
                }
                if (!response.isSuccessful()) {
                    String detail = readErrorDetail(response);
                    Log.w(TAG, "HTTP " + response.code() + " model=" + model
                            + " detail=" + detail);
                    if (allowFallback
                            && isModelError(response.code(), detail)) {
                        sendRequest(
                                apiKey,
                                dataUris,
                                userText,
                                FALLBACK_MODEL,
                                false,
                                requestGeneration,
                                callback);
                        return;
                    }
                    postFailure(callback, response.code(), detail);
                    return;
                }
                QwenVisionResponse body = response.body();
                String content = body == null ? "" : body.firstContent();
                if (content.isEmpty()) {
                    postFailure(callback, VisionCallback.EMPTY_RESULT,
                            "Qwen returned no text content.");
                } else {
                    mainHandler.post(() -> callback.onSuccess(content));
                }
            }

            @Override
            public void onFailure(Call<QwenVisionResponse> ignored, Throwable throwable) {
                if (activeCall == call) {
                    activeCall = null;
                }
                if (requestGeneration != generation) {
                    return;
                }
                postFailure(
                        callback,
                        throwable instanceof IOException
                                ? VisionCallback.NETWORK_ERROR
                                : VisionCallback.UNKNOWN_ERROR,
                        throwable.getMessage() == null ? "" : throwable.getMessage());
            }
        });
    }

    private boolean isModelError(int statusCode, String detail) {
        if (statusCode == 404) {
            return true;
        }
        if (statusCode != 400) {
            return false;
        }
        String normalized = detail.toLowerCase();
        return normalized.contains("model")
                || normalized.contains("not found")
                || normalized.contains("does not exist")
                || normalized.contains("unsupported");
    }

    private String readErrorDetail(Response<?> response) {
        if (response.errorBody() == null) {
            return "";
        }
        try {
            String raw = response.errorBody().string();
            JsonElement parsed = JsonParser.parseString(raw);
            if (parsed.isJsonObject()) {
                JsonObject object = parsed.getAsJsonObject();
                if (object.has("error") && object.get("error").isJsonObject()) {
                    JsonObject error = object.getAsJsonObject("error");
                    if (error.has("message")) {
                        return error.get("message").getAsString();
                    }
                    if (error.has("code")) {
                        return error.get("code").getAsString();
                    }
                }
                if (object.has("message")) {
                    return object.get("message").getAsString();
                }
            }
            return raw.length() > 300 ? raw.substring(0, 300) : raw;
        } catch (IOException | RuntimeException ignored) {
            return "";
        }
    }

    private void postFailure(
            VisionCallback callback,
            int statusCode,
            String detail) {
        String safeDetail = detail == null ? "" : detail
                .replaceAll("(?i)bearer\\s+\\S+", "Bearer ***");
        mainHandler.post(() -> callback.onFailure(statusCode, safeDetail));
    }

    public void cancel() {
        generation++;
        if (activeCall != null && !activeCall.isExecuted()) {
            activeCall.cancel();
        }
        activeCall = null;
    }

    private String toJpegDataUri(Uri uri) throws IOException {
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        try (InputStream input = context.getContentResolver().openInputStream(uri)) {
            if (input == null) {
                throw new IOException("Unable to open image.");
            }
            BitmapFactory.decodeStream(input, null, bounds);
        }
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
            throw new IOException("Invalid image.");
        }

        int sampleSize = 1;
        while (bounds.outWidth / sampleSize > MAX_IMAGE_EDGE * 2
                || bounds.outHeight / sampleSize > MAX_IMAGE_EDGE * 2) {
            sampleSize *= 2;
        }
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inSampleSize = sampleSize;
        Bitmap decoded;
        try (InputStream input = context.getContentResolver().openInputStream(uri)) {
            if (input == null) {
                throw new IOException("Unable to open image.");
            }
            decoded = BitmapFactory.decodeStream(input, null, options);
        }
        if (decoded == null) {
            throw new IOException("Unable to decode image.");
        }

        Bitmap scaled = decoded;
        int longEdge = Math.max(decoded.getWidth(), decoded.getHeight());
        if (longEdge > MAX_IMAGE_EDGE) {
            float ratio = MAX_IMAGE_EDGE / (float) longEdge;
            scaled = Bitmap.createScaledBitmap(
                    decoded,
                    Math.max(1, Math.round(decoded.getWidth() * ratio)),
                    Math.max(1, Math.round(decoded.getHeight() * ratio)),
                    true);
        }

        ByteArrayOutputStream output = new ByteArrayOutputStream();
        if (!scaled.compress(Bitmap.CompressFormat.JPEG, 80, output)) {
            throw new IOException("Unable to compress image.");
        }
        if (scaled != decoded) {
            scaled.recycle();
        }
        decoded.recycle();
        return "data:image/jpeg;base64,"
                + Base64.encodeToString(output.toByteArray(), Base64.NO_WRAP);
    }

    public interface VisionCallback {
        int NETWORK_ERROR = 0;
        int EMPTY_RESULT = -1;
        int UNKNOWN_ERROR = -2;
        int IMAGE_ERROR = -3;

        void onSuccess(String analysis);

        void onFailure(int statusCode, String detail);
    }
}
