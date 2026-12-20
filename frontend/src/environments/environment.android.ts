/**
 * URL de la API para la app Android. El móvil no puede usar "localhost" (sería el propio móvil),
 * así que apunta a la IP de tu PC en la wifi de casa. Cámbiala por la tuya (en Windows: `ipconfig`,
 * "Dirección IPv4"). Cuando el backend esté publicado en internet, aquí irá su URL https.
 */
export const environment = {
  apiUrl: 'http://192.168.1.100:8080/api',
};
