(() => {
    const root = document.documentElement;

    // Apply saved preferences before the first paint. Storage can be disabled.
    function preference(key, values) {
        try {
            const saved = localStorage.getItem('board.' + key);
            if (values.includes(saved)) return saved;
        } catch { /* Use the default for this visit. */ }
        return values[0];
    }

    function save(key, value) {
        try {
            localStorage.setItem('board.' + key, value);
        } catch { /* Keep the preference for this page only. */ }
    }

    root.dataset.theme = preference('theme', ['light', 'dark']);
    root.dataset.view = preference('view', ['list', 'grid']);

    document.addEventListener('DOMContentLoaded', () => {
        const theme = document.querySelector('.theme-button');
        function showTheme() {
            const label = root.dataset.theme === 'dark' ? '라이트 모드' : '다크 모드';
            theme.title = label;
            theme.setAttribute('aria-label', label);
        }
        theme.addEventListener('click', () => {
            root.dataset.theme = root.dataset.theme === 'dark' ? 'light' : 'dark';
            save('theme', root.dataset.theme);
            showTheme();
        });
        showTheme();
        theme.hidden = false;

        const views = document.querySelector('.view-switch');
        if (views) {
            const buttons = views.querySelectorAll('button');
            function showView() {
                buttons.forEach(button => {
                    button.setAttribute('aria-pressed', button.dataset.view === root.dataset.view);
                });
            }
            buttons.forEach(button => button.addEventListener('click', () => {
                root.dataset.view = button.dataset.view;
                save('view', root.dataset.view);
                showView();
            }));
            showView();
            views.hidden = false;
        }

        document.querySelectorAll('.writer').forEach(writer => {
            const name = writer.querySelector('.name').textContent.trim();
            const avatar = writer.querySelector('.avatar');
            let color = 0;
            for (const letter of name) color = (color * 31 + letter.codePointAt(0)) % 6;
            avatar.dataset.color = color;
            avatar.textContent = Array.from(name)[0] || '?';
            avatar.hidden = false;
        });

        const title = document.querySelector('.counted input');
        if (title) {
            const count = document.querySelector('.count');
            const update = () => { count.textContent = title.value.length + ' / ' + title.maxLength; };
            title.addEventListener('input', update);
            update();
        }

        const dialog = document.querySelector('#delete-dialog');
        if (dialog) {
            const open = document.querySelector('#open-delete');
            open.addEventListener('click', () => dialog.showModal());
            document.querySelector('#cancel-delete').addEventListener('click', () => dialog.close());
            open.hidden = false;
        }
    });
})();
