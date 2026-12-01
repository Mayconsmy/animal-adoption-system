(function () {
    const STORAGE_KEY = 'adocao-theme';
    let transitionTimer = null;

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
        if (tema === 'dark') {
            btn.innerHTML = '<span>☀️</span>';
            btn.classList.remove('btn-outline-light');
            btn.classList.add('btn-warning', 'text-dark');
        } else {
            btn.innerHTML = '<span>🌙</span>';
            btn.classList.remove('btn-warning', 'text-dark');
            btn.classList.add('btn-outline-light');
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
