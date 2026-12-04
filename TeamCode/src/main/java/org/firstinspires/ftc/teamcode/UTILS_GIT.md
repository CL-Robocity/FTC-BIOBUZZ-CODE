# Guida a Git da terminale

Guida pratica con i comandi fondamentali: setup, branch, merge, push/pull, annullare errori e autenticazione su GitHub.

**Struttura di esempio usata in questa guida**

```
master          → solo codice che funziona
opmodes         → branch di lavoro
testgiroservo   → branch di lavoro
autonomus       → branch di lavoro
```

---

## Indice

1. [Concetti base](#1-concetti-base)
2. [Configurazione iniziale](#2-configurazione-iniziale)
3. [Iniziare: clone e init](#3-iniziare-clone-e-init)
4. [Il ciclo di lavoro quotidiano](#4-il-ciclo-di-lavoro-quotidiano)
5. [Vedere lo stato e la cronologia](#5-vedere-lo-stato-e-la-cronologia)
6. [Branch](#6-branch)
7. [Merge](#7-merge)
8. [Risolvere i conflitti](#8-risolvere-i-conflitti)
9. [Remoti: fetch, pull, push](#9-remoti-fetch-pull-push)
10. [Annullare e recuperare](#10-annullare-e-recuperare)
11. [Stash: mettere da parte il lavoro](#11-stash-mettere-da-parte-il-lavoro)
12. [Rebase e squash (avanzato)](#12-rebase-e-squash-avanzato)
13. [Autenticazione su GitHub](#13-autenticazione-su-github)
14. [Workflow completo: provare due branch uniti](#14-workflow-completo-provare-due-branch-uniti)
15. [Cheat sheet veloce](#15-cheat-sheet-veloce)

---

## 1. Concetti base

| Termine | Significato |
|---|---|
| **Repository (repo)** | La cartella del progetto con tutta la cronologia |
| **Commit** | Un "salvataggio" con un messaggio, identificato da un hash |
| **Branch** | Una linea di sviluppo indipendente |
| **HEAD** | Il punto in cui ti trovi ora (di solito l'ultimo commit del branch attivo) |
| **origin** | Il nome standard del repository remoto (GitHub) |
| **Working directory** | I file come li vedi sul disco |
| **Staging area (index)** | Dove metti i file prima di fare commit (`git add`) |

Il flusso è sempre: **modifichi → `git add` → `git commit` → `git push`**.

---

## 2. Configurazione iniziale

Da fare una volta sola per computer.

```bash
git config --global user.name "Il Tuo Nome"
git config --global user.email "tua@email.com"

# Branch iniziale chiamato "main" nei nuovi repo (opzionale)
git config --global init.defaultBranch main

# Vedere la configurazione
git config --list
```

---

## 3. Iniziare: clone e init

```bash
# Scaricare un repo esistente da GitHub
git clone https://github.com/utente/repo.git

# Scaricare e posizionarsi subito su un branch
git clone -b opmodes https://github.com/utente/repo.git

# Creare un nuovo repo nella cartella corrente
git init

# Collegare un repo locale a GitHub
git remote add origin https://github.com/utente/repo.git
```

---

## 4. Il ciclo di lavoro quotidiano

```bash
git status                      # cosa è cambiato?
git add file.java               # aggiungi un file
git add .                       # aggiungi tutto
git commit -m "Messaggio chiaro"
git push origin nome-branch
```

Scorciatoie utili:

```bash
git commit -am "Messaggio"      # add + commit dei file già tracciati
git add -p                      # scegli pezzo per pezzo cosa aggiungere
git commit --amend              # modifica l'ultimo commit (solo se NON ancora pushato)
```

**Buone abitudini per i messaggi di commit**

- Frasi brevi e chiare: `Aggiunto controllo servo nel TeleOp`
- Un commit = una modifica logica
- Evita messaggi tipo `fix`, `prova`, `asdf`

---

## 5. Vedere lo stato e la cronologia

```bash
git status                      # stato dei file
git status -s                   # versione compatta

git log                         # cronologia completa
git log --oneline               # una riga per commit
git log --oneline --graph --all # grafico di tutti i branch

git diff                        # modifiche non ancora in staging
git diff --staged               # modifiche in staging
git diff branch1..branch2       # differenze tra due branch
git diff --stat branch1..branch2 # solo riepilogo dei file cambiati

git show <hash>                 # dettagli di un commit
git blame file.java             # chi ha scritto ogni riga
```

> Il comando più utile per capire a colpo d'occhio la situazione dei branch:
> `git log --oneline --graph --all`

---

## 6. Branch

```bash
git branch                      # elenca i branch locali (* = quello attivo)
git branch -a                   # locali + remoti
git branch -vv                  # con ultimo commit e branch remoto collegato

git branch nuovo                # crea un branch (resti dove sei)
git checkout nuovo              # passa al branch
git checkout -b nuovo           # crea E passa (il più usato)

# Alternativa moderna
git switch nuovo
git switch -c nuovo             # crea e passa

# Creare un branch partendo da un altro
git checkout -b nuovo opmodes

# Rinominare
git branch -m vecchio nuovo

# Eliminare
git branch -d nome              # sicuro: rifiuta se non è stato unito
git branch -D nome              # forzato: elimina comunque
git push origin --delete nome   # elimina anche sul remoto
```

**Backup rapido prima di operazioni rischiose**

```bash
git branch backup-opmodes opmodes
```

---

## 7. Merge

Il merge **porta dentro il branch attuale** le modifiche di un altro branch.

> Regola: ti posizioni sul branch che deve **ricevere** le modifiche, poi lanci `git merge` con il nome di quello da **unire**.

```bash
git checkout master             # destinazione
git pull origin master          # aggiornalo
git merge opmodes               # porta dentro opmodes
git push origin master
```

Opzioni utili:

```bash
git merge nome --no-ff          # crea sempre un commit di merge (cronologia più leggibile)
git merge nome --squash         # unisce tutto in modifiche pronte, senza il commit di merge
git merge --abort               # annulla un merge andato male (prima di concluderlo)
```

Tipi di merge:

- **Fast-forward**: il branch di destinazione non ha commit nuovi, Git sposta solo il puntatore. Nessun commit di merge.
- **Merge commit**: i due branch sono divergenti, Git crea un commit che li unisce.

---

## 8. Risolvere i conflitti

Un conflitto nasce quando due branch modificano le stesse righe. Git si ferma e ti dice quali file sono coinvolti.

```bash
git status                      # mostra i file "both modified"
```

Apri il file e trova i marcatori:

```
<<<<<<< HEAD
codice del branch su cui ti trovi
=======
codice del branch che stai unendo
>>>>>>> testgiroservo
```

Passaggi:

1. Scegli cosa tenere (una delle due versioni, o una combinazione)
2. **Cancella i marcatori** `<<<<<<<`, `=======`, `>>>>>>>`
3. Salva il file
4. Concludi:

```bash
git add file.java
git commit                      # il messaggio di merge è già precompilato
```

Scorciatoie:

```bash
git checkout --ours file.java   # tieni la versione del branch attuale
git checkout --theirs file.java # tieni la versione del branch unito
git merge --abort               # lascia perdere e torna come prima
```

> Dopo aver risolto i conflitti, **compila e testa**: un conflitto risolto male è il modo più comune di perdere modifiche.

---

## 9. Remoti: fetch, pull, push

```bash
git remote -v                   # elenca i remoti

git fetch origin                # scarica le novità SENZA modificare i tuoi file
git pull origin nome-branch     # fetch + merge nel branch attuale
git pull --rebase               # fetch + rebase invece del merge

git push origin nome-branch     # invia i commit
git push -u origin nome-branch  # push + collega il branch locale al remoto
                                # (poi basta "git push" e "git pull")
```

**`fetch` vs `pull`**

- `fetch` ti permette di guardare cosa è cambiato prima di unire.
- `pull` fa tutto in un colpo, ma può generare conflitti subito.

**Pubblicare un branch nuovo**

```bash
git checkout -b autonomus
git push -u origin autonomus
```

**Usare un branch che esiste solo su GitHub**

```bash
git fetch origin
git checkout testgiroservo      # Git lo collega automaticamente a origin/testgiroservo
```

---

## 10. Annullare e recuperare

### Prima del commit

```bash
git restore file.java           # scarta le modifiche a un file (IRREVERSIBILE)
git restore --staged file.java  # toglie un file dallo staging, modifiche mantenute
```

### Dopo il commit (non ancora pushato)

```bash
git reset --soft HEAD~1         # annulla l'ultimo commit, tiene modifiche in staging
git reset HEAD~1                # annulla l'ultimo commit, tiene modifiche non in staging
git reset --hard HEAD~1         # annulla l'ultimo commit E butta le modifiche (PERICOLOSO)
```

### Dopo il push (già condiviso)

```bash
git revert <hash>               # crea un nuovo commit che annulla quello indicato
```

`revert` è il modo sicuro di annullare qualcosa di già pubblicato, perché non riscrive la cronologia.

### Recuperare commit "persi"

```bash
git reflog                      # cronologia di tutti gli spostamenti di HEAD
git checkout -b recupero <hash> # ricrea un branch da un commit trovato nel reflog
```

Il reflog salva quasi tutto per diverse settimane: è la rete di sicurezza di Git.

### Riepilogo rapido

| Situazione | Comando |
|---|---|
| Ho modificato un file e voglio tornare all'originale | `git restore file` |
| Ho fatto `git add` per sbaglio | `git restore --staged file` |
| Ho sbagliato l'ultimo commit (non pushato) | `git commit --amend` o `git reset --soft HEAD~1` |
| Devo annullare un commit già pushato | `git revert <hash>` |
| Ho perso dei commit | `git reflog` |

---

## 11. Stash: mettere da parte il lavoro

Utile quando devi cambiare branch ma hai modifiche non pronte per il commit.

```bash
git stash                       # salva le modifiche e ripulisce la cartella
git stash -u                    # include anche i file nuovi (non tracciati)
git stash list                  # elenca gli stash
git stash pop                   # riapplica l'ultimo stash e lo elimina
git stash apply                 # riapplica ma lo tiene in lista
git stash drop                  # elimina l'ultimo stash
```

Esempio:

```bash
git stash
git checkout testgiroservo
# ...fai quello che serve...
git checkout opmodes
git stash pop
```

---

## 12. Rebase e squash (avanzato)

> Usali solo se capisci cosa fanno. Il rebase **riscrive la cronologia**: non farlo su branch condivisi con altri.

```bash
# Rebase: riapplica i tuoi commit sopra un altro branch
git checkout autonomus
git rebase master

# Se ci sono conflitti: risolvi, poi
git add file.java
git rebase --continue
git rebase --abort              # annulla tutto

# Riordinare / unire gli ultimi 3 commit
git rebase -i HEAD~3

# Dopo un rebase su un branch già pushato serve il force push
git push --force-with-lease     # più sicuro di --force
```

**Merge vs Rebase**

| | Merge | Rebase |
|---|---|---|
| Cronologia | Conserva tutto, con commit di merge | Lineare e pulita |
| Sicurezza | Alta | Riscrive i commit |
| Quando | Branch condivisi, dubbi | Branch personali, prima di unire |

Se non sei sicuro, usa `merge`.

---

## 13. Autenticazione su GitHub

Da agosto 2021 GitHub **non accetta più la password dell'account** per `git push` da terminale. Servono un token o una chiave SSH.

### Opzione A: GitHub CLI (la più semplice)

```bash
gh auth login
```

Scegli GitHub.com → HTTPS → "Login with a web browser".

### Opzione B: Personal Access Token (HTTPS)

1. GitHub → **Settings → Developer settings → Personal access tokens**
2. **Generate new token** con il permesso `repo`
3. Copia subito il token
4. Quando Git chiede la password, incolla il **token** (come username usi il tuo nome utente GitHub, non l'email)

Per salvarlo:

```bash
git config --global credential.helper manager      # Windows
git config --global credential.helper osxkeychain  # Mac
git config --global credential.helper store        # Linux (salva in chiaro)
```

### Opzione C: SSH

```bash
ssh-keygen -t ed25519 -C "tua@email.com"
cat ~/.ssh/id_ed25519.pub       # copia l'output su GitHub → Settings → SSH keys
ssh -T git@github.com           # test della connessione

# Passare un repo esistente da HTTPS a SSH
git remote set-url origin git@github.com:utente/repo.git
```

### Se non funziona

- Username sbagliato (deve essere lo username, non l'email)
- Token scaduto o senza permesso `repo`
- Credenziali vecchie salvate: rimuovi le voci `github.com` da *Gestione credenziali* (Windows) o *Accesso Portachiavi* (Mac)
- Organizzazione con SSO: autorizza il token con "Configure SSO"

---

## 14. Workflow completo: provare due branch uniti

Obiettivo: provare `opmodes` + `testgiroservo` insieme **senza toccare `master`** né i due branch originali.

```bash
# 1. Stato pulito
git status

# 2. Aggiorna le info dal remoto
git fetch origin

# 3. Aggiorna opmodes
git checkout opmodes
git pull origin opmodes

# 4. Crea un branch di prova temporaneo
git checkout -b test-opmodes-giroservo

# 5. Unisci testgiroservo nel branch di prova
git merge origin/testgiroservo

# 6. Risolvi eventuali conflitti, compila e prova il codice
```

**Se funziona** → porta tutto su `master`:

```bash
git checkout master
git pull origin master
git merge test-opmodes-giroservo
git push origin master
```

**Se non funziona** → butta il branch di prova:

```bash
git checkout opmodes
git branch -D test-opmodes-giroservo
```

I due branch originali non sono mai stati modificati.

> Se correggi dei bug mentre provi nel branch unito, quelle correzioni esistono solo lì. Portale su `master` da quel branch oppure riapplicale sui branch originali.

---

## 15. Cheat sheet veloce

### Quotidiano

```bash
git status
git add .
git commit -m "messaggio"
git pull
git push
```

### Branch

```bash
git branch                  # elenca
git checkout -b nome        # crea e passa
git checkout nome           # passa
git branch -d nome          # elimina
```

### Merge

```bash
git checkout destinazione
git merge sorgente
git merge --abort           # annulla
```

### Vedere cosa succede

```bash
git log --oneline --graph --all
git diff
git diff --staged
git branch -vv
```

### Rimedi

```bash
git restore file            # scarta modifiche al file
git restore --staged file   # toglie dallo staging
git reset --soft HEAD~1     # annulla ultimo commit, tiene il lavoro
git revert <hash>           # annulla commit già pushato
git reflog                  # ritrova commit persi
git stash / git stash pop   # metti da parte / riprendi
```

### Comandi da usare con attenzione

| Comando | Rischio |
|---|---|
| `git reset --hard` | Cancella le modifiche non committate |
| `git restore file` | Scarta le modifiche al file, senza recupero |
| `git branch -D` | Elimina un branch anche non unito |
| `git push --force` | Può sovrascrivere il lavoro di altri sul remoto |
| `git rebase` | Riscrive la cronologia |
| `git clean -fd` | Cancella i file non tracciati |

---

## Consigli finali

- Fai **commit piccoli e frequenti**, con messaggi chiari.
- Prima di un merge o di un'operazione rischiosa: `git status` e, se serve, un branch di backup.
- Prima di iniziare a lavorare: `git pull`. Prima di chiudere: `git push`.
- Tieni `master` pulito: lavora sui branch, unisci solo quando è testato.
- Nel dubbio, `git log --oneline --graph --all` ti mostra dove sei.
