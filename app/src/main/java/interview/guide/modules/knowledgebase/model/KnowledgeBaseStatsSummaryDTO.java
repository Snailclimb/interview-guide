package interview.guide.modules.knowledgebase.model;

/**
 * 知识库表的聚合统计投影，由一条聚合查询取出（空表时各项为 0）
 * 总提问次数来自聊天消息表，不在其中
 */
public record KnowledgeBaseStatsSummaryDTO(
    long totalCount,           // 知识库总数
    long totalAccessCount,     // 总访问次数
    long completedCount,       // 已完成向量化数量
    long processingCount       // 处理中数量
) {
}
