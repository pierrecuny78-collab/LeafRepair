package com.leafvibe.leafrepair;

import android.app.*;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.hardware.*;
import android.media.ToneGenerator;
import android.media.AudioManager;
import android.net.*;
import android.os.*;
import android.view.*;
import android.widget.*;
import org.json.*;
import java.io.*;
import java.net.URLEncoder;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * LeafRepair 0.5.0 — atelier de réparation/dépannage.
 * Données historiques conservées exactement : SharedPreferences "leafrepair",
 * clés devices/history/stock/maintenance/notes/selectedArea/export, lignes texte.
 * Nouvelles clés additives uniquement (favGuides, recentGuides, theme, accent, textScale, crash).
 */
public class MainActivity extends Activity {
    SharedPreferences prefs;
    LinearLayout body;
    String page = "Accueil", guideArea = "Toutes", query = "";
    boolean dark, calm; int accent, textScale; int guideShown = 24;
    final Handler mainHandler = new Handler(Looper.getMainLooper());
    static final int[] ACCENTS = {0xff22c55e, 0xff0ea5e9, 0xfff59e0b, 0xffef4444, 0xff8b5cf6, 0xffec4899};
    static final String[] ACCENT_NAMES = {"Vert Leaf","Bleu ciel","Orange atelier","Rouge","Violet","Rose"};

    int bg() { return dark ? 0xff0f1722 : 0xfff3f6f8; }
    int card() { return dark ? 0xff1a2736 : 0xffffffff; }
    int ink() { return dark ? 0xfff1f5f9 : 0xff192330; }
    int muted() { return dark ? 0xff9fb0c3 : 0xff697787; }

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        prefs = getSharedPreferences("leafrepair", 0);
        installCrashJournal();
        dark = prefs.getBoolean("dark", false);
        accent = prefs.getInt("accent", ACCENTS[0]);
        textScale = prefs.getInt("textScale", 0); calm = prefs.getBoolean("calm", false);
        String lastCrash = prefs.getString("crash", "");
        render();
        if (!lastCrash.isEmpty() && !prefs.getBoolean("crashSeen", false)) {
            prefs.edit().putBoolean("crashSeen", true).apply();
            new AlertDialog.Builder(this).setTitle("Journal de crash")
                .setMessage("Un arrêt inattendu a été noté. Détail dans Outils > Journal de crash.\n\n" + firstLines(lastCrash, 6))
                .setPositiveButton("OK", null).show();
        }
    }
    String firstLines(String s, int n) { String[] l = s.split("\n"); StringBuilder sb = new StringBuilder();
        for (int i = 0; i < Math.min(n, l.length); i++) sb.append(l[i]).append("\n"); return sb.toString(); }

    void installCrashJournal() {
        final Thread.UncaughtExceptionHandler prev = Thread.getDefaultUncaughtExceptionHandler();
        Thread.setDefaultUncaughtExceptionHandler((t, e) -> {
            try {
                StringWriter sw = new StringWriter(); e.printStackTrace(new PrintWriter(sw));
                String old = prefs.getString("crash", "");
                prefs.edit().putString("crash", stamp() + " — " + e + "\n" + sw + "\n---\n" + old)
                    .putBoolean("crashSeen", false).commit();
            } catch (Exception ignored) {}
            if (prev != null) prev.uncaughtException(t, e);
        });
    }

    // ---------- helpers UI ----------
    GradientDrawable shape(int color, int radius) { GradientDrawable d = new GradientDrawable(); d.setColor(color); d.setCornerRadius(dp(radius)); return d; }
    int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density); }
    TextView text(String s, int size, int color, boolean bold) {
        TextView v = new TextView(this); v.setText(s); v.setTextSize(size + textScale);
        v.setTextColor(color); v.setTypeface(null, bold ? Typeface.BOLD : Typeface.NORMAL); return v;
    }
    LinearLayout column() { LinearLayout l = new LinearLayout(this); l.setOrientation(LinearLayout.VERTICAL); return l; }
    void open(String p) { page = p; render(); }
    String get(String k) { return prefs.getString(k, ""); }
    void saveLine(String key, String value) { String old = get(key);
        prefs.edit().putString(key, old + (old.isEmpty() ? "" : "\n") + value).apply(); }
    int count(String key) { String s = get(key); if (s.trim().isEmpty()) return 0;
        int n = 0; for (String l : s.split("\n")) if (!l.trim().isEmpty()) n++; return n; }
    String stamp() { return new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.FRANCE).format(new Date()); }
    void toast(String s) { Toast.makeText(this, s, Toast.LENGTH_SHORT).show(); }

    void card(String title, String detail, String action, Runnable run) {
        LinearLayout c = column(); c.setPadding(dp(16), dp(14), dp(16), dp(14)); c.setBackground(shape(card(), 18));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2); lp.bottomMargin = dp(10);
        body.addView(c, lp);
        c.addView(text(title, 16, ink(), true));
        if (detail != null && !detail.isEmpty()) {
            TextView sub = text(detail, 13, muted(), false);
            LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-1, -2); sp.topMargin = dp(5); c.addView(sub, sp);
        }
        if (action != null) {
            TextView a = text(action + "  ›", 13, accent, true);
            LinearLayout.LayoutParams ap = new LinearLayout.LayoutParams(-1, -2); ap.topMargin = dp(9); c.addView(a, ap);
            c.setOnClickListener(v -> { try { run.run(); } catch (Exception e) { toast("Action impossible : " + e.getMessage()); } });
        }
    }
    void button(String label, Runnable run) {
        TextView b = text(label, 14, 0xffffffff, true); b.setGravity(Gravity.CENTER);
        b.setPadding(dp(14), dp(13), dp(14), dp(13)); b.setBackground(shape(accent, 14));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2); p.bottomMargin = dp(9);
        body.addView(b, p); b.setOnClickListener(v -> { try { run.run(); } catch (Exception e) { toast("Impossible : " + e.getMessage()); } });
    }
    void ghostButton(String label, Runnable run) {
        TextView b = text(label, 14, accent, true); b.setGravity(Gravity.CENTER);
        b.setPadding(dp(14), dp(12), dp(14), dp(12)); b.setBackground(shape(card(), 14));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2); p.bottomMargin = dp(9);
        body.addView(b, p); b.setOnClickListener(v -> run.run());
    }
    EditText field(String hint) {
        EditText e = new EditText(this); e.setHint(hint); e.setTextSize(14 + textScale); e.setTextColor(ink());
        e.setHintTextColor(muted()); e.setPadding(dp(12), dp(10), dp(12), dp(10)); e.setBackground(shape(card(), 12));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2); p.bottomMargin = dp(9); body.addView(e, p); return e;
    }
    void section(String s) { TextView v = text(s, 13, muted(), true); v.setPadding(dp(2), dp(10), dp(2), dp(8)); body.addView(v); }
    void chips(String[] labels, String active, java.util.function.Consumer<String> onPick) {
        HorizontalScrollView hs = new HorizontalScrollView(this); hs.setHorizontalScrollBarEnabled(false);
        LinearLayout row = new LinearLayout(this); row.setPadding(0, dp(4), 0, dp(8));
        for (String l : labels) {
            TextView c = text(l, 13, l.equals(active) ? 0xffffffff : ink(), true);
            c.setPadding(dp(14), dp(8), dp(14), dp(8)); c.setBackground(shape(l.equals(active) ? accent : card(), 20));
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-2, -2); p.rightMargin = dp(8);
            row.addView(c, p); c.setOnClickListener(v -> onPick.accept(l));
        }
        hs.addView(row); body.addView(hs);
    }
    EditText searchField(String hint, String initial, java.util.function.Consumer<String> onChange) {
        EditText e = field(hint); e.setSingleLine(true); e.setText(initial); e.setSelection(e.length());
        e.addTextChangedListener(new android.text.TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            public void onTextChanged(CharSequence s, int a, int b, int c) { onChange.accept(s.toString()); }
            public void afterTextChanged(android.text.Editable s) {}
        });
        return e;
    }

    // ---------- rendu principal ----------
    void render() {
        LinearLayout root = column(); root.setBackgroundColor(bg()); setContentView(root);
        LinearLayout head = column(); head.setPadding(dp(19), dp(16), dp(19), dp(14));
        head.setBackgroundColor(dark ? 0xff0a111c : 0xff0f1b2b);
        head.addView(text("✚  LEAFREPAIR", 13, accent, true));
        head.addView(text(page.equals("Accueil") ? "Votre atelier de réparation" : page, 24, 0xffffffff, true));
        head.addView(text("Diagnostiquer • Réparer • Entretenir — " + Logic.GUIDES.length + " guides, "
            + Logic.obdCount() + " codes OBD", 12, 0xffc7d2df, false));
        root.addView(head);
        ScrollView scroll = new ScrollView(this); body = column(); body.setPadding(dp(15), dp(12), dp(15), dp(22));
        scroll.addView(body); root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        try {
            switch (page) {
                case "Diagnostic": diagnostic(); break;
                case "Guides": guides(); break;
                case "Appareils": devices(); break;
                case "Interventions": interventions(); break;
                case "Inventaire": inventory(); break;
                case "Entretien": maintenance(); break;
                case "Bibliothèque": library(); break;
                case "Outils": tools(); break;
                case "Tests appareil": deviceTests(); break;
                case "Codes défaut": codeLookup(); break;
                case "Calculateurs": calculators(); break;
                case "Checklists": checklists(); break;
                default: home();
            }
        } catch (Exception e) {
            card("Cette page a rencontré un souci", String.valueOf(e.getMessage()) + "\nTes données sont intactes.", "Retour à l'accueil", () -> open("Accueil"));
        }
        LinearLayout nav = new LinearLayout(this); nav.setBackgroundColor(card());
        String[][] tabs = {{"Accueil","⌂"},{"Guides","📖"},{"Diagnostic","⌕"},{"Appareils","▣"},{"Outils","⚙"}};
        for (String[] t : tabs) {
            TextView b = text(t[1] + " " + t[0], 10, page.equals(t[0]) ? accent : muted(), true);
            b.setGravity(Gravity.CENTER); b.setPadding(dp(2), dp(13), dp(2), dp(13));
            nav.addView(b, new LinearLayout.LayoutParams(0, -2, 1));
            b.setOnClickListener(v -> open(t[0]));
        }
        root.addView(nav);
    }

    void home() {
        searchField("🔎 Chercher un guide, un symptôme, un appareil…", query, q -> { query = q; });
        button("Chercher dans les " + Logic.GUIDES.length + " guides", () -> open("Guides"));
        section("TOUT, DÈS L'ENTRÉE");
        double[] cs = Logic.costStats(get("history"));
        card("📊 Mon atelier en un coup d'œil", count("devices") + " appareil(s) • " + count("history")
            + " intervention(s) • " + count("stock") + " pièce(s)/outil(s) • " + count("maintenance")
            + " rappel(s)\nCoûts notés : " + String.format(Locale.FRANCE, "%.2f €", cs[0])
            + (cs[1] > 0 ? " (" + (int) cs[1] + " fois, moyenne " + String.format(Locale.FRANCE, "%.2f €", cs[2])
                + ", max " + String.format(Locale.FRANCE, "%.2f €", cs[3]) + ")" : ""), null, null);
        String[] gd = Logic.guideOfDay(System.currentTimeMillis() / 86400000L);
        card("🌿 Guide du jour : " + gd[1], gd[0] + " • " + gd[2] + " • " + gd[3] + "\n" + gd[5],
            "Ouvrir le guide du jour", () -> showGuide(gd));
        card("📖 Guides de réparation", Logic.GUIDES.length + " guides catégorisés, étapes + sécurité. Favoris : "
            + count("favGuides") + " • Récents : " + count("recentGuides"), "Ouvrir les guides", () -> open("Guides"));
        card("🎲 Guide au hasard", "Découvrir un guide de réparation au hasard.", "Tirer un guide", () -> {
            String[] g = Logic.GUIDES[new Random().nextInt(Logic.GUIDES.length)]; showGuide(g); });
        card("⌕ Diagnostic guidé", "Check-list interactive à partir d'un symptôme ou d'un code erreur.", "Démarrer", () -> open("Diagnostic"));
        card("📱 Tests de mon téléphone", "Batterie, stockage, RAM, réseau, capteurs, tactile, écran, son, vibration.", "Lancer", () -> open("Tests appareil"));
        card("🚗 Codes défaut OBD-II", Logic.obdCount() + " codes décodés + lecture de la structure de tout code.", "Décoder", () -> open("Codes défaut"));
        card("▣ Mon parc d'appareils", count("devices") + " équipement(s) enregistré(s).", "Gérer", () -> open("Appareils"));
        card("🛠 Carnet d'interventions", count("history") + " intervention(s) • Coût total noté : "
            + String.format(Locale.FRANCE, "%.2f €", Logic.totalCosts(get("history"))), "Consulter", () -> open("Interventions"));
        card("🧰 Pièces & outillage", count("stock") + " référence(s) en inventaire.", "Ouvrir", () -> open("Inventaire"));
        card("🗓 Planning d'entretien", count("maintenance") + " rappel(s) enregistré(s).", "Planifier", () -> open("Entretien"));
        card("📚 Bibliothèque technique", "Liens officiels, fiches sécurité et " + count("notes") + " note(s) personnelle(s).", "Explorer", () -> open("Bibliothèque"));
        card("🧮 Calculateurs atelier", "Loi d'Ohm, puissance, diviseur de tension, consommation, couple de serrage.", "Calculer", () -> open("Calculateurs"));
        card("✅ Checklists prêtes", "Avant long trajet, sécurité maison, rentrée d'hiver, avant de démonter… à cocher et enregistrer.", "Ouvrir", () -> open("Checklists"));
        section("DOMAINES DE RÉPARATION");
        String[] areas = new String[Logic.AREAS.length + 1]; areas[0] = "Toutes";
        System.arraycopy(Logic.AREAS, 0, areas, 1, Logic.AREAS.length);
        chips(areas, guideArea, a -> { guideArea = a; open("Guides"); });
        card("⚙ Sauvegarde, apparence & outils", "Export/import JSON, thème, journal de crash.", "Ouvrir", () -> open("Outils"));
    }
    String areaDesc(String a) {
        switch (a) {
            case "Téléphone": return "Charge, batterie, écran, réseau, stockage, eau.";
            case "Informatique": return "PC, démarrage, lenteurs, réseau, fichiers.";
            case "Électronique": return "Connecteurs, alimentations, fusibles, câbles.";
            case "Automobile": return "Batterie, voyants, pneus, niveaux, codes OBD.";
            case "Électroménager": return "Lavage, froid, cuisson, petit électroménager.";
            case "Maison": return "Plomberie, électricité, portes, chauffage.";
            case "Audio & vidéo": return "Casques, enceintes, TV, connectique.";
            default: return "Entretien et bon usage des outils.";
        }
    }

    // ---------- guides ----------
    void guides() {
        searchField("🔎 Symptôme, appareil, mot-clé…", query, q -> { query = q; guideShown = calm ? 12 : 24;
            mainHandler.removeCallbacksAndMessages(null);
            mainHandler.postDelayed(this::refreshGuides, 250); });
        String[] areas = new String[Logic.AREAS.length + 2]; areas[0] = "Toutes"; areas[1] = "★ Favoris";
        System.arraycopy(Logic.AREAS, 0, areas, 2, Logic.AREAS.length);
        chips(areas, guideArea, a -> { guideArea = a; render(); });
        ghostButton("🎲 Guide au hasard", () -> showGuide(Logic.GUIDES[new Random().nextInt(Logic.GUIDES.length)]));
        guideListHolder = column(); body.addView(guideListHolder);
        refreshGuides();
    }
    LinearLayout guideListHolder;
    void refreshGuides() {
        if (guideListHolder == null) return;
        LinearLayout saved = body; body = guideListHolder; body.removeAllViews();
        List<String[]> list;
        if (guideArea.equals("★ Favoris")) {
            list = new ArrayList<>();
            for (String[] g : Logic.GUIDES) if (isFav(g) && Logic.matches(g[0] + " " + g[1] + " " + g[5], query)) list.add(g);
        } else list = Logic.searchGuides(query, guideArea);
        section(list.size() + " GUIDE(S)" + (guideArea.equals("Toutes") ? "" : " — " + guideArea.toUpperCase(Locale.FRANCE)));
        if (list.isEmpty()) card("Aucun guide trouvé", "Essaie un autre mot : charge, batterie, fuite, voyant, bruit…", null, null);
        int lim = Math.min(guideShown, list.size());
        for (String[] g : list.subList(0, lim))
            card((isFav(g) ? "★ " : "") + g[1], g[0] + " • " + g[2] + " • " + g[3] + "\n" + g[5], "Ouvrir le guide", () -> showGuide(g));
        if (list.size() > lim) card("Afficher plus de guides", (list.size() - lim) + " guide(s) restant(s) — liste paginée pour rester fluide.",
            "Afficher la suite", () -> { guideShown += calm ? 12 : 24; refreshGuides(); });
        String recent = get("recentGuides");
        if (!recent.isEmpty() && query.isEmpty()) {
            section("RÉCEMMENT CONSULTÉS");
            for (String t : recent.split("\n")) for (String[] g : Logic.GUIDES)
                if (g[1].equals(t)) card("↺ " + g[1], g[0] + " • " + g[2] + " • " + g[3], "Rouvrir", () -> showGuide(g));
        }
        body = saved;
    }
    boolean isFav(String[] g) { for (String t : get("favGuides").split("\n")) if (t.equals(g[1])) return true; return false; }
    void toggleFav(String[] g) {
        List<String> favs = new ArrayList<>();
        for (String t : get("favGuides").split("\n")) if (!t.trim().isEmpty() && !t.equals(g[1])) favs.add(t);
        if (!isFav(g)) favs.add(g[1]);
        prefs.edit().putString("favGuides", String.join("\n", favs)).apply();
    }
    void showGuide(String[] g) {
        List<String> rec = new ArrayList<>(); rec.add(g[1]);
        for (String t : get("recentGuides").split("\n")) if (!t.trim().isEmpty() && !t.equals(g[1]) && rec.size() < 8) rec.add(t);
        prefs.edit().putString("recentGuides", String.join("\n", rec)).apply();
        String msg = g[0] + " • Niveau " + g[2] + " • " + g[3] + "\nOutils : " + g[4]
            + "\n\nSymptômes :\n" + g[5] + "\n\nÉtapes :\n" + g[6] + "\n\n⚠ Sécurité :\n" + g[7];
        new AlertDialog.Builder(this).setTitle(g[1]).setMessage(msg)
            .setPositiveButton(isFav(g) ? "★ Retirer des favoris" : "☆ Ajouter aux favoris", (d, w) -> { toggleFav(g); render(); })
            .setNeutralButton("Partager", (d, w) -> shareText(g[1] + "\n\n" + msg))
            .setNegativeButton("Fermer", null).show();
    }
    void shareText(String s) {
        Intent i = new Intent(Intent.ACTION_SEND); i.setType("text/plain"); i.putExtra(Intent.EXTRA_TEXT, s);
        try { startActivity(Intent.createChooser(i, "Partager")); } catch (Exception e) { toast("Aucune application de partage."); }
    }

    // ---------- diagnostic ----------
    void diagnostic() {
        section("1 · DOMAINE");
        String selected = get("selectedArea"); if (selected.isEmpty()) selected = "Téléphone";
        Spinner sp = new Spinner(this);
        sp.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, Logic.AREAS));
        sp.setSelection(Math.max(0, Arrays.asList(Logic.AREAS).indexOf(selected))); body.addView(sp);
        section("2 · DÉCRIVEZ LE PROBLÈME");
        EditText device = field("Appareil / modèle exact");
        EditText symptom = field("Symptômes observés (depuis quand ?)");
        EditText code = field("Code erreur / voyant / message (facultatif)");
        section("3 · RÉSULTAT");
        button("Préparer ma check-list interactive", () ->
            showDiagnosis(sp.getSelectedItem().toString(), device.getText().toString(),
                symptom.getText().toString(), code.getText().toString()));
        card("Avant toute manipulation", "Débranchez l'appareil lorsque c'est approprié. Ne démontez jamais un appareil sous tension. Batterie gonflée, secteur, haute tension, gaz, airbags ou freinage : arrêtez et faites appel à un professionnel.", null, null);
        section("GUIDES DU DOMAINE CHOISI");
        for (String[] g : Logic.GUIDES) if (g[0].equals(selected))
            card(g[1], g[2] + " • " + g[3] + " — " + g[5], "Ouvrir", () -> showGuide(g));
    }
    void showDiagnosis(String area, String device, String symptom, String code) {
        if (symptom.trim().isEmpty() && code.trim().isEmpty()) { toast("Ajoutez un symptôme ou un code."); return; }
        if (Logic.danger(symptom + " " + code))
            new AlertDialog.Builder(this).setTitle("⚠ Signal d'alerte détecté")
                .setMessage("Ton symptôme contient un mot à risque (batterie gonflée, gaz, fumée, freinage, secteur…). Arrête l'appareil, sécurise la zone et appelle un professionnel si le doute persiste. La check-list reste consultable.")
                .setPositiveButton("Compris", null).show();
        prefs.edit().putString("selectedArea", area).apply();
        List<String> steps = new ArrayList<>(Arrays.asList(
            "Reproduire le problème et noter les conditions d'apparition",
            "Inspection visuelle : câbles, connecteurs, voyants, dommages",
            "Alimentation/charge/fusibles contrôlés si sans danger",
            "Code exact recherché dans la notice du modèle",
            "Une seule hypothèse testée à la fois, résultat noté"));
        switch (area) {
            case "Téléphone": steps.addAll(Arrays.asList("Redémarrage effectué", "Câble/chargeur connu fonctionnel testé", "Espace libre vérifié", "Mises à jour vérifiées")); break;
            case "Informatique": steps.addAll(Arrays.asList("Périphériques externes débranchés", "Mode sans échec testé", "Températures vérifiées")); break;
            case "Automobile": steps.addAll(Arrays.asList("Code OBD-II exact relevé (avant effacement)", "Niveaux vérifiés", "Aucun danger freinage/direction")); break;
            case "Électroménager": steps.addAll(Arrays.asList("Modèle exact relevé", "Filtre accessible nettoyé", "Arrivée d'eau/air vérifiée")); break;
            case "Maison": steps.addAll(Arrays.asList("Vanne/disjoncteur du circuit identifié", "Zone séchée et sécurisée")); break;
            default: steps.add("Autre câble/source testé si applicable");
        }
        LinearLayout box = column(); box.setPadding(dp(18), dp(8), dp(18), dp(8));
        box.addView(text(area + " — " + device + "\n" + symptom + (code.isEmpty() ? "" : "\nCode : " + code), 14, ink(), false));
        List<CheckBox> boxes = new ArrayList<>();
        for (String s : steps) { CheckBox cb = new CheckBox(this); cb.setText(s); cb.setTextColor(ink()); boxes.add(cb); box.addView(cb); }
        box.addView(text("Check-list indicative, pas un diagnostic automatique ni une mesure matérielle.", 12, muted(), false));
        ScrollView sv = new ScrollView(this); sv.addView(box);
        new AlertDialog.Builder(this).setTitle("Plan de vérification").setView(sv)
            .setPositiveButton("Enregistrer le suivi", (d, w) -> {
                int done = 0; for (CheckBox cb : boxes) if (cb.isChecked()) done++;
                saveLine("history", stamp() + " — " + area + " / " + device + " : Diagnostic — " + symptom + " " + code
                    + " | Check-list " + done + "/" + boxes.size());
                open("Interventions");
            }).setNegativeButton("Fermer", null).show();
    }

    // ---------- listes éditables (formats historiques) ----------
    void editableLines(String key, String empty, String label) {
        String value = get(key);
        if (value.trim().isEmpty()) { card(empty, "Tes données restent stockées sur cet appareil.", null, null); return; }
        String[] lines = value.split("\n", -1);
        int rendered = 0, cap = calm ? 30 : 60;
        for (int i = lines.length - 1; i >= 0; i--) {
            if (lines[i].trim().isEmpty()) continue;
            if (++rendered > cap) { card("… et " + (lines.length - cap) + " ligne(s) plus ancienne(s)",
                "Affichage borné aux " + cap + " plus récentes pour rester fluide. Rien n'est supprimé : exporte en JSON pour tout voir.", null, null); break; }
            final int idx = i; final String line = lines[i];
            card(line, label + " • Toucher pour modifier / supprimer", "Modifier", () -> {
                EditText e = new EditText(this); e.setText(line); e.setSelection(e.length());
                new AlertDialog.Builder(this).setTitle(label).setView(e)
                    .setPositiveButton("Enregistrer", (d, w) -> { replaceLine(key, idx, e.getText().toString()); render(); })
                    .setNeutralButton("Partager", (d, w) -> shareText(line))
                    .setNegativeButton("Supprimer", (d, w) -> new AlertDialog.Builder(this)
                        .setMessage("Supprimer définitivement ?\n\n" + line)
                        .setPositiveButton("Supprimer", (x, y) -> { replaceLine(key, idx, null); render(); })
                        .setNegativeButton("Annuler", null).show()).show();
            });
        }
    }
    void replaceLine(String key, int idx, String newValue) {
        List<String> lines = new ArrayList<>(Arrays.asList(get(key).split("\n", -1)));
        if (idx < 0 || idx >= lines.size()) return;
        if (newValue == null) lines.remove(idx); else lines.set(idx, newValue);
        List<String> clean = new ArrayList<>();
        for (String l : lines) if (!l.trim().isEmpty()) clean.add(l);
        prefs.edit().putString(key, String.join("\n", clean)).apply();
    }

    void devices() {
        section("MES ÉQUIPEMENTS (" + count("devices") + ")");
        searchField("🔎 Filtrer mes appareils…", "", q -> { deviceFilter = q; render(); });
        editableLinesFiltered("devices", "Aucun appareil enregistré.", "Appareil", deviceFilter);
        section("AJOUTER UN APPAREIL");
        EditText name = field("Nom (ex. Galaxy A15)"), model = field("Marque / modèle / référence"),
            serial = field("Numéro de série (facultatif)"), notes = field("Notes (état, date d'achat…)");
        button("Enregistrer l'appareil", () -> {
            if (name.length() == 0) { toast("Indiquez un nom."); return; }
            saveLine("devices", name.getText() + " | " + model.getText() + " | " + serial.getText() + " | " + notes.getText());
            render();
        });
    }
    String deviceFilter = "";
    void editableLinesFiltered(String key, String empty, String label, String filter) {
        if (filter == null || filter.isEmpty()) { editableLines(key, empty, label); return; }
        String value = get(key); boolean any = false;
        String[] lines = value.split("\n", -1);
        for (int i = lines.length - 1; i >= 0; i--) {
            if (lines[i].trim().isEmpty() || !Logic.matches(lines[i], filter)) continue;
            any = true; final String line = lines[i];
            card(line, label + " (filtré — efface la recherche pour modifier)", null, null);
        }
        if (!any) card("Aucun résultat pour « " + filter + " »", "", null, null);
    }
    void interventions() {
        section("HISTORIQUE (" + count("history") + ") — TOTAL NOTÉ : "
            + String.format(Locale.FRANCE, "%.2f €", Logic.totalCosts(get("history"))));
        editableLines("history", "Aucune intervention enregistrée.", "Intervention");
        section("NOUVELLE INTERVENTION");
        EditText device = field("Appareil concerné"), work = field("Panne / travail réalisé / pièces"), cost = field("Coût (€), facultatif");
        cost.setInputType(android.text.InputType.TYPE_CLASS_NUMBER | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);
        button("Enregistrer l'intervention", () -> {
            if (device.length() == 0 || work.length() == 0) { toast("Complétez l'appareil et l'intervention."); return; }
            saveLine("history", stamp() + " — " + device.getText() + " : " + work.getText() + " | Coût : " + cost.getText() + " €");
            render();
        });
    }
    void inventory() {
        section("PIÈCES, CONSOMMABLES ET OUTILS (" + count("stock") + ")");
        editableLines("stock", "Inventaire vide.", "Référence");
        EditText item = field("Désignation"), qty = field("Quantité / unité"), location = field("Emplacement / compatibilité");
        button("Ajouter au stock", () -> {
            if (item.length() == 0) return;
            saveLine("stock", item.getText() + " | Qté : " + qty.getText() + " | " + location.getText()); render();
        });
    }
    void maintenance() {
        section("MES RAPPELS (" + count("maintenance") + ")");
        editableLines("maintenance", "Aucun rappel programmé.", "Entretien");
        EditText item = field("Appareil / équipement"), task = field("Entretien à effectuer"), date = field("Échéance (JJ/MM/AAAA)");
        button("Ajouter un rappel", () -> {
            if (item.length() == 0 || task.length() == 0) return;
            saveLine("maintenance", date.getText() + " — " + item.getText() + " : " + task.getText()); render();
        });
        section("IDÉES D'ENTRETIEN RÉGULIER");
        String[][] ideas = {{"Filtre lave-linge","Tous les 2-3 mois"},{"Détartrage cafetière/bouilloire","1 à 3 mois selon l'eau"},
            {"Pression des pneus","Chaque mois, à froid"},{"Joints frigo + grille arrière","2 fois par an"},
            {"Sauvegarde photos/documents","Chaque mois"},{"Piles détecteurs de fumée","Test mensuel, pile annuelle"}};
        for (String[] idea : ideas) card(idea[0], idea[1], "Ajouter en rappel", () -> {
            saveLine("maintenance", "— " + idea[0] + " : " + idea[1]); toast("Rappel ajouté"); render(); });
    }

    // ---------- tests appareil ----------
    void deviceTests() {
        section("CONTRÔLES ANDROID DISPONIBLES");
        try {
            Intent battery = registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
            if (battery != null) {
                int level = battery.getIntExtra("level", -1), scale = battery.getIntExtra("scale", 100);
                int pct = (level >= 0 && scale > 0) ? level * 100 / scale : -1;
                int temp = battery.getIntExtra("temperature", -1), voltage = battery.getIntExtra("voltage", -1);
                int status = battery.getIntExtra("status", -1), health = battery.getIntExtra("health", -1);
                card("🔋 Batterie", "Niveau : " + (pct >= 0 ? pct + " %" : "indisponible")
                    + " • Température : " + (temp >= 0 ? (temp / 10.0) + " °C" : "indisponible")
                    + " • Tension : " + (voltage >= 0 ? (voltage / 1000.0) + " V" : "indisponible")
                    + " • " + (status == 5 ? "Pleine" : status == 2 ? "En charge" : "Non signalée en charge")
                    + " • Santé Android : " + (health == 2 ? "bonne" : health == 3 ? "surchauffe" : health == 4 ? "morte" : health == 5 ? "surtension" : "non précisée"), null, null);
            }
            StatFs fs = new StatFs(Environment.getDataDirectory().getPath());
            long total = fs.getTotalBytes() / 1048576L, free = fs.getAvailableBytes() / 1048576L;
            card("💾 Stockage interne", "Libre : " + free + " Mo / " + total + " Mo (" + (total > 0 ? free * 100 / total : 0) + " % libre).", null, null);
            ActivityManager am = (ActivityManager) getSystemService(ACTIVITY_SERVICE);
            ActivityManager.MemoryInfo mi = new ActivityManager.MemoryInfo(); am.getMemoryInfo(mi);
            card("🧠 Mémoire vive", "Disponible : " + mi.availMem / 1048576L + " Mo / " + mi.totalMem / 1048576L
                + " Mo • Alerte mémoire : " + (mi.lowMemory ? "oui" : "non"), null, null);
            SensorManager sm = (SensorManager) getSystemService(SENSOR_SERVICE);
            List<Sensor> sensors = sm.getSensorList(Sensor.TYPE_ALL);
            StringBuilder sb = new StringBuilder();
            for (Sensor x : sensors) { if (sb.length() > 0) sb.append(", "); sb.append(x.getName()); }
            card("🧭 Capteurs détectés", sensors.size() + " capteur(s) exposé(s) par Android : " + sb, null, null);
            ConnectivityManager cm = (ConnectivityManager) getSystemService(CONNECTIVITY_SERVICE);
            NetworkInfo ni = cm != null ? cm.getActiveNetworkInfo() : null;
            card("📶 Réseau", ni != null && ni.isConnected() ? ni.getTypeName() + " connecté" : "Aucune connexion active détectée", null, null);
            card("📱 Appareil", Build.MANUFACTURER + " " + Build.MODEL + " • Android " + Build.VERSION.RELEASE
                + " (API " + Build.VERSION.SDK_INT + ")", null, null);
        } catch (Exception e) { card("Mesures système", "Certaines mesures ne sont pas accessibles : " + e.getMessage(), null, null); }

        section("TESTS INTERACTIFS");
        TextView pad = text("Touchez et faites glisser votre doigt ici", 15, ink(), true);
        pad.setGravity(Gravity.CENTER); pad.setPadding(dp(12), dp(35), dp(12), dp(35));
        pad.setBackground(shape(dark ? 0xff243447 : 0xffdce7ed, 18));
        LinearLayout.LayoutParams pp = new LinearLayout.LayoutParams(-1, dp(150)); pp.bottomMargin = dp(12); body.addView(pad, pp);
        final int[] n = {0};
        pad.setOnTouchListener((v, event) -> {
            if (event.getAction() == MotionEvent.ACTION_DOWN || event.getAction() == MotionEvent.ACTION_MOVE) {
                n[0]++; pad.setText("Écran tactile réactif\nMouvements : " + n[0] + "\nX : " + (int) event.getX() + " • Y : " + (int) event.getY());
                return true;
            }
            return event.getAction() == MotionEvent.ACTION_UP;
        });
        button("🎨 Test écran plein écran (couleurs / pixels)", this::screenTest);
        button("🔊 Test haut-parleur (bip)", () -> {
            try { ToneGenerator tg = new ToneGenerator(AudioManager.STREAM_MUSIC, 80);
                tg.startTone(ToneGenerator.TONE_PROP_BEEP, 600); } catch (Exception e) { toast("Son indisponible"); }
        });
        button("📳 Test vibration", () -> {
            try { Vibrator v = (Vibrator) getSystemService(VIBRATOR_SERVICE);
                if (v != null && v.hasVibrator()) {
                    if (Build.VERSION.SDK_INT >= 26) v.vibrate(VibrationEffect.createOneShot(400, VibrationEffect.DEFAULT_AMPLITUDE));
                    else v.vibrate(400);
                } else toast("Pas de vibreur détecté");
            } catch (Exception e) { toast("Vibration indisponible"); }
        });
        card("Limite", "Ces lectures utilisent les données fournies par Android. Elles ne certifient pas l'état réel de la batterie ou des capteurs et ne remplacent pas les diagnostics du fabricant.", null, null);
        ghostButton("Ouvrir les diagnostics Samsung (site officiel)", () ->
            openUrl("https://www.samsung.com/fr/support/mobile-devices/check-device-status-and-run-diagnostics-samsung-galaxy/"));
    }
    void screenTest() {
        final int[] colors = {0xff000000, 0xffffffff, 0xffff0000, 0xff00ff00, 0xff0000ff, 0xffffff00, 0xff808080};
        final String[] names = {"Noir — pixels allumés ?", "Blanc — taches ?", "Rouge", "Vert", "Bleu", "Jaune", "Gris — uniformité ?"};
        final int[] i = {0};
        TextView v = new TextView(this); v.setGravity(Gravity.CENTER); v.setTextSize(18); v.setTypeface(null, Typeface.BOLD);
        Dialog d = new Dialog(this, android.R.style.Theme_Black_NoTitleBar_Fullscreen);
        Runnable show = () -> { v.setBackgroundColor(colors[i[0] % colors.length]);
            v.setTextColor(i[0] % colors.length == 1 ? 0xff000000 : 0xffffffff);
            v.setText(names[i[0] % names.length] + "\n(toucher : couleur suivante, appui long : fermer)"); };
        show.run();
        v.setOnClickListener(x -> { i[0]++; show.run(); });
        v.setOnLongClickListener(x -> { d.dismiss(); return true; });
        d.setContentView(v); d.show();
    }

    // ---------- codes défaut ----------
    void codeLookup() {
        section("DÉCODEUR DE CODES OBD-II (" + Logic.obdCount() + " CODES INTÉGRÉS)");
        EditText code = field("Exemple : P0301, P0420, P0171…");
        LinearLayout holder = column();
        button("Analyser le code", () -> {
            String c = code.getText().toString().trim().toUpperCase(Locale.ROOT);
            if (c.isEmpty()) { toast("Saisissez un code."); return; }
            LinearLayout saved = body; body = holder; body.removeAllViews();
            card("Résultat : " + c, Logic.obd(c), null, null);
            ghostButton("Rechercher ce code en ligne", () -> openUrl("https://www.google.com/search?q=" + urlEncode(c + " OBD-II diagnostic causes tests")));
            ghostButton("Enregistrer dans le carnet", () -> {
                saveLine("history", stamp() + " — Automobile : Code " + c + " relevé"); toast("Noté dans le carnet"); });
            body = saved;
        });
        body.addView(holder);
        section("CODES FRÉQUENTS (TOUCHER POUR DÉCODER)");
        for (String c : new String[]{"P0171","P0300","P0301","P0420","P0442","P0455","P0562","P0700","U0100"})
            card(c, Logic.obd(c).split("\n")[0], "Détails", () ->
                new AlertDialog.Builder(this).setTitle(c).setMessage(Logic.obd(c)).setPositiveButton("Fermer", null).show());
        card("Important", "Un code défaut ne désigne pas automatiquement une pièce à remplacer. Relever les autres codes et les données figées avant tout effacement.", null, null);
        card("Connexion OBD-II", "La lecture directe avec un adaptateur Bluetooth n'est pas intégrée : LeafRepair décode les codes que tu relèves, il ne communique pas avec le véhicule.", null, null);
    }
    String urlEncode(String s) { try { return URLEncoder.encode(s, "UTF-8"); } catch (Exception e) { return s; } }
    void openUrl(String url) { try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url))); }
        catch (Exception e) { toast("Aucun navigateur disponible."); } }

    // ---------- calculateurs ----------
    double num(EditText e) { try { String s = e.getText().toString().trim().replace(',', '.');
        return s.isEmpty() ? Double.NaN : Double.parseDouble(s); } catch (Exception x) { return Double.NaN; } }
    String fmt(double v, String unit) { return Double.isNaN(v) ? "—" : String.format(Locale.FRANCE, "%.3g %s", v, unit); }
    void calculators() {
        section("LOI D'OHM — REMPLIR 2 VALEURS SUR 3");
        EditText u = field("Tension U (volts)"), i = field("Intensité I (ampères)"), r = field("Résistance R (ohms)");
        for (EditText e : new EditText[]{u, i, r})
            e.setInputType(android.text.InputType.TYPE_CLASS_NUMBER | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);
        LinearLayout holder = column();
        button("Calculer U / I / R / Puissance", () -> {
            double[] v = Logic.ohm(num(u), num(i), num(r));
            LinearLayout saved = body; body = holder; body.removeAllViews();
            card("Résultat", "U = " + fmt(v[0], "V") + "\nI = " + fmt(v[1], "A") + "\nR = " + fmt(v[2], "Ω")
                + "\nPuissance P = U×I = " + fmt(v[3], "W"), null, null);
            body = saved;
        });
        body.addView(holder);
        section("DIVISEUR DE TENSION");
        EditText vin = field("Tension d'entrée (V)"), r1 = field("R1 haut (Ω)"), r2 = field("R2 bas (Ω)");
        button("Calculer la tension de sortie", () ->
            toast("Sortie = " + fmt(Logic.divider(num(vin), num(r1), num(r2)), "V")));
        section("CONSOMMATION CARBURANT");
        EditText litres = field("Litres ajoutés"), km = field("Kilomètres parcourus");
        button("Calculer L/100 km", () -> toast(fmt(Logic.fuelPer100(num(litres), num(km)), "L/100 km")));
        section("COUPLE DE SERRAGE (APPROXIMATIF)");
        EditText force = field("Force appliquée (newtons, ~ kg × 9,81)"), arm = field("Longueur du bras (mètres)");
        button("Calculer le couple", () -> toast(fmt(Logic.torqueNm(num(force), num(arm)), "N·m")
            + " — toujours suivre le couple du constructeur pour roues/freins."));
        card("Repères rapides", "USB : 5 V • Voiture : ~12,6 V au repos, ~14 V moteur tournant • Prise maison : 230 V (professionnel) • 1 ch ≈ 736 W.", null, null);
    }

    // ---------- checklists prêtes ----------
    void checklists() {
        String[][] lists = {
            {"🚗 Avant un long trajet", "Pression des pneus à froid|Niveaux huile/refroidissement/lave-glace|Éclairage et essuie-glaces|Triangle + gilet + roue de secours ou kit|Papiers et assurance à bord"},
            {"🏠 Sécurité maison (trimestriel)", "Test détecteurs de fumée|Disjoncteur différentiel testé (bouton T)|Vanne d'eau générale localisée et manœuvrable|Joints et siphons sans fuite|Extincteur/couverture anti-feu accessibles"},
            {"❄ Rentrée d'hiver", "Purge des radiateurs|Chaudière entretenue|Joints de fenêtres vérifiés|Piles des thermostats/détecteurs|Gouttières dégagées"},
            {"🔩 Avant de démonter un appareil", "Débranché / batterie retirée|Photos à chaque étape|Vis triées par étape|Modèle exact et notice retrouvés|Pièce de rechange compatible vérifiée"},
            {"📱 Nouveau téléphone : mise en route", "Sauvegarde de l'ancien vérifiée|Comptes et double authentification transférés|Photos/documents copiés et ouverts|Ancien appareil effacé après contrôle|Coque + protection d'écran posées"},
            {"🧰 Contrôle outillage (annuel)", "Câbles et fiches sans dommage|Outils tranchants affûtés et protégés|Batteries stockées au sec, charge partielle|Rouille traitée, voile d'huile|Inventaire LeafRepair à jour"},
        };
        section("CHECKLISTS À COCHER (" + lists.length + ")");
        for (String[] l : lists) {
            final String[] items = l[1].split("\\|");
            card(l[0], items.length + " points à vérifier.", "Cocher", () -> {
                LinearLayout box = column(); box.setPadding(dp(18), dp(8), dp(18), dp(8));
                List<CheckBox> boxes = new ArrayList<>();
                for (String s : items) { CheckBox cb = new CheckBox(this); cb.setText(s); cb.setTextColor(ink()); boxes.add(cb); box.addView(cb); }
                ScrollView sv = new ScrollView(this); sv.addView(box);
                new AlertDialog.Builder(this).setTitle(l[0]).setView(sv)
                    .setPositiveButton("Enregistrer le suivi", (d, w) -> {
                        int done = 0; for (CheckBox cb : boxes) if (cb.isChecked()) done++;
                        saveLine("history", stamp() + " — Checklist " + l[0] + " : " + done + "/" + boxes.size());
                        toast("Checklist notée dans le carnet ✓"); open("Interventions");
                    }).setNegativeButton("Fermer", null).show();
            });
        }
    }

    // ---------- bibliothèque / outils ----------
    void library() {
        card("Guides de réparation iFixit", "Procédures illustrées par type d'appareil.", "Consulter", () -> openUrl("https://www.ifixit.com/Guide/"));
        card("Dépannage électroménager Repair Clinic", "Recherche par appareil, modèle et symptôme.", "Consulter", () -> openUrl("https://www.repairclinic.com/RepairHelp"));
        card("Diagnostics Galaxy Samsung", "Tests matériels officiels Galaxy.", "Consulter", () ->
            openUrl("https://www.samsung.com/fr/support/mobile-devices/check-device-status-and-run-diagnostics-samsung-galaxy/"));
        card("Vérifications après réparation", "Connecteurs, compatibilité des pièces, remontage.", "Consulter", () ->
            openUrl("https://www.ifixit.com/Wiki/Troubleshooting_Problems_After_a_Repair"));
        card("⚠ Fiche sécurité — batteries", "Ne pas percer, plier, chauffer ou comprimer une batterie. Gonflée ou endommagée : l'isoler et la confier à une filière adaptée.", null, null);
        card("⚠ Fiche sécurité — électricité", "Débrancher avant intervention, vérifier l'absence de tension avec un appareil adapté. Alimentations et condensateurs peuvent conserver une charge dangereuse.", null, null);
        card("⚠ Fiche sécurité — automobile", "Jamais sous un véhicule soutenu par un simple cric. Airbags, carburant, haute tension hybride/électrique et freins : compétences spécifiques.", null, null);
        section("MES NOTES TECHNIQUES (" + count("notes") + ")");
        editableLines("notes", "Aucune note personnelle.", "Note");
        EditText title = field("Titre de la note"), content = field("Procédure, référence de notice ou lien");
        button("Enregistrer une note", () -> {
            if (title.length() == 0 || content.length() == 0) return;
            saveLine("notes", title.getText() + " — " + content.getText()); render();
        });
    }
    void tools() {
        section("SAUVEGARDE");
        card("Exporter mes données (JSON)", "Appareils, interventions, inventaire, rappels, notes, favoris. Fichier à toi, lisible et réimportable ici.", "Exporter", this::exportData);
        card("Importer une sauvegarde JSON", "Fusionne sans effacer l'existant (doublons ignorés). Ancien format 0.2.0 accepté.", "Importer", this::importData);
        section("APPARENCE");
        card("Thème " + (dark ? "sombre" : "clair"), "Toucher pour basculer clair / sombre.", "Basculer", () -> {
            dark = !dark; prefs.edit().putBoolean("dark", dark).apply(); render(); });
        String[] names = new String[ACCENT_NAMES.length];
        for (int i = 0; i < names.length; i++) names[i] = (ACCENTS[i] == accent ? "● " : "○ ") + ACCENT_NAMES[i];
        chips(names, null, n -> {
            for (int i = 0; i < names.length; i++) if (names[i].equals(n)) accent = ACCENTS[i];
            prefs.edit().putInt("accent", accent).apply(); render();
        });
        chips(new String[]{"Texte normal", "Texte grand", "Texte très grand"},
            textScale == 0 ? "Texte normal" : textScale == 2 ? "Texte grand" : "Texte très grand", n -> {
                textScale = n.equals("Texte normal") ? 0 : n.equals("Texte grand") ? 2 : 4;
                prefs.edit().putInt("textScale", textScale).apply(); render();
            });
        card("🌙 Mode calme " + (calm ? "activé" : "désactivé"),
            "Listes plus courtes (12 guides, 30 lignes) pour un affichage léger et rapide.", "Basculer", () -> {
                calm = !calm; prefs.edit().putBoolean("calm", calm).apply(); render(); });
        section("ACCÈS RAPIDES");
        card("Tests de mon téléphone", "Batterie, stockage, capteurs, tactile, écran, son, vibration.", "Ouvrir", () -> open("Tests appareil"));
        card("Codes défaut OBD-II", Logic.obdCount() + " codes + structure.", "Ouvrir", () -> open("Codes défaut"));
        card("Calculateurs atelier", "Ohm, puissance, diviseur, consommation, couple.", "Ouvrir", () -> open("Calculateurs"));
        card("Checklists prêtes", "Trajet, maison, hiver, avant démontage.", "Ouvrir", () -> open("Checklists"));
        section("JOURNAL DE CRASH");
        String crash = get("crash");
        card(crash.isEmpty() ? "Aucun crash noté ✓" : "Dernier arrêt inattendu noté",
            crash.isEmpty() ? "Si l'application se ferme un jour sans raison, le détail apparaîtra ici au lieu de disparaître."
                : firstLines(crash, 8), crash.isEmpty() ? null : "Partager le journal",
            () -> shareText("LeafRepair journal de crash\n" + crash));
        section("À PROPOS");
        card("LeafRepair 0.5.0", "Atelier personnel hors ligne : " + Logic.GUIDES.length + " guides, " + Logic.obdCount()
            + " codes OBD. Données locales uniquement, aucun compte, aucune publicité.", null, null);
        card("Limites honnêtes", "Pas de connexion OBD-II Bluetooth, pas de diagnostic certifié, pas de base exhaustive de notices. Les guides sont des pistes de vérification sûres, pas des réparations garanties.", null, null);
        ghostButton("Effacer toutes les données locales…", () -> new AlertDialog.Builder(this)
            .setTitle("Tout effacer ?")
            .setMessage("Appareils, interventions, stock, rappels, notes et favoris seront supprimés de cette application. Exporte d'abord une sauvegarde si tu veux les garder.")
            .setNegativeButton("Annuler", null)
            .setPositiveButton("Tout effacer", (d, w) -> { prefs.edit().clear().apply(); dark = false; accent = ACCENTS[0]; textScale = 0; render(); }).show());
    }
    void exportData() {
        try {
            JSONObject o = new JSONObject();
            for (String k : new String[]{"devices","history","stock","maintenance","notes","favGuides","recentGuides","selectedArea"})
                o.put(k, get(k));
            o.put("app", "LeafRepair"); o.put("version", "0.5.0"); o.put("exportedAt", stamp());
            prefs.edit().putString("export", o.toString(2)).apply();
            Intent i = new Intent(Intent.ACTION_CREATE_DOCUMENT); i.addCategory(Intent.CATEGORY_OPENABLE);
            i.setType("application/json"); i.putExtra(Intent.EXTRA_TITLE, "LeafRepair-backup.json");
            startActivityForResult(i, 77);
        } catch (Exception e) { toast("Export impossible."); }
    }
    void importData() {
        Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT); i.addCategory(Intent.CATEGORY_OPENABLE);
        i.setType("application/json"); startActivityForResult(i, 78);
    }
    @Override protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (result != RESULT_OK || data == null || data.getData() == null) return;
        if (request == 77) {
            try (OutputStream out = getContentResolver().openOutputStream(data.getData())) {
                out.write(get("export").getBytes("UTF-8")); toast("Sauvegarde exportée ✓");
            } catch (Exception e) { toast("Échec de l'export."); }
        } else if (request == 78) {
            new Thread(() -> { try {
                StringBuilder sb = new StringBuilder();
                try (BufferedReader r = new BufferedReader(new InputStreamReader(getContentResolver().openInputStream(data.getData()), "UTF-8"))) {
                    String l; while ((l = r.readLine()) != null) sb.append(l).append("\n");
                }
                JSONObject o = new JSONObject(sb.toString());
                int added = 0;
                for (String k : new String[]{"devices","history","stock","maintenance","notes","favGuides"}) {
                    if (!o.has(k)) continue;
                    Set<String> existing = new HashSet<>(Arrays.asList(get(k).split("\n")));
                    for (String line : o.optString(k).split("\n"))
                        if (!line.trim().isEmpty() && !existing.contains(line)) { saveLine(k, line); existing.add(line); added++; }
                }
                final int a = added;
                mainHandler.post(() -> { toast(a + " ligne(s) importée(s), rien effacé ✓"); render(); });
            } catch (Exception e) { mainHandler.post(() -> toast("Import impossible : fichier non reconnu.")); }
            }).start();
        }
    }
}
