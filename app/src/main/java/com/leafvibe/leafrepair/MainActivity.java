package com.leafvibe.leafrepair;

import android.app.*;
import android.os.Bundle;
import android.content.*;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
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
            default: home();
        }
        LinearLayout nav=new LinearLayout(this);nav.setBackgroundColor(white);
        String[] tabs={"Accueil","Diagnostic","Appareils","Interventions","Outils"};
        for(String tab:tabs){TextView b=text(navLabel(tab),10,page.equals(tab)?green:muted,true);b.setGravity(17);b.setPadding(2,13,2,13);nav.addView(b,new LinearLayout.LayoutParams(0,-2,1));b.setOnClickListener(v->open(tab));}
        root.addView(nav);
    }
    String navLabel(String s){switch(s){case "Appareils":return "▣ Appareils";case "Interventions":return "🛠 Suivi";case "Diagnostic":return "⌕ Diagnostic";case "Outils":return "⚙ Outils";default:return "⌂ Accueil";}}
    void home(){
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
    void library(){
        card("Fiche sécurité — batteries","Ne pas percer, plier, chauffer ou comprimer une batterie. Une batterie gonflée ou endommagée doit être isolée sans la manipuler inutilement et confiée à une filière adaptée.",null,null);
        card("Fiche sécurité — électricité","Débrancher avant intervention. Vérifier l'absence de tension avec un appareil adapté et maîtrisé. Les alimentations et condensateurs peuvent conserver une charge dangereuse.",null,null);
        card("Fiche sécurité — automobile","Ne jamais travailler sous un véhicule soutenu uniquement par un cric. Airbags, carburant, haute tension hybride/électrique et freins nécessitent des compétences spécifiques.",null,null);
        section("MES NOTES TECHNIQUES");showLines("notes","Aucune note personnelle.","Note");
        EditText title=field("Titre de la note");EditText content=field("Procédure, référence de notice ou lien");button("Enregistrer une note",()->{if(title.length()==0||content.length()==0)return;saveLine("notes",title.getText()+" — "+content.getText());open("Bibliothèque");});
    }
    void showLines(String key,String empty,String label){String value=get(key);if(value.isEmpty())card(empty,"Vos données restent stockées sur cet appareil.",null,null);else{String[] lines=value.split("\n");for(int i=lines.length-1;i>=0;i--)if(!lines[i].trim().isEmpty())card(lines[i],label+" • Donnée locale",null,null);}}
    void tools(){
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