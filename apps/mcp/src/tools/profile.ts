import type { McpServer } from '@modelcontextprotocol/sdk/server/mcp.js';
import { homeInputSchema, type UserDto } from '@ourspots/shared';
import { apiDelete, apiGet, apiPut } from '../client.js';
import { jsonResult, safe } from '../result.js';

export function registerProfileTools(server: McpServer): void {
  server.registerTool(
    'whoami',
    {
      title: 'Eigenes Profil',
      description: 'Zeigt den angemeldeten Nutzer: Name, E-Mail, Rolle und Heimatadresse.',
    },
    safe(async () => jsonResult(await apiGet<UserDto>('/auth/me'))),
  );

  server.registerTool(
    'set_home',
    {
      title: 'Zuhause festlegen',
      description:
        'Setzt oder aendert die Heimatadresse des Nutzers. Dient als Vorschlag fuer Start und Ziel einer Reise.',
      inputSchema: homeInputSchema.shape,
    },
    safe(async (input) => jsonResult(await apiPut<UserDto>('/auth/me/home', input))),
  );

  server.registerTool(
    'clear_home',
    {
      title: 'Zuhause entfernen',
      description: 'Entfernt die hinterlegte Heimatadresse.',
    },
    safe(async () => jsonResult(await apiDelete<UserDto>('/auth/me/home'))),
  );
}
