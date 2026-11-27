import http from 'k6/http';
import { check, sleep } from 'k6';

export const options = {
  vus: 10,
  duration: '15s',
  thresholds: {
    http_req_duration: ['p(95)<500'],
    http_req_failed: ['rate<0.01'],
  },
};

const BASE_URL = __ENV.BASE_URL || 'http://localhost:8080';

export default function () {
  const resBooks = http.get(`${BASE_URL}/books`);
  check(resBooks, {
    'listagem de livros retornou 200': (r) => r.status === 200,
  });

  const resUsers = http.get(`${BASE_URL}/users`);
  check(resUsers, {
    'listagem de usuarios retornou 200': (r) => r.status === 200,
  });

  sleep(0.5);
}
