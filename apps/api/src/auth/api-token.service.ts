import { createHash, randomBytes } from 'node:crypto';
import { Injectable } from '@nestjs/common';
import type { ApiTokenCreatedDto, ApiTokenDto } from '@ourspots/shared';
import type { User } from '../generated/prisma/client';
import { newId } from '../common/ids';
import { PrismaService } from '../prisma/prisma.service';

/** Wiedererkennbares Praefix, analog zu GitHub/Stripe – hilft beim Aufspueren versehentlich geleakter Tokens. */
const TOKEN_PREFIX = 'osp_';

function hash(token: string): string {
  return createHash('sha256').update(token).digest('hex');
}

@Injectable()
export class ApiTokenService {
  constructor(private readonly prisma: PrismaService) {}

  async create(userId: string, name: string): Promise<ApiTokenCreatedDto> {
    const token = TOKEN_PREFIX + randomBytes(32).toString('base64url');
    const created = await this.prisma.apiToken.create({
      data: { id: newId(), userId, name, tokenHash: hash(token) },
    });
    return { id: created.id, name: created.name, createdAt: created.createdAt.toISOString(), lastUsedAt: null, token };
  }

  async list(userId: string): Promise<ApiTokenDto[]> {
    const tokens = await this.prisma.apiToken.findMany({
      where: { userId },
      orderBy: { createdAt: 'desc' },
    });
    return tokens.map((t) => ({
      id: t.id,
      name: t.name,
      createdAt: t.createdAt.toISOString(),
      lastUsedAt: t.lastUsedAt?.toISOString() ?? null,
    }));
  }

  async revoke(userId: string, id: string): Promise<void> {
    await this.prisma.apiToken.deleteMany({ where: { id, userId } });
  }

  /** Loest einen Bearer-Token-Wert auf; `null`, wenn er unbekannt ist. */
  async resolve(token: string): Promise<User | null> {
    if (!token.startsWith(TOKEN_PREFIX)) return null;

    const found = await this.prisma.apiToken.findUnique({
      where: { tokenHash: hash(token) },
      include: { user: true },
    });
    if (!found) return null;

    // Nicht blockierend: ein fehlgeschlagenes Update soll die Anfrage nicht aufhalten.
    void this.prisma.apiToken
      .update({ where: { id: found.id }, data: { lastUsedAt: new Date() } })
      .catch(() => undefined);

    return found.user;
  }
}
