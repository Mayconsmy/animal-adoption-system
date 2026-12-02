(function () {
    const STORAGE_KEY = 'adocao-theme';
    let transitionTimer = null;

    const SUN_ICON =
        '<svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">' +
        '<circle cx="12" cy="12" r="4"></circle>' +
        '<path d="M12 2v2"></path><path d="M12 20v2"></path>' +
        '<path d="m4.93 4.93 1.41 1.41"></path><path d="m17.66 17.66 1.41 1.41"></path>' +
        '<path d="M2 12h2"></path><path d="M20 12h2"></path>' +
        '<path d="m6.34 17.66-1.41 1.41"></path><path d="m19.07 4.93-1.41 1.41"></path>' +
        '</svg>';

    const MOON_ICON =
        '<svg xmlns="http://www.w3.org/2000/svg" width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">' +
        '<path d="M12 3a6 6 0 0 0 9 9 9 9 0 1 1-9-9Z"></path>' +
        '</svg>';

    function getTemaAtual() {
        const salvo = localStorage.getItem(STORAGE_KEY);
        if (salvo === 'dark' || salvo === 'light') {
            return salvo;
        }
        return 'light';
    }

    function aplicarTema(tema, animado) {
        const root = document.documentElement;
        if (animado) {
            if (transitionTimer) {
                clearTimeout(transitionTimer);
            }
            root.classList.add('theme-transitioning');
            // Força o navegador a reconhecer o estado inicial antes de trocar o tema
            void root.offsetWidth;
            root.setAttribute('data-bs-theme', tema);
            transitionTimer = setTimeout(function () {
                root.classList.remove('theme-transitioning');
            }, 850);
        } else {
            root.setAttribute('data-bs-theme', tema);
        }
        localStorage.setItem(STORAGE_KEY, tema);
        atualizarBotao(tema);
    }

    function atualizarBotao(tema) {
        const btn = document.getElementById('themeToggleBtn');
        if (!btn) return;
        btn.classList.remove('btn-warning', 'text-dark');
        btn.classList.add('btn-outline-light');
        if (tema === 'dark') {
            btn.innerHTML = SUN_ICON + '<span>Modo Claro</span>';
            btn.title = 'Alternar para o modo claro (White)';
        } else {
            btn.innerHTML = MOON_ICON + '<span>Modo Escuro</span>';
            btn.title = 'Alternar para o modo escuro (Dark)';
        }
    }

    window.alternarTema = function () {
        const atual = document.documentElement.getAttribute('data-bs-theme') || 'light';
        const proximo = atual === 'dark' ? 'light' : 'dark';
        aplicarTema(proximo, true);
    };

    // Aplica imediatamente ao carregar o script (sem animação inicial para evitar flash)
    const temaInicial = getTemaAtual();
    document.documentElement.setAttribute('data-bs-theme', temaInicial);

    document.addEventListener('DOMContentLoaded', function () {
        atualizarBotao(getTemaAtual());
    });
})();
