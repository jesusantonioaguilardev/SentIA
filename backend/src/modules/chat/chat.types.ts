import type { RiskLevel } from '../triage/triage.types';

/** Eventos SSE de `POST /v1/chat` (formato documentado en `ChatEventsDoc`). */
export type ChatEvent =
  | { event: 'meta'; data: { sessionId: string; riskLevel: RiskLevel } }
  | { event: 'delta'; data: { text: string } }
  | {
      event: 'crisis';
      data: {
        level: RiskLevel;
        code: 'CRISIS_RESPONSE';
        resourcesPath: string;
      };
    }
  | { event: 'replaced'; data: { code: 'SAFE_REPLACEMENT' } }
  | { event: 'done'; data: { source: 'llm' | 'crisis' | 'replaced' } };
