import {
  Body,
  Controller,
  HttpCode,
  HttpStatus,
  Post,
  Res,
  UseGuards,
} from '@nestjs/common';
import {
  ApiBearerAuth,
  ApiOkResponse,
  ApiProduces,
  ApiTags,
} from '@nestjs/swagger';
import type { Response } from 'express';
import type { AuthUser } from '../../common/auth/auth.decorators';
import { CurrentUser } from '../../common/auth/auth.decorators';
import { ConsentGuard } from '../consent/consent.guard';
import { ChatService } from './chat.service';
import { ChatEventsDoc, ChatRequestDto } from './dto/chat.dto';

@ApiTags('chat')
@ApiBearerAuth()
@Controller('chat')
export class ChatController {
  constructor(private readonly chat: ChatService) {}

  /** Procesa texto sensible: exige consentimiento vigente (docs/05 §Autorización). */
  @UseGuards(ConsentGuard)
  @Post()
  @HttpCode(HttpStatus.OK)
  @ApiProduces('text/event-stream')
  @ApiOkResponse({ type: ChatEventsDoc, description: 'Flujo SSE de eventos.' })
  async send(
    @CurrentUser() user: AuthUser,
    @Body() dto: ChatRequestDto,
    @Res() res: Response,
  ): Promise<void> {
    // Los errores (límites, proveedor) salen antes de abrir el flujo, con el
    // formato de error común; después de este punto solo se escribe.
    const events = await this.chat.respond(
      user.subjectId,
      dto.message,
      dto.sessionId,
    );

    res.status(HttpStatus.OK).set({
      'Content-Type': 'text/event-stream; charset=utf-8',
      'Cache-Control': 'no-cache, no-transform',
      Connection: 'keep-alive',
      'X-Accel-Buffering': 'no',
    });
    for (const { event, data } of events) {
      res.write(`event: ${event}\ndata: ${JSON.stringify(data)}\n\n`);
    }
    res.end();
  }
}
