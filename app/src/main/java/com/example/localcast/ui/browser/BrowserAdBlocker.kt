package com.example.localcast.ui.browser

import android.net.Uri
import android.webkit.WebResourceResponse
import java.io.ByteArrayInputStream

/**
 * Brave Shields-inspired Ad, Popup, Video Ad & Anti-Adblock Protection for the TV Google Browser.
 *
 * Layers:
 * 1. Network-level host & URL pattern blocking returning stealth HTTP 200 empty responses
 *    (prevents net::ERR_BLOCKED_BY_CLIENT errors that trigger anti-adblock detectors).
 * 2. Redirect / popunder domain blocking for shouldOverrideUrlLoading.
 * 3. Cosmetic CSS filtering + popup/window.open blocking + HTML5/video pre-roll ad skipping
 *    + invisible video click-jack overlay removal + common anti-adblock wall bypass JS.
 */
object BrowserAdBlocker {

    private val transparentGifBytes: ByteArray = byteArrayOf(
        0x47, 0x49, 0x46, 0x38, 0x39, 0x61, 0x01, 0x00,
        0x01, 0x00, 0x80.toByte(), 0x00, 0x00, 0x00, 0x00, 0x00,
        0xFF.toByte(), 0xFF.toByte(), 0xFF.toByte(), 0x21, 0xF9.toByte(), 0x04, 0x01, 0x00,
        0x00, 0x00, 0x00, 0x2C, 0x00, 0x00, 0x00, 0x00,
        0x01, 0x00, 0x01, 0x00, 0x00, 0x02, 0x01, 0x44,
        0x00, 0x3B
    )

    // Major ad networks, video ad servers (VAST/VPAID/IMA), popunder networks & trackers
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
        // Popunder / Streaming-site Popup Networks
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

    // Strict redirect/popup networks blocked even on main-frame navigation
    private val redirectPopupDomains: Set<String> = hashSetOf(
        "popads.net",
        "popcash.net",
        "propellerads.com",
        "propellerclick.com",
        "adsterra.com",
        "highperformanceformat.com",
        "highcpmrevenuegate.com",
        "effectivegatecpm.com",
        "profitableratecpm.com",
        "clickadu.com",
        "monetag.com",
        "alwingulla.com",
        "nap5k.com",
        "thaudray.com",
        "hilltopads.net",
        "admaven.com",
        "ad-maven.com",
        "onclickalgo.com",
        "onclickads.net",
        "onclickmax.com",
        "onclkds.com",
        "exoclick.com",
        "realsrv.com",
        "tsyndicate.com",
        "adcash.com",
        "popmyads.com",
        "popunder.net",
        "popundertotal.com",
        "galaksion.com",
        "richads.com",
        "evadav.com",
        "doubleclick.net",
        "googleadservices.com"
    )

    // Safe hosts we must NEVER block so sites, login, CAPTCHA, CDNs & videos keep working
    private val safeHostSuffixes: Set<String> = hashSetOf(
        "gstatic.com",
        "googleapis.com",
        "googleusercontent.com",
        "recaptcha.net",
        "hcaptcha.com",
        "challenges.cloudflare.com",
        "fonts.googleapis.com",
        "fonts.gstatic.com"
    )

    // Subresource URL path/query signatures for banner, popunder, and video ads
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
        Regex("/prebid(?:\\.|/|\\?|-|_)", RegexOption.IGNORE_CASE),
        Regex("/adserver/", RegexOption.IGNORE_CASE),
        Regex("/adframe(?:\\.|/|\\?)", RegexOption.IGNORE_CASE),
        Regex("/ads/(?:banner|popup|video|preroll|midroll|overlay)", RegexOption.IGNORE_CASE),
        Regex("/fuckadblock|blockadblock|adblock(?:er)?-detect|anti-?adblock", RegexOption.IGNORE_CASE),
        Regex("(?:\\?|&)ad_?type=", RegexOption.IGNORE_CASE),
        Regex("(?:\\?|&)adformat=", RegexOption.IGNORE_CASE)
    )

    private fun hostMatches(host: String, domainSet: Set<String>): Boolean {
        val h = host.lowercase().trimEnd('.')
        if (h.isEmpty()) return false
        if (domainSet.contains(h)) return true
        var dot = h.indexOf('.')
        while (dot != -1 && dot < h.length - 1) {
            val suffix = h.substring(dot + 1)
            if (domainSet.contains(suffix)) return true
            dot = h.indexOf('.', dot + 1)
        }
        return false
    }

    private fun isSafeWhitelisted(host: String, url: String): Boolean {
        if (host.equals("imasdk.googleapis.com", ignoreCase = true)) return false
        if (url.contains("/recaptcha", ignoreCase = true)) return true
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
        val host = uri.host?.lowercase() ?: return false

        if (isSafeWhitelisted(host, rawUrl)) return false

        if (isMainFrame) {
            return hostMatches(host, redirectPopupDomains)
        }

        if (hostMatches(host, blockedDomainSuffixes)) return true

        // Don't accidentally block real video playback streams unless served from a blocked ad domain above
        if (looksLikeRealMediaSegment(rawUrl)) return false

        val pathAndQuery = (uri.encodedPath.orEmpty()) + (uri.encodedQuery?.let { "?$it" }.orEmpty())
        return blockedSubresourcePatterns.any { it.containsMatchIn(pathAndQuery) }
    }

    fun isBlockedPopupRedirect(rawUrl: String?): Boolean {
        if (rawUrl.isNullOrBlank()) return false
        val host = try {
            Uri.parse(rawUrl).host?.lowercase().orEmpty()
        } catch (_: Throwable) {
            ""
        }
        if (host.isEmpty()) return false
        return hostMatches(host, redirectPopupDomains)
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
     * Brave Shields-style scriptlet:
     * - Cosmetic CSS hiding ads & popups (keeps video & controls safe)
     * - Popup / popunder window.open interception
     * - Video ad auto-skipper & muted fast-forwarder
     * - Transparent click-jack overlay remover over movie players
     * - Anti-adblock variable spoofing & "Ad blocker detected" wall dismissal
     */
    val BRAVE_SHIELD_JS: String = """
        (function() {
            try {
                window.__lcBraveShieldActive = true;

                // 1) Cosmetic CSS filter (hides banners, sticky footers, popups, native ads)
                if (!document.getElementById('localcast-brave-shield-css')) {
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
                        'iframe[src*="outbrain"], iframe[src*="mgid"]',
                        '{ display: none !important; visibility: hidden !important; pointer-events: none !important; height: 0 !important; min-height: 0 !important; }'
                    ].join(' ');
                    (document.head || document.documentElement).appendChild(css);
                }

                // 2) Popup / popunder window.open blocker
                if (!window.__lcOrigWindowOpen) {
                    window.__lcOrigWindowOpen = window.open;
                    window.open = function(url, name, specs) {
                        if (!window.__lcBraveShieldActive) {
                            return window.__lcOrigWindowOpen.apply(window, arguments);
                        }
                        try {
                            var u = String(url || '').toLowerCase();
                            if (!u || u === 'about:blank' || u.indexOf('javascript:') === 0) {
                                return { closed: true, focus: function(){}, blur: function(){}, close: function(){}, location: { href: '' } };
                            }
                            var isAdHost = /(popads|popcash|propeller|adsterra|exoclick|juicyads|trafficjunky|clickadu|monetag|admaven|onclick|hilltopads|doubleclick|tsyndicate|adcash|highperformanceformat|effectivegatecpm|profitableratecpm)/i.test(u);
                            var sameHost = false;
                            try {
                                var parsed = new URL(u, window.location.href);
                                sameHost = parsed.hostname === window.location.hostname;
                            } catch (_) {}
                            if (isAdHost || !sameHost) {
                                if (window.LocalCastVideoBridge && window.LocalCastVideoBridge.reportBlockedAd) {
                                    window.LocalCastVideoBridge.reportBlockedAd();
                                }
                                return { closed: true, focus: function(){}, blur: function(){}, close: function(){}, location: { href: '' } };
                            }
                        } catch (_) {}
                        return window.__lcOrigWindowOpen.apply(window, arguments);
                    };
                }

                // 3) Anti-Adblock stealth spoofing (prevents "Ad blocker detected" scripts)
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

                // 4) Remove anti-adblock modal walls & restore scrolling
                function clearAntiAdblockWalls() {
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
                        'whitelist our site'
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
                            if (txt.length > 0 && txt.length < 700) {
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
                                        break;
                                    }
                                }
                            }
                        }
                    }
                }

                // 5) Neutralize invisible click-jacking overlays sitting over video players
                function removeClickjackOverlays() {
                    if (!window.__lcBraveShieldActive) return;
                    var videos = document.querySelectorAll('video, iframe');
                    if (!videos || videos.length === 0) return;
                    var els = document.querySelectorAll('a, div');
                    for (var i = 0; i < els.length; i++) {
                        var el = els[i];
                        if (!el || el.children.length > 2) continue;
                        var style = window.getComputedStyle ? window.getComputedStyle(el) : null;
                        if (!style) continue;
                        var pos = style.position;
                        var z = parseInt(style.zIndex || '0', 10);
                        if ((pos === 'fixed' || pos === 'absolute') && z >= 9999) {
                            var opacity = parseFloat(style.opacity || '1');
                            var bg = style.backgroundColor || '';
                            var isInvisible = opacity <= 0.05 || bg === 'transparent' || bg === 'rgba(0, 0, 0, 0)';
                            var isHuge = (el.offsetWidth >= window.innerWidth * 0.7 && el.offsetHeight >= window.innerHeight * 0.5);
                            if (isInvisible && isHuge && !el.querySelector('video, input, button')) {
                                el.style.setProperty('pointer-events', 'none', 'important');
                                el.style.setProperty('display', 'none', 'important');
                            }
                        }
                    }
                }

                // 6) Video pre-roll / mid-roll ad skipper & fast-forwarder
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
                        '[id*="skip-ad" i]'
                    ];
                    for (var s = 0; s < skipSelectors.length; s++) {
                        var btns = document.querySelectorAll(skipSelectors[s]);
                        for (var b = 0; b < btns.length; b++) {
                            try {
                                btns[b].click();
                                if (window.LocalCastVideoBridge && window.LocalCastVideoBridge.reportBlockedAd) {
                                    window.LocalCastVideoBridge.reportBlockedAd();
                                }
                            } catch (_) {}
                        }
                    }
                    // Fast-forward active pre-roll/mid-roll ads marked by player classes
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
                    clearAntiAdblockWalls();
                    removeClickjackOverlays();
                    skipVideoAds();
                }

                runShieldSweep();
                if (!window.__lcBraveShieldTimer) {
                    window.__lcBraveShieldTimer = setInterval(runShieldSweep, 900);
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
                var css = document.getElementById('localcast-brave-shield-css');
                if (css && css.parentNode) css.parentNode.removeChild(css);
            } catch (_) {}
        })();
    """.trimIndent()
}
