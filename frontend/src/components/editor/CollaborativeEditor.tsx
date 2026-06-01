import React, { useRef, useCallback, useEffect, useState } from 'react';
import Editor, { OnMount, Monaco } from '@monaco-editor/react';
import type * as monaco from 'monaco-editor';
import { useAppSelector } from '../../store';
import { useWebSocket } from '../../hooks/useWebSocket';
import { OTClient, monacoChangeToOTOp } from '../../utils/otClient';
import { getColorForUser, injectCursorStyles } from '../../utils/cursorColors';
import { getMonacoLanguage } from '../../utils/languageUtils';
import { OperationMessage, RoomFile } from '../../types';
import { v4 as uuidv4 } from 'uuid';
import LanguageSelector from './LanguageSelector';
import RunButton from './RunButton';
import { executionService, ExecutionResult } from '../../services/executionService';

interface Props {
  file: RoomFile;
  roomId: string;
  readOnly?: boolean;
  onExecutionResult?: (result: ExecutionResult) => void;
}

// Stable client ID for the lifetime of this browser tab
const CLIENT_ID = uuidv4();

export default function CollaborativeEditor({ file, roomId, readOnly = false, onExecutionResult }: Props) {
  const editorRef         = useRef<monaco.editor.IStandaloneCodeEditor | null>(null);
  const monacoRef         = useRef<Monaco | null>(null);
  const otClientRef       = useRef<OTClient>(new OTClient(file.revision));
  const isApplyingRemote  = useRef(false);
  const decorationsRef    = useRef<string[]>([]);

  const currentUser = useAppSelector(s => s.auth.user);
  const cursors     = useAppSelector(s => s.presence.cursors);
  const [language, setLanguage] = useState(file.language);
  const [running, setRunning]   = useState(false);

  const handleRun = useCallback(async () => {
    const editor = editorRef.current;
    if (!editor) return;
    const code = editor.getModel()?.getValue() ?? '';
    setRunning(true);
    try {
      const result = await executionService.execute(roomId, file.id, { language, code });
      onExecutionResult?.(result);
    } catch (e: unknown) {
      const msg = e instanceof Error ? e.message : 'Execution failed';
      onExecutionResult?.({ stdout: '', stderr: '', exitCode: -1, executionTimeMs: 0, timedOut: false, error: msg });
    } finally {
      setRunning(false);
    }
  }, [roomId, file.id, language, onExecutionResult]);

  // ── Apply a remote op to Monaco ──────────────────────────────────────────────
  const applyOpToEditor = useCallback((op: OperationMessage) => {
    const editor = editorRef.current;
    const m      = monacoRef.current;
    if (!editor || !m) return;

    const model = editor.getModel();
    if (!model) return;

    if (op.type === 'INSERT' && op.content) {
      const pos = model.getPositionAt(op.position);
      isApplyingRemote.current = true;
      editor.executeEdits('remote', [{
        range: new m.Range(pos.lineNumber, pos.column, pos.lineNumber, pos.column),
        text: op.content,
      }]);
      isApplyingRemote.current = false;
    } else if (op.type === 'DELETE' && op.length) {
      const startPos = model.getPositionAt(op.position);
      const endPos   = model.getPositionAt(op.position + op.length);
      isApplyingRemote.current = true;
      editor.executeEdits('remote', [{
        range: new m.Range(startPos.lineNumber, startPos.column, endPos.lineNumber, endPos.column),
        text: '',
      }]);
      isApplyingRemote.current = false;
    }
  }, []);

  // ── Handle incoming remote operations ────────────────────────────────────────
  const onRemoteOperation = useCallback((incoming: OperationMessage) => {
    // Own op acknowledged — just update OT state
    if (incoming.clientId === CLIENT_ID) {
      otClientRef.current.ack(incoming.serverRevision!);
      return;
    }
    // Another user's op — transform and apply
    if (incoming.fileId !== file.id) return;

    const serverOp = {
      fileId:   incoming.fileId,
      type:     incoming.type,
      position: incoming.position,
      content:  incoming.content,
      length:   incoming.length,
      revision: incoming.revision ?? 0,
      clientId: incoming.clientId ?? '',
    };

    const transformed = otClientRef.current.applyRemote(serverOp);
    if (!transformed.noop) {
      applyOpToEditor({ ...incoming, ...transformed });
    }
  }, [file.id, applyOpToEditor]);

  const { sendOperation, sendCursor } = useWebSocket({ roomId, fileId: file.id, onRemoteOperation });

  // ── Monaco editor mount ───────────────────────────────────────────────────────
  const handleEditorMount: OnMount = useCallback((editor, m) => {
    editorRef.current  = editor;
    monacoRef.current  = m;
    otClientRef.current = new OTClient(file.revision);

    // Local change handler
    editor.onDidChangeModelContent(event => {
      if (isApplyingRemote.current) return;

      for (const change of event.changes) {
        const ops = monacoChangeToOTOp(
          { rangeOffset: change.rangeOffset, rangeLength: change.rangeLength, text: change.text },
          file.id, CLIENT_ID, otClientRef.current.getRevision()
        );
        for (const op of ops) {
          const tagged = otClientRef.current.applyLocal(op);
          sendOperation({ ...tagged, clientId: CLIENT_ID });
        }
      }
    });

    // Cursor position reporting
    editor.onDidChangeCursorPosition(e => {
      sendCursor(file.id, e.position.lineNumber, e.position.column);
    });
  }, [file.id, file.revision, sendOperation, sendCursor]);

  // ── Remote cursor decorations ─────────────────────────────────────────────────
  useEffect(() => {
    const editor = editorRef.current;
    const m      = monacoRef.current;
    if (!editor || !m) return;

    const model = editor.getModel();
    if (!model) return;

    const newDecorations = Object.values(cursors)
      .filter(c => c.userId !== currentUser?.id)
      .map(cursor => {
        injectCursorStyles(cursor.userId, cursor.color, cursor.username);
        const line   = Math.max(1, Math.min(cursor.line, model.getLineCount()));
        const maxCol = model.getLineMaxColumn(line);
        const col    = Math.max(1, Math.min(cursor.column, maxCol));
        return {
          range: new m.Range(line, col, line, col),
          options: {
            className: `cc-cursor-${cursor.userId}`,
            afterContentClassName: `cc-cursor-label-${cursor.userId}`,
            stickiness: m.editor.TrackedRangeStickiness.NeverGrowsWhenTypingAtEdges,
          },
        };
      });

    decorationsRef.current = editor.deltaDecorations(decorationsRef.current, newDecorations);
  }, [cursors, currentUser?.id]);

  return (
    <div className="editor-container">
      <div className="editor-toolbar">
        <span className="editor-filename">{file.name}</span>
        <div className="editor-toolbar-right">
          <LanguageSelector value={language} onChange={setLanguage} />
          {!readOnly && (
            <RunButton onClick={handleRun} loading={running} />
          )}
        </div>
      </div>
      <Editor
        height="100%"
        language={getMonacoLanguage(language)}
        defaultValue={file.content}
        theme="vs-dark"
        options={{
          fontSize: 14,
          fontFamily: '"JetBrains Mono", "Fira Code", "Cascadia Code", monospace',
          minimap: { enabled: true },
          scrollBeyondLastLine: false,
          wordWrap: 'on',
          readOnly,
          automaticLayout: true,
          renderWhitespace: 'selection',
          smoothScrolling: true,
          cursorBlinking: 'smooth',
          contextmenu: true,
        }}
        onMount={handleEditorMount}
      />
    </div>
  );
}
