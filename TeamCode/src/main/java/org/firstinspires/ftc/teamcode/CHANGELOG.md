# Changelog

Registro delle modifiche al codice e alla documentazione del progetto, nel formato descritto in [RULES.md](RULES.md).

---

## 22/11/2026

### Creazione RULES.md – aggiunta
**NUOVO FILE: `RULES.md`**

Creato il file con le regole di sviluppo del team: formato del changelog, commenti nel codice, aggiornamento del README, valori da calibrare a robot finito (da segnalare anche nel manuale tecnico sull'app), formattazione dei file Markdown e gestione delle branch (`master` e branch separate per il codice dubbio).

Firma: ZENO

### Scrittura README.md – aggiunta

Scritto il `README.md`, che era vuoto: struttura del progetto, descrizione di classi e funzioni dei package `Movmts` e `RobotHardware`, e tabella dei valori da calibrare a robot finito (offset e direzioni del Pinpoint, direzioni dei motori, velocità standard e zone morte degli stick). La sezione del package `autonomus` è lasciata come "da completare", perché la sua documentazione verrà aggiunta quando il codice sarà implementato.

Firma: ZENO

### Aggiunta mappatura controller al README.md – aggiunta

Aggiunta al `README.md` la sezione "Mappatura controller", da completare, con le tabelle per Gamepad 1 (guida) e Gamepad 2 (meccanismi). Nel Gamepad 1 sono già riportati i comandi presenti in `StandardMvmnt.java`.

Firma: ZENO

## 25/11/2026

### Aggiunta classe Robot.java - aggiunta

Richiama l'inizializzazione dei vari programmi tutto in un programma

Firma: MARCHETTTO

### Aggiunta classe Vision.java - aggiunta

Copiato file del vision per la limelight

Firma: MARCHETTO

### Aggiunta classe MainTeleOp.java - aggiunta

richiama solo a robot --> robot c'ha all'interno richiami di 3 classi:
1. Hardware
2. Vision
3. StandardMvmnt

Firma: MARCHETTO


### Aggiunto file  "alignshoot e opmode testurnservo" - aggiunta
Aggiunto il file con un primo prototipo FUNZIONANTE per tenere allineata un aletta di pollo con la rotazione del robot
poche funzioni ma tutte fatte a mano, il codice è ancora disordinato ma funziona, poi è da aggiornare con il nuovo file rotoc che richiama tutte le classi ma prima bisogna fare il merge con la branch di marketo
adesso aggiorno anche il readme

Firma: ZENO

### Merge delle branch opmodes e testservogira in unica branch test-opmodes-giroservo
Le ho solamente unite e corretto i vari errori di sintassi che si erano formati col merge, ho anche messo tutto dentro robot così da avere un programma pulito e ordinato