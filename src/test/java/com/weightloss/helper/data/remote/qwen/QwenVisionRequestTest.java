package com.weightloss.helper.data.remote.qwen;

import com.google.gson.Gson;

import org.junit.Test;

import java.util.Arrays;

import static org.junit.Assert.assertTrue;

public final class QwenVisionRequestTest {

    @Test
    public void serializesImageAsOpenAiCompatibleDataUrl() {
        QwenVisionRequest request = new QwenVisionRequest(
                "qwen3-vl-plus",
                Arrays.asList("data:image/jpeg;base64,abc123"),
                "这是什么食物");

        String json = new Gson().toJson(request);

        assertTrue(json.contains("\"model\":\"qwen3-vl-plus\""));
        assertTrue(json.contains("\"type\":\"image_url\""));
        assertTrue(json.contains("\"url\":\"data:image/jpeg;base64,abc123\""));
        assertTrue(json.contains("这是什么食物"));
    }
}
