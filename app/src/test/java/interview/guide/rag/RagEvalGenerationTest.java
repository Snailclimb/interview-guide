package interview.guide.rag;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Duration;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import reactor.core.publisher.Flux;
import reactor.test.StepVerifier;

@DisplayName("离线生成的有限等待")
class RagEvalGenerationTest {

  @Test
  @DisplayName("持续产生 token 仍在总时限取消上游，不能靠输出重置倒计时")
  void totalDeadlineCancelsEvenActiveStream() {
    var cancelled = new AtomicBoolean();
    StepVerifier.withVirtualTime(() -> RagEvalGeneration.withinDeadline(
            Flux.interval(Duration.ofSeconds(1)).doOnCancel(() -> cancelled.set(true)),
            Duration.ofMillis(2500)))
        .thenAwait(Duration.ofSeconds(3))
        .expectNext(0L, 1L)
        .expectError(TimeoutException.class)
        .verify();
    assertThat(cancelled).isTrue();
  }

  @Test
  @DisplayName("无首块输出也会超时，不返回成功或拒答结果")
  void stalledStreamFails() {
    StepVerifier.withVirtualTime(() -> RagEvalGeneration.withinDeadline(
            Flux.never(), Duration.ofSeconds(2)))
        .thenAwait(Duration.ofSeconds(3))
        .expectError(TimeoutException.class)
        .verify();
  }

  @Test
  @DisplayName("正常完成和原始网络错误保持原样")
  void preservesCompletionAndError() {
    StepVerifier.create(RagEvalGeneration.withinDeadline(
            Flux.just("正文", "尾部"), Duration.ofSeconds(1)))
        .expectNext("正文", "尾部").verifyComplete();
    var failure = new IllegalStateException("模拟网络中断");
    StepVerifier.create(RagEvalGeneration.withinDeadline(
            Flux.error(failure), Duration.ofSeconds(1)))
        .expectErrorMatches(error -> error == failure).verify();
  }

  @Test
  @DisplayName("默认两分钟，可显式选择一秒至十分钟")
  void timeoutConfiguration() {
    assertThat(RagEvalGeneration.timeout(null)).isEqualTo(Duration.ofMinutes(2));
    assertThat(RagEvalGeneration.timeout("1")).isEqualTo(Duration.ofSeconds(1));
    assertThat(RagEvalGeneration.timeout("600")).isEqualTo(Duration.ofMinutes(10));
  }

  @ParameterizedTest
  @ValueSource(strings = {"0", "-1", "601", "", "abc"})
  @DisplayName("非法时限在付费调用前失败")
  void invalidTimeout(String value) {
    assertThatThrownBy(() -> RagEvalGeneration.timeout(value))
        .isInstanceOf(IllegalArgumentException.class);
  }
}
