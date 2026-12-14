package pl.pierun.bastionmc;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import net.neoforged.fml.loading.FMLPaths;

public final class State {
    public static final int MAX_CHARGES = 2;
    public static final Path DIR = FMLPaths.GAMEDIR.get().resolve("bastion");
    public static final Queue<String> MESSAGES = new ConcurrentLinkedQueue<>();
    private static final Path FILE = DIR.resolve("stan.json");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static Data data = new Data();
    private static int streak;
    private static int next = 7;
    private static boolean online;

    private static class Data {
        int capes;
        int tokens = -1;
        int charges;
        int cape;
    }

    private State() {
    }

    public static void start() {
        load();
        Thread t = new Thread(() -> {
            while (true) {
                poll();
                try {
                    Thread.sleep(60_000);
                } catch (InterruptedException e) {
                    return;
                }
            }
        }, "bastion-mc");
        t.setDaemon(true);
        t.start();
    }

    private static synchronized void load() {
        try {
            Data d = GSON.fromJson(Files.readString(FILE), Data.class);
            if (d != null) data = d;
        } catch (Exception e) {
            data = new Data();
        }
    }

    private static synchronized void save() {
        try {
            Files.createDirectories(DIR);
            Files.writeString(FILE, GSON.toJson(data));
        } catch (Exception e) {
        }
    }

    private static void poll() {
        try {
            HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(3)).build();
            HttpRequest req = HttpRequest.newBuilder(URI.create("http://127.0.0.1:38917/api/mc")).timeout(Duration.ofSeconds(5)).build();
            JsonObject o = JsonParser.parseString(client.send(req, HttpResponse.BodyHandlers.ofString()).body()).getAsJsonObject();
            update(o.get("capes").getAsInt(), o.get("tokens").getAsInt(), o.get("streak").getAsInt(), o.get("next").getAsInt());
        } catch (Exception e) {
            online = false;
        }
    }

    private static synchronized void update(int capes, int tokens, int newStreak, int newNext) {
        online = true;
        streak = newStreak;
        next = newNext;
        if (data.tokens < 0) data.tokens = 0;
        if (tokens > data.tokens) {
            int before = data.charges;
            data.charges = Math.min(MAX_CHARGES, data.charges + tokens - data.tokens);
            if (data.charges > before) MESSAGES.add("Pamięć: masz teraz " + data.charges + "/" + MAX_CHARGES + ".");
        }
        data.tokens = tokens;
        if (capes > data.capes) {
            MESSAGES.add(capes - data.capes == 1
                    ? "Odblokowano pelerynę " + capes + ". Załóż ją: /peleryna " + capes
                    : "Odblokowano pelerynki " + (data.capes + 1) + "–" + capes + ". Załóż: /peleryna <numer>");
        } else if (capes < data.capes) {
            MESSAGES.add("Peleryna " + data.capes + " została zablokowana.");
        }
        data.capes = capes;
        if (data.cape > capes) data.cape = capes;
        save();
    }

    public static synchronized int charges() {
        return data.charges;
    }

    public static synchronized boolean useCharge() {
        if (data.charges <= 0) return false;
        data.charges--;
        save();
        return true;
    }

    public static synchronized int capes() {
        return data.capes;
    }

    public static synchronized int cape() {
        return data.cape;
    }

    public static synchronized boolean setCape(int n) {
        if (n < 0 || n > data.capes) return false;
        data.cape = n;
        save();
        return true;
    }

    public static synchronized String info() {
        StringBuilder sb = new StringBuilder();
        sb.append("Pelerynki: ").append(data.capes).append(" odblokowanych");
        sb.append(data.cape > 0 ? ", założona nr " + data.cape : ", żadna nie jest założona").append(".\n");
        sb.append("Pamięć: ").append(data.charges).append("/").append(MAX_CHARGES).append(".\n");
        if (online) sb.append("Seria: ").append(streak).append(" dni. Następna nagroda za ").append(next).append(" dni.");
        else sb.append("Brak połączenia z Bastionem – pokazuję ostatni zapisany stan.");
        return sb.toString();
    }
}
