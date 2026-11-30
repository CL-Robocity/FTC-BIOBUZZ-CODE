# Codice robot FTC

Codice del robot per la stagione FTC di quest'anno.
Il progetto usa l'odometria **goBILDA Pinpoint** per la localizzazione e una trasmissione **mecanum** a 4 motori.

> Prima di modificare qualsiasi cosa leggi **[RULES.md](RULES.md)**: contiene le regole del team (changelog, commenti, branch).
> Ogni modifica va registrata in **[CHANGELOG.md](CHANGELOG.md)**.

## Indice

1. [Struttura del progetto](#1-struttura-del-progetto)
2. [Package `autonomus`](#2-package-autonomus)
3. [Package `Movmts`](#3-package-movmts)
4. [Package `RobotHardware`](#4-package-robothardware)
5. [Package `Shoot`](#5-package-shoot)
6. [Mappatura controller](#6-mappatura-controller)
7. [Valori da calibrare a robot finito](#7-valori-da-calibrare-a-robot-finito)

---

## 1. Struttura del progetto

```
org.firstinspires.ftc.teamcode
├── autonomus/            da completare
├── Movmts/               movimento manuale (teleop)
│   └── StandardMvmnt.java
├── RobotHardware/        hardware del robot
│   └── RobotHardware.java
└── Shoot/                allineamento della torretta
└── Allignshoot.java
```

File importanti (segnalarli sempre nel changelog quando vengono modificati): `RobotHardware.java`, `StandardMvmnt.java`.

---

## 2. Package `autonomus`

*Da completare.*

---

## 3. Package `Movmts`

### `StandardMvmnt.java`
Movimento manuale mecanum da gamepad.

| Funzione | Descrizione |
|---|---|
| `move()` | Legge stick e bumper, applica le zone morte, calcola le potenze e le assegna ai 4 motori moltiplicate per la velocità corrente. |
| `speedControl(left_bumper, left_trigger)` | Gestisce la velocità: bumper sinistro = massima (1), grilletto sinistro = frenata proporzionale, altrimenti velocità standard `SPEED`. |
| `MotorOut(lX, lY, rX)` | Calcola le potenze dei 4 motori (avanti/laterale/rotazione) normalizzandole in modo che nessuna superi 1. |

---

## 4. Package `RobotHardware`

### `RobotHardware.java`
Dichiara e inizializza l'hardware del robot.

| Funzione | Descrizione |
|---|---|
| `init(hwmp, telemetry)` | Configura il Pinpoint (risoluzione, offset, direzioni encoder, reset IMU con robot fermo e attesa fino a 3 s dello stato `READY`), poi recupera i 4 motori di movimento, imposta direzioni, modalità `RUN_WITHOUT_ENCODER` e freno a potenza zero. |

Hardware dichiarato: `lfD`, `lbD`, `rfD`, `rbD` (motori di movimento) e `pinpoint`.

> Durante `init` il robot **deve rimanere fermo**: l'IMU del Pinpoint si calibra in quel momento.

---
## 5. Package `Shoot`

### `Allignshoot.java`

Orienta la torretta tramite servo per compensare la rotazione del robot, usando i dati del Pinpoint.

| Funzione | Descrizione |
|---|---|
| `Allignshoot(robotHardware)` | Costruttore che salva il riferimento a `RobotHardware`. |
| `updatePose()` | Legge la posa dal Pinpoint e salva `x` e `y` in mm e l'angolo `h` in gradi. |
| `currentangle(servoactualposition)` | *Da completare.* |
| `closestEquivalent(target, current)` | Porta `target` all'angolo equivalente entro 180° da `current`, poi applica una correzione di 360° se supera `TURRET_LIMIT_DEG` in positivo o in negativo. |
| `turnservo(telemetry)` | Aggiorna la posa, calcola l'angolo torretta da `-h`, lo converte in posizione servo limitata tra 0 e 1, la assegna a `turretservo` e invia i dati alla telemetria. |

Hardware usato: `pinpoint` e `turretservo`.

Costanti del campo: `FIELD_DIMENSION_X` e `FIELD_DIMENSION_Y` valgono `3660` mm (366 cm x 366 cm).

> Configurazione di `turretservo` in `RobotHardware.java`: Da completare.

> Verifica al banco: con la torretta fisicamente dritta all'avvio e il robot fermo, `turretAngle` deve restare a `0` e `pos` a `0.5`.

---

## 6. Mappatura controller

*Da completare.* La mappatura definitiva verrà fissata a robot finito (vedi anche [sezione 6](#6-valori-da-calibrare-a-robot-finito)). Quando un comando viene assegnato o cambiato, aggiornare questa tabella e il manuale tecnico sull'app.

### Gamepad 1 – Guida

| Comando | Funzione | Stato |
|---|---|---|
| Stick sinistro | Movimento (avanti/indietro e laterale) | Implementato |
| Stick destro (asse X) | Rotazione | Implementato |
| Bumper sinistro (L1) | Velocità massima | Implementato |
| Grilletto sinistro (L2) | Frenata proporzionale | Implementato |
| *da definire* | *da definire* | Da completare |

### Gamepad 2 – Meccanismi

| Comando | Funzione | Stato |
|---|---|---|
| *da definire* | *da definire* | Da completare |

---

## 7. Valori da calibrare a robot finito

Questi valori vanno **tarati sul robot finito**. Una volta definitivi vanno riportati anche nel **manuale tecnico sull'app** (vedi RULES.md, sezione 4).

| Valore | File | Stato attuale | Note |
|---|---|---|---|
| Offset Pinpoint | `RobotHardware.java` | -102.5 mm / -57.5 mm | Da verificare dopo il montaggio. |
| Direzioni encoder Pinpoint | `RobotHardware.java` | forward `FORWARD`, strafe `REVERSED` | Da verificare dopo il montaggio. |
| Direzioni motori di movimento | `RobotHardware.java` | `lf`, `lb` `REVERSE`; `rf`, `rb` `FORWARD` | Verificare con il robot montato. |
| `SPEED` | `StandardMvmnt.java` | `0.5` | Velocità standard del teleop. |
| Zone morte stick | `StandardMvmnt.java` | sx `0.4`, dx `0.2` | Mappatura controller da rivedere con i piloti. Verificare anche il segno di `lY` (nel gamepad FTC lo stick in avanti dà valori negativi). |
| `SERVO_RANGE_DEG` | `Allignshoot.java` | `300` | Escursione del servo in gradi. Da adattare al servo usato. |
| `SERVO_CENTER` | `Allignshoot.java` | `0.5` | Posizione con torretta dritta. Verificare al banco. |
| `GEAR_RATIO` | `Allignshoot.java` | `0.625` | Valore di test, da aggiustare dopo la prova di montaggio dei componenti REV. Il commento nel codice cita anche `1:2`, diverso dal valore impostato. |
| `TURRET_LIMIT_DEG` | `Allignshoot.java` | `230` | Limite di rotazione della torretta in gradi. |

> Promemoria: inserire `SERVO_RANGE_DEG`, `SERVO_CENTER`, `GEAR_RATIO` e `TURRET_LIMIT_DEG` anche nel manuale tecnico sull'app.