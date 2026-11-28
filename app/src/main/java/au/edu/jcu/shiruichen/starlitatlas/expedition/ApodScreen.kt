package au.edu.jcu.shiruichen.starlitatlas.expedition

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.text.HtmlCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import au.edu.jcu.shiruichen.starlitatlas.BuildConfig
import au.edu.jcu.shiruichen.starlitatlas.ui.components.*
import au.edu.jcu.shiruichen.starlitatlas.ui.theme.*

@Composable
fun ApodScreen(onBack: () -> Unit, vm: ExpeditionViewModel = hiltViewModel()) {
    val item by vm.apod.collectAsStateWithLifecycle()
    val bitmap by vm.bitmap.collectAsStateWithLifecycle()
    val favorites by vm.favorites.collectAsStateWithLifecycle()
    val busy by vm.busy.collectAsStateWithLifecycle()
    val error by vm.error.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var linkError by remember { mutableStateOf(false) }
    StudyPage {
        TextButton(onClick = onBack) { Text("Back") }
        AtlasHeader(
            "A daily window into space",
            "I-C",
            "NASA Astronomy Picture of the Day and your local collection.",
            "moon",
        )
        Text(
            "Load connects to NASA and sends the configured API key plus normal IP/request metadata. Your learning records and favourites are not uploaded."
        )
        if (BuildConfig.NASA_API_KEY == "DEMO_KEY")
            Text(
                "Using NASA's public demonstration key. Shared limits may prevent loading; a personal key can be configured in local.properties as nasa.api.key. Never put a personal key in GitHub.",
                style = MaterialTheme.typography.bodySmall,
            )
        AtlasButton(vm::nasa, enabled = !busy) {
            Text(if (busy) "Loading…" else "Load latest APOD")
        }
        error?.let {
            Text(it, color = MaterialTheme.colorScheme.error)
            Text(
                "NASA may be temporarily unavailable or rate-limited. Saved favourites remain available below."
            )
        }
        item?.let { picture ->
            AtlasPanel {
                Text(
                    apodPlain(picture.title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = AtlasGold,
                )
                Text("NASA APOD · ${picture.date}")
                if (picture.mediaType == "image") {
                    if (bitmap != null)
                        Image(
                            bitmap!!.asImageBitmap(),
                            contentDescription =
                                picture.alt?.let(::apodPlain) ?: apodPlain(picture.title),
                            modifier = Modifier.fillMaxWidth().heightIn(max = 340.dp),
                        )
                    else if (picture.imageUrl != null)
                        OutlinedButton(onClick = vm::image, enabled = !busy) {
                            Text("Load image from its source")
                        }
                    else Text("NASA has not supplied a supported image URL for this entry.")
                    Text(
                        "Image loading contacts ${runCatching{Uri.parse(picture.imageUrl?:picture.url).host}.getOrNull()?:"the image host"}; it sees your IP. Large images are rejected to protect device memory.",
                        style = MaterialTheme.typography.bodySmall,
                    )
                } else {
                    Text(
                        "This entry contains video or embedded media. It is not embedded or autoplayed here."
                    )
                    OutlinedButton(
                        onClick = {
                            linkError =
                                runCatching {
                                        require(picture.url.startsWith("https://"))
                                        context.startActivity(
                                            Intent(Intent.ACTION_VIEW, Uri.parse(picture.url))
                                        )
                                    }
                                    .isFailure
                        }
                    ) {
                        Text("Open NASA media page in browser")
                    }
                }
                if (linkError) Text("This link could not be opened on this device.")
                Text(apodPlain(picture.explanation))
                Text(
                    "Credit: ${apodPlain(picture.copyright?:picture.credit?:"NASA APOD; see original entry for creator credits")}",
                    style = MaterialTheme.typography.bodySmall,
                )
                val isSaved = favorites.any { it.date == picture.date }
                AtlasButton({ vm.favorite(picture, !isSaved) }, enabled = !busy) {
                    Text(if (isSaved) "Remove from favourites" else "Save to favourites")
                }
                Text(
                    "Saves the title, date, explanation, source URL and credit locally. Images are not stored for offline viewing.",
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
        AtlasPanel {
            Text(
                "Your favourites · ${favorites.size}",
                style = MaterialTheme.typography.titleLarge,
                color = AtlasGold,
            )
            if (favorites.isEmpty()) Text("Save an APOD to begin your collection.")
            favorites.forEach { saved ->
                OutlinedButton(
                    onClick = { vm.showFavorite(saved) },
                    enabled = !busy,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("${saved.date} · ${apodPlain(saved.title)}")
                }
            }
        }
        Text(
            "Source: api.nasa.gov / NASA APOD. A saved date may differ from today's date; it is always shown explicitly. Image copyright can belong to individual creators.",
            style = MaterialTheme.typography.bodySmall,
        )
    }
}

internal fun apodPlain(value: String): String =
    HtmlCompat.fromHtml(value, HtmlCompat.FROM_HTML_MODE_LEGACY).toString().trim()
