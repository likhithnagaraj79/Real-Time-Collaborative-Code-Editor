import React, { useState } from 'react';
import { CreateRoomInput } from '../../types';
import { LANGUAGES } from '../../utils/languageUtils';

interface Props {
  onClose: () => void;
  onCreate: (input: CreateRoomInput) => void;
  loading: boolean;
}

export default function CreateRoomModal({ onClose, onCreate, loading }: Props) {
  const [name, setName]         = useState('');
  const [desc, setDesc]         = useState('');
  const [visibility, setVis]    = useState<'PUBLIC' | 'PRIVATE'>('PRIVATE');
  const [language, setLanguage] = useState('javascript');

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    if (!name.trim()) return;
    onCreate({ name: name.trim(), description: desc.trim() || undefined, visibility, defaultLanguage: language });
  };

  return (
    <div className="modal-backdrop" onClick={onClose}>
      <div className="modal" onClick={e => e.stopPropagation()}>
        <div className="modal-header">
          <h2>Create Room</h2>
          <button className="modal-close" onClick={onClose}>×</button>
        </div>
        <form className="modal-body" onSubmit={handleSubmit}>
          <label>
            Room name
            <input
              autoFocus
              value={name}
              onChange={e => setName(e.target.value)}
              placeholder="my-project"
              required
              maxLength={80}
            />
          </label>
          <label>
            Description
            <input
              value={desc}
              onChange={e => setDesc(e.target.value)}
              placeholder="optional"
              maxLength={300}
            />
          </label>
          <label>
            Default language
            <select value={language} onChange={e => setLanguage(e.target.value)}>
              {LANGUAGES.map(l => <option key={l.id} value={l.id}>{l.label}</option>)}
            </select>
          </label>
          <label className="label-row">
            <span>Visibility</span>
            <div className="radio-group">
              {(['PRIVATE', 'PUBLIC'] as const).map(v => (
                <label key={v} className="radio-label">
                  <input type="radio" value={v} checked={visibility === v} onChange={() => setVis(v)} />
                  {v}
                </label>
              ))}
            </div>
          </label>
          <div className="modal-footer">
            <button type="button" className="btn btn-ghost" onClick={onClose}>Cancel</button>
            <button type="submit" className="btn btn-primary" disabled={loading || !name.trim()}>
              {loading ? 'Creating…' : 'Create Room'}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}
