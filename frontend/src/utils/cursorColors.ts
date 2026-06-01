const PALETTE = [
  '#FF5733', '#33C3FF', '#A8FF33', '#FF33A8',
  '#33FFD7', '#FFD433', '#9B33FF', '#FF8C33',
  '#33FF8C', '#FF3380', '#33B5FF', '#FFAA33',
];

const assigned = new Map<string, string>();

export function getColorForUser(userId: string): string {
  if (!assigned.has(userId)) {
    const idx = assigned.size % PALETTE.length;
    assigned.set(userId, PALETTE[idx]);
  }
  return assigned.get(userId)!;
}

export function injectCursorStyles(userId: string, color: string, username: string): void {
  const id = `cc-cursor-style-${userId}`;
  if (document.getElementById(id)) return;

  const style = document.createElement('style');
  style.id = id;
  style.textContent = `
    .cc-cursor-${userId} {
      border-left: 2px solid ${color};
      margin-left: -1px;
    }
    .cc-cursor-label-${userId}::before {
      content: '${CSS.escape(username)}';
      background: ${color};
      color: #fff;
      font-size: 11px;
      font-family: sans-serif;
      padding: 1px 4px;
      border-radius: 2px 2px 2px 0;
      position: absolute;
      top: -18px;
      white-space: nowrap;
      z-index: 10;
    }
  `;
  document.head.appendChild(style);
}

export function removeCursorStyles(userId: string): void {
  document.getElementById(`cc-cursor-style-${userId}`)?.remove();
  assigned.delete(userId);
}
