package interview.guide.modules.knowledgebase.model;

import java.time.LocalDateTime;

/**
 * 会话列表查询行（JPQL 构造器投影）
 * 每个会话-知识库关联一行；无关联知识库时会话仍有一行，名称为 null
 */
public record RagChatSessionListRowDTO(
  Long id,
  String title,
  Integer messageCount,
  LocalDateTime updatedAt,
  Boolean isPinned,
  String knowledgeBaseName
) {
}
