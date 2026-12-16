import { UserConfigFn } from 'vite';
import { overrideVaadinConfig } from './vite.generated';

// Source map untuk bundle produksi (audit Lighthouse "Missing source maps").
const customConfig: UserConfigFn = () => ({
  build: { sourcemap: true },
});

export default overrideVaadinConfig(customConfig);
