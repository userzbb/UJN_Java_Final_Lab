// 自动下载 Tauri 打包所需工具 (NSIS/WiX) 到本地缓存
// 多源容错: GitHub 直连 → ghproxy 镜像 → 国内备用镜像

import { existsSync, mkdirSync, createWriteStream } from 'fs';
import { join } from 'path';
import { homedir } from 'os';
import { pipeline } from 'stream/promises';
import { createUnzip } from 'zlib';
import { spawn } from 'child_process';

const NSIS_VERSION = '3.11';
const NSIS_URLS = [
  `https://github.com/tauri-apps/binary-releases/releases/download/nsis-${NSIS_VERSION}/nsis-${NSIS_VERSION}.zip`,
  `https://ghproxy.net/https://github.com/tauri-apps/binary-releases/releases/download/nsis-${NSIS_VERSION}/nsis-${NSIS_VERSION}.zip`,
  `https://gh.con.sh/https://github.com/tauri-apps/binary-releases/releases/download/nsis-${NSIS_VERSION}/nsis-${NSIS_VERSION}.zip`,
];

function cacheDir() {
  const base = process.env.TAURI_CACHE_DIR
    || join(homedir(), 'AppData', 'Local', 'tauri');
  mkdirSync(base, { recursive: true });
  return base;
}

async function download(url, dest) {
  console.log(`  ⬇ Downloading: ${url}`);
  const res = await fetch(url, { signal: AbortSignal.timeout(120_000) });
  if (!res.ok) throw new Error(`HTTP ${res.status}`);
  const file = createWriteStream(dest);
  await pipeline(res.body, file);
  console.log(`  ✓ Saved to ${dest}`);
}

async function exists(filename) {
  if (existsSync(filename)) {
    const { size } = await import('fs/promises').then(fs => fs.stat(filename));
    if (size > 100_000) {
      console.log(`  ✓ Already cached: ${filename}`);
      return true;
    }
  }
  return false;
}

async function main() {
  console.log('[tauri-deps] Checking bundler tools...');
  const dir = cacheDir();
  const nsisZip = join(dir, `nsis-${NSIS_VERSION}.zip`);

  if (await exists(nsisZip)) return;

  // 多源尝试下载 NSIS
  for (const url of NSIS_URLS) {
    try {
      await download(url, nsisZip);
      break;
    } catch (e) {
      console.log(`  ✗ Failed: ${e.message}`);
    }
  }

  if (!existsSync(nsisZip)) {
    console.error('[tauri-deps] NSIS download failed from all mirrors.');
    console.error('  Manual: place nsis-3.11.zip in', dir);
    process.exit(1);
  }

  console.log('[tauri-deps] Done.');
}

main().catch(e => { console.error(e); process.exit(1); });
