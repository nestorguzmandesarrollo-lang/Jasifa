package com.example.data

import java.util.concurrent.ConcurrentHashMap

enum class DictionaryCategory(val label: String) {
    CONCEPTOS("Conceptos"),
    PERSONAJES("Personajes"),
    LUGARES("Lugares"),
    COSTUMBRES("Costumbres y objetos")
}

data class BibleDictionaryEntry(
    val id: String,
    val term: String,
    val category: DictionaryCategory,
    val etymology: String,
    val definition: String,
    val bibleRefs: List<String>,
    val strongCode: String? = null,
    val keywords: List<String> = emptyList()
)

object BibleDictionaryCatalog {

    val defaultEntries: List<BibleDictionaryEntry> = listOf(
        // --- CONCEPTOS (16) ---
        BibleDictionaryEntry(
            id = "abba",
            term = "Abba",
            category = DictionaryCategory.CONCEPTOS,
            etymology = "Arameo אַבָּא (ʼabbāʼ): «padre», «papá»; trato íntimo y reverente de confianza filial.",
            definition = "Expresión aramea empleada por Jesús en Getsemaní y por los creyentes adoptados en Cristo mediante el Espíritu Santo, revelando cercanía amorosa con el Padre celestial sin perder reverencia.",
            bibleRefs = listOf("Marcos 14:36", "Romanos 8:15", "Gálatas 4:6"),
            keywords = listOf("padre", "adopcion", "oracion", "arameo", "intimidad")
        ),
        BibleDictionaryEntry(
            id = "alianza_pacto",
            term = "Alianza / Pacto",
            category = DictionaryCategory.CONCEPTOS,
            etymology = "Hebreo בְּרִית (bᵉrîṯ, Strong H1285); griego διαθήκη (diathḗkē): compromiso solemne de relación.",
            definition = "Acuerdo soberano iniciado por Dios mediante el cual establece relación fiel con su pueblo, otorgando promesas redentoras y llamando a obediencia de corazón; culmina en el Nuevo Pacto sellado con la sangre de Cristo.",
            bibleRefs = listOf("Génesis 9:9", "Jeremías 31:31", "Lucas 22:20", "Hebreos 8:6"),
            strongCode = "H1285",
            keywords = listOf("pacto", "alianza", "berit", "testamento", "promesa")
        ),
        BibleDictionaryEntry(
            id = "apostol",
            term = "Apóstol",
            category = DictionaryCategory.CONCEPTOS,
            etymology = "Griego ἀπόστολος (apóstolos): «enviado», «delegado con autoridad».",
            definition = "Mensajero comisionado directamente por Jesucristo resucitado para dar testimonio ocular de su resurrección, predicar el Evangelio y establecer el fundamento doctrinal de la Iglesia.",
            bibleRefs = listOf("Mateo 10:2", "Hechos 1:21", "Efesios 2:20"),
            keywords = listOf("enviado", "doce", "testigo", "mision", "iglesia")
        ),
        BibleDictionaryEntry(
            id = "arrepentimiento",
            term = "Arrepentimiento",
            category = DictionaryCategory.CONCEPTOS,
            etymology = "Griego μετάνοια (metánoia): «cambio de mente y rumbo»; hebreo שׁוּב (šûḇ): «volverse».",
            definition = "Giro genuino del corazón, la mente y la voluntad por el cual el pecador reconoce su ofensa contra Dios, abandona el pecado y se vuelve con fe hacia Cristo para recibir perdón y vida nueva.",
            bibleRefs = listOf("Mateo 3:2", "Hechos 3:19", "2 Corintios 7:10"),
            keywords = listOf("conversion", "metanoia", "cambio", "perdon", "pecado")
        ),
        BibleDictionaryEntry(
            id = "discipulo",
            term = "Discípulo",
            category = DictionaryCategory.CONCEPTOS,
            etymology = "Griego μαθητής (mathētḗs): «aprendiz», «seguidor cercano».",
            definition = "Persona que sigue a Jesús en relación diaria, aprende su enseñanza, imita su carácter y participa en su misión haciendo otros discípulos en todas las naciones.",
            bibleRefs = listOf("Mateo 28:19", "Lucas 9:23", "Juan 8:31"),
            keywords = listOf("seguidor", "aprendiz", "maestro", "obediencia", "gran comision")
        ),
        BibleDictionaryEntry(
            id = "evangelio",
            term = "Evangelio",
            category = DictionaryCategory.CONCEPTOS,
            etymology = "Griego εὐαγγέλιον (euangélion): «buena noticia», «anuncio de victoria».",
            definition = "Las buenas nuevas de salvación: que Dios envió a su Hijo Jesucristo, quien murió por nuestros pecados, resucitó al tercer día y reina como Señor para perdonar y reconciliar a todo el que cree.",
            bibleRefs = listOf("Marcos 1:15", "Romanos 1:16", "1 Corintios 15:1"),
            keywords = listOf("buenas nuevas", "salvacion", "cruz", "resurreccion", "reino")
        ),
        BibleDictionaryEntry(
            id = "expiacion",
            term = "Expiación",
            category = DictionaryCategory.CONCEPTOS,
            etymology = "Hebreo כָּפַר (kāphar): «cubrir», «limpiar culpa»; griego ἱλασμός (hilasmós).",
            definition = "Obra sacrificial mediante la cual la culpa del pecado es cubierta, borrada y pagada por completo; los sacrificios del Antiguo Testamento prefiguraban el sacrificio único y suficiente de Cristo en la cruz.",
            bibleRefs = listOf("Levítico 16:30", "Isaías 53:5", "Hebreos 9:12", "1 Juan 2:2"),
            keywords = listOf("sacrificio", "cruz", "perdon", "sangre", "culpa", "yom kippur")
        ),
        BibleDictionaryEntry(
            id = "fe",
            term = "Fe",
            category = DictionaryCategory.CONCEPTOS,
            etymology = "Griego πίστις (pístis, Strong G4102); hebreo אֱמוּנָה (ʼĕmûnâ, de H539): fidelidad, confianza.",
            definition = "Confianza plena, personal y perseverante en Dios y en las promesas de su Palabra, descansando únicamente en Jesucristo para salvación y viviendo conforme a lo invisible.",
            bibleRefs = listOf("Génesis 15:6", "Romanos 10:17", "Hebreos 11:1"),
            strongCode = "G4102",
            keywords = listOf("confianza", "creer", "fidelidad", "pistis", "certeza")
        ),
        BibleDictionaryEntry(
            id = "gracia",
            term = "Gracia",
            category = DictionaryCategory.CONCEPTOS,
            etymology = "Griego χάρις (cháris, Strong G5485); hebreo חֵן (ḥēn): «favor inmerecido».",
            definition = "Don libre, bondadoso e inmerecido de Dios hacia pecadores que merecían juicio; salva por medio de la fe y fortalece diariamente al creyente para vivir en santidad.",
            bibleRefs = listOf("Juan 1:14", "Efesios 2:8", "Hebreos 4:16", "Tito 2:11"),
            strongCode = "G5485",
            keywords = listOf("favor", "don", "salvacion", "charis", "misericordia")
        ),
        BibleDictionaryEntry(
            id = "justificacion",
            term = "Justificación",
            category = DictionaryCategory.CONCEPTOS,
            etymology = "Griego δικαίωσις (dikaíōsis): «declarar justo en sentido legal».",
            definition = "Acto judicial de la gracia de Dios por el cual perdona los pecados del creyente y lo declara plenamente justo ante su tribunal, imputándole la justicia perfecta de Jesucristo solo por la fe.",
            bibleRefs = listOf("Romanos 3:24", "Romanos 5:1", "Gálatas 2:16"),
            keywords = listOf("justo", "imputacion", "fe", "tribunal", "perdon")
        ),
        BibleDictionaryEntry(
            id = "misericordia",
            term = "Misericordia",
            category = DictionaryCategory.CONCEPTOS,
            etymology = "Hebreo חֶסֶד (ḥeseḏ, Strong H2617, amor leal) y רַחֲמִים (raḥămîm); griego ἔλεος (éleos).",
            definition = "Compasión tierna y fidelidad de pacto con las que Dios no nos trata conforme a nuestras faltas, sino que socorre al necesitado y libra de la aflicción.",
            bibleRefs = listOf("Salmos 103:8", "Lamentaciones 3:22", "Efesios 2:4", "Hebreos 4:16"),
            strongCode = "H2617",
            keywords = listOf("compasion", "jesed", "bondad", "clemencia", "amor leal")
        ),
        BibleDictionaryEntry(
            id = "propiciacion",
            term = "Propiciación",
            category = DictionaryCategory.CONCEPTOS,
            etymology = "Griego ἱλαστήριον (hilastḗrion): «sacrificio que aplaca la ira justa», ligado al propiciatorio.",
            definition = "Satisfacción plena de la justicia santa de Dios por medio de la muerte sustitutiva de Jesucristo, apartando la ira divina y abriendo camino de paz y reconciliación con el Padre.",
            bibleRefs = listOf("Romanos 3:25", "Hebreos 2:17", "1 Juan 4:10"),
            keywords = listOf("ira", "justicia", "propiciatorio", "sustitucion", "expiacion")
        ),
        BibleDictionaryEntry(
            id = "redencion",
            term = "Redención",
            category = DictionaryCategory.CONCEPTOS,
            etymology = "Griego ἀπολύτρωσις (apolýtrōsis); hebreo גָּאַל (gāʼal): «rescatar pagando un precio».",
            definition = "Liberación de la esclavitud del pecado, la condenación y la muerte mediante el pago del rescate precioso: la sangre derramada de Jesucristo.",
            bibleRefs = listOf("Éxodo 6:6", "Efesios 1:7", "Colosenses 1:14", "1 Pedro 1:18"),
            keywords = listOf("rescate", "libertad", "esclavitud", "sangre", "redentor")
        ),
        BibleDictionaryEntry(
            id = "remanente",
            term = "Remanente",
            category = DictionaryCategory.CONCEPTOS,
            etymology = "Hebreo שְׁאָר (šᵉʼār) y פְּלֵיטָה (pᵉlêṭâ): «resto preservado».",
            definition = "Porción fiel del pueblo de Dios preservada por pura gracia en medio del juicio o la apostasía nacional para dar continuidad a las promesas del pacto.",
            bibleRefs = listOf("1 Reyes 19:18", "Isaías 10:20", "Romanos 11:5"),
            keywords = listOf("resto", "fidelidad", "preservacion", "israel", "gracia")
        ),
        BibleDictionaryEntry(
            id = "santificacion",
            term = "Santificación",
            category = DictionaryCategory.CONCEPTOS,
            etymology = "Hebreo קֹדֶשׁ (qōḏeš, Strong H6944); griego ἁγιασμός (hagiasmós): «apartar para Dios».",
            definition = "Consagración posicional en Cristo desde el nuevo nacimiento y proceso continuo por el cual el Espíritu Santo transforma el carácter del creyente hacia la semejanza de Jesús.",
            bibleRefs = listOf("Juan 17:17", "1 Tesalonicenses 4:3", "Hebreos 12:14"),
            strongCode = "H6944",
            keywords = listOf("santidad", "pureza", "consagracion", "espiritu santo", "transformacion")
        ),
        BibleDictionaryEntry(
            id = "shalom",
            term = "Shalom",
            category = DictionaryCategory.CONCEPTOS,
            etymology = "Hebreo שָׁלוֹם (šālôm, Strong H7965): «plenitud», «integridad», «paz completa».",
            definition = "Mucho más que ausencia de guerra: estado integral de bienestar, armonía, justicia y restauración en la relación con Dios, con uno mismo, con el prójimo y con la creación.",
            bibleRefs = listOf("Números 6:26", "Isaías 26:3", "Juan 14:27"),
            strongCode = "H7965",
            keywords = listOf("paz", "plenitud", "bienestar", "armonia", "bendicion")
        ),

        // --- PERSONAJES (13) ---
        BibleDictionaryEntry(
            id = "abraham",
            term = "Abraham",
            category = DictionaryCategory.PERSONAJES,
            etymology = "Hebreo אַבְרָהָם (ʼAḇrāhām): «padre de multitud» (antes Abram: «padre enaltecido»).",
            definition = "Patriarca llamado por Dios desde Ur de los caldeos, modelo bíblico de justificación por la fe y depositario del pacto eterno por el cual serían benditas todas las familias de la tierra en su simiente, Cristo.",
            bibleRefs = listOf("Génesis 12:1", "Génesis 15:6", "Romanos 4:3", "Gálatas 3:8"),
            keywords = listOf("patriarca", "fe", "pacto", "isaac", "sara")
        ),
        BibleDictionaryEntry(
            id = "david",
            term = "David",
            category = DictionaryCategory.PERSONAJES,
            etymology = "Hebreo דָּוִד (Dāwiḏ): «amado».",
            definition = "Pastor de Belén, salmista y segundo rey de Israel, descrito como varón conforme al corazón de Dios; recibió la promesa de un trono eterno cumplida en su descendiente Jesucristo.",
            bibleRefs = listOf("1 Samuel 16:7", "2 Samuel 7:12", "Salmos 23:1", "Hechos 13:22"),
            keywords = listOf("rey", "salmista", "belen", "goliat", "mesias")
        ),
        BibleDictionaryEntry(
            id = "debora",
            term = "Débora",
            category = DictionaryCategory.PERSONAJES,
            etymology = "Hebreo דְּבוֹרָה (Dᵉḇôrâ): «abeja».",
            definition = "Profetisa y jueza en Israel durante el período de los Jueces; convocó y animó a Barac bajo la palabra del Señor para liberar a Israel de la opresión cananea.",
            bibleRefs = listOf("Jueces 4:4", "Jueces 5:1"),
            keywords = listOf("jueza", "profetisa", "barac", "cantico", "liberacion")
        ),
        BibleDictionaryEntry(
            id = "elias",
            term = "Elías",
            category = DictionaryCategory.PERSONAJES,
            etymology = "Hebreo אֵלִיָּהוּ (ʼĒlîyāhû): «mi Dios es YHWH».",
            definition = "Profeta tisbita del reino norte que confrontó la idolatría de Baal en el monte Carmelo, fue arrebatado en un carro de fuego y apareció junto a Moisés en la transfiguración de Jesús.",
            bibleRefs = listOf("1 Reyes 18:21", "2 Reyes 2:11", "Mateo 17:3", "Santiago 5:17"),
            keywords = listOf("profeta", "carmelo", "baal", "fuego", "transfiguracion")
        ),
        BibleDictionaryEntry(
            id = "ester",
            term = "Ester",
            category = DictionaryCategory.PERSONAJES,
            etymology = "Persa/hebreo אֶסְתֵּר (ʼEstēr): «estrella»; nombre hebreo Hadasa («mirto»).",
            definition = "Joven judía exiliada que llegó a ser reina de Persia junto al rey Asuero y arriesgó su vida con valor y oración para interceder por su pueblo, manifestando la providencia silenciosa de Dios.",
            bibleRefs = listOf("Ester 2:7", "Ester 4:14", "Ester 7:3"),
            keywords = listOf("reina", "persia", "mardoqueo", "purim", "providencia")
        ),
        BibleDictionaryEntry(
            id = "isaias",
            term = "Isaías",
            category = DictionaryCategory.PERSONAJES,
            etymology = "Hebreo יְשַׁעְיָהוּ (Yᵉšaʻyāhû): «YHWH es salvación».",
            definition = "Profeta mayor de Judá en el siglo VIII a.C. llamado ante el trono de Dios; anunció tanto el juicio sobre la infidelidad como las más claras profecías mesiánicas del Siervo sufriente.",
            bibleRefs = listOf("Isaías 6:1", "Isaías 9:6", "Isaías 53:5"),
            keywords = listOf("profeta", "siervo sufriente", "emanuel", "santidad", "juda")
        ),
        BibleDictionaryEntry(
            id = "jose",
            term = "José",
            category = DictionaryCategory.PERSONAJES,
            etymology = "Hebreo יוֹסֵף (Yôsēph): «que Él añada».",
            definition = "Hijo de Jacob vendido como esclavo a Egipto que permaneció íntegro ante la prueba; Dios lo exaltó como gobernador para preservar vidas durante la hambruna, convirtiendo el mal humano en bien.",
            bibleRefs = listOf("Génesis 37:3", "Génesis 41:39", "Génesis 50:20"),
            keywords = listOf("egipto", "suenos", "providencia", "perdon", "jacob")
        ),
        BibleDictionaryEntry(
            id = "melquisedec",
            term = "Melquisedec",
            category = DictionaryCategory.PERSONAJES,
            etymology = "Hebreo מַלְכִּי־צֶדֶק (Malkî-ṣeḏeq): «mi rey es justicia».",
            definition = "Rey de Salem y sacerdote del Dios Altísimo que bendijo a Abraham tras su victoria; su figura misteriosa sirve como tipo del sacerdocio eterno y superior de Jesucristo.",
            bibleRefs = listOf("Génesis 14:18", "Salmos 110:4", "Hebreos 7:1"),
            keywords = listOf("salem", "sacerdote", "rey", "justicia", "abraham")
        ),
        BibleDictionaryEntry(
            id = "moises",
            term = "Moisés",
            category = DictionaryCategory.PERSONAJES,
            etymology = "Hebreo מֹשֶׁה (Mōšeh): «sacado de las aguas».",
            definition = "Libertador, profeta y legislador escogido por Dios para sacar a Israel de Egipto, recibir la Torá en el Sinaí y mediar el pacto antiguo, prefigurando al Profeta mayor, Cristo.",
            bibleRefs = listOf("Éxodo 3:10", "Deuteronomio 18:15", "Hebreos 3:5"),
            keywords = listOf("exodo", "sinai", "ley", "tora", "egipto", "pascua")
        ),
        BibleDictionaryEntry(
            id = "pablo",
            term = "Pablo",
            category = DictionaryCategory.PERSONAJES,
            etymology = "Latín Paulus: «pequeño»; antes Saulo (hebreo שָׁאוּל, Šāʼûl: «pedido»).",
            definition = "Fariseo perseguidor transformado por Cristo camino a Damasco en el apóstol a los gentiles; predicó el Evangelio por el Mediterráneo y redactó trece epístolas del Nuevo Testamento.",
            bibleRefs = listOf("Hechos 9:15", "Gálatas 2:20", "2 Timoteo 4:7"),
            keywords = listOf("saulo", "damasco", "apostol", "gentiles", "epistolas")
        ),
        BibleDictionaryEntry(
            id = "pedro",
            term = "Pedro",
            category = DictionaryCategory.PERSONAJES,
            etymology = "Griego Πέτρος (Pétros) / arameo Κηφᾶς (Kēphâs): «piedra», «roca».",
            definition = "Simón, pescador de Galilea llamado por Jesús para ser pescador de hombres; confesó a Jesús como el Cristo, fue restaurado tras negarlo y predicó el sermón fundacional de Pentecostés.",
            bibleRefs = listOf("Mateo 16:16", "Juan 21:15", "Hechos 2:14", "1 Pedro 2:9"),
            keywords = listOf("simon", "cefas", "pescador", "pentecostes", "apostol")
        ),
        BibleDictionaryEntry(
            id = "rut",
            term = "Rut",
            category = DictionaryCategory.PERSONAJES,
            etymology = "Hebreo רוּת (Rûṯ): asociada a «compañera» o «amistad fiel».",
            definition = "Mujer moabita que permaneció leal a su suegra Noemí y al Dios de Israel; redimida por Booz en Belén, fue incluida en la genealogía real de David y de Jesucristo.",
            bibleRefs = listOf("Rut 1:16", "Rut 4:14", "Mateo 1:5"),
            keywords = listOf("moabita", "noemi", "booz", "redentor", "belen")
        ),
        BibleDictionaryEntry(
            id = "samuel",
            term = "Samuel",
            category = DictionaryCategory.PERSONAJES,
            etymology = "Hebreo שְׁמוּאֵל (Šᵉmûʼēl): «oído por Dios» / «su nombre es Dios».",
            definition = "Último juez y primer gran profeta de la época monárquica en Israel; consagrado desde niño en Silo, guió al pueblo al arrepentimiento y ungió por mandato divino a Saúl y a David.",
            bibleRefs = listOf("1 Samuel 3:10", "1 Samuel 7:12", "1 Samuel 16:13"),
            keywords = listOf("juez", "profeta", "ana", "silo", "eben-ezer", "david")
        ),

        // --- LUGARES (10) ---
        BibleDictionaryEntry(
            id = "belen",
            term = "Belén",
            category = DictionaryCategory.LUGARES,
            etymology = "Hebreo בֵּית לֶחֶם (Bêṯ Leḥem): «casa de pan».",
            definition = "Aldea de Judá al sur de Jerusalén, patria del rey David y lugar profetizado por Miqueas donde nació Jesucristo, el Pan de vida.",
            bibleRefs = listOf("Rut 1:19", "Miqueas 5:2", "Lucas 2:4"),
            keywords = listOf("casa de pan", "david", "nacimiento", "juda", "efrata")
        ),
        BibleDictionaryEntry(
            id = "betel",
            term = "Betel",
            category = DictionaryCategory.LUGARES,
            etymology = "Hebreo בֵּית־אֵל (Bêṯ-ʼĒl): «casa de Dios» (antes Luz).",
            definition = "Localidad montañosa al norte de Jerusalén donde Jacob soñó con la escalera celestial que unía el cielo y la tierra y consagró el lugar como puerta del cielo.",
            bibleRefs = listOf("Génesis 28:17", "Génesis 35:6"),
            keywords = listOf("casa de dios", "jacob", "escalera", "altar", "abraham")
        ),
        BibleDictionaryEntry(
            id = "capernaum",
            term = "Capernaúm",
            category = DictionaryCategory.LUGARES,
            etymology = "Hebreo כְּפַר נַחוּם (Kᵉphar Naḥûm): «aldea de Nahúm / consolación».",
            definition = "Ciudad pesquera y aduanera en la ribera norte del mar de Galilea que sirvió como base principal del ministerio público de Jesús en Galilea.",
            bibleRefs = listOf("Mateo 4:13", "Marcos 2:1", "Juan 6:59"),
            keywords = listOf("galilea", "pesca", "sinagoga", "pedro", "ministerio")
        ),
        BibleDictionaryEntry(
            id = "galacia",
            term = "Galacia",
            category = DictionaryCategory.LUGARES,
            etymology = "Griego Γαλατία (Galatía): región del centro de Asia Menor (hoy Turquía).",
            definition = "Territorio y provincia romana evangelizada por el apóstol Pablo donde surgieron iglesias a las cuales escribió la carta a los Gálatas defendiendo la justificación gratuita por la fe.",
            bibleRefs = listOf("Hechos 16:6", "Gálatas 1:2", "Gálatas 3:1"),
            keywords = listOf("asia menor", "pablo", "iglesias", "galatas", "justificacion")
        ),
        BibleDictionaryEntry(
            id = "galilea",
            term = "Galilea",
            category = DictionaryCategory.LUGARES,
            etymology = "Hebreo גָּלִיל (Gālîl): «círculo» o «distrito».",
            definition = "Región fértil al norte de Israel donde creció Jesús y transcurrió la mayor parte de sus enseñanzas, parábolas y milagros junto al lago de Genesaret.",
            bibleRefs = listOf("Isaías 9:1", "Mateo 4:23", "Mateo 28:16"),
            keywords = listOf("norte", "lago", "nazaret", "capernaum", "discipulos")
        ),
        BibleDictionaryEntry(
            id = "getsemani",
            term = "Getsemaní",
            category = DictionaryCategory.LUGARES,
            etymology = "Arameo גַּת שְׁמָנֵי (Gaṯ Šᵉmānê): «prensa de aceite».",
            definition = "Huerto de olivos al pie del monte de los Olivos, cruzando el torrente Cedrón frente a Jerusalén, donde Jesús oró en agonía entregándose a la voluntad del Padre antes de ser arrestado.",
            bibleRefs = listOf("Mateo 26:36", "Marcos 14:32", "Lucas 22:44"),
            keywords = listOf("olivos", "prensa de aceite", "oracion", "pasion", "abba")
        ),
        BibleDictionaryEntry(
            id = "jerusalen",
            term = "Jerusalén",
            category = DictionaryCategory.LUGARES,
            etymology = "Hebreo יְרוּשָׁלַיִם (Yᵉrûšālayim): tradicionalmente «ciudad / fundamento de paz».",
            definition = "Ciudad santa y capital del reino de David, sede del templo donde se ofrecían los sacrificios y escenario de la crucifixión, resurrección de Jesús y descenso del Espíritu en Pentecostés.",
            bibleRefs = listOf("2 Samuel 5:7", "Salmos 122:6", "Lucas 24:47", "Apocalipsis 21:2"),
            keywords = listOf("ciudad santa", "templo", "sion", "david", "pentecostes")
        ),
        BibleDictionaryEntry(
            id = "nazaret",
            term = "Nazaret",
            category = DictionaryCategory.LUGARES,
            etymology = "Griego Ναζαρέτ (Nazarét); ligada al hebreo נֵצֶר (nēṣer, «retoño»).",
            definition = "Pequeña población de baja Galilea donde José y María criaron a Jesús, por lo que fue conocido como «Jesús de Nazaret» o «el Nazareno».",
            bibleRefs = listOf("Mateo 2:23", "Lucas 2:51", "Juan 1:46"),
            keywords = listOf("galilea", "nazareno", "infancia", "jose", "maria")
        ),
        BibleDictionaryEntry(
            id = "sinai",
            term = "Sinaí",
            category = DictionaryCategory.LUGARES,
            etymology = "Hebreo סִינַי (Sînay): monte del desierto en la península del Sinaí (también Horeb).",
            definition = "Montaña sagrada donde Dios se reveló a Moisés en la zarza ardiente y estableció el pacto con Israel entregando los Diez Mandamientos y el diseño del Tabernáculo.",
            bibleRefs = listOf("Éxodo 19:18", "Éxodo 20:1", "Gálatas 4:24"),
            keywords = listOf("horeb", "diez mandamientos", "moises", "pacto", "zarza")
        ),
        BibleDictionaryEntry(
            id = "sion",
            term = "Sión",
            category = DictionaryCategory.LUGARES,
            etymology = "Hebreo צִיּוֹן (Ṣîyôn): «fortaleza», «altura».",
            definition = "Colina original de la fortaleza conquistada por David en Jerusalén; en la poesía y profecía designa la morada escogida de Dios y simboliza la Jerusalén celestial venidera.",
            bibleRefs = listOf("Salmos 2:6", "Salmos 48:2", "Hebreos 12:22", "Apocalipsis 14:1"),
            keywords = listOf("monte sion", "jerusalen", "david", "reino", "celestial")
        ),

        // --- COSTUMBRES Y OBJETOS (11) ---
        BibleDictionaryEntry(
            id = "arca_del_pacto",
            term = "Arca del Pacto",
            category = DictionaryCategory.COSTUMBRES,
            etymology = "Hebreo אֲרוֹן הַבְּרִית (ʼărôn habbᵉrîṯ): «cofre de la alianza».",
            definition = "Cofre de madera de acacia revestido de oro puro guardado en el Lugar Santísimo; contenía las tablas de la Ley y estaba cubierto por el propiciatorio bajo los querubines como símbolo de la presencia y misericordia de Dios.",
            bibleRefs = listOf("Éxodo 25:10", "Josué 3:14", "Hebreos 9:4"),
            keywords = listOf("propiciatorio", "tabernaculo", "lugar santisimo", "querubines", "tablas")
        ),
        BibleDictionaryEntry(
            id = "efod",
            term = "Efod",
            category = DictionaryCategory.COSTUMBRES,
            etymology = "Hebreo אֵפוֹד (ʼēphôḏ): vestidura sacerdotal sagrada.",
            definition = "Prenda ceremonial superior del sumo sacerdote tejida con lino fino, oro y colores púrpura y escarlata, sobre la cual descansaba el pectoral del juicio con las doce piedras de las tribus de Israel.",
            bibleRefs = listOf("Éxodo 28:6", "1 Samuel 23:9"),
            keywords = listOf("sumo sacerdote", "vestidura", "pectoral", "aaron", "urim")
        ),
        BibleDictionaryEntry(
            id = "filacterias",
            term = "Filacterias",
            category = DictionaryCategory.COSTUMBRES,
            etymology = "Griego φυλακτήριον (phylaktḗrion): «resguardo»; en hebreo תְּפִלִּין (tᵉphillîn).",
            definition = "Pequeñas cajitas de cuero sujetadas con correas en la frente y el brazo izquierdo durante la oración judía, conteniendo pergaminos con pasajes de la Ley; Jesús advirtió contra ensancharlas por ostentación religiosa.",
            bibleRefs = listOf("Deuteronomio 6:8", "Mateo 23:5"),
            keywords = listOf("tefilin", "ley", "frente", "oracion", "fariseos")
        ),
        BibleDictionaryEntry(
            id = "mana",
            term = "Maná",
            category = DictionaryCategory.COSTUMBRES,
            etymology = "Hebreo מָן (mān): de la pregunta מָן הוּא («¿Qué es esto?»).",
            definition = "Alimento milagroso enviado cada mañana desde el cielo para sustentar a Israel durante cuarenta años en el desierto, prefigurando a Jesucristo como el verdadero Pan vivo que descendió del cielo.",
            bibleRefs = listOf("Éxodo 16:15", "Deuteronomio 8:3", "Juan 6:31"),
            keywords = listOf("pan del cielo", "desierto", "provision", "exodo", "cristo")
        ),
        BibleDictionaryEntry(
            id = "menora",
            term = "Menorá",
            category = DictionaryCategory.COSTUMBRES,
            etymology = "Hebreo מְנוֹרָה (mᵉnôrâ): «candelero» o «lámpara».",
            definition = "Candelero de oro puro de siete brazos labrado a martillo para iluminar continuamente el Lugar Santo del Tabernáculo y del Templo, símbolo de la luz y presencia del Espíritu de Dios.",
            bibleRefs = listOf("Éxodo 25:31", "Zacarías 4:2", "Apocalipsis 1:12"),
            keywords = listOf("candelero", "siete brazos", "oro", "luz", "tabernaculo")
        ),
        BibleDictionaryEntry(
            id = "pascua",
            term = "Pascua",
            category = DictionaryCategory.COSTUMBRES,
            etymology = "Hebreo פֶּסַח (pesaḥ): «pasar por alto»; griego πάσχα (páscha).",
            definition = "Fiesta anual que conmemora la liberación de Israel de Egipto gracias a la sangre del cordero sobre los dinteles; en el Nuevo Testamento se cumple en Cristo, nuestro Cordero Pascual.",
            bibleRefs = listOf("Éxodo 12:11", "Lucas 22:15", "1 Corintios 5:7"),
            keywords = listOf("pesaj", "cordero", "egipto", "liberacion", "cena")
        ),
        BibleDictionaryEntry(
            id = "pentecostes",
            term = "Pentecostés",
            category = DictionaryCategory.COSTUMBRES,
            etymology = "Griego πεντηκοστή (pentēkostḗ): «quincuagésimo [día]»; hebreo שָׁבוּעוֹת (Šāḇûʻôṯ, Semanas).",
            definition = "Fiesta celebrada cincuenta días después de Pascua para presentar las primicias de la cosecha; en Hechos 2 marcó el derramamiento prometido del Espíritu Santo y el nacimiento público de la Iglesia.",
            bibleRefs = listOf("Levítico 23:15", "Hechos 2:1", "Hechos 2:4"),
            keywords = listOf("semanas", "primicias", "espiritu santo", "hechos", "iglesia")
        ),
        BibleDictionaryEntry(
            id = "sabado_shabat",
            term = "Sábado (Shabat)",
            category = DictionaryCategory.COSTUMBRES,
            etymology = "Hebreo שַׁבָּת (šabbāṯ): «cesar», «reposar».",
            definition = "Séptimo día santificado desde la creación como señal de descanso, adoración y confianza en la provisión del Creador; apunta al reposo espiritual definitivo hallado en Jesucristo.",
            bibleRefs = listOf("Génesis 2:3", "Éxodo 20:8", "Marcos 2:27", "Hebreos 4:9"),
            keywords = listOf("shabat", "reposo", "descanso", "septimo dia", "creacion")
        ),
        BibleDictionaryEntry(
            id = "sinagoga",
            term = "Sinagoga",
            category = DictionaryCategory.COSTUMBRES,
            etymology = "Griego συναγωγή (synagōgḗ): «reunión», «asamblea».",
            definition = "Centro local de oración, lectura pública de las Escrituras y enseñanza de la Ley desarrollado tras el exilio; Jesús enseñó habitualmente en ellas y sirvieron de punto de partida para la predicación apostólica.",
            bibleRefs = listOf("Lucas 4:16", "Hechos 13:14", "Hechos 17:1"),
            keywords = listOf("asamblea", "escrituras", "ensenanza", "oracion", "culto")
        ),
        BibleDictionaryEntry(
            id = "tabernaculo",
            term = "Tabernáculo",
            category = DictionaryCategory.COSTUMBRES,
            etymology = "Hebreo מִשְׁכָּן (miškān): «morada» o «tienda de reunión».",
            definition = "Santuario portátil diseñado por Dios para habitar en medio de Israel durante su peregrinar en el desierto; anticipaba al Verbo eterno que «puso su tabernáculo» (habitó) entre nosotros.",
            bibleRefs = listOf("Éxodo 25:8", "Éxodo 40:34", "Juan 1:14", "Hebreos 9:11"),
            keywords = listOf("mishkan", "santuario", "morada", "desierto", "atrio")
        ),
        BibleDictionaryEntry(
            id = "urim_y_tumim",
            term = "Urim y Tumim",
            category = DictionaryCategory.COSTUMBRES,
            etymology = "Hebreo אוּרִים וְתֻמִּים (ʼÛrîm wᵉTummîm): «luces y perfecciones».",
            definition = "Objetos sagrados guardados dentro del pectoral del sumo sacerdote utilizados por Israel bajo el pacto antiguo para consultar la voluntad de Dios en decisiones nacionales solemnes.",
            bibleRefs = listOf("Éxodo 28:30", "Números 27:21", "1 Samuel 28:6"),
            keywords = listOf("pectoral", "sumo sacerdote", "luces", "perfecciones", "consulta")
        )
    )

    private data class IndexedDictionaryEntry(
        val entry: BibleDictionaryEntry,
        val normTerm: String,
        val normKeywords: List<String>,
        val normEtym: String,
        val normDef: String,
        val normRefs: List<String>,
        val normStrong: String,
        val letter: Char?
    )

    private val indexedCache = ConcurrentHashMap<String, IndexedDictionaryEntry>()

    private fun indexOf(entry: BibleDictionaryEntry): IndexedDictionaryEntry {
        return indexedCache.getOrPut(entry.id) {
            val normTerm = normalizeForSearch(entry.term)
            IndexedDictionaryEntry(
                entry = entry,
                normTerm = normTerm,
                normKeywords = entry.keywords.map(::normalizeForSearch),
                normEtym = normalizeForSearch(entry.etymology),
                normDef = normalizeForSearch(entry.definition),
                normRefs = entry.bibleRefs.map(::normalizeForSearch),
                normStrong = entry.strongCode?.let(::normalizeForSearch).orEmpty(),
                letter = normTerm.firstOrNull { it in 'a'..'z' }?.uppercaseChar()
            )
        }
    }

    fun normalizeForSearch(input: String): String = SearchTextUtils.normalizeForSearch(input)

    fun initialLetter(term: String): Char? {
        val norm = normalizeForSearch(term)
        val first = norm.firstOrNull { it in 'a'..'z' } ?: return null
        return first.uppercaseChar()
    }

    fun filter(
        entries: List<BibleDictionaryEntry>,
        query: String,
        selectedCategory: DictionaryCategory?,
        selectedLetter: Char?
    ): List<BibleDictionaryEntry> {
        val indexedList = entries.mapNotNull { entry ->
            if (selectedCategory != null && entry.category != selectedCategory) return@mapNotNull null
            indexOf(entry)
        }

        val normQuery = normalizeForSearch(query)
        if (normQuery.isEmpty()) {
            val targetLetter = selectedLetter?.uppercaseChar()
            val byLetter = if (targetLetter != null) {
                indexedList.filter { it.letter == targetLetter }
            } else {
                indexedList
            }
            return byLetter.sortedBy { it.normTerm }.map { it.entry }
        }

        data class RankedEntry(val indexed: IndexedDictionaryEntry, val rank: Int)

        return indexedList.mapNotNull { item ->
            val rank = when {
                item.normTerm == normQuery -> 0
                item.normTerm.startsWith(normQuery) -> 1
                item.normTerm.contains(normQuery) -> 2
                item.normKeywords.any { it.contains(normQuery) } -> 3
                item.normEtym.contains(normQuery) || item.normStrong == normQuery -> 4
                item.normDef.contains(normQuery) || item.normRefs.any { it.contains(normQuery) } -> 5
                else -> -1
            }

            if (rank >= 0) RankedEntry(item, rank) else null
        }
            .sortedWith(
                compareBy<RankedEntry> { it.rank }
                    .thenBy { it.indexed.normTerm }
            )
            .map { it.indexed.entry }
    }
}
