# Disable app link verify

Disable app link verification on Android 13 and above and restore the legacy behavior when
opening links.

## What was fixed

The original module hooked `DomainVerificationUtils.isDomainVerificationIntent(Intent, int)`.
On Android 13 and above the second parameter is `long` (`@ResolveInfoFlagsBits`), so the hook
never installed. The module now targets `Intent, long` directly
