(function () {
    function apenasDigitos(valor) {
        return (valor || "").replace(/\D/g, "");
    }

    function mascaraCpf(valor) {
        const d = apenasDigitos(valor).slice(0, 11);
        let out = "";
        for (let i = 0; i < d.length; i++) {
            if (i === 3 || i === 6) {
                out += ".";
            }
            if (i === 9) {
                out += "-";
            }
            out += d[i];
        }
        return out;
    }

    function mascaraPlaca(valor) {
        const limpo = (valor || "").toUpperCase().replace(/[^A-Z0-9]/g, "");
        let bruto = "";
        for (let i = 0; i < limpo.length && bruto.length < 7; i++) {
            const ch = limpo[i];
            const n = bruto.length;
            if (n < 3 && /[A-Z]/.test(ch)) {
                bruto += ch;
            } else if (n === 3 && /[0-9]/.test(ch)) {
                bruto += ch;
            } else if (n === 4 && /[A-Z0-9]/.test(ch)) {
                bruto += ch;
            } else if (n > 4 && /[0-9]/.test(ch)) {
                bruto += ch;
            }
        }
        if (bruto.length >= 5 && /[0-9]/.test(bruto[4])) {
            return bruto.slice(0, 3) + "-" + bruto.slice(3, 7);
        }
        return bruto;
    }

    function ligar(input, formatar) {
        if (!input) {
            return;
        }
        function aplicar() {
            const pos = input.selectionStart;
            const antes = input.value;
            input.value = formatar(antes);
            if (document.activeElement === input && pos != null) {
                const delta = input.value.length - antes.length;
                const novo = Math.max(0, pos + delta);
                input.setSelectionRange(novo, novo);
            }
        }
        input.addEventListener("input", aplicar);
        aplicar();
    }

    ligar(document.getElementById("cpf"), mascaraCpf);
    ligar(document.getElementById("placa"), mascaraPlaca);
})();
