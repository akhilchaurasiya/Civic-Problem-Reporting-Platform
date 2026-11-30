/* CivicReport Responsive Navigation */

(() => {

    function init() {

        document.querySelectorAll('.civic-app aside.left')
            .forEach((aside, i) => {

                const menu = aside.querySelector('.menu');

                if (!menu) return;

                if (!menu.id) {
                    menu.id = `civic-menu-${i}`;
                }

                const button = document.createElement('button');

                button.type = 'button';
                button.className = 'civic-menu-toggle';

                button.setAttribute('aria-controls', menu.id);

                button.innerHTML = `
                    <span>☰ &nbsp; Dashboard menu</span>
                    <span aria-hidden="true">+</span>
                `;

                const setOpen = open => {

                    aside.classList.toggle(
                        'civic-menu-open', open
                    );

                    button.setAttribute(
                        'aria-expanded', String(open)
                    );

                    button.lastElementChild.textContent =
                        open ? '−' : '+';
                };

                aside.prepend(button);

                aside.classList.add('civic-menu-ready');

                setOpen(false);

                button.addEventListener('click', () => {

                    setOpen(
                        !aside.classList.contains('civic-menu-open')
                    );
                });

                menu.addEventListener('click', e => {

                    if (
                        e.target.closest('button') &&
                        matchMedia('(max-width:900px)').matches
                    ) {
                        setOpen(false);
                        button.focus();
                    }
                });
            });

        /* Accessible table scrolling */

        document.querySelectorAll('.civic-table-scroll')
            .forEach(region => {

                const update = () => {

                    region.tabIndex =
                        region.scrollWidth > region.clientWidth
                            ? 0 : -1;
                };

                update();

                if ('ResizeObserver' in window) {
                    new ResizeObserver(update).observe(region);
                }
            });
    }

    if (document.readyState === 'loading') {

        document.addEventListener('DOMContentLoaded', init);

    } else {

        init();
    }

})();