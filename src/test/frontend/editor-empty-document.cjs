const assert = require('node:assert/strict');
const esbuild = require('esbuild');
const Module = require('node:module');
const path = require('node:path');

const output = esbuild.buildSync({
  stdin: {
    contents: `
      import { getSchema } from '@tiptap/core';
      import StarterKit from '@tiptap/starter-kit';
      import { CmsImage, CmsImageClear } from './src/main/frontend/image.js';
      export const schema = getSchema([StarterKit, CmsImage, CmsImageClear]);
    `,
    resolveDir: process.cwd(),
    sourcefile: 'editor-schema-test.js',
  },
  bundle: true, platform: 'node', format: 'cjs', write: false,
});
const filename = path.join(process.cwd(), 'editor-schema-test.cjs');
const testModule = new Module(filename, module);
testModule.paths = module.paths;
testModule._compile(output.outputFiles[0].text, filename);
const {schema} = testModule.exports;

const empty = schema.topNodeType.createAndFill();
assert.equal(empty.firstChild.type.name, 'paragraph', 'empty editor must start with an editable paragraph');
const clearRule = schema.nodes.cmsImageClear.spec.parseDOM[0];
assert.equal(clearRule.tag, 'p.cms-image-clear');
assert.ok(clearRule.priority > (schema.nodes.paragraph.spec.parseDOM[0].priority || 50),
  'existing image-clear paragraphs must parse as clear markers');
console.log('Empty editor starts with a paragraph; image-clear markers retain parse priority.');
