import { readFile, writeFile } from 'node:fs/promises';
import { basename } from 'node:path';
import { z } from 'zod';
import type { McpServer } from '@modelcontextprotocol/sdk/server/mcp.js';
import { uuid, type ImportResultDto } from '@ourspots/shared';
import { apiGetText, apiPostForm } from '../client.js';
import { jsonResult, safe, textResult } from '../result.js';

export function registerTransferTools(server: McpServer): void {
  server.registerTool(
    'export_trip',
    {
      title: 'Reise exportieren',
      description:
        'Exportiert die Wegpunkte einer Reise als GPX oder KML. Mit `savePath` wird zusätzlich eine lokale Datei geschrieben.',
      inputSchema: {
        tripId: uuid,
        format: z.enum(['gpx', 'kml']).default('gpx'),
        savePath: z.string().optional(),
      },
    },
    safe(async ({ tripId, format, savePath }) => {
      const { text } = await apiGetText(`/trips/${tripId}/export.${format}`);
      if (savePath) {
        await writeFile(savePath, text, 'utf8');
        return jsonResult({ savedTo: savePath, bytes: Buffer.byteLength(text, 'utf8') });
      }
      return textResult(text);
    }),
  );

  server.registerTool(
    'import_spots',
    {
      title: 'Stellplätze importieren',
      description:
        'Importiert Stellplätze aus einer lokalen GPX-, KML- oder CSV-Datei. Bei CSV braucht es Spalten für ' +
        'Breiten-/Längengrad (lat/lon oder Breitengrad/Längengrad). Bereits vorhandene Punkte werden übersprungen.',
      inputSchema: { filePath: z.string().min(1), tripId: uuid.optional() },
    },
    safe(async ({ filePath, tripId }) => {
      const bytes = await readFile(filePath);
      const form = new FormData();
      form.append('file', new Blob([bytes]), basename(filePath));
      if (tripId) form.append('tripId', tripId);
      return jsonResult(await apiPostForm<ImportResultDto>('/import', form));
    }),
  );
}
