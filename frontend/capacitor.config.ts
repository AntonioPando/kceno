import type { CapacitorConfig } from '@capacitor/cli';

/**
 * Configuración de la app Android. La web sigue funcionando igual: Capacitor solo empaqueta
 * el resultado de `npm run build:android` dentro de la carpeta `android/`.
 */
const config: CapacitorConfig = {
  appId: 'com.kceno.app',
  appName: 'Kceno',
  webDir: 'dist/frontend/browser',
  android: {
    // Mientras el backend viva en el PC se llama por http://IP-del-PC:8080. Cuando esté publicado
    // con https se puede quitar.
    allowMixedContent: true,
  },
};

export default config;
