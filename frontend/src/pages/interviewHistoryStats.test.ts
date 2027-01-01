import assert from 'node:assert/strict';
import test from 'node:test';

import {
  calculateInterviewStats,
  toVoiceHistoryItem,
  getKnowledgeBaseInterviewCategoryLabel,
} from './interviewHistoryStats.ts';

const allItems = [
  { status: 'IN_PROGRESS', evaluateStatus: null, overallScore: null },
  { status: 'COMPLETED', evaluateStatus: 'PROCESSING', overallScore: null },
  { status: 'EVALUATED', evaluateStatus: 'COMPLETED', overallScore: 80 },
];

test('普通面试页保持按全部记录统计，不受当前筛选结果影响', () => {
  const stats = calculateInterviewStats(allItems, [allItems[2]], false);

  assert.deepEqual(stats, {
    totalCount: 3,
    completedCount: 1,
    averageScore: 80,
  });
});

test('知识库面试页按筛选结果统计，评估中的记录不计为已完成', () => {
  const filteredItems = [allItems[1], allItems[2]];

  const stats = calculateInterviewStats(allItems, filteredItems, true);

  assert.deepEqual(stats, {
    totalCount: 2,
    completedCount: 1,
    averageScore: 80,
  });
});

test('没有限定方向的知识库面试显示为全部方向', () => {
  assert.equal(getKnowledgeBaseInterviewCategoryLabel(null), '全部方向');
  assert.equal(getKnowledgeBaseInterviewCategoryLabel(''), '全部方向');
  assert.equal(getKnowledgeBaseInterviewCategoryLabel('操作系统'), '操作系统');
});

test('已完成但无分数的语音面试计入完成数，不作为 0 分拉低平均分', () => {
  const mixedItems = [
    { status: 'EVALUATED', evaluateStatus: 'COMPLETED', overallScore: 80 },
    { status: 'EVALUATED', evaluateStatus: 'COMPLETED', overallScore: 90 },
    { status: 'COMPLETED', evaluateStatus: 'COMPLETED', overallScore: null },
  ];

  const stats = calculateInterviewStats(mixedItems, mixedItems, false);

  assert.deepEqual(stats, {
    totalCount: 3,
    completedCount: 3,
    averageScore: 85,
  });
});

test('所有已完成面试均无数字分数时平均分返回 0', () => {
  const voiceOnly = [
    { status: 'COMPLETED', evaluateStatus: 'COMPLETED', overallScore: null },
  ];

  const stats = calculateInterviewStats(voiceOnly, voiceOnly, false);

  assert.deepEqual(stats, {
    totalCount: 1,
    completedCount: 1,
    averageScore: 0,
  });
});

test('显式为 0 分的已完成面试仍正常计入平均分', () => {
  const itemsWithZero = [
    { status: 'EVALUATED', evaluateStatus: 'COMPLETED', overallScore: 80 },
    { status: 'EVALUATED', evaluateStatus: 'COMPLETED', overallScore: 0 },
  ];

  const stats = calculateInterviewStats(itemsWithZero, itemsWithZero, false);

  assert.deepEqual(stats, {
    totalCount: 2,
    completedCount: 2,
    averageScore: 40,
  });
});

test('语音历史映射保留实际分数，零分计入平均分而空分不计', () => {
  const voice = [42, 0, null].map((overallScore, sessionId) => toVoiceHistoryItem({
    sessionId,
    roleType: 'java',
    messageCount: 1,
    status: 'COMPLETED',
    currentPhase: 'COMPLETED',
    evaluateStatus: 'COMPLETED',
    createdAt: '2027-01-01',
    updatedAt: '2027-01-01',
    overallScore,
  }));
  assert.deepEqual(voice.map(item => item.overallScore), [42, 0, null]);
  const interviews = [...voice, allItems[2]];
  assert.deepEqual(calculateInterviewStats(interviews, interviews, false), {
    totalCount: 4,
    completedCount: 4,
    averageScore: 41,
  });
});
