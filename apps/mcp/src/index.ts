#!/usr/bin/env node
import { McpServer } from '@modelcontextprotocol/sdk/server/mcp.js';
import { StdioServerTransport } from '@modelcontextprotocol/sdk/server/stdio.js';
import { registerAdminTools } from './tools/admin.js';
import { registerGeocodeTools } from './tools/geocode.js';
import { registerJournalTools } from './tools/journal.js';
import { registerPhotoTools } from './tools/photos.js';
import { registerProfileTools } from './tools/profile.js';
import { registerRoutingTools } from './tools/routing.js';
import { registerShareTools } from './tools/share.js';
import { registerSpotTools } from './tools/spots.js';
import { registerTransferTools } from './tools/transfer.js';
import { registerTripTools } from './tools/trips.js';
import { registerVehicleTools } from './tools/vehicles.js';

const server = new McpServer({ name: 'ourspots', version: '0.1.0' });

registerProfileTools(server);
registerSpotTools(server);
registerTripTools(server);
registerRoutingTools(server);
registerVehicleTools(server);
registerJournalTools(server);
registerShareTools(server);
registerTransferTools(server);
registerPhotoTools(server);
registerGeocodeTools(server);
registerAdminTools(server);

const transport = new StdioServerTransport();
await server.connect(transport);
