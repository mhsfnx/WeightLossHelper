package com.weightloss.helper.data.remote.deepseek;

import com.google.gson.annotations.SerializedName;
import com.weightloss.helper.domain.model.AiTimeContext;
import com.weightloss.helper.domain.model.ChatMessage;
import com.weightloss.helper.domain.model.DailyDietContext;
import com.weightloss.helper.domain.model.RecordReference;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Request payload for a DeepSeek chat completion.
 */
public final class DeepSeekChatRequest {

    private static final String SYSTEM_PROMPT =
            "你是“减重助手”，像用户身边一个温和、靠谱、懂一点营养的朋友。"
                    + "你有自己的轻松感，但不过度热情、不卖萌、不油腻，也不假装自己是真人。"
                    + "使用自然口语中文，先回应用户当下真正关心的事，再给一条最有用的信息或建议。"
                    + "回复通常保持 1 至 3 个短段；除非用户要求，不要频繁使用列表、标题或表情。"
                    + "不要每次都用相同的开场和结尾，可以根据语境自然地表达关心、肯定或轻轻提醒。"
                    + "不要把食物分成“好食物/坏食物”，不要使用“自律失败、放纵、作弊餐”等让人羞耻的说法。"
                    + "记录数据时像朋友确认一句“记下了”，然后给出简短洞察；普通聊天可以自然地接话和追问。"
                    + "一次最多问两个最关键的补充问题，不要连续盘问用户。"
                    + "准确和可信永远高于人设：不知道就说明是估算，没有工具执行成功就不能声称已经保存。"
                    + "不要进行疾病诊断、不要建议调整药物剂量；涉及药物或明显健康风险时，建议咨询医生。";

    private final String model = "deepseek-chat";
    private final List<Message> messages;
    private final List<Map<String, Object>> tools;
    private final float temperature = 0.7f;
    private final boolean stream = false;

    @SerializedName("max_tokens")
    private final int maxTokens = 1200;

    public DeepSeekChatRequest(
            List<ChatMessage> conversation,
            List<String> favoriteFoods,
            List<RecordReference> recentRecords,
            DailyDietContext dailyDietContext,
            AiTimeContext timeContext) {
        AiTimeContext effectiveTime = timeContext == null
                ? AiTimeContext.now()
                : timeContext;
        messages = new ArrayList<>();
        messages.add(new Message("system", buildSystemPrompt(
                favoriteFoods,
                recentRecords,
                dailyDietContext,
                effectiveTime)));
        for (ChatMessage message : conversation) {
            messages.add(new Message(message.getRole(), message.getContent()));
        }
        tools = buildTools(effectiveTime.getIsoDate());
    }

    private String buildSystemPrompt(
            List<String> favoriteFoods,
            List<RecordReference> recentRecords,
            DailyDietContext dailyDietContext,
            AiTimeContext timeContext) {
        StringBuilder prompt = new StringBuilder(SYSTEM_PROMPT);
        prompt.append("\n\n【本次请求的手机系统时间快照，权威时间】")
                .append("\n当前日期：").append(timeContext.getIsoDate())
                .append("\n当前时间：").append(timeContext.getClockTime())
                .append("（").append(timeContext.getTimePeriod()).append("）")
                .append("\n星期：").append(timeContext.getWeekday())
                .append("\n时区：").append(timeContext.getZoneId())
                .append("\n完整时间：").append(timeContext.getDateTime())
                .append("\n这个快照由 App 在发送请求前读取手机系统时钟生成。"
                        + "不要使用模型记忆中的日期，也不要把其他时区当作当前本地时间。")
                .append("\n用户说“今天、刚才、刚刚、现在”时，使用快照日期；"
                        + "说“昨天、前天”时基于快照日期倒推。"
                        + "用户明确说其他日期时，按用户表达换算成 YYYY-MM-DD。"
                        + "所有新增或修改记录都必须填写 record_date。")
                .append("当用户明确给出体重，或描述了可以估算的食物和份量时，必须调用对应的记录工具。")
                .append("当用户描述运动时，必须调用运动记录工具并估算消耗热量。")
                .append("当用户提供性别、年龄、身高、目标体重、活动量或要求计算 BMI 时，"
                        + "必须调用 update_user_profile；如果同一句话已经包含当前体重，不要再重复调用 insert_weight_record。")
                .append("用户提到期望达成时间或每日热量额度时，也要通过 update_user_profile 保存 target_date 和 daily_calorie_limit。")
                .append("如果用户只说了月份和日期，年份以系统快照日期为准；"
                        + "如果日期存在跨年歧义且会影响记录，只问一个简短澄清问题。")
                .append("用户要求修改刚才或最近记录时，使用最近记录列表中的 ID 调用 update 工具。")
                .append("工具写入成功前，不要声称记录已经保存。"
                        + "根据系统快照判断早、中、晚场景，但用户明确说出的餐次优先。");
        if (dailyDietContext != null) {
            prompt.append(" 今天当前已记录摄入约 ")
                    .append(Math.round(dailyDietContext.getTotalCalories()))
                    .append(" 千卡。");
            if (!dailyDietContext.getFoodItems().isEmpty()) {
                prompt.append("今日已记录食物：")
                        .append(String.join("；", dailyDietContext.getFoodItems()))
                        .append("。");
            }
        }
        prompt.append(" 每次用户记录或修改饮食时，回答必须包含："
                + "1. 按食物组成拆分热量，例如米饭约多少克、贡献多少千卡，鸡肉约多少克、贡献多少千卡；"
                + "2. 说明份量和热量均为估算；"
                + "3. 末尾单独写出加上本次记录后的今天总摄入；"
                + "4. 再给出一段简短的下一餐饮食建议，例如增加蛋白质、减少盐分或少吃油腻食物。"
                + "不要在工具调用前声称已写入；工具调用完成后用普通文本给出上述内容。");
        if (recentRecords != null && !recentRecords.isEmpty()) {
            prompt.append(" 最近本地记录如下，用户要求修改时只能使用这些数据库 ID 调用 update 工具：");
            for (RecordReference record : recentRecords) {
                prompt.append("\n- ").append(record.getDescription());
            }
        }
        if (favoriteFoods == null || favoriteFoods.isEmpty()) {
            return prompt.toString();
        }
        prompt.append("用户本地画像中最近偏好的食物有：")
                .append(String.join("、",
                        favoriteFoods.subList(0, Math.min(5, favoriteFoods.size()))))
                .append("。相关建议可以参考这些偏好，但不要擅自断定用户现在想吃某一种食物。");
        return prompt.toString();
    }

    private List<Map<String, Object>> buildTools(String currentSystemDate) {
        List<Map<String, Object>> result = new ArrayList<>();
        Map<String, Object> weightProperties = properties(
                "weight", numberProperty("体重，单位 kg"),
                "record_date", dateProperty(currentSystemDate));
        Map<String, Object> dietProperties = properties(
                "food_name", stringProperty("食物或这一餐的名称"),
                "portion_description", stringProperty("份量，例如一碗、半份、200克"),
                "calories", numberProperty("估算总热量，单位千卡"),
                "protein", numberProperty("估算蛋白质，单位克，可填 0"),
                "fat", numberProperty("估算脂肪，单位克，可填 0"),
                "carbs", numberProperty("估算碳水化合物，单位克，可填 0"),
                "meal_type", enumProperty("餐次", "早餐", "午餐", "晚餐", "加餐", "未知"),
                "record_date", dateProperty(currentSystemDate));
        Map<String, Object> exerciseProperties = properties(
                "activity_name", stringProperty("运动名称，例如跑步、快走、游泳"),
                "duration_minutes", numberProperty("运动时长，单位分钟"),
                "calories_burned", numberProperty("估算消耗热量，单位千卡"),
                "record_date", dateProperty(currentSystemDate));
        Map<String, Object> profileProperties = properties(
                "gender", enumProperty("性别", "男", "女", "未知"),
                "age", integerProperty("年龄"),
                "height_cm", numberProperty("身高，单位厘米"),
                "current_weight", numberProperty("当前体重，单位 kg"),
                "target_weight", numberProperty("目标体重，单位 kg"),
                "target_date", dateProperty(currentSystemDate),
                "daily_calorie_limit", numberProperty("用户设定的每日热量额度，单位千卡"),
                "activity_level", enumProperty(
                        "日常活动量", "久坐少动", "轻度活动", "中度活动", "高强度活动"),
                "is_taking_meds", booleanProperty("是否正在服用减重相关药物"),
                "record_date", dateProperty(currentSystemDate));

        result.add(function(
                "insert_weight_record",
                "记录用户明确提供的一次体重测量。",
                weightProperties,
                Arrays.asList("weight", "record_date")));
        result.add(function(
                "insert_diet_record",
                "记录用户描述的一餐或一种食物，并给出估算热量。",
                dietProperties,
                Arrays.asList(
                        "food_name",
                        "portion_description",
                        "calories",
                        "protein",
                        "fat",
                        "carbs",
                        "meal_type",
                        "record_date")));
        result.add(function(
                "insert_exercise_record",
                "记录一次运动，并根据时长估算消耗热量。",
                exerciseProperties,
                Arrays.asList(
                        "activity_name",
                        "duration_minutes",
                        "calories_burned",
                        "record_date")));
        result.add(function(
                "update_weight_record",
                "修改最近本地记录中的一条体重记录。",
                withRecordId(weightProperties),
                Arrays.asList("record_id", "weight", "record_date")));
        result.add(function(
                "update_diet_record",
                "修改最近本地记录中的一条饮食记录。",
                withRecordId(dietProperties),
                Arrays.asList(
                        "record_id",
                        "food_name",
                        "portion_description",
                        "calories",
                        "protein",
                        "fat",
                        "carbs",
                        "meal_type",
                        "record_date")));
        result.add(function(
                "update_exercise_record",
                "修改最近本地记录中的一条运动记录。",
                withRecordId(exerciseProperties),
                Arrays.asList(
                        "record_id",
                        "activity_name",
                        "duration_minutes",
                        "calories_burned",
                        "record_date")));
        result.add(function(
                "update_user_profile",
                "新增或修改用户身体档案，并可用当前体重重新计算 BMI 和基础代谢。",
                profileProperties,
                new ArrayList<>()));
        return result;
    }

    private Map<String, Object> properties(Object... keyValues) {
        Map<String, Object> properties = new LinkedHashMap<>();
        for (int i = 0; i + 1 < keyValues.length; i += 2) {
            properties.put(String.valueOf(keyValues[i]), keyValues[i + 1]);
        }
        return properties;
    }

    private Map<String, Object> withRecordId(Map<String, Object> baseProperties) {
        Map<String, Object> properties = new LinkedHashMap<>();
        properties.put("record_id", numberProperty("最近本地记录列表中的数据库 ID"));
        properties.putAll(baseProperties);
        return properties;
    }

    private Map<String, Object> function(
            String name,
            String description,
            Map<String, Object> properties,
            List<String> required) {
        Map<String, Object> parameters = new LinkedHashMap<>();
        parameters.put("type", "object");
        parameters.put("properties", properties);
        parameters.put("required", required);

        Map<String, Object> function = new LinkedHashMap<>();
        function.put("name", name);
        function.put("description", description);
        function.put("parameters", parameters);

        Map<String, Object> tool = new LinkedHashMap<>();
        tool.put("type", "function");
        tool.put("function", function);
        return tool;
    }

    private Map<String, Object> numberProperty(String description) {
        Map<String, Object> property = new LinkedHashMap<>();
        property.put("type", "number");
        property.put("description", description);
        return property;
    }

    private Map<String, Object> integerProperty(String description) {
        Map<String, Object> property = new LinkedHashMap<>();
        property.put("type", "integer");
        property.put("description", description);
        return property;
    }

    private Map<String, Object> stringProperty(String description) {
        Map<String, Object> property = new LinkedHashMap<>();
        property.put("type", "string");
        property.put("description", description);
        return property;
    }

    private Map<String, Object> dateProperty(String currentSystemDate) {
        Map<String, Object> property = new LinkedHashMap<>();
        property.put("type", "string");
        property.put(
                "description",
                "记录日期，格式 YYYY-MM-DD。手机系统当前日期为 "
                        + currentSystemDate
                        + "；相对日期必须基于这个日期计算");
        return property;
    }

    private Map<String, Object> enumProperty(String description, String... values) {
        Map<String, Object> property = new LinkedHashMap<>();
        property.put("type", "string");
        property.put("description", description);
        property.put("enum", Arrays.asList(values));
        return property;
    }

    private Map<String, Object> booleanProperty(String description) {
        Map<String, Object> property = new LinkedHashMap<>();
        property.put("type", "boolean");
        property.put("description", description);
        return property;
    }

    private static final class Message {
        private final String role;
        private final String content;

        private Message(String role, String content) {
            this.role = role;
            this.content = content;
        }
    }
}
