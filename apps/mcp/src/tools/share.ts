import { z } from 'zod';
import type { McpServer } from '@modelcontextprotocol/sdk/server/mcp.js';
import { shareLinkInputSchema, uuid, type ShareLinkDto } from '@ourspots/shared';
import { apiDelete, apiGet, apiPost } from '../client.js';
import { jsonResult, safe } from '../result.js';

export function registerShareTools(server: McpServer): void {
  server.registerTool(
    'list_share_links',
    {
      title: 'Teilen-Links auflisten',
      description: 'Listet die öffentlichen Teilen-Links einer Reise.',
      inputSchema: { tripId: uuid },
    },
    safe(async ({ tripId }) => jsonResult(await apiGet<ShareLinkDto[]>(`/trips/${tripId}/share`))),
  );

  server.registerTool(
    'create_share_link',
    {
      title: 'Teilen-Link erzeugen',
      description: 'Erzeugt einen öffentlichen, anonym erreichbaren Link zu einer Reise.',
      inputSchema: { tripId: uuid, ...shareLinkInputSchema.shape },
    },
    safe(async ({ tripId, ...input }) =>
      jsonResult(await apiPost<ShareLinkDto>(`/trips/${tripId}/share`, input)),
    ),
  );

  server.registerTool(
    'delete_share_link',
    {
      title: 'Teilen-Link widerrufen',
      description: 'Widerruft einen Teilen-Link; der Link funktioniert danach nicht mehr.',
      inputSchema: { token: z.string().min(1) },
    },
    safe(async ({ token }) => {
      await apiDelete(`/share/${token}`);
      return jsonResult({ revoked: token });
    }),
  );
}
