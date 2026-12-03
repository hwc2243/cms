import { Editor } from '@tiptap/core';
import StarterKit from '@tiptap/starter-kit';
import TextStyle from '@tiptap/extension-text-style';
import Color from '@tiptap/extension-color';

const editorElement = document.querySelector('#rich-text-editor');
const bodyElement = document.querySelector('#rich-text-body');
const form = bodyElement?.form;

if (editorElement && bodyElement && form) {
  const initialContent = editorElement.innerHTML;
  editorElement.innerHTML = '';

  const editor = new Editor({
    element: editorElement,
    extensions: [StarterKit, TextStyle, Color],
    content: initialContent,
  });
  window.cmsRichTextEditor = editor;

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
