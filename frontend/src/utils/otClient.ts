import { OTOperation, OTOperationType } from '../types';

// ─── Transform primitives (mirrors the Java OTEngine) ──────────────────────────

function transformInsertInsert(op1: OTOperation, op2: OTOperation): OTOperation {
  const len2 = op2.content?.length ?? 0;
  if (op1.position < op2.position) return op1;
  if (op1.position > op2.position) return { ...op1, position: op1.position + len2 };
  return op1.clientId <= op2.clientId
    ? op1
    : { ...op1, position: op1.position + len2 };
}

function transformInsertDelete(op1: OTOperation, op2: OTOperation): OTOperation {
  const del2End = op2.position + (op2.length ?? 0);
  if (op1.position <= op2.position) return op1;
  if (op1.position >= del2End) return { ...op1, position: op1.position - (op2.length ?? 0) };
  return { ...op1, position: op2.position }; // clamped inside deleted region
}

function transformDeleteInsert(op1: OTOperation, op2: OTOperation): OTOperation {
  const del1End = op1.position + (op1.length ?? 0);
  const len2 = op2.content?.length ?? 0;
  if (op2.position >= del1End) return op1;
  if (op2.position <= op1.position) return { ...op1, position: op1.position + len2 };
  return { ...op1, length: (op1.length ?? 0) + len2 }; // expand delete
}

function transformDeleteDelete(op1: OTOperation, op2: OTOperation): OTOperation {
  const op1End = op1.position + (op1.length ?? 0);
  const op2End = op2.position + (op2.length ?? 0);

  if (op2.position >= op1End) return op1;
  if (op2End <= op1.position) return { ...op1, position: op1.position - (op2.length ?? 0) };

  const overlap = Math.min(op1End, op2End) - Math.max(op1.position, op2.position);
  const newLen  = (op1.length ?? 0) - overlap;
  if (newLen <= 0) return { ...op1, noop: true };

  const newPos = op1.position < op2.position
    ? op1.position
    : Math.max(0, op1.position - (op2.length ?? 0));
  return { ...op1, position: newPos, length: newLen };
}

export function transform(op1: OTOperation, op2: OTOperation): OTOperation {
  if (op1.noop || op2.noop) return op1;
  if (op1.type === 'INSERT' && op2.type === 'INSERT') return transformInsertInsert(op1, op2);
  if (op1.type === 'INSERT' && op2.type === 'DELETE') return transformInsertDelete(op1, op2);
  if (op1.type === 'DELETE' && op2.type === 'INSERT') return transformDeleteInsert(op1, op2);
  return transformDeleteDelete(op1, op2);
}

// ─── Client OT state machine ───────────────────────────────────────────────────

/**
 * Manages the "pending ops" queue to keep the local editor in sync with the server.
 *
 * State machine:
 *   revision      — last server-confirmed revision
 *   pendingOps    — ops sent but not yet acknowledged
 *
 * applyLocal  → tag op with current revision, push to pending, return op to send
 * ack         → increment revision, pop oldest pending op
 * applyRemote → transform server op through all pending; transform pending through server op
 */
export class OTClient {
  private revision: number;
  private pendingOps: OTOperation[] = [];

  constructor(initialRevision: number) {
    this.revision = initialRevision;
  }

  getRevision(): number {
    return this.revision;
  }

  applyLocal(op: OTOperation): OTOperation {
    const tagged = { ...op, revision: this.revision };
    this.pendingOps.push(tagged);
    return tagged;
  }

  ack(serverRevision: number): void {
    this.revision = serverRevision;
    this.pendingOps.shift(); // oldest pending is now confirmed
  }

  /**
   * Transform a server-originated op through all pending local ops,
   * producing the op that should be applied to the local editor.
   * Also rebases all pending ops on top of the server op.
   */
  applyRemote(serverOp: OTOperation): OTOperation {
    let transformed = serverOp;
    const newPending: OTOperation[] = [];
    let serverOpPrime = serverOp;

    for (const pending of this.pendingOps) {
      const pendingPrime   = transform(pending, serverOpPrime);
      serverOpPrime        = transform(serverOpPrime, pending);
      newPending.push(pendingPrime);
      transformed          = transform(transformed, pending);
    }

    this.pendingOps = newPending;
    return transformed;
  }

  hasPending(): boolean {
    return this.pendingOps.length > 0;
  }
}

// ─── Monaco ↔ OT conversion ───────────────────────────────────────────────────

export interface MonacoChange {
  rangeOffset: number;
  rangeLength: number;
  text: string;
}

export function monacoChangeToOTOp(
  change: MonacoChange,
  fileId: string,
  clientId: string,
  revision: number
): OTOperation[] {
  const ops: OTOperation[] = [];

  // A replace is a delete followed by an insert
  if (change.rangeLength > 0) {
    ops.push({
      fileId,
      type: 'DELETE' as OTOperationType,
      position: change.rangeOffset,
      length: change.rangeLength,
      revision,
      clientId,
    });
  }
  if (change.text.length > 0) {
    ops.push({
      fileId,
      type: 'INSERT' as OTOperationType,
      position: change.rangeOffset,
      content: change.text,
      revision,
      clientId,
    });
  }

  return ops;
}
