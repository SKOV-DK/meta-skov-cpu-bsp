require linux-skov-common.inc

SRC_URI[sha256sum] = "92e118f37ec9971bb20f91144cc5907fac4af7899f60109681ce2462e0e22eec"

require linux-skov-stable/patches/series.inc
# Patches not yet folded into the Pengutronix patch stack
require linux-skov-stable/patches-skov/series.inc

# CVE exclusions
include recipes-kernel/linux/cve-exclusion_7.3.inc
