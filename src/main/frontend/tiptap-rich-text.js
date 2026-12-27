import { Editor } from '@tiptap/core';
import StarterKit from '@tiptap/starter-kit';
import TextStyle from '@tiptap/extension-text-style';
import Color from '@tiptap/extension-color';
import { Extension } from '@tiptap/core';
import { CmsLink, isSafeLinkUrl } from './link';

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
    extensions: [StarterKit, TextStyle, Color, TextAlign, CmsLink],
    content: initialContent,
    editorProps: {
      handleDOMEvents: {
        click: (_view, event) => {
          if (event.target.closest('a')) event.preventDefault();
          return false;
        },
      },
    },
  });

  document.querySelectorAll('[data-align]').forEach((button) => {
    button.addEventListener('click', () => {
      editor.chain().focus().setTextAlign(button.dataset.align).run();
    });
  });
  window.cmsRichTextEditor = editor;

  const toolbar = document.querySelector('.editor-toolbar');
  const linkInput = toolbar?.querySelector('#cms-link-url');
  const linkError = toolbar?.querySelector('#cms-link-error');
  let linkSelection;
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
      if (open && popup.id === 'link-popup') {
        const { from, to } = editor.state.selection;
        linkSelection = { from, to };
        linkInput.value = editor.getAttributes('link').href || '';
        linkError.textContent = '';
        linkInput.focus();
      }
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
  toolbar?.querySelector('[data-text-style]')?.addEventListener('change', (event) => {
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
  toolbar?.querySelector('[data-link-apply]')?.addEventListener('click', applyLink);
  toolbar?.querySelector('[data-link-remove]')?.addEventListener('click', () => {
    editor.chain().focus().setTextSelection(linkSelection).extendMarkRange('link').unsetLink().run();
    closePopups();
  });
  linkInput?.addEventListener('keydown', (event) => {
    if (event.key === 'Enter') {
      event.preventDefault();
      applyLink();
    }
  });
  document.addEventListener('click', (event) => {
    if (!event.target.closest('.toolbar-popup-container')) closePopups();
  });
  document.addEventListener('keydown', (event) => {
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
    const linkButton = toolbar?.querySelector('[data-popup-toggle="link-popup"]');
    linkButton?.classList.toggle('is-active', editor.isActive('link'));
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
