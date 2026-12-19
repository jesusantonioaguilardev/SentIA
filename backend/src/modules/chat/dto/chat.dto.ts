import { ApiProperty, ApiPropertyOptional } from '@nestjs/swagger';
import { z } from 'zod';

export class ChatRequestDto {
  static schema = z.object({
    sessionId: z.uuid().optional(),
    message: z.string().trim().min(1).max(4000),
  });

  @ApiPropertyOptional({
    format: 'uuid',
    description:
      'Sesión a continuar. Sin él se abre una nueva; el id llega en el evento `meta`.',
  })
  sessionId?: string;

  @ApiProperty({
    maxLength: 4000,
    description: 'Texto de la persona usuaria. No se registra en logs.',
  })
  message!: string;
}

/** Formato de los eventos SSE de `POST /v1/chat` (documentación; no se valida entrada). */
export class ChatEventsDoc {
  @ApiProperty({
    description: [
      'Flujo `text/event-stream`. Cada evento: `event: <nombre>` y `data: <JSON>`.',
      '`meta` {sessionId, riskLevel 0-3}: siempre primero.',
      '`delta` {text}: fragmento de la respuesta generada (solo con riesgo < 2).',
      '`crisis` {level, code, resourcesPath}: con riesgo >= 2; sin texto generado, la app muestra su respuesta de crisis aprobada y los recursos.',
      '`replaced` {code}: la respuesta generada se descartó por la revisión de salida; la app muestra su mensaje seguro.',
      '`done` {source: llm | crisis | replaced}: siempre último.',
    ].join('\n'),
  })
  stream!: string;
}
