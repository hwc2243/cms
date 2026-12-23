import { Editor } from '@tiptap/core';
import StarterKit from '@tiptap/starter-kit';
import TextStyle from '@tiptap/extension-text-style';
import Color from '@tiptap/extension-color';
import { Extension } from '@tiptap/core';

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

const editorElement = document.querySelector('#rich-text-editor');
const bodyElement = document.querySelector('#rich-text-body');
const form = bodyElement?.form;

if (editorElement && bodyElement && form) {
  const initialContent = editorElement.innerHTML;
  editorElement.innerHTML = '';

  const editor = new Editor({
    element: editorElement,
    extensions: [StarterKit, TextStyle, Color, TextAlign],
    content: initialContent,
  });

  document.querySelectorAll('[data-align]').forEach((button) => {
    button.addEventListener('click', () => {
      editor.chain().focus().setTextAlign(button.dataset.align).run();
    });
  });
  window.cmsRichTextEditor = editor;

  const toolbar = document.querySelector('.editor-toolbar');
  const closePopups = () => toolbar?.querySelectorAll('.toolbar-popup').forEach((popup) => {
    popup.hidden = true;
    toolbar.querySelector(`[aria-controls="${popup.id}"]`)?.setAttribute('aria-expanded', 'false');
  });
  toolbar?.addEventListener('mousedown', (event) => {
    if (event.target.closest('button')) event.preventDefault();
  });
  toolbar?.querySelectorAll('[data-popup-toggle]').forEach((button) => {
    button.setAttribute('aria-expanded', 'false');
    button.setAttribute('aria-controls', button.dataset.popupToggle);
    button.addEventListener('click', () => {
      const popup = toolbar.querySelector(`#${button.dataset.popupToggle}`);
      const open = popup.hidden;
      closePopups();
      popup.hidden = !open;
      button.setAttribute('aria-expanded', String(open));
    });
  });
  const setColor = (color) => {
    editor.chain().focus().setColor(color).run();
    toolbar.style.setProperty('--cms-text-color', color);
  };
  toolbar?.querySelectorAll('[data-color]').forEach((button) => {
    button.addEventListener('click', () => {
      setColor(button.dataset.color);
      toolbar.querySelector('input[type="color"]').value = button.dataset.color;
      closePopups();
    });
  });
  toolbar?.querySelector('input[type="color"]')?.addEventListener('input', (event) => {
    setColor(event.target.value);
  });
  toolbar?.querySelectorAll('[data-heading-level]').forEach((button) => {
    button.addEventListener('click', () => {
      editor.chain().focus().setHeading({ level: Number(button.dataset.headingLevel) }).run();
    });
  });
  toolbar?.querySelector('[data-heading-paragraph]')?.addEventListener('click', () => {
    editor.chain().focus().setParagraph().run();
  });
  document.addEventListener('click', (event) => {
    if (!event.target.closest('.toolbar-popup-container')) closePopups();
  });
  document.addEventListener('keydown', (event) => {
    if (event.key === 'Escape') closePopups();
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
  };
  editor.on('transaction', refreshToolbar);
  refreshToolbar();

  document.querySelectorAll('[data-command]').forEach((button) => {
    button.addEventListener('click', () => {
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

  form.addEventListener('submit', () => {
    bodyElement.value = editor.getHTML();
  });

  document.querySelector('#publish-form')?.addEventListener('submit', () => {
    bodyElement.value = editor.getHTML();
  });
}
