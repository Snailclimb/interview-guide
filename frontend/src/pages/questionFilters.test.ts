import assert from 'node:assert/strict';
import test from 'node:test';
import { filterQuestions, retainSelectedIds } from './questionFilters.ts';

const draft = {
  id: 1,
  status: 'DRAFT' as const,
  category: '数据库',
  difficulty: 'mid',
  question: '如何降低延迟？',
  referenceAnswer: '使用 Redis 缓存',
  scoringRubric: '一致性：100 分',
  topicSummary: '热点数据',
  sourceContext: '仅原文可见',
};
const questions = [
  draft,
  { ...draft, id: 2, status: 'ACTIVE' as const, referenceAnswer: null, scoringRubric: null },
  { ...draft, id: 3, category: '网络', difficulty: 'junior', topicSummary: null },
];

test('按五个字段匹配关键字，忽略大小写和首尾空格，保留原排序', () => {
  const ids = (keyword: string) => filterQuestions(questions, { keyword }).map(q => q.id);
  assert.deepEqual(ids('延迟'), [1, 2, 3]);
  assert.deepEqual(ids('  rEDis '), [1, 3]);
  assert.deepEqual(ids('一致性'), [1, 3]);
  assert.deepEqual(ids('热点'), [1, 2]);
  assert.deepEqual(ids('网络'), [3]);
  assert.deepEqual(ids('仅原文'), []);
  assert.deepEqual(ids('   '), [1, 2, 3]);
});

test('状态、方向、难度使用精确匹配并与关键词取交集', () => {
  const filters = { status: 'DRAFT' as const, difficulty: ' mid ', category: '数据库', keyword: '延迟' };
  assert.deepEqual(filterQuestions(questions, filters), [draft]);
  assert.deepEqual(filterQuestions(questions, { ...filters, category: '数据' }), []);
  assert.deepEqual(filterQuestions(questions, { ...filters, difficulty: 'junior' }), []);
  assert.deepEqual(filterQuestions(questions, { ...filters, keyword: '网络' }), []);
});

test('保留跨页选择，刷新后移除已删除和移出筛选范围的题目', () => {
  const selected = new Set([1, 2, 3, 4]);
  const drafts = filterQuestions(questions, { status: 'DRAFT' });
  assert.deepEqual(retainSelectedIds(selected, drafts), new Set([1, 3]));
  assert.deepEqual(retainSelectedIds(selected, []), new Set());
  assert.equal(selected.size, 4);
});

test('批量操作返回时仅保留仍被选中的失败题，切换筛选后不恢复旧选择', () => {
  const failures = [{ id: 2 }, { id: 3 }];
  assert.deepEqual(retainSelectedIds(new Set([1, 2]), failures), new Set([2]));
  assert.deepEqual(retainSelectedIds(new Set(), failures), new Set());
});
