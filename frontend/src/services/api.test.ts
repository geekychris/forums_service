import api from './api';

test('client keeps the configured base URL', () => {
  const client = (api as unknown as { client: { defaults: { baseURL: string } } }).client;
  expect(client.defaults.baseURL).toBe('http://localhost:9090/api');
});
