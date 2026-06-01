import React from 'react';

interface Props {
  onClick: () => void;
  loading: boolean;
  disabled?: boolean;
}

export default function RunButton({ onClick, loading, disabled }: Props) {
  return (
    <button
      className={`run-btn ${loading ? 'running' : ''}`}
      onClick={onClick}
      disabled={loading || disabled}
      title="Run code (executes in an isolated Docker container)"
    >
      {loading ? (
        <>
          <span className="run-spinner" />
          Running…
        </>
      ) : (
        <>
          <svg width="12" height="12" viewBox="0 0 12 12" fill="currentColor">
            <polygon points="2,1 11,6 2,11" />
          </svg>
          Run
        </>
      )}
    </button>
  );
}
