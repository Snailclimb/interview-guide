package interview.guide.modules.resume.model;

/** 当前账号的简历统计，面试次数与简历列表的 interviewCount 口径一致。 */
public record ResumeStatsDTO(
    long totalCount,
    long totalInterviewCount,
    long totalAccessCount
) {}
