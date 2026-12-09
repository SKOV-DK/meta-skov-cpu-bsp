# Skov kernel patch series: port from 6.18 to 7.3.8

## Objective

Make the UMPF patch series in this directory apply cleanly on the local
Linux 7.3.8 tree (`/home/san/linux-7.3`, branch `linux-7.3.y`, commit
`5c9866169944`), while keeping the patch files in the project's existing
style (no mbox `From <sha>` line, `Upstream-Status:`, `Signed-off-by:`,
`---`, diffstat, hunks, no trailing signature).

## Method

- Validation was done in a throw-away git worktree:
  `git worktree add --detach /tmp/opencode/k73-test 5c9866169944`.
- Patches were applied one by one with `git am`. Patches that did not apply
  were resolved in the worktree with `patch -p1 --forward --fuzz=3`, then
  rebuilt as a new patch and committed with `git am` so author, date and
  message were preserved.
- The final patch files were regenerated from the resulting commits.
  Because several patches carry metadata after the first `---` separator
  (`Changes in vN`, `(cherry picked from ...)`, `[port: ...]`), the original
  header (with updated port notes) was kept and only the diffstat/diff was
  replaced with the regenerated one.

## Series changes

- Removed `1113-arm64-dts-imx8mp-skov-add-Rev.C-HDMI-support.patch` from
  `series.inc` and deleted the file. It is already upstream in 7.3:
  `arch/arm64/boot/dts/freescale/imx8mp-skov-revc-hdmi.dts` exists identically
  and the `Makefile` entry is present.
- Updated `series.inc` to the new base:
  - `# umpf-base: v7.3.8`
  - `UMPF_BASE = "7.3.8"`
  - `UMPF_VERSION` and the `umpf-release` label were left unchanged.
- Removed patch files that are not part of the current series (cleanup of
  the older superset): `0401`, `0901`, `0902`, `1106`, `1107`, `1108`,
  `1109`, `1112`, `1301`, `1302`.
- `1501-Release-6.18-customers-skov-imx6-20261201-1.patch` already targets
  7.3.8 (`VERSION = 7`, `PATCHLEVEL = 3`, `SUBLEVEL = 8`) and sets
  `EXTRAVERSION =-20261201-1`; it applies unchanged.

## Patches that needed adaptation

| Patch | Commit in test tree | Change |
| --- | --- | --- |
| `0001-drm-sched-add-sysfs-stats-output.patch` | `64be2d356305` | Adapted to the 7.3 GPU scheduler sources (`sched_rq.o`, moved `drm_sched_init()`, `linux/average.h`). |
| `0002-drm-sched-track-execution-time-per-scheduler.patch` | `5f1f42f42fc2` | Dropped the obsolete `, bool *have_more` parameter from the function context. |
| `0601-drm-bridge-fsl-ldb-Fix-EPROBE_DEFER-error-on-bridge-.patch` | `841de4de52eb` | Reworked `fsl_ldb_probe()`: no `panel_node`/`panel`, kept the `nxp,enable-termination-resistor` block, use `devm_drm_of_get_bridge(dev, dev->of_node, remote1 ? 1 : 2, 0)`. |
| `0704-power-reset-Introduce-PSCR-Recording-Framework-for-N.patch` | `a46e89ac9162` | Kconfig block appended after the final `endif` at EOF (a QEMU config now follows). |
| `1110-arm64-dts-imx8mp-skov-support-new-7inch-panel-board.patch` | `c7250902f27d` | Makefile DTB entry inserted after the new 7.3 entries. |
| `1303-net-dsa-microchip-ksz9477-apply-a-shorter-ageing-tim.patch` | `2ef2526560c1` | Reworked to the `dsa_switch_ops` form: `ksz9477_set_ageing_time(struct dsa_switch *ds, unsigned int msecs)`, `KSZ9477_FAST_AGE_PULSE_US`, read `old_period`, write `new_period`, Fast Aging pulse via `ksz_rmw8()` + `fsleep()`. |
| `1402-net-dsa-tag_ksz-do-not-mark-trapped-link-local-frame.patch` | `ab2a7039b7e6` | `kzalloc_obj()`, added `ksz8795_connect()` and `.connect`/`.disconnect`, tolerate a missing worker in `ksz_disconnect()`, use `dsa_link_local_offload_fwd_mark()` with the tagger bitmap. |
| `1404-net-dsa-microchip-ksz9477-do-not-learn-addresses-on-.patch` | `4a1a263bfff7` | Per-family setup split is present: in `ksz9477_setup()`/`lan937x_setup()` drop the unused `struct ksz_port *p;` and the old CPU-port learning block, leaving only `ds->assisted_learning_on_cpu_port = true`; KSZ8 keeps learning on the CPU port as upstream. HSR callbacks live in `ksz9477.c` and return `int`; added static `ksz9477_hsr_cpu_learning()`, bridge-time HSR refusal in `ksz9477_hsr_join()`, flush on leave, and bridge/HSR refusal in `ksz_port_bridge_join()`. |
| `1405-net-dsa-microchip-ksz9477-refuse-FDB-MDB-entries-for.patch` | `69422811b7e4` | FDB/MDB ops already take `struct dsa_switch` (dev_ops bypass is present), so the checks pass `ds` to `ksz9477_link_local_entry_ret()`. |
| `1406-net-dsa-microchip-ksz9477-report-the-trapped-link-lo.patch` | `b404097ed616` | Per-family `connect_tag_protocol()` callbacks are present: added `ksz_tagger_set_link_local_to_cpu()` and call it from the KSZ9477 and LAN937x callbacks; included `<linux/dsa/ksz_common.h>` in `ksz_common.h`. |

## Patches applied unchanged

`0101`, `0102`, `0201`-`0205`, `0301`, `0302`, `0501`, `0502`, `0701`-`0703`,
`0705`-`0709`, `0801`, `1001`, `1101`-`1105`, `1111`, `1114`, `1201`,
`1304`, `1305`, `1401`, `1403`.

## Validation

A fresh worktree at `5c9866169944` was used to apply the complete series in
`series.inc` order (44 patches, including `1501` via `patch -p1`). All
patches applied without rejects or fuzz. The resulting tree matched the
test worktree (`/tmp/opencode/k73-test` HEAD `b404097ed616`) exactly, with
the only difference being the intended `1501` change:

```text
 Makefile | 2 +-
-EXTRAVERSION =
+EXTRAVERSION =-20261201-1
```

The test worktree contains 43 commits on top of `5c9866169944` and has a
clean working tree.

## Known limitations

- A kernel compile was not run because `flex`/`bison` are not installed in
  this environment (`make olddefconfig` fails at the Kconfig lexer). Patch
  application and tree equality were verified instead.
- `1501` is a non-mbox patch (it starts with a blank line and
  `Upstream-Status:`, no `From:`/`Subject:`), so it is applied with
  `patch`/quilt rather than `git am`.

## Reproduce

```sh
git -C /home/san/linux-7.3 worktree add --detach /tmp/opencode/k73-verify 5c9866169944
cd /tmp/opencode/k73-verify
P=/home/san/skov-sdk/meta-skov-cpu-bsp/recipes-kernel/linux/linux-skov-stable/patches
grep -oE 'file://patches/[^ ]+\.patch' "$P/series.inc" | sed 's#file://patches/##' |
while read -r f; do
  case "$f" in
    1501-*) patch -p1 --forward --no-backup-if-mismatch < "$P/$f" ;;
    *)      git am "$P/$f" ;;
  esac
done
```
