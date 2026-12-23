package interview.guide.modules.resume.repository;

import interview.guide.common.model.AsyncTaskStatus;
import java.time.LocalDateTime;

/** 简历列表查询只读取展示字段，避免加载简历正文和面试详情。 */
public interface ResumeListRow {
  Long getId();
  String getOriginalFilename();
  Long getFileSize();
  LocalDateTime getUploadedAt();
  Integer getAccessCount();
  AsyncTaskStatus getAnalyzeStatus();
  String getAnalyzeError();
}
