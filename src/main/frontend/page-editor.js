import { mountRichTextEditor } from './tiptap-rich-text';

const editor = document.querySelector('#page-editor');
const components = document.querySelector('#components');
const status = document.querySelector('#editor-status');
let dirty = false;
const instances = new Map();
for (const panel of components.querySelectorAll('[data-cms-editor]')) {
  instances.set(panel, mountRichTextEditor(panel));
}

function markDirty() {
  dirty = true;
  status.textContent = 'Unsaved changes';
}

function updateComponentLabels() {
  components.querySelectorAll('.panel').forEach((panel, index) => {
    panel.querySelector('h2').textContent = `Component ${index + 1}`;
    panel.querySelector('.move-up').disabled = index === 0;
    panel.querySelector('.move-down').disabled = index === components.querySelectorAll('.panel').length - 1;
  });
}

window.confirmCancel = function confirmCancel() {
  return !dirty || confirm('Cancel editing this page? Unsaved changes will be lost.');
}

editor.addEventListener('input', markDirty);
editor.addEventListener('change', markDirty);
editor.addEventListener('submit', (event) => {
  instances.forEach(instance => instance.sync());
  queueMicrotask(() => { if (!event.defaultPrevented) dirty = false; });
});
window.addEventListener('beforeunload', (event) => {
  if (dirty) {
    event.preventDefault();
    event.returnValue = '';
  }
});

components.addEventListener('click', (event) => {
  const panel = event.target.closest('.panel');
  if (!panel) return;
  if (event.target.closest('.remove-component')) {
    instances.get(panel)?.destroy();
    instances.delete(panel);
    panel.remove();
    markDirty();
    updateComponentLabels();
  } else if (event.target.closest('.move-up') && panel.previousElementSibling) {
    components.insertBefore(panel, panel.previousElementSibling);
    markDirty();
    updateComponentLabels();
  } else if (event.target.closest('.move-down') && panel.nextElementSibling) {
    components.insertBefore(panel.nextElementSibling, panel);
    markDirty();
    updateComponentLabels();
  }
});

document.querySelector('#add-component').addEventListener('click', () => {
  const panel = document.querySelector('#page-component-template').content.firstElementChild.cloneNode(true);
  components.appendChild(panel);
  instances.set(panel, mountRichTextEditor(panel));
  markDirty();
  updateComponentLabels();
});

updateComponentLabels();
