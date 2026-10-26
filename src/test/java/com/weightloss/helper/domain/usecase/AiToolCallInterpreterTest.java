package com.weightloss.helper.domain.usecase;

import com.google.gson.Gson;
import com.weightloss.helper.data.remote.deepseek.DeepSeekChatResponse;
import com.weightloss.helper.data.remote.deepseek.DeepSeekChatResult;
import com.weightloss.helper.domain.model.RecordDraft;
import com.weightloss.helper.domain.model.RecordUpdate;
import com.weightloss.helper.domain.model.ProfileUpdate;

import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public final class AiToolCallInterpreterTest {

    @Test
    public void interpretsWeightAndDietToolCalls() {
        String json = """
                {
                  "choices": [{
                    "message": {
                      "content": null,
                      "tool_calls": [
                        {
                          "id": "weight-call",
                          "type": "function",
                          "function": {
                            "name": "insert_weight_record",
                            "arguments": "{\\"weight\\":72.5,\\"record_date\\":\\"2026-10-25\\"}"
                          }
                        },
                        {
                          "id": "diet-call",
                          "type": "function",
                          "function": {
                            "name": "insert_diet_record",
                            "arguments": "{\\"food_name\\":\\"面\\",\\"portion_description\\":\\"一碗\\",\\"calories\\":480,\\"protein\\":16,\\"fat\\":12,\\"carbs\\":72,\\"meal_type\\":\\"午餐\\",\\"record_date\\":\\"2026-10-25\\"}"
                          }
                        }
                      ]
                    }
                  }]
                }
                """;

        DeepSeekChatResponse response =
                new Gson().fromJson(json, DeepSeekChatResponse.class);
        DeepSeekChatResult result = response.toResult();
        List<RecordDraft> drafts =
                new AiToolCallInterpreter().interpret(result.getToolCalls());

        assertEquals(2, drafts.size());
        assertEquals(RecordDraft.Type.WEIGHT, drafts.get(0).getType());
        assertEquals(72.5d, drafts.get(0).getWeight(), 0.001d);
        assertTrue(drafts.get(0).getRecordDate() > 0);

        assertEquals(RecordDraft.Type.DIET, drafts.get(1).getType());
        assertTrue(drafts.get(1).getFoodName().contains("面"));
        assertEquals(480d, drafts.get(1).getCalories(), 0.001d);
        assertEquals("午餐", drafts.get(1).getMealType());
    }

    @Test
    public void interpretsExerciseInsertAndRecordUpdate() {
        String json = """
                {
                  "choices": [{
                    "message": {
                      "content": null,
                      "tool_calls": [
                        {
                          "id": "exercise-call",
                          "type": "function",
                          "function": {
                            "name": "insert_exercise_record",
                            "arguments": "{\\"activity_name\\":\\"跑步\\",\\"duration_minutes\\":30,\\"calories_burned\\":260,\\"record_date\\":\\"2026-10-25\\"}"
                          }
                        },
                        {
                          "id": "diet-update",
                          "type": "function",
                          "function": {
                            "name": "update_diet_record",
                            "arguments": "{\\"record_id\\":8,\\"food_name\\":\\"面\\",\\"portion_description\\":\\"半碗\\",\\"calories\\":280,\\"protein\\":9,\\"fat\\":7,\\"carbs\\":42,\\"meal_type\\":\\"午餐\\",\\"record_date\\":\\"2026-10-25\\"}"
                          }
                        }
                      ]
                    }
                  }]
                }
                """;

        DeepSeekChatResponse response =
                new Gson().fromJson(json, DeepSeekChatResponse.class);
        DeepSeekChatResult result = response.toResult();
        AiToolCallInterpreter interpreter = new AiToolCallInterpreter();
        List<RecordDraft> inserts = interpreter.interpret(result.getToolCalls());
        List<RecordUpdate> updates = interpreter.interpretUpdates(result.getToolCalls());

        assertEquals(1, inserts.size());
        assertEquals(RecordDraft.Type.EXERCISE, inserts.get(0).getType());
        assertEquals("跑步", inserts.get(0).getActivityName());
        assertEquals(260d, inserts.get(0).getCaloriesBurned(), 0.001d);

        assertEquals(1, updates.size());
        assertEquals(8L, updates.get(0).getRecordId());
        assertEquals(280d, updates.get(0).getCalories(), 0.001d);
        assertTrue(updates.get(0).getFoodName().contains("半碗"));
    }

    @Test
    public void interpretsProfileFactsForBmiCalculation() {
        String json = """
                {
                  "choices": [{
                    "message": {
                      "content": null,
                      "tool_calls": [{
                        "id": "profile-call",
                        "type": "function",
                        "function": {
                          "name": "update_user_profile",
                          "arguments": "{\\"age\\":20,\\"height_cm\\":180,\\"current_weight\\":72,\\"record_date\\":\\"2026-10-25\\"}"
                        }
                      }]
                    }
                  }]
                }
                """;

        DeepSeekChatResponse response =
                new Gson().fromJson(json, DeepSeekChatResponse.class);
        ProfileUpdate profile = new AiToolCallInterpreter()
                .interpretProfileUpdate(response.toResult().getToolCalls());

        assertEquals(Integer.valueOf(20), profile.getAge());
        assertEquals(Double.valueOf(180d), profile.getHeightCm());
        assertEquals(Double.valueOf(72d), profile.getCurrentWeight());
        assertTrue(profile.getRecordDate() > 0);
    }
}
