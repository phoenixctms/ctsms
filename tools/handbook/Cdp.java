import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.WebSocket;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Minimal Chrome DevTools Protocol driver for a headless Edge/Chrome started with --remote-debugging-port.
 * Usage: java Cdp.java <port> <steps file>   (Java 11 or later; see README.md, normally called by run.sh)
 * Steps, one per line ("#" starts a comment line):
 *   lib <file.js>        script injected before every eval/click when window.H is missing (lib.js)
 *   size <width> <height>
 *   nav <url>            navigate, wait for the load event and for PrimeFaces ajax to end
 *   aj                   wait until the page is loaded and no PrimeFaces/jQuery ajax request is running
 *   wait <ms>
 *   eval <js>            evaluate js (awaits promises), prints "= <result>"
 *   click <js>           real mouse click at the center of the element the expression yields
 *   hover <js>           mouse move onto the element
 *   drag <js> | x,y x,y ...   mouse press, moves and release at offsets from the element's top left corner
 *   type <text>          insert text into the focused element
 *   key <name> [code]    key down/up, e.g. "key Enter 13", "key Escape 27"
 *   file <css selector> <local path>   set the file of an input type=file
 *   shot <file.png>      viewport screenshot
 *   full <file.png>      full page screenshot
 *   shotel <file.png> | <js: element, array of elements or [x,y,w,h]> [| padding]   screenshot of a region
 *   cookies <file>       write the JSESSIONID to a file
 *   cdp <method> <json>  any other DevTools call, e.g. "cdp Network.clearBrowserCookies {}"
 * ${HB_NAME} in a step is replaced by the environment variable HB_NAME, so passwords stay out of step files.
 * After every nav and aj the page is checked: if its address or text contains one of the comma separated
 * strings in HB_GUARD (e.g. the production host name shown in the page footer), the run is aborted.
 * Relative file names (lib, shot, full, shotel, file, cookies) are below the folder in HB_WORK; absolute
 * ones need the form of the operating system (C:/...). HB_LIB names a script loaded like "lib" at the start.
 * CDP_MATCH picks the browser tab whose address contains the given text (default: the first page).
 */
public class Cdp {

	static final AtomicInteger ids = new AtomicInteger();
	static final Map<Integer, CompletableFuture<String>> pending = new ConcurrentHashMap<>();
	static volatile CompletableFuture<Void> loaded = new CompletableFuture<>();
	static WebSocket ws;
	static String lib;

	static String ev(String expr) throws Exception {
		if (lib != null) {
			send("Runtime.evaluate", "{\"expression\":" + q("if(!window.H||!window.H.mark){" + lib + "}") + "}");
		}
		return send("Runtime.evaluate", "{\"expression\":" + q(expr) + ",\"awaitPromise\":true,\"returnByValue\":true}");
	}

	static void guard() throws Exception {
		String g = send("Runtime.evaluate", "{\"expression\":" + q("location.href+' '+(document.body?document.body.innerText:'').slice(0,3000)+' '+(document.querySelector('.ctsms-footer,#footer')||{innerText:''}).innerText") + ",\"returnByValue\":true}");
		String guard = System.getenv("HB_GUARD");
		if (guard != null) {
			for (String token : guard.split(",")) {
				if (!token.isBlank() && g.contains(token.strip())) {
					System.out.println("GUARD: page contains \"" + token.strip() + "\" (HB_GUARD), aborting");
					System.exit(9);
				}
			}
		}
	}

	static void ajax() throws Exception {
		for (int i = 0; i < 300; i++) {
			String a = send("Runtime.evaluate", "{\"expression\":" + q("document.readyState=='complete' && (!window.PrimeFaces || !PrimeFaces.ajax || !PrimeFaces.ajax.Queue || PrimeFaces.ajax.Queue.isEmpty()) && (!window.jQuery || jQuery.active==0)") + ",\"returnByValue\":true}");
			if (a.contains("\"value\":true")) {
				Thread.sleep(250);
				return;
			}
			Thread.sleep(200);
		}
		System.out.println("aj: timeout");
	}

	public static void main(String[] args) throws Exception {
		HttpClient http = HttpClient.newHttpClient();
		String list;
		try {
			list = http.send(HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + args[0] + "/json/list")).build(),
					HttpResponse.BodyHandlers.ofString()).body();
		} catch (java.io.IOException e) {
			list = http.send(HttpRequest.newBuilder(URI.create("http://[::1]:" + args[0] + "/json/list")).build(),
					HttpResponse.BodyHandlers.ofString()).body();
		}
		String match = System.getenv("CDP_MATCH");
		Matcher m = match != null && !match.isEmpty()
				? Pattern.compile("\"type\"\\s*:\\s*\"page\"\\s*,\\s*\"url\"\\s*:\\s*\"[^\"]*" + Pattern.quote(match) + "[^\"]*\"[^}]*?\"webSocketDebuggerUrl\"\\s*:\\s*\"([^\"]+)\"").matcher(list)
				: Pattern.compile("\"type\"\\s*:\\s*\"page\"\\s*,\\s*\"url\"\\s*:\\s*\"(?:https?://|about:blank)[^\"]*\"[^}]*?\"webSocketDebuggerUrl\"\\s*:\\s*\"([^\"]+)\"").matcher(list);
		if (!m.find()) {
			m = Pattern.compile("\"type\"\\s*:\\s*\"page\"[^}]*?\"webSocketDebuggerUrl\"\\s*:\\s*\"([^\"]+)\"").matcher(list);
		}
		if (!m.find(0)) {
			m = Pattern.compile("\"webSocketDebuggerUrl\"\\s*:\\s*\"(ws://[^\"]+/page/[^\"]+)\"").matcher(list);
			if (!m.find()) {
				throw new IllegalStateException("no page target: " + list);
			}
		}
		ws = http.newWebSocketBuilder().buildAsync(URI.create(m.group(1)), new WebSocket.Listener() {

			final StringBuilder buf = new StringBuilder();

			@Override
			public CompletionStage<?> onText(WebSocket webSocket, CharSequence data, boolean last) {
				buf.append(data);
				if (last) {
					handle(buf.toString());
					buf.setLength(0);
				}
				webSocket.request(1);
				return null;
			}
		}).get();
		send("Page.enable", "{}");
		send("Runtime.enable", "{}");
		// no scroll bar: it takes 15 px of the width, and a region screenshot (captureBeyondViewport) lays the page out
		// without it, so right-aligned elements moved away from a marker drawn before
		send("Emulation.setScrollbarsHidden", "{\"hidden\":true}");
		if (System.getenv("HB_LIB") != null) {
			lib = Files.readString(Path.of(System.getenv("HB_LIB")));
		}
		List<String> steps = Files.readAllLines(Path.of(args[1]));
		for (String line : steps) {
			line = line.strip();
			if (line.isEmpty() || line.startsWith("#")) {
				continue;
			}
			Matcher env = Pattern.compile("\\$\\{(HB_[A-Z0-9_]+)\\}").matcher(line);
			StringBuilder expanded = new StringBuilder();
			while (env.find()) {
				String value = System.getenv(env.group(1));
				if (value == null) {
					throw new IllegalStateException("environment variable " + env.group(1) + " is not set");
				}
				env.appendReplacement(expanded, Matcher.quoteReplacement(value));
			}
			line = env.appendTail(expanded).toString();
			int sp = line.indexOf(' ');
			String cmd = sp < 0 ? line : line.substring(0, sp);
			String arg = sp < 0 ? "" : line.substring(sp + 1).strip();
			switch (cmd) {
				case "nav":
					loaded = new CompletableFuture<>();
					send("Page.navigate", "{\"url\":" + q(arg) + "}");
					try {
						loaded.get(60, TimeUnit.SECONDS);
					} catch (Exception e) {
						System.out.println("nav: no load event for " + arg);
					}
					System.out.println("nav " + arg);
					ajax();
					guard();
					break;
				case "eval": {
					String r = ev(arg);
					Matcher vm = Pattern.compile("\"value\"\\s*:\\s*(.*)\\}\\}\\}$", Pattern.DOTALL).matcher(r);
					System.out.println("= " + (r.contains("exceptionDetails") ? "EXCEPTION " + abbreviate(r) : vm.find() ? abbreviate(vm.group(1)) : abbreviate(r)));
					break;
				}
				case "lib":
					lib = Files.readString(file(arg));
					break;
				case "aj":
					ajax();
					guard();
					break;
				case "type":
					send("Input.insertText", "{\"text\":" + q(arg) + "}");
					break;
				case "key": {
					String[] kv = arg.split("\\s+");
					String kp = "\"key\":" + q(kv[0]) + ",\"code\":" + q(kv[0]) + ",\"windowsVirtualKeyCode\":" + (kv.length > 1 ? kv[1] : "13");
					send("Input.dispatchKeyEvent", "{\"type\":\"keyDown\"," + kp + "}");
					send("Input.dispatchKeyEvent", "{\"type\":\"keyUp\"," + kp + "}");
					break;
				}
				case "hover": {
					String cr = ev("(function(){var e=(" + arg + ");e.scrollIntoView({block:'nearest'});var r=e.getBoundingClientRect();return Math.round(r.left+r.width/2)+','+Math.round(r.top+r.height/2);})()");
					Matcher xy = Pattern.compile("\"value\"\\s*:\\s*\"(\\d+),(\\d+)\"").matcher(cr);
					if (!xy.find()) {
						System.out.println("hover: no element " + abbreviate(cr));
						break;
					}
					send("Input.dispatchMouseEvent", "{\"type\":\"mouseMoved\",\"x\":" + (Integer.parseInt(xy.group(1)) - 3) + ",\"y\":" + xy.group(2) + "}");
					send("Input.dispatchMouseEvent", "{\"type\":\"mouseMoved\",\"x\":" + xy.group(1) + ",\"y\":" + xy.group(2) + "}");
					break;
				}
				case "shotel": {
					// shotel <file.png> | <js expression yielding an element, an array of elements or [x,y,w,h]> [| padding]
					String[] sa = arg.split("\\s*\\|\\s*");
					String pad = sa.length > 2 ? sa[2] : "8";
					String rr = ev("(function(){var e=(" + sa[1] + ");if(e&&typeof e[0]=='number')return e.join(',');var a=(e&&e.length!==undefined&&!e.tagName)?Array.from(e):[e];a=a.filter(function(x){return x;});if(!a.length)return 'none';var x0=1e9,y0=1e9,x1=-1e9,y1=-1e9;a.forEach(function(el){var r=el.getBoundingClientRect();if(r.width==0&&r.height==0)return;x0=Math.min(x0,r.left+scrollX);y0=Math.min(y0,r.top+scrollY);x1=Math.max(x1,r.right+scrollX);y1=Math.max(y1,r.bottom+scrollY);});var p=" + pad + ";x0=Math.max(0,x0-p);y0=Math.max(0,y0-p);return [Math.round(x0),Math.round(y0),Math.round(x1-x0+p),Math.round(y1-y0+p)].join(',');})()");
					Matcher rm = Pattern.compile("\"value\"\\s*:\\s*\"(-?\\d+),(-?\\d+),(\\d+),(\\d+)\"").matcher(rr);
					if (!rm.find()) {
						System.out.println("shotel: no element " + abbreviate(rr));
						break;
					}
					String sres = send("Page.captureScreenshot", "{\"format\":\"png\",\"captureBeyondViewport\":true,\"clip\":{\"x\":" + rm.group(1) + ",\"y\":" + rm.group(2) + ",\"width\":" + rm.group(3) + ",\"height\":" + rm.group(4) + ",\"scale\":1}}");
					Matcher sd = Pattern.compile("\"data\"\\s*:\\s*\"([^\"]+)\"").matcher(sres);
					if (sd.find()) {
						Files.write(file(sa[0]), Base64.getDecoder().decode(sd.group(1)));
						System.out.println("shotel " + sa[0] + " " + rm.group(3) + "x" + rm.group(4));
					} else {
						System.out.println("shotel failed: " + abbreviate(sres));
					}
					break;
				}
				case "cookies":
					String c = send("Network.getCookies", "{}");
					Matcher cm = Pattern.compile("\"name\":\"(JSESSIONID)\",\"value\":\"([^\"]+)\"").matcher(c);
					if (cm.find()) {
						Files.writeString(file(arg), cm.group(2));
						System.out.println("cookie saved");
					} else {
						System.out.println("no JSESSIONID");
					}
					break;
				case "wait":
					Thread.sleep(Long.parseLong(arg));
					break;
				case "cdp": {
					// cdp <method> <params json>
					int cs = arg.indexOf(' ');
					String method = cs < 0 ? arg : arg.substring(0, cs);
					String params = cs < 0 ? "{}" : arg.substring(cs + 1).strip();
					if ("Page.reload".equals(method)) {
						loaded = new CompletableFuture<>();
					}
					System.out.println("cdp -> " + abbreviate(send(method, params)));
					if ("Page.reload".equals(method)) {
						try {
							loaded.get(60, TimeUnit.SECONDS);
						} catch (Exception e) {
							System.out.println("cdp: no load event");
						}
					}
					break;
				}
				case "file": {
					// file <css selector> <local path>
					int fs = arg.lastIndexOf(' ');
					String sel = arg.substring(0, fs), path = arg.substring(fs + 1).strip();
					String obj = send("Runtime.evaluate", "{\"expression\":" + q("document.querySelector(" + q(sel) + ")") + "}");
					Matcher om = Pattern.compile("\"objectId\"\\s*:\\s*\"([^\"]+)\"").matcher(obj);
					if (!om.find()) {
						System.out.println("file: no element " + abbreviate(obj));
						break;
					}
					System.out.println("file -> " + abbreviate(send("DOM.setFileInputFiles", "{\"objectId\":\"" + om.group(1) + "\",\"files\":[" + q(file(path).toAbsolutePath().toString()) + "]}")));
					break;
				}
				case "click": {
					// click <js expression yielding an element>: real mouse click at its center
					String cr = ev("(function(){var e=(" + arg + ");e.scrollIntoView({block:'nearest'});var r=e.getBoundingClientRect();return Math.round(r.left+r.width/2)+','+Math.round(r.top+r.height/2);})()");
					Matcher xy = Pattern.compile("\"value\"\\s*:\\s*\"(\\d+),(\\d+)\"").matcher(cr);
					if (!xy.find()) {
						System.out.println("click: no element " + abbreviate(cr));
						break;
					}
					String pos = "\"x\":" + xy.group(1) + ",\"y\":" + xy.group(2);
					send("Input.dispatchMouseEvent", "{\"type\":\"mouseMoved\"," + pos + "}");
					send("Input.dispatchMouseEvent", "{\"type\":\"mousePressed\"," + pos + ",\"button\":\"left\",\"clickCount\":1}");
					send("Input.dispatchMouseEvent", "{\"type\":\"mouseReleased\"," + pos + ",\"button\":\"left\",\"clickCount\":1}");
					System.out.println("click at " + xy.group(1) + "," + xy.group(2));
					break;
				}
				case "drag": {
					// drag <js expression yielding an element> | x,y x,y ...  (offsets from its top-left): mouse press, moves, release
					int bar = arg.indexOf('|');
					String el = arg.substring(0, bar).strip();
					String[] pts = arg.substring(bar + 1).strip().split("\\s+");
					String cr = send("Runtime.evaluate", "{\"expression\":" + q("(function(){var e=(" + el + ");e.scrollIntoView({block:'nearest'});var r=e.getBoundingClientRect();return Math.round(r.left)+','+Math.round(r.top);})()") + ",\"returnByValue\":true}");
					Matcher xy = Pattern.compile("\"value\"\\s*:\\s*\"(-?\\d+),(-?\\d+)\"").matcher(cr);
					if (!xy.find()) {
						System.out.println("drag: no element " + abbreviate(cr));
						break;
					}
					int ox = Integer.parseInt(xy.group(1)), oy = Integer.parseInt(xy.group(2));
					for (int i = 0; i < pts.length; i++) {
						String[] p = pts[i].split(",");
						String pos = "\"x\":" + (ox + Integer.parseInt(p[0])) + ",\"y\":" + (oy + Integer.parseInt(p[1]));
						if (i == 0) {
							send("Input.dispatchMouseEvent", "{\"type\":\"mouseMoved\"," + pos + "}");
							send("Input.dispatchMouseEvent", "{\"type\":\"mousePressed\"," + pos + ",\"button\":\"left\",\"buttons\":1,\"clickCount\":1}");
						} else {
							send("Input.dispatchMouseEvent", "{\"type\":\"mouseMoved\"," + pos + ",\"button\":\"left\",\"buttons\":1}");
						}
						if (i == pts.length - 1) {
							send("Input.dispatchMouseEvent", "{\"type\":\"mouseReleased\"," + pos + ",\"button\":\"left\",\"buttons\":0,\"clickCount\":1}");
						}
					}
					System.out.println("drag " + pts.length + " points");
					break;
				}
				case "size":
					String[] wh = arg.split("\\s+");
					send("Emulation.setDeviceMetricsOverride", "{\"width\":" + wh[0] + ",\"height\":" + wh[1] + ",\"deviceScaleFactor\":1,\"mobile\":false}");
					break;
				case "shot":
				case "full":
					String res = send("Page.captureScreenshot", "{\"format\":\"png\"" + ("full".equals(cmd) ? ",\"captureBeyondViewport\":true" : "") + "}");
					Matcher d = Pattern.compile("\"data\"\\s*:\\s*\"([^\"]+)\"").matcher(res);
					if (d.find()) {
						Files.write(file(arg), Base64.getDecoder().decode(d.group(1)));
						System.out.println("shot " + arg);
					} else {
						System.out.println("shot failed: " + abbreviate(res));
					}
					break;
				default:
					System.out.println("unknown step: " + line);
			}
		}
		ws.sendClose(WebSocket.NORMAL_CLOSURE, "").get();
	}

	static void handle(String msg) {
		Matcher m = Pattern.compile("^\\{\\s*\"id\"\\s*:\\s*(\\d+)").matcher(msg);
		if (m.find()) {
			CompletableFuture<String> f = pending.remove(Integer.parseInt(m.group(1)));
			if (f != null) {
				f.complete(msg);
			}
		} else if (msg.contains("\"method\":\"Page.loadEventFired\"")) {
			loaded.complete(null);
		}
	}

	static String send(String method, String params) throws Exception {
		int id = ids.incrementAndGet();
		CompletableFuture<String> f = new CompletableFuture<>();
		pending.put(id, f);
		ws.sendText("{\"id\":" + id + ",\"method\":\"" + method + "\",\"params\":" + params + "}", true).get();
		return f.get(120, TimeUnit.SECONDS);
	}

	static Path file(String name) {
		// relative paths of step files are below the work folder
		Path path = Path.of(name);
		String work = System.getenv("HB_WORK");
		return path.isAbsolute() || work == null ? path : Path.of(work).resolve(path);
	}

	static String q(String s) {
		StringBuilder b = new StringBuilder("\"");
		for (char c : s.toCharArray()) {
			switch (c) {
				case '"': b.append("\\\""); break;
				case '\\': b.append("\\\\"); break;
				case '\n': b.append("\\n"); break;
				case '\t': b.append("\\t"); break;
				default:
					if (c < 0x20) {
						b.append(String.format("\\u%04x", (int) c));
					} else {
						b.append(c);
					}
			}
		}
		return b.append('"').toString();
	}

	static String abbreviate(String s) {
		return s.length() > 20000 ? s.substring(0, 20000) + "..." : s;
	}
}
