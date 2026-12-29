import { Extension, Node } from '@tiptap/core';
import {
  addColumnAfter,
  addRowAfter,
  deleteColumn,
  deleteRow,
  deleteTable,
  tableEditing,
  toggleHeaderRow,
} from 'prosemirror-tables';

export const CmsTableRoles = Extension.create({
  name: 'cmsTableRoles',
  extendNodeSchema(extension) {
    const roles = { table: 'table', tableRow: 'row', tableCell: 'cell', tableHeader: 'header_cell' };
    return roles[extension.name] ? { tableRole: roles[extension.name] } : {};
  },
});

export const CmsTable = Node.create({
  name: 'table',
  group: 'block',
  content: 'tableRow+',
  isolating: true,
  parseHTML() { return [{ tag: 'table' }]; },
  renderHTML() { return ['table', ['tbody', 0]]; },
  addProseMirrorPlugins() { return [tableEditing()]; },
  addCommands() {
    return {
      insertCmsTable: (options = {}) => ({ commands }) => commands.insertContent({
        type: this.name,
        content: Array.from({ length: options.rows || 3 }, (_, row) => ({
          type: 'tableRow',
          content: Array.from({ length: options.cols || 3 }, () => ({
            type: row === 0 && options.withHeader !== false ? 'tableHeader' : 'tableCell',
            content: [{ type: 'paragraph' }],
          })),
        })),
      }),
      addCmsTableRow: () => ({ state, dispatch }) => addRowAfter(state, dispatch),
      deleteCmsTableRow: () => ({ state, dispatch }) => deleteRow(state, dispatch),
      addCmsTableColumn: () => ({ state, dispatch }) => addColumnAfter(state, dispatch),
      deleteCmsTableColumn: () => ({ state, dispatch }) => deleteColumn(state, dispatch),
      deleteCmsTable: () => ({ state, dispatch }) => deleteTable(state, dispatch),
      toggleCmsTableHeader: () => ({ state, dispatch }) => toggleHeaderRow(state, dispatch),
    };
  },
});

export const CmsTableRow = Node.create({
  name: 'tableRow',
  content: '(tableCell | tableHeader)*',
  parseHTML() { return [{ tag: 'tr' }]; },
  renderHTML() { return ['tr', 0]; },
});

const cellAttrs = {
  colspan: { default: 1, parseHTML: element => Number(element.getAttribute('colspan') || 1),
    renderHTML: attrs => attrs.colspan === 1 ? {} : { colspan: attrs.colspan } },
  rowspan: { default: 1, parseHTML: element => Number(element.getAttribute('rowspan') || 1),
    renderHTML: attrs => attrs.rowspan === 1 ? {} : { rowspan: attrs.rowspan } },
  colwidth: { default: null, parseHTML: element => element.getAttribute('data-colwidth')?.split(',').map(Number) || null,
    renderHTML: attrs => attrs.colwidth ? { 'data-colwidth': attrs.colwidth.join(',') } : {} },
};

export const CmsTableCell = Node.create({
  name: 'tableCell',
  content: 'block+',
  isolating: true,
  addAttributes() { return cellAttrs; },
  parseHTML() { return [{ tag: 'td' }]; },
  renderHTML({ HTMLAttributes }) { return ['td', HTMLAttributes, 0]; },
});

export const CmsTableHeader = Node.create({
  name: 'tableHeader',
  content: 'block+',
  isolating: true,
  addAttributes() { return cellAttrs; },
  parseHTML() { return [{ tag: 'th' }]; },
  renderHTML({ HTMLAttributes }) { return ['th', HTMLAttributes, 0]; },
});
