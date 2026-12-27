import { Mark, mergeAttributes } from '@tiptap/core';

export function isSafeLinkUrl(href) {
  if (typeof href !== 'string' || !href.trim()) return false;
  try {
    return ['http:', 'https:', 'mailto:'].includes(
      new URL(href.trim(), 'https://cms.invalid/').protocol);
  } catch {
    return false;
  }
}

// Link authoring for the pinned StarterKit, which does not include a link mark.
export const CmsLink = Mark.create({
  name: 'link',
  priority: 1000,
  inclusive: false,
  addAttributes() {
    return {
      href: { default: null },
      title: { default: null },
    };
  },
  parseHTML() {
    return [{
      tag: 'a[href]',
      getAttrs: (element) => isSafeLinkUrl(element.getAttribute('href')) ? null : false,
    }];
  },
  renderHTML({ HTMLAttributes }) {
    if (!isSafeLinkUrl(HTMLAttributes.href)) return ['span', {}, 0];
    return ['a', mergeAttributes(HTMLAttributes, { rel: 'noopener noreferrer' }), 0];
  },
  addCommands() {
    return {
      setLink: (attributes) => ({ commands }) =>
        isSafeLinkUrl(attributes.href) && commands.setMark(this.name, attributes),
      unsetLink: () => ({ commands }) => commands.unsetMark(this.name, { extendEmptyMarkRange: true }),
    };
  },
});
