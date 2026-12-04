# @ourspots/mcp

Ein MCP-Server, über den Claude (oder ein anderer MCP-Client) direkt auf
OurSpots zugreifen kann: Stellplätze, Reisen, Fahrzeuge, Zuhause, Tagebuch,
Tankungen, Ausgaben, Fotos, Teilen-Links, Import/Export, Geocoding und
Nutzerverwaltung. Bewusst **nicht** dabei: alles rund um das Reisevideo
(Rendern dauert Minuten und bindet einen ganzen Container).

## Token erzeugen

Der Server authentifiziert sich mit einem persönlichen Zugriffstoken, nicht
mit deinem Authelia-Passwort. Erzeuge ihn einmalig über die Weboberfläche:

1. Auf [spots.kirkanos.net](https://spots.kirkanos.net) anmelden.
2. Einstellungen → Abschnitt „API-Zugriff" → Name eingeben (z. B. „Claude
   MCP") → „Token erzeugen".
3. Den angezeigten Token sofort kopieren – er wird kein zweites Mal angezeigt.
   Bei Verlust einfach einen neuen erzeugen und den alten widerrufen.

## Bauen

```bash
npm run build -w @ourspots/mcp
```

## Einrichten (Claude Code)

```bash
claude mcp add ourspots \
  --env OURSPOTS_API_URL=https://spots.kirkanos.net/api \
  --env OURSPOTS_API_TOKEN=osp_… \
  -- node /pfad/zu/WoMoPlaner/apps/mcp/dist/index.js
```

## Einrichten (Claude Desktop oder ein anderer MCP-Client)

In der jeweiligen MCP-Konfiguration (z. B.
`claude_desktop_config.json` unter `mcpServers`):

```json
{
  "mcpServers": {
    "ourspots": {
      "command": "node",
      "args": ["/pfad/zu/WoMoPlaner/apps/mcp/dist/index.js"],
      "env": {
        "OURSPOTS_API_URL": "https://spots.kirkanos.net/api",
        "OURSPOTS_API_TOKEN": "osp_…"
      }
    }
  }
}
```

Für die lokale Entwicklung zeigt `OURSPOTS_API_URL` stattdessen auf
`http://localhost:3000/api`, und der Token kommt von einer lokal laufenden
API (siehe `../../README.md` für `npm run dev`).

## Werkzeuge

Ein Werkzeug je API-Endpunkt, u. a. `list_spots`/`upsert_spot`/`delete_spot`,
`list_trips`/`create_trip`/`update_trip`, `get_stages`/`set_stages`,
`get_waypoints`/`set_waypoints`, `route_trip`/`optimize_route`,
`list_vehicles`/`upsert_vehicle`, `set_home`/`clear_home`,
`list_diary_entries`/`list_fuel_logs`/`list_expenses` (je mit
Anlegen/Ändern/Löschen) plus `get_trip_stats`, `upload_spot_photo`/`get_photo`,
`create_share_link`, `export_trip`/`import_spots`, `geocode_search`/
`geocode_reverse` sowie `admin_list_users`/`admin_set_role` (nur für
Administratoren). `whoami` zeigt das eigene Profil.

Werkzeuge mit einem lokalen Dateipfad (`upload_spot_photo`, `import_spots`,
`get_photo`/`export_trip` mit `savePath`) lesen bzw. schreiben Dateien auf dem
Rechner, auf dem dieser MCP-Server läuft.
