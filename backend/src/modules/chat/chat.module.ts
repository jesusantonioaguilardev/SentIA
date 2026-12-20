import { Inject, Module, OnModuleInit } from '@nestjs/common';
import { ConfigService } from '@nestjs/config';
import { Env } from '../../config/env.schema';
import { ConsentModule } from '../consent/consent.module';
import {
  CRISIS_FALLBACK,
  type CrisisFallback,
  PendingCrisisFallback,
} from '../triage/crisis-fallback';
import { TriageModule } from '../triage/triage.module';
import { ChatController } from './chat.controller';
import { ChatService } from './chat.service';

@Module({
  imports: [ConsentModule, TriageModule],
  controllers: [ChatController],
  providers: [ChatService],
})
export class ChatModule implements OnModuleInit {
  constructor(
    private readonly config: ConfigService<Env, true>,
    @Inject(CRISIS_FALLBACK) private readonly fallback: CrisisFallback,
  ) {}

  /**
   * Misma protección de arranque que el triaje: un LLM real sin léxico de
   * respaldo dejaría la detección de crisis sin red (docs/08). Se desactiva
   * sola al registrar en CRISIS_FALLBACK una implementación real.
   */
  onModuleInit(): void {
    const provider: string = this.config.get('LLM_PROVIDER', { infer: true });
    if (provider !== 'none' && this.fallback instanceof PendingCrisisFallback) {
      throw new Error(
        `LLM_PROVIDER=${provider} no puede activarse para el chat: el respaldo ` +
          'de crisis sigue siendo el marcador PendingCrisisFallback. Falta el ' +
          'léxico de SafetyGate (issue #30).',
      );
    }
  }
}
