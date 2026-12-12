package app.offa77.extension;

/**
 * Extension entry points for the Cloudflare 1.1.1.1 patches.
 *
 * The current patches (SkipDisableDurationPatch / HideWarpPlusBannerPatch) only
 * rewrite the app's own bytecode and do not call into this class yet.
 * Add helpers here when a patch needs logic that is easier to write in Java
 * than in smali, and reference them with `extendWith("extensions/extension.mpe")`.
 */
@SuppressWarnings("unused")
public class CloudflarePatch {
}
