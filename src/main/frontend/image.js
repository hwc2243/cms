import { Node, mergeAttributes } from '@tiptap/core';

const placements = ['left', 'right', 'block'];
const sizes = ['small', 'medium', 'large', 'full'];

export const CmsImage = Node.create({
  name: 'cmsImage', group: 'block', atom: true, draggable: true,
  addAttributes() {
    return {
      src: { default: null }, alt: { default: '' },
      assetId: { default: null, parseHTML: el => el.getAttribute('data-cms-asset-id'),
        renderHTML: attrs => attrs.assetId ? { 'data-cms-asset-id': attrs.assetId } : {} },
      placement: { default: 'block',
        parseHTML: el => placements.find(value => el.classList.contains(`cms-image-${value}`)) || 'block',
        renderHTML: () => ({}) },
      size: { default: 'medium',
        parseHTML: el => sizes.find(value => el.classList.contains(`cms-image-width-${value}`)) || 'medium',
        renderHTML: () => ({}) },
    };
  },
  parseHTML() { return [{ tag: 'img[src]' }]; },
  renderHTML({ node, HTMLAttributes }) {
    const placement = placements.includes(node.attrs.placement) ? node.attrs.placement : 'block';
    const size = sizes.includes(node.attrs.size) ? node.attrs.size : 'medium';
    return ['img', mergeAttributes(HTMLAttributes, {
      class: `cms-image cms-image-${placement} cms-image-width-${size}`,
    })];
  },
});

export const CmsImageClear = Node.create({
  // A normal paragraph must remain the default empty block. Parse priority is
  // separate so existing clear markers still take precedence over paragraphs.
  name: 'cmsImageClear', group: 'block', atom: true, priority: 90,
  parseHTML() { return [{ tag: 'p.cms-image-clear', priority: 1000 }]; },
  renderHTML() { return ['p', { class: 'cms-image-clear' }, ['br']]; },
});
