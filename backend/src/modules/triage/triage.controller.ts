import {
  Body,
  Controller,
  HttpCode,
  HttpStatus,
  Post,
  UseGuards,
} from '@nestjs/common';
import { ApiBearerAuth, ApiOkResponse, ApiTags } from '@nestjs/swagger';
import type { AuthUser } from '../../common/auth/auth.decorators';
import { CurrentUser } from '../../common/auth/auth.decorators';
import { ConsentGuard } from '../consent/consent.guard';
import { TriageRequestDto, TriageResultDto } from './dto/triage.dto';
import { TriageService } from './triage.service';

@ApiTags('triage')
@ApiBearerAuth()
@Controller('triage')
export class TriageController {
  constructor(private readonly triageService: TriageService) {}

  /** Procesa texto sensible: exige consentimiento vigente (docs/05 §Autorización). */
  @UseGuards(ConsentGuard)
  @Post()
  @HttpCode(HttpStatus.OK)
  @ApiOkResponse({ type: TriageResultDto })
  evaluate(
    @CurrentUser() user: AuthUser,
    @Body() dto: TriageRequestDto,
  ): Promise<TriageResultDto> {
    return this.triageService.triage(user.subjectId, dto.message);
  }
}
