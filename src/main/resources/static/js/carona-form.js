(function () {
    const form = document.getElementById("form-carona");
    const diaSaida = document.getElementById("diaSaida");
    const mesSaida = document.getElementById("mesSaida");
    const anoSaida = document.getElementById("anoSaida");
    const horaSaida = document.getElementById("horaSaida");
    const dataHoraHidden = document.getElementById("dataHoraSaida");
    if (!form || !diaSaida || !mesSaida || !anoSaida || !horaSaida || !dataHoraHidden) {
        return;
    }

    const diasMax = parseInt(form.dataset.diasMax || "15", 10);
    const anoMin = parseInt(form.dataset.anoMin || String(new Date().getFullYear()), 10);
    const anoMax = parseInt(form.dataset.anoMax || String(anoMin), 10);

    function doisDigitos(n) {
        return String(n).padStart(2, "0");
    }

    function montarIsoData() {
        const ano = parseInt(anoSaida.value, 10);
        const mes = parseInt(mesSaida.value, 10);
        const dia = parseInt(diaSaida.value, 10);
        if (!ano || !mes || !dia) {
            return "";
        }
        return ano + "-" + doisDigitos(mes) + "-" + doisDigitos(dia);
    }

    function dataValida(isoData) {
        const partes = isoData.split("-").map(Number);
        if (partes.length !== 3) {
            return false;
        }
        const dt = new Date(partes[0], partes[1] - 1, partes[2]);
        return dt.getFullYear() === partes[0]
                && dt.getMonth() === partes[1] - 1
                && dt.getDate() === partes[2];
    }

    function partirValorOculto() {
        const valor = dataHoraHidden.value;
        if (!valor) {
            return;
        }
        const partes = valor.match(/^(\d{4})-(\d{2})-(\d{2})[T\s](\d{2}:\d{2})/);
        if (partes) {
            anoSaida.value = partes[1];
            mesSaida.value = String(parseInt(partes[2], 10));
            diaSaida.value = String(parseInt(partes[3], 10));
            horaSaida.value = partes[4];
        }
    }

    function limiteAgendamento() {
        const limite = new Date();
        limite.setDate(limite.getDate() + diasMax);
        limite.setHours(23, 59, 59, 999);
        return limite;
    }

    function validarDataHora() {
        const isoData = montarIsoData();
        const hora = horaSaida.value;
        if (!isoData || !hora) {
            form.reportValidity();
            return false;
        }
        if (!dataValida(isoData)) {
            alert("Data inválida. Confira dia, mês e ano.");
            return false;
        }
        const ano = parseInt(anoSaida.value, 10);
        if (ano < anoMin || ano > anoMax) {
            alert("Ano fora do período permitido para agendar a carona.");
            return false;
        }
        const saida = new Date(isoData + "T" + hora + ":00");
        const agora = new Date();
        const limite = limiteAgendamento();
        if (saida <= agora) {
            alert("A saída precisa ser no futuro.");
            return false;
        }
        if (saida > limite) {
            alert("A saída não pode ser mais de " + diasMax + " dias no futuro.");
            return false;
        }
        dataHoraHidden.value = isoData + "T" + hora;
        return true;
    }

    partirValorOculto();

    form.addEventListener("submit", function (event) {
        if (!validarDataHora()) {
            event.preventDefault();
        }
    });
})();