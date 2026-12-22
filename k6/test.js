import http from 'k6/http';
import grpc from 'k6/net/grpc';
import { check } from 'k6';

const PROTO = __ENV.PROTO || 'rest';
const SIZE = Number(__ENV.SIZE || 1);
const metric = PROTO === 'grpc' ? 'grpc_req_duration' : 'http_req_duration';
const thresholds = {};
['create', 'get', 'update', 'delete'].forEach(n => thresholds[`${metric}{name:${n}}`] = ['max>=0']);
export const options = { vus: Number(__ENV.VUS || 10), duration: __ENV.DURATION || '30s', thresholds,
  summaryTrendStats: ['avg', 'med', 'p(95)', 'p(99)'] };

const client = new grpc.Client();
client.load(['/proto'], 'reservation.proto');
const F = 'id nom prenom email telephone chambreId dateDebut dateFin preferences';

function rest(op, id, r) {
  const url = 'http://api-java:8080/api/reservations' + (id ? '/' + id : '');
  const method = { create: 'POST', get: 'GET', update: 'PUT', delete: 'DELETE' }[op];
  const res = http.request(method, url, r ? JSON.stringify(r) : null,
    { headers: { 'Content-Type': 'application/json' }, tags: { name: op } });
  check(res, { ok: x => x.status === 200 });
  return op === 'create' ? res.json('id') : id;
}
function soap(op, id, r) {
  const data = Object.entries({ ...(id && { id }), ...r }).map(([k, v]) => `<${k}>${v}</${k}>`).join('');
  const body = `<s:Envelope xmlns:s="http://schemas.xmlsoap.org/soap/envelope/" xmlns:h="http://hotel/ws"><s:Body><h:${op}Request>${data}</h:${op}Request></s:Body></s:Envelope>`;
  const res = http.post('http://api-java:8080/ws', body, { headers: { 'Content-Type': 'text/xml' }, tags: { name: op } });
  check(res, { ok: x => x.status === 200 });
  return op === 'create' ? (res.body.match(/<id>(\d+)<\/id>/) || [])[1] : id;
}
function graphql(op, id, r) {
  const query = {
    create: `mutation($r:ReservationInput!){create(r:$r){${F}}}`,
    get: `query($id:ID!){reservation(id:$id){${F}}}`,
    update: `mutation($id:ID!,$r:ReservationInput!){update(id:$id,r:$r){${F}}}`,
    delete: 'mutation($id:ID!){delete(id:$id)}',
  }[op];
  const res = http.post('http://api-graphql:4000/', JSON.stringify({ query, variables: { id, r } }),
    { headers: { 'Content-Type': 'application/json' }, tags: { name: op } });
  check(res, { ok: x => x.status === 200 && !x.json('errors') });
  return op === 'create' ? res.json('data.create.id') : id;
}
function rpc(op, id, r) {
  const method = 'hotel.Reservations/' + op[0].toUpperCase() + op.slice(1);
  const res = client.invoke(method, { ...(id && { id }), ...r }, { tags: { name: op } });
  check(res, { ok: x => x && x.status === grpc.StatusOK });
  return op === 'create' ? res.message.id : id;
}

export default function () {
  if (PROTO === 'grpc' && __ITER === 0) client.connect('api-java:9090', { plaintext: true });
  const call = { rest, soap, graphql, grpc: rpc }[PROTO];
  const r = { nom: 'Alami', prenom: 'Sara', email: `u${__VU}@test.ma`, telephone: '0600000000', chambreId: 1,
    dateDebut: '2027-01-10', dateFin: '2027-01-15', preferences: 'x'.repeat(SIZE * 1024) };
  const id = call('create', null, r);
  if (!id) return;
  call('get', id);
  call('update', id, { ...r, dateFin: '2027-01-18' });
  call('delete', id);
}
