import type { KnowledgeBaseQuestion, ListKnowledgeBaseQuestionsParams } from '../api/knowledgebase';

type SearchableQuestion = Pick<KnowledgeBaseQuestion,
  'status' | 'category' | 'difficulty' | 'question' | 'referenceAnswer' | 'scoringRubric' | 'topicSummary'
>;

// 与 KnowledgeBaseQuestionService.listQuestions 使用相同的筛选字段，保留服务端排序。
export function filterQuestions<T extends SearchableQuestion>(
  questions: T[],
  filters: ListKnowledgeBaseQuestionsParams
): T[] {
  const category = filters.category?.trim();
  const difficulty = filters.difficulty?.trim();
  const keyword = filters.keyword?.trim().toLowerCase();
  if (!filters.status && !category && !difficulty && !keyword) return questions;

  return questions.filter(q => {
    if (filters.status && q.status !== filters.status) return false;
    if (category && q.category !== category) return false;
    if (difficulty && q.difficulty !== difficulty) return false;
    return !keyword || [q.question, q.referenceAnswer, q.scoringRubric, q.topicSummary, q.category]
      .some(value => value?.toLowerCase().includes(keyword));
  });
}

export function retainSelectedIds(
  selected: Set<number>,
  available: ReadonlyArray<{ id: number }>
): Set<number> {
  if (!selected.size) return selected;
  const retained = new Set<number>();
  for (const { id } of available) {
    if (selected.has(id)) retained.add(id);
  }
  return retained.size === selected.size ? selected : retained;
}
