import React, { useEffect, useState, useCallback } from 'react';
import { snapshotService, Snapshot } from '../../services/snapshotService';

interface Props {
  roomId: string;
  fileId: string;
  canEdit: boolean;
}

export default function SnapshotPanel({ roomId, fileId, canEdit }: Props) {
  const [snapshots, setSnapshots] = useState<Snapshot[]>([]);
  const [loading, setLoading]     = useState(false);
  const [saving, setSaving]       = useState(false);
  const [open, setOpen]           = useState(false);

  const load = useCallback(async () => {
    if (!open) return;
    setLoading(true);
    try {
      const list = await snapshotService.list(roomId, fileId);
      setSnapshots(list.sort((a, b) => b.createdAt.localeCompare(a.createdAt)));
    } catch { /* MinIO may not be running locally */ }
    finally { setLoading(false); }
  }, [roomId, fileId, open]);

  useEffect(() => { load(); }, [load]);

  const handleSave = async () => {
    setSaving(true);
    try {
      await snapshotService.take(roomId, fileId);
      await load();
    } finally { setSaving(false); }
  };

  const handleRestore = async (key: string) => {
    if (!window.confirm('Restore this snapshot? Current content will be overwritten.')) return;
    await snapshotService.restore(roomId, fileId, key);
    window.location.reload(); // simplest way to reload the editor content
  };

  const handleDelete = async (key: string) => {
    await snapshotService.remove(roomId, fileId, key);
    setSnapshots(s => s.filter(snap => snap.key !== key));
  };

  const fmt = (iso: string) => new Date(iso).toLocaleString();
  const fmtSize = (bytes: number) => bytes < 1024 ? `${bytes}B` : `${(bytes / 1024).toFixed(1)}KB`;

  return (
    <div className="snapshot-panel">
      <div className="snapshot-header" onClick={() => setOpen(v => !v)}>
        <span>SNAPSHOTS</span>
        <span className="snapshot-toggle">{open ? '▾' : '▸'}</span>
      </div>

      {open && (
        <div className="snapshot-body">
          {canEdit && (
            <button className="btn btn-sm btn-primary snapshot-save" onClick={handleSave} disabled={saving}>
              {saving ? 'Saving…' : '+ Save snapshot'}
            </button>
          )}

          {loading && <div className="snapshot-loading">Loading…</div>}

          {!loading && snapshots.length === 0 && (
            <div className="snapshot-empty">No snapshots yet</div>
          )}

          <ul className="snapshot-list">
            {snapshots.map(snap => (
              <li key={snap.key} className="snapshot-item">
                <div className="snapshot-meta">
                  <span className="snapshot-name">{snap.filename}</span>
                  <span className="snapshot-info">{fmt(snap.createdAt)} · {fmtSize(snap.sizeBytes)}</span>
                </div>
                <div className="snapshot-actions">
                  {canEdit && (
                    <button className="btn-icon" title="Restore" onClick={() => handleRestore(snap.key)}>↩</button>
                  )}
                  <button className="btn-icon danger" title="Delete" onClick={() => handleDelete(snap.key)}>×</button>
                </div>
              </li>
            ))}
          </ul>
        </div>
      )}
    </div>
  );
}
