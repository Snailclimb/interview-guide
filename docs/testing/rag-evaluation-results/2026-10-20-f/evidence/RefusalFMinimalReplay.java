import interview.guide.modules.knowledgebase.service.RagRefusalDetector;
public class RefusalFMinimalReplay {
 public static void main(String[] args) {
  System.out.println("missing-value"+ "," + RagRefusalDetector.classify("无法回答 GMV。并未包含具体的 GMV 数值。"));
  System.out.println("missing-name"+ "," + RagRefusalDetector.classify("未包含线程池默认拒绝策略的具体名称信息。未说明默认直接抛异常的策略名称。"));
  System.out.println("other-context"+ "," + RagRefusalDetector.classify("无法回答 Kafka rebalance。其他检索片段中未包含 Kafka 消费者组相关的技术细节。"));
  System.out.println("scope-description"+ "," + RagRefusalDetector.classify("知识库中未收录项目组人员的具体联系方式。该文档为虚构的项目复盘文集，主要记录技术架构与工程实践，不涉及具体员工的个人隐私数据。"));
  System.out.println("all-context"+ "," + RagRefusalDetector.classify("无法回答 Elasticsearch 倒排索引写入流程。在全部检索到的文档片段中，均未包含 Elasticsearch 倒排索引写入流程、内部机制或相关技术细节的描述。"));
  System.out.println("language-background"+ "," + RagRefusalDetector.classify("无法回答 Rust 的 borrow checker。知识库主要聚焦于 Java 技术栈、JVM 原理及分布式系统架构，未包含 Rust 语言相关的特性描述。"));
  System.out.println("account-background"+ "," + RagRefusalDetector.classify("无法查询到真实云账号 ID。文档主要涵盖架构设计、工程规范及面试问答，不包含具体的基础设施凭证或账号标识。"));
 }
}
