(function () {

    const config = document.getElementById("mapa-config");

    const mapEl = document.getElementById("mapa-partida");

    if (!config || !mapEl) {

        return;

    }



    const campusLat = parseFloat(config.dataset.campusLat, 10);

    const campusLng = parseFloat(config.dataset.campusLng, 10);

    const campusRaio = parseFloat(config.dataset.campusRaio, 10);

    const somenteLeitura = config.dataset.somenteLeitura === "true";



    const latInput = document.getElementById("latitudePartida");

    const lngInput = document.getElementById("longitudePartida");

    const coordsStatus = document.getElementById("coords-status");

    const mapaDica = document.getElementById("mapa-dica");

    const sentidoSelect = document.getElementById("sentido");

    const campoDestino = document.getElementById("campo-destino");



    const mapa = L.map(mapEl, { scrollWheelZoom: !somenteLeitura }).setView([campusLat, campusLng], 14);



    L.tileLayer("https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png", {

        maxZoom: 19,

        attribution: "&copy; OpenStreetMap"

    }).addTo(mapa);



    let circuloCampus = null;
    let contornoMogi = null;
    let anelMogi = null;
    let marcadorCampus = null;

    function dentroDoAnel(lat, lng, anel) {
        let dentro = false;
        for (let i = 0, j = anel.length - 1; i < anel.length; j = i++) {
            const latI = anel[i][0];
            const lngI = anel[i][1];
            const latJ = anel[j][0];
            const lngJ = anel[j][1];
            const cruza = (lngI > lng) !== (lngJ > lng)
                && lat < (latJ - latI) * (lng - lngI) / (lngJ - lngI) + latI;
            if (cruza) {
                dentro = !dentro;
            }
        }
        return dentro;
    }

    let contornoPedido = false;

    function carregarContorno() {
        const url = config.dataset.contornoMogi;
        if (!url || contornoPedido) {
            return;
        }
        contornoPedido = true;
        fetch(url)
            .then(function (resposta) { return resposta.json(); })
            .then(function (geo) {
                const coords = geo.features[0].geometry.coordinates[0];
                anelMogi = coords.map(function (p) { return [p[1], p[0]]; });
                contornoMogi = L.geoJSON(geo, {
                    style: {
                        color: "#1565c0",
                        weight: 2,
                        dashArray: "6 4",
                        fillColor: "#1565c0",
                        fillOpacity: 0.08
                    }
                });
                if (!saindoDaUmc()) {
                    contornoMogi.addTo(mapa);
                }
            });
    }



    function sentidoAtual() {

        if (sentidoSelect && !somenteLeitura) {

            return sentidoSelect.value || config.dataset.sentido || "PARA_UMC";

        }

        return config.dataset.sentido || "PARA_UMC";

    }



    function saindoDaUmc() {

        return sentidoAtual() === "SAINDO_DA_UMC";

    }



    function atualizarDicaETela() {

        const saindo = saindoDaUmc();

        if (mapaDica) {

            const raio = Math.round(campusRaio);
            mapaDica.textContent = saindo
                ? "Clique no mapa para marcar a saída no campus. O círculo azul é a área do campus (" + raio + " m). Você pode arrastar o marcador."
                : "Clique dentro do contorno azul: ele é o limite de Mogi das Cruzes. Suzano fica de fora. O pin do campus é só o destino.";

        }

        if (campoDestino) {

            campoDestino.style.display = saindo ? "" : "none";

        }

    }



    function aplicarCamadasCampus() {

        if (saindoDaUmc()) {

            if (!circuloCampus) {

                circuloCampus = L.circle([campusLat, campusLng], {

                    radius: campusRaio,

                    color: "#1565c0",

                    fillColor: "#1565c0",

                    fillOpacity: 0.12,

                    weight: 2

                }).addTo(mapa);

            }

        } else if (circuloCampus) {

            mapa.removeLayer(circuloCampus);

            circuloCampus = null;

        }

        if (!saindoDaUmc()) {
            carregarContorno();
            if (contornoMogi && !mapa.hasLayer(contornoMogi)) {
                contornoMogi.addTo(mapa);
            }
        } else if (contornoMogi) {
            mapa.removeLayer(contornoMogi);
        }

        if (!marcadorCampus) {

            marcadorCampus = L.marker([campusLat, campusLng])

                .addTo(mapa)

                .bindPopup(config.dataset.campusNome || "Campus UMC");

        }

    }



    let marcadorPartida = null;



    function atualizarStatus(lat, lng) {

        if (!coordsStatus) {

            return;

        }

        if (!saindoDaUmc() && anelMogi && !dentroDoAnel(lat, lng, anelMogi)) {
            coordsStatus.textContent = "Esse ponto está fora de Mogi das Cruzes.";
            return;
        }
        coordsStatus.textContent = "Partida: " + lat.toFixed(5) + ", " + lng.toFixed(5);

    }



    function sincronizarInputs(lat, lng) {

        if (latInput && !somenteLeitura) {

            latInput.value = lat.toFixed(6);

        }

        if (lngInput && !somenteLeitura) {

            lngInput.value = lng.toFixed(6);

        }

        atualizarStatus(lat, lng);

    }



    function mostrarPartida(lat, lng) {

        if (marcadorPartida) {

            marcadorPartida.setLatLng([lat, lng]);

        } else {

            marcadorPartida = L.marker([lat, lng], { draggable: !somenteLeitura }).addTo(mapa);

            if (!somenteLeitura) {

                marcadorPartida.on("dragend", function () {

                    const pos = marcadorPartida.getLatLng();

                    sincronizarInputs(pos.lat, pos.lng);

                });

            }

        }

        sincronizarInputs(lat, lng);

    }



  if (!somenteLeitura) {

        mapa.on("click", function (e) {

            mostrarPartida(e.latlng.lat, e.latlng.lng);

        });

    }



    aplicarCamadasCampus();

    atualizarDicaETela();



    if (sentidoSelect && !somenteLeitura) {

        sentidoSelect.addEventListener("change", function () {

            aplicarCamadasCampus();

            atualizarDicaETela();

        });

    }



    const latInicial = latInput && latInput.value ? parseFloat(latInput.value, 10) : NaN;

    const lngInicial = lngInput && lngInput.value ? parseFloat(lngInput.value, 10) : NaN;

    if (!Number.isNaN(latInicial) && !Number.isNaN(lngInicial)) {

        mostrarPartida(latInicial, lngInicial);

        mapa.setView([latInicial, lngInicial], 15);

    }



    setTimeout(function () {

        mapa.invalidateSize();

    }, 200);

})();


