const fs = require('node:fs');
const vm = require('node:vm');
const assert = require('node:assert/strict');

class Element extends EventTarget {
  constructor(parent = null) { super(); this.parent = parent; this.dataset = {}; this.open = false; }
  contains(target) { return !!target && (target === this || this.contains(target.parent)); }
  closest() { return null; }
  querySelectorAll() { return []; }
}
const document = new Element();
const nav = new Element();
const parentItem = new Element(nav);
const parentMenu = new Element(parentItem);
const childItem = new Element(parentMenu);
const childMenu = new Element(childItem);
const siblingItem = new Element(nav);
const siblingMenu = new Element(siblingItem);
const all = [parentMenu, childMenu, siblingMenu];
let focused = null;
for (const menu of all) {
  menu.closest = () => menu.parent;
  menu.querySelectorAll = () => all.filter(candidate => candidate !== menu && menu.contains(candidate) && candidate.open);
  menu.querySelector = () => ({focus() {focused = menu;}});
}
nav.querySelectorAll = selector => selector.includes('[open]') ? all.filter(menu => menu.open) : all;
document.querySelectorAll = () => [nav];
let fineMouse = true;
const sandbox = vm.createContext({document, window: {matchMedia: () => ({matches: fineMouse})}});
const code = fs.readFileSync('src/main/resources/static/js/cms-navigation.js', 'utf8');
vm.runInContext(code, sandbox);
const pointer = (item, name, pointerType = 'mouse') => {
  const event = new Event(name); Object.defineProperty(event, 'pointerType', {value: pointerType}); item.dispatchEvent(event);
};
pointer(parentItem, 'pointerenter'); assert.equal(parentMenu.open, true);
pointer(childItem, 'pointerenter'); assert.equal(childMenu.open, true); assert.equal(parentMenu.open, true);
pointer(childItem, 'pointerleave'); assert.equal(childMenu.open, false); assert.equal(parentMenu.open, true);
pointer(siblingItem, 'pointerenter'); assert.equal(siblingMenu.open, true); assert.equal(parentMenu.open, false);
pointer(siblingItem, 'pointerleave'); assert.equal(siblingMenu.open, false);
nav.dataset.dropdownTrigger = 'click';
pointer(parentItem, 'pointerenter'); assert.equal(parentMenu.open, false);
parentMenu.open = true;
pointer(parentItem, 'pointerleave'); assert.equal(parentMenu.open, true);
document.dispatchEvent(new Event('click')); assert.equal(parentMenu.open, false);
nav.dataset.dropdownTrigger = 'hover';
pointer(parentItem, 'pointerenter', 'touch'); assert.equal(parentMenu.open, false);
fineMouse = false; pointer(parentItem, 'pointerenter'); assert.equal(parentMenu.open, false);
fineMouse = true;
parentMenu.open = childMenu.open = true;
const escape = new Event('keydown', {cancelable: true}); Object.defineProperty(escape, 'key', {value: 'Escape'});
nav.dispatchEvent(escape);
assert.equal(childMenu.open, false); assert.equal(parentMenu.open, true); assert.equal(focused, childMenu);
const focusout = new Event('focusout'); Object.defineProperty(focusout, 'relatedTarget', {value: new Element()});
nav.dispatchEvent(focusout); assert.equal(parentMenu.open, false);
console.log('Navigation checks passed: hover enter/leave, nested menus, sibling dismissal, click override, touch fallback, Escape, and focus leaving.');
