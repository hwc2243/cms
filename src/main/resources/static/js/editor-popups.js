const closeEditorPopups = () => {
  document.querySelectorAll('.toolbar-popup').forEach((popup) => {
    popup.hidden = true;
  });
};

document.querySelectorAll('[data-popup-toggle]').forEach((toggle) => {
  toggle.addEventListener('click', (event) => {
    event.stopPropagation();
    const popup = document.querySelector(`#${toggle.dataset.popupToggle}`);
    document.querySelectorAll('.toolbar-popup').forEach((other) => {
      if (other !== popup) {
        other.hidden = true;
      }
    });
    popup.hidden = !popup.hidden;
  });
});

document.querySelectorAll('[data-color]').forEach((swatch) => {
  swatch.addEventListener('click', () => {
    const color = swatch.dataset.color;
    window.cmsRichTextEditor?.chain().focus().setColor(color).run();
    const picker = document.querySelector('#text-color');
    if (picker) {
      picker.value = color;
    }
    swatch.closest('.toolbar-popup').hidden = true;
  });
});

document.querySelector('#text-color')?.addEventListener('input', (event) => {
  window.cmsRichTextEditor?.chain().focus().setColor(event.target.value).run();
    event.target.closest('.toolbar-popup').hidden = true;
});

document.querySelectorAll('[data-heading-level]').forEach((button) => {
  button.addEventListener('click', () => {
    window.cmsRichTextEditor?.chain().focus()
      .toggleHeading({ level: Number(button.dataset.headingLevel) })
      .run();
    button.closest('.toolbar-popup').hidden = true;
  });
});

document.querySelector('[data-heading-paragraph]')?.addEventListener('click', () => {
  window.cmsRichTextEditor?.chain().focus().setParagraph().run();
  document.querySelector('[data-heading-paragraph]')?.closest('.toolbar-popup').hidden = true;
});

document.addEventListener('click', (event) => {
  if (!event.target.closest('.toolbar-popup-container')) {
    closeEditorPopups();
  }
});
