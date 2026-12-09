require linux-skov-common.inc

SRC_URI[sha256sum] = "5101aecb9198c8153f6915b5f5186333b8e5f01b7f19ae465f39c14dc3a0a54c"

require linux-skov-lts/patches/series.inc
# Patches not yet folded into the Pengutronix patch stack
require linux-skov-lts/patches-skov/series.inc
