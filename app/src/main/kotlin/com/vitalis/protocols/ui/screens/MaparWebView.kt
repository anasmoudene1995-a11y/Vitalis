package com.vitalis.protocols.ui.screens

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color as AndroidColor
import android.net.Uri
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

private const val MAPAR_BASE_URL = "file:///android_asset/html/"

private fun buildWrappedArticleHtml(
  htmlBody: String,
  isDark: Boolean,
  interactiveMedia: Boolean,
): String {
  val bg = if (isDark) "#0B1918" else "#FFFFFF"
  val fg = if (isDark) "#E6F1EF" else "#1E293B"
  val muted = if (isDark) "#9EC4BD" else "#64748B"
  val border = if (isDark) "#224B45" else "#DCE4EE"
  val cardBg = if (isDark) "#112926" else "#F8FAFC"
  val darkRules =
    if (isDark) {
      """
      body, body.article { background: $bg !important; color: $fg !important; }
      h2, h3, h4, p, li, span, td, th { color: $fg !important; }
      .text-danger, .warning-icon { color: #FCA5A5 !important; }
      .block.light-yellow { background-color: #3D3112 !important; border: 1px solid #85681E !important; }
      .block.light-blue { background-color: #163056 !important; border: 1px solid #2A528F !important; }
      .block.bordered { background-color: $cardBg !important; border-color: #367FE4 !important; }
      .caption, .figure-title { color: $muted !important; }
      .table-responsive table, .table-responsive td, .table-responsive th { border-color: $border !important; background-color: $cardBg !important; }
      .container-figure svg, .container-table img { background: #FFFFFF; border-radius: 10px; padding: 6px; }
      """
    } else {
      """
      body, body.article { background: $bg !important; color: $fg !important; }
      .container-figure svg { background: #FFFFFF; border-radius: 10px; }
      """
    }

  val clickBridgeJs =
    if (interactiveMedia) {
      """
      <script>
      (function() {
        document.addEventListener('click', function(e) {
          var figA = e.target.closest('a[href^="#/figure/"]');
          if (figA) {
            e.preventDefault();
            var id = figA.getAttribute('href').replace('#/figure/', '');
            window.location.href = 'mapar://figure/' + encodeURIComponent(id);
            return;
          }
          var tblA = e.target.closest('a[href^="#/table/"]');
          if (tblA) {
            e.preventDefault();
            var tid = tblA.getAttribute('href').replace('#/table/', '');
            window.location.href = 'mapar://table/' + encodeURIComponent(tid);
            return;
          }
          var svg = e.target.closest('svg');
          if (svg) {
            e.preventDefault();
            var idx = Array.prototype.indexOf.call(document.querySelectorAll('svg'), svg);
            window.location.href = 'mapar://inline_svg/' + idx;
            return;
          }
          var tbl = e.target.closest('.table-responsive');
          if (tbl) {
            var tIdx = Array.prototype.indexOf.call(document.querySelectorAll('.table-responsive'), tbl);
            window.location.href = 'mapar://inline_table/' + tIdx;
          }
        });
      })();
      </script>
      """
    } else {
      ""
    }

  return """
    <!DOCTYPE html>
    <html lang="fr">
    <head>
      <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
      <meta name="viewport" content="width=device-width, initial-scale=1.0">
      <link rel="stylesheet" href="assets/2022/css/mapar.min.css">
      <style>
        html, body {
          margin: 0 !important;
          padding: 12px 14px 36px !important;
          max-width: 100% !important;
          overflow-x: hidden !important;
          font-family: 'IBMPlexSansCond', 'Fira Sans', -apple-system, sans-serif !important;
          line-height: 1.48 !important;
        }
        img, svg { max-width: 100% !important; height: auto !important; display: block; margin: 8px auto; }
        .container, .container-figure, .container-table, .row-fluid, [class*="col-sm-"] {
          width: 100% !important;
          max-width: 100% !important;
          margin: 0 !important;
          padding: 0 !important;
          float: none !important;
        }
        .table-responsive { width: 100%; overflow-x: auto; margin: 10px 0; border-radius: 10px; }
        a[href^="#/figure/"], a[href^="#/table/"] { display: block; cursor: zoom-in; }
        h2 { font-size: 1.15em !important; margin-top: 16px !important; }
        h3 { font-size: 1.04em !important; margin-top: 12px !important; }
        ul.level1, ul.level2, ul.level3 { padding-left: 18px !important; }
        $darkRules
      </style>
    </head>
    <body class="article">
      $htmlBody
      $clickBridgeJs
    </body>
    </html>
  """.trimIndent()
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun MaparArticleWebView(
  htmlBody: String?,
  fontScale: Float,
  isDark: Boolean,
  onFigureClick: (String) -> Unit,
  onTableClick: (String) -> Unit = {},
  modifier: Modifier = Modifier,
) {
  val latestOnFigure by rememberUpdatedState(onFigureClick)
  val latestOnTable by rememberUpdatedState(onTableClick)
  val bodyContent = htmlBody.orEmpty()
  val bgInt = if (isDark) AndroidColor.parseColor("#0B1918") else AndroidColor.WHITE

  AndroidView(
    modifier = modifier.fillMaxSize(),
    factory = { ctx: Context ->
      WebView(ctx).apply {
        setBackgroundColor(bgInt)
        settings.javaScriptEnabled = true
        settings.domStorageEnabled = false
        settings.allowFileAccess = true
        settings.allowContentAccess = false
        settings.builtInZoomControls = true
        settings.displayZoomControls = false
        webViewClient =
          object : WebViewClient() {
            override fun shouldOverrideUrlLoading(
              view: WebView,
              request: WebResourceRequest,
            ): Boolean {
              val url = request.url.toString()
              return when {
                url.startsWith("mapar://figure/") -> {
                  latestOnFigure(Uri.decode(url.removePrefix("mapar://figure/")))
                  true
                }
                url.startsWith("mapar://inline_svg/") -> {
                  latestOnFigure(url)
                  true
                }
                url.startsWith("mapar://table/") -> {
                  latestOnTable(Uri.decode(url.removePrefix("mapar://table/")))
                  true
                }
                url.startsWith("mapar://inline_table/") -> {
                  latestOnTable(url)
                  true
                }
                else -> url.startsWith("http://") || url.startsWith("https://")
              }
            }
          }
      }
    },
    update = { webView ->
      webView.setBackgroundColor(bgInt)
      webView.settings.textZoom = (fontScale * 100f).toInt().coerceIn(75, 180)
      val tag = Pair(bodyContent, isDark)
      if (webView.tag != tag) {
        webView.tag = tag
        val wrapped = buildWrappedArticleHtml(bodyContent, isDark = isDark, interactiveMedia = true)
        webView.loadDataWithBaseURL(MAPAR_BASE_URL, wrapped, "text/html", "UTF-8", null)
      }
    },
  )
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun MaparZoomableDialog(
  title: String,
  htmlOrSvgContent: String,
  isDark: Boolean,
  onDismiss: () -> Unit,
) {
  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Surface(
      modifier = Modifier.fillMaxSize(),
      color = MaterialTheme.colorScheme.background,
    ) {
      Column(modifier = Modifier.fillMaxSize()) {
        Row(
          modifier =
            Modifier.fillMaxWidth()
              .background(MaterialTheme.colorScheme.surfaceContainer)
              .statusBarsPadding()
              .padding(horizontal = 16.dp, vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = title,
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.SemiBold,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = "Pincez avec deux doigts pour zoomer · Glissez pour déplacer",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          IconButton(onClick = onDismiss) {
            Icon(Icons.Rounded.Close, contentDescription = "Fermer le plein écran")
          }
        }

        val bgHex = if (isDark) "#0B1918" else "#FFFFFF"
        val fgHex = if (isDark) "#E6F1EF" else "#1E293B"
        val zoomHtml =
          """
          <!DOCTYPE html>
          <html lang="fr">
          <head>
            <meta charset="UTF-8">
            <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=6.0, user-scalable=yes">
            <link rel="stylesheet" href="assets/2022/css/mapar.min.css">
            <style>
              body { margin: 0; padding: 14px; background: $bgHex; color: $fgHex; }
              svg, img { max-width: 100%; height: auto; background: #FFFFFF; border-radius: 10px; padding: 6px; }
              .table-responsive { overflow: auto; background: #FFFFFF; color: #1E293B; border-radius: 10px; padding: 8px; }
            </style>
          </head>
          <body>$htmlOrSvgContent</body>
          </html>
          """.trimIndent()

        AndroidView(
          modifier = Modifier.fillMaxSize().weight(1f),
          factory = { ctx ->
            WebView(ctx).apply {
              settings.javaScriptEnabled = false
              settings.allowFileAccess = true
              settings.builtInZoomControls = true
              settings.displayZoomControls = false
              settings.useWideViewPort = true
              settings.loadWithOverviewMode = true
              loadDataWithBaseURL(MAPAR_BASE_URL, zoomHtml, "text/html", "UTF-8", null)
            }
          },
          update = { wv ->
            if (wv.tag != zoomHtml) {
              wv.tag = zoomHtml
              wv.loadDataWithBaseURL(MAPAR_BASE_URL, zoomHtml, "text/html", "UTF-8", null)
            }
          },
        )
      }
    }
  }
}
