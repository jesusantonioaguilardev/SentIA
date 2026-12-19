import { Inject, Module, OnModuleInit } from '@nestjs/common';
import { ConfigService } from '@nestjs/config';
import { Env } from '../../config/env.schema';
import { ConsentModule } from '../consent/consent.module';
import {
  CRISIS_FALLBACK,
  type CrisisFallback,
  PendingCrisisFallback,
} from './crisis-fallback';
import { DisabledLlmProvider, LLM_PROVIDER } from './llm/llm-provider';
import { TriageController } from './triage.controller';
import { TriageService } from './triage.service';

@Module({
  imports: [ConsentModule],
  controllers: [TriageController],
  providers: [
    TriageService,
    // LLM_PROVIDER=none es la única opción hasta decidir proveedor (docs/07 [PENDIENTE]).
    { provide: LLM_PROVIDER, useClass: DisabledLlmProvider },
    { provide: CRISIS_FALLBACK, useClass: PendingCrisisFallback },
  ],
  // El chat reutiliza el mismo proveedor y el mismo respaldo de crisis.
  exports: [LLM_PROVIDER, CRISIS_FALLBACK],
})
export class TriageModule implements OnModuleInit {
  constructor(
    private readonly config: ConfigService<Env, true>,
    @Inject(CRISIS_FALLBACK) private readonly fallback: CrisisFallback,
  ) {}

  /**
   * Protección de arranque: un LLM real sin léxico de respaldo dejaría la
   * detección de crisis dependiendo solo del LLM (docs/08). Se desactiva sola
   * al registrar en CRISIS_FALLBACK una implementación real.
   */
  onModuleInit(): void {
    const provider: string = this.config.get('LLM_PROVIDER', { infer: true });
    if (provider !== 'none' && this.fallback instanceof PendingCrisisFallback) {
      throw new Error(
        `LLM_PROVIDER=${provider} no puede activarse: el respaldo de crisis ` +
          'sigue siendo el marcador PendingCrisisFallback. Falta el léxico de ' +
          'SafetyGate (issue #30); sin él, si el LLM falla no se detecta riesgo.',
      );
    }
  }
}
