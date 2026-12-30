import optimizeLocales from '@react-aria/optimize-locales-plugin';
import react from '@vitejs/plugin-react';
import { defineConfig } from 'vitest/config';

export default defineConfig({
  plugins: [
    react(),
    // React Aria ships strings for 30+ languages; keep only the ones the app offers (it has no Vietnamese).
    { ...optimizeLocales.vite({ locales: ['en-US', 'zh-CN', 'ko-KR', 'ja-JP'] }), enforce: 'pre' },
  ],
  test: { environment: 'jsdom' },
});
