package com.leafvibe.leafrepair;

import java.text.Normalizer;
import java.util.*;

/** Logique pure LeafRepair : guides, codes OBD-II, recherche. Testable hors Android. */
public final class Logic {
    private Logic() {}

    public static final String[] AREAS = {"Téléphone","Informatique","Électronique","Automobile",
        "Électroménager","Maison","Audio & vidéo","Outillage"};

    public static String norm(String s) {
        if (s == null) return "";
        String n = Normalizer.normalize(s.toLowerCase(Locale.FRANCE), Normalizer.Form.NFD);
        return n.replaceAll("\\p{M}", "");
    }
    public static boolean matches(String haystack, String query) {
        String h = norm(haystack);
        for (String w : norm(query).trim().split("\\s+")) if (!w.isEmpty() && !h.contains(w)) return false;
        return true;
    }

    // {domaine, titre, niveau, durée, outils, symptômes, étapes, sécurité}
    public static final String[][] GUIDES = {
    {"Téléphone","Ne charge plus","Facile","15 min","Autre câble + chargeur, lampe, cure-dent en bois",
     "Aucun voyant de charge, charge intermittente, pourcentage figé.",
     "1. Essayer un câble et un chargeur connus fonctionnels.\n2. Éclairer le port : poussière ou peluche ? Retirer doucement au cure-dent en bois, téléphone éteint.\n3. Redémarrer le téléphone.\n4. Tester une autre prise murale, sans multiprise.\n5. Si charge sans fil possible, tester : si elle marche, le port est suspect.\n6. Noter si le téléphone chauffe anormalement pendant la charge.",
     "Batterie gonflée, odeur ou chaleur forte : arrêter, ne pas charger, professionnel."},
    {"Téléphone","Batterie qui se vide vite","Facile","20 min","Aucun",
     "Autonomie en chute, téléphone chaud au repos, pourcentage qui saute.",
     "1. Réglages > Batterie : repérer l'application qui consomme le plus.\n2. Mettre à jour système et applications.\n3. Réduire luminosité, désactiver localisation permanente des applis gourmandes.\n4. Redémarrer.\n5. Tester une journée en mode avion partiel pour isoler réseau vs batterie.\n6. Si le téléphone a plus de 3 ans et s'éteint à 20 %, batterie usée probable.",
     "Ne jamais percer ni plier une batterie. Gonflement = arrêt immédiat."},
    {"Téléphone","Écran noir mais téléphone vivant","Moyen","20 min","Chargeur, lampe",
     "Vibrations/sonnerie présents, écran noir, tactile parfois réactif.",
     "1. Brancher 15 min puis redémarrage forcé (boutons selon modèle, souvent Power + Volume bas 10 s).\n2. Appeler le téléphone depuis un autre : sonne-t-il ?\n3. Lampe rasante sur l'écran : image très faible = rétroéclairage suspect.\n4. Retirer coque et protection d'écran fissurée qui appuie.\n5. Si chute récente : connecteur d'écran ou dalle, atelier.",
     "Ne pas forcer l'ouverture : batterie collée, risque de perforation."},
    {"Téléphone","Stockage plein","Facile","30 min","Aucun (sauvegarde conseillée)",
     "« Espace insuffisant », mises à jour impossibles, appareil photo bloqué.",
     "1. Réglages > Stockage : identifier le plus gros poste (vidéos, applis, cache).\n2. Vider le cache des applis (pas les données).\n3. Trier vidéos et téléchargements, sauvegarder avant suppression.\n4. Désinstaller les applis inutilisées.\n5. Garder au moins 10 % libres pour la fluidité.",
     "Sauvegarder photos et documents avant tout tri massif."},
    {"Téléphone","Wi-Fi ou réseau instable","Facile","15 min","Aucun",
     "Déconnexions, appels coupés, 4G lente alors que d'autres téléphones vont bien.",
     "1. Mode avion 10 s puis désactiver.\n2. Oublier le réseau Wi-Fi puis se reconnecter.\n3. Retirer la coque métallique éventuelle, tester près de la box.\n4. Réinitialiser les réglages réseau (les mots de passe Wi-Fi seront à ressaisir).\n5. Vérifier la SIM : bien en place, non oxydée ; tester dans un autre téléphone.",
     "La réinitialisation réseau efface les réseaux Wi-Fi enregistrés : les noter avant."},
    {"Téléphone","Téléphone tombé dans l'eau","Moyen","1 h + séchage","Chiffon sec, ventilateur",
     "Écran qui clignote, haut-parleur étouffé, charge refusée après immersion.",
     "1. Éteindre immédiatement, ne pas charger.\n2. Retirer coque, SIM, carte mémoire.\n3. Sécher l'extérieur, secouer doucement port vers le bas.\n4. Air sec ventilé 24-48 h. Le riz est peu efficace : préférer sachets de silice.\n5. Ne rallumer qu'après séchage complet, tester chaque fonction, noter ce qui reste défaillant.",
     "Ne jamais charger un téléphone mouillé. Corrosion possible même après retour à la normale."},
    {"Informatique","PC qui ne démarre plus","Moyen","30 min","Autre câble d'alimentation, lampe",
     "Aucun voyant, ventilateur muet, ou boucle de redémarrage.",
     "1. Vérifier prise, multiprise, interrupteur de l'alimentation (tour).\n2. Débrancher tous les périphériques USB.\n3. Portable : retirer chargeur, maintenir Power 20 s, rebrancher, démarrer.\n4. Écouter bips et voyants : noter la séquence exacte.\n5. Tester avec un autre écran/câble si le PC semble démarrer sans image.",
     "Ne pas ouvrir une alimentation PC : condensateurs dangereux même débranchés."},
    {"Informatique","PC très lent","Facile","45 min","Aucun",
     "Démarrage long, disque à 100 %, ventilateur constant.",
     "1. Gestionnaire des tâches : processus qui sature CPU/disque/mémoire.\n2. Désactiver les programmes de démarrage inutiles.\n3. Libérer 15 % du disque système.\n4. Analyse antivirus complète.\n5. Mises à jour système et pilotes.\n6. Disque mécanique ancien : un SSD change tout, sauvegarder avant migration.",
     "Sauvegarde des documents avant tout nettoyage ou changement de disque."},
    {"Informatique","Pas de connexion Internet","Facile","20 min","Câble Ethernet si possible",
     "« Pas d'Internet », Wi-Fi connecté sans accès, autres appareils OK ou non.",
     "1. Tester un autre appareil sur la même box : box ou PC ?\n2. Redémarrer la box (débrancher 30 s).\n3. Oublier/reconnecter le Wi-Fi, tester en Ethernet.\n4. Désactiver VPN/proxy temporairement.\n5. Pilote réseau : désactiver/réactiver la carte dans le gestionnaire de périphériques.",
     "Noter les réglages avant réinitialisation réseau complète."},
    {"Informatique","Écran bleu / plantages","Moyen","45 min","Aucun",
     "Écran bleu avec code, redémarrages aléatoires, gel complet.",
     "1. Photographier le code d'erreur exact.\n2. Noter depuis quand : nouveau pilote, logiciel, barrette mémoire ?\n3. Désinstaller le dernier changement.\n4. Tester la mémoire (diagnostic mémoire Windows).\n5. Surveiller températures et poussière des ventilateurs.\n6. Sauvegarder : un disque mourant peut provoquer ces symptômes.",
     "Sauvegarder d'abord : les plantages répétés peuvent annoncer une panne disque."},
    {"Informatique","Imprimante qui n'imprime pas","Facile","20 min","Papier, autre câble USB",
     "File d'attente bloquée, « hors ligne », pages blanches.",
     "1. Papier, encre/toner, bourrage : contrôle visuel complet.\n2. Éteindre imprimante et PC, rallumer l'imprimante d'abord.\n3. Vider la file d'attente d'impression.\n4. Tester en USB direct si elle est en Wi-Fi.\n5. Réinstaller le pilote du fabricant pour le modèle exact.",
     "Ne pas forcer sur un bourrage : suivre le chemin papier du manuel."},
    {"Informatique","Récupérer un fichier supprimé","Moyen","30 min","Clé USB pour la copie",
     "Fichier effacé, corbeille vidée, carte mémoire formatée par erreur.",
     "1. Arrêter d'écrire sur le disque concerné immédiatement.\n2. Vérifier corbeille, versions précédentes, corbeille cloud.\n3. Utiliser un outil de récupération reconnu, enregistrer les fichiers retrouvés sur un AUTRE support.\n4. Pour une carte mémoire : la retirer et la lire depuis un PC.",
     "Chaque écriture sur le disque réduit les chances : ne rien installer dessus."},
    {"Électronique","Connecteur USB/HDMI lâche","Moyen","30 min","Lampe, air comprimé, cure-dent bois",
     "Faux contact, déconnexion au moindre mouvement, image qui saute.",
     "1. Hors tension : inspecter le port à la lampe (broche tordue, poussière).\n2. Souffler à l'air sec, retirer les peluches au cure-dent en bois.\n3. Tester un autre câble, puis un autre appareil sur le même port.\n4. Port qui bouge dans le boîtier : soudures fatiguées, atelier.",
     "Jamais d'objet métallique dans un port sous tension."},
    {"Électronique","Alimentation qui ne donne plus rien","Difficile","45 min","Multimètre (si maîtrisé), autre adaptateur",
     "Appareil muet, adaptateur froid ou brûlant, voyant éteint.",
     "1. Tester la prise avec un autre appareil.\n2. Contrôler câble et connecteur (coupure près des fiches).\n3. Remplacer par un adaptateur de même tension, polarité et intensité supérieure ou égale.\n4. Au multimètre, mesurer la tension à vide seulement si on maîtrise l'outil.",
     "Secteur et condensateurs : danger réel. En cas de doute, professionnel."},
    {"Électronique","Télécommande qui ne répond plus","Facile","10 min","Piles neuves, appareil photo du téléphone",
     "Aucune réaction, certaines touches mortes.",
     "1. Piles neuves, contacts propres et non oxydés.\n2. Viser la LED infrarouge avec l'appareil photo du téléphone : elle doit clignoter à l'appui.\n3. Nettoyer les contacts des touches au coton-tige légèrement alcoolisé, piles retirées.\n4. Réappairer si Bluetooth (procédure du manuel).",
     "Retirer les piles avant tout nettoyage humide, laisser sécher."},
    {"Électronique","Condensateur gonflé (reconnaître)","Difficile","15 min","Lampe",
     "Appareil instable, redémarrages, sifflement, odeur chimique.",
     "1. Hors tension, ouvrir seulement si l'appareil le permet sans danger.\n2. Un condensateur sain a le dessus plat ; gonflé, bombé ou qui fuit = en fin de vie.\n3. Photographier références (µF, V, polarité) avant tout remplacement.\n4. Remplacement par un modèle identique en capacité, tension égale ou supérieure, par personne équipée en soudure.",
     "Décharge possible : ne pas toucher les cartes d'alimentation sans formation."},
    {"Électronique","Fusible grillé : vérifier et remplacer","Moyen","20 min","Multimètre continuité, fusible identique",
     "Appareil totalement éteint après un claquement ou une surtension.",
     "1. Débrancher. Localiser le porte-fusible (souvent près de l'entrée secteur).\n2. Tester la continuité au multimètre : pas de continuité = grillé.\n3. Remplacer par EXACTEMENT même calibre et type (rapide/temporisé).\n4. S'il grille à nouveau immédiatement : court-circuit interne, ne pas insister.",
     "Ne jamais mettre un fusible plus fort ni un fil à la place : risque d'incendie."},
    {"Électronique","Câble coupé ou dénudé","Moyen","30 min","Gaine thermorétractable ou câble neuf",
     "Cuivre visible, faux contact selon la position, étincelles.",
     "1. Débrancher immédiatement si secteur.\n2. Basse tension (USB, audio) : réparation possible par soudure + gaine thermorétractable.\n3. Secteur : remplacer le câble entier, pas de rafistolage au ruban adhésif.\n4. Vérifier l'absence de court-circuit avant remise sous tension.",
     "Un câble secteur abîmé se remplace, il ne se scotche pas."},
    {"Automobile","Batterie à plat : démarrer aux câbles","Moyen","20 min","Câbles de démarrage, autre véhicule",
     "Démarreur lent ou clics, voyants faibles, phares jaunes.",
     "1. Véhicules éteints, contact coupé.\n2. Câble rouge : + batterie déchargée puis + batterie donneuse.\n3. Câble noir : − donneuse puis masse métallique du moteur en panne (pas la borne −).\n4. Démarrer le donneur, attendre 2 min, démarrer le véhicule en panne.\n5. Retirer dans l'ordre inverse, rouler 20 min, faire tester la batterie.",
     "Ne jamais inverser les polarités. Batterie gonflée/qui fuit : ne pas brancher."},
    {"Automobile","Voyant moteur allumé","Moyen","20 min","Lecteur OBD-II si disponible",
     "Voyant orange fixe ou clignotant, perte de puissance éventuelle.",
     "1. Clignotant + ratés : réduire l'allure, éviter de forcer, garage rapidement.\n2. Fixe sans symptôme : relever le code OBD-II exact avant tout effacement.\n3. Vérifier bouchon de carburant bien fermé (cause fréquente EVAP).\n4. Noter conditions d'apparition (froid, autoroute, pluie).\n5. Utiliser le décodeur LeafRepair puis confirmer par les tests du constructeur.",
     "Voyant rouge huile/température : arrêter le moteur dès que possible en sécurité."},
    {"Automobile","Pneu qui se dégonfle lentement","Facile","20 min","Manomètre, eau savonneuse",
     "Pression à refaire chaque semaine, voyant TPMS récurrent.",
     "1. Contrôler la pression à froid des 4 pneus + secours.\n2. Eau savonneuse sur valve, flancs et bande de roulement : bulles = fuite.\n3. Chercher clou/vis dans la bande de roulement.\n4. Réparation par l'intérieur chez un professionnel ; flanc touché = pneu à remplacer.",
     "Ne pas rouler sous-gonflé : échauffement et risque d'éclatement."},
    {"Automobile","Essuie-glaces qui laissent des traces","Facile","15 min","Chiffon, vinaigre blanc, balais neufs",
     "Traces, broutage, zones non essuyées.",
     "1. Nettoyer le pare-brise (film gras) et les lames au chiffon imbibé.\n2. Vérifier l'appui des bras et l'état du caoutchouc (craquelé = à changer).\n3. Remplacer les balais par la bonne longueur, tester au lave-glace.",
     "Ne pas faire fonctionner à sec sur pare-brise poussiéreux : rayures."},
    {"Automobile","Phare ou feu qui ne s'allume plus","Facile","20 min","Ampoule identique, gants",
     "Un côté éteint, voyant ampoule au tableau de bord.",
     "1. Identifier le type exact d'ampoule (manuel ou ancienne ampoule).\n2. Contact coupé, accéder par le compartiment moteur ou la trappe.\n3. Ne pas toucher le verre d'une ampoule halogène à mains nues.\n4. Si l'ampoule neuve ne s'allume pas : fusible puis connecteur oxydé.",
     "Xénon/LED scellés : souvent ensemble complet, professionnel conseillé."},
    {"Automobile","Niveaux à contrôler soi-même","Facile","15 min","Chiffon, lampe",
     "Entretien courant, avant long trajet.",
     "1. Huile moteur à froid, sol plat : entre min et max de la jauge.\n2. Liquide de refroidissement : niveau dans le vase, moteur froid uniquement.\n3. Lave-glace, liquide de frein (baisse = plaquettes usées ou fuite : garage).\n4. Pression des pneus à froid selon l'étiquette portière.",
     "Ne jamais ouvrir le vase d'expansion moteur chaud : brûlure grave."},
    {"Électroménager","Lave-linge qui ne vidange pas","Moyen","40 min","Bassine, serviettes, lampe",
     "Eau stagnante, code erreur vidange, bruit de pompe ou silence.",
     "1. Débrancher. Ouvrir la trappe du filtre en bas, vidanger lentement dans une bassine.\n2. Nettoyer le filtre (pièces, boutons, peluches).\n3. Vérifier que l'hélice de pompe tourne librement au doigt.\n4. Contrôler le tuyau de vidange : plié, bouché, trop enfoncé dans l'évacuation ?\n5. Relancer un cycle court à vide pour tester.",
     "Débrancher avant d'ouvrir. Eau + électricité : prudence absolue."},
    {"Électroménager","Réfrigérateur pas assez froid","Moyen","30 min","Thermomètre, aspirateur",
     "Aliments qui tiédissent, moteur qui tourne en permanence ou jamais.",
     "1. Mesurer : 4 °C dans le frigo, −18 °C au congélateur.\n2. Joints de porte : une feuille de papier doit résister quand on tire.\n3. Dépoussiérer la grille arrière et laisser respirer (5 cm du mur).\n4. Ne pas surcharger, laisser l'air circuler.\n5. Givre épais : dégivrer complètement puis retester.",
     "Ne pas percer les parois : circuit frigorifique sous pression."},
    {"Électroménager","Four qui ne chauffe plus","Difficile","30 min","Lampe",
     "Voyant allumé mais froid, ou chauffe partielle, disjonction.",
     "1. Vérifier horloge/programmation : un four en mode différé ne démarre pas.\n2. Tester chaque mode (sole, voûte, chaleur tournante) séparément.\n3. Une seule résistance morte = mode correspondant froid.\n4. Remplacement de résistance : débranché au disjoncteur, modèle exact.",
     "Couper au disjoncteur, pas seulement éteindre. Doute = professionnel."},
    {"Électroménager","Aspirateur qui aspire mal","Facile","20 min","Ciseaux, brosse",
     "Aspiration faible, bruit aigu, surchauffe.",
     "1. Sac/réservoir plein ? Le vider ou changer.\n2. Filtres encrassés : laver si lavables, sécher complètement.\n3. Tube et flexible : chercher un bouchon (faire passer une pièce de monnaie, elle doit traverser).\n4. Brosse : cheveux enroulés à retirer aux ciseaux.",
     "Filtre humide remonté = moisissures et moteur qui force."},
    {"Électroménager","Cafetière / bouilloire entartrée","Facile","30 min","Vinaigre blanc ou acide citrique",
     "Débit lent, bruit fort, dépôts blancs, goût altéré.",
     "1. Solution moitié eau moitié vinaigre blanc dans le réservoir.\n2. Lancer un cycle complet, laisser agir 15 min à mi-parcours.\n3. Rincer par 2 cycles à l'eau claire.\n4. Répéter selon la dureté de l'eau locale, tous les 1 à 3 mois.",
     "Ne pas utiliser de vinaigre sur certains revêtements : suivre le manuel."},
    {"Électroménager","Micro-ondes qui ne chauffe plus","Difficile","15 min","Verre d'eau",
     "Plateau tourne, lumière allumée, mais aliments froids.",
     "1. Tester avec un verre d'eau 1 min à pleine puissance.\n2. Vérifier réglage de puissance non mis au minimum.\n3. Porte qui ferme mal ou crochets abîmés : ne pas utiliser.\n4. Magnétron/condensateur haute tension : réparation professionnelle uniquement.",
     "Ne jamais ouvrir un micro-ondes : haute tension mortelle même débranché."},
    {"Maison","Robinet qui goutte","Moyen","45 min","Clé à molette, joints, chiffon",
     "Goutte-à-goutte, sifflement, poignée dure.",
     "1. Couper l'arrivée d'eau du robinet (ou générale).\n2. Ouvrir le robinet pour vidanger.\n3. Démonter la tête (mélangeur) ou la cartouche (mitigeur), photographier l'ordre des pièces.\n4. Remplacer joints/cartouche par modèle identique.\n5. Rouvrir doucement, vérifier l'étanchéité.",
     "Savoir où est la vanne générale avant de commencer."},
    {"Maison","Évier ou douche bouché","Facile","30 min","Ventouse, gants, seau",
     "Eau qui stagne, glouglous, mauvaises odeurs.",
     "1. Ventouse en bouchant le trop-plein avec un chiffon mouillé.\n2. Démonter le siphon au-dessus d'un seau, le nettoyer.\n3. Furet manuel dans la canalisation si besoin.\n4. Éviter les déboucheurs chimiques agressifs répétés : ils abîment les joints.",
     "Gants obligatoires, ne jamais mélanger produits chimiques."},
    {"Maison","Disjoncteur qui saute","Moyen","30 min","Lampe de poche",
     "Coupure d'une pièce ou de tout le logement, répétée.",
     "1. Débrancher les appareils du circuit concerné.\n2. Réarmer le disjoncteur : s'il tient, rebrancher un par un pour trouver le fautif.\n3. S'il saute à vide : défaut d'installation, électricien.\n4. Différentiel qui saute : fuite de courant, appareil humide suspect (lave-linge, chauffe-eau).",
     "Ne jamais bloquer un disjoncteur ni augmenter son calibre."},
    {"Maison","Porte qui frotte ou grince","Facile","30 min","Crayon, papier de verre, lubrifiant sec",
     "Porte qui accroche au sol ou au cadre, grincement.",
     "1. Repérer au crayon les zones de frottement (traces brillantes).\n2. Vérifier les paumelles : vis resserrées, porte affaissée ?\n3. Poncer légèrement la zone, pas plus.\n4. Grincement : lubrifiant sec ou graphite sur l'axe des paumelles.",
     "Poncer peu à peu : on ne peut pas rajouter de bois."},
    {"Maison","Chasse d'eau qui fuit","Moyen","40 min","Éponge, joint de clapet",
     "Eau qui coule en continu dans la cuvette, remplissage permanent.",
     "1. Fermer le robinet d'arrêt des WC.\n2. Ouvrir le réservoir : flotteur bloqué ? niveau trop haut (trop-plein) ?\n3. Joint du clapet entartré ou déformé : le nettoyer ou le remplacer.\n4. Régler le niveau 2 cm sous le trop-plein, rouvrir, tester.",
     "Couper l'eau avant démontage, prévoir une serpillière."},
    {"Maison","Radiateur froid en haut","Facile","20 min","Clé de purge, récipient, chiffon",
     "Haut froid, bas chaud, bruits d'eau dans le circuit.",
     "1. Chauffage en marche, ouvrir doucement la purge en haut du radiateur.\n2. Laisser sortir l'air jusqu'à l'eau claire, refermer sans forcer.\n3. Vérifier la pression de la chaudière (1 à 1,5 bar à froid) et la rétablir si besoin selon le manuel.\n4. Purger du radiateur le plus proche au plus éloigné.",
     "Eau chaude : ouvrir lentement, chiffon sur la purge."},
    {"Audio & vidéo","Casque : un côté muet","Facile","15 min","Autre source audio",
     "Son d'un seul côté, craquements selon la position du câble.",
     "1. Tester sur un autre appareil : casque ou source ?\n2. Bouger doucement le câble près des fiches : faux contact localisé.\n3. Bluetooth : oublier l'appareil et réappairer, vérifier balance audio des réglages.\n4. Nettoyer la grille de l'écouteur (cérumen, poussière).",
     "Ne pas pousser d'objet dans la grille de l'écouteur."},
    {"Audio & vidéo","TV : image sans son ou l'inverse","Facile","20 min","Autre câble HDMI",
     "Image OK son absent, ou son OK écran noir, sur une source.",
     "1. Tester une autre source (autre HDMI, TNT, appli interne).\n2. Changer de câble HDMI et de port.\n3. Réglages audio : sortie TV vs barre de son, format PCM.\n4. Débrancher TV et box 1 minute, rebrancher.",
     "Brancher/débrancher HDMI appareils éteints de préférence."},
    {"Audio & vidéo","Enceinte Bluetooth qui ne s'appaire plus","Facile","15 min","Aucun",
     "Invisible dans la liste, connexion qui échoue, coupures.",
     "1. Charger l'enceinte : batterie faible = appairage refusé.\n2. Mode appairage explicite (bouton dédié, LED clignotante).\n3. Oublier l'enceinte dans le téléphone, réappairer.\n4. Éloigner des sources d'interférence, tester à 1 m.",
     "Réinitialisation usine : elle efface les appairages, c'est voulu."},
    {"Audio & vidéo","Gésillement / buzz dans les enceintes","Moyen","30 min","Autre câble, autre prise",
     "Bourdonnement 50 Hz, sifflement qui suit le volume.",
     "1. Tester une autre source et un autre câble.\n2. Brancher tout l'audio sur la même multiprise (boucle de masse).\n3. Éloigner câbles audio des câbles secteur.\n4. Buzz seulement sur une entrée : connecteur ou masse de cette entrée.",
     "Ne jamais supprimer la terre d'une prise pour « enlever le buzz »."},
    {"Audio & vidéo","Télécommande TV : touches usées","Facile","20 min","Coton-tige, alcool isopropylique",
     "Touches qui répondent une fois sur deux.",
     "1. Piles neuves d'abord.\n2. Ouvrir le boîtier (clips), nettoyer contacts carte et membrane au coton-tige alcoolisé.\n3. Sécher complètement, refermer, tester.\n4. Alternative : application télécommande du fabricant sur le même Wi-Fi.",
     "Piles retirées pendant le nettoyage."},
    {"Audio & vidéo","Platine / lecteur : son déformé","Moyen","30 min","Brosse douce, chiffon microfibre",
     "Son voilé, distorsion, sauts de lecture.",
     "1. Nettoyer disque/vinyle et cellule/lentille avec les produits adaptés.\n2. Vérifier câbles RCA et masse de la platine (fil de terre branché).\n3. Réglages : niveau d'entrée phono vs ligne sur l'ampli.\n4. Tester avec un disque connu en bon état.",
     "Ne jamais toucher la lentille laser ni la pointe de lecture avec les doigts."},
    {"Outillage","Perceuse : mandrin bloqué","Facile","15 min","Gants, dégrippant",
     "Mandrin impossible à ouvrir/fermer, foret qui glisse.",
     "1. Batterie retirée ou débranchée.\n2. Dégrippant léger sur le mandrin, attendre 10 min.\n3. Gants pour la prise, tourner dans le bon sens (souvent inverse pour desserrer).\n4. Nettoyer la poussière de perçage, lubrifier très légèrement.",
     "Toujours retirer la batterie avant de manipuler le mandrin."},
    {"Outillage","Outils qui rouillent : prévenir et traiter","Facile","30 min","Brosse métallique, huile fine, chiffon",
     "Points de rouille, lames piquées, articulations dures.",
     "1. Brosser la rouille superficielle, essuyer.\n2. Voile d'huile fine sur les parties métalliques, essuyer l'excès.\n3. Stocker au sec, sachets de silice dans la caisse.\n4. Lames : sécher après usage, surtout après bois humide.",
     "Huile sur les manches = glissade : essuyer soigneusement."},
    {"Outillage","Niveau à bulle : vérifier sa justesse","Facile","10 min","Crayon",
     "Doute sur l'horizontalité, étagère de travers malgré le niveau.",
     "1. Poser le niveau, tracer un trait le long de la semelle.\n2. Retourner le niveau bout pour bout au même endroit.\n3. La bulle doit indiquer la même chose ; sinon le niveau est faussé.\n4. Remplacer ou marquer l'écart connu.",
     "Un niveau tombé peut se fausser sans trace visible."},
    {"Outillage","Mètre ruban qui ne se rétracte plus","Facile","15 min","Chiffon, air sec",
     "Ruban mou, retour lent ou bloqué, pli marqué.",
     "1. Sortir le ruban entièrement, le nettoyer au chiffon sec.\n2. Souffler la poussière du boîtier.\n3. Ruban plié/cassé : le retour restera imparfait, remplacer.\n4. Ne jamais laisser le ruban claquer en rentrant : tenir jusqu'au bout.",
     "Le ruban métallique peut couper : gants si bord abîmé."},
    {"Outillage","Multimètre : mesures de base en sécurité","Moyen","20 min","Pile 9 V pour s'entraîner",
     "Besoin de vérifier une pile, une continuité, une tension basse.",
     "1. Toujours choisir le calibre supérieur à la mesure attendue.\n2. Continuité : circuit hors tension uniquement, bip = passage.\n3. Tension continue : fils rouge/noir, lire le signe.\n4. Ne jamais mesurer une résistance sur un circuit sous tension.",
     "Secteur 230 V : seulement si formé, pointes isolées, une main à la fois."},
    {"Outillage","Affûter un outil tranchant (principes)","Moyen","30 min","Pierre à aiguiser, huile/eau",
     "Ciseau, couteau ou lame qui écrase au lieu de couper.",
     "1. Respecter l'angle d'origine du biseau, gestes réguliers.\n2. Pierre lubrifiée, pression légère, alterner les faces selon l'outil.\n3. Tester sur papier ou bois tendre, pas sur le doigt.\n4. Protéger le fil après affûtage (gaine, rangement).",
     "Gants anti-coupure pour les lames longues, geste loin du corps."},
    {"Téléphone","Micro ou haut-parleur étouffé","Facile","15 min","Lampe, brosse souple sèche, autre casque",
     "On vous entend mal, voix lointaine, haut-parleur faible ou grésillant.",
     "1. Retirer coque et film qui peuvent boucher les grilles.\n2. Brosser doucement les grilles à sec, jamais d'aiguille dans les trous.\n3. Tester un enregistrement vocal, puis un appel avec et sans casque : localiser micro ou haut-parleur.\n4. Vérifier le volume d'appel et désactiver le mode Ne pas déranger.\n5. Redémarrer, puis tester après séchage si le téléphone a pris l'humidité.",
     "Aucun liquide ni objet pointu dans les grilles : membrane fragile."},
    {"Téléphone","Boutons Power / Volume défaillants","Moyen","15 min","Chiffon sec, air sec",
     "Bouton dur, qui ne clique plus, volume qui change tout seul.",
     "1. Retirer la coque : elle appuie souvent sur un bouton.\n2. Nettoyer le pourtour à sec, souffler la poussière.\n3. Tester chaque bouton dans les réglages et dans l'appareil photo.\n4. Activer les gestes/assistant tactile d'accessibilité en attendant.\n5. Bouton enfoncé ou absent : atelier, ne pas forcer avec un outil métallique.",
     "Ne pas démonter un téléphone scellé sans équipement : batterie collée."},
    {"Informatique","Clavier ou souris sans fil capricieux","Facile","15 min","Piles neuves, autre port USB",
     "Lettres manquantes, curseur saccadé, déconnexions.",
     "1. Piles neuves ou recharge complète.\n2. Rapprocher le récepteur USB (rallonge si la tour est sous le bureau).\n3. Changer de port USB, éviter les ports USB 3 collés au récepteur.\n4. Tester sur un autre ordinateur : périphérique ou PC ?\n5. Réappairer Bluetooth en oubliant l'ancien appairage.",
     "Retirer les piles qui ont coulé avec des gants, nettoyer les contacts à sec."},
    {"Informatique","Disque externe ou clé USB non reconnu","Moyen","25 min","Autre câble, autre port, autre PC si possible",
     "Aucune lettre de lecteur, bruit de cliquetis, demande de formatage.",
     "1. Ne pas accepter le formatage proposé.\n2. Autre câble court, autre port, sans hub.\n3. Gestion des disques : le support apparaît-il, avec quelle capacité ?\n4. Tester sur un autre ordinateur.\n5. Cliquetis répétés ou disque invisible partout : récupération professionnelle si données vitales, sinon sauvegarde à reconstruire.",
     "Chaque tentative d'écriture peut aggraver un disque mourant : copier d'abord, réparer ensuite."},
    {"Électronique","Éclairage LED qui clignote","Moyen","20 min","Ampoule LED compatible, variateur compatible",
     "Scintillement, clignotement à l'arrêt, bourdonnement.",
     "1. Tester l'ampoule sur une autre douille sans variateur.\n2. Variateur ancien + LED : incompatibilité fréquente, remplacer par un modèle LED prévu.\n3. Vérifier serrage de l'ampoule, hors tension.\n4. Clignotement faible éteint : voyant du interrupteur ou câblage, électricien si doute.",
     "Couper le disjoncteur avant tout travail sur douille ou interrupteur."},
    {"Électronique","Piles qui ont coulé : nettoyer les contacts","Facile","20 min","Gants, coton-tige, vinaigre blanc, chiffon",
     "Poudre blanche/verte, appareil muet malgré des piles neuves.",
     "1. Gants, retirer les piles coulées, les porter en collecte.\n2. Coton-tige à peine imbibé de vinaigre blanc sur les contacts uniquement.\n3. Sécher complètement, gratter très doucement l'oxydation restante.\n4. Piles neuves de même type, tester.\n5. À l'avenir retirer les piles des appareils rangés longtemps.",
     "Ne pas mélanger anciennes et nouvelles piles, ni types différents."},
    {"Automobile","Climatisation qui refroidit mal","Moyen","20 min","Thermomètre",
     "Air tiède, froid seulement en roulant, mauvaises odeurs.",
     "1. Tester à fond, recyclage activé, moteur chaud, quelques minutes.\n2. Filtre habitacle encrassé : le contrôler, il étouffe le débit.\n3. Écouter le compresseur s'enclencher (clic + léger changement de régime).\n4. Odeurs : traitement antibactérien du circuit selon produit adapté.\n5. Recharge de gaz = professionnel équipé, fuite à chercher avant recharge.",
     "Le gaz de climatisation ne se manipule pas sans habilitation ni récupération."},
    {"Automobile","Bruit ou vibration au freinage","Difficile","15 min","Lampe (inspection visuelle seulement)",
     "Grincement, crissement métallique, pédale qui vibre, voiture qui tire.",
     "1. Crissement métallique = témoin d'usure possible : contrôler sans tarder.\n2. Regarder l'épaisseur des plaquettes à travers la jante si visible.\n3. Vibration dans la pédale/volant : disques voilés ou dépôts, contrôle atelier.\n4. Pédale molle ou niveau de liquide bas : ne pas rouler, garage/dépannage.\n5. Après changement de plaquettes, rodage doux selon préconisation.",
     "Freinage = sécurité : au moindre doute, professionnel avant de rouler."},
    {"Électroménager","Lave-vaisselle : vaisselle sale ou voilée","Facile","30 min","Sel régénérant, liquide de rinçage, vinaigre",
     "Dépôts, grains de sable, verres voilés, eau stagnante.",
     "1. Bras de lavage : trous bouchés ? Les déclipser et rincer.\n2. Filtre du fond nettoyé, niveau de sel et de rinçage vérifiés.\n3. Ne pas pré-rincer à l'excès : le détergent a besoin de salissures.\n4. Cycle chaud à vide avec produit d'entretien ou vinaigre dans un bol.\n5. Vaisselle voilée durable : dureté d'eau et réglage adoucisseur.",
     "Ne jamais mettre de liquide vaisselle main : mousse et débordement."},
    {"Électroménager","Sèche-linge qui ne sèche plus","Moyen","30 min","Brosse, aspirateur",
     "Linge humide après cycle long, chaleur faible, arrêts.",
     "1. Filtre à peluches nettoyé à chaque cycle, conduit d'évacuation libre.\n2. Condenseur (modèle condensation) rincé selon manuel.\n3. Ne pas surcharger, essorage du lave-linge suffisant.\n4. Capteur d'humidité dans le tambour : l'essuyer (résidus d'adoucissant).\n5. Aucune chaleur du tout : résistance/thermostat, professionnel.",
     "Peluches accumulées = risque d'incendie : nettoyage régulier obligatoire."},
    {"Maison","Refaire un joint silicone (salle de bain)","Moyen","1 h + séchage","Cutter, pistolet, silicone sanitaire, ruban de masquage",
     "Joint noirci, moisi, décollé, infiltrations au bord de la baignoire/douche.",
     "1. Retirer l'ancien joint au cutter, sans rayer l'émail.\n2. Nettoyer, dégraisser, sécher complètement.\n3. Ruban de masquage des deux côtés, cordon régulier sans s'arrêter.\n4. Lisser au doigt mouillé à l'eau savonneuse ou à la spatule, retirer le ruban aussitôt.\n5. Laisser polymériser le temps indiqué avant de mouiller.",
     "Ventiler pendant l'application ; silicone sanitaire uniquement en pièce humide."},
    {"Maison","Condensation et courants d'air aux fenêtres","Facile","30 min","Joint mousse, chiffon, hygromètre si possible",
     "Buée le matin, moisissures aux angles, air froid près des ouvrants.",
     "1. Aérer 5-10 min matin et soir, fenêtres grandes ouvertes.\n2. Vérifier que les entrées d'air des fenêtres ne sont pas bouchées.\n3. Remplacer les joints d'ouvrant écrasés, régler les gonds si jeu.\n4. Humidité idéale 40-60 % ; séchage du linge et douches = pics à évacuer.\n5. Moisissure étendue : traiter la cause, pas seulement peindre.",
     "Ne jamais boucher les ventilations d'une pièce avec appareil à gaz."},
    {"Audio & vidéo","HDMI : pas de signal","Facile","15 min","Autre câble HDMI court",
     "Écran noir, « aucun signal », image qui décroche.",
     "1. Bonne entrée HDMI sélectionnée sur la TV.\n2. Câble court de qualité, bien enfoncé des deux côtés.\n3. Tester un autre port HDMI, puis une autre source.\n4. Éteindre TV et source, débrancher 1 min, rallumer la TV d'abord.\n5. 4K/HDR : câble certifié et port compatible requis, sinon baisser la résolution de la source.",
     "Brancher/débrancher appareils éteints quand c'est possible."},
    {"Audio & vidéo","Micro qui grésille en enregistrement","Facile","20 min","Autre câble, casque de contrôle",
     "Craquements, souffle fort, niveau qui sature.",
     "1. Baisser le gain : la saturation ressemble à un grésillement.\n2. Bouger le câble doucement : craquement = câble/connecteur.\n3. Éloigner micro des alimentations et écrans (parasites).\n4. Tester sur une autre entrée/appareil.\n5. Bonnette anti-vent dehors, distance régulière à la bouche.",
     "Alimentation fantôme 48 V uniquement pour les micros qui la demandent."},
    {"Outillage","Choisir le bon foret selon le matériau","Facile","10 min","Forets bois/métal/béton identifiés",
     "Foret qui patine, chauffe, casse, trou éclaté.",
     "1. Bois : foret hélicoïdal bois, vitesse élevée, sans percussion.\n2. Métal : foret HSS, vitesse modérée, lubrification légère, pointeau avant.\n3. Béton/brique : foret carbure + percussion ; carrelage : foret spécial, sans percussion au départ.\n4. Diamètre de cheville = diamètre de foret indiqué sur la cheville.\n5. Foret émoussé : il chauffe et dévie, le remplacer ou l'affûter.",
     "Lunettes de protection, pièce serrée, jamais tenue à la main pour le métal."},
    {"Outillage","Batteries d'outils : stockage et durée de vie","Facile","10 min","Chargeur d'origine",
     "Autonomie en baisse, batterie qui se décharge rangée, gonflement.",
     "1. Stocker à température ambiante, ni gel ni plein soleil.\n2. Rangement long : charge partielle (environ moitié), recharge tous les quelques mois.\n3. Ne pas laisser sur le chargeur des semaines sauf chargeur prévu pour.\n4. Contacts propres et secs.\n5. Gonflement, chaleur ou odeur : isoler, filière de collecte, ne plus charger.",
     "Jamais de batterie lithium endommagée dans les ordures ménagères."},
    };

    public static List<String[]> searchGuides(String query, String area) {
        List<String[]> out = new ArrayList<>();
        for (String[] g : GUIDES) {
            if (area != null && !area.equals("Toutes") && !g[0].equals(area)) continue;
            if (matches(g[0] + " " + g[1] + " " + g[5] + " " + g[6], query)) out.add(g);
        }
        return out;
    }

    private static final Map<String, String> OBD = new LinkedHashMap<>();
    static {
        OBD.put("P0100","Débitmètre d'air (MAF), anomalie de circuit. Vérifier connecteur, faisceau, alimentation avant remplacement.");
        OBD.put("P0101","MAF hors plage. Chercher prise d'air après le débitmètre, filtre encrassé, puis mesurer le signal.");
        OBD.put("P0113","Température d'air admis trop haute (circuit). Capteur, connectique ou court-circuit.");
        OBD.put("P0115","Température liquide de refroidissement : connectique, câblage, cohérence à froid.");
        OBD.put("P0128","Température moteur trop basse trop longtemps : thermostat bloqué ouvert probable.");
        OBD.put("P0130","Sonde lambda amont banc 1 : signal, chauffage de sonde, fuites d'échappement.");
        OBD.put("P0171","Mélange trop pauvre banc 1 : prise d'air, pression carburant, mesure MAF.");
        OBD.put("P0172","Mélange trop riche banc 1 : MAF, pression carburant, injecteurs, sonde lambda.");
        OBD.put("P0201","Injecteur cylindre 1, circuit : connecteur, faisceau, résistance de l'injecteur.");
        OBD.put("P0300","Ratés d'allumage aléatoires/multiples : allumage, carburant, compression.");
        OBD.put("P0301","Raté d'allumage cylindre 1 : bougie, bobine, injecteur, compression.");
        OBD.put("P0302","Raté d'allumage cylindre 2 : bougie, bobine, injecteur, compression.");
        OBD.put("P0303","Raté d'allumage cylindre 3 : bougie, bobine, injecteur, compression.");
        OBD.put("P0304","Raté d'allumage cylindre 4 : bougie, bobine, injecteur, compression.");
        OBD.put("P0325","Capteur de cliquetis banc 1 : connectique, fixation au couple, faisceau.");
        OBD.put("P0335","Capteur de vilebrequin : signal absent/erratique, entrefer, connectique.");
        OBD.put("P0340","Capteur d'arbre à cames : signal, calage distribution à vérifier.");
        OBD.put("P0401","Recirculation EGR insuffisante : vanne encrassée, conduits bouchés.");
        OBD.put("P0420","Efficacité catalyseur sous le seuil banc 1 : fuites, ratés, sondes avant conclusion.");
        OBD.put("P0440","Système EVAP : bouchon de carburant, conduites, électrovanne de purge.");
        OBD.put("P0442","Petite fuite EVAP : bouchon, durites, réservoir selon procédure constructeur.");
        OBD.put("P0455","Grosse fuite EVAP : bouchon absent/mal fermé en premier, puis durites.");
        OBD.put("P0500","Signal vitesse véhicule : capteur, connecteur, données ABS/boîte.");
        OBD.put("P0505","Régulation du ralenti : boîtier papillon encrassé, prise d'air.");
        OBD.put("P0562","Tension système basse : batterie, alternateur, masses et cosses.");
        OBD.put("P0563","Tension système haute : régulateur d'alternateur suspect, ne pas insister.");
        OBD.put("P0600","Liaison série calculateur : alimentation, masses, bus de communication.");
        OBD.put("P0700","Défaut signalé par le calculateur de transmission : lire les codes du module boîte.");
        OBD.put("P0715","Capteur de vitesse d'entrée de boîte : signal, connectique, niveau d'huile.");
        OBD.put("P0720","Capteur de vitesse de sortie de boîte : signal et faisceau.");
        OBD.put("P0730","Rapport de boîte incorrect : niveau/état d'huile, patinage, électrovannes.");
        OBD.put("P0741","Convertisseur de couple : verrouillage inefficace, huile et électrovanne.");
        OBD.put("P1000","Moniteurs de diagnostic non terminés (souvent après effacement) : rouler en cycles variés.");
        OBD.put("P1299","Surchauffe détectée (constructeur) : arrêter, niveau et circuit de refroidissement.");
        OBD.put("U0100","Perte de communication avec le calculateur moteur : alimentation, masses, bus CAN.");
        OBD.put("U0121","Perte de communication avec le module ABS : alimentation, connecteur, bus CAN.");
        OBD.put("C0035","Capteur de vitesse roue avant gauche (ABS) : capteur, cible, faisceau.");
        OBD.put("C0040","Capteur de vitesse roue avant droite (ABS) : capteur, cible, faisceau.");
        OBD.put("B0028","Airbag latéral passager, circuit (constructeur) : ne pas intervenir, professionnel.");
        OBD.put("B1000","Défaut interne module (constructeur) : diagnostic atelier nécessaire.");
        OBD.put("P0016","Corrélation vilebrequin/arbre à cames : calage distribution, chaîne détendue, capteurs.");
        OBD.put("P0087","Pression de rampe carburant trop basse : filtre, pompe, régulateur, fuites.");
        OBD.put("P0102","MAF signal trop bas : alimentation, masse, faisceau, débitmètre.");
        OBD.put("P0118","Température liquide signal trop haut : capteur débranché ou circuit ouvert.");
        OBD.put("P0135","Chauffage sonde lambda amont banc 1 : fusible, relais, résistance de la sonde.");
        OBD.put("P0141","Chauffage sonde lambda aval banc 1 : circuit de chauffage à mesurer.");
        OBD.put("P0161","Chauffage sonde lambda aval banc 2 : circuit de chauffage à mesurer.");
        OBD.put("P0200","Circuit d'injection général : alimentation injecteurs, faisceau, calculateur.");
        OBD.put("P0305","Raté d'allumage cylindre 5 : bougie, bobine, injecteur, compression.");
        OBD.put("P0306","Raté d'allumage cylindre 6 : bougie, bobine, injecteur, compression.");
        OBD.put("P0341","Capteur arbre à cames hors plage : cible, entrefer, calage.");
        OBD.put("P0400","Recirculation EGR anormale : vanne, conduits, commande.");
        OBD.put("P0446","Évent EVAP : électrovanne de mise à l'air, conduites bouchées.");
        OBD.put("P0507","Ralenti trop haut : prise d'air, papillon, régulation.");
        OBD.put("P0606","Processeur calculateur : alimentations et masses d'abord, atelier ensuite.");
        OBD.put("P0705","Capteur de position levier de boîte : réglage, connectique.");
        OBD.put("P0740","Embrayage convertisseur : électrovanne, huile, faisceau.");
        OBD.put("P0750","Électrovanne de changement de rapport A : circuit et huile de boîte.");
        OBD.put("U0073","Bus de communication calculateurs coupé : alimentation, masses, court-circuit CAN.");
        OBD.put("C0110","Pompe ABS : alimentation, relais, module (constructeur selon modèle).");
    }
    public static int obdCount() { return OBD.size(); }

    public static String obd(String raw) {
        if (raw == null) return "Saisissez un code, par exemple P0301.";
        String c = raw.trim().toUpperCase(Locale.ROOT).replaceAll("[^A-Z0-9]", "");
        if (c.isEmpty()) return "Saisissez un code, par exemple P0301.";
        if (c.length() < 5) return "Code trop court : format attendu P0301, C0035, B0028, U0100…";
        String known = OBD.get(c);
        StringBuilder sb = new StringBuilder();
        if (known != null) sb.append(known).append("\n\n");
        char fam = c.charAt(0);
        String famTxt;
        switch (fam) {
            case 'P': famTxt = "P = groupe motopropulseur (moteur/boîte)"; break;
            case 'C': famTxt = "C = châssis (ABS, direction, suspension)"; break;
            case 'B': famTxt = "B = carrosserie (airbags, confort, éclairage)"; break;
            case 'U': famTxt = "U = réseau/communication entre calculateurs"; break;
            default: famTxt = "Première lettre inhabituelle (P, C, B ou U attendus)";
        }
        sb.append("Lecture du code : ").append(famTxt).append(".\n");
        if (c.length() >= 2) sb.append(c.charAt(1) == '0'
            ? "Deuxième chiffre 0 : code générique normalisé.\n"
            : "Deuxième chiffre " + c.charAt(1) + " : code spécifique constructeur, définition exacte selon marque/modèle.\n");
        if (known == null) sb.append("Code absent du référentiel intégré (").append(OBD.size())
            .append(" codes) : rechercher le code exact avec marque, modèle, année et motorisation.");
        sb.append("\nRappel : un code désigne un circuit/système à tester, pas automatiquement une pièce à remplacer. Relever tous les codes avant effacement.");
        return sb.toString();
    }

    /** Loi d'Ohm : retourne {U, I, R, P} en complétant la valeur manquante (NaN). */
    public static double[] ohm(double u, double i, double r) {
        if (Double.isNaN(u) && !Double.isNaN(i) && !Double.isNaN(r)) u = i * r;
        if (Double.isNaN(i) && !Double.isNaN(u) && !Double.isNaN(r) && r != 0) i = u / r;
        if (Double.isNaN(r) && !Double.isNaN(u) && !Double.isNaN(i) && i != 0) r = u / i;
        double p = (!Double.isNaN(u) && !Double.isNaN(i)) ? u * i : Double.NaN;
        return new double[]{u, i, r, p};
    }
    /** Consommation L/100 km. */
    public static double fuelPer100(double litres, double km) {
        return km > 0 ? litres * 100.0 / km : Double.NaN;
    }
    /** Couple de serrage approximatif N·m = force(N) × bras(m). */
    public static double torqueNm(double forceN, double armM) { return forceN * armM; }
    /** Diviseur de tension : sortie au milieu de R1 (haut) et R2 (bas). */
    public static double divider(double vin, double r1, double r2) {
        return (r1 + r2) != 0 ? vin * r2 / (r1 + r2) : Double.NaN;
    }
    /** Guide du jour déterministe (même guide toute la journée). */
    public static String[] guideOfDay(long epochDay) {
        int idx = (int) Math.floorMod(epochDay, GUIDES.length);
        return GUIDES[idx];
    }
    /** Mots qui imposent d'arrêter et d'appeler un professionnel. */
    public static boolean danger(String text) {
        String t = norm(text);
        for (String w : new String[]{"gonfle","odeur de gaz","fumee","etincelle","brulure","frein",
                "airbag","haute tension","secteur","chaleur forte","fuite de carburant","direction dure"})
            if (t.contains(w)) return true;
        return false;
    }
    /** Statistiques coûts : {total, nombre, moyenne, max}. */
    public static double[] costStats(String history) {
        double total = 0, max = 0; int n = 0;
        if (history != null) for (String line : history.split("\n")) {
            int i = line.lastIndexOf("Coût :");
            if (i < 0) continue;
            String tail = line.substring(i + 6).replace("€", "").trim().replace(',', '.');
            StringBuilder num = new StringBuilder();
            for (char ch : tail.toCharArray()) {
                if (Character.isDigit(ch) || ch == '.' || ch == '-') num.append(ch);
                else if (num.length() > 0) break;
            }
            try {
                if (num.length() > 0) { double v = Double.parseDouble(num.toString());
                    total += v; n++; if (v > max) max = v; }
            } catch (Exception ignored) {}
        }
        return new double[]{total, n, n > 0 ? total / n : 0, max};
    }

    /** Total des coûts d'interventions au format historique « … | Coût : X € ». */
    public static double totalCosts(String history) {
        double total = 0;
        if (history == null) return 0;
        for (String line : history.split("\n")) {
            int i = line.lastIndexOf("Coût :");
            if (i < 0) continue;
            String tail = line.substring(i + 6).replace("€", "").trim().replace(',', '.');
            StringBuilder num = new StringBuilder();
            for (char ch : tail.toCharArray()) {
                if (Character.isDigit(ch) || ch == '.' || ch == '-') num.append(ch); else if (num.length() > 0) break;
            }
            try { if (num.length() > 0) total += Double.parseDouble(num.toString()); } catch (Exception ignored) {}
        }
        return total;
    }
}
