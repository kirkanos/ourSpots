import { Logger, Module, OnApplicationBootstrap } from '@nestjs/common';
import { ApiTokenController } from './api-token.controller';
import { ApiTokenService } from './api-token.service';
import { AuthController } from './auth.controller';
import { DevLoginController } from './dev-login.controller';
import { OidcService } from './oidc.service';
import { SessionService } from './session.service';

@Module({
  controllers: [AuthController, DevLoginController, ApiTokenController],
  providers: [OidcService, SessionService, ApiTokenService],
  exports: [SessionService, ApiTokenService],
})
export class AuthModule implements OnApplicationBootstrap {
  private readonly logger = new Logger(AuthModule.name);

  constructor(private readonly sessions: SessionService) {}

  async onApplicationBootstrap(): Promise<void> {
    const removed = await this.sessions.purgeExpired().catch(() => 0);
    if (removed > 0) this.logger.log(`${removed} abgelaufene Sitzungen entfernt`);
  }
}
