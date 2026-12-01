package interview.guide.rag;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import tools.jackson.databind.ObjectMapper;

/** 从本次专用 Gradle Test 任务的 JUnit XML 取证，不接受手写的 passed=true 开关。 */
public final class RagRegressionEvidence {
  private RagRegressionEvidence() {
  }

  public static void main(String[] args) throws Exception {
    if (args.length == 2 && args[0].equals("start")) {
      Path file = Path.of(args[1]);
      Files.createDirectories(file.getParent());
      Map<String, Object> stamp = new LinkedHashMap<>(RagEvalProvenance.snapshot());
      stamp.put("startedAt", Instant.now().toString());
      new ObjectMapper().writeValue(file.toFile(), stamp);
      return;
    }
    if (args.length != 4 || !args[0].equals("finish")) {
      throw new IllegalArgumentException("start stamp.json | finish stamp.json junit-dir outdir");
    }
    var result = collect(RagEvalComparison.read(args[1]), RagEvalProvenance.snapshot(), Path.of(args[2]));
    System.out.println(RagEvalComparison.write(Path.of(args[3]), "regression-evidence", result));
    if (!"PASS".equals(result.get("status"))) {
      throw new IllegalStateException("固定拒答回归证据不完整");
    }
  }

  static Map<String, Object> collect(Map<String, Object> start, Map<String, Object> end, Path directory) throws Exception {
    boolean sameSource = start.get("sourceSha256") != null && start.get("sourceSha256").equals(end.get("sourceSha256"));
    Instant started = Instant.parse((String) start.get("startedAt"));
    DocumentBuilderFactory factory = DocumentBuilderFactory.newDefaultInstance();
    factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
    factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
    factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
    List<Map<String, Object>> results = new ArrayList<>();
    for (String required : List.of("RagRefusalDetectorTest", "KnowledgeBaseQueryServiceTest")) {
      int count = 0, failures = 0, skipped = 0;
      boolean fresh = true;
      Map<String, String> files = new LinkedHashMap<>();
      try (var paths = Files.list(directory)) {
        for (Path file : paths.filter(p -> p.getFileName().toString().endsWith(".xml")).sorted().toList()) {
          Element suite = factory.newDocumentBuilder().parse(file.toFile()).getDocumentElement();
          NodeList cases = suite.getElementsByTagName("testcase");
          for (int i = 0; i < cases.getLength(); i++) {
            Element testcase = (Element) cases.item(i);
            // Gradle 的 testsuite.name 可能是中文 @DisplayName，真实类名在 testcase.classname。
            if (!testcase.getAttribute("classname").matches(".*\\." + required + "(\\$.*)?")) {
              continue;
            }
            files.put(file.getFileName().toString(), RagEvalDataset.sha256(Files.readString(file)));
            fresh &= !Files.getLastModifiedTime(file).toInstant().isBefore(started);
            count++;
            failures += testcase.getElementsByTagName("failure").getLength() + testcase.getElementsByTagName("error").getLength();
            skipped += testcase.getElementsByTagName("skipped").getLength();
          }
        }
      }
      results.add(Map.of("suite", required, "tests", count, "failures", failures, "skipped", skipped,
          "xmlSha256", files, "fresh", fresh, "passed", count > 0 && failures == 0 && skipped == 0 && fresh));
    }
    Map<String, Object> evidence = new LinkedHashMap<>();
    evidence.put("schemaVersion", "rag-regression-evidence-v1");
    evidence.putAll(end);
    evidence.put("startedAt", started.toString());
    evidence.put("completedAt", Instant.now().toString());
    evidence.put("sourceStable", sameSource);
    evidence.put("suiteResults", results);
    evidence.put("status", sameSource && results.stream().allMatch(r -> Boolean.TRUE.equals(r.get("passed"))) ? "PASS" : "INCOMPLETE");
    return evidence;
  }

  static boolean valid(Map<String, Object> evidence, Object sourceHash) {
    if (!"rag-regression-evidence-v1".equals(evidence.get("schemaVersion"))
        || !"PASS".equals(evidence.get("status")) || !Boolean.TRUE.equals(evidence.get("sourceStable"))
        || sourceHash == null || !sourceHash.equals(evidence.get("sourceSha256"))
        || !(evidence.get("suiteResults") instanceof List<?> suites) || suites.size() != 2) {
      return false;
    }
    List<String> names = new ArrayList<>();
    for (Object raw : suites) {
      if (!(raw instanceof Map<?, ?> suite) || !(suite.get("tests") instanceof Number count) || count.intValue() <= 0
          || !Integer.valueOf(0).equals(suite.get("failures")) || !Integer.valueOf(0).equals(suite.get("skipped"))
          || !Boolean.TRUE.equals(suite.get("fresh")) || !Boolean.TRUE.equals(suite.get("passed"))
          || !(suite.get("xmlSha256") instanceof Map<?, ?> hashes) || hashes.isEmpty()) {
        return false;
      }
      names.add(String.valueOf(suite.get("suite")));
    }
    return names.size() == 2 && names.containsAll(List.of("RagRefusalDetectorTest", "KnowledgeBaseQueryServiceTest"));
  }
}
