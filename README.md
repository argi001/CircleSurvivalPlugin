# Minecraft 100 Spieler im Kreis

## 📌 Projektbeschreibung

**Minecraft 100 Spieler im Kreis** ist ein kompetitives Multiplayer-Minigame-Plugin für **PaperMC / Spigot**, das speziell für **sehr große Spielerzahlen (100+)** entwickelt wird.

Alle Spieler müssen sich dauerhaft **innerhalb eines definierten Kreises** aufhalten.  
Spieler, die den Kreis verlassen oder an Challenges scheitern, werden **eliminiert**.

Das Plugin ist für **Live-Events, Streams und Community-Aktionen** konzipiert und legt besonderen Wert auf **Performance**, **saubere Architektur** und **Erweiterbarkeit**.

---

## 🎯 Grundidee & Gameplay

- Alle Spieler starten **innerhalb eines Kreises**
- Der Kreis definiert die **legale Spielzone**
- Verlässt ein Spieler den Kreis → **Eliminierung**
- Das Spiel wird vom Admin kontrolliert gestartet
- Ziel: **Überleben als letzter Spieler oder letztes Team**

Zusätzlich existiert eine **Pre-Launch-Phase**, in der Spieler beitreten, eingeladen oder priorisiert werden können.

---

## 🚪 Join- & Pre-Launch-System

Das Plugin besitzt einen **erweiterten Join-Mechanismus**, der speziell für Event- und Stream-Setups entwickelt wurde.

### Pre-Launch-Phase

Bevor das eigentliche Spiel startet:

- Spieler können den Server betreten, befinden sich jedoch in einem **Warteraum**
- Kein Gameplay-Vorteil durch frühes Beitreten
- Zeit für:
    - Team-Zuordnung
    - Twitch-Verknüpfung
    - Admin-Vorbereitung

---

### Priorisierter Join (z. B. für Subs)

Der Admin kann **Join-Prioritäten** definieren, z. B.:

- Twitch-Subscriber eines bestimmten Channels
- Eingeladene Spieler
- Whitelisted Gruppen
- Normale Spieler (Fallback)

Beispiele:
- Subs dürfen **früher joinen** und sichern sich einen Platz
- Bestimmte Rollen erhalten garantierten Zugang bei limitierten Slots
- Join-Reihenfolge ist **konfigurierbar und dynamisch**

---

### Einladungssystem

- Admins können Spieler **gezielt einladen**
- Eingeladene Spieler:
    - Umgehen Join-Beschränkungen
    - Erhalten garantierten Zugang
- Ideal für:
    - Creator
    - Moderatoren
    - besondere Gäste

---

## 🎥 Twitch-Integration (Pre-Launch)

Spieler können ihren **Minecraft-Account mit Twitch verknüpfen**, bevor das Spiel startet.

### Funktionen

- Twitch-Name wird:
    - im Chat angezeigt
    - optional als Teil des Player-Namens dargestellt
- Visuelle Erkennung von:
    - Streamern
    - Subs
    - besonderen Rollen
- Verbindung erfolgt **nur in der Pre-Launch-Phase**

### Ziele

- Höhere Zuschauerbindung
- Klare Identifikation von Streamern & Subs
- Optimal für Live-Events und Community-Games

Die Twitch-Integration ist **optional**, modular aufgebaut und beeinflusst das Core-Gameplay nicht.

---

## 🧪 Beispiele für Challenges

- **Opfer-Challenge**  
  Spieler werden in Reihen oder Teams eingeteilt.  
  Opfert sich niemand, wird die komplette Gruppe eliminiert.

- **Mob-Pressure**  
  Zombies oder andere Mobs werden gezielt gespawnt, um Spieler aus dem Kreis zu treiben.

- **Bewegungs- oder Reaktions-Challenges**  
  Spieler müssen innerhalb eines Zeitfensters reagieren oder Aktionen ausführen.

Alle Challenges sind **modular** und unabhängig vom Join- oder Twitch-System.

---

## 🧱 Technologiestack

### Core

- **Java 17+**
- **PaperMC**
- **Spigot API**
- **Adventure API**

### Integration & Permissions

- **LuckPerms** – Rechte & Rollen
- Optional: Twitch API (Pre-Launch-Phase)

---

## 🎨 UI & Custom Content

### ItemsAdder

Das Plugin nutzt **ItemsAdder** für:

- **Custom Menüs (GUIs)**
    - Admin-Panels
    - Join- & Status-Menüs
- **Custom Items**
    - Challenge-Trigger
    - Admin-Tools
- **Textured Inventories**
    - Einheitliches UI ohne Bukkit-Standardoptik

---

## 🧠 Architektur & Performance-Ansatz

### Performance-Strategien

- Keine Tasks pro Spieler
- Zentrale Tick-Controller
- Distanzchecks ohne `sqrt`
- Batch-Verarbeitung
- Asynchrone Vorbereitung (z. B. Join-Checks)
- Kein unnötiges Entity-Spawning

**Ziel:** stabile **20 TPS bei 100–150 Spielern**

---

## 🛠️ Admin-Features

- ItemsAdder-Admin-GUI
- Start / Stop des Spiels
- Join-Prioritäten verwalten
- Einladungen vergeben
- Challenges starten
- Live-Status & Debug-Ansichten

---

## 📦 Voraussetzungen

- **PaperMC**
- **Java 17+**
- **ItemsAdder**
- **LuckPerms**
- (Optional) Twitch API Credentials

---

## 🚀 Projektziele

- Event- & Stream-tauglich
- Skalierbar für große Communities
- Saubere Trennung von:
    - Core
    - Join-Logik
    - UI
    - Integrationen
- Einfach erweiterbar ohne Refactoring

---

## 🧩 Erweiterbarkeit

- Neue Challenge → neue Klasse
- Neue Join-Regel → neues Join-Modul
- Neue Integration → kein Core-Umbau

Das Plugin versteht sich als **Event-Framework**, nicht nur als einzelnes Minigame.

---

## 📄 Lizenz

Dieses Projekt ist aktuell **privat / in Entwicklung**.  
Lizenzinformationen folgen.
