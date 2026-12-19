import { Module } from '@nestjs/common';
import { ConsentModule } from '../consent/consent.module';
import { CRISIS_FALLBACK, PendingCrisisFallback } from './crisis-fallback';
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
})
export class TriageModule {}
