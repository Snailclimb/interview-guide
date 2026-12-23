package interview.guide.modules.knowledgebase.service;

import interview.guide.common.exception.BusinessException;
import interview.guide.common.exception.ErrorCode;

import java.util.List;
import java.util.regex.Pattern;

final class QuestionReadiness {
  private static final Pattern WEIGHT = Pattern.compile("([^:：；;\r\n]+)[:：]\\s*([1-9][0-9]{0,2})\\s*分");

  private QuestionReadiness() {
  }

  static boolean hasMaterials(String question, String answer, List<String> points, String rubric) {
    return hasText(question) && hasText(answer) && hasText(rubric)
        && points != null && points.stream().anyMatch(QuestionReadiness::hasText);
  }

  static void requirePublishable(String label, String question, String answer,
                                List<String> points, String rubric) {
    if (!hasMaterials(question, answer, points, rubric)) {
      throw new BusinessException(ErrorCode.BAD_REQUEST,
          label + "需要题干、参考答案、至少一个评分要点和评分规则");
    }
    int total = 0;
    for (String part : rubric.strip().split("[；;\\n]")) {
      var match = WEIGHT.matcher(part.strip());
      if (!match.matches() || match.group(1).isBlank()) {
        throw invalidRubric(label);
      }
      total += Integer.parseInt(match.group(2));
      if (total > 100) {
        throw invalidRubric(label);
      }
    }
    if (total != 100) {
      throw invalidRubric(label);
    }
  }

  private static BusinessException invalidRubric(String label) {
    return new BusinessException(ErrorCode.BAD_REQUEST,
        label + "的评分规则须写成“要点一：60 分；要点二：40 分”，各项合计 100 分");
  }

  private static boolean hasText(String value) {
    return value != null && !value.isBlank();
  }
}
