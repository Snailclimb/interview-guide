package interview.guide.modules.llmprovider.dto;

public record DefaultProviderResponse(
    String defaultProvider,
    String defaultEmbeddingProvider,
    String pendingEmbeddingProvider,
    boolean embeddingRebuildFailed
) {}
