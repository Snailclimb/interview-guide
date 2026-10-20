package interview.guide.rag;

import java.time.Duration;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicBoolean;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/** 单题生成的总时限；持续输出 token 也不会重置计时，不改变生产接口的超时策略。 */
final class RagEvalGeneration {
  private RagEvalGeneration() {
  }

  static Duration timeout(String seconds) {
    int value = seconds == null ? 120 : Integer.parseInt(seconds);
    if (value < 1 || value > 600) {
      throw new IllegalArgumentException("RAG_EVAL_GENERATION_TIMEOUT_SECONDS 必须在 1 到 600 之间");
    }
    return Duration.ofSeconds(value);
  }

  static <T> Flux<T> withinDeadline(Flux<T> source, Duration timeout) {
    return Flux.defer(() -> {
      var expired = new AtomicBoolean();
      // 用正常的计时信号先取消上游，再转换成错误；other 的错误信号不会保证取消源流。
      return source.takeUntilOther(Mono.delay(timeout).doOnNext(ignored -> expired.set(true)))
          .concatWith(Flux.defer(() -> expired.get()
              ? Flux.error(new TimeoutException("RAG 单题生成超过总时限 " + timeout.toSeconds() + " 秒"))
              : Flux.empty()));
    });
  }
}
