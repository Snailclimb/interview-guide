import type { SessionMeta } from '../api/voiceInterview';

export interface InterviewStatsItem {
  status: string;
  evaluateStatus?: string | null;
  overallScore: number | null;
}

export function toVoiceHistoryItem(session: SessionMeta) {
  return {
    id: `voice-${session.sessionId}`,
    type: 'voice' as const,
    title: session.roleType,
    sessionId: String(session.sessionId),
    status: session.status,
    evaluateStatus: session.evaluateStatus,
    evaluateError: session.evaluateError,
    evaluateStatusUpdatedAt: session.updatedAt,
    overallScore: session.overallScore ?? null,
    actualDuration: session.actualDuration,
    createdAt: session.createdAt,
    voiceSessionId: session.sessionId,
  };
}

export interface InterviewStats {
  totalCount: number;
  completedCount: number;
  averageScore: number;
}

export function isCompletedStatus(status: string): boolean {
  return status === 'COMPLETED' || status === 'EVALUATED';
}

export function isEvaluateCompleted(item: InterviewStatsItem): boolean {
  return item.evaluateStatus === 'COMPLETED' || item.status === 'EVALUATED';
}

export function getKnowledgeBaseInterviewCategoryLabel(
  category?: string | null,
): string {
  return category?.trim() || '全部方向';
}

export function calculateInterviewStats<T extends InterviewStatsItem>(
  allItems: readonly T[],
  filteredItems: readonly T[],
  isKnowledgeBaseView: boolean,
): InterviewStats {
  const source = isKnowledgeBaseView ? filteredItems : allItems;
  const evaluated = source.filter(isEvaluateCompleted);
  const scored = evaluated.filter(
    (item): item is T & { overallScore: number } =>
      typeof item.overallScore === 'number' && Number.isFinite(item.overallScore),
  );
  const totalScore = scored.reduce((sum, item) => sum + item.overallScore, 0);

  return {
    totalCount: source.length,
    completedCount: evaluated.length,
    averageScore: scored.length > 0 ? Math.round(totalScore / scored.length) : 0,
  };
}
