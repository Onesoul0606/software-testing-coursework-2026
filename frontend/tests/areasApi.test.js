import test from 'node:test';
import assert from 'node:assert/strict';
import { getAllAreas, getAreaById, createArea, updateArea, deleteArea } from '../src/services/api/areasApi.js';

test('API client preserves V3 paths, CRUD methods and JSON envelope', async (t) => {
  const calls = [];
  t.mock.method(globalThis, 'fetch', async (url, options = {}) => {
    calls.push({ url, options });
    return { json: async () => ({ success: true, data: url === '/api/areas' && !options.method ? { areas: [{ id: 7 }] } : { id: 7 } }) };
  });
  assert.deepEqual(await getAllAreas(), [{ id: 7 }]);
  assert.deepEqual(await getAreaById(7), { id: 7 });
  const payload = { name: 'Test', type: 'no-fly', limits: { lower: 0, upper: -1 }, vertices: [] };
  await createArea(payload);
  await updateArea(7, { name: 'Changed' });
  await deleteArea(7);
  assert.deepEqual(calls.map(c => c.url), ['/api/areas', '/api/areas/7', '/api/areas', '/api/areas/7', '/api/areas/7']);
  assert.deepEqual(calls.map(c => c.options.method || 'GET'), ['GET', 'GET', 'POST', 'PUT', 'DELETE']);
  assert.deepEqual(JSON.parse(calls[2].options.body), payload);
  assert.equal(calls[2].options.headers['Content-Type'], 'application/json');
});

test('API client exposes backend errors', async (t) => {
  t.mock.method(globalThis, 'fetch', async () => ({ json: async () => ({ success: false, error: 'Invalid polygon' }) }));
  await assert.rejects(createArea({}), /Invalid polygon/);
  await assert.rejects(getAllAreas(), /Invalid polygon/);
  await assert.rejects(deleteArea(1), /Invalid polygon/);
});

test('API client propagates network failure', async (t) => {
  t.mock.method(globalThis, 'fetch', async () => { throw new Error('Offline'); });
  await assert.rejects(getAllAreas(), /Offline/);
});
