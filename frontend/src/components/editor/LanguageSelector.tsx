import React from 'react';
import { LANGUAGES } from '../../utils/languageUtils';

interface Props {
  value: string;
  onChange: (lang: string) => void;
}

export default function LanguageSelector({ value, onChange }: Props) {
  return (
    <select
      className="language-selector"
      value={value}
      onChange={e => onChange(e.target.value)}
      title="Language"
    >
      {LANGUAGES.map(lang => (
        <option key={lang.id} value={lang.id}>{lang.label}</option>
      ))}
    </select>
  );
}
