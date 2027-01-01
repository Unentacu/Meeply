@file:OptIn(
    androidx.compose.material3.ExperimentalMaterial3Api::class,
    androidx.compose.animation.ExperimentalAnimationApi::class,
)

package com.aktid.meeply

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothClass
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothServerSocket
import android.bluetooth.BluetoothSocket
import android.content.ContentResolver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.util.Base64
import android.view.WindowManager
import android.webkit.WebView
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroid
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.forEachGesture
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import com.aktid.meeply.ui.theme.MyComposeApplicationTheme
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.File
import java.io.IOException
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.HttpURLConnection
import java.net.Inet4Address
import java.net.InetSocketAddress
import java.net.NetworkInterface
import java.net.SocketTimeoutException
import java.net.URL
import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import java.security.SecureRandom
import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.UUID
import java.util.concurrent.Callable
import java.util.concurrent.CountDownLatch
import java.util.concurrent.ExecutionException
import java.util.concurrent.Executors
import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import javax.crypto.Mac
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec
import kotlin.concurrent.thread
import kotlin.coroutines.cancellation.CancellationException
import kotlin.coroutines.resume
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import org.json.JSONArray
import org.json.JSONObject
import org.json.JSONTokener

private val ScreenBackground = Color(0xFF292B30)
private val PanelBackground = Color(0xFFF6F6F7)
private val DarkColor = Color(0xFF17191D)
private val MainTextColor = Color(0xFF17191D)
private val SecondaryTextColor = Color(0xFF555961)
private val BlueColor = Color(0xFF286FE8)
private val RedColor = Color(0xFFFF303F)
private val AvatarBackground = Color(0xFFD4D6DA)
private val SoftBlueColor = Color(0xFFE3ECFC)

private const val DEFAULT_SERVER_URL = "https://desktop-usombsc.tail2bc0a0.ts.net/"
private const val PREF_SERVER_URL = "server_url"

private const val PREF_USER = "logged_user"
private const val PREF_AVATAR = "logged_avatar"
private const val PREF_PROJECTS = "sandbox_projects"

private const val ACCOUNTS_BUCKET = "meeply-accounts"
private const val GAMES_BUCKET = "meeply-games"
private const val MULTIPLAYER_BUCKET = "maple-multiplayer"
private const val S3_REGION = "us-east-1"
private const val PBKDF2_ITERATIONS = 150000

private const val S3_ACCESS_KEY = "q96APiIv0vIYSwjmkxW9"
private const val S3_SECRET_KEY = "tarema36129hfnvkjALREADY378th"

private enum class ActivePanel {
    NONE,
    PROFILE,
    LOGIN,
    REGISTER,
    RECOVERY,
    SETTINGS,
    MESSAGE,
    FRIENDS,
}

private data class MeeplyUser(
    val id: String,
    val username: String,
    val avatarUrl: String? = null,
)

private data class S3Credentials(
    val accessKey: String,
    val secretKey: String,
)

private data class AuthResult(
    val user: MeeplyUser,
    val recoveryCode: String? = null,
)

// ---------- Sandbox: models ----------

private enum class AppScreen {
    HOME,
    GAMES,
    SANDBOX,
    EDITOR,
    PLAYER,
}

private data class GameObject(
    val id: String,
    val x: Float,
    val y: Float,
    val scaleX: Float = 1f,
    val scaleY: Float = 1f,
    val imagePath: String? = null,
    val draggable: Boolean = false,
    val snapToGrid: Boolean = true,
    val growOnPick: Boolean = false,
    val script: String = "",
    val name: String = "2D Object",
    val copyOf: String? = null,
    val width: Float = 1f,
    val height: Float = 1f,
    val layer: Int = 1,
    val rotation: Float = 0f,
    // Visual only: touches, snapping and position are taken from x and y
    val offsetX: Float = 0f,
    val offsetY: Float = 0f,
    val layerStep: Int = 0,
    // Destroy everything this object lands on, except the names in destroyExcept
    val destroyer: Boolean = false,
    val destroyExcept: String = "",
    val destroyed: Boolean = false,
    val p1Visible: Boolean = true,
    val p2Visible: Boolean = true,
    val rotatable: Boolean = true,
    // center, bottom, top, left, right
    val anchor: String = "center",
    // Drawable name from the project library; empty = imagePath
    val drawable: String = "",
)

private data class Drawable2D(val name: String, val path: String)

private const val MODE_REALTIME = "realtime"
private const val MODE_FAST = "fasttime"
private const val MODE_TBS = "tbs"
private const val TURN = "turn"

private fun modeTitle(mode: String) =
    when (mode) {
        MODE_FAST -> "FastTime"
        MODE_TBS -> "TBS (по очереди)"
        else -> "Realtime"
    }

private data class ServerGame(val id: String, val name: String, val owner: String)

private data class ProjectSettings(
    val background: Int = ScreenBackground.toArgb(),
    val maxRadius: Float? = null,
    val panEnabled: Boolean = true,
    val zoomEnabled: Boolean = true,
    val minZoom: Float = 0.5f,
    val maxZoom: Float = 3f,
    val gridWidth: Float = 1f,
    val gridHeight: Float = 1f,
    val is3d: Boolean = false,
    val multiplayer: Boolean = false,
    val mode: String = MODE_REALTIME,
    val rotationX: Float = 0f,
    val rotationY: Float = 0f,
    val rotationZ: Float = 0f,
    val turnRotate: Boolean = false,
    val turnAngle: Float = 180f,
)

private data class GameProject(
    val id: String,
    val name: String,
    val settings: ProjectSettings = ProjectSettings(),
    val objects: List<GameObject> = emptyList(),
    val owner: String? = null,
    val updatedAt: Long = 0L,
    val drawables: List<Drawable2D> = emptyList(),
)

private object ProjectStore {
    fun load(context: Context): List<GameProject> {
        val text =
            context
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getString(PREF_PROJECTS, null) ?: return emptyList()
        return try {
            val array = JSONArray(text)
            List(array.length()) { parseProject(array.getJSONObject(it)) }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun save(context: Context, projects: List<GameProject>) {
        val array = JSONArray()
        projects.forEach { array.put(toJson(it)) }
        context
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(PREF_PROJECTS, array.toString())
            .apply()
    }

    fun toJson(project: GameProject): JSONObject {
        val s = project.settings
        val settings =
            JSONObject()
                .put("background", s.background)
                .put("pan", s.panEnabled)
                .put("zoom", s.zoomEnabled)
                .put("min_zoom", s.minZoom.toDouble())
                .put("max_zoom", s.maxZoom.toDouble())
                .put("grid_w", s.gridWidth.toDouble())
                .put("grid_h", s.gridHeight.toDouble())
                .put("is_3d", s.is3d)
                .put("multiplayer", s.multiplayer)
                .put("mp_mode", s.mode)
                .put("rot_x", s.rotationX.toDouble())
                .put("rot_y", s.rotationY.toDouble())
                .put("rot_z", s.rotationZ.toDouble())
                .put("turn_rotate", s.turnRotate)
                .put("turn_angle", s.turnAngle.toDouble())
        s.maxRadius?.let { settings.put("radius", it.toDouble()) }

        val objects = JSONArray()
        project.objects.forEach { o ->
            val json =
                JSONObject()
                    .put("id", o.id)
                    .put("x", o.x.toDouble())
                    .put("y", o.y.toDouble())
                    .put("scale", o.scaleX.toDouble())
                    .put("scale_y", o.scaleY.toDouble())
                    .put("draggable", o.draggable)
                    .put("snap", o.snapToGrid)
                    .put("grow", o.growOnPick)
                    .put("script", o.script)
                    .put("name", o.name)
                    .put("w", o.width.toDouble())
                    .put("h", o.height.toDouble())
                    .put("layer", o.layer)
                    .put("rot", o.rotation.toDouble())
                    .put("off_x", o.offsetX.toDouble())
                    .put("off_y", o.offsetY.toDouble())
                    .put("layer_step", o.layerStep)
                    .put("destroyer", o.destroyer)
                    .put("destroy_except", o.destroyExcept)
                    .put("p1", o.p1Visible)
                    .put("p2", o.p2Visible)
                    .put("rotatable", o.rotatable)
                    .put("anchor", o.anchor)
                    .put("drawable", o.drawable)
            o.copyOf?.let { json.put("copy_of", it) }
            o.imagePath?.let { json.put("image", it) }
            objects.put(json)
        }
        val result = JSONObject()
        project.owner?.let { result.put("owner", it) }
        return result
            .put("updated", project.updatedAt)
            .put("id", project.id)
            .put("name", project.name)
            .put("settings", settings)
            .put("objects", objects)
            .put(
                "drawables",
                JSONArray().also { list ->
                    project.drawables.forEach {
                        list.put(JSONObject().put("name", it.name).put("image", it.path))
                    }
                },
            )
    }

    fun parseProject(json: JSONObject): GameProject {
        val s = json.getJSONObject("settings")
        val array = json.getJSONArray("objects")
        return GameProject(
            id = json.getString("id"),
            owner = if (json.has("owner")) json.getString("owner") else null,
            updatedAt = json.optLong("updated", 0L),
            name = json.getString("name"),
            settings =
                ProjectSettings(
                    background = s.getInt("background"),
                    maxRadius = if (s.has("radius")) s.getDouble("radius").toFloat() else null,
                    panEnabled = s.getBoolean("pan"),
                    zoomEnabled = s.getBoolean("zoom"),
                    minZoom = s.getDouble("min_zoom").toFloat(),
                    maxZoom = s.getDouble("max_zoom").toFloat(),
                    gridWidth = s.optDouble("grid_w", 1.0).toFloat(),
                    gridHeight = s.optDouble("grid_h", 1.0).toFloat(),
                    is3d = s.optBoolean("is_3d", false),
                    multiplayer = s.optBoolean("multiplayer", false),
                    mode = s.optString("mp_mode", MODE_REALTIME),
                    rotationX = s.optDouble("rot_x", 0.0).toFloat(),
                    rotationY = s.optDouble("rot_y", 0.0).toFloat(),
                    rotationZ = s.optDouble("rot_z", 0.0).toFloat(),
                    turnRotate = s.optBoolean("turn_rotate", false),
                    turnAngle = s.optDouble("turn_angle", 180.0).toFloat(),
                ),
            objects =
                List(array.length()) {
                    val o = array.getJSONObject(it)
                    GameObject(
                        id = o.getString("id"),
                        x = o.getDouble("x").toFloat(),
                        y = o.getDouble("y").toFloat(),
                        scaleX = o.getDouble("scale").toFloat(),
                        scaleY = o.optDouble("scale_y", o.getDouble("scale")).toFloat(),
                        imagePath = if (o.has("image")) o.getString("image") else null,
                        draggable = o.getBoolean("draggable"),
                        snapToGrid = o.getBoolean("snap"),
                        growOnPick = o.getBoolean("grow"),
                        script = o.optString("script"),
                        name = o.optString("name", "2D Object"),
                        copyOf = if (o.has("copy_of")) o.getString("copy_of") else null,
                        width = o.optDouble("w", 1.0).toFloat(),
                        height = o.optDouble("h", 1.0).toFloat(),
                        layer = o.optInt("layer", 1),
                        rotation = o.optDouble("rot", 0.0).toFloat(),
                        offsetX = o.optDouble("off_x", 0.0).toFloat(),
                        offsetY = o.optDouble("off_y", 0.0).toFloat(),
                        layerStep = o.optInt("layer_step", 0),
                        destroyer = o.optBoolean("destroyer", false),
                        destroyExcept = o.optString("destroy_except"),
                        p1Visible = o.optBoolean("p1", true),
                        p2Visible = o.optBoolean("p2", true),
                        rotatable = o.optBoolean("rotatable", false),
                        anchor = o.optString("anchor", "center"),
                        drawable = o.optString("drawable"),
                    )
                },
            drawables =
                json.optJSONArray("drawables")?.let { list ->
                    (0 until list.length()).mapNotNull {
                        val d = list.getJSONObject(it)
                        val path = d.optString("image")
                        if (path.isEmpty()) null else Drawable2D(d.getString("name"), path)
                    }
                } ?: emptyList(),
        )
    }
}

// All entries that have images: objects and drawables (for cloud and rooms)
private fun JSONObject.imageItems(): List<JSONObject> =
    listOf("objects", "drawables").flatMap { key ->
        val list = optJSONArray(key)
        if (list == null) emptyList() else List(list.length()) { list.getJSONObject(it) }
    }

// Drawable name: lowercase, no spaces, does not start with a digit
private fun drawableName(raw: String): String {
    val clean = raw.lowercase(Locale.ROOT).replace(Regex("[^\\p{L}\\p{Nd}_]+"), "_").trim('_')
    return when {
        clean.isEmpty() -> "drawable"
        clean.first().isDigit() || clean == "none" || clean == "default" -> "d_$clean"
        else -> clean
    }
}

private fun freeName(base: String, list: List<Drawable2D>): String {
    var name = base
    var number = 2
    while (list.any { it.name == name }) name = "${base}_${number++}"
    return name
}

private fun fileTitle(context: Context, uri: Uri): String =
    context.contentResolver
        .query(uri, arrayOf(android.provider.OpenableColumns.DISPLAY_NAME), null, null, null)
        ?.use { if (it.moveToFirst()) it.getString(0) else null }
        ?.substringBeforeLast('.') ?: "drawable"

private fun importImage(context: Context, uri: Uri): String? {
    return try {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, bounds)
        }
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

        var sample = 1
        while (max(bounds.outWidth, bounds.outHeight) / sample > 1024) sample *= 2
        val options = BitmapFactory.Options().apply { inSampleSize = sample }
        val bitmap =
            context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, options)
            } ?: return null

        val file = File(context.filesDir, "object_${UUID.randomUUID()}.png")
        file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        file.absolutePath
    } catch (_: Exception) {
        null
    }
}

// SVG is rendered by the built-in Android WebView and saved as a PNG with transparency.
// Call from the main thread. Returns the PNG path or null.
private suspend fun importSvg(context: Context, uri: Uri): String? {
    val bytes =
        withContext(Dispatchers.IO) {
            try {
                context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
            } catch (_: Exception) {
                null
            }
        } ?: return null
    if (bytes.isEmpty() || bytes.size > 2 * 1024 * 1024) return null

    // The file is passed only as base64, so it cannot inject its own code into the page
    val encoded = Base64.encodeToString(bytes, Base64.NO_WRAP)
    val html =
        """
        <html><body><script>
        window.result = null;
        try {
          const raw = Uint8Array.from(atob('$encoded'), c => c.charCodeAt(0));
          const text = new TextDecoder().decode(raw);
          const root = new DOMParser().parseFromString(text, 'image/svg+xml').documentElement;
          if (root.localName !== 'svg') throw new Error('not svg');
          const box = (root.getAttribute('viewBox') || '').trim().split(/[\s,]+/).map(Number);
          let w = box[2], h = box[3];
          if (!(w > 0 && h > 0)) {
            w = parseFloat(root.getAttribute('width')) || 512;
            h = parseFloat(root.getAttribute('height')) || 512;
            root.setAttribute('viewBox', '0 0 ' + w + ' ' + h);
          }
          const k = 1024 / Math.max(w, h);
          const width = Math.max(1, Math.round(w * k));
          const height = Math.max(1, Math.round(h * k));
          root.setAttribute('width', width);
          root.setAttribute('height', height);
          const image = new Image();
          image.onload = () => {
            const canvas = document.createElement('canvas');
            canvas.width = width;
            canvas.height = height;
            canvas.getContext('2d').drawImage(image, 0, 0, width, height);
            window.result = canvas.toDataURL('image/png');
          };
          image.onerror = () => { window.result = 'error'; };
          image.src = 'data:image/svg+xml;charset=utf-8,' +
              encodeURIComponent(new XMLSerializer().serializeToString(root));
        } catch (e) {
          window.result = 'error';
        }
        </script></body></html>
        """

    var webView: WebView? = null
    return try {
        val view = WebView(context)
        webView = view
        view.settings.javaScriptEnabled = true
        view.settings.blockNetworkLoads = true
        view.settings.allowFileAccess = false
        view.settings.allowContentAccess = false
        view.loadDataWithBaseURL(null, html, "text/html", "utf-8", null)

        var result: String? = null
        var attempts = 0
        while (result == null && attempts < 100) {
            delay(100)
            attempts++
            val json =
                suspendCancellableCoroutine<String> { continuation ->
                    view.evaluateJavascript("window.result") { continuation.resume(it ?: "null") }
                }
            result = JSONTokener(json).nextValue() as? String
        }

        val data = result?.takeIf { it.startsWith("data:image/png;base64,") }
        if (data == null) {
            null
        } else {
            withContext(Dispatchers.IO) {
                val png = Base64.decode(data.substringAfter(','), Base64.DEFAULT)
                val file = File(context.filesDir, "object_${UUID.randomUUID()}.png")
                file.writeBytes(png)
                file.absolutePath
            }
        }
    } catch (e: CancellationException) {
        throw e
    } catch (_: Exception) {
        null
    } finally {
        webView?.destroy()
    }
}

// What is already saved to the cloud and what still has to be deleted there
private object CloudState {
    private const val SYNCED = "cloud_synced"
    private const val DELETED = "cloud_deleted"

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun synced(context: Context, key: String): Long = prefs(context).getLong("$SYNCED|$key", -1L)

    fun markSynced(context: Context, key: String, time: Long) {
        prefs(context).edit().putLong("$SYNCED|$key", time).apply()
    }

    // Remove the sync marks of a deleted project
    fun forget(context: Context, id: String) {
        val editor = prefs(context).edit()
        prefs(context)
            .all
            .keys
            .filter { it.startsWith("$SYNCED|") && it.endsWith("|$id") }
            .forEach { editor.remove(it) }
        editor.apply()
    }

    fun deleted(context: Context, user: String): List<String> =
        prefs(context)
            .getStringSet(DELETED, emptySet())
            .orEmpty()
            .filter { it.startsWith("$user|") }
            .map { it.substringAfter('|') }

    fun setDeleted(context: Context, user: String, id: String, value: Boolean) {
        val set = prefs(context).getStringSet(DELETED, emptySet()).orEmpty().toMutableSet()
        if (value) set.add("$user|$id") else set.remove("$user|$id")
        prefs(context).edit().putStringSet(DELETED, set).apply()
    }
}

// Copy of a server game into the sandbox: images move from cache to permanent storage
private fun copyToSandbox(
    context: Context,
    source: GameProject,
    newId: String,
    owner: String?,
): GameProject {
    val copies = mutableMapOf<String, String>()
    fun copyFile(path: String): String =
        copies.getOrPut(path) {
            val file = File(context.filesDir, "object_${UUID.randomUUID()}.png")
            File(path).copyTo(file)
            file.absolutePath
        }
    val objects =
        source.objects.map { item ->
            item.imagePath?.let { item.copy(imagePath = copyFile(it)) } ?: item
        }
    return source.copy(
        id = newId,
        objects = objects,
        drawables = source.drawables.map { it.copy(path = copyFile(it.path)) },
        owner = owner,
        updatedAt = System.currentTimeMillis(),
    )
}

// Duplicates may share an image: delete the file only if nobody else needs it
private fun deleteImageIfUnused(path: String?, objects: List<GameObject>, exceptId: String) {
    if (path != null && objects.none { it.id != exceptId && it.imagePath == path }) {
        File(path).delete()
    }
}

// Deletes project images that other projects do not need
private fun deleteProjectFiles(doomed: GameProject, rest: List<GameProject>) {
    fun paths(p: GameProject) = p.objects.mapNotNull { it.imagePath } + p.drawables.map { it.path }
    val used = rest.flatMap { paths(it) }.toSet()
    paths(doomed).distinct().filterNot { it in used }.forEach { File(it).delete() }
}

// Deletion from the server runs in background and survives leaving the screen
private val deleteScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
private var deletingGames by mutableStateOf(emptySet<String>())


private const val PREFS_NAME = "MeeplyPrefs"


class MainActivity : ComponentActivity() {

    

    @Suppress("DEPRECATION")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setFlags(
            WindowManager.LayoutParams.FLAG_FULLSCREEN,
            WindowManager.LayoutParams.FLAG_FULLSCREEN,
        )
        setContent {
            MyComposeApplicationTheme {
                MeeplyApp()
            }
        }
    }
}

// ---------- Navigation ----------

@Composable
fun MeeplyApp() {
    val context = LocalContext.current
    var screen by rememberSaveable { mutableStateOf(AppScreen.HOME) }
    var openId by rememberSaveable { mutableStateOf("") }
    var playerFrom by rememberSaveable { mutableStateOf(AppScreen.GAMES) }
    var projects by remember { mutableStateOf(ProjectStore.load(context)) }
    var serverGame by remember { mutableStateOf<GameProject?>(null) }
    // Nick of the player whose invite was accepted: the player screen connects to them right away
    var inviteFrom by remember { mutableStateOf<String?>(null) }
    // Accepted Bluetooth invite
    var bleJoin by remember { mutableStateOf<BluetoothOffer?>(null) }

    fun commit(list: List<GameProject>) {
        val old = projects.associateBy { it.id }
        val now = System.currentTimeMillis()
        val stamped = list.map { if (old[it.id] == it) it else it.copy(updatedAt = now) }
        projects = stamped
        ProjectStore.save(context, stamped)
    }

    val preferences = remember { context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE) }
    var user by remember { mutableStateOf(preferences.getString(PREF_USER, null)) }
    var cloudStatus by remember { mutableStateOf("") }
    val visibleProjects = projects.filter { it.owner == null || it.owner == user }

    val bluetoothPermission =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
            BluetoothLink.allowed = it
        }
    LaunchedEffect(user) {
        BluetoothLink.allowed = hasBluetoothPermission(context)
        if (user != null && !BluetoothLink.allowed && Build.VERSION.SDK_INT >= 31) {
            bluetoothPermission.launch(Manifest.permission.BLUETOOTH_CONNECT)
        }
    }
    // Bluetooth works without internet: we only need the cached nick
    DisposableEffect(user, BluetoothLink.allowed) {
        val name = user
        if (name != null && BluetoothLink.allowed) {
            BluetoothLink.start(context.applicationContext, name)
        }
        onDispose { BluetoothLink.stop() }
    }

    // Presence heartbeat, so friends can see "(online)"
    LaunchedEffect(user) {
        val name = user ?: return@LaunchedEffect
        val credentials = S3Credentials(S3_ACCESS_KEY, S3_SECRET_KEY)
        while (true) {
            val visible =
                (context as? ComponentActivity)
                    ?.lifecycle
                    ?.currentState
                    ?.isAtLeast(Lifecycle.State.STARTED) != false
            if (visible && isOnline(context)) {
                val url =
                    preferences.getString(PREF_SERVER_URL, DEFAULT_SERVER_URL) ?: DEFAULT_SERVER_URL
                try {
                    withContext(Dispatchers.IO) {
                        MeeplyS3.writeAccount(
                            url,
                            credentials,
                            "$name/presence.json",
                            JSONObject().put("on", true),
                        )
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Exception) {
                    // No connection: try again later
                }
            }
            delay(20000)
        }
    }

    // Wakes up the sync right after a deletion
    val syncWake = remember { Channel<Unit>(Channel.CONFLATED) }

    // Sandbox autosave to the account
    LaunchedEffect(user) {
        val name = user
        if (name == null) {
            cloudStatus = "Войди в аккаунт, чтобы игры сохранялись в облаке"
            return@LaunchedEffect
        }
        cloudStatus = "Загружаю из облака..."
        val credentials = S3Credentials(S3_ACCESS_KEY, S3_SECRET_KEY)
        var pulled = false
        while (true) {
            if (!isOnline(context)) {
                cloudStatus = "Нет интернета — игры сохранены на телефоне"
                withTimeoutOrNull(4000) { syncWake.receive() }
                continue
            }
            try {
                val url =
                    preferences.getString(PREF_SERVER_URL, DEFAULT_SERVER_URL) ?: DEFAULT_SERVER_URL

                // Deletions go first: a download error must not block them
                var problem: String? = null
                CloudState.deleted(context, name).forEach { id ->
                    try {
                        withContext(Dispatchers.IO) {
                            MeeplyS3.deleteSandbox(url, credentials, name, id)
                        }
                        CloudState.setDeleted(context, name, id, false)
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        problem = "Не удалено из облака: ${e.message}"
                    }
                }

                if (!pulled) {
                    val cloud =
                        withContext(Dispatchers.IO) {
                            MeeplyS3.downloadSandbox(url, credentials, name, context.filesDir)
                        }
                    val deleted = CloudState.deleted(context, name).toSet()
                    val merged = projects.associateBy { it.id }.toMutableMap()
                    cloud
                        .filterNot { it.id in deleted }
                        .forEach { remote ->
                            val local = merged[remote.id]
                            if (local == null || remote.updatedAt > local.updatedAt) {
                                merged[remote.id] = remote.copy(owner = name)
                                CloudState.markSynced(
                                    context,
                                    "$url|$name|${remote.id}",
                                    remote.updatedAt,
                                )
                            }
                        }
                    projects = merged.values.toList()
                    ProjectStore.save(context, projects)
                    pulled = true
                }

                // Games created without login get attached to the account
                if (projects.any { it.owner == null }) {
                    commit(projects.map { if (it.owner == null) it.copy(owner = name) else it })
                }

                projects
                    .filter {
                        it.owner == name &&
                            CloudState.synced(context, "$url|$name|${it.id}") != it.updatedAt
                    }
                    .forEach { project ->
                        // This project could have been deleted while others were uploading
                        if (projects.none { it.id == project.id }) return@forEach
                        withContext(Dispatchers.IO) {
                            MeeplyS3.uploadSandbox(url, credentials, name, project)
                        }
                        CloudState.markSynced(
                            context,
                            "$url|$name|${project.id}",
                            project.updatedAt,
                        )
                    }
                cloudStatus = problem ?: "Сохранено в облаке"
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                cloudStatus = "Не сохранено в облаке: ${e.message}"
            }
            withTimeoutOrNull(4000) { syncWake.receive() }
        }
    }

    fun play(id: String, from: AppScreen) {
        inviteFrom = null
        bleJoin = null
        openId = id
        playerFrom = from
        screen = AppScreen.PLAYER
    }

    Box(Modifier.fillMaxSize().background(ScreenBackground)) {
        SlidingPages(target = screen) { target ->
            when (target) {
                AppScreen.HOME ->
                    MeeplyHomeScreen(
                        onGames = { screen = AppScreen.GAMES },
                        onSandbox = { screen = AppScreen.SANDBOX },
                        onUser = { user = it },
                    )

                AppScreen.GAMES ->
                    GamesScreen(
                        projects = visibleProjects,
                        onImport = { game, owner ->
                            // Return your own game under the old id, so that uploading it again
                            // updates it
                            val original = game.id.removePrefix("server:").removePrefix("$owner-")
                            val id =
                                if (owner == user && projects.none { it.id == original }) original
                                else UUID.randomUUID().toString()
                            val copy = copyToSandbox(context, game, id, user)
                            user?.let { CloudState.setDeleted(context, it, id, false) }
                            commit(projects + copy)
                        },
                        onPlay = { play(it, AppScreen.GAMES) },
                        onPlayServer = {
                            serverGame = it
                            play(it.id, AppScreen.GAMES)
                        },
                        onExit = { screen = AppScreen.HOME },
                    )

                AppScreen.SANDBOX ->
                    SandboxScreen(
                        projects = visibleProjects,
                        status = cloudStatus,
                        onCreate = { name ->
                            commit(
                                projects +
                                    GameProject(UUID.randomUUID().toString(), name, owner = user)
                            )
                        },
                        onRename = { id, name ->
                            commit(projects.map { if (it.id == id) it.copy(name = name) else it })
                        },
                        onDelete = { id ->
                            projects
                                .find { it.id == id }
                                ?.let { doomed ->
                                    doomed.owner?.let {
                                        CloudState.setDeleted(context, it, id, true)
                                    }
                                    val rest = projects.filterNot { it.id == id }
                                    commit(rest)
                                    deleteProjectFiles(doomed, rest)
                                    CloudState.forget(context, id)
                                    syncWake.trySend(Unit)
                                }
                        },
                        onDuplicate = { id ->
                            projects
                                .find { it.id == id }
                                ?.let { source ->
                                    var number = 2
                                    while (
                                        projects.any { it.name == "${source.name} $number" }
                                    ) number++
                                    val copy =
                                        copyToSandbox(
                                            context,
                                            source,
                                            UUID.randomUUID().toString(),
                                            user,
                                        )
                                    commit(projects + copy.copy(name = "${source.name} $number"))
                                }
                        },
                        onPlay = { play(it, AppScreen.SANDBOX) },
                        onEdit = {
                            openId = it
                            screen = AppScreen.EDITOR
                        },
                        onExit = { screen = AppScreen.HOME },
                    )

                AppScreen.EDITOR -> {
                    val project = projects.find { it.id == openId }
                    if (project == null) {
                        LaunchedEffect(Unit) { screen = AppScreen.SANDBOX }
                    } else {
                        EditorScreen(
                            project = project,
                            onChange = { transform ->
                                commit(
                                    projects.map { if (it.id == project.id) transform(it) else it }
                                )
                            },
                            onExit = { screen = AppScreen.SANDBOX },
                        )
                    }
                }

                AppScreen.PLAYER -> {
                    val project =
                        serverGame?.takeIf { it.id == openId } ?: projects.find { it.id == openId }
                    if (project == null) {
                        LaunchedEffect(Unit) { screen = playerFrom }
                    } else {
                        key(project.id) {
                            PlayerScreen(
                                project = project,
                                autoJoin = inviteFrom,
                                bleJoin = bleJoin?.takeIf { it.project.id == project.id },
                                onExit = { screen = playerFrom },
                            )
                        }
                    }
                }
            }
        }
        Column(
            modifier = Modifier.align(Alignment.TopCenter),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            InviteBanner(user, Modifier) { from, game ->
                serverGame = game
                inviteFrom = from
                bleJoin = null
                openId = game.id
                if (screen != AppScreen.PLAYER) playerFrom = screen
                screen = AppScreen.PLAYER
            }
            BluetoothBanner { offer ->
                serverGame = offer.project
                inviteFrom = null
                bleJoin = offer
                openId = offer.project.id
                if (screen != AppScreen.PLAYER) playerFrom = screen
                screen = AppScreen.PLAYER
            }
        }
    }
}

@Composable
private fun SlidingPages(target: AppScreen, content: @Composable (AppScreen) -> Unit) {
    var shown by remember { mutableStateOf(target) }
    var previous by remember { mutableStateOf<AppScreen?>(null) }
    var direction by remember { mutableStateOf(1f) }
    val progress = remember { Animatable(1f) }

    LaunchedEffect(target) {
        if (target != shown) {
            direction = if (target.ordinal > shown.ordinal) 1f else -1f
            progress.snapTo(0f)
            previous = shown
            shown = target
        }
        progress.animateTo(1f, tween(280))
        previous = null
    }

    // Width is measured manually: graphicsLayer in this Compose version has no size
    var pageWidth by remember { mutableStateOf(0) }

    Box(Modifier.fillMaxSize().onSizeChanged { pageWidth = it.width }) {
        listOfNotNull(previous, shown).distinct().forEach { page ->
            key(page) {
                Box(
                    Modifier.fillMaxSize().graphicsLayer {
                        val value = progress.value
                        if (page == shown) {
                            translationX = (1f - value) * pageWidth * direction
                            alpha = value
                        } else {
                            translationX = -value * pageWidth * direction / 3f
                            alpha = 1f - value
                        }
                    }
                ) {
                    content(page)
                }
            }
        }
    }
}

@Composable
private fun MeeplyHomeScreen(
    onGames: () -> Unit,
    onSandbox: () -> Unit,
    onUser: (String?) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val preferences = remember {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    var serverUrl by remember {
        mutableStateOf(
            preferences.getString(PREF_SERVER_URL, DEFAULT_SERVER_URL) ?: DEFAULT_SERVER_URL
        )
    }
    var serverDraft by remember { mutableStateOf(serverUrl) }
    val s3Credentials = remember {
        S3Credentials(S3_ACCESS_KEY, S3_SECRET_KEY)
    }
    var recoveryUsername by remember { mutableStateOf("") }
    var recoveryCodeInput by remember { mutableStateOf("") }
    var recoveryNewPassword by remember { mutableStateOf("") }
    var recoveryCodeToShow by remember { mutableStateOf<String?>(null) }
    var activePanel by remember { mutableStateOf(ActivePanel.NONE) }
    var authUsername by remember { mutableStateOf("") }
    var authPassword by remember { mutableStateOf("") }
    var panelMessage by remember { mutableStateOf("") }
    var isErrorMessage by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }
    var currentUser by remember {
        mutableStateOf(
            preferences.getString(PREF_USER, null)?.let { username ->
                MeeplyUser(
                    id = username,
                    username = username,
                    avatarUrl = preferences.getString(PREF_AVATAR, null),
                )
            }
        )
    }

    LaunchedEffect(currentUser?.username) { onUser(currentUser?.username) }

    val serverStatus by
        produceState(
            initialValue = "Checking server...",
            key1 = serverUrl,
        ) {
            while (true) {
                if (!isOnline(context)) {
                    value = "Offline — доступна игра по Bluetooth"
                    delay(3000)
                    continue
                }
                value =
                    withContext(Dispatchers.IO) {
                        try {
                            val connection = URL(serverUrl).openConnection() as HttpURLConnection
                            connection.connectTimeout = 4000
                            connection.readTimeout = 4000
                            connection.requestMethod = "HEAD"

                            try {
                                connection.connect()
                                val code = connection.responseCode
                                if (code in 100..599) {
                                    "Server is available"
                                } else {
                                    "Server is unavailable"
                                }
                            } finally {
                                connection.disconnect()
                            }
                        } catch (e: Exception) {
                            "Server is unavailable"
                        }
                    }

                delay(15000)
            }
        }

    var selectedAvatar by remember { mutableStateOf<Uri?>(null) }
    var developerMessage by rememberSaveable { mutableStateOf("") }

    fun showPanel(panel: ActivePanel) {
        panelMessage = ""
        isErrorMessage = false
        activePanel = panel
    }

    val avatarPicker =
        rememberLauncherForActivityResult(contract = ActivityResultContracts.GetContent()) { uri ->
            if (uri != null) {
                selectedAvatar = uri
                panelMessage = ""
                val user = currentUser
                val credentials = s3Credentials
                if (user != null) {
                    loading = true
                    scope.launch {
                        try {
                            val uploadedUrl =
                                withContext(Dispatchers.IO) {
                                    MeeplyS3.uploadAvatar(
                                        baseUrl = serverUrl,
                                        credentials = credentials,
                                        userId = user.id,
                                        imageUri = uri,
                                        contentResolver = context.contentResolver,
                                    )
                                }
                            currentUser = user.copy(avatarUrl = uploadedUrl)
                            preferences.edit().putString(PREF_AVATAR, uploadedUrl).apply()
                            selectedAvatar = null
                            panelMessage = "Фото профиля обновлено"
                            isErrorMessage = false
                        } catch (e: Exception) {
                            panelMessage = e.message ?: "Ошибка загрузки изображения"
                            isErrorMessage = true
                        } finally {
                            loading = false
                        }
                    }
                }
            }
        }

    fun openLogin() {
        authUsername = ""
        authPassword = ""
        showPanel(ActivePanel.LOGIN)
    }

    fun openRegistration() {
        authUsername = ""
        authPassword = ""
        showPanel(ActivePanel.REGISTER)
    }

    fun openRecovery() {
        recoveryUsername = authUsername.trim().lowercase(Locale.ROOT)
        recoveryCodeInput = ""
        recoveryNewPassword = ""
        showPanel(ActivePanel.RECOVERY)
    }

    fun submitRecovery() {
        if (loading) return
        if (!isOnline(context)) {
            panelMessage = "Нет интернета — авторизация недоступна"
            isErrorMessage = true
            return
        }
        val username = recoveryUsername.trim().lowercase(Locale.ROOT)
        val code = recoveryCodeInput.trim()
        val newPassword = recoveryNewPassword
        if (!username.matches(Regex("[a-z0-9_.-]{3,24}"))) {
            panelMessage = "Введите корректный ник"
            isErrorMessage = true
            return
        }
        if (code.isBlank()) {
            panelMessage = "Введите recovery-код"
            isErrorMessage = true
            return
        }
        if (newPassword.length < 8) {
            panelMessage = "Новый пароль должен содержать минимум 8 символов"
            isErrorMessage = true
            return
        }
        loading = true
        panelMessage = ""
        isErrorMessage = false
        scope.launch {
            try {
                val newCode =
                    withContext(Dispatchers.IO) {
                        MeeplyS3.recoverPassword(
                            baseUrl = serverUrl,
                            credentials = s3Credentials,
                            username = username,
                            recoveryCode = code,
                            newPassword = newPassword,
                        )
                    }
                recoveryCodeToShow = newCode
                currentUser = MeeplyUser(username, username, null)
                preferences.edit().putString(PREF_USER, username).remove(PREF_AVATAR).apply()
                recoveryUsername = ""
                recoveryCodeInput = ""
                recoveryNewPassword = ""
                showPanel(ActivePanel.PROFILE)
                panelMessage = "Пароль изменён. Сохрани новый код восстановления ниже."
                isErrorMessage = false
            } catch (e: Exception) {
                panelMessage = e.message ?: "Не удалось восстановить пароль"
                isErrorMessage = true
            } finally {
                loading = false
            }
        }
    }

    fun submitAuth(isRegistration: Boolean) {
        if (loading) return
        if (!isOnline(context)) {
            panelMessage = "Нет интернета — авторизация недоступна"
            isErrorMessage = true
            return
        }

        val username = authUsername.trim().lowercase(Locale.ROOT)
        val password = authPassword
        if (!username.matches(Regex("[a-z0-9_.-]{3,24}"))) {
            panelMessage = "Ник: 3–24 символа, только a-z, 0-9, точка, _ или -"
            isErrorMessage = true
            return
        }
        if (password.isBlank()) {
            panelMessage = "Введите пароль"
            isErrorMessage = true
            return
        }
        if (isRegistration && password.length < 8) {
            panelMessage = "Пароль должен содержать минимум 8 символов"
            isErrorMessage = true
            return
        }
        val credentials = s3Credentials

        authUsername = username
        loading = true
        panelMessage = ""
        isErrorMessage = false
        val pendingAvatar = selectedAvatar
        val address = serverUrl

        scope.launch {
            try {
                var result =
                    withContext(Dispatchers.IO) {
                        MeeplyS3.authenticate(
                            baseUrl = address,
                            credentials = credentials,
                            username = username,
                            password = password,
                            registration = isRegistration,
                            device = if (isRegistration) deviceInfo(context) else null,
                        )
                    }
                var avatarError: String? = null
                if (pendingAvatar != null && isRegistration) {
                    try {
                        val uploadedUrl =
                            withContext(Dispatchers.IO) {
                                MeeplyS3.uploadAvatar(
                                    baseUrl = address,
                                    credentials = credentials,
                                    userId = result.user.id,
                                    imageUri = pendingAvatar,
                                    contentResolver = context.contentResolver,
                                )
                            }
                        result = result.copy(user = result.user.copy(avatarUrl = uploadedUrl))
                    } catch (e: Exception) {
                        avatarError = e.message ?: "Не удалось загрузить аватар"
                    }
                }

                currentUser = result.user

                preferences
                    .edit()
                    .putString(PREF_USER, result.user.username)
                    .putString(PREF_AVATAR, result.user.avatarUrl)
                    .apply()

                if (isRegistration) recoveryCodeToShow = result.recoveryCode
                if (pendingAvatar == null || avatarError == null) {
                    selectedAvatar = null
                }
                authUsername = ""
                authPassword = ""
                activePanel = ActivePanel.PROFILE
                if (avatarError != null) {
                    panelMessage = "Аккаунт создан. Ошибка аватара: $avatarError"
                    isErrorMessage = true
                } else {
                    panelMessage = if (isRegistration) "Аккаунт создан" else "Вход выполнен"
                    isErrorMessage = false
                }
            } catch (e: Exception) {
                panelMessage = e.message ?: "Ошибка подключения к S3"
                isErrorMessage = true
            } finally {
                loading = false
            }
        }
    }

    fun sendDeveloperMessage() {
        val user = currentUser ?: return
        val text = developerMessage.trim()
        if (loading || text.isEmpty()) return
        loading = true
        panelMessage = ""
        scope.launch {
            try {
                withContext(Dispatchers.IO) {
                    MeeplyS3.sendMessage(serverUrl, s3Credentials, user.username, text)
                }
                developerMessage = ""
                panelMessage = "Сообщение отправлено"
                isErrorMessage = false
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                panelMessage = e.message ?: "Не удалось отправить"
                isErrorMessage = true
            } finally {
                loading = false
            }
        }
    }

    fun saveSettings() {
        val candidate = serverDraft.trim().trimEnd('/')
        val parsed = Uri.parse(candidate)
        if ((parsed.scheme != "http" && parsed.scheme != "https") || parsed.host.isNullOrBlank()) {
            panelMessage = "Введите корректный HTTP или HTTPS адрес"
            isErrorMessage = true
            return
        }
        preferences.edit().putString(PREF_SERVER_URL, candidate).apply()
        if (candidate != serverUrl) {
            preferences.edit().remove(PREF_USER).remove(PREF_AVATAR).apply()
            currentUser = null
            selectedAvatar = null
            recoveryCodeToShow = null
        }
        serverUrl = candidate
        activePanel = ActivePanel.NONE
        panelMessage = ""
        isErrorMessage = false
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = ScreenBackground,
    ) {
        Box(modifier = Modifier.fillMaxSize().background(ScreenBackground)) {
            Text(
                text = serverStatus,
                modifier = Modifier.align(Alignment.TopCenter).padding(top = 35.dp),
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 0.3.sp,
            )

            ProfileButton(
                modifier = Modifier.align(Alignment.TopEnd).padding(top = 18.dp, end = 20.dp),
                selectedUri = selectedAvatar,
                imageUrl = currentUser?.avatarUrl,
            ) {
                showPanel(ActivePanel.PROFILE)
            }

            Column(
                modifier = Modifier.align(Alignment.Center).padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                ActionButton(
                    text = "Games",
                    modifier = Modifier.width(220.dp).height(56.dp),
                    background = DarkColor,
                    textColor = Color.White,
                    textSize = 17.sp,
                    onClick = onGames,
                )

                ActionButton(
                    text = "Sandbox",
                    modifier = Modifier.width(220.dp).height(56.dp),
                    background = DarkColor,
                    textColor = Color.White,
                    textSize = 17.sp,
                    onClick = onSandbox,
                )

                ActionButton(
                    text = "Settings",
                    modifier = Modifier.width(220.dp).height(48.dp),
                    background = DarkColor,
                    textColor = Color.White,
                    textSize = 15.sp,
                ) {
                    serverDraft = serverUrl
                    showPanel(ActivePanel.SETTINGS)
                }
            }

            AnimatedVisibility(
                visible = activePanel != ActivePanel.NONE,
                modifier = Modifier.fillMaxSize(),
                enter =
                    fadeIn(tween(180)) +
                        scaleIn(
                            animationSpec = tween(180),
                            initialScale = 0.94f,
                        ),
                exit =
                    fadeOut(tween(150)) +
                        scaleOut(
                            animationSpec = tween(150),
                            targetScale = 0.96f,
                        ),
            ) {
                Box(
                    modifier =
                        Modifier.fillMaxSize().background(Color(0x99000000)).clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                        ) {
                            // Outside taps do not close the panel.
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    MeeplyPanel {
                        when (activePanel) {
                            ActivePanel.PROFILE -> {
                                PanelHeader("Profile") { activePanel = ActivePanel.NONE }
                                Spacer(Modifier.height(22.dp))
                                Box {
                                    ProfileAvatar(
                                        selectedUri = selectedAvatar,
                                        imageUrl = currentUser?.avatarUrl,
                                    ) {
                                        avatarPicker.launch("image/*")
                                    }
                                    if (loading) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.align(Alignment.Center).size(30.dp),
                                            color = BlueColor,
                                        )
                                    }
                                }
                                Spacer(Modifier.height(10.dp))
                                Text(
                                    text = currentUser?.username ?: "Profile image",
                                    color = MainTextColor,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Spacer(Modifier.height(22.dp))
                                if (currentUser == null) {
                                    ActionButton(
                                        text = "Войти",
                                        modifier = Modifier.fillMaxWidth().height(50.dp),
                                        background = BlueColor,
                                        textColor = Color.White,
                                    ) {
                                        openLogin()
                                    }
                                    Spacer(Modifier.height(12.dp))
                                    ActionButton(
                                        text = "Регистрация",
                                        modifier = Modifier.fillMaxWidth().height(50.dp),
                                        background = BlueColor,
                                        textColor = Color.White,
                                    ) {
                                        openRegistration()
                                    }
                                } else {
                                    ActionButton(
                                        text = "Выйти",
                                        modifier = Modifier.fillMaxWidth().height(48.dp),
                                        background = BlueColor,
                                        textColor = Color.White,
                                    ) {
                                        currentUser = null

                                        preferences
                                            .edit()
                                            .remove(PREF_USER)
                                            .remove(PREF_AVATAR)
                                            .apply()

                                        selectedAvatar = null
                                        recoveryCodeToShow = null
                                        panelMessage = "Вы вышли из аккаунта"
                                        isErrorMessage = false
                                    }
                                    Spacer(Modifier.height(12.dp))
                                    ActionButton(
                                        text = "Friends",
                                        modifier = Modifier.fillMaxWidth().height(48.dp),
                                        background = BlueColor,
                                        textColor = Color.White,
                                    ) {
                                        showPanel(ActivePanel.FRIENDS)
                                    }
                                    Spacer(Modifier.height(12.dp))
                                    ActionButton(
                                        text = "Отправить сообщение разработчику",
                                        modifier = Modifier.fillMaxWidth().height(48.dp),
                                        background = SoftBlueColor,
                                        textColor = BlueColor,
                                        textSize = 14.sp,
                                    ) {
                                        showPanel(ActivePanel.MESSAGE)
                                    }
                                }
                                PanelMessage(panelMessage, isErrorMessage)
                            }

                            ActivePanel.LOGIN -> {
                                PanelHeader("Войти") { activePanel = ActivePanel.NONE }
                                Spacer(Modifier.height(20.dp))
                                AuthFields(
                                    username = authUsername,
                                    password = authPassword,
                                    onUsernameChange = { authUsername = it.lowercase(Locale.ROOT) },
                                    onPasswordChange = { authPassword = it },
                                )
                                Spacer(Modifier.height(16.dp))
                                ActionButton(
                                    text = "Войти",
                                    modifier = Modifier.fillMaxWidth().height(50.dp),
                                    background = BlueColor,
                                    textColor = Color.White,
                                    enabled = !loading,
                                    isLoading = loading,
                                ) {
                                    submitAuth(false)
                                }
                                Spacer(Modifier.height(10.dp))
                                ActionButton(
                                    text = "Регистрация",
                                    modifier = Modifier.fillMaxWidth().height(44.dp),
                                    background = SoftBlueColor,
                                    textColor = BlueColor,
                                ) {
                                    openRegistration()
                                }

                                PanelMessage(panelMessage, isErrorMessage)
                            }

                            ActivePanel.REGISTER -> {
                                PanelHeader("Регистрация") { activePanel = ActivePanel.NONE }
                                Spacer(Modifier.height(20.dp))
                                AuthFields(
                                    username = authUsername,
                                    password = authPassword,
                                    onUsernameChange = { authUsername = it.lowercase(Locale.ROOT) },
                                    onPasswordChange = { authPassword = it },
                                )
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = "Имя: 3–24 символа. Пароль: минимум 8 символов.",
                                    color = SecondaryTextColor,
                                    fontSize = 13.sp,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                                Spacer(Modifier.height(16.dp))
                                ActionButton(
                                    text = "Создать аккаунт",
                                    modifier = Modifier.fillMaxWidth().height(50.dp),
                                    background = BlueColor,
                                    textColor = Color.White,
                                    enabled = !loading,
                                    isLoading = loading,
                                ) {
                                    submitAuth(true)
                                }
                                Spacer(Modifier.height(10.dp))
                                ActionButton(
                                    text = "Уже есть аккаунт? Войти",
                                    modifier = Modifier.fillMaxWidth().height(44.dp),
                                    background = SoftBlueColor,
                                    textColor = BlueColor,
                                ) {
                                    openLogin()
                                }
                                PanelMessage(panelMessage, isErrorMessage)
                            }

                            ActivePanel.RECOVERY -> {
                                PanelHeader("Восстановление") { activePanel = ActivePanel.NONE }
                                Spacer(Modifier.height(20.dp))
                                OutlinedTextField(
                                    value = recoveryUsername,
                                    onValueChange = {
                                        recoveryUsername = it.lowercase(Locale.ROOT)
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    label = { Text("Имя пользователя") },
                                    singleLine = true,
                                    keyboardOptions =
                                        KeyboardOptions(keyboardType = KeyboardType.Text),
                                )
                                Spacer(Modifier.height(12.dp))
                                OutlinedTextField(
                                    value = recoveryCodeInput,
                                    onValueChange = { recoveryCodeInput = it },
                                    modifier = Modifier.fillMaxWidth(),
                                    label = { Text("Код восстановления") },
                                    singleLine = true,
                                )
                                Spacer(Modifier.height(12.dp))
                                OutlinedTextField(
                                    value = recoveryNewPassword,
                                    onValueChange = { recoveryNewPassword = it },
                                    modifier = Modifier.fillMaxWidth(),
                                    label = { Text("Новый пароль") },
                                    singleLine = true,
                                    visualTransformation = PasswordVisualTransformation(),
                                    keyboardOptions =
                                        KeyboardOptions(keyboardType = KeyboardType.Password),
                                )
                                Spacer(Modifier.height(16.dp))
                                ActionButton(
                                    text = "Сбросить пароль",
                                    modifier = Modifier.fillMaxWidth().height(50.dp),
                                    background = BlueColor,
                                    textColor = Color.White,
                                    enabled = !loading,
                                    isLoading = loading,
                                ) {
                                    submitRecovery()
                                }
                                PanelMessage(panelMessage, isErrorMessage)
                            }

                            ActivePanel.SETTINGS -> {
                                PanelHeader("Settings") { activePanel = ActivePanel.NONE }
                                Spacer(Modifier.height(18.dp))
                                Text(
                                    text = "S3 endpoint",
                                    color = MainTextColor,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                                OutlinedTextField(
                                    value = serverDraft,
                                    onValueChange = { serverDraft = it },
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true,
                                    keyboardOptions =
                                        KeyboardOptions(keyboardType = KeyboardType.Uri),
                                    placeholder = { Text(DEFAULT_SERVER_URL) },
                                )
                                Spacer(Modifier.height(10.dp))
                                Text(
                                    text = "Бакет: meeply-accounts",
                                    color = SecondaryTextColor,
                                    fontSize = 12.sp,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                                Spacer(Modifier.height(18.dp))
                                ActionButton(
                                    text = "Сохранить",
                                    modifier = Modifier.fillMaxWidth().height(50.dp),
                                    background = BlueColor,
                                    textColor = Color.White,
                                ) {
                                    saveSettings()
                                }
                                PanelMessage(panelMessage, isErrorMessage)
                            }
                            ActivePanel.MESSAGE -> {
                                PanelHeader("Разработчику") { activePanel = ActivePanel.NONE }
                                Spacer(Modifier.height(16.dp))
                                OutlinedTextField(
                                    value = developerMessage,
                                    onValueChange = { developerMessage = it.take(2000) },
                                    modifier = Modifier.fillMaxWidth().height(180.dp),
                                    label = { Text("Сообщение") },
                                )
                                Spacer(Modifier.height(16.dp))
                                ActionButton(
                                    text = "Отправить",
                                    modifier = Modifier.fillMaxWidth().height(50.dp),
                                    background = BlueColor,
                                    textColor = Color.White,
                                    enabled = !loading && developerMessage.isNotBlank(),
                                    isLoading = loading,
                                ) {
                                    sendDeveloperMessage()
                                }
                                PanelMessage(panelMessage, isErrorMessage)
                            }
                            ActivePanel.FRIENDS -> {
                                PanelHeader("Friends") { activePanel = ActivePanel.NONE }
                                Spacer(Modifier.height(16.dp))
                                currentUser?.let { FriendsContent(serverUrl, it.username) }
                            }
                            ActivePanel.NONE -> Unit
                        }
                    }
                }
            }
        }
    }
}

// ---------- Games ----------

private sealed class GamesDialog {
    object Upload : GamesDialog()

    data class Menu(val game: ServerGame) : GamesDialog()

    data class Confirm(val game: ServerGame) : GamesDialog()
}

@Composable
private fun GamesScreen(
    projects: List<GameProject>,
    onPlay: (String) -> Unit,
    onPlayServer: (GameProject) -> Unit,
    onImport: (GameProject, String) -> Unit,
    onExit: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val preferences = remember { context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE) }
    val serverUrl = preferences.getString(PREF_SERVER_URL, DEFAULT_SERVER_URL) ?: DEFAULT_SERVER_URL
    val username = preferences.getString(PREF_USER, null)
    val credentials = remember { S3Credentials(S3_ACCESS_KEY, S3_SECRET_KEY) }

    var serverTab by rememberSaveable { mutableStateOf(true) }
    var games by remember { mutableStateOf(StoreCache.load(context, serverUrl)) }
    var listProgress by remember { mutableStateOf<Float?>(null) }
    var taskProgress by remember { mutableStateOf<Float?>(null) }
    var online by remember { mutableStateOf(isOnline(context)) }
    var loading by remember { mutableStateOf(false) }
    var listError by remember { mutableStateOf("") }
    var reload by remember { mutableStateOf(0) }
    var dialog by remember { mutableStateOf<GamesDialog?>(null) }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    var isError by remember { mutableStateOf(false) }

    BackHandler(onBack = onExit)

    LaunchedEffect(Unit) {
        while (true) {
            val now = isOnline(context)
            if (now && !online) reload++
            online = now
            delay(2000)
        }
    }

    // The cached list is shown at once and refreshed in background
    LaunchedEffect(reload) {
        listError = ""
        if (!isOnline(context)) {
            loading = false
            return@LaunchedEffect
        }
        loading = true
        listProgress = null
        try {
            val fresh =
                withContext(Dispatchers.IO) {
                    MeeplyS3.listGames(serverUrl, credentials) { listProgress = it }
                }
            games = fresh
            StoreCache.save(context, serverUrl, fresh)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            listError = e.message ?: "Не удалось загрузить список игр"
        }
        loading = false
    }

    fun open(next: GamesDialog?) {
        message = ""
        dialog = next
    }

    // Common runner for server operations: indicator, error, result
    fun runTask(task: suspend () -> Unit) {
        if (busy) return
        busy = true
        message = ""
        taskProgress = null
        scope.launch {
            try {
                task()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                message = e.message ?: "Ошибка сервера"
                isError = true
            } finally {
                busy = false
                taskProgress = null
            }
        }
    }

    Box(Modifier.fillMaxSize().background(ScreenBackground)) {
        Column(Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.weight(1f)) { ScreenHeader("Games", onExit) }
                if (serverTab) {
                    SquareButton(
                        onClick = {
                            reload++
                            // Also clean up leftovers of your previously deleted games
                            if (username != null) {
                                runTask {
                                    val (removed, left) =
                                        withContext(Dispatchers.IO) {
                                            MeeplyS3.cleanLeftovers(
                                                serverUrl,
                                                credentials,
                                                username,
                                            )
                                        }
                                    if (removed > 0 || left > 0) {
                                        Toast.makeText(
                                                context,
                                                "Остатки: удалено $removed, не удалось $left",
                                                Toast.LENGTH_LONG,
                                            )
                                            .show()
                                    }
                                }
                            }
                        }
                    ) {
                        Canvas(Modifier.size(16.dp)) {
                            rotate(45f) {
                                drawRoundRect(
                                    color = Color.White,
                                    topLeft = Offset(size.width * 0.14f, size.height * 0.14f),
                                    size = Size(size.width * 0.72f, size.height * 0.72f),
                                    cornerRadius = CornerRadius(2.dp.toPx()),
                                    style = Stroke(2.dp.toPx()),
                                )
                            }
                        }
                    }
                    Spacer(Modifier.width(10.dp))
                    SquareButton(onClick = { open(GamesDialog.Upload) }) {
                        Text(
                            "L",
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Spacer(Modifier.width(16.dp))
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                ActionButton(
                    text = "Серверные",
                    modifier = Modifier.weight(1f).height(44.dp),
                    background = if (serverTab) BlueColor else DarkColor,
                    textColor = Color.White,
                ) {
                    serverTab = true
                }
                ActionButton(
                    text = "Локальные",
                    modifier = Modifier.weight(1f).height(44.dp),
                    background = if (!serverTab) BlueColor else DarkColor,
                    textColor = Color.White,
                ) {
                    serverTab = false
                }
            }

            key(serverTab) {
                val appear = remember { Animatable(0f) }
                LaunchedEffect(Unit) { appear.animateTo(1f, tween(220)) }

                Box(
                    modifier =
                        Modifier.weight(1f).fillMaxWidth().graphicsLayer { alpha = appear.value },
                    contentAlignment = Alignment.Center,
                ) {
                    if (!serverTab) {
                        ProjectGrid(projects, Modifier.fillMaxSize(), onClick = onPlay)
                        if (projects.isEmpty()) {
                            EmptyHint("Пока пусто. Создай игру в Sandbox.", Modifier)
                        }
                    } else if (!online) {
                        EmptyHint("Нет интернета. Магазин недоступен.", Modifier)
                    } else if (loading && games.isEmpty()) {
                        LoadProgressBar(
                            listProgress,
                            "Загружаю игры...",
                            Modifier.padding(horizontal = 40.dp),
                        )
                    } else if (listError.isNotEmpty() && games.isEmpty()) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            EmptyHint(listError, Modifier)
                            ActionButton(
                                text = "Повторить",
                                modifier = Modifier.width(180.dp).height(46.dp),
                                background = BlueColor,
                                textColor = Color.White,
                            ) {
                                reload++
                            }
                        }
                    } else {
                        Column(Modifier.fillMaxSize()) {
                        if (loading) {
                            LoadProgressBar(
                                listProgress,
                                "Обновляю список...",
                                Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                            )
                        } else if (listError.isNotEmpty()) {
                            EmptyHint(listError, Modifier.padding(horizontal = 16.dp))
                        }
                        ProjectGrid(
                            projects =
                                games
                                    .filterNot { it.id in deletingGames }
                                    .map { GameProject(it.id, it.name) },
                            modifier = Modifier.weight(1f),
                            subtitle = { tile ->
                                games
                                    .find { it.id == tile.id }
                                    ?.owner
                                    ?.let {
                                        if (it == username) "от $it (you)" else "от $it"
                                    }
                            },
                        ) { id ->
                            games.find { it.id == id }?.let { open(GamesDialog.Menu(it)) }
                        }
                        }
                        if (games.isEmpty()) {
                            EmptyHint("На сервере пока нет игр.", Modifier)
                        }
                    }
                }
            }
        }

        AnimatedDialog(value = dialog, onDismiss = { if (!busy) dialog = null }) { current ->
            val close: () -> Unit = { if (!busy) dialog = null }
            when (current) {
                GamesDialog.Upload -> {
                    PanelHeader("Загрузить игру", close)
                    Spacer(Modifier.height(8.dp))
                    if (!online) {
                        Text("Нет интернета.", color = MainTextColor)
                    } else if (username == null) {
                        Text("Сначала войди в аккаунт.", color = MainTextColor)
                    } else if (projects.isEmpty()) {
                        Text("Сначала создай игру в Sandbox.", color = MainTextColor)
                    } else if (!busy) {
                        projects.forEach { project ->
                            MenuButton(project.name) {
                                runTask {
                                    withContext(Dispatchers.IO) {
                                        MeeplyS3.uploadGame(
                                            serverUrl,
                                            credentials,
                                            project,
                                            username,
                                        ) { taskProgress = it }
                                    }
                                    message = "«${project.name}» загружена"
                                    isError = false
                                    reload++
                                }
                            }
                        }
                    }
                }

                is GamesDialog.Menu -> {
                    PanelHeader(current.game.name, close)
                    Spacer(Modifier.height(8.dp))
                    val you = if (current.game.owner == username) " (you)" else ""
                    Text("Автор: ${current.game.owner}$you", color = SecondaryTextColor)
                    if (!busy) {
                        MenuButton("Play", BlueColor, Color.White) {
                            runTask {
                                val project =
                                    withContext(Dispatchers.IO) {
                                        MeeplyS3.downloadGame(
                                            serverUrl,
                                            credentials,
                                            current.game.id,
                                            context.cacheDir,
                                        ) { taskProgress = it }
                                    }
                                dialog = null
                                onPlayServer(project)
                            }
                        }
                        MenuButton("В песочницу") {
                            runTask {
                                val project =
                                    withContext(Dispatchers.IO) {
                                        MeeplyS3.downloadGame(
                                            serverUrl,
                                            credentials,
                                            current.game.id,
                                            context.cacheDir,
                                        ) { taskProgress = it }
                                    }
                                onImport(project, current.game.owner)
                                message = "Игра добавлена в Sandbox"
                                isError = false
                            }
                        }
                        if (username == current.game.owner) {
                            MenuButton("Удалить с сервера", RedColor, Color.White) {
                                open(GamesDialog.Confirm(current.game))
                            }
                        }
                    }
                }

                is GamesDialog.Confirm -> {
                    PanelHeader("Удалить с сервера?", close)
                    Spacer(Modifier.height(8.dp))
                    if (!busy) {
                        MenuButton("Удалить", RedColor, Color.White) {
                            val game = current.game
                            val app = context.applicationContext
                            // Close the dialog and hide the game right away, files are deleted in background
                            dialog = null
                            deletingGames = deletingGames + game.id
                            deleteScope.launch {
                                try {
                                    withContext(Dispatchers.IO) {
                                        MeeplyS3.deleteGame(
                                            serverUrl,
                                            credentials,
                                            game.id,
                                            username,
                                        )
                                    }
                                    games = games.filterNot { it.id == game.id }
                                    StoreCache.save(app, serverUrl, games)
                                    Toast.makeText(
                                            app,
                                            "«${game.name}» удалена",
                                            Toast.LENGTH_SHORT,
                                        )
                                        .show()
                                } catch (e: CancellationException) {
                                    throw e
                                } catch (e: Exception) {
                                    Toast.makeText(
                                            app,
                                            e.message ?: "Ошибка сервера",
                                            Toast.LENGTH_LONG,
                                        )
                                        .show()
                                    reload++
                                } finally {
                                    deletingGames = deletingGames - game.id
                                }
                            }
                        }
                        MenuButton("Отмена") { dialog = null }
                    }
                }
            }
            if (busy) {
                Spacer(Modifier.height(14.dp))
                LoadProgressBar(taskProgress, "Загрузка...", onLight = true)
            }
            PanelMessage(message, isError)
        }
    }
}

// ---------- Sandbox ----------

private sealed class SandboxDialog {
    object Create : SandboxDialog()

    data class Menu(val id: String) : SandboxDialog()

    data class Rename(val id: String) : SandboxDialog()

    data class Delete(val id: String) : SandboxDialog()
}

@Composable
private fun SandboxScreen(
    projects: List<GameProject>,
    status: String,
    onCreate: (String) -> Unit,
    onRename: (String, String) -> Unit,
    onDelete: (String) -> Unit,
    onDuplicate: (String) -> Unit,
    onPlay: (String) -> Unit,
    onEdit: (String) -> Unit,
    onExit: () -> Unit,
) {
    var dialog by remember { mutableStateOf<SandboxDialog?>(null) }
    BackHandler(onBack = onExit)

    Box(Modifier.fillMaxSize().background(ScreenBackground)) {
        Column(Modifier.fillMaxSize()) {
            ScreenHeader("Sandbox", onExit)
            Text(
                text = status,
                modifier = Modifier.padding(horizontal = 16.dp),
                color = Color(0xFFB9BCC3),
                fontSize = 12.sp,
                maxLines = 2,
            )
            ProjectGrid(projects, Modifier.weight(1f)) { dialog = SandboxDialog.Menu(it) }
            ActionButton(
                text = "New Game",
                modifier = Modifier.fillMaxWidth().padding(16.dp).height(64.dp),
                background = BlueColor,
                textColor = Color.White,
                textSize = 19.sp,
                shape = RoundedCornerShape(22.dp),
            ) {
                dialog = SandboxDialog.Create
            }
        }
        if (projects.isEmpty()) {
            EmptyHint("Нажми New Game, чтобы начать.", Modifier.align(Alignment.Center))
        }

        AnimatedDialog(value = dialog, onDismiss = { dialog = null }) { current ->
            when (current) {
                SandboxDialog.Create -> {
                    PanelHeader("Новая игра") { dialog = null }
                    Spacer(Modifier.height(16.dp))
                    NameForm(initial = "", button = "Создать") {
                        onCreate(it)
                        dialog = null
                    }
                }

                is SandboxDialog.Menu -> {
                    val name = projects.find { it.id == current.id }?.name.orEmpty()
                    PanelHeader(name) { dialog = null }
                    Spacer(Modifier.height(8.dp))
                    MenuButton("Play", BlueColor, Color.White) {
                        dialog = null
                        onPlay(current.id)
                    }
                    MenuButton("Edit") {
                        dialog = null
                        onEdit(current.id)
                    }
                    MenuButton("Rename") { dialog = SandboxDialog.Rename(current.id) }
                    MenuButton("Duplicate") {
                        onDuplicate(current.id)
                        dialog = null
                    }
                    MenuButton("Delete", RedColor, Color.White) {
                        dialog = SandboxDialog.Delete(current.id)
                    }
                }

                is SandboxDialog.Rename -> {
                    PanelHeader("Rename") { dialog = null }
                    Spacer(Modifier.height(16.dp))
                    NameForm(
                        initial = projects.find { it.id == current.id }?.name.orEmpty(),
                        button = "Сохранить",
                    ) {
                        onRename(current.id, it)
                        dialog = null
                    }
                }

                is SandboxDialog.Delete -> {
                    PanelHeader("Удалить игру?") { dialog = null }
                    Spacer(Modifier.height(8.dp))
                    MenuButton("Удалить", RedColor, Color.White) {
                        onDelete(current.id)
                        dialog = null
                    }
                    MenuButton("Отмена") { dialog = null }
                }
            }
        }
    }
}

@Composable
private fun NameForm(initial: String, button: String, onSubmit: (String) -> Unit) {
    var name by remember { mutableStateOf(initial) }
    OutlinedTextField(
        value = name,
        onValueChange = { name = it.take(32) },
        modifier = Modifier.fillMaxWidth(),
        label = { Text("Название") },
        singleLine = true,
    )
    Spacer(Modifier.height(16.dp))
    ActionButton(
        text = button,
        modifier = Modifier.fillMaxWidth().height(50.dp),
        background = BlueColor,
        textColor = Color.White,
        enabled = name.isNotBlank(),
    ) {
        onSubmit(name.trim())
    }
}

@Composable
private fun ProjectGrid(
    projects: List<GameProject>,
    modifier: Modifier,
    subtitle: (GameProject) -> String? = { null },
    onClick: (String) -> Unit,
) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(96.dp),
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        items(projects, key = { it.id }) { project ->
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                val symbol = String(Character.toChars(project.name.codePointAt(0))).uppercase()
                ActionButton(
                    text = symbol,
                    modifier = Modifier.size(84.dp),
                    background = DarkColor,
                    textColor = Color.White,
                    textSize = 34.sp,
                    shape = RoundedCornerShape(22.dp),
                ) {
                    onClick(project.id)
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = project.name,
                    color = Color.White,
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                )
                subtitle(project)?.let {
                    Text(
                        text = it,
                        color = Color(0xFFB9BCC3),
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun ScreenHeader(title: String, onExit: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ExitButton(onClick = onExit)
        Spacer(Modifier.width(14.dp))
        Text(title, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun EmptyHint(text: String, modifier: Modifier) {
    Text(
        text = text,
        modifier = modifier.padding(32.dp),
        color = Color(0xFFB9BCC3),
        fontSize = 15.sp,
        textAlign = TextAlign.Center,
    )
}

// ---------- Camera and scene ----------

private class Camera {
    var x by mutableStateOf(0.5f)
    var y by mutableStateOf(0.5f)
    var zoom by mutableStateOf(1f)

    fun applyLimits(settings: ProjectSettings) {
        zoom = if (settings.zoomEnabled) zoom.coerceIn(settings.minZoom, settings.maxZoom) else 1f
        if (!settings.panEnabled) {
            x = 0.5f
            y = 0.5f
        }
        val radius = settings.maxRadius ?: return
        val distance = hypot(x - 0.5f, y - 0.5f)
        if (distance > radius) {
            x = 0.5f + (x - 0.5f) * radius / distance
            y = 0.5f + (y - 0.5f) * radius / distance
        }
    }
}

private data class DragState(val id: String, val x: Float, val y: Float)

// Linear interpolation between the last packets: the server jitters, the picture stays smooth.
// The position is drawn ~90 ms in the past, which smooths network jitter without jumps.
private class LiveInterpolator {
    private var prevX = 0f
    private var prevY = 0f
    private var prevT = 0L
    private var nextX = 0f
    private var nextY = 0f
    private var nextT = 1L
    private var initialized = false

    fun push(x: Float, y: Float) {
        val now = System.nanoTime()
        if (!initialized) {
            prevX = x
            prevY = y
            prevT = now
            nextX = x
            nextY = y
            nextT = now + 1
            initialized = true
        } else if (x != nextX || y != nextY) {
            prevX = nextX
            prevY = nextY
            prevT = nextT
            nextX = x
            nextY = y
            nextT = now
        }
    }

    fun at(frameNanos: Long): Offset {
        if (!initialized) return Offset(nextX, nextY)
        val span = (nextT - prevT).coerceAtLeast(1L)
        val t = (frameNanos - 90_000_000L - prevT).coerceIn(0L, span)
        val k = t.toFloat() / span
        return Offset(prevX + (nextX - prevX) * k, prevY + (nextY - prevY) * k)
    }
}

// 3D tilt matrix of the flat scene. Changes nothing in 2D mode.
private fun perspectiveMatrix(
    settings: ProjectSettings,
    width: Float,
    height: Float,
): android.graphics.Matrix {
    val matrix = android.graphics.Matrix()
    if (!settings.is3d || width <= 0f || height <= 0f) return matrix

    val ax = Math.toRadians(settings.rotationX.toDouble())
    val ay = Math.toRadians(settings.rotationY.toDouble())
    val az = Math.toRadians(settings.rotationZ.toDouble())
    val sx = sin(ax).toFloat()
    val cx = cos(ax).toFloat()
    val sy = sin(ay).toFloat()
    val cy = cos(ay).toFloat()
    val sz = sin(az).toFloat()
    val cz = cos(az).toFloat()
    val distance = max(width, height) * 1.8f

    matrix.setValues(
        floatArrayOf(
            cy * cz,
            -cy * sz,
            0f,
            cx * sz + sx * sy * cz,
            cx * cz - sx * sy * sz,
            0f,
            (sx * sz - cx * sy * cz) / distance,
            (sx * cz + cx * sy * sz) / distance,
            1f,
        )
    )
    matrix.preTranslate(-width / 2f, -height / 2f)
    matrix.postTranslate(width / 2f, height / 2f)
    return matrix
}

private fun snap(value: Float, step: Float): Float = (value / step).roundToInt() * step

// The anchor point of the object (center or side) snaps to the grid
private fun snapByAnchor(
    o: GameObject,
    x: Float,
    y: Float,
    stepX: Float,
    stepY: Float,
): Pair<Float, Float> {
    val halfW = o.width * o.scaleX / 2f
    val halfH = o.height * o.scaleY / 2f
    var cx = x + o.width / 2f
    var cy = y + o.height / 2f
    // Point inside the cell that is used to pick the cell
    val px =
        when (o.anchor) {
            "left" -> cx - halfW + stepX / 2f
            "right" -> cx + halfW - stepX / 2f
            else -> cx
        }
    val py =
        when (o.anchor) {
            "top" -> cy - halfH + stepY / 2f
            "bottom" -> cy + halfH - stepY / 2f
            else -> cy
        }
    val cellX = floor(px / stepX) * stepX
    val cellY = floor(py / stepY) * stepY
    cx =
        when (o.anchor) {
            "left" -> cellX + halfW
            "right" -> cellX + stepX - halfW
            else -> cellX + stepX / 2f
        }
    cy =
        when (o.anchor) {
            "top" -> cellY + halfH
            "bottom" -> cellY + stepY - halfH
            else -> cellY + stepY / 2f
        }
    return (cx - o.width / 2f) to (cy - o.height / 2f)
}

private fun GameObject.contains(worldX: Float, worldY: Float): Boolean {
    // Rotate the touch point back to test it against a regular rectangle
    val angle = Math.toRadians(-rotation.toDouble())
    val c = cos(angle).toFloat()
    val sn = sin(angle).toFloat()
    val dx = worldX - (x + width / 2f)
    val dy = worldY - (y + height / 2f)
    return abs(dx * c - dy * sn) <= width * scaleX / 2f &&
        abs(dx * sn + dy * c) <= height * scaleY / 2f
}

@Composable
private fun GameScene(
    project: GameProject,
    editor: Boolean,
    onMoved: (String, Float, Float) -> Unit,
    onLongPress: (String) -> Unit = {},
    camera: Camera = remember { Camera() },
    newObjectId: String = "",
    manualId: String = "",
    onDragStart: (String) -> Unit = {},
    onTap: (String) -> Unit = {},
    cameraAngle: Float = 0f,
    remoteLive: List<DragState> = emptyList(),
    onDragMove: (DragState?) -> Unit = {},
    locked: Boolean = false,
    onRotated: (String, Float) -> Unit = { _, _ -> },
) {
    val currentOnRotated by rememberUpdatedState(onRotated)
    var dragAngle by remember { mutableStateOf<Float?>(null) }
    var knobShift by remember { mutableStateOf(0f) }
    val currentLocked by rememberUpdatedState(locked)
    val currentOnDragStart by rememberUpdatedState(onDragStart)
    val currentOnTap by rememberUpdatedState(onTap)
    val currentAngle by rememberUpdatedState(cameraAngle)
    val currentOnDragMove by rememberUpdatedState(onDragMove)

    // Pieces dragged by friends: the server sends them unevenly, interpolation smooths it
    val remoteInterpolators = remember { mutableMapOf<String, LiveInterpolator>() }
    var remoteTick by remember { mutableStateOf(0L) }
    LaunchedEffect(Unit) {
        while (true) {
            withFrameNanos { nanos -> remoteTick = nanos }
        }
    }
    val remoteIds = remoteLive.map { it.id }.toSet()
    remoteInterpolators.keys.retainAll(remoteIds)
    remoteLive.forEach { live ->
        remoteInterpolators.getOrPut(live.id) { LiveInterpolator() }.push(live.x, live.y)
    }
    val remoteLift by
        animateFloatAsState(
            targetValue = if (remoteLive.isNotEmpty()) 1.15f else 1f,
            animationSpec = tween(130),
            label = "RemoteLift",
        )
    val scope = rememberCoroutineScope()
    val currentProject by rememberUpdatedState(project)
    val currentOnMoved by rememberUpdatedState(onMoved)
    val currentOnLongPress by rememberUpdatedState(onLongPress)
    val currentManualId by rememberUpdatedState(manualId)

    var drag by remember { mutableStateOf<DragState?>(null) }
    var liftedId by remember { mutableStateOf("") }
    val lift by
        animateFloatAsState(
            targetValue = if (drag != null) 1.15f else 1f,
            animationSpec = tween(130),
            label = "Lift",
        )

    // Smooth snap to the grid after release
    val settle = remember { Animatable(0f) }
    var settleOffset by remember { mutableStateOf(Offset.Zero) }

    val appear = remember { Animatable(1f) }
    LaunchedEffect(newObjectId) {
        if (newObjectId.isNotEmpty()) {
            appear.snapTo(0f)
            appear.animateTo(1f, tween(220))
        }
    }

    LaunchedEffect(project.settings) { camera.applyLimits(project.settings) }

    val textures = project.drawables.associate { it.name to it.path }
    val paths = (project.objects.mapNotNull { it.imagePath } + textures.values).distinct()
    val images by
        produceState(initialValue = emptyMap<String, ImageBitmap>(), paths) {
            value =
                withContext(Dispatchers.IO) {
                    paths
                        .mapNotNull { path ->
                            BitmapFactory.decodeFile(path)?.let { path to it.asImageBitmap() }
                        }
                        .toMap()
                }
        }

    Box(Modifier.fillMaxSize()) {
        Canvas(
            modifier =
                Modifier.fillMaxSize().clipToBounds().pointerInput(Unit) {
                    forEachGesture {
                        awaitPointerEventScope {
                            val down = awaitFirstDown()
                            val baseCell = 64.dp.toPx()
                            fun cell() = baseCell * camera.zoom
                            fun screenCenter() = Offset(size.width / 2f, size.height / 2f)

                            // Touches are converted from the screen to the scene plane (important for 3D)
                            val inverse = android.graphics.Matrix()
                            perspectiveMatrix(
                                    currentProject.settings,
                                    size.width.toFloat(),
                                    size.height.toFloat(),
                                )
                                .apply {
                                    postRotate(currentAngle, size.width / 2f, size.height / 2f)
                                }
                                .invert(inverse)
                            fun toPlane(point: Offset): Offset {
                                val values = floatArrayOf(point.x, point.y)
                                inverse.mapPoints(values)
                                return Offset(values[0], values[1])
                            }

                            val start = toPlane(down.position)
                            val worldX = camera.x + (start.x - screenCenter().x) / cell()
                            val worldY = camera.y + (start.y - screenCenter().y) / cell()
                            val manual = currentManualId
                            val hit =
                                currentProject.objects
                                    .sortedBy { it.layer }
                                    .lastOrNull {
                                        (manual.isEmpty() || it.id == manual) &&
                                            it.contains(worldX, worldY)
                                    }
                            val canDrag =
                                !currentLocked &&
                                    hit != null &&
                                    (manual.isNotEmpty() || hit.draggable)

                            // Holding for 200 ms opens the object menu (editor only)
                            var longPressed = false
                            var longPressJob =
                                if (editor && manual.isEmpty() && hit != null) {
                                    scope.launch {
                                        delay(200)
                                        longPressed = true
                                        currentOnLongPress(hit.id)
                                    }
                                } else {
                                    null
                                }

                            var multiTouch = false
                            var movedFar = false
                            var knobPointer: androidx.compose.ui.input.pointer.PointerId? = null
                            var knobStartY = 0f
                            var baseAngle = 0f
                            var released = false

                            fun pan(delta: Offset) {
                                if (!currentProject.settings.panEnabled) return
                                camera.x -= delta.x / cell()
                                camera.y -= delta.y / cell()
                                camera.applyLimits(currentProject.settings)
                            }

                            fun finishDrag() {
                                val state = drag ?: return
                                val target = currentProject.objects.find { it.id == state.id }
                                if (target != null) {
                                    val settings = currentProject.settings
                                    val angle = dragAngle
                                    val (newX, newY) =
                                        if (target.snapToGrid) {
                                            snapByAnchor(
                                                target,
                                                state.x,
                                                state.y,
                                                settings.gridWidth,
                                                settings.gridHeight,
                                            )
                                        } else {
                                            state.x to state.y
                                        }
                                    if (angle != null) currentOnRotated(state.id, angle)
                                    settleOffset = Offset(state.x - newX, state.y - newY)
                                    scope.launch {
                                        settle.snapTo(1f)
                                        settle.animateTo(0f, tween(150))
                                    }
                                    currentOnDragMove(null)
                                    currentOnMoved(state.id, newX, newY)
                                }
                                drag = null
                                dragAngle = null
                                knobShift = 0f
                            }

                            do {
                                val event = awaitPointerEvent()
                                // A second finger on the R square rotates the dragged piece
                                val turning = drag?.let { d ->
                                    currentProject.objects.find { it.id == d.id }
                                }
                                if (!editor && turning?.rotatable == true && knobPointer == null) {
                                    val reach = 48.dp.toPx()
                                    event.changes
                                        .firstOrNull {
                                            it.id != down.id &&
                                                it.pressed &&
                                                !it.previousPressed &&
                                                abs(it.position.x - (size.width - reach)) <=
                                                    reach &&
                                                abs(it.position.y - size.height / 2f) <= reach
                                        }
                                        ?.let {
                                            knobPointer = it.id
                                            knobStartY = it.position.y
                                            baseAngle = dragAngle ?: turning.rotation
                                        }
                                }
                                val knob = event.changes.find { it.id == knobPointer }
                                if (knob != null && knob.pressed && drag != null) {
                                    val limit = 150.dp.toPx()
                                    knobShift =
                                        (knob.position.y - knobStartY).coerceIn(-limit, limit)
                                    // 1.2 degrees per 1dp: down is clockwise, up is counterclockwise
                                    dragAngle = (baseAngle + knobShift / 1.dp.toPx() * 1.2f) % 360f
                                } else if (knob != null && !knob.pressed) {
                                    knobPointer = null
                                    knobShift = 0f
                                }
                                if (
                                    drag != null &&
                                        event.changes.none { it.id == down.id && it.pressed }
                                ) {
                                    finishDrag()
                                    released = true
                                }
                                val pressed =
                                    event.changes.filter { it.pressed && it.id != knobPointer }

                                val first = pressed.firstOrNull()
                                if (
                                    first != null &&
                                        (first.position - down.position).getDistance() >
                                            viewConfiguration.touchSlop
                                ) {
                                    movedFar = true
                                }
                                if (
                                    !longPressed &&
                                        (pressed.size != 1 ||
                                            first == null ||
                                            (first.position - down.position).getDistance() >
                                                viewConfiguration.touchSlop)
                                ) {
                                    longPressJob?.cancel()
                                    longPressJob = null
                                }
                                // While waiting for a long press or while the menu is open, the board does not move
                                val waiting = longPressed || longPressJob != null

                                // Zoom and pan work only outside of dragging:
                                // a second finger during a drag does not cancel it
                                if (!waiting && pressed.size >= 2 && drag == null) {
                                    multiTouch = true
                                    val settings = currentProject.settings
                                    val centroid = toPlane(event.calculateCentroid())
                                    pan(
                                        centroid -
                                            toPlane(event.calculateCentroid(useCurrent = false))
                                    )
                                    if (settings.zoomEnabled) {
                                        val focus = centroid - screenCenter()
                                        val anchorX = camera.x + focus.x / cell()
                                        val anchorY = camera.y + focus.y / cell()
                                        camera.zoom =
                                            (camera.zoom * event.calculateZoom()).coerceIn(
                                                settings.minZoom,
                                                settings.maxZoom,
                                            )
                                        if (settings.panEnabled) {
                                            camera.x = anchorX - focus.x / cell()
                                            camera.y = anchorY - focus.y / cell()
                                        }
                                        camera.applyLimits(settings)
                                    }
                                } else if (!waiting && !released && first != null) {
                                    if (!multiTouch && hit != null && canDrag) {
                                        val raw = first.position - down.position
                                        if (
                                            drag != null ||
                                                raw.getDistance() > viewConfiguration.touchSlop
                                        ) {
                                            val moved = toPlane(first.position) - start
                                            if (drag == null) currentOnDragStart(hit.id)
                                            liftedId = hit.id
                                            drag =
                                                DragState(
                                                    hit.id,
                                                    hit.x + moved.x / cell(),
                                                    hit.y + moved.y / cell(),
                                                )
                                            currentOnDragMove(drag)
                                        }
                                    } else {
                                        pan(
                                            toPlane(first.position) -
                                                toPlane(first.previousPosition)
                                        )
                                    }
                                }
                                event.changes.forEach { it.consume() }
                            } while (event.changes.any { it.pressed })

                            longPressJob?.cancel()
                            finishDrag()
                            if (
                                !editor && !currentLocked && hit != null && !multiTouch && !movedFar
                            ) {
                                currentOnTap(hit.id)
                            }
                        }
                    }
                }
        ) {
            val settings = project.settings
            val background = Color(settings.background)
            drawRect(background)

            val matrix = perspectiveMatrix(settings, size.width, size.height)
            matrix.postRotate(cameraAngle, size.width / 2f, size.height / 2f)
            // Which part of the plane is visible on screen (for the grid)
            val corners =
                floatArrayOf(0f, 0f, size.width, 0f, size.width, size.height, 0f, size.height)
            val inverse = android.graphics.Matrix()
            matrix.invert(inverse)
            inverse.mapPoints(corners)
            val left = minOf(corners[0], corners[2], corners[4], corners[6])
            val right = maxOf(corners[0], corners[2], corners[4], corners[6])
            val top = minOf(corners[1], corners[3], corners[5], corners[7])
            val bottom = maxOf(corners[1], corners[3], corners[5], corners[7])

            val native = drawContext.canvas.nativeCanvas
            val saved = native.save()
            native.concat(matrix)

            val cell = 64.dp.toPx() * camera.zoom
            fun screenX(worldX: Float) = size.width / 2f + (worldX - camera.x) * cell
            fun screenY(worldY: Float) = size.height / 2f + (worldY - camera.y) * cell

            if (editor) {
                val lineColor =
                    if (background.luminance() > 0.4f) Color.Black.copy(alpha = 0.18f)
                    else Color.White.copy(alpha = 0.14f)
                val stepX = settings.gridWidth
                val stepY = settings.gridHeight
                // Do not draw a too dense grid, to avoid lag
                if (stepX * cell >= 4f) {
                    val from = floor((camera.x + (left - size.width / 2f) / cell) / stepX).toInt()
                    val to = ceil((camera.x + (right - size.width / 2f) / cell) / stepX).toInt()
                    for (i in from..to) {
                        val px = screenX(i * stepX)
                        drawLine(lineColor, Offset(px, top), Offset(px, bottom), 1.dp.toPx())
                    }
                }
                if (stepY * cell >= 4f) {
                    val from = floor((camera.y + (top - size.height / 2f) / cell) / stepY).toInt()
                    val to = ceil((camera.y + (bottom - size.height / 2f) / cell) / stepY).toInt()
                    for (i in from..to) {
                        val py = screenY(i * stepY)
                        drawLine(lineColor, Offset(left, py), Offset(right, py), 1.dp.toPx())
                    }
                }
                settings.maxRadius?.let { radius ->
                    drawCircle(
                        color = BlueColor,
                        radius = radius * cell,
                        center = Offset(screenX(0.5f), screenY(0.5f)),
                        style = Stroke(2.dp.toPx()),
                    )
                }
            }

            // The bigger the layer, the higher. A dragged object rises only within its own layer
            val ordered =
                project.objects.sortedWith(
                    compareBy<GameObject> { it.layer }
                        .thenBy { if (it.id == liftedId || it.id in remoteIds) 1 else 0 }
                )
            ordered.forEach { item ->
                val dragged = drag?.takeIf { it.id == item.id }
                val settling = if (item.id == liftedId) settle.value else 0f
                val remote = dragged == null && item.id in remoteIds
                val remotePos = if (remote) remoteInterpolators[item.id]?.at(remoteTick) else null
                val x = dragged?.x ?: remotePos?.x ?: item.x + settleOffset.x * settling
                val y = dragged?.y ?: remotePos?.y ?: item.y + settleOffset.y * settling
                val grow =
                    when {
                        !item.growOnPick -> 1f
                        remote -> remoteLift
                        item.id == liftedId -> lift
                        else -> 1f
                    }
                val pop = if (item.id == newObjectId) appear.value else 1f
                val objectWidth = cell * item.width * item.scaleX * grow * pop
                val objectHeight = cell * item.height * item.scaleY * grow * pop
                val center =
                    Offset(
                        screenX(x + item.width / 2f + item.offsetX),
                        screenY(y + item.height / 2f + item.offsetY),
                    )
                val corner = Offset(center.x - objectWidth / 2f, center.y - objectHeight / 2f)
                val texture = textures[item.drawable] ?: item.imagePath
                val image = texture?.let { images[it] }

                rotate(if (dragged != null) dragAngle ?: item.rotation else item.rotation, center) {
                    if (image != null) {
                        // Fit into the cell, then stretch X and Y separately
                        val ratio =
                            min(cell * item.width / image.width, cell * item.height / image.height)
                        val width = image.width * ratio * item.scaleX * grow * pop
                        val height = image.height * ratio * item.scaleY * grow * pop
                        drawImage(
                            image = image,
                            dstOffset =
                                IntOffset(
                                    (center.x - width / 2f).roundToInt(),
                                    (center.y - height / 2f).roundToInt(),
                                ),
                            dstSize = IntSize(width.roundToInt(), height.roundToInt()),
                        )
                    } else if (texture == null) {
                        drawRect(
                            color = Color.White,
                            topLeft = corner,
                            size = Size(objectWidth, objectHeight),
                        )
                    }
                    if (item.id == manualId) {
                        drawRect(
                            color = BlueColor,
                            topLeft = corner,
                            size = Size(objectWidth, objectHeight),
                            style = Stroke(3.dp.toPx()),
                        )
                    }
                }

                // The editor shows where the object really is
                if (editor && (item.offsetX != 0f || item.offsetY != 0f)) {
                    val realCenter =
                        Offset(screenX(x + item.width / 2f), screenY(y + item.height / 2f))
                    rotate(item.rotation, realCenter) {
                        drawRect(
                            color = BlueColor.copy(alpha = 0.7f),
                            topLeft =
                                Offset(
                                    realCenter.x - objectWidth / 2f,
                                    realCenter.y - objectHeight / 2f,
                                ),
                            size = Size(objectWidth, objectHeight),
                            style = Stroke(1.5.dp.toPx()),
                        )
                    }
                }
            }

            native.restoreToCount(saved)
        }

        val knobVisible =
            !editor && drag?.let { d -> project.objects.find { it.id == d.id }?.rotatable } == true
        val shift by animateFloatAsState(knobShift, tween(90), label = "KnobShift")
        AnimatedVisibility(
            visible = knobVisible,
            modifier = Modifier.align(Alignment.CenterEnd).padding(end = 16.dp),
            enter = fadeIn(tween(120)) + scaleIn(tween(120)),
            exit = fadeOut(tween(100)) + scaleOut(tween(100)),
        ) {
            Box(
                Modifier.offset { IntOffset(0, shift.roundToInt()) }
                    .size(64.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFF3A3C42)),
                contentAlignment = Alignment.Center,
            ) {
                Text("R", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

// ---------- MapleScript ----------

private class MapleContext(
    val runtime: MapleRuntime,
    val objectId: String,
)

private typealias MapleExpr = (MapleContext) -> Float

private class MapleAction(
    val target: String,
    val isProperty: Boolean,
    val op: String,
    val value: MapleExpr,
    // side 1 or 2: a p1./p2. action on visibility; name: null = this object
    val side: Int = 0,
    val name: String? = null,
    // drawable name for drawable_set
    val text: String = "",
)

private fun overlaps(a: GameObject, b: GameObject): Boolean =
    abs((a.x + a.width / 2f) - (b.x + b.width / 2f)) <
        (a.width * a.scaleX + b.width * b.scaleX) / 2f - 0.05f &&
        abs((a.y + a.height / 2f) - (b.y + b.height / 2f)) <
            (a.height * a.scaleY + b.height * b.scaleY) / 2f - 0.05f

private fun mapleName(text: String) = text.lowercase(Locale.ROOT).replace(" ", "").replace("_", "")

private class MapleBlock(val condition: MapleExpr) {
    val actions = mutableListOf<MapleAction>()
}

private class MapleProgram {
    val variables = mutableListOf<Pair<String, MapleExpr>>()
    val startActions = mutableListOf<MapleAction>()
    val blocks = mutableListOf<MapleBlock>()
    val moveEndActions = mutableListOf<MapleAction>()
    val errors = mutableListOf<String>()
}

private val mapleProperties =
    setOf(
        "layer",
        "x",
        "y",
        "rotation",
        "scale",
        "scalex",
        "scaley",
        "offsetx",
        "offsety",
        "draggable",
        "snap",
        "grow",
    )

private val mapleReserved =
    setOf(
        "var",
        "if",
        "and",
        "or",
        "not",
        "true",
        "false",
        "dragging",
        "dropped",
        "tapped",
        "start",
        "rnd",
        "layer_in",
        "drawable_set",
    )

private val mapleToken =
    Regex(
        "\\d+(?:\\.\\d+)?|[\\p{L}_][\\p{L}\\p{Nd}_]*|==|!=|!|<=|>=|\\+=|-=|\\*=|/=|[-+*/()=<>.,:]"
    )

private fun mapleTokens(line: String): List<String> {
    val tokens = mutableListOf<String>()
    var position = 0
    while (position < line.length) {
        if (line[position].isWhitespace()) {
            position++
            continue
        }
        val match = mapleToken.find(line, position)
        require(match != null && match.range.first == position) {
            "непонятный символ «${line[position]}»"
        }
        tokens.add(match.value)
        position = match.range.last + 1
    }
    return tokens
}

private fun truth(value: Boolean): Float = if (value) 1f else 0f

private class MapleParser(private val tokens: List<String>) {
    private var index = 0

    val atEnd: Boolean
        get() = index >= tokens.size

    fun accept(token: String): Boolean {
        if (tokens.getOrNull(index) != token) return false
        index++
        return true
    }

    fun expect(token: String) {
        require(accept(token)) { "ожидалось «$token»" }
    }

    fun end() {
        require(atEnd) { "лишнее в конце: «${tokens[index]}»" }
    }

    private fun next(): String {
        require(!atEnd) { "строка не закончена" }
        return tokens[index++]
    }

    fun variableName(): String {
        val name = next()
        require((name.first().isLetter() || name.first() == '_') && name !in mapleReserved) {
            "«$name» не может быть именем переменной"
        }
        return name
    }

    private fun propertyName(): String {
        var name = next()
        // scale.x and scale.y are the same as scalex and scaley
        if (name == "scale" && accept(".")) {
            val axis = next()
            require(axis == "x" || axis == "y") { "после scale. пиши x или y" }
            name += axis
        }
        require(name in mapleProperties) { "нет свойства .$name" }
        return name
    }

    // Several actions in one line are separated by commas
    fun actions(): List<MapleAction> {
        val result = mutableListOf<MapleAction>()
        do {
            val side = playerPrefix()
            if (side != 0) {
                val name = visibilityTarget()
                expect("=")
                result.add(MapleAction("visible", false, "=", expression(), side, name))
                continue
            }
            if (accept("drawable_set")) {
                expect("=")
                result.add(MapleAction("drawable", false, "=", { 0f }, text = next()))
                continue
            }
            val isProperty =
                accept(".") ||
                    (tokens.getOrNull(index) == "scale" && tokens.getOrNull(index + 1) == ".")
            val target = if (isProperty) propertyName() else variableName()
            val op = next()
            require(op in listOf("=", "+=", "-=", "*=", "/=")) { "ожидалось =, += или -=" }
            result.add(MapleAction(target, isProperty, op, expression()))
        } while (accept(","))
        end()
        return result
    }

    // "p1." or "p2." at the start; 0 if it is a regular name
    private fun playerPrefix(): Int {
        val side =
            when (tokens.getOrNull(index)) {
                "p1" -> 1
                "p2" -> 2
                else -> 0
            }
        if (side == 0 || tokens.getOrNull(index + 1) != ".") return 0
        index += 2
        return side
    }

    // After p1.: visible, objects.visible or name.visible
    private fun visibilityTarget(): String? {
        val first = next()
        if (first == "visible") return null
        expect(".")
        expect("visible")
        return first
    }

    fun expression(): MapleExpr {
        var left = andExpression()
        while (accept("or")) {
            val a = left
            val b = andExpression()
            left = { truth(a(it) != 0f || b(it) != 0f) }
        }
        return left
    }

    private fun andExpression(): MapleExpr {
        var left = notExpression()
        while (accept("and")) {
            val a = left
            val b = notExpression()
            left = { truth(a(it) != 0f && b(it) != 0f) }
        }
        return left
    }

    private fun notExpression(): MapleExpr {
        if (accept("not")) {
            val value = notExpression()
            return { truth(value(it) == 0f) }
        }
        val a = sum()
        val op = tokens.getOrNull(index)
        if (op !in listOf("==", "!=", "<", ">", "<=", ">=")) return a
        index++
        val b = sum()
        return { context ->
            val x = a(context)
            val y = b(context)
            truth(
                when (op) {
                    "==" -> abs(x - y) < 0.001f
                    "!=" -> abs(x - y) >= 0.001f
                    "<" -> x < y
                    ">" -> x > y
                    "<=" -> x <= y
                    else -> x >= y
                }
            )
        }
    }

    private fun sum(): MapleExpr {
        var left = product()
        while (true) {
            val a = left
            left =
                if (accept("+")) {
                    val b = product()
                    val result: MapleExpr = { a(it) + b(it) }
                    result
                } else if (accept("-")) {
                    val b = product()
                    val result: MapleExpr = { a(it) - b(it) }
                    result
                } else {
                    return left
                }
        }
    }

    private fun product(): MapleExpr {
        var left = unary()
        while (true) {
            val a = left
            left =
                if (accept("*")) {
                    val b = unary()
                    val result: MapleExpr = { a(it) * b(it) }
                    result
                } else if (accept("/")) {
                    val b = unary()
                    val result: MapleExpr = { context ->
                        val divider = b(context)
                        if (divider == 0f) 0f else a(context) / divider
                    }
                    result
                } else {
                    return left
                }
        }
    }

    private fun unary(): MapleExpr {
        if (accept("!")) {
            val value = unary()
            return { truth(value(it) == 0f) }
        }
        val side = playerPrefix()
        if (side != 0) {
            val name = visibilityTarget()
            return { truth(it.runtime.visible(it.objectId, side, name)) }
        }
        if (accept("-")) {
            val value = unary()
            return { -value(it) }
        }
        if (accept("(")) {
            val value = expression()
            expect(")")
            return value
        }
        if (accept(".")) {
            val name = propertyName()
            return { it.runtime.property(it.objectId, name) }
        }
        val token = next()
        val number = token.toFloatOrNull()
        if (token.first().isDigit() && number != null) return { number }
        if (token == "scale" && tokens.getOrNull(index) == ".") {
            index--
            val name = propertyName()
            return { it.runtime.property(it.objectId, name) }
        }
        return when (token) {
            "rnd" -> {
                expect("(")
                val from = expression()
                expect(",")
                val to = expression()
                expect(")")
                val result: MapleExpr = { context ->
                    val a = from(context).coerceIn(-1000000f, 1000000f)
                    val b = to(context).coerceIn(-1000000f, 1000000f)
                    val low = min(a, b)
                    val high = max(a, b)
                    // Integer bounds give an integer (both inclusive), otherwise a fraction
                    if (low == floor(low) && high == floor(high)) {
                        kotlin.random.Random.nextInt(low.toInt(), high.toInt() + 1).toFloat()
                    } else {
                        low + kotlin.random.Random.nextFloat() * (high - low)
                    }
                }
                result
            }
            "layer_in" -> {
                val op = next()
                require(op in listOf("=", "==", "!=", "<", ">", "<=", ">=")) {
                    "после layer_in нужно == и число"
                }
                val value = sum()
                val result: MapleExpr = { truth(it.runtime.layerIn(it.objectId, op, value(it))) }
                result
            }
            "true" -> { _ ->
                1f
            }
            "false" -> { _ ->
                0f
            }
            "dragging" -> { context ->
                truth(context.runtime.draggingId == context.objectId)
            }
            "dropped" -> { context ->
                truth(context.runtime.droppedId == context.objectId)
            }
            "tapped" -> { context ->
                truth(context.runtime.tappedId == context.objectId)
            }
            "start" -> { context ->
                truth(context.runtime.starting)
            }
            else -> {
                require(
                    (token.first().isLetter() || token.first() == '_') && token !in mapleReserved
                ) {
                    "неожиданное «$token»"
                }
                val result: MapleExpr = { it.runtime.globals[token] ?: 0f }
                result
            }
        }
    }
}

private fun parseMaple(source: String): MapleProgram {
    val program = MapleProgram()
    var block: MapleBlock? = null
    var afterMove = false
    var skipping = false

    source.lines().forEachIndexed { number, raw ->
        // Case does not matter: phone keyboards like to write "If" and "Var"
        val text = raw.substringBefore('#').substringBefore("//").lowercase(Locale.ROOT)
        if (text.isBlank()) return@forEachIndexed
        val indented = text.first().isWhitespace()
        if (!indented) {
            block = null
            afterMove = false
            skipping = false
        }
        if (indented && skipping) return@forEachIndexed

        var isIf = false
        try {
            val parser = MapleParser(mapleTokens(text.trim()))
            parser.accept(":")
            if (parser.accept("after")) {
                isIf = true
                require(!indented) { "after пишется без отступа" }
                parser.expect("move_ended")
                parser.expect(":")
                afterMove = true
                if (!parser.atEnd) program.moveEndActions.addAll(parser.actions())
            } else if (parser.accept("var")) {
                require(!indented) { "var пишется без отступа" }
                val name = parser.variableName()
                parser.expect("=")
                val value = parser.expression()
                parser.end()
                program.variables.add(name to value)
            } else if (parser.accept("if")) {
                isIf = true
                require(!indented) { "if внутри if нельзя, используй and" }
                val condition = parser.expression()
                parser.expect(":")
                val created = MapleBlock(condition)
                if (!parser.atEnd) created.actions.addAll(parser.actions())
                program.blocks.add(created)
                block = created
            } else {
                val actions = parser.actions()
                val current = block
                if (afterMove) program.moveEndActions.addAll(actions)
                else if (current != null) current.actions.addAll(actions)
                else program.startActions.addAll(actions)
            }
        } catch (e: IllegalArgumentException) {
            if (isIf) skipping = true
            program.errors.add("Строка ${number + 1}: ${e.message}")
        }
    }
    return program
}

private class MapleRuntime(project: GameProject) {
    var objects: List<GameObject> = project.objects
        private set

    val globals = mutableMapOf<String, Float>()
    var draggingId = ""
        private set

    var droppedId = ""
        private set

    var tappedId = ""
        private set

    var starting = false
        private set

    private val textureNames = project.drawables.map { it.name }.toSet()
    private val initialTextures = project.objects.associate { it.id to it.drawable }

    val turns: Int
        get() = globals["_turns"]?.toInt() ?: 0

    // Is there another object on top of this one with a suitable layer
    fun layerIn(id: String, op: String, value: Float): Boolean {
        val self = objects.find { it.id == id } ?: return false
        val layers =
            objects
                .filter {
                    it.id != id && !it.destroyed && it.layer >= self.layer && overlaps(self, it)
                }
                .map { it.layer.toFloat() }
        return when (op) {
            "!=" -> layers.none { it == value }
            "<" -> layers.any { it < value }
            ">" -> layers.any { it > value }
            "<=" -> layers.any { it <= value }
            ">=" -> layers.any { it >= value }
            else -> layers.any { it == value }
        }
    }

    fun rotate(id: String, angle: Float) = setProperty(id, "rotation", angle)

    private val turnBased = project.settings.multiplayer && project.settings.mode == MODE_TBS

    val turn: Int
        get() = (globals[TURN] ?: 1f).toInt()

    // How many players are at the table (offline TBS is played by two)
    var playerCount = 2
        set(value) {
            field = value.coerceAtLeast(2)
        }

    fun endMove() {
        val next = (turn % playerCount + 1).toFloat()
        programs.forEach { (id, program) -> program.moveEndActions.forEach { apply(id, it) } }
        globals[TURN] = next
        globals["_turns"] = (turns + 1).toFloat()
        evaluate()
    }

    fun visible(id: String, side: Int, name: String?): Boolean {
        val item =
            if (name == null || name == "objects") objects.find { it.id == id }
            else objects.find { mapleName(it.name) == mapleName(name) }
        return if (side == 1) item?.p1Visible == true else item?.p2Visible == true
    }

    private val programs = project.objects.map { it.id to parseMaple(it.script) }
    private val wasTrue = mutableSetOf<String>()

    fun start() {
        if (turnBased) globals[TURN] = 1f
        programs.forEach { (id, program) ->
            program.variables.forEach { (name, value) ->
                if (name !in globals) globals[name] = value(MapleContext(this, id))
            }
        }
        programs.forEach { (id, program) -> program.startActions.forEach { apply(id, it) } }
        starting = true
        evaluate()
        starting = false
        evaluate()
    }

    fun dragStart(id: String) {
        draggingId = id
        evaluate()
    }

    fun drop(id: String, x: Float, y: Float) {
        objects = objects.map {
            if (it.id == id) {
                it.copy(x = x, y = y, layer = (it.layer + it.layerStep).coerceIn(-999, 999))
            } else {
                it
            }
        }
        destroyUnder(id)
        draggingId = ""
        droppedId = id
        evaluate()
        droppedId = ""
        evaluate()
    }

    private fun destroyUnder(id: String) {
        val top = objects.find { it.id == id } ?: return
        if (!top.destroyer || top.destroyed) return
        val keep =
            top.destroyExcept
                .split(',')
                .map { mapleName(it.trim()) }
                .filter { it.isNotEmpty() }
                .toSet()
        objects = objects.map { other ->
            // Neighbour cells do not count: a real overlap is required
            if (other.id != id && overlaps(top, other) && mapleName(other.name) !in keep) {
                other.copy(destroyed = true)
            } else {
                other
            }
        }
    }

    fun tap(id: String) {
        tappedId = id
        evaluate()
        tappedId = ""
        evaluate()
    }

    // A friend's changes: applied without running the actions again
    fun applyRemote(changed: Map<String, GameObject>, variables: Map<String, Float>) {
        objects = objects.map { changed[it.id] ?: it }
        globals.putAll(variables)
        programs.forEach { (id, program) ->
            program.blocks.forEachIndexed { index, block ->
                if (block.condition(MapleContext(this, id)) != 0f) wasTrue.add("$id#$index")
                else wasTrue.remove("$id#$index")
            }
        }
    }

    // An if block fires once, at the moment its condition becomes true
    private fun evaluate() {
        var passes = 0
        do {
            var fired = false
            programs.forEach { (id, program) ->
                program.blocks.forEachIndexed { index, block ->
                    val key = "$id#$index"
                    if (block.condition(MapleContext(this, id)) != 0f) {
                        if (wasTrue.add(key)) {
                            block.actions.forEach { apply(id, it) }
                            fired = true
                        }
                    } else {
                        wasTrue.remove(key)
                    }
                }
            }
            passes++
        } while (fired && passes < 20)
    }

    private fun apply(id: String, action: MapleAction) {
        if (action.target == "drawable" && action.text.isNotEmpty()) {
            val name =
                when (action.text) {
                    "default",
                    "none" -> initialTextures[id] ?: ""
                    in textureNames -> action.text
                    else -> return
                }
            objects = objects.map { if (it.id == id) it.copy(drawable = name) else it }
            return
        }
        if (action.side != 0) {
            val targets = objects.filter {
                when (action.name) {
                    null -> it.id == id
                    "objects" -> true
                    else -> mapleName(it.name) == mapleName(action.name)
                }
            }
            targets.forEach { target ->
                // The expression is evaluated per object, so ! toggles each one
                val show = action.value(MapleContext(this, target.id)) != 0f
                objects = objects.map {
                    if (it.id != target.id) it
                    else if (action.side == 1) it.copy(p1Visible = show)
                    else it.copy(p2Visible = show)
                }
            }
            return
        }
        val value = action.value(MapleContext(this, id))
        val old =
            if (action.isProperty) property(id, action.target) else globals[action.target] ?: 0f
        val result =
            when (action.op) {
                "+=" -> old + value
                "-=" -> old - value
                "*=" -> old * value
                "/=" -> if (value == 0f) 0f else old / value
                else -> value
            }
        if (!result.isFinite()) return
        if (action.isProperty) setProperty(id, action.target, result)
        else globals[action.target] = result
    }

    fun property(id: String, name: String): Float {
        val item = objects.find { it.id == id } ?: return 0f
        return when (name) {
            "layer" -> item.layer.toFloat()
            "x" -> item.x
            "y" -> item.y
            "rotation" -> item.rotation
            "scale",
            "scalex" -> item.scaleX
            "scaley" -> item.scaleY
            "offsetx" -> item.offsetX
            "offsety" -> item.offsetY
            "draggable" -> truth(item.draggable)
            "snap" -> truth(item.snapToGrid)
            "grow" -> truth(item.growOnPick)
            else -> 0f
        }
    }

    private fun setProperty(id: String, name: String, value: Float) {
        val size = value.coerceIn(0.1f, 100f)
        val place = value.coerceIn(-100000f, 100000f)
        objects = objects.map { item ->
            if (item.id != id) {
                item
            } else {
                when (name) {
                    "layer" -> item.copy(layer = value.coerceIn(-999f, 999f).roundToInt())
                    "x" -> item.copy(x = place)
                    "y" -> item.copy(y = place)
                    "rotation" -> item.copy(rotation = value % 360f)
                    "scale" -> item.copy(scaleX = size, scaleY = size)
                    "scalex" -> item.copy(scaleX = size)
                    "scaley" -> item.copy(scaleY = size)
                    "offsetx" -> item.copy(offsetX = place)
                    "offsety" -> item.copy(offsetY = place)
                    "draggable" -> item.copy(draggable = value != 0f)
                    "snap" -> item.copy(snapToGrid = value != 0f)
                    "grow" -> item.copy(growOnPick = value != 0f)
                    else -> item
                }
            }
        }
    }
}

private val mapleHelp =
    """
    ОСНОВЫ
    var kfl = 0
      глобальная переменная, видна всем объектам.
      Без точки с запятой. Регистр не важен.

    СХЕМА
    if условие:
        действие
        действие

    или в одну строку:
    if условие: действие, действие

    Блок if срабатывает ОДИН раз, когда условие
    стало истинным. Чтобы сработал снова, условие
    должно сначала стать ложным.

    СОБЫТИЯ ЭТОГО ОБЪЕКТА
    dragging  тащат (нужно «Можно перетаскивать»)
    dropped   отпустили после перетаскивания
    tapped    нажали
    start     игра запустилась

    СВОЙСТВА ЭТОГО ОБЪЕКТА
    .layer .x .y .rotation
    .scale .scalex .scaley
    .offsetx .offsety
    .draggable .snap .grow (true / false)

    ДЕЙСТВИЯ
    =  +=  -=  *=  /=

    СРАВНЕНИЯ И ЛОГИКА
    ==  !=  <  >  <=  >=
    and  or  not  ( )
    Математика: +  -  *  /

    КОММЕНТАРИЙ
    # текст

    ПРИМЕР: первая фигура
    var kfl = 0
    if dragging:
        kfl += 1
        .layer = 2

    ПРИМЕР: другая фигура
    if kfl == 1: .layer = 0

    МУЛЬТИПЛЕЕР: ИГРОКИ
    p1  кто первым начал поиск (офлайн: первый ход)
    p2  кто зашёл (офлайн: второй ход)
    turn  чей сейчас ход, 1 или 2 (только TBS)

    after move_ended:  после кнопки End Move
    p1.visible            этот объект
    p1.objects.visible    все объекты
    p1.king.visible       объект с именем King
                          (Object 17 пиши object17)
    !  то же, что not

    ПРИМЕР: менять видимость каждый ход
    after move_ended: p1.objects.visible = !p1.objects.visible
    (напиши это только в ОДНОМ объекте, иначе
    переключится несколько раз)

    ПРИМЕР: видно только ходящему
    after move_ended:
        p1.visible = !p1.visible
        p2.visible = !p2.visible

    ПРИМЕР: по номеру хода
    if turn == 2: p1.visible = false
    if turn == 1: p1.visible = true

    DRAWABLE (картинки из библиотеки, кнопка с кругом)
    drawable_set = erety     сменить текстуру
    drawable_set = default   вернуть исходную
    Имя пишется без расширения (.png/.svg).

    LAYER_IN: что лежит поверх этого объекта
    layer_in == 19   сверху есть объект со слоем 19
    («сверху» = перекрывает, и слой не ниже моего)
    Можно ещё != < > <= >=

    if layer_in == 19: drawable_set = erety, scale.x=1.5, scale.y=1.7
    if layer_in != 19: drawable_set = default, .scale = 1

    scale.x и scale.y = то же, что .scalex .scaley

    СЛУЧАЙНОЕ ЧИСЛО
    rnd(от, до)   целые границы дают целое число,
    дробные (rnd(0.5, 1.5)) дают дробное
    if dragging: .rotation = rnd(0, 360)
    Значение ПРИСВАИВАЕТСЯ. Чтобы прибавить: +=
    В онлайне rnd вне событий (при старте) может
    дать разные числа на двух телефонах.

    ПОВОРОТ ПАЛЬЦЕМ (Rules → Можно поворачивать)
    В игре тащи фигуру, вторым пальцем тяни
    квадрат R: вниз по часовой, вверх против.

    ANCHOR (Rules): какая точка фигуры липнет
    к клетке: центр, низ, верх, слева, справа.

    КАМЕРА В TBS: настройки проекта → режим TBS →
    поворот при смене хода (по умолчанию 180°).

    Скрипты работают только в Play.
    """
        .trimIndent()

private data class DeviceInfo(val id: String, val model: String)

private fun deviceInfo(context: Context): DeviceInfo {
    val androidId =
        android.provider.Settings.Secure.getString(
            context.contentResolver,
            android.provider.Settings.Secure.ANDROID_ID,
        )
    if (androidId.isNullOrBlank()) throw IOException("Не удалось определить устройство")
    // The identifier itself is not sent, only its hash
    val hash =
        MessageDigest.getInstance("SHA-256")
            .digest(androidId.toByteArray(StandardCharsets.UTF_8))
            .joinToString("") { "%02x".format(it) }
    val model =
        "${android.os.Build.MANUFACTURER} ${android.os.Build.MODEL}, Android ${android.os.Build.VERSION.RELEASE}"
    return DeviceInfo(hash, model)
}

// ---------- Player ----------

// A room for any number of players. Each one writes only their own file, so nobody overwrites anybody
private class Room(
    val id: String,
    val me: String,
    val players: List<String>,
    val session: String,
    val project: GameProject,
    val ownState: JSONObject?,
    val number: Int,
    // true = two players connected directly over Bluetooth, no server
    val ble: Boolean = false,
) {
    // Everyone except me
    val others: List<String>
        get() = players.filter { it != me }
}

// Changes are ordered by a counter, not by clocks: phone time may differ
private class Stamp(val clock: Long, val by: String) {
    fun newerThan(other: Stamp?): Boolean =
        other == null || clock > other.clock || (clock == other.clock && by > other.by)
}

private class RoomSync(private val room: Room, private val runtime: MapleRuntime) {
    private var clock = 0L
    private var beat = 0L
    private val stamps = mutableMapOf<String, Stamp>()
    private val mine = mutableMapOf<String, JSONObject>()
    private var objects = runtime.objects.associateBy { it.id }
    private var variables = runtime.globals.toMap()
    private val instance = UUID.randomUUID().toString()

    // Grow on changes, to know when it is time to write to the server
    var stateVersion = 0L
        private set

    var liveVersion = 0L
        private set

    var live: DragState? = null
        set(value) {
            field = value
            liveVersion++
        }

    private fun snapshot() {
        objects = runtime.objects.associateBy { it.id }
        variables = runtime.globals.toMap()
    }

    // Remember what changed after my action
    fun record() {
        runtime.objects.forEach {
            if (objects[it.id] != it) put("o:${it.id}", state(it))
        }
        runtime.globals.forEach { (name, value) ->
            if (variables[name] != value) {
                put("v:$name", JSONObject().put("value", value.toDouble()))
            }
        }
        snapshot()
    }

    private fun put(key: String, value: JSONObject) {
        clock++
        stamps[key] = Stamp(clock, room.me)
        mine[key] = value.put("clock", clock).put("by", room.me)
        stateVersion++
    }

    fun toJson(): JSONObject {
        beat++
        val changes = JSONObject()
        mine.forEach { (key, value) -> changes.put(key, value) }
        val json =
            JSONObject()
                .put("session", room.session)
                .put("inst", instance)
                .put("beat", beat)
                .put("who", room.me)
                .put("num", room.number)
                .put("turn", runtime.turn)
                .put("changes", changes)
        live?.let {
            json.put(
                "live",
                JSONObject().put("id", it.id).put("x", it.x.toDouble()).put("y", it.y.toDouble()),
            )
        }
        return json
    }

    // own = true when restoring our own moves after rejoining
    fun merge(json: JSONObject, own: Boolean = false): Boolean {
        if (json.optString("session") != room.session) return false
        val changes = json.optJSONObject("changes") ?: return false
        val newObjects = mutableMapOf<String, GameObject>()
        val newVariables = mutableMapOf<String, Float>()
        for (key in changes.keys()) {
            val value = changes.getJSONObject(key)
            val stamp = Stamp(value.getLong("clock"), value.getString("by"))
            clock = max(clock, stamp.clock)
            if (!stamp.newerThan(stamps[key])) continue
            stamps[key] = stamp
            if (own) mine[key] = value
            val name = key.substring(2)
            if (key.startsWith("o:")) {
                runtime.objects.find { it.id == name }?.let { newObjects[name] = apply(it, value) }
            } else {
                newVariables[name] = value.getDouble("value").toFloat()
            }
        }
        if (newObjects.isEmpty() && newVariables.isEmpty()) return false
        runtime.applyRemote(newObjects, newVariables)
        snapshot()
        return true
    }

    private fun state(item: GameObject): JSONObject =
        JSONObject()
            .put("x", item.x.toDouble())
            .put("y", item.y.toDouble())
            .put("layer", item.layer)
            .put("rot", item.rotation.toDouble())
            .put("sx", item.scaleX.toDouble())
            .put("sy", item.scaleY.toDouble())
            .put("ox", item.offsetX.toDouble())
            .put("oy", item.offsetY.toDouble())
            .put("drag", item.draggable)
            .put("snap", item.snapToGrid)
            .put("grow", item.growOnPick)
            .put("dead", item.destroyed)
            .put("p1", item.p1Visible)
            .put("p2", item.p2Visible)
            .put("tex", item.drawable)

    private fun apply(item: GameObject, json: JSONObject): GameObject =
        item.copy(
            x = json.getDouble("x").toFloat(),
            y = json.getDouble("y").toFloat(),
            layer = json.getInt("layer"),
            rotation = json.getDouble("rot").toFloat(),
            scaleX = json.getDouble("sx").toFloat(),
            scaleY = json.getDouble("sy").toFloat(),
            offsetX = json.getDouble("ox").toFloat(),
            offsetY = json.getDouble("oy").toFloat(),
            draggable = json.getBoolean("drag"),
            snapToGrid = json.getBoolean("snap"),
            growOnPick = json.getBoolean("grow"),
            destroyed = json.optBoolean("dead", item.destroyed),
            p1Visible = json.optBoolean("p1", item.p1Visible),
            p2Visible = json.optBoolean("p2", item.p2Visible),
            drawable = json.optString("tex", item.drawable),
        )
}

// Direct exchange over Wi-Fi (UDP): phones send state to each other without a server
private class LanLink {
    private val socket = DatagramSocket().apply { soTimeout = 120 }
    private val peers = java.util.concurrent.ConcurrentHashMap<InetSocketAddress, Boolean>()
    val port: Int = socket.localPort

    fun addPeer(address: InetSocketAddress) {
        if (peers.size < 64) peers[address] = true
    }

    fun send(json: String) {
        val output = java.io.ByteArrayOutputStream()
        java.util.zip.GZIPOutputStream(output).use {
            it.write(json.toByteArray(StandardCharsets.UTF_8))
        }
        val bytes = output.toByteArray()
        if (bytes.size > 64000) return
        peers.keys.forEach {
            try {
                socket.send(DatagramPacket(bytes, bytes.size, it))
            } catch (_: Exception) {
                // The address may belong to another network, then the server helps out
            }
        }
    }

    fun receive(): Pair<String, InetSocketAddress>? {
        val packet = DatagramPacket(ByteArray(65507), 65507)
        return try {
            socket.receive(packet)
            val text =
                java.util.zip
                    .GZIPInputStream(java.io.ByteArrayInputStream(packet.data, 0, packet.length))
                    .use { String(it.readBytes(), StandardCharsets.UTF_8) }
            text to InetSocketAddress(packet.address, packet.port)
        } catch (_: SocketTimeoutException) {
            null
        } catch (_: IOException) {
            null
        }
    }

    fun close() = socket.close()

    val isClosed: Boolean
        get() = socket.isClosed
}

private fun localAddresses(): List<String> =
    try {
        java.util.Collections.list(NetworkInterface.getNetworkInterfaces())
            .filter { it.isUp && !it.isLoopback }
            .flatMap { java.util.Collections.list(it.inetAddresses) }
            .filterIsInstance<Inet4Address>()
            .mapNotNull { it.hostAddress }
    } catch (_: Exception) {
        emptyList()
    }

// Join the room of the first listed friend if it is alive, otherwise create our own.
// Several nicks can be given at once, the room will gather all of them.
private suspend fun joinRoom(
    url: String,
    credentials: S3Credentials,
    me: String,
    friends: List<String>,
    project: GameProject,
    cacheDir: File,
    forceNew: Boolean = false,
): Room =
    withContext(Dispatchers.IO) {
        var id = "room-${friends.firstOrNull() ?: me}"
        var existing: Triple<String, GameProject, List<String>>? =
            MeeplyS3.downloadRoom(url, credentials, id, cacheDir)
        var hostOnline = false
        val host = friends.firstOrNull() ?: me
        val first = existing?.let { MeeplyS3.readPlayer(url, credentials, id, host) }
        if (existing != null && first != null) {
            // The host file must keep updating, otherwise the room is dead
            delay(2500)
            val second = MeeplyS3.readPlayer(url, credentials, id, host)
            hostOnline =
                second != null &&
                    second.optString("session") == existing!!.first &&
                    second.optLong("beat") != first.optLong("beat")
        }
        if (!hostOnline || forceNew) {
            id = "room-$me"
            val session = MeeplyS3.createRoom(url, credentials, id, project, me, friends)
            existing = Triple(session, project, (listOf(me) + friends).distinct())
        }
        val (session, game, players) = existing!!
        val all = (players + me + friends).distinct()
        if (all != players) {
            MeeplyS3.updateRoomPlayers(url, credentials, id, all)
        }
        val own = MeeplyS3.readPlayer(url, credentials, id, me)
        val number = (all.indexOf(me) + 1).let { if (it > 0) it else 1 }
        Room(id, me, all, session, game, own, number)
    }

@Composable
private fun PlayerScreen(
    project: GameProject,
    autoJoin: String?,
    bleJoin: BluetoothOffer?,
    onExit: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val preferences = remember { context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE) }
    val url = preferences.getString(PREF_SERVER_URL, DEFAULT_SERVER_URL) ?: DEFAULT_SERVER_URL
    val me = preferences.getString(PREF_USER, null)
    val credentials = remember { S3Credentials(S3_ACCESS_KEY, S3_SECRET_KEY) }

    var room by remember(project.id) { mutableStateOf<Room?>(null) }
    var showPanel by remember { mutableStateOf(false) }
    var showMenu by remember { mutableStateOf(false) }
    var halfTurns by rememberSaveable { mutableStateOf(0) }
    val cameraAngle by
        animateFloatAsState(
            targetValue = halfTurns * 180f,
            animationSpec = tween(500),
            label = "CameraTurn",
        )
    var friendName by rememberSaveable { mutableStateOf("") }
    var status by remember { mutableStateOf("") }
    var joining by remember { mutableStateOf(false) }

    val game = room?.project ?: project
    val gameKey = room?.session ?: project.id

    // The game runs on a copy: dragging and scripts do not damage the project
    val runtime =
        remember(gameKey) {
            MapleRuntime(game).also {
                it.playerCount = room?.players?.size ?: 2
                it.start()
            }
        }
    val sync =
        remember(gameKey) {
            room?.let { current ->
                RoomSync(current, runtime).also { created ->
                    current.ownState?.let { created.merge(it, own = true) }
                }
            }
        }
    // Declared after sync, to show restored moves right away
    var running by remember(gameKey) { mutableStateOf(game.copy(objects = runtime.objects)) }
    var turn by remember(gameKey) { mutableStateOf(runtime.turn) }
    val fast = game.settings.mode == MODE_FAST
    val turnBased = game.settings.multiplayer && game.settings.mode == MODE_TBS

    // Who drags what: friend nick -> piece (several friends means several pieces at once)
    var remoteLive by remember(gameKey) { mutableStateOf<Map<String, DragState>>(emptyMap()) }
    val signal = remember(gameKey) { Channel<Unit>(Channel.CONFLATED) }
    val lan =
        remember(gameKey) {
            room?.takeIf { !it.ble }?.let {
                try {
                    LanLink()
                } catch (_: Exception) {
                    null
                }
            }
        }
    DisposableEffect(lan) { onDispose { lan?.close() } }
    // Tell the friend when we leave a Bluetooth match
    DisposableEffect(gameKey) {
        val current = room
        onDispose { if (current?.ble == true) BluetoothLink.leave(current.session) }
    }

    fun refresh() {
        sync?.record()
        running = running.copy(objects = runtime.objects)
        turn = runtime.turn
        signal.trySend(Unit)
    }

    BackHandler(onBack = onExit)

    // Exchange: instantly directly (UDP), the server keeps the match and helps without a direct link.
    // Everything is concurrent: sending, receiving, server writes and reads are separate coroutines
    LaunchedEffect(sync) {
        val current = room ?: return@LaunchedEffect
        val link = sync ?: return@LaunchedEffect
        val tbs = game.settings.multiplayer && game.settings.mode == MODE_TBS
        val instances = mutableMapOf<String, String>()
        val lastBeat = mutableMapOf<String, Long>()
        val lastSeen = mutableMapOf<String, Long>()
        var lastDirect = 0L
        var failure = ""
        // TBS: other players' moves are buffered here and shown only after their End Move
        val pending = mutableMapOf<String, JSONObject>()
        val addresses = withContext(Dispatchers.IO) { localAddresses() }

        fun now() = android.os.SystemClock.elapsedRealtime()
        fun direct() = lastDirect > 0L && now() - lastDirect < 1500

        // Everything that came from somebody in the room, by any route
        fun receive(other: JSONObject, from: String): Boolean {
            if (other.optString("session") != current.session) return false
            val fromNum = other.optInt("num")
            if (tbs && fromNum > 0 && other.optInt("turn", -1) == fromNum) {
                // The sender's turn is still going: do not show the movements, buffer them
                pending[from] = other
                return true
            }
            var changed = false
            // Turn finished: apply the buffered packet, then the fresh state
            pending.remove(from)?.let { buffered -> if (link.merge(buffered)) changed = true }
            if (link.merge(other)) changed = true
            if (changed) {
                running = running.copy(objects = runtime.objects)
                turn = runtime.turn
            }
            val instance = other.optString("inst")
            if (instance.isNotEmpty() && instances[from] != instance) {
                instances[from] = instance
                lastBeat[from] = -1L
            }
            val beat = other.optLong("beat")
            if (beat > (lastBeat[from] ?: -1L)) {
                lastBeat[from] = beat
                lastSeen[from] = now()
                if (!tbs) {
                    val live =
                        other.optJSONObject("live")?.let {
                            DragState(
                                it.getString("id"),
                                it.getDouble("x").toFloat(),
                                it.getDouble("y").toFloat(),
                            )
                        }
                    remoteLive =
                        if (live == null) {
                            remoteLive - from
                        } else {
                            remoteLive + (from to live)
                        }
                }
            }
            return true
        }

        if (current.ble) {
            val friend = current.others.firstOrNull() ?: return@LaunchedEffect
            launch {
                while (true) {
                    withTimeoutOrNull(if (fast) 30L else 150L) { signal.receive() }
                    val data = link.toJson()
                    withContext(Dispatchers.IO) { BluetoothLink.sendState(data) }
                }
            }
            launch {
                while (true) {
                    receive(BluetoothLink.states.receive(), friend)
                }
            }
            while (true) {
                val silence = now() - (lastSeen[friend] ?: 0L)
                if (silence > 1500) remoteLive = remoteLive - friend
                status =
                    when {
                        BluetoothLink.left == current.session -> "$friend вышел из игры"
                        BluetoothLink.peer != friend -> "Ждём: $friend (offline)"
                        silence < 6000 -> "Bluetooth: $friend (ble)"
                        else -> "Ждём: $friend (ble)"
                    }
                delay(300)
            }
        }

        // Direct send: immediately on change and without pauses, to avoid losing packets
        launch {
            while (lan != null) {
                withTimeoutOrNull(if (fast) 15 else 200) { signal.receive() }
                val text = link.toJson().toString()
                withContext(Dispatchers.IO) { lan.send(text) }
            }
        }

        // Direct receive
        launch {
            while (lan != null && !lan.isClosed) {
                val packet = withContext(Dispatchers.IO) { lan.receive() } ?: continue
                try {
                    val sender = JSONObject(packet.first)
                    if (receive(sender, sender.optString("who", "lan"))) {
                        lastDirect = now()
                        lan.addPeer(packet.second)
                    }
                } catch (_: org.json.JSONException) {
                    // Foreign or broken packet
                }
            }
        }

        // Write to the server
        launch {
            var writtenState = -1L
            var writtenLive = -1L
            var writtenAt = 0L
            while (true) {
                val stateChanged = link.stateVersion != writtenState
                val liveChanged = !direct() && link.liveVersion != writtenLive
                val gap = now() - writtenAt
                if (
                    liveChanged ||
                        (stateChanged && (!direct() || gap > (if (fast) 60 else 400))) ||
                        gap > 1200
                ) {
                    writtenState = link.stateVersion
                    writtenLive = link.liveVersion
                    writtenAt = now()
                    val json = link.toJson()
                    if (lan != null) {
                        json.put("addr", org.json.JSONArray(addresses)).put("port", lan.port)
                    }
                    try {
                        withContext(Dispatchers.IO) {
                            MeeplyS3.writePlayer(url, credentials, current.id, current.me, json)
                        }
                        failure = ""
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        failure = e.message ?: "Нет связи с сервером"
                    }
                }
                delay(if (fast) 4 else 35)
            }
        }

        // Read from the server: files of all other players, the fallback channel
        var checkedRoomAt = 0L
        while (true) {
            try {
                val packets =
                    current.others.map { other ->
                        async(Dispatchers.IO) {
                            other to MeeplyS3.readPlayer(url, credentials, current.id, other)
                        }
                    }
                packets.forEach { deferred ->
                    val (other, packet) = deferred.await()
                    if (packet != null && receive(packet, other)) {
                        val port = packet.optInt("port")
                        val list = packet.optJSONArray("addr")
                        if (port in 1..65535 && list != null) {
                            for (i in 0 until list.length()) {
                                lan?.addPeer(InetSocketAddress(list.getString(i), port))
                            }
                        }
                    }
                }

                // If the room was recreated, move to the new one
                if (now() - checkedRoomAt > 2000) {
                    checkedRoomAt = now()
                    val next =
                        withContext(Dispatchers.IO) {
                            val session = MeeplyS3.roomSession(url, credentials, current.id)
                            if (session != null && session != current.session) {
                                MeeplyS3.downloadRoom(
                                    url,
                                    credentials,
                                    current.id,
                                    context.cacheDir,
                                )
                            } else {
                                null
                            }
                        }
                    if (next != null) {
                        room =
                            Room(
                                current.id,
                                current.me,
                                next.third,
                                next.first,
                                next.second,
                                null,
                                (next.third.indexOf(current.me) + 1).let { if (it > 0) it else 1 },
                            )
                    }
                }

                // Remove the "ghosts" of those who went silent
                current.others.forEach { other ->
                    if (now() - (lastSeen[other] ?: 0L) > 1500) {
                        remoteLive = remoteLive - other
                    }
                }
                val online = current.others.filter { now() - (lastSeen[it] ?: 0L) < 6000 }
                status =
                    when {
                        failure.isNotEmpty() && !direct() -> failure
                        online.isEmpty() -> "Ждём: " + current.others.joinToString(", ")
                        direct() -> "Напрямую: " + online.joinToString(", ")
                        else -> "Через сервер: " + online.joinToString(", ")
                    }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                status = e.message ?: "Нет связи с сервером"
            }
            delay(
                if (direct()) {
                    if (fast) 300 else 800
                } else {
                    if (fast) 8 else 60
                }
            )
        }
    }

    // Bluetooth match: accept the friend's offer, or send them our game
    fun joinBluetooth(nick: String, friend: String) {
        val offer = BluetoothLink.offer
        if (offer != null && offer.from == friend) {
            BluetoothLink.offer = null
            room =
                Room("ble", nick, listOf(friend, nick), offer.session, offer.project, null, 2, true)
            showPanel = false
            return
        }
        joining = true
        status = "Отправляю игру по Bluetooth..."
        scope.launch {
            try {
                val session = UUID.randomUUID().toString()
                val current = game
                withContext(Dispatchers.IO) { BluetoothLink.offerGame(current, session) }
                room = Room("ble", nick, listOf(nick, friend), session, current, null, 1, true)
                showPanel = false
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                status = e.message ?: "Не удалось подключиться по Bluetooth"
            } finally {
                joining = false
            }
        }
    }

    fun join(invite: Boolean = false) {
        // Several nicks can be given at once: separated by space, comma or semicolon
        val friends =
            friendName
                .split(Regex("[\\s,;]+"))
                .map { it.trim().lowercase(Locale.ROOT) }
                .filter { it.isNotEmpty() }
                .distinct()
        if (me == null) {
            status = "Сначала войди в аккаунт"
            return
        }
        if (
            friends.isEmpty() || friends.any { !it.matches(Regex("[a-z0-9_.-]{3,24}")) || it == me }
        ) {
            status = "Введи ники друзей (через пробел или запятую)"
            return
        }
        // The friend is connected over Bluetooth: it is chosen automatically
        val nearby = friends.singleOrNull()
        if (nearby != null && nearby == BluetoothLink.peer) {
            joinBluetooth(me, nearby)
            return
        }
        if (!isOnline(context)) {
            status = "Нет интернета. Для игры по Bluetooth сопряги телефоны в настройках"
            return
        }
        joining = true
        status = "Подключаюсь..."
        scope.launch {
            try {
                val joined =
                    joinRoom(
                        url,
                        credentials,
                        me,
                        friends,
                        project,
                        context.cacheDir,
                        forceNew = invite,
                    )
                room = joined
                if (invite) {
                    withContext(Dispatchers.IO) {
                        friends.forEach { Social.invite(url, credentials, me, it, project.name) }
                    }
                    Toast.makeText(context, "Приглашения отправлены", Toast.LENGTH_SHORT).show()
                }
                showPanel = false
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                status = e.message ?: "Не удалось подключиться"
            } finally {
                joining = false
            }
        }
    }

    LaunchedEffect(autoJoin) {
        if (autoJoin != null) {
            friendName = autoJoin
            join()
        }
    }

    LaunchedEffect(bleJoin) {
        if (bleJoin != null && me != null) {
            room =
                Room(
                    "ble",
                    me,
                    listOf(bleJoin.from, me),
                    bleJoin.session,
                    bleJoin.project,
                    null,
                    2,
                    true,
                )
        }
    }

    var friends by remember {
        mutableStateOf(me?.let { FriendCache.load(context, it) }.orEmpty())
    }
    var onlineFriends by remember { mutableStateOf(emptySet<String>()) }
    var showFriends by remember { mutableStateOf(false) }
    val bluetoothPermission =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
            BluetoothLink.allowed = it
        }
    LaunchedEffect(showFriends) {
        while (showFriends && me != null) {
            if (isOnline(context)) {
                try {
                    val (list, present) =
                        withContext(Dispatchers.IO) {
                            val list = Social.friends(url, credentials, me)
                            list to MeeplyS3.onlineUsers(url, credentials, list)
                        }
                    friends = list
                    onlineFriends = present
                    FriendCache.save(context, me, list)
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    status = e.message ?: "Нет связи с сервером"
                }
            } else {
                onlineFriends = emptySet()
            }
            delay(5000)
        }
    }

    // Whose eyes we look with: online it is my number. Offline (hot-seat) everything is visible,
    // otherwise objects would "blink" when the turn changes
    val viewer = room?.number ?: 1
    val myTurn = !turnBased || room == null || room?.number == turn
    val shown =
        running.copy(
            objects =
                running.objects.filter {
                    !it.destroyed &&
                        (!game.settings.multiplayer ||
                            room == null && (it.p1Visible || it.p2Visible) ||
                            room != null && (if (viewer == 1) it.p1Visible else it.p2Visible))
                }
        )

    val turnSpin by
        animateFloatAsState(
            targetValue =
                if (turnBased && game.settings.turnRotate) runtime.turns * game.settings.turnAngle
                else 0f,
            animationSpec = tween(500),
            label = "TurnSpin",
        )

    Box(Modifier.fillMaxSize()) {
        key(gameKey) {
            GameScene(
                project = shown,
                locked = !myTurn,
                editor = false,
                cameraAngle = cameraAngle + turnSpin,
                onRotated = { id, angle -> runtime.rotate(id, angle) },
                remoteLive = remoteLive.values.toList(),
                onDragMove = {
                    sync?.live = it
                    signal.trySend(Unit)
                },
                onMoved = { id, x, y ->
                    runtime.drop(id, x, y)
                    refresh()
                },
                onDragStart = {
                    runtime.dragStart(it)
                    refresh()
                },
                onTap = {
                    runtime.tap(it)
                    refresh()
                },
            )
        }
        ExitButton(modifier = Modifier.align(Alignment.TopStart).padding(16.dp), onClick = onExit)

        SquareButton(
            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp),
            onClick = { showMenu = !showMenu },
        ) {
            Canvas(Modifier.size(22.dp)) {
                for (i in -1..1) {
                    drawCircle(
                        color = Color.White,
                        radius = 2.5.dp.toPx(),
                        center = Offset(size.width / 2f + i * 8.dp.toPx(), size.height / 2f),
                    )
                }
            }
        }
        AnimatedVisibility(
            visible = showMenu,
            modifier = Modifier.align(Alignment.BottomEnd).padding(end = 16.dp, bottom = 72.dp),
            enter = fadeIn(tween(160)) + scaleIn(tween(160), initialScale = 0.8f),
            exit = fadeOut(tween(120)) + scaleOut(tween(120), targetScale = 0.8f),
        ) {
            SquareButton(
                onClick = {
                    halfTurns++
                    showMenu = false
                }
            ) {
                Text("180°", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
        }

        if (turnBased) {
            ActionButton(
                text = if (myTurn) "End Move (p$turn)" else "Ход: p$turn",
                modifier =
                    Modifier.align(Alignment.BottomEnd)
                        .padding(end = 72.dp, bottom = 16.dp)
                        .width(130.dp)
                        .height(46.dp),
                background = BlueColor,
                textColor = Color.White,
                enabled = myTurn,
            ) {
                runtime.endMove()
                refresh()
            }
            Text(
                text = "Ход: p$turn из ${room?.players?.size ?: 2}",
                modifier = Modifier.align(Alignment.BottomStart).padding(16.dp),
                color = Color.White,
                fontSize = 13.sp,
            )
        }

        if (project.settings.multiplayer || game.settings.multiplayer) {
            SquareButton(
                modifier = Modifier.align(Alignment.TopEnd).padding(16.dp),
                onClick = { showPanel = !showPanel },
            ) {
                Text("2P", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }

            AnimatedVisibility(
                visible = showPanel,
                modifier = Modifier.align(Alignment.TopCenter).padding(top = 76.dp),
                enter = fadeIn(tween(180)) + scaleIn(tween(180), initialScale = 0.94f),
                exit = fadeOut(tween(150)) + scaleOut(tween(150), targetScale = 0.96f),
            ) {
                MeeplyPanel {
                    PanelHeader("Multiplayer") { showPanel = false }
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = friendName,
                        onValueChange = { friendName = it.lowercase(Locale.ROOT) },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Ники друзей (через пробел)") },
                        singleLine = true,
                    )
                    Spacer(Modifier.height(10.dp))
                    ActionButton(
                        text = "Присоединиться",
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        background = BlueColor,
                        textColor = Color.White,
                        enabled = !joining,
                        isLoading = joining,
                    ) {
                        join()
                    }
                    val peer = BluetoothLink.peer
                    if (me != null && peer != null) {
                        MenuButton(
                            "Играть с $peer (ble)",
                            BlueColor,
                            Color.White,
                            enabled = !joining,
                        ) {
                            friendName = peer
                            join()
                        }
                    } else if (me != null && !BluetoothLink.allowed && Build.VERSION.SDK_INT >= 31) {
                        MenuButton("Разрешить Bluetooth") {
                            bluetoothPermission.launch(Manifest.permission.BLUETOOTH_CONNECT)
                        }
                    } else if (me != null) {
                        MenuButton("Настройки Bluetooth") {
                            context.startActivity(
                                Intent(android.provider.Settings.ACTION_BLUETOOTH_SETTINGS)
                            )
                        }
                    }
                    BluetoothLink.receiving?.let {
                        Spacer(Modifier.height(10.dp))
                        LoadProgressBar(it, "Получаю игру (ble)...", onLight = true)
                    }
                    MenuButton("Пригласить друга") { showFriends = !showFriends }
                    AnimatedVisibility(visible = showFriends) {
                        Column {
                            val list = (listOfNotNull(peer) + friends).distinct()
                            if (me == null) {
                                Text("Сначала войди в аккаунт", color = SecondaryTextColor)
                            } else if (list.isEmpty()) {
                                Text(
                                    "Друзей пока нет (Profile, Friends)",
                                    color = SecondaryTextColor,
                                )
                            } else {
                                list.forEach { name ->
                                    MenuButton(
                                        friendLabel(name, onlineFriends),
                                        enabled = !joining,
                                    ) {
                                        friendName = name
                                        join(invite = true)
                                    }
                                }
                            }
                        }
                    }
                    if (status.isNotEmpty()) {
                        Spacer(Modifier.height(10.dp))
                        Text(status, color = SecondaryTextColor, fontSize = 13.sp)
                    }
                }
            }

            if (!showPanel && status.isNotEmpty()) {
                Text(
                    text = status,
                    modifier =
                        Modifier.align(Alignment.BottomCenter)
                            .padding(16.dp)
                            .background(DarkColor, RoundedCornerShape(10.dp))
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                    color = Color.White,
                    fontSize = 13.sp,
                )
            }
        }
    }
}

// ---------- Offline cache ----------

private fun isOnline(context: Context): Boolean =
    try {
        val manager = context.getSystemService(ConnectivityManager::class.java)
        manager
            ?.getNetworkCapabilities(manager.activeNetwork)
            ?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true
    } catch (_: SecurityException) {
        true
    }

private object FriendCache {
    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun load(context: Context, me: String): List<String> =
        try {
            val array = JSONArray(prefs(context).getString("friends|$me", "[]"))
            List(array.length()) { array.getString(it) }
        } catch (_: Exception) {
            emptyList()
        }

    fun save(context: Context, me: String, friends: List<String>) {
        prefs(context).edit().putString("friends|$me", JSONArray(friends).toString()).apply()
    }
}

// Last known store list, so the store opens instantly
private object StoreCache {
    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun load(context: Context, url: String): List<ServerGame> =
        try {
            val array = JSONArray(prefs(context).getString("store|$url", "[]"))
            List(array.length()) {
                val json = array.getJSONObject(it)
                ServerGame(json.getString("id"), json.getString("name"), json.getString("owner"))
            }
        } catch (_: Exception) {
            emptyList()
        }

    fun save(context: Context, url: String, games: List<ServerGame>) {
        val array = JSONArray()
        games.forEach {
            array.put(JSONObject().put("id", it.id).put("name", it.name).put("owner", it.owner))
        }
        prefs(context).edit().putString("store|$url", array.toString()).apply()
    }
}

private fun friendLabel(name: String, online: Set<String>): String =
    name +
        when {
            name == BluetoothLink.peer -> " (ble)"
            name in online -> " (online)"
            else -> " (offline)"
        }

// ---------- Bluetooth (two players, no internet) ----------

private fun hasBluetoothPermission(context: Context): Boolean =
    Build.VERSION.SDK_INT < 31 ||
        context.checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT) ==
            PackageManager.PERMISSION_GRANTED

private class BluetoothOffer(val from: String, val session: String, val project: GameProject)

// Phones paired in Android settings find each other automatically while the app is open.
// Frame format: 4 bytes of length + gzipped JSON
@SuppressLint("MissingPermission")
private object BluetoothLink {
    private val SERVICE_ID: UUID = UUID.fromString("6f1c2b7a-9d4e-4c1a-8b3f-2e5a7c9d1f04")
    private const val MAX_FRAME = 24 * 1024 * 1024

    var allowed by mutableStateOf(false)

    // Nick of the connected friend
    var peer by mutableStateOf<String?>(null)
        private set

    var offer by mutableStateOf<BluetoothOffer?>(null)

    // Progress of an incoming game, 0..1
    var receiving by mutableStateOf<Float?>(null)
        private set

    // Session that the friend declined or left
    var left by mutableStateOf<String?>(null)
        private set

    val states = Channel<JSONObject>(32, BufferOverflow.DROP_OLDEST)

    private class Connection(val socket: BluetoothSocket) {
        val input = DataInputStream(BufferedInputStream(socket.inputStream))
        val output = DataOutputStream(BufferedOutputStream(socket.outputStream))
        val outbox = LinkedBlockingQueue<ByteArray>()
        var nick = ""

        fun close() {
            try {
                socket.close()
            } catch (_: IOException) {
                // Already closed
            }
        }
    }

    @Volatile private var generation = 0
    @Volatile private var connection: Connection? = null
    @Volatile private var server: BluetoothServerSocket? = null
    private var myNick: String? = null
    private var folder: File? = null

    @Synchronized
    fun start(context: Context, me: String) {
        if (myNick == me) return
        stop()
        val adapter = context.getSystemService(BluetoothManager::class.java)?.adapter ?: return
        myNick = me
        folder = File(context.cacheDir, "bluetooth")
        val run = generation
        thread(isDaemon = true, name = "meeply-bt-accept") { acceptLoop(adapter, me, run) }
        thread(isDaemon = true, name = "meeply-bt-connect") { connectLoop(adapter, me, run) }
    }

    @Synchronized
    fun stop() {
        generation++
        myNick = null
        try {
            server?.close()
        } catch (_: IOException) {
            // Already closed
        }
        server = null
        connection?.close()
        connection = null
        peer = null
        offer = null
        receiving = null
    }

    private fun acceptLoop(adapter: BluetoothAdapter, me: String, run: Int) {
        while (run == generation) {
            try {
                if (!adapter.isEnabled) {
                    Thread.sleep(3000)
                    continue
                }
                val listener =
                    server
                        ?: adapter.listenUsingRfcommWithServiceRecord("Meeply", SERVICE_ID).also {
                            server = it
                        }
                val socket = listener.accept()
                thread(isDaemon = true) { serve(socket, me, false, run) }
            } catch (_: Exception) {
                if (run != generation) return
                try {
                    server?.close()
                } catch (_: IOException) {
                    // Already closed
                }
                server = null
                Thread.sleep(3000)
            }
        }
    }

    private fun connectLoop(adapter: BluetoothAdapter, me: String, run: Int) {
        while (run == generation) {
            try {
                if (adapter.isEnabled && connection == null) {
                    for (device in adapter.bondedDevices.orEmpty()) {
                        if (run != generation || connection != null) break
                        // Skip headphones, watches and so on
                        val type = device.bluetoothClass?.majorDeviceClass
                        if (
                            type != BluetoothClass.Device.Major.PHONE &&
                                type != BluetoothClass.Device.Major.COMPUTER
                        ) {
                            continue
                        }
                        val socket = device.createRfcommSocketToServiceRecord(SERVICE_ID)
                        try {
                            socket.connect()
                        } catch (_: IOException) {
                            socket.close()
                            continue
                        }
                        // Blocks while the connection is alive
                        serve(socket, me, true, run)
                    }
                }
            } catch (_: Exception) {
                // Bluetooth was switched off or the permission was revoked
            }
            // Random pause, so two phones do not keep dialing at the same moment
            Thread.sleep((4000L..6000L).random())
        }
    }

    private fun serve(socket: BluetoothSocket, me: String, initiator: Boolean, run: Int) {
        var current: Connection? = null
        val greeted = CountDownLatch(1)
        try {
            val link = Connection(socket)
            current = link
            thread(isDaemon = true) {
                if (!greeted.await(6, TimeUnit.SECONDS)) link.close()
            }
            write(link, encode(JSONObject().put("t", "hello").put("nick", me)))
            val hello = read(link.input, false)
            greeted.countDown()
            val other = hello.optString("nick")
            if (!other.matches(Regex("[a-z0-9_.-]{3,24}")) || other == me) return
            // Both phones dial each other: keep only the call made by the smaller nick
            if ((me < other) != initiator) return
            synchronized(this) {
                if (run != generation) return
                // Two players only
                val old = connection
                if (old != null && old.nick != other) return
                old?.close()
                link.nick = other
                connection = link
                peer = other
            }
            thread(isDaemon = true) {
                try {
                    while (true) {
                        val bytes = link.outbox.take()
                        if (bytes.isEmpty()) break
                        write(link, bytes)
                    }
                } catch (_: Exception) {
                    link.close()
                }
            }
            while (run == generation) handle(other, read(link.input, true))
        } catch (_: Exception) {
            // Connection lost: the loops will connect again
        } finally {
            greeted.countDown()
            synchronized(this) {
                if (current != null && connection === current) {
                    connection = null
                    peer = null
                    offer = null
                    receiving = null
                }
            }
            current?.outbox?.clear()
            current?.outbox?.offer(ByteArray(0))
            current?.close()
            try {
                socket.close()
            } catch (_: IOException) {
                // Already closed
            }
        }
    }

    private fun encode(json: JSONObject): ByteArray {
        val output = java.io.ByteArrayOutputStream()
        java.util.zip.GZIPOutputStream(output).use {
            it.write(json.toString().toByteArray(StandardCharsets.UTF_8))
        }
        return output.toByteArray()
    }

    private fun write(link: Connection, bytes: ByteArray) {
        link.output.writeInt(bytes.size)
        link.output.write(bytes)
        link.output.flush()
    }

    private fun read(input: DataInputStream, showProgress: Boolean): JSONObject {
        val size = input.readInt()
        if (size <= 0 || size > MAX_FRAME) throw IOException("Bad frame")
        val bytes = ByteArray(size)
        val big = showProgress && size > 32 * 1024
        var done = 0
        while (done < size) {
            val count = input.read(bytes, done, min(8192, size - done))
            if (count < 0) throw IOException("Closed")
            done += count
            if (big) receiving = done.toFloat() / size
        }
        if (big) receiving = null
        val text =
            java.util.zip.GZIPInputStream(java.io.ByteArrayInputStream(bytes)).use {
                String(it.readBytes(), StandardCharsets.UTF_8)
            }
        return JSONObject(text)
    }

    private fun handle(from: String, json: JSONObject) {
        when (json.optString("t")) {
            "state" -> json.optJSONObject("data")?.let { states.trySend(it) }
            "start" ->
                try {
                    left = null
                    offer = unpack(from, json)
                } catch (_: Exception) {
                    // Broken game data
                }
            "leave" -> {
                val session = json.optString("session")
                if (offer?.session == session) offer = null
                left = session
            }
        }
    }

    fun sendState(data: JSONObject) {
        val link = connection ?: return
        // Every state contains all changes, so it is safe to skip one when the link is busy
        if (link.outbox.size > 2) return
        link.outbox.offer(encode(JSONObject().put("t", "state").put("data", data)))
    }

    fun leave(session: String) {
        val link = connection ?: return
        link.outbox.offer(encode(JSONObject().put("t", "leave").put("session", session)))
    }

    // Sends the whole game with images, so the friend does not need to have it
    fun offerGame(project: GameProject, session: String) {
        val link = connection ?: throw IOException("Bluetooth не подключён")
        val json = ProjectStore.toJson(project)
        val images = JSONObject()
        for (item in json.imageItems()) {
            val path = item.optString("image")
            if (path.isEmpty()) continue
            val file = File(path)
            if (!file.exists()) {
                item.remove("image")
                continue
            }
            if (!images.has(file.name)) {
                images.put(file.name, Base64.encodeToString(file.readBytes(), Base64.NO_WRAP))
            }
            item.put("image", file.name)
        }
        val bytes =
            encode(
                JSONObject()
                    .put("t", "start")
                    .put("session", session)
                    .put("project", json)
                    .put("images", images)
            )
        if (bytes.size > MAX_FRAME) throw IOException("Игра слишком большая для Bluetooth")
        link.outbox.offer(bytes)
    }

    private fun unpack(from: String, message: JSONObject): BluetoothOffer {
        val session = message.getString("session")
        if (!session.matches(Regex("[A-Za-z0-9-]{1,64}"))) throw IOException("Bad session")
        val target = File(folder, session).apply { mkdirs() }
        val images = message.getJSONObject("images")
        val json = message.getJSONObject("project")
        for (item in json.imageItems()) {
            val name = item.optString("image")
            if (name.isEmpty()) continue
            if (!images.has(name)) {
                item.remove("image")
                continue
            }
            // No folders in the name, so the friend's data cannot write anywhere else
            val file = File(target, File(name).name)
            file.writeBytes(Base64.decode(images.getString(name), Base64.NO_WRAP))
            item.put("image", file.absolutePath)
        }
        val project = ProjectStore.parseProject(json)
        val s = project.settings
        val minZoom = s.minZoom.coerceIn(0.1f, 10f)
        val safe =
            s.copy(
                gridWidth = s.gridWidth.coerceIn(0.1f, 20f),
                gridHeight = s.gridHeight.coerceIn(0.1f, 20f),
                minZoom = minZoom,
                maxZoom = s.maxZoom.coerceIn(minZoom, 10f),
            )
        return BluetoothOffer(from, session, project.copy(id = "ble:$session", settings = safe))
    }
}

@Composable
private fun BluetoothBanner(onAccept: (BluetoothOffer) -> Unit) {
    BluetoothLink.receiving?.let {
        LoadProgressBar(
            it,
            "Получаю игру (ble)...",
            Modifier.padding(12.dp)
                .background(DarkColor, RoundedCornerShape(16.dp))
                .padding(12.dp),
        )
    }
    val offer = BluetoothLink.offer ?: return
    Row(
        modifier =
            Modifier.padding(top = 12.dp, start = 12.dp, end = 12.dp)
                .background(DarkColor, RoundedCornerShape(16.dp))
                .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            "${offer.from} (ble) зовёт в «${offer.project.name}»",
            modifier = Modifier.weight(1f),
            color = Color.White,
            fontSize = 14.sp,
        )
        ActionButton(
            text = "×",
            modifier = Modifier.size(44.dp),
            background = RedColor,
            textColor = Color.White,
            textSize = 22.sp,
        ) {
            BluetoothLink.offer = null
            BluetoothLink.leave(offer.session)
        }
        ActionButton(
            text = "+",
            modifier = Modifier.size(44.dp),
            background = Color(0xFF2E9D57),
            textColor = Color.White,
            textSize = 22.sp,
        ) {
            BluetoothLink.offer = null
            onAccept(offer)
        }
    }
}

// ---------- Loading progress bar ----------

// progress = null means the size is not known yet: a segment runs along the track
@Composable
private fun LoadProgressBar(
    progress: Float?,
    label: String,
    modifier: Modifier = Modifier,
    onLight: Boolean = false,
) {
    val animated by
        animateFloatAsState(
            targetValue = progress?.coerceIn(0f, 1f) ?: 0f,
            animationSpec = tween(250),
            label = "LoadProgress",
        )
    val transition = rememberInfiniteTransition()
    val phase by
        transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(1100, easing = LinearEasing)),
            
        )
    val textColor = if (onLight) MainTextColor else Color.White

    Column(modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = if (progress == null) label else "$label ${(animated * 100).roundToInt()}%",
            color = textColor,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
        )
        Spacer(Modifier.height(6.dp))
        Canvas(Modifier.fillMaxWidth().height(12.dp).clip(CircleShape)) {
            val radius = CornerRadius(size.height / 2f)
            drawRoundRect(color = textColor.copy(alpha = 0.15f), cornerRadius = radius)
            val width = if (progress == null) size.width * 0.35f else size.width * animated
            val left = if (progress == null) phase * (size.width + width) - width else 0f
            if (width > 0f) {
                drawRoundRect(
                    brush =
                        Brush.horizontalGradient(
                            listOf(BlueColor, Color(0xFF39D0FF)),
                            startX = left,
                            endX = left + width,
                        ),
                    topLeft = Offset(left, 0f),
                    size = Size(width, size.height),
                    cornerRadius = radius,
                )
                // Moving shine over the filled part
                val shine = left + phase * width
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.25f),
                    topLeft = Offset(shine, 0f),
                    size = Size(min(size.height * 2f, left + width - shine), size.height),
                    cornerRadius = radius,
                )
            }
        }
    }
}

// ---------- Friends and invites ----------

// Everything is in meeply-accounts: <nick>/inbox/*.json and <nick>/friends/<friend>.json
private object Social {
    fun request(url: String, c: S3Credentials, me: String, to: String) {
        if (!to.matches(Regex("[a-z0-9_.-]{3,24}")) || to == me)
            throw IOException("Введи ник друга")
        if (!MeeplyS3.userExists(url, c, to)) throw IOException("Такого пользователя нет")
        MeeplyS3.writeAccount(url, c, "$to/inbox/req-$me.json", JSONObject().put("from", me))
    }

    fun requests(url: String, c: S3Credentials, me: String): List<String> =
        MeeplyS3.accountNames(url, c, "$me/inbox/req-")

    fun friends(url: String, c: S3Credentials, me: String): List<String> =
        MeeplyS3.accountNames(url, c, "$me/friends/")

    fun answer(url: String, c: S3Credentials, me: String, from: String, accept: Boolean) {
        if (accept) {
            MeeplyS3.writeAccount(url, c, "$me/friends/$from.json", JSONObject().put("name", from))
            MeeplyS3.writeAccount(url, c, "$from/friends/$me.json", JSONObject().put("name", me))
        }
        MeeplyS3.removeAccount(url, c, "$me/inbox/req-$from.json")
    }

    fun invite(url: String, c: S3Credentials, me: String, to: String, game: String) {
        val json = JSONObject().put("from", me).put("game", game)
        MeeplyS3.writeAccount(url, c, "$to/inbox/inv-$me.json", json)
    }

    fun firstInvite(url: String, c: S3Credentials, me: String): Pair<String, String>? {
        val from = MeeplyS3.accountNames(url, c, "$me/inbox/inv-").firstOrNull() ?: return null
        val json = MeeplyS3.readAccount(url, c, "$me/inbox/inv-$from.json") ?: return null
        return from to json.optString("game")
    }

    fun removeInvite(url: String, c: S3Credentials, me: String, from: String) {
        MeeplyS3.removeAccount(url, c, "$me/inbox/inv-$from.json")
    }
}

@Composable
private fun FriendsContent(url: String, me: String) {
    val credentials = remember { S3Credentials(S3_ACCESS_KEY, S3_SECRET_KEY) }
    val scope = rememberCoroutineScope()
    var nick by remember { mutableStateOf("") }
    var requests by remember { mutableStateOf<List<String>>(emptyList()) }
    val context = LocalContext.current
    var friends by remember { mutableStateOf(FriendCache.load(context, me)) }
    var onlineFriends by remember { mutableStateOf(emptySet<String>()) }
    var online by remember { mutableStateOf(isOnline(context)) }
    var message by remember { mutableStateOf("") }
    var isError by remember { mutableStateOf(false) }
    var reload by remember { mutableStateOf(0) }
    var busy by remember { mutableStateOf(false) }

    LaunchedEffect(reload) {
        while (true) {
            online = isOnline(context)
            if (online) {
                try {
                    val (incoming, mine) =
                        withContext(Dispatchers.IO) {
                            Social.requests(url, credentials, me) to
                                Social.friends(url, credentials, me)
                        }
                    requests = incoming
                    friends = mine
                    FriendCache.save(context, me, mine)
                    onlineFriends =
                        withContext(Dispatchers.IO) {
                            MeeplyS3.onlineUsers(url, credentials, mine)
                        }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    message = e.message ?: "Нет связи с сервером"
                    isError = true
                }
            } else {
                requests = emptyList()
                onlineFriends = emptySet()
            }
            delay(4000)
        }
    }

    fun run(done: String, task: () -> Unit) {
        if (busy) return
        busy = true
        scope.launch {
            try {
                withContext(Dispatchers.IO) { task() }
                message = done
                isError = false
                reload++
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                message = e.message ?: "Ошибка сервера"
                isError = true
            } finally {
                busy = false
            }
        }
    }

    OutlinedTextField(
        value = nick,
        onValueChange = { nick = it.lowercase(Locale.ROOT).trim() },
        modifier = Modifier.fillMaxWidth(),
        label = { Text("Ник") },
        singleLine = true,
    )
    MenuButton("Отправить заявку", BlueColor, Color.White, enabled = !busy && online && nick.length >= 3) {
        val to = nick
        run("Заявка отправлена") { Social.request(url, credentials, me, to) }
    }
    requests.forEach { from ->
        Spacer(Modifier.height(12.dp))
        Text("Заявка от $from", color = MainTextColor)
        MenuButton("Принять", BlueColor, Color.White, enabled = !busy) {
            run("$from теперь в друзьях") { Social.answer(url, credentials, me, from, true) }
        }
        MenuButton("Отклонить", RedColor, Color.White, enabled = !busy) {
            run("Заявка отклонена") { Social.answer(url, credentials, me, from, false) }
        }
    }
    Spacer(Modifier.height(14.dp))
    val shownFriends = (listOfNotNull(BluetoothLink.peer) + friends).distinct()
    Text(
        if (shownFriends.isEmpty()) "Друзей пока нет" else "Друзья:",
        color = SecondaryTextColor,
    )
    shownFriends.forEach { name ->
        Text(friendLabel(name, onlineFriends), color = MainTextColor)
    }
    if (!online) {
        Text("Нет интернета: список из кэша", color = SecondaryTextColor, fontSize = 12.sp)
    }
    PanelMessage(message, isError)
}

// Can be closed only with the cross or the plus
@Composable
private fun InviteBanner(
    user: String?,
    modifier: Modifier,
    onAccept: (String, GameProject) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val preferences = remember { context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE) }
    val credentials = remember { S3Credentials(S3_ACCESS_KEY, S3_SECRET_KEY) }
    var invite by remember(user) { mutableStateOf<Pair<String, String>?>(null) }
    var busy by remember(user) { mutableStateOf(false) }
    val accept by rememberUpdatedState(onAccept)

    fun url() = preferences.getString(PREF_SERVER_URL, DEFAULT_SERVER_URL) ?: DEFAULT_SERVER_URL

    LaunchedEffect(user) {
        val me = user ?: return@LaunchedEffect
        while (true) {
            if (!busy) {
                try {
                    invite =
                        withContext(Dispatchers.IO) { Social.firstInvite(url(), credentials, me) }
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Exception) {
                    // No network: try again on the next round
                }
            }
            delay(3000)
        }
    }

    fun answer(yes: Boolean) {
        val me = user ?: return
        val from = invite?.first ?: return
        if (busy) return
        busy = true
        scope.launch {
            try {
                val game =
                    withContext(Dispatchers.IO) {
                        val found =
                            if (yes) {
                                MeeplyS3.downloadRoom(
                                    url(),
                                    credentials,
                                    "room-$from",
                                    context.cacheDir,
                                ) ?: throw IOException("Комната уже удалена")
                            } else {
                                null
                            }
                        Social.removeInvite(url(), credentials, me, from)
                        found?.let { it.second.copy(id = "invite:${it.first}") }
                    }
                invite = null
                if (game != null) accept(from, game)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Toast.makeText(context, e.message ?: "Нет связи с сервером", Toast.LENGTH_LONG)
                    .show()
            } finally {
                busy = false
            }
        }
    }

    val current = invite ?: return
    Row(
        modifier =
            modifier
                .padding(top = 12.dp, start = 12.dp, end = 12.dp)
                .background(DarkColor, RoundedCornerShape(16.dp))
                .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            "${current.first} зовёт в «${current.second}»",
            modifier = Modifier.weight(1f),
            color = Color.White,
            fontSize = 14.sp,
        )
        if (busy) {
            CircularProgressIndicator(modifier = Modifier.size(28.dp), color = BlueColor)
        } else {
            ActionButton(
                text = "×",
                modifier = Modifier.size(44.dp),
                background = RedColor,
                textColor = Color.White,
                textSize = 22.sp,
            ) {
                answer(false)
            }
            ActionButton(
                text = "+",
                modifier = Modifier.size(44.dp),
                background = Color(0xFF2E9D57),
                textColor = Color.White,
                textSize = 22.sp,
            ) {
                answer(true)
            }
        }
    }
}

// ---------- Editor ----------

private enum class EditorPage {
    ADD,
    PROJECT,
    OBJECT,
    RESIZE,
    FORM,
    POSITION,
    RULES,
    SCRIPT,
    RENAME,
    PERSPECTIVE,
    LAYER,
    ROTATE,
    OFFSET,
}

private data class EditorDialog(val page: EditorPage, val objectId: String = "")

@Composable
private fun EditorScreen(
    project: GameProject,
    onChange: ((GameProject) -> GameProject) -> Unit,
    onExit: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val camera = remember { Camera() }
    var dialog by remember { mutableStateOf<EditorDialog?>(null) }
    var newObjectId by remember { mutableStateOf("") }
    var imageTargetId by rememberSaveable { mutableStateOf("") }
    var manualId by remember { mutableStateOf("") }
    BackHandler { if (manualId.isNotEmpty()) manualId = "" else onExit() }

    fun updateObject(id: String, transform: (GameObject) -> GameObject) {
        onChange { p ->
            p.copy(objects = p.objects.map { if (it.id == id) transform(it) else it })
        }
    }

    fun addObject() {
        val stepX = project.settings.gridWidth
        val stepY = project.settings.gridHeight
        var x = floor(camera.x / stepX) * stepX
        val y = floor(camera.y / stepY) * stepY
        while (project.objects.any { abs(it.x - x) < stepX / 2f && abs(it.y - y) < stepY / 2f }) {
            x += stepX
        }
        val item = GameObject(UUID.randomUUID().toString(), x, y, width = stepX, height = stepY)
        newObjectId = item.id
        onChange { it.copy(objects = it.objects + item) }
    }

    // Copy at the same position, name: old name + number
    fun duplicate(source: GameObject) {
        val base = source.copyOf ?: source.name
        var number = 1
        while (project.objects.any { it.name == "$base $number" }) number++
        val copy =
            source.copy(
                id = UUID.randomUUID().toString(),
                name = "$base $number",
                copyOf = base,
            )
        newObjectId = copy.id
        onChange { it.copy(objects = it.objects + copy) }
    }

    var library by remember { mutableStateOf(false) }

    // Empty imageTargetId: a new drawable, otherwise replace the image of that name
    fun saveDrawable(target: String, path: String?, title: String) {
        if (path == null) {
            Toast.makeText(context, "Не удалось открыть файл", Toast.LENGTH_LONG).show()
            return
        }
        onChange { p ->
            val old = p.drawables.find { it.name == target }
            if (old == null) {
                val name = freeName(drawableName(title), p.drawables)
                p.copy(drawables = p.drawables + Drawable2D(name, path))
            } else {
                File(old.path).delete()
                p.copy(
                    drawables =
                        p.drawables.map { if (it.name == target) it.copy(path = path) else it }
                )
            }
        }
    }

    val imagePicker =
        rememberLauncherForActivityResult(contract = ActivityResultContracts.GetContent()) { uri ->
            val target = imageTargetId
            if (uri != null) {
                scope.launch {
                    val path = withContext(Dispatchers.IO) { importImage(context, uri) }
                    saveDrawable(target, path, fileTitle(context, uri))
                }
            }
        }

    val svgPicker =
        rememberLauncherForActivityResult(contract = ActivityResultContracts.GetContent()) { uri ->
            val target = imageTargetId
            if (uri != null) {
                scope.launch {
                    saveDrawable(target, importSvg(context, uri), fileTitle(context, uri))
                }
            }
        }

    Box(Modifier.fillMaxSize()) {
        GameScene(
            project = project,
            editor = true,
            camera = camera,
            newObjectId = newObjectId,
            manualId = manualId,
            onMoved = { id, x, y -> updateObject(id) { it.copy(x = x, y = y) } },
            onLongPress = { dialog = EditorDialog(EditorPage.OBJECT, it) },
        )

        AnimatedVisibility(
            visible = manualId.isEmpty(),
            modifier = Modifier.align(Alignment.TopStart),
            enter = fadeIn(tween(180)),
            exit = fadeOut(tween(150)),
        ) {
            ExitButton(modifier = Modifier.padding(16.dp), onClick = onExit)
        }

        AnimatedVisibility(
            visible = manualId.isEmpty(),
            modifier = Modifier.align(Alignment.TopEnd),
            enter = fadeIn(tween(180)),
            exit = fadeOut(tween(150)),
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                SquareButton(onClick = { library = true }) {
                    Canvas(Modifier.size(16.dp)) {
                        drawCircle(
                            Color.White,
                            radius = size.width * 0.42f,
                            style = Stroke(2.dp.toPx()),
                        )
                    }
                }
                SquareButton(onClick = { dialog = EditorDialog(EditorPage.PROJECT) }) {
                    Canvas(Modifier.size(16.dp)) {
                        rotate(45f) {
                            drawRoundRect(
                                color = Color.White,
                                topLeft = Offset(size.width * 0.14f, size.height * 0.14f),
                                size = Size(size.width * 0.72f, size.height * 0.72f),
                                cornerRadius = CornerRadius(2.dp.toPx()),
                                style = Stroke(2.dp.toPx()),
                            )
                        }
                    }
                }
                SquareButton(onClick = { dialog = EditorDialog(EditorPage.ADD) }) {
                    Text("+", color = Color.White, fontSize = 28.sp)
                }
            }
        }

        AnimatedVisibility(
            visible = manualId.isNotEmpty(),
            modifier = Modifier.align(Alignment.BottomCenter),
            enter = fadeIn(tween(180)) + scaleIn(tween(180)),
            exit = fadeOut(tween(150)) + scaleOut(tween(150)),
        ) {
            ActionButton(
                text = "Готово",
                modifier = Modifier.padding(24.dp).width(200.dp).height(54.dp),
                background = BlueColor,
                textColor = Color.White,
                shape = RoundedCornerShape(18.dp),
            ) {
                manualId = ""
            }
        }

        AnimatedDialog(value = dialog, onDismiss = { dialog = null }) { current ->
            key(current) {
                val state = current
                val pageAlpha = remember { Animatable(0f) }
                LaunchedEffect(Unit) { pageAlpha.animateTo(1f, tween(180)) }

                Column(
                    modifier =
                        Modifier.fillMaxWidth().graphicsLayer {
                            alpha = pageAlpha.value
                            scaleX = 0.96f + 0.04f * pageAlpha.value
                            scaleY = 0.96f + 0.04f * pageAlpha.value
                        },
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    val item = project.objects.find { it.id == state.objectId }
                    val close = { dialog = null }
                    val back = { dialog = state.copy(page = EditorPage.OBJECT) }

                    when (state.page) {
                        EditorPage.ADD -> {
                            PanelHeader("Добавить", close)
                            Spacer(Modifier.height(8.dp))
                            MenuButton("2D Object") {
                                addObject()
                                dialog = null
                            }
                        }

                        EditorPage.PROJECT -> {
                            PanelHeader("Проект", close)
                            Spacer(Modifier.height(4.dp))
                            MenuButton("Настройки перспективы", DarkColor, Color.White) {
                                dialog = EditorDialog(EditorPage.PERSPECTIVE)
                            }
                            Spacer(Modifier.height(14.dp))
                            ProjectSettingsForm(project.settings) { settings ->
                                onChange { it.copy(settings = settings) }
                                dialog = null
                            }
                        }

                        EditorPage.OBJECT -> {
                            PanelHeader(item?.name ?: "2D Object", close)
                            Spacer(Modifier.height(8.dp))
                            listOf(
                                    "Resize" to EditorPage.RESIZE,
                                    "Change Form" to EditorPage.FORM,
                                    "Move Position" to EditorPage.POSITION,
                                    "Rules" to EditorPage.RULES,
                                    "MapleScripting" to EditorPage.SCRIPT,
                                )
                                .forEach { (label, page) ->
                                    MenuButton(label) { dialog = state.copy(page = page) }
                                }
                            MenuButton("Слой: ${item?.layer ?: 1}") {
                                dialog = state.copy(page = EditorPage.LAYER)
                            }
                            MenuButton("Поворот: ${item?.rotation?.roundToInt() ?: 0}°") {
                                dialog = state.copy(page = EditorPage.ROTATE)
                            }
                            MenuButton("Offset Position") {
                                dialog = state.copy(page = EditorPage.OFFSET)
                            }
                            MenuButton("Rename") { dialog = state.copy(page = EditorPage.RENAME) }
                            if (item != null) {
                                val seen =
                                    when {
                                        item.p1Visible && item.p2Visible -> "всем"
                                        item.p1Visible -> "только p1"
                                        item.p2Visible -> "только p2"
                                        else -> "никому"
                                    }
                                MenuButton("Видно: $seen") {
                                    // all -> p1 -> p2 -> nobody -> all
                                    updateObject(item.id) {
                                        it.copy(
                                            p1Visible = it.p1Visible == it.p2Visible,
                                            p2Visible =
                                                (it.p1Visible && !it.p2Visible) ||
                                                    (!it.p1Visible && !it.p2Visible),
                                        )
                                    }
                                }
                            }
                            MenuButton("Duplicate", enabled = item != null) {
                                item?.let { duplicate(it) }
                                dialog = null
                            }
                            MenuButton("Delete", RedColor, Color.White) {
                                deleteImageIfUnused(
                                    item?.imagePath,
                                    project.objects,
                                    state.objectId,
                                )
                                onChange { p ->
                                    p.copy(
                                        objects = p.objects.filterNot { it.id == state.objectId }
                                    )
                                }
                                dialog = null
                            }
                        }

                        EditorPage.RESIZE ->
                            if (item != null) {
                                PanelHeader("Resize", close)
                                Spacer(Modifier.height(14.dp))
                                ResizeForm(item.scaleX, item.scaleY) { x, y ->
                                    updateObject(item.id) { it.copy(scaleX = x, scaleY = y) }
                                    back()
                                }
                                MenuButton("Назад", onClick = back)
                            }

                        EditorPage.FORM -> {
                            PanelHeader("Change Form", close)
                            Spacer(Modifier.height(8.dp))
                            if (project.drawables.isEmpty()) {
                                Text("Библиотека пуста", color = SecondaryTextColor)
                            }
                            project.drawables.forEach { d ->
                                DrawableRow(d, selected = item?.drawable == d.name) {
                                    onChange { p ->
                                        deleteImageIfUnused(
                                            item?.imagePath,
                                            p.objects,
                                            state.objectId,
                                        )
                                        p.copy(
                                            objects =
                                                p.objects.map {
                                                    if (it.id != state.objectId) it
                                                    else
                                                        it.copy(drawable = d.name, imagePath = null)
                                                }
                                        )
                                    }
                                    dialog = null
                                }
                            }
                            MenuButton("Открыть библиотеку", BlueColor, Color.White) {
                                dialog = null
                                library = true
                            }
                            MenuButton("Назад", onClick = back)
                        }

                        EditorPage.POSITION ->
                            if (item != null) {
                                PanelHeader("Move Position", close)
                                Spacer(Modifier.height(14.dp))
                                PositionForm(item.x, item.y) { x, y ->
                                    updateObject(item.id) { it.copy(x = x, y = y) }
                                    back()
                                }
                                MenuButton("Передвинуть вручную", DarkColor, Color.White) {
                                    if (project.settings.panEnabled) {
                                        camera.x = item.x + item.width / 2f
                                        camera.y = item.y + item.height / 2f
                                        camera.applyLimits(project.settings)
                                    }
                                    manualId = item.id
                                    dialog = null
                                }
                                MenuButton("Назад", onClick = back)
                            }

                        EditorPage.LAYER ->
                            if (item != null) {
                                PanelHeader("Слой", close)
                                Spacer(Modifier.height(14.dp))
                                var text by remember { mutableStateOf(item.layer.toString()) }
                                val layer = text.trim().toIntOrNull()?.takeIf { it in -999..999 }
                                NumberField("Номер слоя (больше = выше)", text) { text = it }
                                MenuButton("+1") { text = ((layer ?: 0) + 1).toString() }
                                MenuButton("-1") { text = ((layer ?: 0) - 1).toString() }
                                MenuButton(
                                    "Применить",
                                    BlueColor,
                                    Color.White,
                                    enabled = layer != null,
                                ) {
                                    if (layer != null) {
                                        updateObject(item.id) { it.copy(layer = layer) }
                                        back()
                                    }
                                }
                                MenuButton("Назад", onClick = back)
                            }

                        EditorPage.ROTATE ->
                            if (item != null) {
                                PanelHeader("Поворот", close)
                                Spacer(Modifier.height(14.dp))
                                var text by remember { mutableStateOf(item.rotation.toString()) }
                                val angle = parseNumber(text)?.takeIf { it in -360f..360f }
                                NumberField("Градусы (-360 – 360)", text) { text = it }
                                Slider(
                                    value = angle ?: 0f,
                                    onValueChange = { text = it.roundToInt().toString() },
                                    valueRange = -360f..360f,
                                )
                                MenuButton(
                                    "Применить",
                                    BlueColor,
                                    Color.White,
                                    enabled = angle != null,
                                ) {
                                    if (angle != null) {
                                        updateObject(item.id) { it.copy(rotation = angle) }
                                        back()
                                    }
                                }
                                MenuButton("Назад", onClick = back)
                            }

                        EditorPage.OFFSET ->
                            if (item != null) {
                                PanelHeader("Offset Position", close)
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = "Визуальный сдвиг. Для игры объект остаётся на месте.",
                                    color = SecondaryTextColor,
                                    fontSize = 13.sp,
                                )
                                Spacer(Modifier.height(10.dp))
                                PositionForm(item.offsetX, item.offsetY) { x, y ->
                                    updateObject(item.id) { it.copy(offsetX = x, offsetY = y) }
                                    back()
                                }
                                MenuButton("Сбросить") {
                                    updateObject(item.id) { it.copy(offsetX = 0f, offsetY = 0f) }
                                    back()
                                }
                                MenuButton("Назад", onClick = back)
                            }

                        EditorPage.RENAME ->
                            if (item != null) {
                                PanelHeader("Rename", close)
                                Spacer(Modifier.height(14.dp))
                                NameForm(initial = item.name, button = "Сохранить") { name ->
                                    updateObject(item.id) { it.copy(name = name, copyOf = null) }
                                    back()
                                }
                                MenuButton("Назад", onClick = back)
                            }

                        EditorPage.PERSPECTIVE -> {
                            PanelHeader("Перспектива", close)
                            Spacer(Modifier.height(8.dp))
                            PerspectiveForm(project.settings) { settings ->
                                onChange { it.copy(settings = settings) }
                                dialog = EditorDialog(EditorPage.PROJECT)
                            }
                            MenuButton("Назад") { dialog = EditorDialog(EditorPage.PROJECT) }
                        }

                        EditorPage.RULES ->
                            if (item != null) {
                                PanelHeader("Rules", close)
                                Spacer(Modifier.height(14.dp))
                                ToggleRow("Можно перетаскивать", item.draggable) { value ->
                                    updateObject(item.id) { it.copy(draggable = value) }
                                }
                                ToggleRow("Можно поворачивать", item.rotatable) { value ->
                                    updateObject(item.id) { it.copy(rotatable = value) }
                                }
                                var anchors by remember { mutableStateOf(false) }
                                val anchorNames =
                                    listOf(
                                        "center" to "центр",
                                        "bottom" to "низ",
                                        "top" to "верх",
                                        "left" to "слева",
                                        "right" to "справа",
                                    )
                                MenuButton(
                                    "Anchor: ${anchorNames.toMap()[item.anchor] ?: "центр"}"
                                ) {
                                    anchors = !anchors
                                }
                                AnimatedVisibility(visible = anchors) {
                                    Column {
                                        anchorNames.forEach { (value, label) ->
                                            MenuButton(label, DarkColor, Color.White) {
                                                updateObject(item.id) { it.copy(anchor = value) }
                                                anchors = false
                                            }
                                        }
                                    }
                                }
                                ToggleRow("Привязка к сетке", item.snapToGrid) { value ->
                                    updateObject(item.id) { it.copy(snapToGrid = value) }
                                }
                                ToggleRow("Увеличивать при поднятии", item.growOnPick) { value ->
                                    updateObject(item.id) { it.copy(growOnPick = value) }
                                }
                                Spacer(Modifier.height(8.dp))
                                var step by remember { mutableStateOf(item.layerStep.toString()) }
                                NumberField("Изменять слой после перетаскивания на", step) { text ->
                                    step = text
                                    val number = text.trim().toIntOrNull()
                                    if (number != null && number in -999..999) {
                                        updateObject(item.id) { it.copy(layerStep = number) }
                                    }
                                }
                                Spacer(Modifier.height(8.dp))
                                ToggleRow(
                                    "Уничтожать всё, на что встанет этот объект",
                                    item.destroyer,
                                ) { value ->
                                    updateObject(item.id) { it.copy(destroyer = value) }
                                }
                                AnimatedVisibility(visible = item.destroyer) {
                                    var except by remember { mutableStateOf(item.destroyExcept) }
                                    OutlinedTextField(
                                        value = except,
                                        onValueChange = { text ->
                                            except = text
                                            updateObject(item.id) { it.copy(destroyExcept = text) }
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                        label = { Text("Кроме (через запятую)") },
                                        placeholder = { Text("Object16, Object 17, Border") },
                                        singleLine = true,
                                    )
                                }
                                MenuButton("Назад", onClick = back)
                            }

                        EditorPage.SCRIPT ->
                            if (item != null) {
                                PanelHeader("MapleScripting", close)
                                var script by remember(item.id) { mutableStateOf(item.script) }
                                var help by remember { mutableStateOf(false) }
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                                    horizontalArrangement = Arrangement.End,
                                ) {
                                    ActionButton(
                                        text = if (help) "×" else "H",
                                        modifier = Modifier.size(34.dp),
                                        background = DarkColor,
                                        textColor = Color.White,
                                        shape = RoundedCornerShape(10.dp),
                                    ) {
                                        help = !help
                                    }
                                }
                                AnimatedVisibility(visible = help) {
                                    Text(
                                        text = mapleHelp,
                                        color = MainTextColor,
                                        fontSize = 12.sp,
                                        fontFamily = FontFamily.Monospace,
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                }
                                AnimatedVisibility(visible = !help) {
                                    Column {
                                        OutlinedTextField(
                                            value = script,
                                            onValueChange = { script = it },
                                            modifier = Modifier.fillMaxWidth().height(220.dp),
                                            label = { Text("Код") },
                                        )
                                        val errors = remember(script) { parseMaple(script).errors }
                                        PanelMessage(errors.take(3).joinToString("\n"), true)
                                    }
                                }
                                MenuButton("Сохранить", BlueColor, Color.White) {
                                    updateObject(item.id) { it.copy(script = script) }
                                    back()
                                }
                                MenuButton("Назад", onClick = back)
                            }
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = library,
            modifier = Modifier.fillMaxSize(),
            enter = fadeIn(tween(180)) + scaleIn(tween(180), initialScale = 0.92f),
            exit = fadeOut(tween(150)) + scaleOut(tween(150), targetScale = 0.95f),
        ) {
            DrawableLibrary(
                project = project,
                onChange = onChange,
                onPick = { target, svg ->
                    imageTargetId = target
                    if (svg) svgPicker.launch("*/*") else imagePicker.launch("image/*")
                },
                onClose = { library = false },
            )
        }
    }
}

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
private fun DrawableRow(
    drawable: Drawable2D,
    selected: Boolean = false,
    onLongClick: () -> Unit = {},
    onClick: () -> Unit,
) {
    // Small preview, to avoid keeping large images in memory
    val preview by
        produceState<ImageBitmap?>(initialValue = null, drawable.path) {
            value =
                withContext(Dispatchers.IO) {
                    val options = BitmapFactory.Options().apply { inSampleSize = 4 }
                    BitmapFactory.decodeFile(drawable.path, options)?.asImageBitmap()
                }
        }
    Row(
        modifier =
            Modifier.fillMaxWidth()
                .padding(top = 8.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(if (selected) BlueColor.copy(alpha = 0.25f) else SoftBlueColor)
                .combinedClickable(onClick = onClick, onLongClick = onLongClick)
                .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(52.dp)) {
            preview?.let { Image(it, contentDescription = null, modifier = Modifier.fillMaxSize()) }
        }
        Spacer(Modifier.width(12.dp))
        Text(drawable.name, color = BlueColor, fontSize = 16.sp)
    }
}

@Composable
private fun DrawableLibrary(
    project: GameProject,
    onChange: ((GameProject) -> GameProject) -> Unit,
    onPick: (String, Boolean) -> Unit,
    onClose: () -> Unit,
) {
    val context = LocalContext.current
    var adding by remember { mutableStateOf(false) }
    var menuName by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }
    val chosen = project.drawables.find { it.name == menuName }
    BackHandler { if (menuName.isNotEmpty()) menuName = "" else onClose() }

    Box(
        Modifier.fillMaxSize()
            .background(Color(0x99000000))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClose,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            modifier =
                Modifier.fillMaxSize(0.94f)
                    .imePadding()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {},
                    ),
            shape = RoundedCornerShape(22.dp),
            color = PanelBackground,
        ) {
            Column(Modifier.padding(18.dp).verticalScroll(rememberScrollState())) {
                PanelHeader(if (chosen == null) "Drawables" else chosen.name, onClose)
                if (chosen == null) {
                    MenuButton("add drawable", BlueColor, Color.White) { adding = !adding }
                    AnimatedVisibility(visible = adding) {
                        Column {
                            MenuButton("SVG") {
                                adding = false
                                onPick("", true)
                            }
                            MenuButton("Image") {
                                adding = false
                                onPick("", false)
                            }
                        }
                    }
                    Text(
                        "Зажми drawable, чтобы открыть меню",
                        color = SecondaryTextColor,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(top = 10.dp),
                    )
                    project.drawables.forEach { d ->
                        val open = {
                            menuName = d.name
                            error = ""
                        }
                        DrawableRow(d, onLongClick = open) {}
                    }
                } else {
                    NameForm(initial = chosen.name, button = "Переименовать") { raw ->
                        val name = drawableName(raw)
                        if (project.drawables.any { it.name == name && it.name != chosen.name }) {
                            error = "Имя «$name» уже занято"
                        } else {
                            onChange { p ->
                                p.copy(
                                    drawables =
                                        p.drawables.map {
                                            if (it.name == chosen.name) it.copy(name = name) else it
                                        },
                                    objects =
                                        p.objects.map {
                                            if (it.drawable == chosen.name) it.copy(drawable = name)
                                            else it
                                        },
                                )
                            }
                            menuName = ""
                        }
                    }
                    PanelMessage(error, true)
                    MenuButton("Дублировать") {
                        val file = File(context.filesDir, "object_${UUID.randomUUID()}.png")
                        File(chosen.path).copyTo(file)
                        onChange { p ->
                            val name = freeName("${chosen.name}_copy", p.drawables)
                            p.copy(drawables = p.drawables + Drawable2D(name, file.absolutePath))
                        }
                        menuName = ""
                    }
                    MenuButton("Заменить на SVG") {
                        menuName = ""
                        onPick(chosen.name, true)
                    }
                    MenuButton("Заменить на Image") {
                        menuName = ""
                        onPick(chosen.name, false)
                    }
                    MenuButton("Удалить", RedColor, Color.White) {
                        File(chosen.path).delete()
                        onChange { p ->
                            p.copy(
                                drawables = p.drawables.filterNot { it.name == chosen.name },
                                objects =
                                    p.objects.map {
                                        if (it.drawable == chosen.name) it.copy(drawable = "")
                                        else it
                                    },
                            )
                        }
                        menuName = ""
                    }
                    MenuButton("Назад") { menuName = "" }
                }
            }
        }
    }
}

private fun parseNumber(text: String): Float? =
    text.trim().replace(',', '.').toFloatOrNull()?.takeIf { it.isFinite() }

@Composable
private fun NumberField(label: String, value: String, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        modifier = Modifier.fillMaxWidth(),
        label = { Text(label) },
        singleLine = true,
        // Text, not Decimal: on some keyboards Decimal has no minus sign
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
    )
}

@Composable
private fun ResizeForm(currentX: Float, currentY: Float, onApply: (Float, Float) -> Unit) {
    var textX by remember { mutableStateOf(currentX.toString()) }
    var textY by remember { mutableStateOf(currentY.toString()) }
    val x = parseNumber(textX)?.takeIf { it in 0.1f..100f }
    val y = parseNumber(textY)?.takeIf { it in 0.1f..100f }
    NumberField("Scale X, ширина (0.1 – 100)", textX) { textX = it }
    Spacer(Modifier.height(10.dp))
    NumberField("Scale Y, высота (0.1 – 100)", textY) { textY = it }
    MenuButton("Применить", BlueColor, Color.White, enabled = x != null && y != null) {
        if (x != null && y != null) onApply(x, y)
    }
}

@Composable
private fun PositionForm(currentX: Float, currentY: Float, onApply: (Float, Float) -> Unit) {
    var textX by remember { mutableStateOf(currentX.toString()) }
    var textY by remember { mutableStateOf(currentY.toString()) }
    val x = parseNumber(textX)?.takeIf { abs(it) <= 100000f }
    val y = parseNumber(textY)?.takeIf { abs(it) <= 100000f }
    NumberField("X (вправо +)", textX) { textX = it }
    Spacer(Modifier.height(10.dp))
    NumberField("Y (вниз +)", textY) { textY = it }
    MenuButton("Применить", BlueColor, Color.White, enabled = x != null && y != null) {
        if (x != null && y != null) onApply(x, y)
    }
}

@Composable
private fun ProjectSettingsForm(current: ProjectSettings, onSave: (ProjectSettings) -> Unit) {
    var background by remember { mutableStateOf(current.background) }
    var hex by remember {
        mutableStateOf(String.format(Locale.US, "#%06X", current.background and 0xFFFFFF))
    }
    var radius by remember { mutableStateOf(current.maxRadius?.toString() ?: "") }
    var pan by remember { mutableStateOf(current.panEnabled) }
    var multiplayer by remember { mutableStateOf(current.multiplayer) }
    var zoom by remember { mutableStateOf(current.zoomEnabled) }
    var mode by remember { mutableStateOf(current.mode) }
    var turnRotate by remember { mutableStateOf(current.turnRotate) }
    var turnAngle by remember { mutableStateOf(current.turnAngle.roundToInt().toString()) }
    var modes by remember { mutableStateOf(false) }
    var minZoom by remember { mutableStateOf(current.minZoom.toString()) }
    var maxZoom by remember { mutableStateOf(current.maxZoom.toString()) }
    var error by remember { mutableStateOf("") }
    var gridWidth by remember { mutableStateOf(current.gridWidth.toString()) }
    var gridHeight by remember { mutableStateOf(current.gridHeight.toString()) }

    Text(
        "Шаг сетки (1 = обычная клетка)",
        color = MainTextColor,
        modifier = Modifier.fillMaxWidth(),
    )
    NumberField("Ширина (0.1 – 20)", gridWidth) { gridWidth = it }
    Spacer(Modifier.height(10.dp))
    NumberField("Высота (0.1 – 20)", gridHeight) { gridHeight = it }
    Spacer(Modifier.height(14.dp))
    Text("Цвет фона", color = MainTextColor, modifier = Modifier.fillMaxWidth())
    Spacer(Modifier.height(8.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(0xFF292B30, 0xFF17191D, 0xFFF6F6F7, 0xFF286FE8, 0xFF2E7D4F, 0xFF8E3B46).forEach {
            value ->
            val color = value.toInt()
            Box(
                Modifier.size(36.dp)
                    .clip(CircleShape)
                    .background(Color(color))
                    .border(
                        width = if (background == color) 3.dp else 1.dp,
                        color = if (background == color) BlueColor else SecondaryTextColor,
                        shape = CircleShape,
                    )
                    .clickable {
                        background = color
                        hex = String.format(Locale.US, "#%06X", color and 0xFFFFFF)
                    }
            )
        }
    }
    OutlinedTextField(
        value = hex,
        onValueChange = {
            hex = it.take(7)
            if (hex.matches(Regex("#[0-9a-fA-F]{6}"))) {
                background = android.graphics.Color.parseColor(hex)
            }
        },
        modifier = Modifier.fillMaxWidth(),
        label = { Text("HEX") },
        singleLine = true,
    )
    Spacer(Modifier.height(10.dp))
    NumberField("Макс. радиус в клетках (пусто = ∞)", radius) { radius = it }
    Spacer(Modifier.height(10.dp))
    ToggleRow("Multiplayer (на двоих)", multiplayer) { multiplayer = it }
    AnimatedVisibility(visible = multiplayer) {
        Column {
            MenuButton("Режим: ${modeTitle(mode)}") { modes = !modes }
            AnimatedVisibility(visible = modes) {
                Column {
                    listOf(MODE_REALTIME, MODE_FAST, MODE_TBS).forEach { value ->
                        MenuButton(modeTitle(value), DarkColor, Color.White) {
                            mode = value
                            modes = false
                        }
                    }
                }
            }
        }
    }
    AnimatedVisibility(visible = multiplayer && mode == MODE_TBS) {
        Column {
            ToggleRow("Поворачивать камеру при смене хода", turnRotate) { turnRotate = it }
            AnimatedVisibility(visible = turnRotate) {
                NumberField("На сколько градусов (-360 – 360)", turnAngle) { turnAngle = it }
            }
        }
    }
    ToggleRow("Передвижение по полю", pan) { pan = it }
    ToggleRow("Зум", zoom) { zoom = it }
    AnimatedVisibility(visible = zoom) {
        Column {
            NumberField("Мин. зум", minZoom) { minZoom = it }
            Spacer(Modifier.height(10.dp))
            NumberField("Макс. зум", maxZoom) { maxZoom = it }
        }
    }
    MenuButton("Сохранить", BlueColor, Color.White) {
        val radiusValue = parseNumber(radius)
        val low = parseNumber(minZoom)
        val high = parseNumber(maxZoom)
        val stepX = parseNumber(gridWidth)?.takeIf { it in 0.1f..20f }
        val stepY = parseNumber(gridHeight)?.takeIf { it in 0.1f..20f }
        when {
            stepX == null || stepY == null -> error = "Шаг сетки: от 0.1 до 20"
            radius.isNotBlank() && (radiusValue == null || radiusValue < 0f) ->
                error = "Радиус: число от 0 или пусто"
            zoom && (low == null || high == null || low < 0.1f || high > 10f || low > high) ->
                error = "Зум: от 0.1 до 10, минимум не больше максимума"
            else ->
                onSave(
                    current.copy(
                        multiplayer = multiplayer,
                        mode = mode,
                        turnRotate = turnRotate,
                        turnAngle = parseNumber(turnAngle)?.coerceIn(-360f, 360f) ?: 180f,
                        gridWidth = stepX,
                        gridHeight = stepY,
                        background = background,
                        maxRadius = radiusValue,
                        panEnabled = pan,
                        zoomEnabled = zoom,
                        minZoom = if (zoom) low ?: current.minZoom else current.minZoom,
                        maxZoom = if (zoom) high ?: current.maxZoom else current.maxZoom,
                    )
                )
        }
    }
    PanelMessage(error, true)
}

@Composable
private fun PerspectiveForm(current: ProjectSettings, onSave: (ProjectSettings) -> Unit) {
    var is3d by remember { mutableStateOf(current.is3d) }
    var rotationX by remember { mutableStateOf(current.rotationX) }
    var rotationY by remember { mutableStateOf(current.rotationY) }
    var rotationZ by remember { mutableStateOf(current.rotationZ) }

    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        ActionButton(
            text = "2D",
            modifier = Modifier.weight(1f).height(46.dp),
            background = if (!is3d) BlueColor else SoftBlueColor,
            textColor = if (!is3d) Color.White else BlueColor,
        ) {
            is3d = false
        }
        ActionButton(
            text = "3D",
            modifier = Modifier.weight(1f).height(46.dp),
            background = if (is3d) BlueColor else SoftBlueColor,
            textColor = if (is3d) Color.White else BlueColor,
        ) {
            // Without a tilt 3D looks the same as 2D, so give a starting angle
            if (!is3d && rotationX == 0f && rotationY == 0f) rotationX = 30f
            is3d = true
        }
    }

    AnimatedVisibility(visible = is3d) {
        Column {
            AngleSlider("Поворот Z", rotationZ, 180f) { rotationZ = it }
            AngleSlider("Поворот Y", rotationY, 50f) { rotationY = it }
            AngleSlider("Поворот X", rotationX, 50f) { rotationX = it }
            MenuButton("Сбросить углы") {
                rotationX = 0f
                rotationY = 0f
                rotationZ = 0f
            }
        }
    }

    MenuButton("Сохранить", BlueColor, Color.White) {
        onSave(
            current.copy(
                is3d = is3d,
                rotationX = rotationX,
                rotationY = rotationY,
                rotationZ = rotationZ,
            )
        )
    }
}

@Composable
private fun AngleSlider(label: String, value: Float, limit: Float, onChange: (Float) -> Unit) {
    Spacer(Modifier.height(10.dp))
    Text("$label: ${value.roundToInt()}°", color = MainTextColor, fontSize = 14.sp)
    Slider(
        value = value,
        onValueChange = onChange,
        valueRange = -limit..limit,
        modifier = Modifier.fillMaxWidth(),
    )
}

// ---------- Common elements ----------

@Composable
private fun <T : Any> AnimatedDialog(
    value: T?,
    onDismiss: () -> Unit,
    content: @Composable ColumnScope.(T) -> Unit,
) {
    // Remember the last value, so the panel does not go empty during the close animation
    var last by remember { mutableStateOf(value) }
    if (value != null) last = value
    BackHandler(enabled = value != null, onBack = onDismiss)

    AnimatedVisibility(
        visible = value != null,
        modifier = Modifier.fillMaxSize(),
        enter = fadeIn(tween(180)) + scaleIn(tween(180), initialScale = 0.92f),
        exit = fadeOut(tween(150)) + scaleOut(tween(150), targetScale = 0.95f),
    ) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Box(
                Modifier.fillMaxSize()
                    .background(Color(0x99000000))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onDismiss,
                    )
            )
            MeeplyPanel {
                (value ?: last)?.let { content(it) }
            }
        }
    }
}

@Composable
private fun MenuButton(
    text: String,
    background: Color = SoftBlueColor,
    textColor: Color = BlueColor,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    ActionButton(
        text = text,
        modifier = Modifier.fillMaxWidth().padding(top = 10.dp).height(48.dp),
        background = background,
        textColor = textColor,
        enabled = enabled,
        onClick = onClick,
    )
}

@Composable
private fun ToggleRow(text: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text, color = MainTextColor, fontSize = 15.sp, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

@Composable
private fun SquareButton(
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    content: @Composable () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by
        animateFloatAsState(
            targetValue = if (pressed) 0.9f else 1f,
            animationSpec = tween(90),
            label = "SquareScale",
        )
    Box(
        modifier =
            modifier
                .size(46.dp)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
                .clip(RoundedCornerShape(14.dp))
                .background(DarkColor)
                .clickable(interactionSource = interaction, indication = null, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}

@Composable
private fun ExitButton(modifier: Modifier = Modifier, onClick: () -> Unit) {
    SquareButton(modifier = modifier, onClick = onClick) {
        Canvas(Modifier.size(16.dp)) {
            drawRoundRect(color = Color.White, cornerRadius = CornerRadius(4.dp.toPx()))
        }
    }
}

@Composable
private fun MeeplyPanel(content: @Composable ColumnScope.() -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(0.90f).widthIn(max = 390.dp).imePadding(),
        shape = RoundedCornerShape(22.dp),
        color = PanelBackground,
        shadowElevation = 18.dp,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(22.dp).verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            content = content,
        )
    }
}

@Composable
private fun PanelHeader(title: String, onClose: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            modifier = Modifier.weight(1f),
            color = MainTextColor,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        ActionButton(
            text = "×",
            modifier = Modifier.size(36.dp),
            background = RedColor,
            textColor = Color.White,
            textSize = 25.sp,
            shape = CircleShape,
            onClick = onClose,
        )
    }
}

@Composable
private fun AuthFields(
    username: String,
    password: String,
    onUsernameChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        OutlinedTextField(
            value = username,
            onValueChange = onUsernameChange,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Имя пользователя") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
        )
        OutlinedTextField(
            value = password,
            onValueChange = onPasswordChange,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Пароль") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        )
    }
}

@Composable
private fun PanelMessage(message: String, isError: Boolean) {
    AnimatedVisibility(
        visible = message.isNotBlank(),
        enter = fadeIn(tween(160)),
        exit = fadeOut(tween(120)),
    ) {
        Text(
            text = message,
            modifier = Modifier.fillMaxWidth().padding(top = 14.dp),
            color = if (isError) Color(0xFFB3263A) else Color(0xFF26733D),
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
        )
    }
}

@Composable
private fun rememberAvatarBitmap(selectedUri: Uri?, imageUrl: String?): Bitmap? {
    val context = LocalContext.current
    val bitmap by
        produceState<Bitmap?>(initialValue = null, selectedUri, imageUrl) {
            value =
                withContext(Dispatchers.IO) {
                    try {
                        when {
                            selectedUri != null -> {
                                context.contentResolver.openInputStream(selectedUri)?.use { stream
                                    ->
                                    BitmapFactory.decodeStream(stream)
                                }
                            }
                            !imageUrl.isNullOrBlank() -> {
                                val connection = URL(imageUrl).openConnection() as HttpURLConnection
                                try {
                                    connection.connectTimeout = 8000
                                    connection.readTimeout = 8000
                                    connection.inputStream.use { stream ->
                                        BitmapFactory.decodeStream(stream)
                                    }
                                } finally {
                                    connection.disconnect()
                                }
                            }
                            else -> null
                        }
                    } catch (_: Exception) {
                        null
                    }
                }
        }
    return bitmap
}

@Composable
private fun AvatarPlaceholder(modifier: Modifier = Modifier, color: Color) {
    Canvas(modifier = modifier) {
        drawCircle(
            color = color,
            radius = size.minDimension * 0.19f,
            center = Offset(size.width / 2f, size.height * 0.30f),
        )
        drawOval(
            color = color,
            topLeft = Offset(size.width * 0.13f, size.height * 0.51f),
            size = Size(size.width * 0.74f, size.height * 0.43f),
        )
    }
}

@Composable
private fun ProfileAvatar(
    selectedUri: Uri?,
    imageUrl: String?,
    onClick: () -> Unit,
) {
    val bitmap = rememberAvatarBitmap(selectedUri, imageUrl)
    Box(
        modifier =
            Modifier.size(116.dp).clip(CircleShape).background(AvatarBackground).clickable {
                onClick()
            },
        contentAlignment = Alignment.Center,
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = "Profile image",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
            )
        } else {
            AvatarPlaceholder(Modifier.size(46.dp), Color(0xFF666B73))
        }
    }
}

@Composable
private fun ProfileButton(
    modifier: Modifier = Modifier,
    selectedUri: Uri?,
    imageUrl: String?,
    onClick: () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by
        animateFloatAsState(
            targetValue = if (pressed) 0.93f else 1f,
            animationSpec = tween(100),
            label = "ProfileScale",
        )
    val bitmap = rememberAvatarBitmap(selectedUri, imageUrl)
    Box(
        modifier =
            modifier
                .size(46.dp)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
                .background(Color(0xFF42454C), CircleShape)
                .border(1.5.dp, Color(0xFF777C85), CircleShape)
                .clip(CircleShape)
                .clickable(interactionSource = interaction, indication = null) { onClick() },
        contentAlignment = Alignment.Center,
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = "Profile",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
            )
        } else {
            AvatarPlaceholder(Modifier.size(25.dp), Color(0xFF111318))
        }
    }
}

@Composable
private fun ActionButton(
    text: String,
    modifier: Modifier = Modifier,
    background: Color,
    textColor: Color,
    textSize: TextUnit = 16.sp,
    shape: androidx.compose.ui.graphics.Shape = RoundedCornerShape(12.dp),
    enabled: Boolean = true,
    isLoading: Boolean = false,
    onClick: () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by
        animateFloatAsState(
            targetValue = if (pressed && enabled) 0.97f else 1f,
            animationSpec = tween(90),
            label = "ActionButtonScale",
        )
    Box(
        modifier =
            modifier
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
                .clip(shape)
                .background(if (enabled) background else background.copy(alpha = 0.55f))
                .clickable(
                    interactionSource = interaction,
                    indication = null,
                    enabled = enabled && !isLoading,
                ) {
                    onClick()
                },
        contentAlignment = Alignment.Center,
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(22.dp),
                color = textColor,
                strokeWidth = 2.dp,
            )
        } else {
            Text(
                text = text,
                color = textColor,
                fontSize = textSize,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

private object MeeplyS3 {
    private const val SERVICE = "s3"
    private const val EMPTY_SHA256 =
        "e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855"
    private val dateFormatter =
        DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss'Z'", Locale.US).withZone(ZoneOffset.UTC)
    private val dayFormatter =
        DateTimeFormatter.ofPattern("yyyyMMdd", Locale.US).withZone(ZoneOffset.UTC)

    fun authenticate(
        baseUrl: String,
        credentials: S3Credentials,
        username: String,
        password: String,
        registration: Boolean,
        device: DeviceInfo? = null,
    ): AuthResult {
        val normalized = username.trim().lowercase(Locale.ROOT)
        val profileKey = "$normalized/profile.json"

        if (registration) {
            val existing = getObject(baseUrl, credentials, profileKey)
            if (existing != null) throw IOException("Это имя пользователя уже занято")

            if (device == null) throw IOException("Не удалось определить устройство")
            val deviceKey = "devices/${device.id}.json"
            getObject(baseUrl, credentials, deviceKey)?.let { bytes ->
                val owner = JSONObject(String(bytes, StandardCharsets.UTF_8)).optString("username")
                // If that account no longer exists (you deleted it), the device is free again
                if (getObject(baseUrl, credentials, "$owner/profile.json") != null) {
                    throw IOException(
                        "Нельзя: на этом устройстве уже создан аккаунт «$owner». Войди в него."
                    )
                }
            }
            val record =
                JSONObject()
                    .put("username", normalized)
                    .put("device", device.model)
                    .put("created_at", System.currentTimeMillis())
            putObject(
                baseUrl,
                credentials,
                deviceKey,
                record.toString().toByteArray(StandardCharsets.UTF_8),
                "application/json",
            )

            val passwordSalt = ByteArray(16).also { SecureRandom().nextBytes(it) }
            val passwordHashValue = passwordHash(password, passwordSalt, PBKDF2_ITERATIONS)
            val recoveryCode =
                Base64.encodeToString(
                    ByteArray(24).also { SecureRandom().nextBytes(it) },
                    Base64.URL_SAFE or Base64.NO_PADDING or Base64.NO_WRAP,
                )
            val recoverySalt = ByteArray(16).also { SecureRandom().nextBytes(it) }
            val recoveryHash = passwordHash(recoveryCode, recoverySalt, PBKDF2_ITERATIONS)

            val profile =
                JSONObject()
                    .put("id", normalized)
                    .put("username", normalized)
                    .put("password_salt", Base64.encodeToString(passwordSalt, Base64.NO_WRAP))
                    .put("password_hash", passwordHashValue)
                    .put("password_iterations", PBKDF2_ITERATIONS)
                    .put("recovery_salt", Base64.encodeToString(recoverySalt, Base64.NO_WRAP))
                    .put("recovery_hash", recoveryHash)
                    .put("recovery_iterations", PBKDF2_ITERATIONS)
                    .put("password_plain", password) /* Intentionally stored as plain text. I know it is unsafe, do not touch. */
                    .put("avatar_key", JSONObject.NULL)
                    .put("device", device.model)
                    .put("created_at", System.currentTimeMillis())

            putObject(
                baseUrl,
                credentials,
                profileKey,
                profile.toString().toByteArray(StandardCharsets.UTF_8),
                "application/json",
            )

            return AuthResult(
                user = MeeplyUser(normalized, normalized, null),
                recoveryCode = recoveryCode,
            )
        }

        val profileBytes =
            getObject(baseUrl, credentials, profileKey)
                ?: throw IOException("Аккаунт с таким именем не найден")
        val profile = JSONObject(String(profileBytes, StandardCharsets.UTF_8))
        val saltText = profile.optString("password_salt")
        val storedHash = profile.optString("password_hash")
        val iterations = profile.optInt("password_iterations", PBKDF2_ITERATIONS)
        if (saltText.isBlank() || storedHash.isBlank()) {
            throw IOException("В профиле отсутствуют данные пароля")
        }
        val salt = Base64.decode(saltText, Base64.DEFAULT)
        val candidateHash = passwordHash(password, salt, iterations)
        val matches =
            MessageDigest.isEqual(
                candidateHash.toByteArray(StandardCharsets.UTF_8),
                storedHash.toByteArray(StandardCharsets.UTF_8),
            )
        if (!matches) throw IOException("Неправильное имя пользователя или пароль")

        val avatarKey =
            profile.optString("avatar_key").takeIf {
                it.isNotBlank() && it != "null"
            }
        val avatarUrl = avatarKey?.let { objectUrl(baseUrl, it) }
        return AuthResult(user = MeeplyUser(normalized, normalized, avatarUrl))
    }

    fun recoverPassword(
        baseUrl: String,
        credentials: S3Credentials,
        username: String,
        recoveryCode: String,
        newPassword: String,
    ): String {
        val normalized = username.trim().lowercase(Locale.ROOT)
        val profileKey = "$normalized/profile.json"
        val profileBytes =
            getObject(baseUrl, credentials, profileKey)
                ?: throw IOException("Аккаунт с таким именем не найден")
        val profile = JSONObject(String(profileBytes, StandardCharsets.UTF_8))
        val recoverySaltText = profile.optString("recovery_salt")
        val storedRecoveryHash = profile.optString("recovery_hash")
        val iterations = profile.optInt("recovery_iterations", PBKDF2_ITERATIONS)
        if (recoverySaltText.isBlank() || storedRecoveryHash.isBlank()) {
            throw IOException(
                "Для аккаунта нет кода восстановления. Этот аккаунт нужно восстановить через администратора."
            )
        }
        val recoverySalt = Base64.decode(recoverySaltText, Base64.DEFAULT)
        val candidate = passwordHash(recoveryCode, recoverySalt, iterations)
        if (
            !MessageDigest.isEqual(
                candidate.toByteArray(StandardCharsets.UTF_8),
                storedRecoveryHash.toByteArray(StandardCharsets.UTF_8),
            )
        ) {
            throw IOException("Неверный код восстановления")
        }

        val newPasswordSalt = ByteArray(16).also { SecureRandom().nextBytes(it) }
        val newPasswordHash = passwordHash(newPassword, newPasswordSalt, PBKDF2_ITERATIONS)
        val newRecoveryCode =
            Base64.encodeToString(
                ByteArray(24).also { SecureRandom().nextBytes(it) },
                Base64.URL_SAFE or Base64.NO_PADDING or Base64.NO_WRAP,
            )
        val newRecoverySalt = ByteArray(16).also { SecureRandom().nextBytes(it) }
        val newRecoveryHash = passwordHash(newRecoveryCode, newRecoverySalt, PBKDF2_ITERATIONS)

        profile.remove("password_plain")
        profile.put("password_salt", Base64.encodeToString(newPasswordSalt, Base64.NO_WRAP))
        profile.put("password_hash", newPasswordHash)
        profile.put("password_iterations", PBKDF2_ITERATIONS)
        profile.put("recovery_salt", Base64.encodeToString(newRecoverySalt, Base64.NO_WRAP))
        profile.put("recovery_hash", newRecoveryHash)
        profile.put("recovery_iterations", PBKDF2_ITERATIONS)
        profile.put("password_updated_at", System.currentTimeMillis())

        putObject(
            baseUrl,
            credentials,
            profileKey,
            profile.toString().toByteArray(StandardCharsets.UTF_8),
            "application/json",
        )
        return newRecoveryCode
    }

    fun uploadAvatar(
        baseUrl: String,
        credentials: S3Credentials,
        userId: String,
        imageUri: Uri,
        contentResolver: ContentResolver,
    ): String {
        val mimeType = contentResolver.getType(imageUri) ?: "image/jpeg"
        val extension =
            when (mimeType.lowercase(Locale.ROOT)) {
                "image/png" -> "png"
                "image/webp" -> "webp"
                "image/jpeg",
                "image/jpg" -> "jpg"
                else -> throw IOException("Поддерживаются JPG, PNG и WebP")
            }
        val bytes =
            contentResolver.openInputStream(imageUri)?.use { it.readBytes() }
                ?: throw IOException("Не удалось прочитать изображение")
        if (bytes.isEmpty()) throw IOException("Изображение пустое")
        if (bytes.size > 8 * 1024 * 1024)
            throw IOException("Максимальный размер изображения — 8 МБ")

        val key = "$userId/avatar.$extension"
        putObject(baseUrl, credentials, key, bytes, mimeType)

        val profileBytes =
            getObject(baseUrl, credentials, "$userId/profile.json")
                ?: throw IOException("Не удалось прочитать профиль для обновления аватара")
        val profile = JSONObject(String(profileBytes, StandardCharsets.UTF_8))
        profile.remove("password_plain")
        profile.put("avatar_key", key)
        putObject(
            baseUrl,
            credentials,
            "$userId/profile.json",
            profile.toString().toByteArray(StandardCharsets.UTF_8),
            "application/json",
        )
        return objectUrl(baseUrl, key)
    }

    // Append a line to the end of the file: read the old content first, then save it all together.
    // If reading fails (not 404), an exception is thrown and the file is not overwritten.
    fun sendMessage(
        baseUrl: String,
        credentials: S3Credentials,
        username: String,
        message: String,
    ) {
        val key = "msgs/messages_tdv.txt"
        val old =
            getObject(baseUrl, credentials, key)
                ?.let { String(it, StandardCharsets.UTF_8) }
                .orEmpty()
        val time =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm 'UTC'", Locale.US)
                .withZone(ZoneOffset.UTC)
                .format(Instant.now())
        val line = "[$time] $username: " + message.replace(Regex("[\\r\\n]+"), " ")
        val separator = if (old.isEmpty() || old.endsWith("\n")) "" else "\n"
        putObject(
            baseUrl,
            credentials,
            key,
            (old + separator + line + "\n").toByteArray(StandardCharsets.UTF_8),
            "text/plain",
        )
    }

    // ----- Server games: games/<id>/game.json and games/<id>/images/* -----

    fun listGames(
        baseUrl: String,
        credentials: S3Credentials,
        onProgress: (Float) -> Unit = {},
    ): List<ServerGame> {
        val pattern = Regex("games/([A-Za-z0-9_.-]+)/game\\.json")
        val ids =
            listKeys(baseUrl, credentials, "games/")
                .mapNotNull { pattern.matchEntire(it)?.groupValues?.get(1) }
        // Game descriptions are loaded in parallel
        return parallel(ids, 8, onProgress) { id ->
                // One broken file must not break the whole list
                try {
                    readGame(baseUrl, credentials, id)?.let {
                        ServerGame(id, it.getString("name"), it.getString("owner"))
                    }
                } catch (_: Exception) {
                    null
                }
            }
            .filterNotNull()
            .sortedBy { it.name.lowercase(Locale.ROOT) }
    }

    // Runs the block for every item on several threads and reports progress 0..1
    private fun <T, R> parallel(
        items: List<T>,
        threads: Int,
        onProgress: (Float) -> Unit,
        block: (T) -> R,
    ): List<R> {
        if (items.isEmpty()) return emptyList()
        val pool = Executors.newFixedThreadPool(threads)
        val done = AtomicInteger()
        try {
            val tasks =
                items.map { item ->
                    Callable {
                        val result = block(item)
                        onProgress(done.incrementAndGet().toFloat() / items.size)
                        result
                    }
                }
            return pool.invokeAll(tasks).map { it.get() }
        } catch (e: ExecutionException) {
            throw IOException(e.cause?.message ?: "Ошибка загрузки", e.cause)
        } finally {
            pool.shutdown()
        }
    }

    fun uploadGame(
        baseUrl: String,
        credentials: S3Credentials,
        project: GameProject,
        owner: String,
        onProgress: (Float) -> Unit = {},
    ) {
        // Uploading again by the same author updates the game
        val title = project.name.trim()
        val sameName =
            listGames(baseUrl, credentials).filter {
                it.name.trim().equals(title, ignoreCase = true)
            }
        if (sameName.any { it.owner != owner }) {
            throw IOException("Нельзя: имя «$title» уже занято другим автором")
        }
        val ownId = "$owner-${project.id}"
        // Your own game with the same title is an update, not a second copy
        val id = if (sameName.any { it.id == ownId }) ownId else sameName.firstOrNull()?.id ?: ownId
        val existing = readGame(baseUrl, credentials, id)
        if (existing != null && existing.optString("owner") != owner) {
            throw IOException("Эту игру загрузил другой пользователь")
        }

        val json = ProjectStore.toJson(project)
        val used = mutableSetOf("games/$id/game.json")
        val items = json.imageItems()
        for ((index, item) in items.withIndex()) {
            onProgress(index.toFloat() / (items.size + 1))
            val path = item.optString("image")
            if (path.isEmpty()) continue
            val file = File(path)
            if (!file.exists()) {
                item.remove("image")
                continue
            }
            val key = "games/$id/images/${file.name}"
            if (used.add(key)) {
                putObject(baseUrl, credentials, key, file.readBytes(), "image/png", GAMES_BUCKET)
            }
            item.put("image", key)
        }

        val game =
            JSONObject()
                .put("name", project.name)
                .put("owner", owner)
                .put("uploaded_at", System.currentTimeMillis())
                .put("project", json)
        putObject(
            baseUrl,
            credentials,
            "games/$id/game.json",
            game.toString().toByteArray(StandardCharsets.UTF_8),
            "application/json",
            GAMES_BUCKET,
        )

        // Old images of the previous version are not needed anymore
        listKeys(baseUrl, credentials, "games/$id/")
            .filterNot { it in used }
            .forEach { tryDelete(baseUrl, credentials, it, GAMES_BUCKET) }
    }

    fun downloadGame(
        baseUrl: String,
        credentials: S3Credentials,
        id: String,
        cacheDir: File,
        onProgress: (Float) -> Unit = {},
    ): GameProject {
        val game =
            readGame(baseUrl, credentials, id) ?: throw IOException("Игра уже удалена с сервера")
        val json = game.getJSONObject("project")
        val folder = File(cacheDir, "server_games/$id").apply { mkdirs() }
        val items = json.imageItems()
        val keys =
            items
                .map { it.optString("image") }
                .filter { it.startsWith("games/$id/images/") }
                .distinct()
        onProgress(1f / (keys.size + 1))
        // Image names are unique, so a cached file never needs to be downloaded again
        val files =
            parallel(
                    keys,
                    6,
                    { onProgress((1f + it * keys.size) / (keys.size + 1)) },
                ) { key ->
                    // The file name is taken without folders, so server data cannot write anywhere else
                    val file = File(folder, File(key).name)
                    if (!file.exists() || file.length() == 0L) {
                        getObject(baseUrl, credentials, key, GAMES_BUCKET)?.let { bytes ->
                            val temp = File.createTempFile("img", ".tmp", folder)
                            temp.writeBytes(bytes)
                            if (!temp.renameTo(file)) temp.delete()
                        }
                    }
                    key to file.takeIf { it.exists() }
                }
                .toMap()
        for (item in items) {
            val key = item.optString("image")
            if (key.isEmpty()) continue
            val file = files[key]
            if (file != null) item.put("image", file.absolutePath) else item.remove("image")
        }

        val project = ProjectStore.parseProject(json)
        val s = project.settings
        val minZoom = s.minZoom.coerceIn(0.1f, 10f)
        return project.copy(
            id = "server:$id",
            settings =
                s.copy(
                    gridWidth = s.gridWidth.coerceIn(0.1f, 20f),
                    gridHeight = s.gridHeight.coerceIn(0.1f, 20f),
                    minZoom = minZoom,
                    maxZoom = s.maxZoom.coerceIn(minZoom, 10f),
                ),
        )
    }

    fun deleteGame(baseUrl: String, credentials: S3Credentials, id: String, user: String?) {
        if (user == null) throw IOException("Сначала войди в аккаунт")
        val game = readGame(baseUrl, credentials, id)
        // If game.json is already deleted but images remain, the author can still remove them
        val mine =
            if (game != null) game.optString("owner") == user
            else id.matches(Regex("${Regex.escape(user)}-[0-9a-f-]{36}"))
        if (!mine) throw IOException("Удалить игру может только её создатель")
        // Delete the files listed in game.json even if the server did not return them in the listing
        val known = mutableSetOf("games/$id/game.json")
        game?.optJSONObject("project")?.imageItems()?.forEach {
            val key = it.optString("image")
            if (key.startsWith("games/$id/images/")) known.add(key)
        }
        deleteFolder(baseUrl, credentials, "games/$id/", GAMES_BUCKET, known)
    }

    // Deletes everything in a folder: json first (the game disappears from lists), then images,
    // 8 files at a time. If something remains, throws an error with the reason.
    private fun deleteFolder(
        baseUrl: String,
        credentials: S3Credentials,
        prefix: String,
        bucket: String,
        known: Set<String> = emptySet(),
    ) {
        val images = "${prefix}images/"
        fun listed(): Set<String> =
            (listKeys(baseUrl, credentials, prefix, bucket) +
                    listKeys(baseUrl, credentials, images, bucket))
                .toSet()

        var keys = known + listed()
        var reason = ""
        val pool = Executors.newFixedThreadPool(8)
        try {
            for (attempt in 1..3) {
                val (jsonFiles, others) = keys.partition { it.endsWith(".json") }
                for (group in listOf(jsonFiles, others)) {
                    val tasks = group.map { key ->
                        Callable<String?> {
                            try {
                                deleteObject(baseUrl, credentials, key, bucket)
                                null
                            } catch (e: S3HttpException) {
                                if (e.statusCode == 404) null else e.message
                            } catch (e: IOException) {
                                e.message
                            }
                        }
                    }
                    pool.invokeAll(tasks).forEach { result -> result.get()?.let { reason = it } }
                }
                // Verify with one listing. GET filters out entries that stayed in the listing by mistake
                keys =
                    listed()
                        .filterNot { it.endsWith("/") }
                        .filter { getObject(baseUrl, credentials, it, bucket) != null }
                        .toSet()
                if (keys.isEmpty()) {
                    tryDelete(baseUrl, credentials, images, bucket)
                    tryDelete(baseUrl, credentials, prefix, bucket)
                    return
                }
                Thread.sleep(500L * attempt)
            }
        } finally {
            pool.shutdown()
        }
        val why = reason.ifEmpty { "Сервер ответил OK, но файл остался: ${keys.first()}" }
        throw IOException("Не удалено файлов: ${keys.size}. $why")
    }

    // Leftovers of this user's games that have no game.json anymore. Returns (removed, left)
    fun cleanLeftovers(
        baseUrl: String,
        credentials: S3Credentials,
        user: String,
    ): Pair<Int, Int> {
        val own =
            Regex(
                "games/${Regex.escape(user)}-[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}/.*"
            )
        var removed = 0
        var left = 0
        listKeys(baseUrl, credentials, "games/$user-")
            .filter { own.matches(it) }
            .groupBy { it.split('/')[1] }
            .forEach { (id, keys) ->
                if ("games/$id/game.json" !in keys) {
                    try {
                        deleteFolder(baseUrl, credentials, "games/$id/", GAMES_BUCKET, keys.toSet())
                        removed += keys.size
                    } catch (_: IOException) {
                        left += keys.size
                    }
                }
            }
        return removed to left
    }

    private fun tryDelete(
        baseUrl: String,
        credentials: S3Credentials,
        key: String,
        bucket: String,
    ): Boolean =
        try {
            deleteObject(baseUrl, credentials, key, bucket)
            true
        } catch (_: IOException) {
            false
        }

    // ----- Personal sandbox: <user>/sandbox/<id>/ in the accounts bucket -----

    fun uploadSandbox(
        baseUrl: String,
        credentials: S3Credentials,
        user: String,
        project: GameProject,
    ) {
        val prefix = "$user/sandbox/${project.id}/"
        val existing = listKeys(baseUrl, credentials, prefix, ACCOUNTS_BUCKET).toSet()
        val json = ProjectStore.toJson(project)
        val used = mutableSetOf("${prefix}project.json")
        for (item in json.imageItems()) {
            val path = item.optString("image")
            if (path.isEmpty()) continue
            val file = File(path)
            val key = "${prefix}images/${file.name}"
            if (key !in existing && !file.exists()) {
                item.remove("image")
                continue
            }
            // Image names are unique, do not upload them again
            if (used.add(key) && key !in existing) {
                putObject(baseUrl, credentials, key, file.readBytes(), "image/png")
            }
            item.put("image", key)
        }
        putObject(
            baseUrl,
            credentials,
            "${prefix}project.json",
            json.toString().toByteArray(StandardCharsets.UTF_8),
            "application/json",
        )
        existing
            .filterNot { it in used }
            .forEach { tryDelete(baseUrl, credentials, it, ACCOUNTS_BUCKET) }
    }

    fun downloadSandbox(
        baseUrl: String,
        credentials: S3Credentials,
        user: String,
        filesDir: File,
    ): List<GameProject> {
        val pattern = Regex("${Regex.escape(user)}/sandbox/([A-Za-z0-9-]+)/project\\.json")
        return listKeys(baseUrl, credentials, "$user/sandbox/", ACCOUNTS_BUCKET)
            .filter { pattern.matches(it) }
            .mapNotNull { projectKey ->
                val bytes = getObject(baseUrl, credentials, projectKey) ?: return@mapNotNull null
                val json = JSONObject(String(bytes, StandardCharsets.UTF_8))
                for (item in json.imageItems()) {
                    val key = item.optString("image")
                    if (key.isEmpty()) continue
                    val file = File(filesDir, File(key).name)
                    if (!file.exists()) {
                        getObject(baseUrl, credentials, key)?.let { file.writeBytes(it) }
                    }
                    item.put("image", file.absolutePath)
                }
                ProjectStore.parseProject(json)
            }
    }

    fun deleteSandbox(baseUrl: String, credentials: S3Credentials, user: String, id: String) {
        deleteFolder(baseUrl, credentials, "$user/sandbox/$id/", ACCOUNTS_BUCKET)
    }

    private fun readGame(baseUrl: String, credentials: S3Credentials, id: String): JSONObject? {
        val bytes =
            getObject(baseUrl, credentials, "games/$id/game.json", GAMES_BUCKET) ?: return null
        return JSONObject(String(bytes, StandardCharsets.UTF_8))
    }

    private fun listKeys(
        baseUrl: String,
        credentials: S3Credentials,
        prefix: String,
        bucket: String = GAMES_BUCKET,
    ): List<String> {
        val keys = mutableListOf<String>()
        var token: String? = null
        do {
            // Parameters must be in alphabetical order, otherwise the signature will not match
            val query = buildString {
                token?.let { append("continuation-token=").append(encodeSegment(it)).append('&') }
                append("list-type=2&prefix=").append(encodeSegment(prefix))
            }
            val response =
                execute(
                    baseUrl = baseUrl,
                    credentials = credentials,
                    method = "GET",
                    key = "",
                    bucket = bucket,
                    query = query,
                )
            ensureSuccess(response, "LIST $prefix", bucket)
            val xml = String(response.body, StandardCharsets.UTF_8)
            Regex("<Key>(.*?)</Key>").findAll(xml).forEach { keys.add(unescape(it.groupValues[1])) }
            token =
                Regex("<NextContinuationToken>(.*?)</NextContinuationToken>")
                    .find(xml)
                    ?.groupValues
                    ?.get(1)
                    ?.let { unescape(it) }
        } while (token != null)
        return keys
    }

    private fun unescape(text: String): String =
        text.replace("&lt;", "<").replace("&gt;", ">").replace("&quot;", "\"").replace("&amp;", "&")

    // ----- Friends -----

    // Online = the presence file was updated recently. Only server time is compared
    fun onlineUsers(
        baseUrl: String,
        credentials: S3Credentials,
        users: List<String>,
    ): Set<String> =
        parallel(users, 6, {}) { user ->
                try {
                    val response =
                        execute(
                            baseUrl = baseUrl,
                            credentials = credentials,
                            method = "GET",
                            key = "$user/presence.json",
                        )
                    val age = response.ageMillis
                    user.takeIf { response.statusCode in 200..299 && age != null && age < 60_000 }
                } catch (_: IOException) {
                    null
                }
            }
            .filterNotNull()
            .toSet()

    fun userExists(baseUrl: String, credentials: S3Credentials, user: String): Boolean =
        getObject(baseUrl, credentials, "$user/profile.json") != null

    fun writeAccount(baseUrl: String, credentials: S3Credentials, key: String, json: JSONObject) {
        putObject(
            baseUrl,
            credentials,
            key,
            json.toString().toByteArray(StandardCharsets.UTF_8),
            "application/json",
        )
    }

    fun readAccount(baseUrl: String, credentials: S3Credentials, key: String): JSONObject? =
        getObject(baseUrl, credentials, key)?.let { JSONObject(String(it, StandardCharsets.UTF_8)) }

    fun removeAccount(baseUrl: String, credentials: S3Credentials, key: String) {
        deleteObject(baseUrl, credentials, key)
    }

    // Names from keys like <prefix><name>.json
    fun accountNames(baseUrl: String, credentials: S3Credentials, prefix: String): List<String> =
        listKeys(baseUrl, credentials, prefix, ACCOUNTS_BUCKET)
            .map { it.removePrefix(prefix).removeSuffix(".json") }
            .sorted()

    // ----- Multiplayer: rooms/room-<host>/room.json, <nick>.json, images/* -----

    private fun readRoomJson(
        baseUrl: String,
        credentials: S3Credentials,
        key: String,
    ): JSONObject? =
        getObject(baseUrl, credentials, key, MULTIPLAYER_BUCKET)?.let {
            JSONObject(String(it, StandardCharsets.UTF_8))
        }

    private fun writeRoomJson(
        baseUrl: String,
        credentials: S3Credentials,
        key: String,
        json: JSONObject,
    ) {
        putObject(
            baseUrl,
            credentials,
            key,
            json.toString().toByteArray(StandardCharsets.UTF_8),
            "application/json",
            MULTIPLAYER_BUCKET,
        )
    }

    fun readPlayer(
        baseUrl: String,
        credentials: S3Credentials,
        roomId: String,
        user: String,
    ): JSONObject? = readRoomJson(baseUrl, credentials, "rooms/$roomId/$user.json")

    fun writePlayer(
        baseUrl: String,
        credentials: S3Credentials,
        roomId: String,
        user: String,
        json: JSONObject,
    ) {
        writeRoomJson(baseUrl, credentials, "rooms/$roomId/$user.json", json)
    }

    fun roomSession(baseUrl: String, credentials: S3Credentials, roomId: String): String? =
        readRoomJson(baseUrl, credentials, "rooms/$roomId/room.json")?.optString("session")

    fun roomPlayers(baseUrl: String, credentials: S3Credentials, roomId: String): List<String> =
        readRoomJson(baseUrl, credentials, "rooms/$roomId/room.json")
            ?.optJSONArray("players")
            ?.let { list -> (0 until list.length()).map { list.getString(it) } } ?: emptyList()

    fun createRoom(
        baseUrl: String,
        credentials: S3Credentials,
        roomId: String,
        project: GameProject,
        host: String,
        invited: List<String>,
    ): String {
        val session = UUID.randomUUID().toString()
        val json = ProjectStore.toJson(project)
        val used = mutableSetOf<String>()
        for (item in json.imageItems()) {
            val path = item.optString("image")
            if (path.isEmpty()) continue
            val file = File(path)
            if (!file.exists()) {
                item.remove("image")
                continue
            }
            val key = "rooms/$roomId/images/${file.name}"
            if (used.add(key)) {
                putObject(
                    baseUrl,
                    credentials,
                    key,
                    file.readBytes(),
                    "image/png",
                    MULTIPLAYER_BUCKET,
                )
            }
            item.put("image", key)
        }
        writeRoomJson(
            baseUrl,
            credentials,
            "rooms/$roomId/room.json",
            JSONObject()
                .put("session", session)
                .put("host", host)
                .put("players", JSONArray((listOf(host) + invited).distinct()))
                .put("project", json),
        )
        listKeys(baseUrl, credentials, "rooms/$roomId/images/", MULTIPLAYER_BUCKET)
            .filterNot { it in used }
            .forEach { tryDelete(baseUrl, credentials, it, MULTIPLAYER_BUCKET) }
        return session
    }

    // A player joined: add them to the room member list
    fun updateRoomPlayers(
        baseUrl: String,
        credentials: S3Credentials,
        roomId: String,
        players: List<String>,
    ) {
        val key = "rooms/$roomId/room.json"
        val room = readRoomJson(baseUrl, credentials, key) ?: return
        room.put("players", JSONArray(players.distinct()))
        writeRoomJson(baseUrl, credentials, key, room)
    }

    fun downloadRoom(
        baseUrl: String,
        credentials: S3Credentials,
        roomId: String,
        cacheDir: File,
    ): Triple<String, GameProject, List<String>>? {
        val room = readRoomJson(baseUrl, credentials, "rooms/$roomId/room.json") ?: return null
        val json = room.getJSONObject("project")
        val folder = File(cacheDir, "rooms").apply { mkdirs() }
        for (item in json.imageItems()) {
            val key = item.optString("image")
            if (key.isEmpty()) continue
            val file = File(folder, File(key).name)
            if (!file.exists() && key.startsWith("rooms/$roomId/images/")) {
                getObject(baseUrl, credentials, key, MULTIPLAYER_BUCKET)?.let {
                    file.writeBytes(it)
                }
            }
            item.put("image", file.absolutePath)
        }
        val project = ProjectStore.parseProject(json)
        val s = project.settings
        val minZoom = s.minZoom.coerceIn(0.1f, 10f)
        val safe =
            s.copy(
                gridWidth = s.gridWidth.coerceIn(0.1f, 20f),
                gridHeight = s.gridHeight.coerceIn(0.1f, 20f),
                minZoom = minZoom,
                maxZoom = s.maxZoom.coerceIn(minZoom, 10f),
            )
        val players =
            room.optJSONArray("players")?.let { list ->
                (0 until list.length()).map { list.getString(it) }
            } ?: listOf(room.optString("host"))
        return Triple(room.getString("session"), project.copy(settings = safe), players.distinct())
    }

    private fun objectUrl(baseUrl: String, key: String): String {
        return baseUrl.trimEnd('/') + "/" + ACCOUNTS_BUCKET + "/" + encodePath(key)
    }

    private fun getObject(
        baseUrl: String,
        credentials: S3Credentials,
        key: String,
        bucket: String = ACCOUNTS_BUCKET,
    ): ByteArray? {
        val response =
            execute(
                baseUrl = baseUrl,
                credentials = credentials,
                method = "GET",
                key = key,
                bucket = bucket,
            )
        if (response.statusCode == 404) return null
        ensureSuccess(response, "GET $key", bucket)
        return response.body
    }

    private fun putObject(
        baseUrl: String,
        credentials: S3Credentials,
        key: String,
        body: ByteArray,
        contentType: String,
        bucket: String = ACCOUNTS_BUCKET,
    ) {
        val response =
            execute(
                baseUrl = baseUrl,
                credentials = credentials,
                method = "PUT",
                key = key,
                body = body,
                contentType = contentType,
                bucket = bucket,
            )
        ensureSuccess(response, "PUT $key", bucket)
    }

    private fun deleteObject(
        baseUrl: String,
        credentials: S3Credentials,
        key: String,
        bucket: String = ACCOUNTS_BUCKET,
    ) {
        val response =
            execute(
                baseUrl = baseUrl,
                credentials = credentials,
                method = "DELETE",
                key = key,
                bucket = bucket,
            )
        ensureSuccess(response, "DELETE $key", bucket)
    }

    private data class S3Response(
        val statusCode: Int,
        val body: ByteArray,
        val errorText: String,
        // Server "Date" minus "Last-Modified"
        val ageMillis: Long? = null,
    )

    private class S3HttpException(
        val statusCode: Int,
        message: String,
    ) : IOException(message)

    private fun ensureSuccess(
        response: S3Response,
        operation: String,
        bucket: String = ACCOUNTS_BUCKET,
    ) {
        if (response.statusCode in 200..299) return
        val message =
            when (response.statusCode) {
                301,
                307 -> "RustFS перенаправляет S3-запрос. Проверь endpoint и HTTP/HTTPS."
                403 ->
                    "S3: доступ запрещён. Проверь Access Key, Secret Key и права на бакет $bucket."
                404 -> "S3: бакет или объект не найден. Проверь наличие $bucket."
                409,
                412 -> "Объект уже существует или условная запись отклонена."
                501 ->
                    "RustFS вернул 501 на S3-операцию $operation. Убедись, что endpoint указывает на S3 API :9000, а не на Console/API gateway."
                else ->
                    "S3 HTTP ${response.statusCode} при операции $operation: ${response.errorText.take(250)}"
            }
        throw S3HttpException(response.statusCode, message)
    }

    // RustFS itself asks to retry on 503
    private fun execute(
        baseUrl: String,
        credentials: S3Credentials,
        method: String,
        key: String,
        body: ByteArray = ByteArray(0),
        contentType: String? = null,
        bucket: String = ACCOUNTS_BUCKET,
        query: String = "",
    ): S3Response {
        var attempt = 1
        while (true) {
            val response =
                executeOnce(
                    baseUrl,
                    credentials,
                    method,
                    key,
                    body,
                    contentType,
                    bucket,
                    query,
                )
            if (response.statusCode !in listOf(500, 502, 503) || attempt >= 4) return response
            Thread.sleep(700L * attempt)
            attempt++
        }
    }

    private fun executeOnce(
        baseUrl: String,
        credentials: S3Credentials,
        method: String,
        key: String,
        body: ByteArray = ByteArray(0),
        contentType: String? = null,
        bucket: String = ACCOUNTS_BUCKET,
        query: String = "",
    ): S3Response {
        val cleanBase = baseUrl.trimEnd('/')
        val path = if (key.isEmpty()) bucket else "$bucket/${encodePath(key)}"
        val urlString = "$cleanBase/$path" + if (query.isEmpty()) "" else "?$query"
        val url = URL(urlString)
        val connection = (url.openConnection() as HttpURLConnection)
        val payloadHash = sha256Hex(body)
        val now = Instant.now()
        val amzDate = dateFormatter.format(now)
        val dateStamp = dayFormatter.format(now)
        val host = buildString {
            append(url.host.lowercase(Locale.ROOT))
            if (url.port != -1 && url.port != url.defaultPort) append(":${url.port}")
        }
        val headers = sortedMapOf<String, String>()
        headers["host"] = host
        if (contentType != null) headers["content-type"] = contentType
        headers["x-amz-content-sha256"] = payloadHash
        headers["x-amz-date"] = amzDate

        val canonicalHeaders =
            headers.entries.joinToString(separator = "") {
                "${it.key}:${it.value.trim()}\n"
            }
        val signedHeaders = headers.keys.joinToString(";")
        val canonicalUri = url.path.ifBlank { "/" }
        val canonicalRequest = buildString {
            append(method).append('\n')
            append(canonicalUri).append('\n')
            append(query).append('\n')
            append(canonicalHeaders).append('\n')
            append(signedHeaders).append('\n')
            append(payloadHash)
        }
        val scope = "$dateStamp/$S3_REGION/$SERVICE/aws4_request"
        val stringToSign =
            "AWS4-HMAC-SHA256\n$amzDate\n$scope\n${sha256Hex(canonicalRequest.toByteArray(StandardCharsets.UTF_8))}"
        val signingKey = signingKey(credentials.secretKey, dateStamp)
        val signature =
            hex(hmacSha256(signingKey, stringToSign.toByteArray(StandardCharsets.UTF_8)))
        val authorization =
            "AWS4-HMAC-SHA256 Credential=${credentials.accessKey}/$scope, SignedHeaders=$signedHeaders, Signature=$signature"

        try {
            connection.requestMethod = method
            connection.connectTimeout = 15000
            connection.readTimeout = 20000
            connection.useCaches = false
            connection.setRequestProperty("Authorization", authorization)
            connection.setRequestProperty("x-amz-date", amzDate)
            connection.setRequestProperty("x-amz-content-sha256", payloadHash)
            connection.setRequestProperty("Accept", "application/json, application/xml, */*")
            if (contentType != null) connection.setRequestProperty("Content-Type", contentType)
            if (method == "PUT") {
                connection.doOutput = true
                connection.setFixedLengthStreamingMode(body.size)
                connection.outputStream.use { output ->
                    output.write(body)
                    output.flush()
                }
            }
            val status = connection.responseCode
            val stream = if (status in 200..299) connection.inputStream else connection.errorStream
            val responseBytes = stream?.use { it.readBytes() } ?: ByteArray(0)
            val errorText = String(responseBytes, StandardCharsets.UTF_8)
            val serverNow = connection.date
            val modified = connection.lastModified
            val age = if (serverNow > 0 && modified > 0) serverNow - modified else null
            return S3Response(status, responseBytes, errorText, age)
        } catch (e: IOException) {
            throw IOException("S3 connection failed: ${e.message ?: e.javaClass.simpleName}", e)
        } finally {
            if (bucket == ACCOUNTS_BUCKET) connection.disconnect()
        }
    }

    private fun passwordHash(password: String, salt: ByteArray, iterations: Int): String {
        val spec = PBEKeySpec(password.toCharArray(), salt, iterations, 256)
        return try {
            val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
            Base64.encodeToString(factory.generateSecret(spec).encoded, Base64.NO_WRAP)
        } finally {
            spec.clearPassword()
        }
    }

    private fun signingKey(secret: String, dateStamp: String): ByteArray {
        val kDate =
            hmacSha256(
                ("AWS4" + secret).toByteArray(StandardCharsets.UTF_8),
                dateStamp.toByteArray(StandardCharsets.UTF_8),
            )
        val kRegion = hmacSha256(kDate, S3_REGION.toByteArray(StandardCharsets.UTF_8))
        val kService = hmacSha256(kRegion, SERVICE.toByteArray(StandardCharsets.UTF_8))
        return hmacSha256(kService, "aws4_request".toByteArray(StandardCharsets.UTF_8))
    }

    private fun hmacSha256(key: ByteArray, data: ByteArray): ByteArray {
        val mac = Mac.getInstance("HmacSHA256")
        mac.init(SecretKeySpec(key, "HmacSHA256"))
        return mac.doFinal(data)
    }

    private fun sha256Hex(data: ByteArray): String {
        return hex(MessageDigest.getInstance("SHA-256").digest(data))
    }

    private fun hex(bytes: ByteArray): String {
        val chars = "0123456789abcdef".toCharArray()
        val output = CharArray(bytes.size * 2)
        for (i in bytes.indices) {
            val v = bytes[i].toInt() and 0xFF
            output[i * 2] = chars[v ushr 4]
            output[i * 2 + 1] = chars[v and 0x0F]
        }
        return String(output)
    }

    private fun encodePath(path: String): String {
        return path.split('/').joinToString("/") { encodeSegment(it) }
    }

    private fun encodeSegment(value: String): String {
        val bytes = value.toByteArray(StandardCharsets.UTF_8)
        val out = StringBuilder()
        for (b in bytes) {
            val c = b.toInt() and 0xFF
            val unreserved =
                (c in 0x41..0x5A) ||
                    (c in 0x61..0x7A) ||
                    (c in 0x30..0x39) ||
                    c == 0x2D ||
                    c == 0x5F ||
                    c == 0x2E ||
                    c == 0x7E
            if (unreserved) out.append(c.toChar())
            else
                out.append('%')
                    .append("0123456789ABCDEF"[c ushr 4])
                    .append("0123456789ABCDEF"[c and 0x0F])
        }
        return out.toString()
    }
}
