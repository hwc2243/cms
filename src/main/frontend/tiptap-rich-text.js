import { Editor } from '@tiptap/core';
import StarterKit from '@tiptap/starter-kit';
import TextStyle from '@tiptap/extension-text-style';
import Color from '@tiptap/extension-color';
import { Extension } from '@tiptap/core';
import { CmsLink, isSafeLinkUrl } from './link';
import { CmsImage, CmsImageClear } from './image';
import { CmsTable, CmsTableCell, CmsTableHeader, CmsTableRoles, CmsTableRow } from './table';

const TextAlign = Extension.create({
  name: 'textAlign',

  addOptions() {
    return {
      types: ['heading', 'paragraph'],
      alignments: ['left', 'center', 'right', 'justify'],
    };
  },

  addGlobalAttributes() {
    return [{
      types: this.options.types,
      attributes: {
        textAlign: {
          default: null,
          parseHTML: (element) => {
            const value = element.style.textAlign;
            return this.options.alignments.includes(value) ? value : null;
          },
          renderHTML: (attributes) => attributes.textAlign
            ? { style: `text-align: ${attributes.textAlign}` }
            : {},
        },
      },
    }];
  },

  addCommands() {
    return {
      setTextAlign: (alignment) => ({ commands }) => {
        if (!this.options.alignments.includes(alignment)) return false;
        let applied = false;
        this.options.types.forEach((type) => {
          applied = commands.updateAttributes(type, { textAlign: alignment }) || applied;
        });
        return applied;
      },
      unsetTextAlign: () => ({ commands }) =>
        (() => {
          let applied = false;
          this.options.types.forEach((type) => {
            applied = commands.updateAttributes(type, { textAlign: null }) || applied;
          });
          return applied;
        })(),
    };
  },
});

let nextEditorId = 0;
const mountedEditors = new WeakMap();
const busyForms = new WeakMap();
function setFormBusy(form, busy) {
  let state = busyForms.get(form);
  if (busy) {
    if (!state) {
      state = {count: 0, buttons: [...form.querySelectorAll('[type="submit"]')].map(button => ({button, disabled: button.disabled}))};
      busyForms.set(form, state);
    }
    state.count++;
    state.buttons.forEach(({button}) => { button.disabled = true; });
  } else if (state && --state.count === 0) {
    state.buttons.forEach(({button, disabled}) => { button.disabled = disabled; });
    busyForms.delete(form);
  }
}

export function mountRichTextEditor(root) {
  if (mountedEditors.has(root)) return mountedEditors.get(root);
  const lifecycle = new AbortController();
  let disposed = false;
  const on = (target, event, handler) => target?.addEventListener(event, handler, {signal: lifecycle.signal});
  const prefix = 'cms-editor-' + (++nextEditorId) + '-';
  const idMap = new Map();
  root.querySelectorAll('[id]').forEach(element => { idMap.set(element.id, prefix + element.id); element.id = prefix + element.id; });
  root.querySelectorAll('[for], [aria-describedby], [data-popup-toggle]').forEach(element => {
    for (const attribute of ['for', 'aria-describedby', 'data-popup-toggle']) {
      const value = element.getAttribute(attribute);
      if (value) element.setAttribute(attribute, value.split(' ').map(id => idMap.get(id) || id).join(' '));
    }
  });
  const find = selector => root.querySelector(selector.replace(/#([\w-]+)/g, (_, id) => '#' + (idMap.get(id) || id)));
  const editorElement = find('#rich-text-editor');
  const bodyElement = find('#rich-text-body');
  const form = bodyElement?.form;
  if (!editorElement || !bodyElement || !form) return null;
  const initialContent = editorElement.innerHTML;
  editorElement.innerHTML = '';
  let editor = null;
  const createEditor = (html) => {
    editor = new Editor({
    element: editorElement,
    extensions: [StarterKit, TextStyle, Color, TextAlign, CmsLink, CmsImage, CmsImageClear,
      CmsTable, CmsTableRow, CmsTableCell, CmsTableHeader, CmsTableRoles],
    content: html,
    editorProps: {
      handleDOMEvents: {
        click: (_view, event) => {
          if (event.target.closest('a')) event.preventDefault();
          return false;
        },
      },
    },
    });
    if (!sourceBody) window.cmsRichTextEditor = editor;
    editor.on('transaction', refreshToolbar);
    editor.on('update', () => { bodyElement.value = editor.getHTML(); root.dispatchEvent(new Event('input', {bubbles: true})); });
    refreshToolbar();
  };

  root.querySelectorAll('[data-align]').forEach((button) => {
    on(button, 'click', () => {
      editor.chain().focus().setTextAlign(button.dataset.align).run();
    });
  });

  const toolbar = find('.editor-toolbar');
  const linkInput = find('#cms-link-url');
  const linkError = find('#cms-link-error');
  let linkSelection;
  let imagePosition;
  const closePopups = () => toolbar?.querySelectorAll('.toolbar-popup').forEach((popup) => {
    popup.hidden = true;
    toolbar.querySelector(`[aria-controls="${popup.id}"]`)?.setAttribute('aria-expanded', 'false');
  });
  on(toolbar, 'mousedown', (event) => {
    if (event.target.closest('button')) event.preventDefault();
  });
  toolbar?.querySelectorAll('[data-popup-toggle]').forEach((button) => {
    button.setAttribute('aria-expanded', 'false');
    button.setAttribute('aria-controls', button.dataset.popupToggle);
    on(button, 'click', () => {
      const popup = toolbar.querySelector(`#${button.dataset.popupToggle}`);
      const open = popup.hidden;
      closePopups();
      popup.hidden = !open;
      button.setAttribute('aria-expanded', String(open));
      if (open && popup === find('#link-popup')) {
        const { from, to } = editor.state.selection;
        linkSelection = { from, to };
        linkInput.value = editor.getAttributes('link').href || '';
        linkError.textContent = '';
        linkInput.focus();
      }
      if (open && popup === find('#image-popup')) {
        imagePosition = editor.state.selection.from;
        const attrs = editor.getAttributes('cmsImage');
        find('#cms-image-asset').value = attrs.assetId || '';
        find('#cms-image-alt').value = attrs.alt || '';
        find('#cms-image-placement').value = attrs.placement || 'left';
        find('#cms-image-size').value = attrs.size || 'medium';
        toolbar.querySelector('[data-image-error]').textContent = '';
      }
    });
  });
  const setColor = (color) => {
    editor.chain().focus().setColor(color).run();
    toolbar.style.setProperty('--cms-text-color', color);
  };
  on(find('#cms-image-asset'), 'change', (event) => {
    find('#cms-image-alt').value = event.target.selectedOptions[0]?.dataset.name || '';
  });
  on(toolbar?.querySelector('[data-image-apply]'), 'click', () => {
    const selected = find('#cms-image-asset').selectedOptions[0];
    if (!selected?.dataset.url) {
      toolbar.querySelector('[data-image-error]').textContent = 'Choose a published image asset. Add images in CMS Assets first.';
      return;
    }
    const attrs = { assetId: selected.value, src: selected.dataset.url,
      alt: find('#cms-image-alt').value,
      placement: find('#cms-image-placement').value,
      size: find('#cms-image-size').value };
    const node = editor.state.doc.nodeAt(imagePosition);
    if (node?.type.name === 'cmsImage') {
      editor.chain().focus().command(({ tr }) => {
        tr.setNodeMarkup(imagePosition, undefined, attrs);
        return true;
      }).run();
    } else {
      editor.chain().focus().setTextSelection(imagePosition)
        .insertContent([{ type: 'cmsImage', attrs }, { type: 'paragraph' }]).run();
    }
    closePopups();
  });
  toolbar?.querySelectorAll('[data-image-placement]').forEach(button => {
    on(button, 'click', () => {
      editor.chain().focus().updateAttributes('cmsImage', { placement: button.dataset.imagePlacement }).run();
    });
  });
  const tableCommands = {
    '[data-table-insert]': () => editor.chain().focus().insertCmsTable().run(),
    '[data-table-add-row]': () => editor.chain().focus().addCmsTableRow().run(),
    '[data-table-delete-row]': () => editor.chain().focus().deleteCmsTableRow().run(),
    '[data-table-add-column]': () => editor.chain().focus().addCmsTableColumn().run(),
    '[data-table-delete-column]': () => editor.chain().focus().deleteCmsTableColumn().run(),
    '[data-table-header]': () => editor.chain().focus().toggleCmsTableHeader().run(),
    '[data-table-delete]': () => editor.chain().focus().deleteCmsTable().run(),
  };
  Object.entries(tableCommands).forEach(([selector, command]) => {
    on(toolbar?.querySelector(selector), 'click', command);
  });
  on(toolbar?.querySelector('[data-image-remove]'), 'click', () => {
    if (editor.isActive('cmsImage')) editor.chain().focus().deleteSelection().run();
  });
  on(toolbar?.querySelector('[data-image-clear]'), 'click', () => {
    if (editor.isActive('cmsImage')) {
      editor.chain().focus().insertContentAt(editor.state.selection.to,
        [{ type: 'cmsImageClear' }, { type: 'paragraph' }]).run();
    } else {
      editor.chain().focus().insertContent([{ type: 'cmsImageClear' }, { type: 'paragraph' }]).run();
    }
  });
  on(find('#image-popup'), 'keydown', (event) => {
    if (event.key === 'Enter' && event.target.tagName === 'INPUT') {
      event.preventDefault();
      toolbar.querySelector('[data-image-apply]').click();
    }
  });
  toolbar?.querySelectorAll('[data-color]').forEach((button) => {
    on(button, 'click', () => {
      setColor(button.dataset.color);
      toolbar.querySelector('input[type="color"]').value = button.dataset.color;
      closePopups();
    });
  });
  on(toolbar?.querySelector('input[type="color"]'), 'input', (event) => {
    setColor(event.target.value);
  });
  on(toolbar?.querySelector('[data-text-style]'), 'change', (event) => {
    const chain = editor.chain().focus();
    if (event.target.value === 'paragraph') chain.setParagraph().run();
    else chain.setHeading({ level: Number(event.target.value) }).run();
  });
  const applyLink = () => {
    const href = linkInput.value.trim();
    if (!isSafeLinkUrl(href)) {
      linkError.textContent = 'Enter a web URL, email link (mailto:), or relative page path.';
      return;
    }
    const chain = editor.chain().focus().setTextSelection(linkSelection).extendMarkRange('link');
    if (linkSelection.from === linkSelection.to && !editor.isActive('link')) {
      chain.insertContent({ type: 'text', text: href, marks: [{ type: 'link', attrs: { href } }] }).run();
    } else {
      chain.setLink({ href }).run();
    }
    closePopups();
  };
  on(toolbar?.querySelector('[data-link-apply]'), 'click', applyLink);
  on(toolbar?.querySelector('[data-link-remove]'), 'click', () => {
    editor.chain().focus().setTextSelection(linkSelection).extendMarkRange('link').unsetLink().run();
    closePopups();
  });
  on(linkInput, 'keydown', (event) => {
    if (event.key === 'Enter') {
      event.preventDefault();
      applyLink();
    }
  });
  on(document, 'click', (event) => {
    if (!toolbar?.contains(event.target) || !event.target.closest('.toolbar-popup-container')) closePopups();
  });
  on(document, 'keydown', (event) => {
    if (event.key === 'Escape' && toolbar?.contains(event.target)) {
      closePopups();
      editor.commands.focus();
    }
  });
  const refreshToolbar = () => {
    toolbar?.querySelectorAll('[data-command], [data-align], [data-heading-level], [data-heading-paragraph]').forEach((button) => {
      const active = button.dataset.align ? editor.isActive({ textAlign: button.dataset.align })
        : button.dataset.headingLevel ? editor.isActive('heading', { level: Number(button.dataset.headingLevel) })
        : button.dataset.headingParagraph ? editor.isActive('paragraph')
        : editor.isActive(button.dataset.command.replace('toggle', '').toLowerCase());
      button.classList.toggle('is-active', active);
      button.setAttribute('aria-pressed', String(active));
    });
    toolbar?.style.setProperty('--cms-text-color', editor.getAttributes('textStyle').color || '#000');
    const styleSelect = toolbar?.querySelector('[data-text-style]');
    if (styleSelect) styleSelect.value = editor.isActive('heading')
      ? String(editor.getAttributes('heading').level) : 'paragraph';
    const linkButton = toolbar?.querySelector('[data-popup-toggle="' + (idMap.get('link-popup') || 'link-popup') + '"]');
    linkButton?.classList.toggle('is-active', editor.isActive('link'));
    toolbar?.querySelectorAll('[data-image-placement], [data-image-remove]').forEach(button => {
      button.disabled = !editor.isActive('cmsImage');
      button.classList.toggle('is-active', !!button.dataset.imagePlacement
        && editor.isActive('cmsImage', { placement: button.dataset.imagePlacement }));
    });
    toolbar?.querySelectorAll('[data-table-add-row], [data-table-delete-row], [data-table-add-column], [data-table-delete-column], [data-table-header], [data-table-delete]')
      .forEach(button => { button.disabled = !editor.isActive('table'); });
  };

  root.querySelectorAll('[data-command]').forEach((button) => {
    on(button, 'click', () => {
      const command = button.dataset.command;
      const chain = editor.chain().focus();
      if (command === 'toggleHeading') {
        chain.toggleHeading({ level: Number(button.dataset.level || 2) }).run();
      } else if (typeof chain[command] === 'function') {
        chain[command]().run();
      }
      button.classList.toggle('is-active', editor.isActive(command.replace('toggle', '').toLowerCase()));
    });
  });

  on(form, 'submit', () => {
    if (editor) bodyElement.value = editor.getHTML();
  });

  on(document.querySelector('#publish-form'), 'submit', () => {
    if (editor) bodyElement.value = editor.getHTML();
  });

  const sourceBody = find('#component-source-body');
  const typeSelect = sourceBody ? root.querySelector('[name="blockType"], [name="componentType"]') : null;
  const richPanel = find('#rich-text-panel');
  const switchStatus = find('#format-switch-status');
  let currentType = typeSelect?.value || 'RICH_TEXT';
  if (currentType === 'RICH_TEXT') createEditor(initialContent);

  on(form, 'submit', (event) => {
    if (busyForms.has(form)) event.preventDefault();
  });
  on(typeSelect, 'change', async () => {
    const nextType = typeSelect.value;
    if (nextType === currentType) return;
    if (nextType === 'MARKDOWN' && currentType !== 'MARKDOWN'
        && !window.confirm('Convert to Markdown? Colors, alignment, image placement, and other rich formatting will be lost. Images and links are retained where possible.')) {
      typeSelect.value = currentType;
      return;
    }
    typeSelect.disabled = true;
    editor?.setEditable(false);
    sourceBody.readOnly = true;
    const toolbarControls = [...toolbar.querySelectorAll('button, input, select')]
      .map(control => ({ control, disabled: control.disabled }));
    toolbarControls.forEach(({ control }) => { control.disabled = true; });
    setFormBusy(form, true);
    switchStatus.textContent = 'Converting content…';
    try {
      const source = editor ? editor.getHTML() : sourceBody.value;
      const headers = { 'Content-Type': 'application/json', 'Accept': 'application/json' };
      if (form.dataset.csrfHeader) headers[form.dataset.csrfHeader] = form.dataset.csrfToken;
      const response = await fetch(form.dataset.convertUrl, {
        method: 'POST', credentials: 'same-origin', headers, signal: lifecycle.signal,
        body: JSON.stringify({ source, fromType: currentType, toType: nextType,
          componentId: form.dataset.componentId ? Number(form.dataset.componentId) : null, pageId: form.dataset.pageId ? Number(form.dataset.pageId) : null }),
      });
      if (!response.ok || !response.headers.get('content-type')?.includes('application/json')) throw new Error();
      const { content } = await response.json();
      if (typeof content !== 'string') throw new Error();
      if (disposed) return;
      if (editor) {
        editor.destroy();
        if (window.cmsRichTextEditor === editor) window.cmsRichTextEditor = null;
        editor = null;
        editorElement.innerHTML = '';
        closePopups();
      }
      sourceBody.value = content;
      bodyElement.value = content;
      const rich = nextType === 'RICH_TEXT';
      richPanel.hidden = !rich;
      bodyElement.disabled = !rich;
      sourceBody.hidden = rich;
      sourceBody.disabled = rich;
      if (rich) createEditor(content);
      currentType = nextType;
      switchStatus.textContent = 'Format changed. Save draft to keep your changes.';
      root.dispatchEvent(new Event('input', {bubbles: true}));
    } catch {
      if (disposed) return;
      typeSelect.value = currentType;
      switchStatus.textContent = 'Could not change format. Your current content has been kept. Please try again.';
    } finally {
      typeSelect.disabled = false;
      sourceBody.readOnly = false;
      toolbarControls.forEach(({ control, disabled }) => { control.disabled = disabled; });
      editor?.setEditable(true);
      if (editor) refreshToolbar();
      setFormBusy(form, false);
    }
  });
  const instance = {
    sync() { if (editor) bodyElement.value = editor.getHTML(); },
    destroy() {
      if (disposed) return;
      disposed = true;
      lifecycle.abort();
      if (window.cmsRichTextEditor === editor) window.cmsRichTextEditor = null;
      editor?.destroy();
      editor = null;
      mountedEditors.delete(root);
    },
  };
  mountedEditors.set(root, instance);
  return instance;
}

for (const root of document.querySelectorAll('[data-cms-editor]')) mountRichTextEditor(root);
if (!document.querySelector('[data-cms-editor]')) {
  const legacy = document.querySelector('#rich-text-body')?.form;
  if (legacy) mountRichTextEditor(legacy);
}
