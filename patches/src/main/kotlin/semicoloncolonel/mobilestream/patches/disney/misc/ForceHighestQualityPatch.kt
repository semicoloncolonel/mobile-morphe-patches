package semicoloncolonel.mobilestream.patches.disney.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import semicoloncolonel.mobilestream.patches.disney.shared.Constants

private const val MEDIA_PREFERENCES = "Lcom/dss/sdk/media/MediaPreferences;"
private const val VIDEO_RESOLUTION = "Lcom/dss/sdk/media/VideoResolution;"
private const val PIXEL_DIMENSIONS = "Lcom/dss/sdk/media/PixelDimensions;"
private const val MEDIA_QUALITY = "Lcom/dss/sdk/media/MediaQuality;"
private const val DEVICE_TYPE = "Lcom/dss/sdk/configuration/DeviceType;"
private const val GLOBAL_NAV = "Lcom/bamtechmedia/dominguez/globalnav/data/GlobalNav;"
private const val PHONE_NAV = "Lsemicoloncolonel/mobilestream/extension/disney/misc/DisneyPhoneNav;"
private const val HIGHEST = "mspHighestResolution"
private const val ALL_CODECS = "mspAllCodecs"

// Disney+ 26.22.0 on a Galaxy S25 Ultra with the Premium plan played at 720p.
// Every playback response was signed r=720 in its manifest URL, and the
// rendition list stopped at 1280x720, even though the Widevine capability check
// came back from the server as "capability-uhd".
//
// The cap is the device class. The app registers and signs in as an Android
// handset, and the server limits handsets to 720p whatever the request asks
// for. Rewriting the request (resolution, codecs, scenario) or only the
// x-bamsdk-platform header and user agent did not change it. Registering as an
// Android TV did: the same phone and the same account got r=1080 and r=2160,
// and the phone decoded 1920x1080 (the title's top rendition).
//
// The SDK reads the remote config value sdk.sdkDeviceTypeOverride before it
// detects the device type, so the patch answers TV there. The SDK then
// registers, signs in, and plays as Android TV (config google/tv, platform
// android/google/tv). The interface is still the phone build. A sign-in made
// before the patch keeps its handset class, so the user signs in again.
//
// The TV sign-in also gets the TV navigation bar from the explore API, which
// picks it from the device class and ignores the platform header. The bar is
// rebuilt into the phone layout in the GlobalNav constructor (DisneyPhoneNav).
// Disney sends no Verts item to a TV, so that tab is missing.
//
// The request is also raised to the top of what the app can ask for:
// - MediaPreferences.preferredResolution reports 3840x2160 instead of the
//   app's match of the screen against fixed tiers. R8 left the getter one
//   register, so a static helper builds the value.
// - The remote config list playbackCapabilities.supportedCodecs (H.264 and VP9
//   for this phone) is replaced with H.265, H.264, and VP9. The device check
//   before it still drops any codec the phone cannot decode securely.
// - MediaPreferences.preferredMediaQuality returns high, the ctr-high scenario
//   the app uses on TVs.
// The plan, the Widevine level, and the server's rendition list still decide
// the real ceiling.
internal object PreferredResolutionFingerprint : Fingerprint(
    definingClass = MEDIA_PREFERENCES,
    name = "getPreferredResolution",
    returnType = VIDEO_RESOLUTION,
    parameters = listOf(),
)

internal object SupportedCodecsFilterFingerprint : Fingerprint(
    name = "getSupportedCodecs",
    returnType = "Ljava/util/List;",
    parameters = listOf(),
    strings = listOf("playbackCapabilities", "supportedCodecs"),
)

internal object PreferredMediaQualityFingerprint : Fingerprint(
    definingClass = MEDIA_PREFERENCES,
    name = "getPreferredMediaQuality",
    returnType = MEDIA_QUALITY,
    parameters = listOf(),
)

internal object SdkDeviceTypeOverrideFingerprint : Fingerprint(
    strings = listOf("sdk", "sdkDeviceTypeOverride"),
)

// The SDK refuses offline (download) licenses when the device type is TV, with
// "Offline licenses are not supported on Android TV", which the app shows as
// error 83. The check is DefaultWidevineDrmProvider.isTv().
internal object WidevineIsTvFingerprint : Fingerprint(
    definingClass = "Lcom/dss/sdk/internal/media/drm/DefaultWidevineDrmProvider;",
    name = "isTv",
    returnType = "Z",
    parameters = listOf(),
)

@Suppress("unused")
val forceHighestQualityPatch = bytecodePatch(
    name = "Force highest quality",
    description = "Plays up to the highest quality your plan allows. Disney+ limits phones to 720p, so the app " +
        "signs in to Disney+ as an Android TV while keeping the phone layout. Sign in again after patching. " +
        "Your account lists this phone as a TV, and the Verts tab is not shown.",
    default = false,
) {
    category("Playback")
    compatibleWith(Constants.COMPATIBILITY)

    extendWith("extensions/extension.mpe")

    execute {
        val getter = PreferredResolutionFingerprint.method
        val helper = ImmutableMethod(
            MEDIA_PREFERENCES,
            HIGHEST,
            listOf(),
            VIDEO_RESOLUTION,
            AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
            null,
            null,
            MutableMethodImplementation(2),
        ).toMutable()
        helper.addInstructions(
            0,
            """
                sget-object v0, $PIXEL_DIMENSIONS->res3840x2160:$PIXEL_DIMENSIONS
                invoke-static {v0}, Ljava/util/Collections;->singletonList(Ljava/lang/Object;)Ljava/util/List;
                move-result-object v0
                new-instance v1, $VIDEO_RESOLUTION
                invoke-direct {v1, v0}, $VIDEO_RESOLUTION-><init>(Ljava/util/List;)V
                return-object v1
            """,
        )
        mutableClassDefBy(MEDIA_PREFERENCES).methods.add(helper)

        getter.addInstructions(
            0,
            """
                invoke-static {}, $MEDIA_PREFERENCES->$HIGHEST()$VIDEO_RESOLUTION
                move-result-object v0
                return-object v0
            """,
        )

        PreferredMediaQualityFingerprint.method.addInstructions(
            0,
            """
                sget-object v0, $MEDIA_QUALITY->high:$MEDIA_QUALITY
                return-object v0
            """,
        )

        SdkDeviceTypeOverrideFingerprint.method.addInstructions(
            0,
            """
                sget-object v0, $DEVICE_TYPE->TV:$DEVICE_TYPE
                return-object v0
            """,
        )

        // Downloads: the phone still downloads, so answer "not a TV" here.
        WidevineIsTvFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """,
        )

        // A TV sign-in gets the TV navigation bar. Rebuild the phone layout
        // from it before GlobalNav stores its children (constructor p2).
        val globalNavInit = mutableClassDefBy(GLOBAL_NAV).methods.firstOrNull {
            it.name == "<init>" && it.parameterTypes.size == 5 &&
                it.parameterTypes[1].toString() == "Ljava/util/List;"
        } ?: throw PatchException("GlobalNav constructor not found")
        globalNavInit.addInstructions(
            0,
            """
                invoke-static { p2 }, $PHONE_NAV->reshape(Ljava/util/List;)Ljava/util/List;
                move-result-object p2
            """,
        )

        val filter = SupportedCodecsFilterFingerprint.method
        val provider = SupportedCodecsFilterFingerprint.classDef.type
        val codecs = ImmutableMethod(
            provider,
            ALL_CODECS,
            listOf(),
            "Ljava/util/List;",
            AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
            null,
            null,
            MutableMethodImplementation(3),
        ).toMutable()
        codecs.addInstructions(
            0,
            """
                const-string v0, "h265"
                const-string v1, "h264"
                const-string v2, "vp9"
                filled-new-array {v0, v1, v2}, [Ljava/lang/String;
                move-result-object v0
                invoke-static {v0}, Ljava/util/Arrays;->asList([Ljava/lang/Object;)Ljava/util/List;
                move-result-object v0
                return-object v0
            """,
        )
        mutableClassDefBy(provider).methods.add(codecs)

        // The config read is the first call after the "playbackCapabilities" string.
        val instructions = filter.instructions.toList()
        val key = instructions.indexOfFirst {
            ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "playbackCapabilities"
        }
        val result = (key until instructions.size).firstOrNull {
            instructions[it].opcode == Opcode.MOVE_RESULT_OBJECT
        } ?: throw PatchException("supportedCodecs config read not found")
        val register = (instructions[result] as OneRegisterInstruction).registerA
        filter.addInstructions(
            result + 1,
            """
                invoke-static {}, $provider->$ALL_CODECS()Ljava/util/List;
                move-result-object v$register
            """,
        )
    }
}
