// Dependency-free lifecycle checks against the real shared editor module.
const fs = require('node:fs');
const vm = require('node:vm');
const assert = require('node:assert/strict');
const {setMaxListeners} = require('node:events');

class Element extends EventTarget {
  constructor(id = '') {
    super(); this.id = id; this.dataset = {}; this.attributes = {}; this.disabled = false;
    this.style = {setProperty() {}}; this.classList = {toggle() {}};
  }
  setAttribute(name, value) {
    this.attributes[name] = value;
    if (name === 'data-popup-toggle') this.dataset.popupToggle = value;
  }
  getAttribute(name) { return this.attributes[name] || null; }
  querySelector() { return null; }
  querySelectorAll() { return []; }
  focus() {}
}

const form = new Element();
form.dataset = {convertUrl: '/admin/pages/convert', pageId: '5'};
const save = new Element();
form.querySelectorAll = () => [save];
const instances = [];
class Editor {
  constructor(options) {
    this.html = options.content; this.options = options; this.events = {};
    this.state = {selection: {from: 1, to: 1}};
    this.commandsRun = []; instances.push(this);
  }
  on(name, handler) { this.events[name] = handler; }
  getHTML() { return this.html; }
  getAttributes() { return {}; }
  isActive() { return false; }
  setEditable() {}
  destroy() { this.destroyed = true; }
  chain() {
    const chain = new Proxy({}, {get: (_, name) => (...args) => {
      this.commandsRun.push([name, ...args]); return name === 'run' ? true : chain;
    }});
    return chain;
  }
}

function root(type = 'RICH_TEXT') {
  const result = new Element();
  const editor = new Element('rich-text-editor'); editor.innerHTML = '<p>Original</p>';
  const body = new Element('rich-text-body'); body.form = form;
  const source = new Element('component-source-body'); source.value = 'Original';
  const panel = new Element('rich-text-panel');
  const status = new Element('format-switch-status');
  const select = new Element(); select.value = type;
  const popup = new Element('link-popup'); popup.hidden = true;
  const input = new Element('cms-link-url');
  const error = new Element('cms-link-error');
  const toggle = new Element(); toggle.setAttribute('data-popup-toggle', 'link-popup');
  const bold = new Element(); bold.dataset.command = 'toggleBold';
  const toolbar = new Element();
  const nodes = [editor, body, source, panel, status, popup, input, error, toggle, bold];
  const query = selector => {
    if (selector[0] === '#') return nodes.find(node => node.id === selector.slice(1)) || null;
    if (selector.includes('[name=')) return select;
    if (selector === '.editor-toolbar') return toolbar;
    if (selector.startsWith('[data-popup-toggle=')) return selector.includes(toggle.dataset.popupToggle) ? toggle : null;
    if (selector.startsWith('[aria-controls=')) return toggle;
    return null;
  };
  const queryAll = selector => {
    if (selector === '[id]') return nodes.filter(node => node.id);
    if (selector.startsWith('[for]')) return [toggle];
    if (selector === '[data-popup-toggle]') return [toggle];
    if (selector.startsWith('[data-command]')) return [bold];
    if (selector === '.toolbar-popup') return [popup];
    return [];
  };
  result.querySelector = toolbar.querySelector = query;
  result.querySelectorAll = toolbar.querySelectorAll = queryAll;
  toolbar.contains = node => nodes.includes(node);
  return {result, editor, body, source, panel, select, popup, toggle, bold};
}

const pending = [];
let confirmed = true;
const document = new Element();
const context = vm.createContext({
  document, window: {confirm: () => confirmed}, Event,
  AbortController: class extends AbortController {
    constructor() { super(); setMaxListeners(0, this.signal); }
  },
  Editor, Extension: {create: () => ({})}, StarterKit: {}, TextStyle: {}, Color: {},
  CmsLink: {}, CmsImage: {}, CmsImageClear: {}, isSafeLinkUrl: () => true,
  fetch: (_url, options) => new Promise((resolve, reject) => {
    options.signal.addEventListener('abort', () => reject(new Error('aborted')), {once: true});
    pending.push({request: JSON.parse(options.body), resolve: content => resolve({
      ok: true, headers: {get: () => 'application/json'}, json: async () => ({content}),
    })});
  }),
});
const code = fs.readFileSync('src/main/frontend/tiptap-rich-text.js', 'utf8')
  .replace(/^import .*;$/gm, '').replace('export function mountRichTextEditor', 'function mountRichTextEditor');
vm.runInContext(code + '\nglobalThis.mount = mountRichTextEditor;', context);
const settle = () => new Promise(setImmediate);

(async () => {
  const a = root(); const b = root();
  const first = context.mount(a.result); const second = context.mount(b.result);
  assert.equal(context.mount(a.result), first);
  assert.equal(instances.length, 2);
  assert.notEqual(a.body.id, b.body.id);
  assert.equal(a.toggle.getAttribute('aria-controls'), a.popup.id);
  a.bold.dispatchEvent(new Event('click'));
  assert.ok(instances[0].commandsRun.some(([name]) => name === 'toggleBold'));
  assert.equal(instances[1].commandsRun.length, 0);
  instances[0].html = '<p>First body</p>'; instances[1].html = '<p>Second body</p>';
  first.sync(); second.sync();
  assert.equal(a.body.value, '<p>First body</p>');
  assert.equal(b.body.value, '<p>Second body</p>');
  confirmed = false; a.select.value = 'MARKDOWN'; a.select.dispatchEvent(new Event('change'));
  assert.equal(a.select.value, 'RICH_TEXT'); assert.equal(pending.length, 0);
  confirmed = true;
  a.select.value = 'MARKDOWN'; a.select.dispatchEvent(new Event('change'));
  b.select.value = 'MARKDOWN'; b.select.dispatchEvent(new Event('change'));
  assert.equal(save.disabled, true);
  const submit = new Event('submit', {cancelable: true}); form.dispatchEvent(submit);
  assert.equal(submit.defaultPrevented, true);
  assert.equal(pending[0].request.pageId, 5);
  pending[0].resolve('First body'); await settle();
  assert.equal(a.source.value, 'First body'); assert.equal(a.body.disabled, true);
  assert.equal(save.disabled, true);
  second.destroy(); await settle();
  assert.equal(instances[1].destroyed, true);
  assert.equal(save.disabled, false);
  const calls = pending.length;
  b.select.dispatchEvent(new Event('change')); assert.equal(pending.length, calls);
  const c = root('MARKDOWN'); const third = context.mount(c.result);
  c.select.value = 'RICH_TEXT'; c.select.dispatchEvent(new Event('change'));
  pending.at(-1).resolve('<p>New rich body</p>'); await settle();
  assert.equal(c.source.disabled, true); third.sync();
  assert.equal(c.body.value, '<p>New rich body</p>');
  first.destroy(); third.destroy();
  console.log('Shared-editor checks passed: isolated controls, unique IDs, independent bodies, cancel, concurrent conversions, submit blocking, removal during conversion, new blocks, and cleanup.');
})().catch(error => {console.error(error); process.exitCode = 1;});
