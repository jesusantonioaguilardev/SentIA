import { randomUUID } from 'node:crypto';

export interface ChatTurn {
  role: 'user' | 'assistant';
  content: string;
}

interface Session {
  turns: ChatTurn[];
  touchedAt: number;
}

const MAX_SESSIONS_PER_USER = 5;

/**
 * Historial de sesiones en memoria (sin base de datos, docs/05 §Etapa 2).
 * Se organiza por usuario: una sesión ajena es inalcanzable por construcción
 * (ownership). Se pierde al reiniciar y no se comparte entre instancias;
 * la persistencia cifrada queda pendiente (`prisma/`, zona protegida).
 */
export class ChatSessionStore {
  private readonly users = new Map<string, Map<string, Session>>();

  constructor(
    private readonly ttlMs: number,
    private readonly maxTurns: number,
    private readonly now: () => number = Date.now,
  ) {}

  /** Devuelve el id de sesión (nuevo si no se pidió uno) y sus turnos vigentes. */
  open(
    subjectId: string,
    sessionId?: string,
  ): { sessionId: string; turns: readonly ChatTurn[] } {
    const sessions = this.sessionsOf(subjectId);
    this.expire(sessions);
    const id = sessionId ?? randomUUID();
    let session = sessions.get(id);
    if (!session) {
      if (sessions.size >= MAX_SESSIONS_PER_USER) this.evictOldest(sessions);
      session = { turns: [], touchedAt: this.now() };
      sessions.set(id, session);
    }
    return { sessionId: id, turns: session.turns };
  }

  append(subjectId: string, sessionId: string, ...turns: ChatTurn[]): void {
    const session = this.users.get(subjectId)?.get(sessionId);
    if (!session) return;
    session.turns.push(...turns);
    if (session.turns.length > this.maxTurns) {
      session.turns.splice(0, session.turns.length - this.maxTurns);
    }
    session.touchedAt = this.now();
  }

  private sessionsOf(subjectId: string): Map<string, Session> {
    let sessions = this.users.get(subjectId);
    if (!sessions) {
      this.sweep();
      sessions = new Map();
      this.users.set(subjectId, sessions);
    }
    return sessions;
  }

  private expire(sessions: Map<string, Session>): void {
    const now = this.now();
    for (const [id, s] of sessions) {
      if (now - s.touchedAt >= this.ttlMs) sessions.delete(id);
    }
  }

  private evictOldest(sessions: Map<string, Session>): void {
    let oldest: string | undefined;
    for (const [id, s] of sessions) {
      if (
        oldest === undefined ||
        s.touchedAt < sessions.get(oldest)!.touchedAt
      ) {
        oldest = id;
      }
    }
    if (oldest) sessions.delete(oldest);
  }

  /** Evita que el mapa crezca sin límite con usuarios que ya no vuelven. */
  private sweep(): void {
    if (this.users.size < 10_000) return;
    for (const [subjectId, sessions] of this.users) {
      this.expire(sessions);
      if (sessions.size === 0) this.users.delete(subjectId);
    }
  }
}
