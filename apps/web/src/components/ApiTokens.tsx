import { useState } from 'react';
import { useApiTokens, useCreateApiToken, useRevokeApiToken } from '../api/hooks';
import { ErrorState, Loading } from './States';
import { formatDate } from '../lib/format';

/**
 * Persoenliche Zugriffstoken fuer Nicht-Browser-Clients, allen voran den
 * MCP-Server: Er bekommt nie das Authelia-Passwort zu sehen, nur einen hier
 * erzeugten Token als `Authorization: Bearer`-Header.
 */
export function ApiTokens() {
  const tokens = useApiTokens();
  const create = useCreateApiToken();
  const revoke = useRevokeApiToken();
  const [name, setName] = useState('');
  const [justCreated, setJustCreated] = useState<string | null>(null);
  const [copied, setCopied] = useState(false);

  const submit = () => {
    const trimmed = name.trim();
    if (!trimmed) return;
    create.mutate(trimmed, {
      onSuccess: (created) => {
        setJustCreated(created.token);
        setCopied(false);
        setName('');
      },
    });
  };

  return (
    <div className="card stack">
      <h2>API-Zugriff</h2>
      <p className="muted small">
        Für Werkzeuge, die OurSpots von außerhalb des Browsers ansprechen – etwa einen MCP-Server
        für Claude. Der Token tritt an die Stelle von Benutzername und Passwort; wer ihn kennt,
        kann in deinem Namen handeln. Bei Verlust einfach widerrufen.
      </p>

      {justCreated && (
        <div className="alert stack">
          <strong>Token erzeugt – er wird nur dieses eine Mal angezeigt:</strong>
          <code style={{ wordBreak: 'break-all' }}>{justCreated}</code>
          <div className="row">
            <button
              type="button"
              className="btn btn--ghost btn--small"
              onClick={async () => {
                try {
                  await navigator.clipboard.writeText(justCreated);
                  setCopied(true);
                } catch {
                  setCopied(false);
                }
              }}
            >
              {copied ? 'Kopiert' : 'Kopieren'}
            </button>
            <button type="button" className="btn btn--ghost btn--small" onClick={() => setJustCreated(null)}>
              Schließen
            </button>
          </div>
        </div>
      )}

      <div className="row">
        <div className="field" style={{ flex: 1 }}>
          <label htmlFor="token-name">Bezeichnung</label>
          <input
            id="token-name"
            value={name}
            onChange={(e) => setName(e.target.value)}
            placeholder="z. B. Claude MCP"
          />
        </div>
        <button
          type="button"
          className="btn"
          disabled={name.trim() === '' || create.isPending}
          onClick={submit}
        >
          {create.isPending ? 'Wird erzeugt …' : 'Token erzeugen'}
        </button>
      </div>
      {create.error != null && <ErrorState error={create.error} />}

      {tokens.isPending && <Loading />}
      {tokens.error && <ErrorState error={tokens.error} />}
      {tokens.data?.length === 0 && <p className="muted">Noch kein Token erzeugt.</p>}

      <ul className="stack" style={{ listStyle: 'none', padding: 0, margin: 0 }}>
        {tokens.data?.map((token) => (
          <li key={token.id} className="row row--between">
            <span>
              <strong>{token.name}</strong>
              <div className="small muted">
                erzeugt {formatDate(token.createdAt)} ·{' '}
                {token.lastUsedAt ? `zuletzt benutzt ${formatDate(token.lastUsedAt)}` : 'noch nie benutzt'}
              </div>
            </span>
            <button
              type="button"
              className="btn btn--danger btn--small"
              disabled={revoke.isPending}
              onClick={() => {
                if (window.confirm(`Token „${token.name}“ widerrufen?`)) revoke.mutate(token.id);
              }}
            >
              Widerrufen
            </button>
          </li>
        ))}
      </ul>
    </div>
  );
}
