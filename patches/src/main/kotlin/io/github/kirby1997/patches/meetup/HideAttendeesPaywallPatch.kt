package io.github.kirby1997.patches.meetup

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import io.github.kirby1997.patches.shared.Constants

// Two attendee-adjacent upsell panels non-subscribers see:
//   1. EventInsightsComponent — "Learn more about attendees / Unlock full details"
//      teaser on the event page.
//   2. AttendeeListMemberPlusUpsell — "Learn more about who will be there. Try for
//      free." banner on the Attendees list.
// Returning at offset 0 skips startRestartGroup — Compose renders nothing.

object EventInsightsComponentFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf(
        "Ljava/lang/String;",
        "I",
        "L", // obfuscated, renamed every release
        "L",
        "L",
        "L",
        "Landroidx/compose/runtime/Composer;",
        "I",
    ),
    // Compose keeps this trace name through obfuscation; the line number after it drifts.
    filters = listOf(string("com.meetup.shared.insights.EventInsightsComponent (", StringComparisonType.STARTS_WITH)),
)

object AttendeeListUpsellFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf(
        "Z",
        "L",
        "Landroidx/compose/runtime/Composer;",
        "I",
    ),
    // Compose keeps this trace name through obfuscation; the line number after it drifts.
    filters = listOf(string("com.meetup.shared.attendees.AttendeeListMemberPlusUpsell (", StringComparisonType.STARTS_WITH)),
)

@Suppress("unused")
val hideAttendeesPaywallPatch = bytecodePatch(
    name = "Hide attendees paywall panels",
    description = "Hides the 'Learn more about attendees / Unlock full details' teaser on event pages and the 'Learn more about who will be there. Try for free.' banner on the Attendees list.",
) {
    compatibleWith(Constants.MEETUP)

    execute {
        val returnVoid = """
            return-void
        """

        EventInsightsComponentFingerprint.method.addInstructions(0, returnVoid)
        AttendeeListUpsellFingerprint.method.addInstructions(0, returnVoid)
    }
}
