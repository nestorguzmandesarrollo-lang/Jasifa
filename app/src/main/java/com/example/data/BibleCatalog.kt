package com.example.data

object BibleCatalog {

    val defaultVersions: List<BibleVersionOption> = listOf(
        BibleVersionOption(
            code = "RVR1960",
            name = "Reina-Valera 1960",
            description = "Traducción clásica española de referencia histórica y estudio doctrinal."
        ),
        BibleVersionOption(
            code = "NVI",
            name = "Nueva Versión Internacional",
            description = "Equivalencia dinámica clara y fiel a los manuscritos originales."
        ),
        BibleVersionOption(
            code = "LBLA",
            name = "La Biblia de las Américas",
            description = "Traducción formal altamente literal ideal para estudio exegético."
        ),
        BibleVersionOption(
            code = "NTV",
            name = "Nueva Traducción Viviente",
            description = "Lenguaje contemporáneo fluido que conserva el sentido teológico."
        ),
        BibleVersionOption(
            code = "DHH",
            name = "Dios Habla Hoy",
            description = "Versión ecuménica en español accesible para lectura devocional."
        ),
        BibleVersionOption(
            code = "TLA",
            name = "Traducción en Lenguaje Actual",
            description = "Redacción sencilla y directa para comprensión inmediata."
        )
    )

    val verses: List<BibleVerse> = listOf(
        // Hebreos 4 (Pasaje central de la portada)
        BibleVerse(
            book = "Hebreos",
            chapter = 4,
            verse = 12,
            textByVersion = mapOf(
                "RVR1960" to "Porque la palabra de Dios es viva y eficaz, y más cortante que toda espada de dos filos; y penetra hasta partir el alma y el espíritu, las coyunturas y los tuétanos, y discierne los pensamientos y las intenciones del corazón.",
                "NVI" to "Ciertamente, la palabra de Dios es viva y poderosa, y más cortante que cualquier espada de dos filos. Penetra hasta lo más profundo del alma y del espíritu, hasta la médula de los huesos, y juzga los pensamientos y las intenciones del corazón.",
                "LBLA" to "Porque la palabra de Dios es viva y eficaz, y más cortante que cualquier espada de dos filos; penetra hasta la división del alma y del espíritu, de las coyunturas y los tuétanos, y es poderosa para discernir los pensamientos y las intenciones del corazón.",
                "NTV" to "Pues la palabra de Dios es viva y poderosa. Es más cortante que cualquier espada de dos filos; penetra entre el alma y el espíritu, entre la articulación y la médula del hueso. Deja al descubierto nuestros pensamientos y deseos más íntimos.",
                "DHH" to "Ciertamente, la palabra de Dios es viva y poderosa, y más cortante que cualquier espada de dos filos. Penetra hasta lo más profundo del alma y del espíritu, hasta lo más íntimo de la persona; y somete a juicio los pensamientos y las intenciones del corazón.",
                "TLA" to "La palabra de Dios tiene vida y poder. Es más cortante que una espada de dos filos, y penetra hasta lo más profundo de nuestro ser. Allí examina nuestros pensamientos y deseos, y deja en claro si son buenos o malos."
            ),
            strongCodes = listOf("G3056", "G2316", "G2198", "G1756", "G3162", "G5590", "G4151", "G2588")
        ),
        BibleVerse(
            book = "Hebreos",
            chapter = 4,
            verse = 13,
            textByVersion = mapOf(
                "RVR1960" to "Y no hay cosa creada que no sea manifiesta en su presencia; antes bien todas las cosas están desnudas y abiertas a los ojos de aquel a quien tenemos que dar cuenta.",
                "NVI" to "Ninguna cosa creada escapa a la vista de Dios. Todo está al descubierto, expuesto a los ojos de aquel a quien hemos de rendir cuentas.",
                "LBLA" to "Y no hay cosa creada oculta a su vista, sino que todas las cosas están al descubierto y desnudas ante los ojos de aquel a quien tenemos que dar cuenta.",
                "NTV" to "No hay nada en toda la creación que esté oculto a Dios. Todo está desnudo y expuesto ante sus ojos; y es a él a quien rendimos cuentas.",
                "DHH" to "Nada de lo que Dios ha creado puede esconderse de él; todo está claramente expuesto ante los ojos de aquel a quien tenemos que rendir cuentas.",
                "TLA" to "Nada de lo que Dios ha creado puede esconderse de él. Todo está claramente expuesto ante sus ojos, y a él tendremos que rendirle cuentas."
            ),
            strongCodes = listOf("G2316")
        ),
        BibleVerse(
            book = "Hebreos",
            chapter = 4,
            verse = 14,
            textByVersion = mapOf(
                "RVR1960" to "Por tanto, teniendo un gran sumo sacerdote que traspasó los cielos, Jesús el Hijo de Dios, retengamos nuestra profesión.",
                "NVI" to "Por lo tanto, ya que en Jesús, el Hijo de Dios, tenemos un gran sumo sacerdote que ha atravesado los cielos, aferrémonos a la fe que profesamos.",
                "LBLA" to "Teniendo, pues, un gran sumo sacerdote que trascendió los cielos, Jesús, el Hijo de Dios, retengamos nuestra fe.",
                "NTV" to "Por lo tanto, ya que tenemos un gran Sumo Sacerdote que entró en el cielo, Jesús el Hijo de Dios, aferrémonos a lo que creemos.",
                "DHH" to "Jesús, el Hijo de Dios, es nuestro gran Sumo Sacerdote, que ha entrado en el cielo. Por eso debemos seguir firmes en la fe que profesamos.",
                "TLA" to "Jesús, el Hijo de Dios, es nuestro gran jefe de sacerdotes, y entró en el cielo mismo. Por eso, sigamos confiando en él."
            ),
            strongCodes = listOf("G2424", "G2316", "G4102")
        ),
        BibleVerse(
            book = "Hebreos",
            chapter = 4,
            verse = 16,
            textByVersion = mapOf(
                "RVR1960" to "Acerquémonos, pues, confiadamente al trono de la gracia, para alcanzar misericordia y hallar gracia para el oportuno socorro.",
                "NVI" to "Así que acerquémonos confiadamente al trono de la gracia para recibir misericordia y hallar la gracia que nos ayude en el momento que más la necesitemos.",
                "LBLA" to "Por tanto, acerquémonos con confianza al trono de la gracia para que recibamos misericordia, y hallemos gracia para la ayuda oportuna.",
                "NTV" to "Así que acerquémonos con toda confianza al trono de la gracia de nuestro Dios. Allí recibiremos su misericordia y encontraremos la gracia que nos ayudará cuando más la necesitemos.",
                "DHH" to "Acerquémonos, pues, con confianza al trono de nuestro Dios amoroso, para que él tenga misericordia de nosotros y en su bondad nos ayude en la hora de necesidad.",
                "TLA" to "Por eso, acerquémonos con confianza al trono de nuestro Dios, porque él es bueno y nos ama. Así recibiremos su ayuda y su compasión cuando más las necesitemos."
            ),
            strongCodes = listOf("G5485")
        ),

        // Génesis 1
        BibleVerse(
            book = "Génesis",
            chapter = 1,
            verse = 1,
            textByVersion = mapOf(
                "RVR1960" to "En el principio creó Dios los cielos y la tierra.",
                "NVI" to "Dios, en el principio, creó los cielos y la tierra.",
                "LBLA" to "En el principio creó Dios los cielos y la tierra.",
                "NTV" to "En el principio, Dios creó los cielos y la tierra.",
                "DHH" to "En el comienzo de todo, Dios creó el cielo y la tierra.",
                "TLA" to "Cuando Dios comenzó a crear el cielo y la tierra,"
            ),
            strongCodes = listOf("H7225", "H430")
        ),
        BibleVerse(
            book = "Génesis",
            chapter = 1,
            verse = 2,
            textByVersion = mapOf(
                "RVR1960" to "Y la tierra estaba desordenada y vacía, y las tinieblas estaban sobre la faz del abismo, y el Espíritu de Dios se movía sobre la faz de las aguas.",
                "NVI" to "La tierra era un caos total, las tinieblas cubrían el abismo, y el Espíritu de Dios iba y venía sobre la superficie de las aguas.",
                "LBLA" to "Y la tierra estaba sin orden y vacía, y las tinieblas cubrían la superficie del abismo, y el Espíritu de Dios se movía sobre la superficie de las aguas.",
                "NTV" to "La tierra no tenía forma y estaba vacía, y la oscuridad cubría las aguas profundas; y el Espíritu de Dios se movía en el aire sobre la superficie de las aguas.",
                "DHH" to "La tierra no tenía entonces ninguna forma; todo era un mar profundo cubierto de oscuridad, y el espíritu de Dios se movía sobre el agua.",
                "TLA" to "la tierra no tenía forma, ni había en ella nada que tuviera vida. Las aguas estaban cubiertas por una gran oscuridad, pero el Espíritu de Dios se movía sobre ellas."
            ),
            strongCodes = listOf("H7307", "H430")
        ),
        BibleVerse(
            book = "Génesis",
            chapter = 1,
            verse = 3,
            textByVersion = mapOf(
                "RVR1960" to "Y dijo Dios: Sea la luz; y fue la luz.",
                "NVI" to "Y dijo Dios: «¡Que exista la luz!» Y la luz llegó a existir.",
                "LBLA" to "Entonces dijo Dios: Sea la luz. Y hubo luz.",
                "NTV" to "Entonces Dios dijo: «Que haya luz»; y hubo luz.",
                "DHH" to "Entonces Dios dijo: «¡Que haya luz!» Y hubo luz.",
                "TLA" to "Entonces Dios dijo: «¡Que se haga la luz!» Y la luz se hizo."
            ),
            strongCodes = listOf("H430", "H216")
        ),

        // Salmos 23
        BibleVerse(
            book = "Salmos",
            chapter = 23,
            verse = 1,
            textByVersion = mapOf(
                "RVR1960" to "Jehová es mi pastor; nada me faltará.",
                "NVI" to "El Señor es mi pastor, nada me falta;",
                "LBLA" to "El Señor es mi pastor, nada me faltará.",
                "NTV" to "El Señor es mi pastor; tengo todo lo que necesito.",
                "DHH" to "El Señor es mi pastor; nada me falta.",
                "TLA" to "Dios mío, tú eres mi pastor; contigo nada me falta."
            ),
            strongCodes = listOf("H3068")
        ),
        BibleVerse(
            book = "Salmos",
            chapter = 23,
            verse = 2,
            textByVersion = mapOf(
                "RVR1960" to "En lugares de delicados pastos me hará descansar; junto a aguas de reposo me pastoreará.",
                "NVI" to "en verdes pastos me hace descansar. Junto a tranquilas aguas me conduce;",
                "LBLA" to "En lugares de verdes pastos me hace descansar; junto a aguas de reposo me conduce.",
                "NTV" to "En verdes prados me deja descansar; me conduce junto a arroyos tranquilos.",
                "DHH" to "En verdes praderas me hace descansar, a las aguas tranquilas me conduce,",
                "TLA" to "Me haces descansar en verdes pastos, y para calmar mi sed me llevas a tranquilas aguas."
            ),
            strongCodes = listOf("H7965")
        ),
        BibleVerse(
            book = "Salmos",
            chapter = 23,
            verse = 3,
            textByVersion = mapOf(
                "RVR1960" to "Confortará mi alma; me guiará por sendas de justicia por amor de su nombre.",
                "NVI" to "me infunde nuevas fuerzas. Me guía por sendas de justicia por amor a su nombre.",
                "LBLA" to "El restaura mi alma; me guía por senderos de justicia por amor de su nombre.",
                "NTV" to "Él renueva mis fuerzas. Me guía por sendas correctas, y así da honra a su nombre.",
                "DHH" to "me da nuevas fuerzas y me lleva por caminos rectos, haciendo honor a su nombre.",
                "TLA" to "Me das nuevas fuerzas y me guías por el mejor camino, porque así eres tú."
            ),
            strongCodes = listOf("H5315")
        ),

        // Salmos 119
        BibleVerse(
            book = "Salmos",
            chapter = 119,
            verse = 105,
            textByVersion = mapOf(
                "RVR1960" to "Lámpara es a mis pies tu palabra, y lumbrera a mi camino.",
                "NVI" to "Tu palabra es una lámpara a mis pies; es una luz en mi sendero.",
                "LBLA" to "Lámpara es a mis pies tu palabra, y luz para mi camino.",
                "NTV" to "Tu palabra es una lámpara que guía mis pies y una luz para mi camino.",
                "DHH" to "Tu palabra es una lámpara a mis pies y una luz en mi camino.",
                "TLA" to "Tu palabra es como una lámpara que ilumina mi camino."
            ),
            strongCodes = listOf("H1697", "H216", "H8451")
        ),

        // Proverbios 3
        BibleVerse(
            book = "Proverbios",
            chapter = 3,
            verse = 5,
            textByVersion = mapOf(
                "RVR1960" to "Fíate de Jehová de todo tu corazón, y no te apoyes en tu propia prudencia.",
                "NVI" to "Confía en el Señor de todo corazón, y no en tu propia inteligencia.",
                "LBLA" to "Confía en el Señor con todo tu corazón, y no te apoyes en tu propio entendimiento.",
                "NTV" to "Confía en el Señor con todo tu corazón; no dependas de tu propio entendimiento.",
                "DHH" to "Confía de todo corazón en el Señor y no en tu propia inteligencia.",
                "TLA" to "Pon toda tu confianza en Dios y no en lo mucho que sabes."
            ),
            strongCodes = listOf("H3068", "H3820", "H539")
        ),
        BibleVerse(
            book = "Proverbios",
            chapter = 3,
            verse = 6,
            textByVersion = mapOf(
                "RVR1960" to "Reconócelo en todos tus caminos, y él enderezará tus veredas.",
                "NVI" to "Reconócelo en todos tus caminos, y él allanará tus sendas.",
                "LBLA" to "Reconócelo en todos tus caminos, y Él enderezará tus sendas.",
                "NTV" to "Busca su voluntad en todo lo que hagas, y él te mostrará cuál camino tomar.",
                "DHH" to "Ten presente al Señor en todo lo que hagas, y él te llevará por el camino recto.",
                "TLA" to "Toma en cuenta a Dios en todas tus acciones, y él te ayudará en todo."
            ),
            strongCodes = listOf("H3068")
        ),

        // Juan 1
        BibleVerse(
            book = "Juan",
            chapter = 1,
            verse = 1,
            textByVersion = mapOf(
                "RVR1960" to "En el principio era el Verbo, y el Verbo era con Dios, y el Verbo era Dios.",
                "NVI" to "En el principio ya existía el Verbo, y el Verbo estaba con Dios, y el Verbo era Dios.",
                "LBLA" to "En el principio existía el Verbo, y el Verbo estaba con Dios, y el Verbo era Dios.",
                "NTV" to "En el principio la Palabra ya existía. La Palabra estaba con Dios, y la Palabra era Dios.",
                "DHH" to "En el principio ya existía la Palabra; y aquel que es la Palabra estaba con Dios y era Dios.",
                "TLA" to "Antes de que todo comenzara, ya existía aquel que es la Palabra. La Palabra estaba con Dios, y la Palabra era Dios."
            ),
            strongCodes = listOf("G3056", "G2316")
        ),
        BibleVerse(
            book = "Juan",
            chapter = 1,
            verse = 14,
            textByVersion = mapOf(
                "RVR1960" to "Y aquel Verbo fue hecho carne, y habitó entre nosotros (y vimos su gloria, gloria como del unigénito del Padre), lleno de gracia y de verdad.",
                "NVI" to "Y el Verbo se hizo hombre y habitó entre nosotros. Y hemos contemplado su gloria, la gloria que corresponde al Hijo unigénito del Padre, lleno de gracia y de verdad.",
                "LBLA" to "Y el Verbo se hizo carne, y habitó entre nosotros, y vimos su gloria, gloria como del unigénito del Padre, lleno de gracia y de verdad.",
                "NTV" to "Entonces la Palabra se hizo hombre y vino a vivir entre nosotros. Estaba lleno de amor inagotable y fidelidad. Y hemos visto su gloria, la gloria del único Hijo del Padre.",
                "DHH" to "Aquel que es la Palabra se hizo hombre y vivió entre nosotros. Y hemos visto su gloria, la gloria que recibió del Padre, por ser su Hijo único, abundante en amor y verdad.",
                "TLA" to "Aquel que es la Palabra se hizo hombre y vivió entre nosotros. Lleno de amor y verdad, nos mostró la gloria que le correspondía como el único Hijo de Dios."
            ),
            strongCodes = listOf("G3056", "G5485", "G225")
        ),

        // Juan 3
        BibleVerse(
            book = "Juan",
            chapter = 3,
            verse = 16,
            textByVersion = mapOf(
                "RVR1960" to "Porque de tal manera amó Dios al mundo, que ha dado a su Hijo unigénito, para que todo aquel que en él cree, no se pierda, mas tenga vida eterna.",
                "NVI" to "Porque tanto amó Dios al mundo que dio a su Hijo unigénito, para que todo el que cree en él no se pierda, sino que tenga vida eterna.",
                "LBLA" to "Porque de tal manera amó Dios al mundo, que dio a su Hijo unigénito, para que todo aquel que cree en Él, no se pierda, mas tenga vida eterna.",
                "NTV" to "Pues Dios amó tanto al mundo que dio a su único Hijo, para que todo el que crea en él no se pierda, sino que tenga vida eterna.",
                "DHH" to "Pues Dios amó tanto al mundo, que dio a su Hijo único, para que todo aquel que cree en él no muera, sino que tenga vida eterna.",
                "TLA" to "Dios amó tanto a la gente de este mundo, que me entregó a mí, que soy su único Hijo, para que todo el que crea en mí no muera, sino que tenga vida eterna."
            ),
            strongCodes = listOf("G26", "G2316", "G4102", "G2198")
        ),

        // Romanos 8
        BibleVerse(
            book = "Romanos",
            chapter = 8,
            verse = 28,
            textByVersion = mapOf(
                "RVR1960" to "Y sabemos que a los que aman a Dios, todas las cosas les ayudan a bien, esto es, a los que conforme a su propósito son llamados.",
                "NVI" to "Ahora bien, sabemos que Dios dispone todas las cosas para el bien de quienes lo aman, los que han sido llamados de acuerdo con su propósito.",
                "LBLA" to "Y sabemos que para los que aman a Dios, todas las cosas cooperan para bien, esto es, para los que son llamados conforme a su propósito.",
                "NTV" to "Y sabemos que Dios hace que todas las cosas cooperen para el bien de quienes lo aman y son llamados según el propósito que él tiene para ellos.",
                "DHH" to "Sabemos que Dios dispone todas las cosas para el bien de quienes lo aman, a los cuales él ha llamado de acuerdo con su propósito.",
                "TLA" to "Sabemos que Dios va preparando todo para el bien de los que lo aman, es decir, de los que él ha llamado de acuerdo con su plan."
            ),
            strongCodes = listOf("G26", "G2316")
        ),

        // Efesios 6
        BibleVerse(
            book = "Efesios",
            chapter = 6,
            verse = 17,
            textByVersion = mapOf(
                "RVR1960" to "Y tomad el yelmo de la salvación, y la espada del Espíritu, que es la palabra de Dios;",
                "NVI" to "Tomen el casco de la salvación y la espada del Espíritu, que es la palabra de Dios.",
                "LBLA" to "Tomad también el yelmo de la salvación, y la espada del Espíritu que es la palabra de Dios.",
                "NTV" to "Pónganse la salvación como casco y tomen la espada del Espíritu, la cual es la palabra de Dios.",
                "DHH" to "Acepten la salvación como casco, y reciban la palabra de Dios como la espada que les da el Espíritu.",
                "TLA" to "Que la salvación los proteja como un casco, y que el Espíritu de Dios los defienda con el mensaje de Dios, que es su espada."
            ),
            strongCodes = listOf("G4991", "G3162", "G4151", "G3056", "G2316")
        ),

        // 2 Timoteo 3
        BibleVerse(
            book = "2 Timoteo",
            chapter = 3,
            verse = 16,
            textByVersion = mapOf(
                "RVR1960" to "Toda la Escritura es inspirada por Dios, y útil para enseñar, para redargüir, para corregir, para instruir en justicia,",
                "NVI" to "Toda la Escritura es inspirada por Dios y útil para enseñar, para reprender, para corregir y para instruir en la justicia,",
                "LBLA" to "Toda Escritura es inspirada por Dios y útil para enseñar, para reprender, para corregir, para instruir en justicia,",
                "NTV" to "Toda la Escritura es inspirada por Dios y es útil para enseñarnos lo que es verdad y para hacernos ver lo que está mal en nuestra vida. Nos corrige cuando estamos equivocados y nos enseña a hacer lo correcto.",
                "DHH" to "Toda Escritura está inspirada por Dios y es útil para enseñar y reprender, para corregir y educar en una vida de rectitud,",
                "TLA" to "Todo lo que está escrito en la Biblia es el mensaje de Dios, y es útil para enseñar a la gente, para ayudarla y corregirla, y para mostrarle cómo debe vivir."
            ),
            strongCodes = listOf("G2316", "G4151")
        ),

        // Apocalipsis 1
        BibleVerse(
            book = "Apocalipsis",
            chapter = 1,
            verse = 16,
            textByVersion = mapOf(
                "RVR1960" to "Tenía en su diestra siete estrellas; de su boca salía una espada aguda de dos filos; y su rostro era como el sol cuando resplandece en su fuerza.",
                "NVI" to "En su mano derecha tenía siete estrellas, y de su boca salía una aguda espada de dos filos. Su rostro era como el sol cuando brilla en todo su esplendor.",
                "LBLA" to "En su mano derecha tenía siete estrellas, y de su boca salía una espada aguda de dos filos; su rostro era como el sol cuando brilla con toda su fuerza.",
                "NTV" to "Tenía siete estrellas en la mano derecha y una aguda espada de dos filos salía de su boca. Su rostro brillaba como el sol en todo su esplendor.",
                "DHH" to "En su mano derecha tenía siete estrellas, y de su boca salía una espada de dos filos; su cara brillaba como el sol en todo su esplendor.",
                "TLA" to "En su mano derecha sostenía siete estrellas, y de su boca salía una espada muy afilada de dos filos. Su cara brillaba como el sol de mediodía."
            ),
            strongCodes = listOf("G3162", "G1411")
        )
    )

    val books: List<String> = verses.map { it.book }.distinct()

    fun chaptersForBook(book: String): List<Int> =
        verses.filter { it.book == book }.map { it.chapter }.distinct().sorted()
}
