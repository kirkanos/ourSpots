import { Body, Controller, Delete, Get, HttpCode, Param, Post } from '@nestjs/common';
import { apiTokenInputSchema, type ApiTokenCreatedDto, type ApiTokenDto, type ApiTokenInput } from '@ourspots/shared';
import type { User } from '../generated/prisma/client';
import { CurrentUser } from './current-user.decorator';
import { ZodValidationPipe } from '../common/zod-validation.pipe';
import { ApiTokenService } from './api-token.service';

/**
 * Persoenliche Zugriffstoken fuer Nicht-Browser-Clients (z. B. den
 * MCP-Server). Erzeugt wird hier nur ueber eine bestehende Sitzung – wer sich
 * nicht per Authelia anmelden kann, bekommt auch keinen Token.
 */
@Controller('auth/tokens')
export class ApiTokenController {
  constructor(private readonly tokens: ApiTokenService) {}

  @Get()
  list(@CurrentUser() user: User): Promise<ApiTokenDto[]> {
    return this.tokens.list(user.id);
  }

  @Post()
  create(
    @Body(new ZodValidationPipe(apiTokenInputSchema)) body: ApiTokenInput,
    @CurrentUser() user: User,
  ): Promise<ApiTokenCreatedDto> {
    return this.tokens.create(user.id, body.name);
  }

  @Delete(':id')
  @HttpCode(204)
  revoke(@Param('id') id: string, @CurrentUser() user: User): Promise<void> {
    return this.tokens.revoke(user.id, id);
  }
}
