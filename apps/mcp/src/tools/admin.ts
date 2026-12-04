import type { McpServer } from '@modelcontextprotocol/sdk/server/mcp.js';
import { adminRolleInputSchema, einrichtungInputSchema, type AdminUserDto } from '@ourspots/shared';
import { apiGet, apiPost } from '../client.js';
import { jsonResult, safe } from '../result.js';

/**
 * Funktioniert nur, wenn der Token-Inhaber Administrator ist (oder, bei der
 * Ersteinrichtung, noch keiner existiert) – das erzwingt bereits die API.
 */
export function registerAdminTools(server: McpServer): void {
  server.registerTool(
    'admin_einrichtung_status',
    {
      title: 'Ersteinrichtung-Status',
      description: 'Ob diese Installation noch einen ersten Administrator braucht.',
    },
    safe(async () => jsonResult(await apiGet<{ offen: boolean }>('/admin/einrichtung'))),
  );

  server.registerTool(
    'admin_claim_einrichtung',
    {
      title: 'Administrator werden',
      description:
        'Übernimmt die Administratorrolle einer frisch eingerichteten Installation mit dem Token aus dem Server-Log.',
      inputSchema: einrichtungInputSchema.shape,
    },
    safe(async (input) => {
      await apiPost('/admin/einrichtung', input);
      return jsonResult({ ok: true });
    }),
  );

  server.registerTool(
    'admin_list_users',
    { title: 'Nutzer auflisten', description: 'Listet alle Nutzer mit Rolle und Rechten.' },
    safe(async () => jsonResult(await apiGet<AdminUserDto[]>('/admin/users'))),
  );

  server.registerTool(
    'admin_set_role',
    {
      title: 'Rolle setzen',
      description: 'Setzt Rolle und Video-Rendern-Recht eines Nutzers.',
      inputSchema: adminRolleInputSchema.shape,
    },
    safe(async (input) => jsonResult(await apiPost<AdminUserDto[]>('/admin/users', input))),
  );
}
