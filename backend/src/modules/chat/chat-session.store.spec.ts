import { ChatSessionStore } from './chat-session.store';

describe('ChatSessionStore', () => {
  it('expira sesiones inactivas', () => {
    let now = 0;
    const store = new ChatSessionStore(1000, 10, () => now);
    const { sessionId } = store.open('u1');
    store.append('u1', sessionId, { role: 'user', content: 'hola' });

    now = 999;
    expect(store.open('u1', sessionId).turns).toHaveLength(1);
    now = 2000;
    expect(store.open('u1', sessionId).turns).toHaveLength(0);
  });

  it('recorta los turnos más antiguos', () => {
    const store = new ChatSessionStore(1000, 2);
    const { sessionId } = store.open('u1');
    for (const content of ['a', 'b', 'c']) {
      store.append('u1', sessionId, { role: 'user', content });
    }

    expect(store.open('u1', sessionId).turns.map((t) => t.content)).toEqual([
      'b',
      'c',
    ]);
  });

  it('limita las sesiones por usuario descartando la más antigua', () => {
    let now = 0;
    const store = new ChatSessionStore(1_000_000, 10, () => now);
    const ids: string[] = [];
    for (let i = 0; i < 6; i += 1) {
      now += 1;
      const { sessionId } = store.open('u1');
      store.append('u1', sessionId, { role: 'user', content: String(i) });
      ids.push(sessionId);
    }

    expect(store.open('u1', ids[0]).turns).toHaveLength(0);
    expect(store.open('u1', ids[5]).turns).toHaveLength(1);
  });
});
