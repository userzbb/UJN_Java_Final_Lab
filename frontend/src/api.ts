// 开发时 Vite 代理 /api → localhost:8088，生产环境直接请求
const API_BASE = import.meta.env.DEV ? '/api' : 'http://localhost:8088/api';

export async function generateSignal(params: {
  waveType: string;
  frequency: number;
  amplitude: number;
  phase: number;
  sampleRate: number;
  duration: number;
}) {
  const res = await fetch(`${API_BASE}/signal/generate`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(params),
  });
  return res.json();
}

export async function computeFft(signal: number[], sampleRate: number) {
  const res = await fetch(`${API_BASE}/signal/fft`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ signal, sampleRate }),
  });
  return res.json();
}

export async function filterSignal(
  signal: number[],
  filterType: string,
  cutoffLow: number,
  cutoffHigh: number,
  sampleRate: number,
  taps: number,
) {
  const res = await fetch(`${API_BASE}/signal/filter`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ signal, filterType, cutoffLow, cutoffHigh, sampleRate, taps }),
  });
  return res.json();
}

export async function convolution(signal1: number[], signal2: number[]) {
  const res = await fetch(`${API_BASE}/signal/convolution`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ signal1, signal2 }),
  });
  return res.json();
}

export async function getKnowledgeList(category?: string) {
  const url = category
    ? `${API_BASE}/knowledge/category/${category}`
    : `${API_BASE}/knowledge`;
  const res = await fetch(url);
  return res.json();
}

export async function getExercises(difficulty?: number) {
  const url = difficulty
    ? `${API_BASE}/exercise/difficulty/${difficulty}`
    : `${API_BASE}/exercise`;
  const res = await fetch(url);
  return res.json();
}
