import { readFile, writeFile } from 'node:fs/promises';
import { basename } from 'node:path';
import { z } from 'zod';
import type { McpServer } from '@modelcontextprotocol/sdk/server/mcp.js';
import { uuid, type PhotoDto } from '@ourspots/shared';
import { apiDelete, apiGetBinary, apiPostForm } from '../client.js';
import { jsonResult, safe } from '../result.js';
import type { CallToolResult } from '@modelcontextprotocol/sdk/types.js';

const photoSize = z.enum(['thumb', 'medium', 'original']).default('medium');

export function registerPhotoTools(server: McpServer): void {
  server.registerTool(
    'upload_spot_photo',
    {
      title: 'Foto hochladen',
      description: 'Lädt ein lokales Bild zu einem Stellplatz hoch.',
      inputSchema: { spotId: uuid, filePath: z.string().min(1) },
    },
    safe(async ({ spotId, filePath }) => {
      const bytes = await readFile(filePath);
      const form = new FormData();
      form.append('file', new Blob([bytes]), basename(filePath));
      return jsonResult(await apiPostForm<PhotoDto>(`/spots/${spotId}/photos`, form));
    }),
  );

  server.registerTool(
    'get_photo',
    {
      title: 'Foto abrufen',
      description:
        'Lädt ein Foto. Ohne `savePath` kommt es als Bild in der Antwort zurück; mit `savePath` wird stattdessen eine lokale Datei geschrieben.',
      inputSchema: { id: uuid, size: photoSize, savePath: z.string().optional() },
    },
    safe(async ({ id, size, savePath }): Promise<CallToolResult> => {
      const { bytes, contentType } = await apiGetBinary(`/photos/${id}?size=${size}`);
      if (savePath) {
        await writeFile(savePath, bytes);
        return jsonResult({ savedTo: savePath, bytes: bytes.byteLength });
      }
      return {
        content: [{ type: 'image', data: bytes.toString('base64'), mimeType: contentType ?? 'image/webp' }],
      };
    }),
  );

  server.registerTool(
    'delete_photo',
    { title: 'Foto löschen', description: 'Löscht ein Foto.', inputSchema: { id: uuid } },
    safe(async ({ id }) => {
      await apiDelete(`/photos/${id}`);
      return jsonResult({ deleted: id });
    }),
  );
}
