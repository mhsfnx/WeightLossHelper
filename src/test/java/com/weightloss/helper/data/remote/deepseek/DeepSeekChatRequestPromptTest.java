package com.weightloss.helper.data.remote.deepseek;

import com.google.gson.Gson;
import com.weightloss.helper.domain.model.AiTimeContext;
import com.weightloss.helper.domain.model.ChatMessage;
import com.weightloss.helper.domain.model.DailyDietContext;

import org.junit.Test;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Collections;

import static org.junit.Assert.assertTrue;

public final class DeepSeekChatRequestPromptTest {

    @Test
    public void includesHumanPersonaAndSystemClockSnapshot() {
        ZonedDateTime fixed = ZonedDateTime.of(
                2026,
                12,
                2,
                15,
                30,
                0,
                0,
                ZoneId.of("Asia/Shanghai"));
        DeepSeekChatRequest request = new DeepSeekChatRequest(
                Collections.singletonList(
                        new ChatMessage(ChatMessage.ROLE_USER, "刚刚吃了一碗面")),
                Collections.emptyList(),
                Collections.emptyList(),
                new DailyDietContext(0, Collections.emptyList()),
                AiTimeContext.at(
                        fixed.toInstant().toEpochMilli(),
                        fixed.getZone()));

        String json = new Gson().toJson(request);

        assertTrue(json.contains("温和、靠谱、懂一点营养的朋友"));
        assertTrue(json.contains("2026-12-02"));
        assertTrue(json.contains("15:30:00"));
        assertTrue(json.contains("Asia/Shanghai"));
        assertTrue(json.contains("不要使用模型记忆中的日期"));
        assertTrue(json.contains("2026-12-02；相对日期必须基于这个日期计算"));
    }
}
