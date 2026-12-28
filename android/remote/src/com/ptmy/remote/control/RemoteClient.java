package com.ptmy.remote.control;

import android.content.Context;
import android.net.nsd.NsdManager;
import android.net.nsd.NsdServiceInfo;
import android.os.Handler;
import android.os.Looper;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.InetAddress;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class RemoteClient {

    public static class Device {
        public final String name;
        public final String host;
        public Device(String name, String host) {
            this.name = name;
            this.host = host;
        }
    }

    public interface Listener {
        void onConnection(boolean connected, String host);
        void onTextResult(boolean ok);
        void onKeyResult(String key, boolean ok);
        void onDevice(Device device);
        void onScan(boolean scanning);
    }

    private static final String SERVICE_TYPE = "_zankkb._tcp.";
    private static final int DEFAULT_PORT = 8765;

    private final Context ctx;
    private final Handler main = new Handler(Looper.getMainLooper());
    private final ExecutorService io = Executors.newSingleThreadExecutor();
    private Listener listener;
    private volatile String host = "";
    private volatile boolean connected = false;
    private boolean scanning = false;
    private NsdManager nsd;
    private NsdManager.DiscoveryListener discoveryListener;
    private NsdManager.ResolveListener resolveListener;
    private final List<Device> devices = new ArrayList<Device>();

    public RemoteClient(Context context) {
        this.ctx = context.getApplicationContext();
    }

    public void setListener(Listener l) {
        this.listener = l;
    }

    public String getHost() {
        return host;
    }

    public boolean isConnected() {
        return connected;
    }

    public static String normalize(String raw) {
        if (raw == null) return "";
        String h = raw.trim();
        if (h.isEmpty()) return "";
        if (h.startsWith("http://")) h = h.substring(7);
        if (h.startsWith("https://")) h = h.substring(8);
        while (h.endsWith("/")) h = h.substring(0, h.length() - 1);
        if (h.isEmpty()) return "";
        if (!h.contains(":")) h = h + ":" + DEFAULT_PORT;
        return h;
    }

    private String baseUrl() {
        return "http://" + host;
    }

    public void connect(final String rawHost) {
        final String h = normalize(rawHost);
        if (h.isEmpty()) {
            connected = false;
            notifyConnection(false, h);
            return;
        }
        host = h;
        io.execute(new Runnable() {
            public void run() {
                boolean ok = false;
                try {
                    String res = request("GET", "/health", null, 3000);
                    ok = "ok".equals(res.trim());
                } catch (Throwable ignored) {
                    ok = false;
                }
                connected = ok;
                notifyConnection(ok, h);
            }
        });
    }

    public void sendText(final String text) {
        if (host.isEmpty()) {
            main.post(new Runnable() { public void run() { if (listener != null) listener.onTextResult(false); } });
            return;
        }
        io.execute(new Runnable() {
            public void run() {
                boolean ok;
                try {
                    request("POST", "/send", text == null ? "" : text, 5000);
                    ok = true;
                } catch (Throwable t) {
                    ok = false;
                }
                final boolean result = ok;
                main.post(new Runnable() { public void run() { if (listener != null) listener.onTextResult(result); } });
            }
        });
    }

    public void sendKey(final String key) {
        if (host.isEmpty()) return;
        io.execute(new Runnable() {
            public void run() {
                boolean ok;
                try {
                    request("POST", "/key", key, 4000);
                    ok = true;
                } catch (Throwable t) {
                    ok = false;
                }
                final boolean result = ok;
                main.post(new Runnable() { public void run() { if (listener != null) listener.onKeyResult(key, result); } });
            }
        });
    }

    public void mouse(final int dx, final int dy, final boolean click) {
        if (host.isEmpty()) return;
        io.execute(new Runnable() {
            public void run() {
                try {
                    request("GET", "/mouse?dx=" + dx + "&dy=" + dy + "&click=" + (click ? "1" : "0"), null, 2500);
                } catch (Throwable ignored) {}
            }
        });
    }

    private String request(String method, String path, String body, int timeout) throws Exception {
        URL url = new URL(baseUrl() + path);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod(method);
        conn.setConnectTimeout(timeout);
        conn.setReadTimeout(timeout);
        conn.setUseCaches(false);
        if (body != null) {
            conn.setDoOutput(true);
            conn.setRequestProperty("Content-Type", "text/plain; charset=utf-8");
            byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
            conn.setFixedLengthStreamingMode(bytes.length);
            OutputStream os = conn.getOutputStream();
            os.write(bytes);
            os.flush();
            os.close();
        }
        int code = conn.getResponseCode();
        InputStream in = code >= 400 ? conn.getErrorStream() : conn.getInputStream();
        String result = "";
        if (in != null) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[1024];
            int n;
            while ((n = in.read(buf)) != -1) out.write(buf, 0, n);
            in.close();
            result = new String(out.toByteArray(), StandardCharsets.UTF_8);
        }
        conn.disconnect();
        if (code >= 400) throw new Exception("HTTP " + code);
        return result;
    }

    private void notifyConnection(final boolean ok, final String h) {
        main.post(new Runnable() {
            public void run() {
                if (listener != null) listener.onConnection(ok, h);
            }
        });
    }

    // ---- Bonjour / NSD discovery ----

    public void scan() {
        if (scanning) return;
        try {
            if (nsd == null) nsd = (NsdManager) ctx.getSystemService(Context.NSD_SERVICE);
            if (nsd == null) return;
            if (discoveryListener == null) {
                discoveryListener = new NsdManager.DiscoveryListener() {
                    public void onDiscoveryStarted(String serviceType) {
                        scanning = true;
                        notifyScan(true);
                        main.postDelayed(new Runnable() {
                            public void run() { stopScan(); }
                        }, 7000);
                    }
                    public void onServiceFound(NsdServiceInfo serviceInfo) {
                        try { nsd.resolveService(serviceInfo, resolveListener); } catch (Throwable ignored) {}
                    }
                    public void onServiceLost(NsdServiceInfo serviceInfo) {}
                    public void onDiscoveryStopped(String serviceType) {
                        scanning = false;
                        notifyScan(false);
                    }
                    public void onStartDiscoveryFailed(String serviceType, int errorCode) {
                        scanning = false;
                        notifyScan(false);
                    }
                    public void onStopDiscoveryFailed(String serviceType, int errorCode) {
                        scanning = false;
                        notifyScan(false);
                    }
                };
                resolveListener = new NsdManager.ResolveListener() {
                    public void onResolveFailed(NsdServiceInfo serviceInfo, int errorCode) {}
                    public void onServiceResolved(NsdServiceInfo info) {
                        try {
                            String name = info.getServiceName();
                            InetAddress addr = info.getHost();
                            int port = info.getPort();
                            if (addr == null) return;
                            String ip = addr.getHostAddress();
                            if (ip == null || ip.isEmpty()) return;
                            final Device d = new Device(name == null ? "PTMY Remote" : name, ip + ":" + (port > 0 ? port : DEFAULT_PORT));
                            synchronized (devices) {
                                for (Device existing : devices) {
                                    if (existing.host.equals(d.host)) return;
                                }
                                devices.add(d);
                            }
                            main.post(new Runnable() {
                                public void run() {
                                    if (listener != null) listener.onDevice(d);
                                }
                            });
                        } catch (Throwable ignored) {}
                    }
                };
            }
            scanning = true;
            notifyScan(true);
            nsd.discoverServices(SERVICE_TYPE, NsdManager.PROTOCOL_DNS_SD, discoveryListener);
        } catch (Throwable t) {
            scanning = false;
            notifyScan(false);
        }
    }

    private void notifyScan(final boolean value) {
        main.post(new Runnable() {
            public void run() {
                if (listener != null) listener.onScan(value);
            }
        });
    }

    public void stopScan() {
        if (!scanning) return;
        scanning = false;
        try {
            if (nsd != null && discoveryListener != null) nsd.stopServiceDiscovery(discoveryListener);
        } catch (Throwable ignored) {}
        notifyScan(false);
    }

    public List<Device> getDevices() {
        synchronized (devices) {
            return new ArrayList<Device>(devices);
        }
    }

    public void shutdown() {
        stopScan();
        io.shutdownNow();
    }
}
