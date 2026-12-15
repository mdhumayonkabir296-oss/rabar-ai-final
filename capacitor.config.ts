import type { CapacitorConfig } from '@capacitor/cli';

const config: CapacitorConfig = {
  appId: 'com.rabar.ai',
  appName: 'Rabar AI',
  webDir: 'www',
  server: {
    androidScheme: 'https'
  }
};

export default config;
