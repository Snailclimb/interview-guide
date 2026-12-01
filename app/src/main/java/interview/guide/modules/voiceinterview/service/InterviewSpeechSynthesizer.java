package interview.guide.modules.voiceinterview.service;

/** 语音面试播放器使用 24 kHz、16 位、小端单声道 PCM。 */
public interface InterviewSpeechSynthesizer {
  byte[] synthesize(String text);
}
