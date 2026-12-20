import { ApiProperty, ApiPropertyOptional } from '@nestjs/swagger';
import { z } from 'zod';
import {
  TRIAGE_ASSESSMENTS,
  type RiskLevel,
  type TriageAssessment,
} from '../triage.types';

export class TriageRequestDto {
  static schema = z.object({
    message: z.string().trim().min(1).max(4000),
  });

  @ApiProperty({
    description: 'Texto de la persona usuaria. No se guarda ni se registra.',
    maxLength: 4000,
  })
  message!: string;
}

export class TriageResultDto {
  @ApiPropertyOptional({
    enum: TRIAGE_ASSESSMENTS,
    nullable: true,
    description: 'Cuestionario sugerido; la persona siempre decide si lo hace.',
  })
  assessment!: TriageAssessment | null;

  @ApiProperty({
    type: 'integer',
    minimum: 0,
    maximum: 3,
    description:
      'Nivel de riesgo de docs/08. Con 2 o más la app muestra el protocolo de crisis.',
  })
  urgency!: RiskLevel;

  @ApiPropertyOptional({
    nullable: true,
    type: String,
    description:
      'Mensaje breve de transición. Siempre null con urgencia ≥ 2 (la respuesta de crisis no se genera).',
  })
  transitionMessage!: string | null;

  @ApiProperty({
    enum: ['llm', 'fallback'],
    description:
      'fallback = no se usó el LLM (falla, expiración, límite o respuesta inválida).',
  })
  source!: 'llm' | 'fallback';
}
