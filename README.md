# SocialNetwork — Progetto Back-End Settimana 2

Applicazione Spring Boot che implementa il modello dati di un semplice social network, con persistenza gestita tramite Spring Data JPA e PostgreSQL.

**Autore:** Angelo Cozzula — Epicode, Unit 4

---

## Stack tecnologico

| Componente | Versione / Note |
|---|---|
| Java | 21 |
| Spring Boot | 3.x |
| Spring Data JPA | Hibernate 7.4 |
| PostgreSQL | 18.4 |
| Lombok | getter/setter/costruttori |
| Maven | build tool (con wrapper incluso) |

---

## Modello dati

### Diagramma ER

![Diagramma ER](docs/diagramma-er.png)

Il modello è composto da quattro entità: `Utente`, `Post`, `Commento` e `Like`.

---

## Scelte progettuali sulle relazioni

### 1. Chiavi primarie surrogate di tipo UUID

La consegna descrive l'utente come identificato da uno username univoco. Una prima ipotesi era usare `username` come chiave primaria naturale.

**Scelta finale:** chiave primaria surrogata `UUID` + vincolo `UNIQUE` su `username`.

**Motivazioni:**

- La consegna cita esplicitamente *"modificare profilo utente"* tra le operazioni sensate. Con una PK naturale, cambiare username significherebbe propagare l'aggiornamento a cascata su tutte le foreign key in `post`, `commenti` e `likes`.
- Le PK di tipo stringa sono più pesanti come foreign key rispetto a un identificatore a dimensione fissa.
- L'UUID non espone informazioni sul volume dei dati (a differenza di un intero auto-incrementale) ed è generabile senza interrogare il database.

Il vincolo di unicità richiesto dalla consegna è comunque garantito, ma è disaccoppiato dall'identità del record.

La scelta è applicata **coerentemente a tutte e quattro le entità**, per evitare tipi misti tra le foreign key.

### 2. Relazioni unidirezionali

Tutte le relazioni sono modellate come `@ManyToOne` sul lato "figlio", senza collezioni `@OneToMany` sul lato "padre".

| Relazione | Lato proprietario | Colonna FK |
|---|---|---|
| Post → Utente | `Post.utente` | `post.utente_id` |
| Commento → Utente | `Commento.utente` | `commenti.utente_id` |
| Commento → Post | `Commento.post` | `commenti.post_id` |
| Like → Utente | `Like.utente` | `likes.utente_id` |
| Like → Post | `Like.post` | `likes.post_id` |

**Motivazioni:**

- Le query "inverse" (tutti i post di un utente, tutti i commenti di un post) sono comunque possibili tramite **query derivate** nei repository: `findByUtenteId`, `findByPostId`. Non serve una collezione in memoria per interrogare il database.
- Le relazioni bidirezionali richiedono di mantenere sincronizzati entrambi i lati a ogni operazione, con rischio di stato incoerente.
- Evitano il problema della ricorsione infinita in `toString()` e nella serializzazione.

Nel modello relazionale la foreign key sta sempre dalla parte del `@ManyToOne`: la cardinalità "molti" è dal lato della tabella che contiene la colonna FK, perché quella colonna può contenere un solo valore ma può ripetersi su più righe.

### 3. Like come entità autonoma

Il like avrebbe potuto essere modellato come semplice associazione many-to-many tra `Utente` e `Post`.

**Scelta finale:** entità autonoma con chiave primaria propria.

**Motivazioni:**

- La consegna richiede esplicitamente la possibilità di **togliere un like**. Un'entità con identità propria è indirizzabile e cancellabile singolarmente.
- Rende il modello estendibile: se in futuro servisse una data del like o una tipologia di reazione, la struttura è già pronta.
- Il service espone `removeLike(utenteId, postId)`, che risolve il like tramite la coppia e lo elimina.

### 4. Vincolo di unicità composto sui like

Il requisito *"uno stesso utente non può mettere più di un like allo stesso post"* è tradotto in un vincolo di unicità **sulla coppia** di colonne, non sulle singole colonne:

```java
@Table(name = "likes", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"utente_id", "post_id"})
})
```

Un vincolo su `utente_id` da solo significherebbe "un utente può mettere un solo like in assoluto"; su `post_id` da solo, "un post può ricevere un solo like". Solo il vincolo composto blocca esattamente la ripetizione della combinazione, lasciando che ogni utente metta molti like e ogni post ne riceva molti.

### 5. Nome della tabella `likes`

La classe Java si chiama `Like`, ma la tabella è mappata su `likes` tramite `@Table(name = "likes")`. `LIKE` è una **parola riservata SQL** (operatore di pattern matching): lasciare che Hibernate deducesse il nome dalla classe avrebbe generato SQL non valido.

---

## Doppio livello di protezione sul vincolo

La consegna specifica che il layer Service *"non deve limitarsi a inoltrare le richieste al database: deve far rispettare almeno il vincolo sui like duplicati"*.

Il vincolo è quindi applicato **su due livelli**:

**1. Livello Service (controllo preventivo)**

```java
public Like save(UUID utenteId, UUID postId) {
    if (likeRepository.existsByUtenteIdAndPostId(utenteId, postId)) {
        throw new BadRequestException("L'utente ha già messo like a questo post");
    }
    ...
}
```

**2. Livello Database (rete di sicurezza)**

Il constraint `UNIQUE (utente_id, post_id)` generato da Hibernate.

**Perché entrambi:** se ci si affidasse solo al database, la violazione emergerebbe come eccezione Hibernate a basso livello, con messaggio illeggibile per il chiamante. Il controllo nel service permette di lanciare un'eccezione di dominio con un messaggio chiaro. Il vincolo a livello DB resta comunque necessario perché è l'unico punto che nessun percorso di codice può aggirare.

---

## Query derivate anziché filtraggio con Stream

La traccia suggeriva, per verificare l'esistenza di un elemento, di recuperare l'intera collezione e cercarvi dentro con gli Stream.

**Scelta implementativa:** query derivate di Spring Data.

```java
boolean existsByUsername(String username);
boolean existsByEmail(String email);
boolean existsByUtenteIdAndPostId(UUID utenteId, UUID postId);
long countByPostId(UUID postId);
```

**Motivazione:** `findAll().stream().anyMatch(...)` carica in memoria l'intera tabella per poi scartarne quasi tutto il contenuto. Le query derivate delegano il filtraggio al database, che è ottimizzato per questo e può sfruttare gli indici. Su volumi didattici la differenza non è percepibile, ma il pattern è quello corretto.

La Stream API è comunque utilizzata dove appropriata, ovvero per trasformare e aggregare dati **già caricati** in memoria (nel `CommandLineRunner`, per la stampa e il raggruppamento dei risultati).

---

## Architettura

```
com.epicode.progettobackendsettimana2
├── entities/       Utente, Post, Commento, Like
├── repositories/   interfacce JpaRepository
├── services/       logica di dominio e validazioni
├── exception/      NotFoundException, BadRequestException
└── DataRunner      CommandLineRunner per popolamento e test
```

**Stratificazione:** i service dipendono da altri **service**, non dai repository altrui. `PostService` usa `UtenteService.findById()` per risolvere l'autore, riutilizzando la logica di validazione già esistente invece di duplicarla.

**Dependency injection tramite costruttore:** i campi sono dichiarati `final` e valorizzati nel costruttore. Rispetto alla field injection con `@Autowired`, questo garantisce l'immutabilità delle dipendenze, rende le classi testabili senza il contesto Spring, e fa fallire l'avvio in caso di dipendenza mancante anziché produrre un `NullPointerException` a runtime.

---

## Gestione degli errori

Due eccezioni di dominio, entrambe `RuntimeException` (unchecked, per non propagare `throws` lungo tutta la catena di chiamate):

| Eccezione | Quando |
|---|---|
| `NotFoundException` | id non presente nel database |
| `BadRequestException` | input non valido o violazione di regola di dominio |

Il pattern ricorrente per la lettura singola:

```java
public Post findById(UUID id) {
    return postRepository.findById(id)
            .orElseThrow(() -> new NotFoundException("Post " + id + " non trovato"));
}
```

`orElseThrow` trasforma l'`Optional` vuoto in un'eccezione: i metodi restituiscono sempre un oggetto valido oppure sollevano un errore, senza mai propagare `null`.

---

## Operazioni implementate

Come indicato dalla traccia, non tutte le entità espongono un CRUD completo: aggiornamento e cancellazione sono presenti solo dove hanno senso nel dominio.

| Entità | Create | Read | Update | Delete | Note |
|---|:---:|:---:|:---:|:---:|---|
| Utente | ✓ | ✓ | ✓ | ✓ | update: modifica profilo |
| Post | ✓ | ✓ | — | ✓ | delete: eliminare un post |
| Commento | ✓ | ✓ | — | ✓ | |
| Like | ✓ | ✓ | — | ✓ | delete: togliere un like |

---

## Validazioni applicative

Oltre ai vincoli dichiarativi sulle colonne, i service validano l'input prima di raggiungere il database:

- **Utente**: username ed email devono essere univoci (`existsBy...` prima del salvataggio)
- **Post / Commento**: il testo non può essere `null` né vuoto. Il controllo usa `isBlank()`, che intercetta anche le stringhe composte di soli spazi — caso che il vincolo `NOT NULL` non coprirebbe.
- **Like**: la coppia utente-post non deve già esistere

I controlli sono posizionati **prima** delle query di risoluzione: se l'input è già invalido, non ha senso interrogare il database.

---

## Configurazione

`src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/<nome-database>
spring.datasource.username=<utente>
spring.datasource.password=<password>
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
```

Il `hibernate.dialect` non è impostato esplicitamente: Hibernate lo deduce dai metadati JDBC una volta stabilita la connessione.

---

## Avvio

```bash
./mvnw spring-boot:run
```

Prerequisiti: PostgreSQL in esecuzione e database già creato (Spring non lo crea automaticamente).

Il `DataRunner` popola il database all'avvio e verifica il vincolo sui like duplicati tentando volontariamente un inserimento non valido.

---

## Verifiche

### Tabelle generate

![Tabelle su pgAdmin](docs/tabelle-pgadmin.png)

### Dati popolati

![Dati nelle tabelle](docs/dati-pgadmin.png)

---

## Struttura del repository

```
.
├── docs/
│   ├── diagramma-er.png
│   ├── schema.sql
│   ├── tabelle-pgadmin.png
│   └── dati-pgadmin.png
├── src/
│   ├── main/java/...
│   └── main/resources/application.properties
├── pom.xml
└── README.md
```
