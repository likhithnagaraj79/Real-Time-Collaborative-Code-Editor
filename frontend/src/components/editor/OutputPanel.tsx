import React from 'react';
import { ExecutionResult } from '../../services/executionService';

interface Props {
  result: ExecutionResult | null;
  loading: boolean;
  onClear: () => void;
}

export default function OutputPanel({ result, loading, onClear }: Props) {
  if (!result && !loading) return null;

  const success = result && !result.timedOut && !result.error && result.exitCode === 0;

  return (
    <div className="output-panel">
      <div className="output-header">
        <span className="output-title">Output</span>
        {result && (
          <span className={`output-status ${success ? 'success' : 'error'}`}>
            {result.timedOut
              ? '⏱ Timed out'
              : result.error
              ? '✗ Error'
              : `Exit ${result.exitCode} · ${result.executionTimeMs}ms`}
          </span>
        )}
        <button className="output-clear" onClick={onClear} title="Clear output">×</button>
      </div>

      <div className="output-body">
        {loading && (
          <div className="output-loading">
            <span className="run-spinner" /> Executing…
          </div>
        )}

        {result?.error && (
          <pre className="output-error">{result.error}</pre>
        )}

        {result?.stdout && (
          <pre className="output-stdout">{result.stdout}</pre>
        )}

        {result?.stderr && (
          <pre className="output-stderr">{result.stderr}</pre>
        )}

        {result && !result.stdout && !result.stderr && !result.error && (
          <span className="output-empty">(no output)</span>
        )}
      </div>
    </div>
  );
}
