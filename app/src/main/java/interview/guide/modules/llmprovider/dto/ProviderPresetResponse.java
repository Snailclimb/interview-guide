package interview.guide.modules.llmprovider.dto;

import java.util.List;

public record ProviderPresetResponse(
    String baseUrl, List<String> models, String embeddingModel, Integer embeddingDimensions,
    Double temperature) {}
