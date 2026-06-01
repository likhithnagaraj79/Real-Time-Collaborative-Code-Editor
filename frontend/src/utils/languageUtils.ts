export interface Language {
  id: string;
  label: string;
  extension: string;
  monacoId: string;
}

export const LANGUAGES: Language[] = [
  { id: 'javascript', label: 'JavaScript', extension: 'js',   monacoId: 'javascript' },
  { id: 'typescript', label: 'TypeScript', extension: 'ts',   monacoId: 'typescript' },
  { id: 'python',     label: 'Python',     extension: 'py',   monacoId: 'python'     },
  { id: 'java',       label: 'Java',       extension: 'java', monacoId: 'java'       },
  { id: 'go',         label: 'Go',         extension: 'go',   monacoId: 'go'         },
  { id: 'rust',       label: 'Rust',       extension: 'rs',   monacoId: 'rust'       },
  { id: 'cpp',        label: 'C++',        extension: 'cpp',  monacoId: 'cpp'        },
  { id: 'c',          label: 'C',          extension: 'c',    monacoId: 'c'          },
  { id: 'html',       label: 'HTML',       extension: 'html', monacoId: 'html'       },
  { id: 'css',        label: 'CSS',        extension: 'css',  monacoId: 'css'        },
  { id: 'json',       label: 'JSON',       extension: 'json', monacoId: 'json'       },
  { id: 'markdown',   label: 'Markdown',   extension: 'md',   monacoId: 'markdown'   },
];

export function getMonacoLanguage(lang: string): string {
  return LANGUAGES.find(l => l.id === lang)?.monacoId ?? lang;
}

export function extensionForLanguage(lang: string): string {
  return LANGUAGES.find(l => l.id === lang)?.extension ?? 'txt';
}
