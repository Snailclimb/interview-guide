package interview.guide.modules.knowledgebase.model;

/**
 * 知识库ID与名称的精简投影（Repository 批量查询用）
 */
public record KnowledgeBaseNameDTO(
    Long id,
    String name
) {
}
