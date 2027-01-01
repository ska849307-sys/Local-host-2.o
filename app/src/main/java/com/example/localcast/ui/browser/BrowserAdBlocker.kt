package com.example.localcast.ui.browser

import android.content.Context
import android.net.Uri
import android.util.Log
import android.webkit.WebResourceResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.ByteArrayInputStream
import java.io.File
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Brave Shields-style multi-layer Ad, Popup, Betting-Redirect, Video-Ad & Anti-Adblock Blocker.
 *
 * Layers:
 * 1. Live community filter lists (OISD small, AdAway, Peter Lowe) downloaded & cached locally
 *    on a background thread (instant built-in fallback works offline from millisecond 0).
 * 2. Network-level request blocking with stealth HTTP 200 empty responses (avoids
 *    net::ERR_BLOCKED_BY_CLIENT errors that trigger "Ad blocker detected" walls).
 * 3. Strict cross-domain popup/popunder/betting-redirect guard in shouldOverrideUrlLoading
 *    (stops Parimatch / 1xBet / casino / rotating-domain hijacks even when triggered by user taps).
 * 4. Document-start JS shield (via WebViewCompat.addDocumentStartJavaScript across ALL frames &
 *    cross-origin video iframes!) blocking window.open, hidden <a target="_blank"> clicks,
 *    location.assign/replace ad hijacks, click-jack overlays, pre-roll/mid-roll video ads,
 *    and anti-adblock modal walls.
 */
object BrowserAdBlocker {

    private const val TAG = "BrowserAdBlocker"
    private const val CACHE_FILE_NAME = "brave_shield_domains_v2.txt"
    private const val CACHE_MAX_AGE_MS = 24L * 60L * 60L * 1000L
    private const val MAX_DYNAMIC_DOMAINS = 90_000

    private val dynamicLoadStarted = AtomicBoolean(false)
    private val dynamicBlockedDomains: MutableSet<String> = ConcurrentHashMap.newKeySet()

    @Volatile
    var loadedRuleCount: Int = 0
        private set

    // Recently explicitly-navigated URLs (typed in URL bar or clicked bookmark) — never block user intent
    private val allowedUserUrls: ConcurrentHashMap<String, Long> = ConcurrentHashMap()

    private val filterClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(8, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .followRedirects(true)
            .build()
    }

    // Reliable, fast, low-false-positive public plain-text ad/tracker/popup filter lists
    private val remoteFilterListUrls = listOf(
        "https://pgl.yoyo.org/adservers/serverlist.php?hostformat=plain&showintro=0&mimetype=plaintext",
        "https://adaway.org/hosts.txt",
        "https://small.oisd.nl/domainswild"
    )

    private val transparentGifBytes: ByteArray = byteArrayOf(
        0x47, 0x49, 0x46, 0x38, 0x39, 0x61, 0x01, 0x00,
        0x01, 0x00, 0x80.toByte(), 0x00, 0x00, 0x00, 0x00, 0x00,
        0xFF.toByte(), 0xFF.toByte(), 0xFF.toByte(), 0x21, 0xF9.toByte(), 0x04, 0x01, 0x00,
        0x00, 0x00, 0x00, 0x2C, 0x00, 0x00, 0x00, 0x00,
        0x01, 0x00, 0x01, 0x00, 0x00, 0x02, 0x01, 0x44,
        0x00, 0x3B
    )

    // Built-in core ad, tracker, popunder, video-ad & gambling/casino redirect domains (works offline)
    private val blockedDomainSuffixes: Set<String> = hashSetOf(
        // Google / YouTube / Display Ads
        "doubleclick.net",
        "googlesyndication.com",
        "googleadservices.com",
        "adservice.google.com",
        "adservice.google.co.in",
        "pagead2.googlesyndication.com",
        "imasdk.googleapis.com",
        "tpc.googlesyndication.com",
        "google-analytics.com",
        "googletagmanager.com",
        "googletagservices.com",
        "2mdn.net",
        "adsense.com",
        "admob.com",
        // Popunder / Streaming-site Popup & Redirect Networks
        "popads.net",
        "popcash.net",
        "propellerads.com",
        "propellerclick.com",
        "adsterra.com",
        "highperformanceformat.com",
        "highcpmrevenuegate.com",
        "effectivegatecpm.com",
        "topcreativeformat.com",
        "profitableratecpm.com",
        "exoclick.com",
        "exosrv.com",
        "syndication.exoclick.com",
        "realsrv.com",
        "juicyads.com",
        "trafficjunky.net",
        "trafficfactory.biz",
        "clickadu.com",
        "monetag.com",
        "alwingulla.com",
        "nap5k.com",
        "thaudray.com",
        "gizokraijaw.net",
        "hilltopads.net",
        "admaven.com",
        "ad-maven.com",
        "onclickalgo.com",
        "onclickads.net",
        "onclickmax.com",
        "onclkds.com",
        "tsyndicate.com",
        "acscdn.com",
        "adcash.com",
        "bidvertiser.com",
        "ero-advertising.com",
        "plugrush.com",
        "a-ads.com",
        "coinzilla.com",
        "mellowads.com",
        "popmyads.com",
        "popunder.net",
        "popundertotal.com",
        "adskeeper.co.uk",
        "adskeeper.com",
        "galaksion.com",
        "richads.com",
        "evadav.com",
        "pushground.com",
        "pushub.net",
        "pushengage.com",
        "notix.io",
        "izooto.com",
        "onesignal.com",
        "clksite.com",
        "clkrev.com",
        "clkmg.com",
        "adsco.re",
        "adtrue.com",
        "pemsrv.com",
        "magsrv.com",
        "tsyndicate.com",
        "twinrdsrv.com",
        "jads.co",
        "adxpansion.com",
        "adxadserv.com",
        "trafficstars.com",
        "kadam.net",
        "adspyglass.com",
        "popupsmart.com",
        "optinmonster.com",
        "s101.tv",
        "ptgncdn.com",
        "bvtpk.com",
        "rtbhouse.com",
        "c1exchange.com",
        "mybestmv.com",
        "syndication.realsrv.com",
        "a.magsrv.com",
        "a.realsrv.com",
        "go.reebr.com",
        "go.mnaspm.com",
        "creative.xlviiirdr.com",
        "stripchat.com",
        "chaturbate.com",
        "bongacams.com",
        "livejasmin.com",
        "camsoda.com",
        "jerkmate.com",
        // Betting / Casino Popup Redirect Domains (commonly injected on Indian movie/anime sites)
        "parimatch.com",
        "parimatch.in",
        "pari-match.com",
        "pari-matchin.com",
        "parimatchglobal.com",
        "pmsport.in",
        "pm-aff.com",
        "1xbet.com",
        "1xbet.in",
        "1x-bet.com",
        "1win.com",
        "1win.pro",
        "1win.run",
        "1winaff.com",
        "mostbet.com",
        "mostbet.in",
        "melbet.com",
        "melbet.in",
        "4rabet.com",
        "4rabet.in",
        "pin-up.casino",
        "pinup.bet",
        "dafabet.com",
        "betway.com",
        "betway.in",
        "bet365.com",
        "linebet.com",
        "megapari.com",
        "batery.in",
        "baterybet.in",
        "rajabets.com",
        "stake.com",
        "stake.bet",
        "roobet.com",
        "bc.game",
        "fairplay.club",
        "lottoland.asia",
        "casinodays.com",
        "leovegas.com",
        "jeetwin.com",
        "crickex.com",
        "khelraja.com",
        "indibet.in",
        "fun88.com",
        "paripesa.com",
        "22bet.com",
        "betwinner.com",
        "vbet.com",
        "ggbet.com",
        "10cric.com",
        "purewin.com",
        "jungleerummy.com",
        "rummycircle.com",
        "rummyculture.com",
        "a23.com",
        // Native / Programmatic / Banner Networks
        "taboola.com",
        "outbrain.com",
        "mgid.com",
        "revcontent.com",
        "adnxs.com",
        "rubiconproject.com",
        "pubmatic.com",
        "openx.net",
        "criteo.com",
        "criteo.net",
        "adform.net",
        "smartadserver.com",
        "media.net",
        "sharethrough.com",
        "triplelift.com",
        "casalemedia.com",
        "indexww.com",
        "adsrvr.org",
        "adroll.com",
        "amazon-adsystem.com",
        "advertising.com",
        "adtech.de",
        "adtechus.com",
        "yieldmo.com",
        "sovrn.com",
        "lijit.com",
        "zemanta.com",
        "undertone.com",
        "contextweb.com",
        "quantserve.com",
        "scorecardresearch.com",
        "moatads.com",
        "adsafeprotected.com",
        "doubleverify.com",
        "serving-sys.com",
        "flashtalking.com",
        "bidswitch.net",
        "bluekai.com",
        "demdex.net",
        "rlcdn.com",
        "krxd.net",
        "turn.com",
        // Video Pre-Roll / VAST / VPAID Ad Servers
        "spotxchange.com",
        "spotx.tv",
        "teads.tv",
        "connatix.com",
        "springserve.com",
        "fwmrm.net",
        "innovid.com",
        "vidible.tv",
        "aniview.com",
        "brid.tv",
        "vidoomy.com",
        "playwire.com",
        "nitropay.com",
        "ezoic.net",
        "ezojs.com",
        "mediavine.com",
        "raptive.com",
        "adthrive.com",
        "snigelweb.com",
        "freestar.io",
        "setupad.com",
        "infolinks.com",
        "chitikads.com",
        "chitika.net",
        "buysellads.com",
        "carbonads.net",
        "zedo.com",
        "exponential.com",
        "tribalfusion.com",
        "adblade.com",
        "propeller-tracking.com",
        "vdo.ai",
        "primis.tech",
        "ex.co",
        "minutemedia.com",
        "streamrail.com",
        "lkqd.net",
        "tremorhub.com",
        "stickyadstv.com",
        "videoplaza.tv",
        "adcolony.com",
        "applovin.com",
        "unityads.unity3d.com",
        "vungle.com",
        "ironsrc.com",
        "chartboost.com",
        "tapjoy.com",
        // Anti-Adblock / Telemetry / Cryptojacking
        "blockadblock.com",
        "fuckadblock.com",
        "admiral.com",
        "getadmiral.com",
        "coinhive.com",
        "coin-hive.com",
        "jsecoin.com",
        "cryptoloot.pro",
        "hotjar.com",
        "mouseflow.com",
        "clarity.ms",
        "mixpanel.com",
        "amplitude.com",
        "branch.io",
        "appsflyer.com",
        "adjust.com"
    )

    // Keywords catching rotating clone domains of betting/casino/popunder advertisers (e.g. parimatch-xyz123.shop)
    private val blockedBrandKeywords = Regex(
        "(parimatch|pari-match|1xbet|1x-bet|1win|mostbet|melbet|4rabet|fourrabet|pin-?up\\.|dafabet|betway|bet365|linebet|megapari|baterybet|rajabets|roobet|bc\\.game|fairplay|mahadevbook|casinodays|leovegas|jeetwin|crickex|khelraja|indibet|fun88|paripesa|22bet|betwinner|10cric|jungleerummy|rummycircle|rummyculture|aviator-?game|stripchat|chaturbate|bongacams|livejasmin|jerkmate|popunder|popads|popcash|adsterra|exoclick|clickadu|monetag|propellerads|admaven|hilltopads|highperformanceformat|effectivegatecpm|profitableratecpm)",
        RegexOption.IGNORE_CASE
    )

    // Disposable TLDs heavily abused by popunder redirect gateways when bouncing cross-origin
    private val suspiciousRedirectTlds: Set<String> = hashSetOf(
        "cfd", "sbs", "rest", "icu", "monster", "buzz", "click", "top", "cam", "cyou", "lat", "bond", "qpon", "quest", "skin", "vip", "bet", "casino"
    )

    // Safe hosts we NEVER block so search, login, CAPTCHA, CDNs & videos keep working
    private val safeHostSuffixes: Set<String> = hashSetOf(
        "google.com",
        "google.co.in",
        "youtube.com",
        "youtu.be",
        "ytimg.com",
        "ggpht.com",
        "googlevideo.com",
        "gstatic.com",
        "googleapis.com",
        "googleusercontent.com",
        "recaptcha.net",
        "hcaptcha.com",
        "challenges.cloudflare.com",
        "fonts.googleapis.com",
        "fonts.gstatic.com",
        "wikipedia.org",
        "wikimedia.org",
        "archive.org",
        "github.com",
        "githubusercontent.com",
        "stackoverflow.com",
        "reddit.com",
        "themoviedb.org"
    )

    // Subresource URL path/query signatures for banner, popunder, redirect & video ads
    private val blockedSubresourcePatterns: List<Regex> = listOf(
        Regex("/pagead/", RegexOption.IGNORE_CASE),
        Regex("/ptracking(?:\\?|$)", RegexOption.IGNORE_CASE),
        Regex("/api/stats/ads(?:\\?|$)", RegexOption.IGNORE_CASE),
        Regex("/youtubei/v1/player/ad_break", RegexOption.IGNORE_CASE),
        Regex("/get_midroll_info", RegexOption.IGNORE_CASE),
        Regex("/ad_status\\.js", RegexOption.IGNORE_CASE),
        Regex("/adsbygoogle\\.js", RegexOption.IGNORE_CASE),
        Regex("/ima3\\.js", RegexOption.IGNORE_CASE),
        Regex("/vast(?:\\.xml|\\?)", RegexOption.IGNORE_CASE),
        Regex("/vpaid(?:\\.js|\\?)", RegexOption.IGNORE_CASE),
        Regex("/popunder(?:\\.|/|\\?|-|_)", RegexOption.IGNORE_CASE),
        Regex("/pop(?:up|js)?\\.js(?:\\?|$)", RegexOption.IGNORE_CASE),
        Regex("/prebid(?:\\.|/|\\?|-|_)", RegexOption.IGNORE_CASE),
        Regex("/adserver/", RegexOption.IGNORE_CASE),
        Regex("/adframe(?:\\.|/|\\?)", RegexOption.IGNORE_CASE),
        Regex("/afu\\.php", RegexOption.IGNORE_CASE),
        Regex("/ads/(?:banner|popup|video|preroll|midroll|overlay)", RegexOption.IGNORE_CASE),
        Regex("/fuckadblock|blockadblock|adblock(?:er)?-detect|anti-?adblock", RegexOption.IGNORE_CASE),
        Regex("(?:\\?|&)(?:ad_?type|adformat|zoneid|clickid|subid|popunder|banner_id)=", RegexOption.IGNORE_CASE)
    )

    private val popupRedirectQueryPattern = Regex(
        "(?:\\?|&)(?:clickid|click_id|zoneid|zone_id|subid|sub_id|aff_id|affid|campaign_id|banner_id|popunder|ad_id|pub_id|btag|utm_source=pop|utm_medium=pop)=",
        RegexOption.IGNORE_CASE
    )

    private val popupRedirectPathPattern = Regex(
        "/(?:afu\\.php|popunder|click\\.php|redirect\\.php|go\\.php|out\\.php|track/click|lp/casino|lp/aviator|bonus/ipl|promo/bet)",
        RegexOption.IGNORE_CASE
    )

    /**
     * Marks a URL as explicitly typed or chosen by the user so the anti-hijack shield won't block it.
     */
    fun allowUserTypedUrl(rawUrl: String?) {
        val host = extractHost(rawUrl) ?: return
        val root = extractRegistrableDomain(host)
        allowedUserUrls[root] = System.currentTimeMillis()
    }

    private fun isRecentlyAllowedByUser(host: String): Boolean {
        val root = extractRegistrableDomain(host)
        val ts = allowedUserUrls[root] ?: return false
        return (System.currentTimeMillis() - ts) < 60_000L
    }

    /**
     * Loads cached real community ad-block filter lists immediately, then refreshes once every 24h.
     */
    suspend fun ensureFilterListsLoaded(context: Context) {
        if (!dynamicLoadStarted.compareAndSet(false, true)) return
        withContext(Dispatchers.IO) {
            try {
                val cacheFile = File(context.filesDir, CACHE_FILE_NAME)
                if (cacheFile.exists() && cacheFile.length() > 10_000L) {
                    val count = loadDomainsFromFile(cacheFile)
                    Log.i(TAG, "Loaded $count cached Brave Shield domains")
                    if (System.currentTimeMillis() - cacheFile.lastModified() < CACHE_MAX_AGE_MS) {
                        loadedRuleCount = blockedDomainSuffixes.size + dynamicBlockedDomains.size
                        return@withContext
                    }
                }

                val collected = HashSet<String>(50_000)
                for (url in remoteFilterListUrls) {
                    if (collected.size >= MAX_DYNAMIC_DOMAINS) break
                    try {
                        val req = Request.Builder()
                            .url(url)
                            .header("User-Agent", "Mozilla/5.0 LocalCast-Shield")
                            .build()
                        filterClient.newCall(req).execute().use { resp ->
                            if (resp.isSuccessful) {
                                resp.body?.charStream()?.buffered()?.useLines { lines ->
                                    for (rawLine in lines) {
                                        if (collected.size >= MAX_DYNAMIC_DOMAINS) break
                                        val domain = parseFilterDomainLine(rawLine) ?: continue
                                        if (!hostMatches(domain, safeHostSuffixes)) {
                                            collected.add(domain)
                                        }
                                    }
                                }
                            }
                        }
                    } catch (e: Throwable) {
                        Log.w(TAG, "Filter list fetch skipped ($url): ${e.message}")
                    }
                }

                if (collected.isNotEmpty()) {
                    dynamicBlockedDomains.addAll(collected)
                    loadedRuleCount = blockedDomainSuffixes.size + dynamicBlockedDomains.size
                    runCatching {
                        cacheFile.bufferedWriter().use { w ->
                            for (d in collected) {
                                w.write(d)
                                w.newLine()
                            }
                        }
                    }
                    Log.i(TAG, "Updated Brave Shield list: ${dynamicBlockedDomains.size} live domains")
                } else {
                    loadedRuleCount = blockedDomainSuffixes.size + dynamicBlockedDomains.size
                }
            } catch (e: Throwable) {
                Log.w(TAG, "Filter list loader error: ${e.message}")
                dynamicLoadStarted.set(false)
            }
        }
    }

    private fun loadDomainsFromFile(file: File): Int {
        var added = 0
        runCatching {
            file.bufferedReader().useLines { lines ->
                for (line in lines) {
                    val d = line.trim().lowercase()
                    if (d.isNotEmpty() && d.contains('.') && !d.startsWith("#")) {
                        if (dynamicBlockedDomains.add(d)) added++
                        if (dynamicBlockedDomains.size >= MAX_DYNAMIC_DOMAINS) break
                    }
                }
            }
        }
        return added
    }

    private fun parseFilterDomainLine(rawLine: String): String? {
        var line = rawLine.trim()
        if (line.isEmpty() || line.startsWith("#") || line.startsWith("!") || line.startsWith("[")) return null
        // Strip inline comments
        val hashIdx = line.indexOf('#')
        if (hashIdx > 0) line = line.substring(0, hashIdx).trim()
        // Handle hosts format: "0.0.0.0 domain.com" or "127.0.0.1 domain.com"
        if (line.startsWith("0.0.0.0") || line.startsWith("127.0.0.1")) {
            val parts = line.split(Regex("\\s+"))
            line = parts.getOrNull(1) ?: return null
        }
        // Handle wildcard domains format: "*.domain.com"
        if (line.startsWith("*.")) line = line.substring(2)
        // Handle EasyList domain format: "||domain.com^"
        if (line.startsWith("||")) {
            line = line.substring(2)
            val endIdx = line.indexOfAny(charArrayOf('^', '/', '$', '*'))
            if (endIdx > 0) line = line.substring(0, endIdx)
        }
        line = line.lowercase().trimEnd('.')
        if (line.length < 4 || line.length > 100 || !line.contains('.')) return null
        if (line == "localhost" || line.contains(' ') || line.contains('/') || line.contains('*')) return null
        return line
    }

    private fun extractHost(rawUrl: String?): String? {
        if (rawUrl.isNullOrBlank()) return null
        return try {
            Uri.parse(rawUrl).host?.lowercase()?.trimEnd('.')
        } catch (_: Throwable) {
            null
        }
    }

    private fun extractRegistrableDomain(host: String): String {
        val parts = host.lowercase().trimEnd('.').split('.').filter { it.isNotEmpty() }
        if (parts.size <= 2) return host
        val secondLast = parts[parts.size - 2]
        val last = parts[parts.size - 1]
        // Handle multi-part ccTLDs like .co.in, .com.au, .co.uk
        if (last.length == 2 && (secondLast == "co" || secondLast == "com" || secondLast == "org" || secondLast == "net" || secondLast == "in")) {
            return parts.takeLast(3).joinToString(".")
        }
        return parts.takeLast(2).joinToString(".")
    }

    private fun hostMatches(host: String, domainSet: Set<String>): Boolean {
        val h = host.lowercase().trimEnd('.')
        if (h.isEmpty() || domainSet.isEmpty()) return false
        if (domainSet.contains(h)) return true
        var dot = h.indexOf('.')
        while (dot != -1 && dot < h.length - 1) {
            val suffix = h.substring(dot + 1)
            if (domainSet.contains(suffix)) return true
            dot = h.indexOf('.', dot + 1)
        }
        return false
    }

    private fun isBlockedHost(host: String): Boolean {
        if (hostMatches(host, blockedDomainSuffixes)) return true
        if (hostMatches(host, dynamicBlockedDomains)) return true
        if (blockedBrandKeywords.containsMatchIn(host)) return true
        return false
    }

    private fun isSafeWhitelisted(host: String, url: String): Boolean {
        if (host.equals("imasdk.googleapis.com", ignoreCase = true)) return false
        if (host.equals("pagead2.googlesyndication.com", ignoreCase = true)) return false
        if (host.equals("googleadservices.com", ignoreCase = true) || host.endsWith(".googleadservices.com", ignoreCase = true)) return false
        if (host.equals("doubleclick.net", ignoreCase = true) || host.endsWith(".doubleclick.net", ignoreCase = true)) return false
        if (url.contains("/recaptcha", ignoreCase = true)) return true
        if (url.contains("/pagead/", ignoreCase = true) || url.contains("/api/stats/ads", ignoreCase = true) || url.contains("/get_midroll_info", ignoreCase = true)) {
            return false
        }
        return hostMatches(host, safeHostSuffixes)
    }

    private fun looksLikeRealMediaSegment(url: String): Boolean {
        val clean = url.substringBefore('?').substringBefore('#').lowercase()
        return clean.endsWith(".m3u8") ||
            clean.endsWith(".mpd") ||
            clean.endsWith(".ts") ||
            clean.endsWith(".m4s") ||
            clean.endsWith(".mp4") ||
            clean.endsWith(".webm") ||
            clean.endsWith(".mkv") ||
            clean.endsWith(".vtt") ||
            clean.endsWith(".srt")
    }

    fun shouldBlockRequest(rawUrl: String?, isMainFrame: Boolean): Boolean {
        if (rawUrl.isNullOrBlank()) return false
        val uri = try {
            Uri.parse(rawUrl)
        } catch (_: Throwable) {
            return false
        }
        val scheme = uri.scheme?.lowercase() ?: return false
        if (scheme != "http" && scheme != "https") return false
        val host = uri.host?.lowercase()?.trimEnd('.') ?: return false

        if (isSafeWhitelisted(host, rawUrl)) return false

        if (isMainFrame) {
            if (isRecentlyAllowedByUser(host)) return false
            return isBlockedHost(host) || popupRedirectPathPattern.containsMatchIn(rawUrl)
        }

        if (isBlockedHost(host)) return true

        // Allow genuine video playback segments unless served from a blocked ad domain above
        if (looksLikeRealMediaSegment(rawUrl)) return false

        val pathAndQuery = (uri.encodedPath.orEmpty()) + (uri.encodedQuery?.let { "?$it" }.orEmpty())
        return blockedSubresourcePatterns.any { it.containsMatchIn(pathAndQuery) }
    }

    /**
     * Strong anti-hijack navigation filter called from shouldOverrideUrlLoading.
     * Stops rotating popup/betting sites (like Parimatch, 1xBet, Mostbet, etc.) even if
     * triggered by clicking a video play button on a movie/anime website.
     */
    fun shouldBlockNavigation(
        targetUrl: String?,
        currentPageUrl: String?,
        hasGesture: Boolean,
        isRedirect: Boolean
    ): String? {
        if (targetUrl.isNullOrBlank()) return null
        val targetUri = try {
            Uri.parse(targetUrl)
        } catch (_: Throwable) {
            return null
        }
        val scheme = targetUri.scheme?.lowercase() ?: return null
        if (scheme != "http" && scheme != "https") return "Blocked external redirect"

        val targetHost = targetUri.host?.lowercase()?.trimEnd('.') ?: return null
        if (isRecentlyAllowedByUser(targetHost)) return null
        if (isSafeWhitelisted(targetHost, targetUrl)) return null

        // 1) Known ad / tracker / betting / casino domain OR brand keyword
        if (isBlockedHost(targetHost)) {
            return targetHost
        }

        // 2) Ad-network click/popup URL path or query parameters
        if (popupRedirectQueryPattern.containsMatchIn(targetUrl) || popupRedirectPathPattern.containsMatchIn(targetUrl)) {
            return targetHost
        }

        val currentHost = extractHost(currentPageUrl).orEmpty()
        val isCrossDomain = currentHost.isNotEmpty() &&
            extractRegistrableDomain(targetHost) != extractRegistrableDomain(currentHost)

        if (isCrossDomain) {
            // 3) Zero-gesture automatic JS/meta cross-domain hijack (e.g. window.location = 'https://promo...')
            if (!hasGesture) {
                return targetHost
            }
            // 4) HTTP 301/302 bounce redirect to suspicious disposable TLD
            val tld = targetHost.substringAfterLast('.', "")
            if (isRedirect && suspiciousRedirectTlds.contains(tld)) {
                return targetHost
            }
            // 5) Direct jump to disposable casino/ad TLD from a different website
            if (tld == "bet" || tld == "casino") {
                return targetHost
            }
        }

        return null
    }

    /**
     * Returns a stealth HTTP 200 empty response matching the requested resource type
     * so anti-adblock checks don't observe blocked network errors.
     */
    fun buildBlockedResponse(rawUrl: String?): WebResourceResponse {
        val clean = rawUrl?.substringBefore('?')?.substringBefore('#')?.lowercase().orEmpty()
        val (mime, body) = when {
            clean.endsWith(".js") || clean.endsWith(".mjs") ->
                "application/javascript" to "/* blocked */(function(){})();".toByteArray(Charsets.UTF_8)
            clean.endsWith(".css") ->
                "text/css" to ByteArray(0)
            clean.endsWith(".json") ->
                "application/json" to "{}".toByteArray(Charsets.UTF_8)
            clean.endsWith(".xml") || clean.contains("vast") ->
                "application/xml" to "<VAST version=\"3.0\"></VAST>".toByteArray(Charsets.UTF_8)
            clean.endsWith(".png") || clean.endsWith(".jpg") || clean.endsWith(".jpeg") ||
                clean.endsWith(".gif") || clean.endsWith(".webp") || clean.endsWith(".svg") ->
                "image/gif" to transparentGifBytes
            else ->
                "text/plain" to ByteArray(0)
        }
        return WebResourceResponse(
            mime,
            "UTF-8",
            200,
            "OK",
            mapOf(
                "Cache-Control" to "no-store",
                "Access-Control-Allow-Origin" to "*"
            ),
            ByteArrayInputStream(body)
        )
    }

    /**
     * Brave Shields document_start scriptlet (runs in main page AND all cross-origin video iframes
     * BEFORE the site's first script executes!):
     * - Intercepts window.open, hidden <a target="_blank">.click(), location.assign/replace hijacks
     * - Blocks inline betting/casino/popunder redirects
     * - Cosmetic CSS filtering (banners, sticky footers, overlays, YouTube ad layers)
     * - Video pre-roll/mid-roll auto-skipper & muted fast-forwarder
     * - Removes transparent click-jack overlays sitting on top of movie players
     * - Anti-adblock variable spoofing & "Ad blocker detected" wall dismissal
     */
    val BRAVE_SHIELD_JS: String = """
        (function() {
            try {
                if (window.__lcBraveShieldInjected) {
                    window.__lcBraveShieldActive = true;
                    return;
                }
                window.__lcBraveShieldInjected = true;
                window.__lcBraveShieldActive = true;

                var lcAdUrlRe = /(parimatch|pari-match|1xbet|1x-bet|1win|mostbet|melbet|4rabet|pin-?up|dafabet|betway|bet365|linebet|megapari|batery|rajabets|roobet|bc\.game|fairplay|casinodays|leovegas|jeetwin|crickex|khelraja|indibet|fun88|paripesa|22bet|betwinner|10cric|jungleerummy|rummycircle|aviator|popads|popcash|propeller|adsterra|exoclick|juicyads|trafficjunky|clickadu|monetag|admaven|onclick|hilltopads|doubleclick|googlesyndication|googleadservices|tsyndicate|adcash|highperformanceformat|effectivegatecpm|profitableratecpm|galaksion|richads|evadav|stripchat|chaturbate|bongacams|jerkmate|clickid=|zoneid=|subid=|aff_id=|popunder|afu\.php)/i;

                function lcNotifyBlocked(label) {
                    try {
                        if (window.LocalCastVideoBridge) {
                            if (window.LocalCastVideoBridge.reportBlockedPopup && label) {
                                window.LocalCastVideoBridge.reportBlockedPopup(String(label));
                            } else if (window.LocalCastVideoBridge.reportBlockedAd) {
                                window.LocalCastVideoBridge.reportBlockedAd();
                            }
                        }
                    } catch (_) {}
                }

                function lcIsSameHost(url) {
                    try {
                        var p = new URL(String(url || ''), window.location.href);
                        return p.hostname === window.location.hostname;
                    } catch (_) {
                        return false;
                    }
                }

                function lcHostLabel(url) {
                    try {
                        return new URL(String(url || ''), window.location.href).hostname || 'popup';
                    } catch (_) {
                        return 'popup';
                    }
                }

                function lcShouldBlockUrl(url) {
                    var u = String(url || '').trim();
                    if (!u) return true;
                    var low = u.toLowerCase();
                    if (low === 'about:blank' || low.indexOf('javascript:') === 0) return true;
                    if (lcAdUrlRe.test(low)) return true;
                    return false;
                }

                var lcDummyWin = {
                    closed: true,
                    focus: function() {},
                    blur: function() {},
                    close: function() {},
                    postMessage: function() {},
                    location: { href: '', assign: function() {}, replace: function() {} },
                    document: { write: function() {}, open: function() {}, close: function() {} }
                };

                // 1) Block window.open() popups & popunders BEFORE site scripts run
                var origOpen = window.open;
                window.__lcOrigWindowOpen = origOpen;
                window.open = function(url) {
                    if (!window.__lcBraveShieldActive) {
                        return origOpen ? origOpen.apply(window, arguments) : null;
                    }
                    var u = String(url || '');
                    if (lcShouldBlockUrl(u) || !lcIsSameHost(u)) {
                        lcNotifyBlocked(lcHostLabel(u));
                        return lcDummyWin;
                    }
                    return origOpen ? origOpen.apply(window, arguments) : null;
                };

                // 2) Block script-synthesized clicks on hidden <a target="_blank"> ad traps
                if (typeof HTMLAnchorElement !== 'undefined' && HTMLAnchorElement.prototype) {
                    var origAnchorClick = HTMLAnchorElement.prototype.click;
                    HTMLAnchorElement.prototype.click = function() {
                        if (window.__lcBraveShieldActive) {
                            var href = this.getAttribute('href') || this.href || '';
                            var target = (this.getAttribute('target') || '').toLowerCase();
                            if (lcAdUrlRe.test(href) || (target === '_blank' && href && !lcIsSameHost(href))) {
                                lcNotifyBlocked(lcHostLabel(href));
                                return;
                            }
                        }
                        return origAnchorClick.apply(this, arguments);
                    };
                }

                // 3) Stop click events on external ad/popup <a target="_blank"> anchors in capture phase
                document.addEventListener('click', function(e) {
                    if (!window.__lcBraveShieldActive) return;
                    var node = e.target;
                    while (node && node.tagName !== 'A') node = node.parentElement;
                    if (!node) return;
                    var href = node.getAttribute('href') || node.href || '';
                    var target = (node.getAttribute('target') || '').toLowerCase();
                    if (href && (lcAdUrlRe.test(href) || (target === '_blank' && !lcIsSameHost(href)))) {
                        e.preventDefault();
                        e.stopImmediatePropagation();
                        lcNotifyBlocked(lcHostLabel(href));
                    }
                }, true);

                // 4) Intercept location.assign / location.replace to known betting/ad gateways
                try {
                    var origAssign = window.location.assign ? window.location.assign.bind(window.location) : null;
                    if (origAssign) {
                        window.location.assign = function(url) {
                            if (window.__lcBraveShieldActive && lcAdUrlRe.test(String(url || ''))) {
                                lcNotifyBlocked(lcHostLabel(url));
                                return;
                            }
                            return origAssign(url);
                        };
                    }
                    var origReplace = window.location.replace ? window.location.replace.bind(window.location) : null;
                    if (origReplace) {
                        window.location.replace = function(url) {
                            if (window.__lcBraveShieldActive && lcAdUrlRe.test(String(url || ''))) {
                                lcNotifyBlocked(lcHostLabel(url));
                                return;
                            }
                            return origReplace(url);
                        };
                    }
                } catch (_) {}

                // 5) Anti-Adblock stealth spoofing (prevents "Ad blocker detected" scripts)
                var defineReadOnly = function(obj, prop, val) {
                    try {
                        Object.defineProperty(obj, prop, {
                            get: function() { return val; },
                            set: function() {},
                            configurable: true
                        });
                    } catch (_) {
                        try { obj[prop] = val; } catch (__) {}
                    }
                };
                defineReadOnly(window, 'canRunAds', true);
                defineReadOnly(window, 'isAdBlockActive', false);
                defineReadOnly(window, 'adblock', false);
                defineReadOnly(window, 'adBlockEnabled', false);
                defineReadOnly(window, 'adblockDetected', false);
                defineReadOnly(window, 'hasAdblock', false);
                defineReadOnly(window, 'noAdblock', true);

                if (!window.adsbygoogle || !window.adsbygoogle.loaded) {
                    var stubAds = [];
                    stubAds.loaded = true;
                    stubAds.push = function() { return 0; };
                    try { window.adsbygoogle = stubAds; } catch (_) {}
                }

                var stubDetector = {
                    onDetected: function() { return this; },
                    onNotDetected: function(cb) { try { if (typeof cb === 'function') setTimeout(cb, 20); } catch (_) {} return this; },
                    check: function() { return false; },
                    emitEvent: function() { return this; },
                    setOption: function() { return this; }
                };
                ['fuckAdBlock', 'blockAdBlock', 'sniffAdBlock', 'killAdBlock', 'detectAdBlock'].forEach(function(k) {
                    try {
                        if (!window[k] || typeof window[k].onNotDetected !== 'function') {
                            window[k] = stubDetector;
                        }
                    } catch (_) {}
                });

                // 6) Cosmetic CSS filter (banners, sticky footers, popups, native ads, YouTube ad layers)
                function ensureCosmeticCss() {
                    if (!window.__lcBraveShieldActive) return;
                    if (document.getElementById('localcast-brave-shield-css')) return;
                    var parent = document.head || document.documentElement;
                    if (!parent) return;
                    var css = document.createElement('style');
                    css.id = 'localcast-brave-shield-css';
                    css.innerHTML = [
                        'ins.adsbygoogle, [id^="google_ads_"], [id^="div-gpt-ad"], .adsbygoogle,',
                        '[id*="taboola"], .taboola, [id*="outbrain"], .outbrain, .OB-AR,',
                        '.mgbox, [id^="mgid"], .revcontent, [class*="sponsored-widget"],',
                        '.video-ads, .ytp-ad-module, .ytp-ad-overlay-container, .ytp-ad-image-overlay,',
                        '.ytp-ad-player-overlay, .ytp-ad-player-overlay-instream-info,',
                        '[class*="popunder"], [id*="popunder"], .ad-overlay, .ads-overlay,',
                        '.ad-banner, .ad-wrapper, .ad-container, .ad-slot, .sticky-ad, .bottom-ad,',
                        '.interstitial-ad, #interstitial, .floating-ad, .adhesion-ad,',
                        'iframe[src*="doubleclick.net"], iframe[src*="googlesyndication.com"],',
                        'iframe[src*="popads"], iframe[src*="exoclick"], iframe[src*="adsterra"],',
                        'iframe[src*="juicyads"], iframe[src*="trafficjunky"], iframe[src*="clickadu"],',
                        'iframe[src*="propeller"], iframe[src*="monetag"], iframe[src*="taboola"],',
                        'iframe[src*="outbrain"], iframe[src*="mgid"], iframe[src*="parimatch"],',
                        'iframe[src*="1xbet"], iframe[src*="mostbet"], iframe[src*="melbet"],',
                        'a[href*="parimatch"], a[href*="1xbet"], a[href*="mostbet"], a[href*="melbet"],',
                        'a[href*="4rabet"], a[href*="1win"], a[href*="popads"], a[href*="adsterra"]',
                        '{ display: none !important; visibility: hidden !important; pointer-events: none !important; height: 0 !important; min-height: 0 !important; }'
                    ].join(' ');
                    parent.appendChild(css);
                }

                // 7) Remove anti-adblock modal walls & betting overlay screens, restore scrolling
                function clearAntiAdblockAndPopupWalls() {
                    if (!window.__lcBraveShieldActive) return;
                    var phrases = [
                        'ad blocker detected',
                        'adblock detected',
                        'ad-blocker detected',
                        'disable your ad blocker',
                        'disable your adblocker',
                        'turn off your ad blocker',
                        'turn off adblock',
                        'please disable adblock',
                        'detected an ad blocker',
                        'whitelist our site',
                        'festival of winning',
                        'enjoy casino games',
                        'ipl slot bonus'
                    ];
                    var candidates = document.querySelectorAll('div, section, aside, dialog');
                    for (var i = 0; i < candidates.length; i++) {
                        var el = candidates[i];
                        if (!el || el.tagName === 'BODY' || el.tagName === 'HTML') continue;
                        if (el.querySelector && el.querySelector('video, iframe[src*="player"], iframe[src*="embed"]')) continue;
                        var style = window.getComputedStyle ? window.getComputedStyle(el) : null;
                        if (!style) continue;
                        var pos = style.position;
                        var z = parseInt(style.zIndex || '0', 10);
                        if ((pos === 'fixed' || pos === 'absolute' || el.tagName === 'DIALOG') && z >= 50) {
                            var txt = (el.innerText || '').toLowerCase();
                            if (txt.length > 0 && txt.length < 900) {
                                for (var p = 0; p < phrases.length; p++) {
                                    if (txt.indexOf(phrases[p]) !== -1) {
                                        el.style.setProperty('display', 'none', 'important');
                                        el.style.setProperty('visibility', 'hidden', 'important');
                                        el.style.setProperty('pointer-events', 'none', 'important');
                                        if (document.body) {
                                            document.body.style.setProperty('overflow', 'auto', 'important');
                                            document.body.style.setProperty('pointer-events', 'auto', 'important');
                                        }
                                        if (document.documentElement) {
                                            document.documentElement.style.setProperty('overflow', 'auto', 'important');
                                        }
                                        lcNotifyBlocked('overlay');
                                        break;
                                    }
                                }
                            }
                        }
                    }
                }

                // 8) Remove invisible click-jacking overlays sitting over video players (stops 1st-click popups!)
                function removeClickjackOverlays() {
                    if (!window.__lcBraveShieldActive) return;
                    var videos = document.querySelectorAll('video, iframe');
                    if (!videos || videos.length === 0) return;
                    var els = document.querySelectorAll('a, div, span');
                    for (var i = 0; i < els.length; i++) {
                        var el = els[i];
                        if (!el || el.children.length > 2) continue;
                        if (el.tagName === 'A') {
                            var href = el.getAttribute('href') || '';
                            if (href && (lcAdUrlRe.test(href) || ((el.getAttribute('target') || '').toLowerCase() === '_blank' && !lcIsSameHost(href)))) {
                                el.style.setProperty('pointer-events', 'none', 'important');
                                el.style.setProperty('display', 'none', 'important');
                                continue;
                            }
                        }
                        var style = window.getComputedStyle ? window.getComputedStyle(el) : null;
                        if (!style) continue;
                        var pos = style.position;
                        var z = parseInt(style.zIndex || '0', 10);
                        if ((pos === 'fixed' || pos === 'absolute') && z >= 500) {
                            var opacity = parseFloat(style.opacity || '1');
                            var bg = style.backgroundColor || '';
                            var isInvisible = opacity <= 0.08 || bg === 'transparent' || bg === 'rgba(0, 0, 0, 0)';
                            var isHuge = (el.offsetWidth >= window.innerWidth * 0.5 && el.offsetHeight >= window.innerHeight * 0.4);
                            if (isInvisible && isHuge && !el.querySelector('video, input, button')) {
                                el.style.setProperty('pointer-events', 'none', 'important');
                                el.style.setProperty('display', 'none', 'important');
                            }
                        }
                    }
                }

                // 9) Video pre-roll / mid-roll ad skipper & muted fast-forwarder
                function skipVideoAds() {
                    if (!window.__lcBraveShieldActive) return;
                    var skipSelectors = [
                        '.ytp-ad-skip-button',
                        '.ytp-skip-ad-button',
                        '.ytp-ad-skip-button-modern',
                        '.ytp-ad-overlay-close-button',
                        'button[class*="skip-ad" i]',
                        'button[class*="skip_ad" i]',
                        'div[class*="skip-ad" i]',
                        '[id*="skip-ad" i]',
                        '.jw-skip',
                        '.vast-skip-button',
                        '.ima-skip-button'
                    ];
                    for (var s = 0; s < skipSelectors.length; s++) {
                        var btns = document.querySelectorAll(skipSelectors[s]);
                        for (var b = 0; b < btns.length; b++) {
                            try {
                                btns[b].click();
                                lcNotifyBlocked('video ad');
                            } catch (_) {}
                        }
                    }
                    var adPlayer = document.querySelector('.ad-showing, .ad-interrupting');
                    if (adPlayer) {
                        var v = adPlayer.querySelector('video');
                        if (v) {
                            try {
                                v.muted = true;
                                if (isFinite(v.duration) && v.duration > 0) {
                                    v.currentTime = v.duration;
                                } else {
                                    v.playbackRate = 16.0;
                                }
                            } catch (_) {}
                        }
                    }
                }

                function runShieldSweep() {
                    if (!window.__lcBraveShieldActive) return;
                    ensureCosmeticCss();
                    clearAntiAdblockAndPopupWalls();
                    removeClickjackOverlays();
                    skipVideoAds();
                }

                runShieldSweep();
                if (!window.__lcBraveShieldTimer) {
                    window.__lcBraveShieldTimer = setInterval(runShieldSweep, 750);
                }
                if (window.MutationObserver && document.documentElement && !window.__lcBraveObs) {
                    window.__lcBraveObs = new MutationObserver(function() {
                        ensureCosmeticCss();
                    });
                    window.__lcBraveObs.observe(document.documentElement, { childList: true, subtree: true });
                }
            } catch (_) {}
        })();
    """.trimIndent()

    val REMOVE_BRAVE_SHIELD_JS: String = """
        (function() {
            try {
                window.__lcBraveShieldActive = false;
                if (window.__lcBraveShieldTimer) {
                    clearInterval(window.__lcBraveShieldTimer);
                    window.__lcBraveShieldTimer = null;
                }
                if (window.__lcBraveObs) {
                    try { window.__lcBraveObs.disconnect(); } catch (_) {}
                    window.__lcBraveObs = null;
                }
                var css = document.getElementById('localcast-brave-shield-css');
                if (css && css.parentNode) css.parentNode.removeChild(css);
            } catch (_) {}
        })();
    """.trimIndent()
}
