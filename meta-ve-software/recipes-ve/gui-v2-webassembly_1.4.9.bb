include gui-v2.inc

SRC_URI = " \
	file:///home/ptrenz/claude-sessions/ocpp-server-gui/gui-v2-ocpp-ev-charger-discover-wasm.zip \
	file://calc-gui-v2-wasm-sha26.sh \
	file://localsettings \
"
S = "${UNPACKDIR}/wasm"

inherit localsettings www

do_install() {
    make DESTDIR="${D}" PREFIX="${WWW_ROOT}/gui-v2" install
    install -d ${D}${bindir}
    install -m 755 ${UNPACKDIR}/calc-gui-v2-wasm-sha26.sh ${D}${bindir}
}

RDEPENDS:${PN} += "bash"
