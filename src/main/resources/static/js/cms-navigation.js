(() => {
  for (const nav of document.querySelectorAll('[data-cms-navigation]')) {
    if (nav.dataset.cmsNavigationReady) continue;
    nav.dataset.cmsNavigationReady = 'true';
    const menus = () => [...nav.querySelectorAll('details[open]')];
    const close = menu => {
      menu.open = false;
      for (const nested of menu.querySelectorAll('details[open]')) nested.open = false;
    };
    const hoverEnabled = event => (nav.dataset.dropdownTrigger || 'hover') === 'hover'
      && event.pointerType === 'mouse' && window.matchMedia('(hover: hover) and (pointer: fine)').matches;
    for (const menu of nav.querySelectorAll('details.cms-page-dropdown')) {
      const item = menu.closest('.cms-page-menu-item');
      item.addEventListener('pointerenter', event => {
        if (!hoverEnabled(event)) return;
        for (const other of menus()) {
          if (other !== menu && !other.contains(menu) && !menu.contains(other)) close(other);
        }
        menu.open = true;
      });
      item.addEventListener('pointerleave', event => {
        if (!hoverEnabled(event)) return;
        // Keep keyboard-focused submenu links available even when the mouse moves.
        if (menu.contains(document.activeElement) && document.activeElement.matches(':focus-visible')) return;
        close(menu);
      });
    }
    document.addEventListener('click', event => {
      for (const menu of menus()) if (!menu.contains(event.target)) close(menu);
    });
    nav.addEventListener('keydown', event => {
      if (event.key !== 'Escape') return;
      const menu = event.target.closest('details[open]') || menus().at(-1);
      if (menu) {
        close(menu);
        menu.querySelector('summary').focus();
        event.preventDefault();
      }
    });
    nav.addEventListener('focusout', event => {
      if (event.relatedTarget && !nav.contains(event.relatedTarget)) {
        for (const menu of menus()) close(menu);
      }
    });
  }
})();
