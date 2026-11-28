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

    let retanguloMogi = null;

    let marcadorCampus = null;

    function limitesMogi() {
        const latMin = parseFloat(config.dataset.mogiLatMin, 10);
        const latMax = parseFloat(config.dataset.mogiLatMax, 10);
        const lngMin = parseFloat(config.dataset.mogiLngMin, 10);
        const lngMax = parseFloat(config.dataset.mogiLngMax, 10);
        if ([latMin, latMax, lngMin, lngMax].some(Number.isNaN)) {
            return null;
        }
        return [[latMin, lngMin], [latMax, lngMax]];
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
                : "Clique no mapa para marcar onde a carona começa em Mogi das Cruzes. O pin do campus é só referência do destino (não marque a partida no campus).";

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
            const box = limitesMogi();
            if (box) {
                if (retanguloMogi) {
                    mapa.removeLayer(retanguloMogi);
                }
                retanguloMogi = L.rectangle(box, {
                    color: "#1565c0",
                    weight: 1,
                    dashArray: "6 4",
                    fillColor: "#1565c0",
                    fillOpacity: 0.06
                }).addTo(mapa);
            }
        } else if (retanguloMogi) {
            mapa.removeLayer(retanguloMogi);
            retanguloMogi = null;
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


