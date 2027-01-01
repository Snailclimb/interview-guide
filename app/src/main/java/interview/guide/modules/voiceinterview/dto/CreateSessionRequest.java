package interview.guide.modules.voiceinterview.dto;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
// 先由无参构造器初始化默认值，避免 Jackson 将缺省字段作为 null 传给全参构造器。
@JsonAutoDetect(creatorVisibility = JsonAutoDetect.Visibility.NONE)
public class CreateSessionRequest {
    private String roleType; // 向后兼容，新请求可不传（服务层会用 skillId 填充）
    private String skillId;  // 模板 ID，如 "java-backend", "bytedance-backend" 等
    private String difficulty; // "junior", "mid", "senior"
    private String customJdText;
    private Long resumeId;

    @Builder.Default
    @JsonSetter(nulls = Nulls.SKIP)
    private Boolean introEnabled = false;
    @Builder.Default
    @JsonSetter(nulls = Nulls.SKIP)
    private Boolean techEnabled = true;
    @Builder.Default
    @JsonSetter(nulls = Nulls.SKIP)
    private Boolean projectEnabled = true;
    @Builder.Default
    @JsonSetter(nulls = Nulls.SKIP)
    private Boolean hrEnabled = true;
    @Builder.Default
    @JsonSetter(nulls = Nulls.SKIP)
    private Integer plannedDuration = 30;

    private String llmProvider;
}
