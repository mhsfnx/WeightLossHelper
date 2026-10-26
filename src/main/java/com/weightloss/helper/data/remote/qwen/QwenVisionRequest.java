package com.weightloss.helper.data.remote.qwen;

import com.google.gson.annotations.SerializedName;

import java.util.ArrayList;
import java.util.List;

/**
 * One image-analysis request for Qwen-VL.
 */
public final class QwenVisionRequest {

    private static final String ANALYSIS_PROMPT =
            "你是只负责图片识别的视觉分析器，不要聊天。"
                    + "分析用户上传的全部图片，只返回一个 JSON 对象，不要使用 Markdown 代码块。"
                    + "JSON 格式必须是："
                    + "{\"is_food\":true或false,"
                    + "\"summary\":\"图片内容概述\","
                    + "\"food_items\":[{\"name\":\"食物名称\","
                    + "\"components\":[\"组成元素\"],"
                    + "\"portion\":\"份量描述\","
                    + "\"estimated_weight_g\":数字或null,"
                    + "\"estimated_calories_kcal\":数字或null,"
                    + "\"protein_g\":数字或null,"
                    + "\"fat_g\":数字或null,"
                    + "\"carbs_g\":数字或null}],"
                    + "\"image_features\":[\"场景、物体、颜色、文字或人物可见特征\"]}。"
                    + "只要任意图片包含食物，就把 is_food 设为 true，并逐个列出食物、组成和大致分量。"
                    + "非食物图片把 food_items 设为空数组，并在 image_features 中提供可用于后续问答的客观特征。"
                    + "无法确定的信息返回 null，不要猜测人物身份、地点或隐私信息。";

    private final String model;
    private final List<Message> messages;
    private final double temperature = 0.1;
    private final boolean stream = false;

    @SerializedName("max_tokens")
    private final int maxTokens = 1200;

    public QwenVisionRequest(
            String model,
            List<String> imageDataUris,
            String userText) {
        this.model = model;
        List<ContentPart> content = new ArrayList<>();
        String textPrompt = ANALYSIS_PROMPT
                + (userText == null || userText.trim().isEmpty()
                ? ""
                : " 用户文字描述，仅用于辅助理解：" + userText.trim());
        content.add(new ContentPart("text", textPrompt, null));
        for (String imageDataUri : imageDataUris) {
            content.add(new ContentPart(
                    "image_url",
                    null,
                    new ImageUrl(imageDataUri)));
        }
        messages = new ArrayList<>();
        messages.add(new Message("user", content));
    }

    private static final class Message {
        private final String role;
        private final List<ContentPart> content;

        private Message(String role, List<ContentPart> content) {
            this.role = role;
            this.content = content;
        }
    }

    private static final class ContentPart {
        private final String type;
        private final String text;

        @SerializedName("image_url")
        private final ImageUrl imageUrl;

        private ContentPart(String type, String text, ImageUrl imageUrl) {
            this.type = type;
            this.text = text;
            this.imageUrl = imageUrl;
        }
    }

    private static final class ImageUrl {
        private final String url;

        private ImageUrl(String url) {
            this.url = url;
        }
    }
}
