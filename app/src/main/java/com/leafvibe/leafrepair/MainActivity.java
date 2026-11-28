package com.leafvibe.leafrepair;

import android.app.*;
import android.os.Bundle;
import android.content.*;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.StatFs;
import android.app.ActivityManager;
import android.hardware.Sensor;
import android.hardware.SensorManager;
import java.net.URLEncoder;
import android.view.*;
import android.widget.*;
import org.json.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class MainActivity extends Activity {
    final int navy=0xff0f1b2b, green=0xff22c55e, ink=0xff192330, muted=0xff697787, paper=0xfff3f6f8, white=0xffffffff;
    LinearLayout root, body; String page="Accueil"; SharedPreferences prefs;
    final String[] areas={"Téléphone","Informatique","Électronique","Automobile","Électroménager","Maison","Audio & vidéo","Outillage"};
    @Override public void onCreate(Bundle b){super.onCreate(b);prefs=getSharedPreferences("leafrepair",0);render();}
    GradientDrawable shape(int color,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(radius);return d;}
    TextView text(String s,int size,int color,boolean bold){TextView v=new TextView(this);v.setText(s);v.setTextSize(size);v.setTextColor(color);v.setTypeface(null,bold?Typeface.BOLD:Typeface.NORMAL);return v;}
    LinearLayout column(){LinearLayout l=new LinearLayout(this);l.setOrientation(1);return l;}
    void open(String p){page=p;render();}
    String get(String k){return prefs.getString(k,"");}
    void saveLine(String key,String value){String old=get(key);prefs.edit().putString(key,old+(old.isEmpty()?"":"\n")+value).apply();}
    void card(String title,String detail,String action,Runnable run){
        LinearLayout c=column();c.setPadding(16,14,16,14);c.setBackground(shape(white,20));
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=10;body.addView(c,lp);
        c.addView(text(title,16,ink,true));TextView sub=text(detail,13,muted,false);LinearLayout.LayoutParams sp=new LinearLayout.LayoutParams(-1,-2);sp.topMargin=5;c.addView(sub,sp);
        if(action!=null){TextView a=text(action+"  ›",13,0xff168a49,true);LinearLayout.LayoutParams ap=new LinearLayout.LayoutParams(-1,-2);ap.topMargin=9;c.addView(a,ap);c.setOnClickListener(v->run.run());}
    }
    void button(String label,Runnable run){TextView b=text(label,14,white,true);b.setGravity(17);b.setPadding(14,14,14,14);b.setBackground(shape(green,15));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.bottomMargin=9;body.addView(b,p);b.setOnClickListener(v->run.run());}
    EditText field(String hint){EditText e=new EditText(this);e.setSingleLine(false);e.setHint(hint);e.setTextSize(14);e.setPadding(12,9,12,9);e.setBackground(shape(white,13));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.bottomMargin=9;body.addView(e,p);return e;}
    void section(String s){TextView v=text(s,13,muted,true);v.setPadding(2,8,2,8);body.addView(v);}
    void render(){
        root=column();root.setBackgroundColor(paper);setContentView(root);
        LinearLayout head=column();head.setPadding(19,15,19,15);head.setBackgroundColor(navy);
        LinearLayout brand=new LinearLayout(this);brand.setGravity(Gravity.CENTER_VERTICAL);TextView mark=text("✚",22,green,true);mark.setPadding(0,0,10,0);brand.addView(mark);brand.addView(text("LEAFREPAIR",13,green,true));head.addView(brand);
        head.addView(text(page.equals("Accueil")?"Votre atelier de réparation":page,24,white,true));
        head.addView(text("Diagnostiquer • Réparer • Entretenir",12,0xffc7d2df,false));root.addView(head);
        ScrollView scroll=new ScrollView(this);body=column();body.setPadding(15,15,15,22);scroll.addView(body);root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        switch(page){
            case "Accueil": home();break;
            case "Diagnostic": diagnostic();break;
            case "Appareils": devices();break;
            case "Interventions": interventions();break;
            case "Inventaire": inventory();break;
            case "Entretien": maintenance();break;
            case "Bibliothèque": library();break;
            case "Outils": tools();break;
            case "Tests appareil": deviceTests();break;
            case "Codes défaut": codeLookup();break;
            default: home();
        }
        LinearLayout nav=new LinearLayout(this);nav.setBackgroundColor(white);
        String[] tabs={"Accueil","Diagnostic","Appareils","Interventions","Outils"};
        for(String tab:tabs){TextView b=text(navLabel(tab),10,page.equals(tab)?green:muted,true);b.setGravity(17);b.setPadding(2,13,2,13);nav.addView(b,new LinearLayout.LayoutParams(0,-2,1));b.setOnClickListener(v->open(tab));}
        root.addView(nav);
    }
    String navLabel(String s){switch(s){case "Appareils":return "▣ Appareils";case "Interventions":return "🛠 Suivi";case "Diagnostic":return "⌕ Diagnostic";case "Outils":return "⚙ Outils";default:return "⌂ Accueil";}}
    void home(){
        card("Tests de mon téléphone","Batterie, stockage, RAM, réseau, capteurs et test tactile.","Lancer",()->open("Tests appareil"));
        card("Recherche de codes défaut","Décodeur OBD-II de base et recherche technique.","Rechercher",()->open("Codes défaut"));
        card("Diagnostic guidé","Identifier les vérifications utiles à partir d'un symptôme ou d'un code erreur.","Démarrer",()->open("Diagnostic"));
        card("Mon parc d'appareils",count("devices")+" équipement(s) enregistré(s). Modèles, numéros et notes.","Gérer",()->open("Appareils"));
        card("Carnet d'interventions",count("history")+" intervention(s) conservée(s), avec date et coût.","Consulter",()->open("Interventions"));
        card("Pièces & outillage",count("stock")+" référence(s) dans votre inventaire.","Ouvrir",()->open("Inventaire"));
        card("Planning d'entretien",count("maintenance")+" rappel(s) enregistré(s).","Planifier",()->open("Entretien"));
        card("Bibliothèque technique","Notices, liens utiles, procédures et notes personnelles.","Explorer",()->open("Bibliothèque"));
        section("DOMAINES DE RÉPARATION");
        for(String a:areas)card("🔧 "+a,areaDesc(a),"Explorer",()->{prefs.edit().putString("selectedArea",a).apply();open("Diagnostic");});
        card("Sauvegarde & outils","Exporter ou restaurer vos données locales au format JSON.","Ouvrir",()->open("Outils"));
    }
    int count(String key){String s=get(key);if(s.isEmpty())return 0;return s.split("\n").length;}
    String areaDesc(String a){
        switch(a){case "Téléphone":return "Charge, batterie, écran, réseau, stockage et lenteurs.";
        case "Informatique":return "PC, démarrage, composants, système, réseau et périphériques.";
        case "Électronique":return "Connecteurs, composants, alimentation et circuits hors tension.";
        case "Automobile":return "Entretien, symptômes et lecture de codes avec matériel compatible.";
        case "Électroménager":return "Lavage, froid, cuisson et petits appareils.";
        case "Maison":return "Plomberie, menuiserie, chauffage et petits travaux.";
        case "Audio & vidéo":return "Casques, enceintes, téléviseurs et connectique.";
        default:return "Outils, consommables, contrôle et entretien.";}}
    void diagnostic(){
        section("1 · DOMAINE");String selected=get("selectedArea");if(selected.isEmpty())selected="Téléphone";
        Spinner sp=new Spinner(this);ArrayAdapter<String> ad=new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,areas);sp.setAdapter(ad);int ix=Arrays.asList(areas).indexOf(selected);sp.setSelection(Math.max(0,ix));body.addView(sp);
        section("2 · DÉCRIVEZ LE PROBLÈME");EditText device=field("Appareil / modèle exact");EditText symptom=field("Symptômes observés (depuis quand ?)");
        EditText code=field("Code erreur / voyant / message (facultatif)");
        section("3 · RÉSULTAT");button("Préparer mon diagnostic",()->showDiagnosis(sp.getSelectedItem().toString(),device.getText().toString(),symptom.getText().toString(),code.getText().toString()));
        card("Avant toute manipulation","Débranchez l'appareil lorsque c'est approprié. Ne démontez jamais un appareil sous tension. Batterie gonflée, secteur, haute tension, gaz, airbags ou freinage : arrêtez et faites appel à un professionnel.",null,null);
    }
    void showDiagnosis(String area,String device,String symptom,String code){
        if(symptom.trim().isEmpty()&&code.trim().isEmpty()){new AlertDialog.Builder(this).setMessage("Ajoutez au moins un symptôme ou un code erreur.").setPositiveButton("OK",null).show();return;}
        StringBuilder msg=new StringBuilder("Domaine : "+area+"\nAppareil : "+device+"\n\nPistes de vérification :\n");
        msg.append("1. Reproduire le problème et noter les conditions d'apparition.\n2. Vérifier visuellement les câbles, connecteurs, voyants et dommages externes.\n3. Contrôler alimentation, charge ou fusibles uniquement si cela peut être fait sans danger.\n4. Rechercher le code exact dans la notice du modèle.\n5. Tester une seule hypothèse à la fois et noter le résultat.\n");
        if(area.equals("Téléphone"))msg.append("\nPistes : redémarrage, câble/chargeur connu fonctionnel, espace libre, mises à jour et état de la batterie.");
        if(area.equals("Informatique"))msg.append("\nPistes : périphériques externes, alimentation, démarrage en mode sans échec, température et journaux système.");
        if(area.equals("Automobile"))msg.append("\nPistes : relever le code OBD-II exact et ses données associées. Ne pas effacer les défauts avant de les noter. Ne pas conduire si freinage, direction ou moteur présentent un danger.");
        if(area.equals("Électroménager"))msg.append("\nPistes : modèle exact, code affiché, arrivée d'eau/air, filtre accessible et alimentation débranchée.");
        if(!code.trim().isEmpty())msg.append("\n\nCode relevé : ").append(code);
        msg.append("\n\nCette aide est une check-list indicative, pas un diagnostic automatique ni une mesure matérielle.");
        new AlertDialog.Builder(this).setTitle("Plan de vérification").setMessage(msg.toString()).setPositiveButton("Enregistrer", (d,w)->{saveLine("history",stamp()+" — "+area+" / "+device+" : Diagnostic — "+symptom+" "+code);open("Interventions");}).setNegativeButton("Fermer",null).show();
    }
    String stamp(){return new SimpleDateFormat("dd/MM/yyyy HH:mm",Locale.FRANCE).format(new Date());}
    void devices(){
        section("MES ÉQUIPEMENTS");showLines("devices","Aucun appareil enregistré.","Appareil");
        section("AJOUTER UN APPAREIL");EditText name=field("Nom (ex. Galaxy A15)");EditText model=field("Marque / modèle / référence");EditText serial=field("Numéro de série ou identifiant (facultatif)");EditText notes=field("Notes (état, date d'achat...)");
        button("Enregistrer l'appareil",()->{if(name.length()==0){toast("Indiquez un nom.");return;}saveLine("devices",name.getText()+" | "+model.getText()+" | "+serial.getText()+" | "+notes.getText());open("Appareils");});
    }
    void interventions(){
        section("HISTORIQUE");showLines("history","Aucune intervention enregistrée.","Intervention");
        section("NOUVELLE INTERVENTION");EditText device=field("Appareil concerné");EditText work=field("Panne / travail réalisé / pièces");EditText cost=field("Coût (€), facultatif");
        button("Enregistrer l'intervention",()->{if(device.length()==0||work.length()==0){toast("Complétez l'appareil et l'intervention.");return;}saveLine("history",stamp()+" — "+device.getText()+" : "+work.getText()+" | Coût : "+cost.getText()+" €");open("Interventions");});
    }
    void inventory(){
        section("PIÈCES, CONSOMMABLES ET OUTILS");showLines("stock","Inventaire vide.","Référence");
        EditText item=field("Désignation");EditText qty=field("Quantité / unité");EditText location=field("Emplacement / compatibilité");button("Ajouter au stock",()->{if(item.length()==0)return;saveLine("stock",item.getText()+" | Qté : "+qty.getText()+" | "+location.getText());open("Inventaire");});
    }
    void maintenance(){
        section("MES RAPPELS");showLines("maintenance","Aucun rappel programmé.","Entretien");
        EditText item=field("Appareil / équipement");EditText task=field("Entretien à effectuer");EditText date=field("Échéance (JJ/MM/AAAA)");
        button("Ajouter un rappel",()->{if(item.length()==0||task.length()==0)return;saveLine("maintenance",date.getText()+" — "+item.getText()+" : "+task.getText());open("Entretien");});
    }

    void deviceTests(){
        section("CONTRÔLES ANDROID DISPONIBLES");
        try {
            Intent battery=getApplicationContext().registerReceiver(null,new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
            if(battery!=null){
                int level=battery.getIntExtra("level",-1), scale=battery.getIntExtra("scale",100);
                int pct=(level>=0&&scale>0)?level*100/scale:-1;
                int temp=battery.getIntExtra("temperature",-1), voltage=battery.getIntExtra("voltage",-1);
                int status=battery.getIntExtra("status",-1);
                card("Batterie","Niveau : "+(pct>=0?pct+" %":"indisponible")+" • Température : "+(temp>=0?(temp/10.0)+" °C":"indisponible")+" • Tension : "+(voltage>=0?(voltage/1000.0)+" V":"indisponible")+" • "+(status==5?"Pleine":status==2?"En charge":"Non signalée en charge"),null,null);
            }
            StatFs fs=new StatFs(android.os.Environment.getDataDirectory().getPath());
            long total=fs.getTotalBytes()/1048576L, free=fs.getAvailableBytes()/1048576L;
            card("Stockage interne","Libre : "+free+" Mo / "+total+" Mo ("+(total>0?free*100/total:0)+" % libre).",null,null);
            ActivityManager am=(ActivityManager)getSystemService(ACTIVITY_SERVICE);
            ActivityManager.MemoryInfo mi=new ActivityManager.MemoryInfo(); am.getMemoryInfo(mi);
            card("Mémoire vive","Disponible : "+mi.availMem/1048576L+" Mo • Seuil bas : "+mi.threshold/1048576L+" Mo • Alerte mémoire : "+(mi.lowMemory?"oui":"non"),null,null);
            SensorManager sm=(SensorManager)getSystemService(SENSOR_SERVICE);
            List<Sensor> sensors=sm.getSensorList(Sensor.TYPE_ALL);
            StringBuilder sb=new StringBuilder(); for(Sensor x:sensors){if(sb.length()>0)sb.append(", ");sb.append(x.getName());}
            card("Capteurs détectés",sensors.size()+" capteur(s) exposé(s) par Android : "+sb,null,null);
            ConnectivityManager cm=(ConnectivityManager)getSystemService(CONNECTIVITY_SERVICE);
            NetworkInfo ni=cm!=null?cm.getActiveNetworkInfo():null;
            card("Réseau",ni!=null&&ni.isConnected()?ni.getTypeName()+" connecté":"Aucune connexion active détectée",null,null);
        } catch(Exception e){card("Mesures système","Certaines mesures ne sont pas accessibles : "+e.getMessage(),null,null);}
        section("TEST DE L'ÉCRAN TACTILE");
        TextView pad=text("Touchez et faites glisser votre doigt ici",15,ink,true);
        pad.setGravity(17);pad.setPadding(12,35,12,35);pad.setBackground(shape(0xffdce7ed,18));
        LinearLayout.LayoutParams pp=new LinearLayout.LayoutParams(-1,210);pp.bottomMargin=12;body.addView(pad,pp);
        final int[] n={0};
        pad.setOnTouchListener((v,event)->{if(event.getAction()==android.view.MotionEvent.ACTION_DOWN||event.getAction()==android.view.MotionEvent.ACTION_MOVE){n[0]++;pad.setText("Écran tactile réactif\nMouvements : "+n[0]+"\nX : "+(int)event.getX()+" • Y : "+(int)event.getY());return true;}return event.getAction()==android.view.MotionEvent.ACTION_UP;});
        card("Limite","Ces lectures utilisent les données fournies par Android. Elles ne certifient pas l'état réel de la batterie ou des capteurs et ne remplacent pas Samsung Members.",null,null);
        button("Ouvrir les diagnostics Samsung",()->{Intent i=getPackageManager().getLaunchIntentForPackage("com.samsung.android.voc");if(i!=null)startActivity(i);else openUrl("https://www.samsung.com/fr/support/mobile-devices/check-device-status-and-run-diagnostics-samsung-galaxy/");});
    }
    void codeLookup(){
        section("DÉCODEUR DE CODES OBD-II");
        EditText code=field("Exemple : P0301, P0420, P0171…");
        button("Analyser le code",()->{String c=code.getText().toString().trim().toUpperCase(Locale.ROOT);if(c.isEmpty()){toast("Saisissez un code.");return;}card("Résultat : "+c,obdDescription(c),null,null);button("Rechercher ce code en ligne",()->openUrl("https://www.google.com/search?q="+urlEncode(c+" OBD-II diagnostic causes tests")));});
        card("Important","Un code défaut ne désigne pas automatiquement une pièce à remplacer. Relever les autres codes et les données figées avant tout effacement.",null,null);
        card("Connexion OBD-II","La lecture directe avec un adaptateur Bluetooth n'est pas encore intégrée. Cette version ne prétend donc pas communiquer avec le véhicule.",null,null);
    }
    String obdDescription(String c){
        switch(c){
            case "P0100":return "Débitmètre d'air (MAF), anomalie de circuit. Vérifier connecteur, faisceau et alimentation avant remplacement.";
            case "P0115":return "Capteur de température du liquide de refroidissement : contrôler connectique, câblage et cohérence à froid.";
            case "P0171":return "Mélange trop pauvre, banc 1. Causes possibles : prise d'air, fuite admission, pression carburant ou mesure MAF.";
            case "P0172":return "Mélange trop riche, banc 1. Examiner mesures MAF, pression carburant, injecteurs et sonde lambda.";
            case "P0300":return "Ratés d'allumage aléatoires ou multiples. Vérifier allumage, alimentation carburant et compression.";
            case "P0301":return "Raté d'allumage cylindre 1. Contrôler bougie, bobine, injecteur et compression selon la documentation moteur.";
            case "P0420":return "Efficacité catalyseur sous le seuil, banc 1. Vérifier fuites d'échappement, ratés et sondes lambda avant conclusion.";
            case "P0442":return "Petite fuite du système EVAP. Contrôler bouchon et conduites selon la procédure constructeur.";
            case "P0500":return "Signal de vitesse véhicule : contrôler capteur, connecteur, faisceau et données ABS/boîte.";
            case "P0700":return "Défaut signalé par le calculateur de transmission. Lire les codes spécifiques du module de boîte.";
            default:return "Code absent du mini-référentiel. Rechercher le code exact avec marque, modèle, année et motorisation : les définitions constructeur peuvent différer.";
        }
    }
    String urlEncode(String s){try{return URLEncoder.encode(s,"UTF-8");}catch(Exception e){return s;}}
    void openUrl(String url){try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(url)));}catch(Exception e){toast("Aucun navigateur disponible.");}}

    void library(){
        card("Guides de réparation iFixit","Procédures illustrées par type d'appareil : téléphones, ordinateurs, électronique, véhicules, électroménager et maison.","Consulter",()->openUrl("https://www.ifixit.com/Guide/"));
        card("Dépannage électroménager Repair Clinic","Recherche par type d'appareil, référence de modèle et symptôme.","Consulter",()->openUrl("https://www.repairclinic.com/RepairHelp"));
        card("Diagnostics Galaxy Samsung","Procédures officielles pour lancer des tests matériels sur les appareils Galaxy.","Consulter",()->openUrl("https://www.samsung.com/fr/support/mobile-devices/check-device-status-and-run-diagnostics-samsung-galaxy/"));
        card("Vérifications après réparation","Contrôle des connecteurs, de la compatibilité des pièces et du remontage.","Consulter",()->openUrl("https://www.ifixit.com/Wiki/Troubleshooting_Problems_After_a_Repair"));
        card("Fiche sécurité — batteries","Ne pas percer, plier, chauffer ou comprimer une batterie. Une batterie gonflée ou endommagée doit être isolée sans la manipuler inutilement et confiée à une filière adaptée.",null,null);
        card("Fiche sécurité — électricité","Débrancher avant intervention. Vérifier l'absence de tension avec un appareil adapté et maîtrisé. Les alimentations et condensateurs peuvent conserver une charge dangereuse.",null,null);
        card("Fiche sécurité — automobile","Ne jamais travailler sous un véhicule soutenu uniquement par un cric. Airbags, carburant, haute tension hybride/électrique et freins nécessitent des compétences spécifiques.",null,null);
        section("MES NOTES TECHNIQUES");showLines("notes","Aucune note personnelle.","Note");
        EditText title=field("Titre de la note");EditText content=field("Procédure, référence de notice ou lien");button("Enregistrer une note",()->{if(title.length()==0||content.length()==0)return;saveLine("notes",title.getText()+" — "+content.getText());open("Bibliothèque");});
    }
    void showLines(String key,String empty,String label){String value=get(key);if(value.isEmpty())card(empty,"Vos données restent stockées sur cet appareil.",null,null);else{String[] lines=value.split("\n");for(int i=lines.length-1;i>=0;i--)if(!lines[i].trim().isEmpty())card(lines[i],label+" • Donnée locale",null,null);}}
    void tools(){
        card("Tests de mon téléphone","Batterie, stockage, RAM, réseau, capteurs et écran tactile.","Ouvrir",()->open("Tests appareil"));
        card("Recherche de codes défaut","Décodeur OBD-II et recherche externe.","Ouvrir",()->open("Codes défaut"));
        card("Sauvegarder mes données","Créer un fichier JSON contenant appareils, interventions, inventaire, rappels et notes.","Exporter",()->exportData());
        card("À propos","LeafRepair 0.2.0 • Atelier personnel hors ligne. Les informations restent enregistrées localement dans l'application.",null,null);
        card("Limites actuelles","Pas de lecture directe des capteurs, pas de diagnostic IA certifié, pas de connexion OBD-II ni de base exhaustive de notices. Les résultats sont des pistes de vérification.",null,null);
        button("Effacer toutes les données locales",()->new AlertDialog.Builder(this).setTitle("Confirmation").setMessage("Supprimer les appareils, interventions, stocks, rappels et notes ?").setNegativeButton("Annuler",null).setPositiveButton("Supprimer",(d,w)->{prefs.edit().clear().apply();render();}).show());
    }
    void toast(String s){Toast.makeText(this,s,Toast.LENGTH_SHORT).show();}
    void exportData(){
        try{JSONObject o=new JSONObject();for(String k:new String[]{"devices","history","stock","maintenance","notes"})o.put(k,get(k));o.put("app","LeafRepair");o.put("version","0.2.0");o.put("exportedAt",stamp());Intent i=new Intent(Intent.ACTION_CREATE_DOCUMENT);i.addCategory(Intent.CATEGORY_OPENABLE);i.setType("application/json");i.putExtra(Intent.EXTRA_TITLE,"LeafRepair-backup.json");prefs.edit().putString("export",o.toString(2)).apply();startActivityForResult(i,77);}catch(Exception e){toast("Export impossible.");}
    }
    @Override protected void onActivityResult(int request,int result,Intent data){super.onActivityResult(request,result,data);if(request==77&&result==RESULT_OK&&data!=null)try(java.io.OutputStream out=getContentResolver().openOutputStream(data.getData())){out.write(get("export").getBytes("UTF-8"));toast("Sauvegarde exportée.");}catch(Exception e){toast("Échec de l'export.");}}
}