package com.weightloss.helper.app;

import com.weightloss.helper.domain.ai.TextAiService;
import com.weightloss.helper.domain.ai.VisionAiService;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Provider registry. Adding a model requires registering an adapter here.
 */
public final class AiModelRegistry {

    private final Map<String, TextAiService> textServices = new LinkedHashMap<>();
    private final Map<String, VisionAiService> visionServices = new LinkedHashMap<>();

    public void registerTextService(TextAiService service) {
        textServices.put(service.getProviderId(), service);
    }

    public void registerVisionService(VisionAiService service) {
        visionServices.put(service.getProviderId(), service);
    }

    public TextAiService getTextService(String providerId) {
        TextAiService service = textServices.get(providerId);
        if (service == null) {
            throw new IllegalArgumentException("Unknown text provider: " + providerId);
        }
        return service;
    }

    public VisionAiService getVisionService(String providerId) {
        VisionAiService service = visionServices.get(providerId);
        if (service == null) {
            throw new IllegalArgumentException("Unknown vision provider: " + providerId);
        }
        return service;
    }

    public void cancelAll() {
        for (TextAiService service : textServices.values()) {
            service.cancel();
        }
        for (VisionAiService service : visionServices.values()) {
            service.cancel();
        }
    }
}
