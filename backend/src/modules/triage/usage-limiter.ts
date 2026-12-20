interface Window {
  startedAt: number;
  count: number;
}

/**
 * Contador por clave en ventana fija, en memoria. Suficiente para una sola
 * instancia (MVP); con varias instancias pasa a Redis (docs/03, Etapa 2).
 */
export class UsageLimiter {
  private readonly windows = new Map<string, Window>();

  constructor(
    private readonly limit: number,
    private readonly windowMs: number,
    private readonly now: () => number = Date.now,
  ) {}

  /** Consume una unidad; false si la clave ya agotó su ventana. */
  tryConsume(key: string): boolean {
    const now = this.now();
    let window = this.windows.get(key);
    if (!window || now - window.startedAt >= this.windowMs) {
      this.sweep(now);
      window = { startedAt: now, count: 0 };
      this.windows.set(key, window);
    }
    if (window.count >= this.limit) return false;
    window.count += 1;
    return true;
  }

  /** Evita que el mapa crezca sin límite con usuarios que ya no vuelven. */
  private sweep(now: number): void {
    if (this.windows.size < 10_000) return;
    for (const [key, window] of this.windows) {
      if (now - window.startedAt >= this.windowMs) this.windows.delete(key);
    }
  }
}
