SUMMARY = "OCPP server: EV chargers on D-Bus as com.victronenergy.evcharger"
# The repository has no license yet.
LICENSE = "CLOSED"

# Local clone for a local build; the repository is private.
SRC_URI = "git:///home/ptrenz/claude-sessions/ocpp-server-gui/dbus-ocpp-server;protocol=file;nobranch=1"
SRCREV = "e6f23ba6478732a00a699101a4667b400fa0999e"
PV = "0.1.0+git"

# The crates from git in Cargo.lock: cargo-update-recipe-crates lists only those of crates.io.
# Side by side, so that evcharger finds ../velib and ../s2-evse.
VENUS_RUST_LIBS = "git://github.com/victronenergy/venus-rust-libs.git;protocol=https;nobranch=1"
SRC_URI += " \
    ${VENUS_RUST_LIBS};name=evcharger;subpath=evcharger;destsuffix=venus-rust-libs/evcharger \
    ${VENUS_RUST_LIBS};name=s2-evse;subpath=s2-evse;destsuffix=venus-rust-libs/s2-evse \
    ${VENUS_RUST_LIBS};name=velib;subpath=velib;destsuffix=venus-rust-libs/velib \
"
SRCREV_evcharger = "fa6e882359c68a31c3d3400a3ad03f357d425813"
SRCREV_s2-evse = "${SRCREV_evcharger}"
SRCREV_velib = "${SRCREV_evcharger}"
SRCREV_FORMAT = "default"
S = "${WORKDIR}/git"

inherit cargo cargo-update-recipe-crates daemontools-template useradd ve_package

require ${BPN}-crates.inc

# Cargo.toml strips the release build; leave that to the build, which keeps the symbols in -dbg.
export CARGO_PROFILE_RELEASE_STRIP = "false"

USERADD_PACKAGES = "${PN}"
GROUPADD_PARAM:${PN} = "ocpp"
USERADD_PARAM:${PN} = "--no-create-home --shell /bin/false -g ocpp ocpp"

do_install:append() {
    install -d ${D}${sysconfdir}/nginx/locations-no-auth.d
    install -m 644 ${S}/nginx/ocpp.conf ${D}${sysconfdir}/nginx/locations-no-auth.d
}

RDEPENDS:${PN} += "nginx"

DAEMONTOOLS_RUN = "setuidgid ocpp ${bindir}/dbus-ocpp-server"
