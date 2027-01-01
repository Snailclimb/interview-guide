// 只响应外部模型的协议。应用的 HTTP、WebSocket 和异步评估均走真实服务。
import { createServer } from 'node:http';
import { WebSocketServer } from 'ws';

function answer(prompt) {
  if (prompt.includes('scoreDetail')) return {
    overallScore: 84, summary: '具备项目经验', strengths: ['Java'], suggestions: [],
    scoreDetail: { contentScore: 20, structureScore: 18, skillMatchScore: 22, expressionScore: 12, projectScore: 12 },
  };
  if (prompt.includes('questionEvaluations')) return {
    overallScore: 84, overallFeedback: '回答清楚', strengths: ['事务'], improvements: ['补充示例'],
    questionEvaluations: Array.from(prompt.matchAll(/问题 questionIndex=(\d+)/g), ([, index]) => ({
      questionIndex: Number(index), score: 84, feedback: '清楚', referenceAnswer: '使用事务', keyPoints: ['事务'],
    })),
  };
  if (prompt.includes('overallFeedback')) return {
    overallFeedback: '综合评价完成', strengths: ['事务'], improvements: ['补充示例'],
  };
  if (prompt.includes('topicSummary')) return {
    questions: ['事务隔离', '索引选择', '缓存一致性'].map(topicSummary => ({
      question: `如何验证${topicSummary}？`, type: 'JAVA', category: 'Java', topicSummary, followUps: [],
    })),
  };
  if (prompt.includes('categories')) return {
    categories: [{ key: 'JAVA', label: 'Java', priority: 'CORE', ref: null, shared: false }],
  };
  throw new Error('未知的模型请求');
}

const server = createServer(async (req, res) => {
  if (req.url === '/') return res.end('ready');
  if (req.url !== '/v1/chat/completions') return res.writeHead(404).end();
  let body = '';
  req.setEncoding('utf8');
  for await (const chunk of req) body += chunk;
  try {
    const prompt = JSON.stringify(JSON.parse(body).messages);
    // 将自定义 JD 的创建停留在真实出题失败页，供浏览器回退验证。
    if (prompt.includes('ISOLATION_JD') && prompt.includes('topicSummary')) {
      return res.writeHead(400).end('fixture: question generation unavailable');
    }
    const content = JSON.stringify(answer(prompt));
    res.writeHead(200, { 'Content-Type': 'application/json' }).end(JSON.stringify({
      id: 'fixture', object: 'chat.completion', created: 1, model: 'fixture',
      choices: [{ index: 0, message: { role: 'assistant', content }, finish_reason: 'stop' }],
      usage: { prompt_tokens: 10, completion_tokens: 10, total_tokens: 20 },
    }));
  } catch (error) {
    console.error(error.message);
    res.writeHead(400).end();
  }
});

new WebSocketServer({ server, path: '/asr' }).on('connection', socket => {
  socket.send(JSON.stringify({ type: 'session.created', session: { id: 'fixture' } }));
  socket.on('message', data => {
    const { type } = JSON.parse(data.toString());
    if (type === 'session.update') socket.send(JSON.stringify({ type: 'session.updated' }));
    if (type === 'session.finish') socket.send(JSON.stringify({ type: 'session.finished' }));
  });
});
server.listen(14774, '127.0.0.1');
