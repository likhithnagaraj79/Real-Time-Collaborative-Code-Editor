import React, { useState } from 'react';
import { RoomFile, CreateFileInput } from '../../types';
import { extensionForLanguage, LANGUAGES } from '../../utils/languageUtils';

interface Props {
  files: RoomFile[];
  activeFileId: string | null;
  onSelect: (file: RoomFile) => void;
  onCreate: (input: CreateFileInput) => void;
  onDelete: (fileId: string) => void;
  canEdit: boolean;
}

export default function FileTree({ files, activeFileId, onSelect, onCreate, onDelete, canEdit }: Props) {
  const [creating, setCreating]     = useState(false);
  const [newName, setNewName]       = useState('');
  const [newLang, setNewLang]       = useState('javascript');

  const handleCreate = (e: React.FormEvent) => {
    e.preventDefault();
    if (!newName.trim()) return;
    const name = newName.includes('.') ? newName : `${newName}.${extensionForLanguage(newLang)}`;
    onCreate({ name, language: newLang });
    setNewName('');
    setCreating(false);
  };

  return (
    <div className="file-tree">
      <div className="file-tree-header">
        <span>FILES</span>
        {canEdit && (
          <button className="file-tree-add" onClick={() => setCreating(v => !v)} title="New file">+</button>
        )}
      </div>

      {creating && (
        <form className="file-new-form" onSubmit={handleCreate}>
          <input
            autoFocus
            className="file-new-input"
            value={newName}
            onChange={e => setNewName(e.target.value)}
            placeholder="filename"
            onKeyDown={e => e.key === 'Escape' && setCreating(false)}
          />
          <select
            className="file-new-lang"
            value={newLang}
            onChange={e => setNewLang(e.target.value)}
          >
            {LANGUAGES.map(l => <option key={l.id} value={l.id}>{l.label}</option>)}
          </select>
          <button type="submit" className="btn-sm btn-primary">Add</button>
        </form>
      )}

      <ul className="file-list">
        {files.map(file => (
          <li
            key={file.id}
            className={`file-item ${file.id === activeFileId ? 'active' : ''}`}
            onClick={() => onSelect(file)}
          >
            <span className="file-icon">{fileIcon(file.language)}</span>
            <span className="file-name">{file.name}</span>
            {canEdit && (
              <button
                className="file-delete"
                title="Delete file"
                onClick={e => { e.stopPropagation(); onDelete(file.id); }}
              >×</button>
            )}
          </li>
        ))}
      </ul>
    </div>
  );
}

function fileIcon(language: string): string {
  const icons: Record<string, string> = {
    javascript: '🟨', typescript: '🔷', python: '🐍', java: '☕',
    go: '🐹', rust: '🦀', cpp: '⚡', c: '⚡', html: '🌐',
    css: '🎨', json: '{}', markdown: '📝',
  };
  return icons[language] ?? '📄';
}
