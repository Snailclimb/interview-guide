package interview.guide.rag;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import org.xml.sax.SAXParseException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("固定回归证据必须来自新鲜、完整且未跳过的 JUnit XML")
class RagRegressionEvidenceTest {
  @TempDir Path directory;
  private static final Map<String, Object> START = Map.of("sourceSha256", "test-source", "startedAt", "2026-10-19T00:00:00Z");
  private static final Map<String, Object> END = Map.of("sourceSha256", "test-source");

  private void xml(String child) throws Exception {
    for (String name : List.of("RagRefusalDetectorTest", "KnowledgeBaseQueryServiceTest")) {
      Files.writeString(directory.resolve(name + ".xml"), "<testsuite name=\"中文显示名\"><testcase classname=\"synthetic." + name
          + "\" name=\"synthetic\">" + child + "</testcase></testsuite>");
    }
  }

  @Test
  @DisplayName("完整 XML 可取证，源码中途变化则不可取证")
  void complete() throws Exception {
    xml("");
    var evidence = RagRegressionEvidence.collect(START, END, directory);
    assertThat(evidence).containsEntry("status", "PASS");
    assertThat(RagRegressionEvidence.valid(evidence, "test-source")).isTrue();
    assertThat(RagRegressionEvidence.valid(evidence, "other-source")).isFalse();
    assertThat(RagRegressionEvidence.collect(START, Map.of("sourceSha256", "changed"), directory))
        .containsEntry("status", "INCOMPLETE");
  }

  @ParameterizedTest
  @ValueSource(strings = {"<failure/>", "<error/>", "<skipped/>"})
  @DisplayName("任一失败、错误或跳过都不能标记为通过")
  void failed(String child) throws Exception {
    xml(child);
    assertThat(RagRegressionEvidence.collect(START, END, directory)).containsEntry("status", "INCOMPLETE");
  }

  @Test
  @DisplayName("缺少必需套件或复用旧 XML 不能取证")
  void missingAndStale() throws Exception {
    xml("");
    Files.delete(directory.resolve("RagRefusalDetectorTest.xml"));
    assertThat(RagRegressionEvidence.collect(START, END, directory)).containsEntry("status", "INCOMPLETE");
    xml("");
    Files.setLastModifiedTime(directory.resolve("RagRefusalDetectorTest.xml"), FileTime.from(Instant.parse("2026-01-01T00:00:00Z")));
    assertThat(RagRegressionEvidence.collect(START, END, directory)).containsEntry("status", "INCOMPLETE");
  }

  @Test
  @DisplayName("拒绝含外部实体的 XML，不解析文件或联网")
  void rejectsExternalEntities() throws Exception {
    Files.writeString(directory.resolve("malicious.xml"), "<!DOCTYPE foo [<!ENTITY xxe SYSTEM 'file:///nonexistent'>]><testsuite>&xxe;</testsuite>");
    assertThatThrownBy(() -> RagRegressionEvidence.collect(START, END, directory)).isInstanceOf(SAXParseException.class);
  }

  @Test
  @DisplayName("手写 passed=true 缺少套件和哈希证据不得放行")
  void fakeBoolean() {
    assertThat(RagRegressionEvidence.valid(Map.of("status", "PASS", "sourceSha256", "test-source"), "test-source")).isFalse();
  }
}
