require linux-skov-common.inc

SRC_URI[sha256sum] = "9d7f704852de64d324b3583de3c639762895dfb4a00ef788a7109ac6591e340b"

require linux-skov-lts/patches/series.inc
# Patches not yet folded into the Pengutronix patch stack
require linux-skov-lts/patches-skov/series.inc
