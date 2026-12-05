// Producción: el frontend y la API salen por la misma URL de API Gateway.
const origen = globalThis.location?.origin ?? '';

export const environment = {
  production: true,
  ordersApiUrl: `${origen}/api`,
  catalogApiUrl: `${origen}/api`,
  azure: {
    clientId: 'd383250f-c257-4aa9-8203-f395b0ea0ab2',
    tenantId: '76d549dd-1b81-4a0d-97d5-09040b6180c4',
    redirectUri: origen,
    scope: 'api://17ee25a4-2f2f-44f0-b467-5133a1e81e24/access_as_user'
  }
};
