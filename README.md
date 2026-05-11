# TP Réseaux – L3 EMIT  –  Programmation réseaux

## Structure du projet

```
tp_reseau/
├── TP1/   (C++) Multicast – traduction de exo1.pdf
├── TP2/   (Java) E/S clavier, copie fichiers, sockets TCP
├── TP3/   (Java) Chat TCP multi-clients, UDP
└── TP4/   (Java) InetAddress, PingServer/Client, Proxy
```

---

## TP1 – Multicast (C++)

| Fichier | Rôle |
|---------|------|
| `MulticastReceiver.cpp` | Récepteur multicast (classe D) |
| `MulticastSender.cpp`   | Émetteur multicast |
| `Makefile`              | Compilation |

```bash
# Compilation
make

# Exécution (adresse multicast classe D : 224.0.0.0 – 239.255.255.255)
./MulticastReceiver 239.0.0.1 5000   # Récepteur (lancer en premier)
./MulticastSender   239.0.0.1 5000   # Émetteur
```

---

## TP2 – Java I/O + TCP

| Fichier | Exercice |
|---------|---------|
| `Ex1a_KeyboardReader.java` | 1a – Lecture clavier, arrêt sur "stop" |
| `Ex1b_FileCopy.java`       | 1b – Copie fichier avec PrintStream |
| `Ex2b_ProcessA/B.java`     | 2b – TCP même machine |
| `Ex2c_ProcessA/B.java`     | 2c – TCP machines différentes |
| `Ex2e_ProcessA/B.java`     | 2e – TCP arrêt décidé par B (2 threads) |

```bash
# Compilation
javac *.java

# Ex1a
java Ex1a_KeyboardReader

# Ex1b
java Ex1b_FileCopy

# Ex2b (même machine) – 2 terminaux
java Ex2b_ProcessB          # terminal 1 (en premier)
java Ex2b_ProcessA          # terminal 2

# Ex2c (machines différentes)
java Ex2c_ProcessB                    # machine B
java Ex2c_ProcessA <ip_de_B>          # machine A

# Ex2e (arrêt par B, 2 threads)
java Ex2e_ProcessB          # terminal 1
java Ex2e_ProcessA          # terminal 2
```

### Protocoles de terminaison

**Question 2a** – A tape "stop" :
1. A envoie "stop" à B → A ferme sa socket (FIN actif, TCP CLOSE_WAIT → TIME_WAIT).
2. B détecte EOF (readLine() retourne null) → B ferme sa socket (FIN passif).

**Question 2d** – B tape "stop" :
1. Thread-clavier de B lit "stop" → B ferme clientSocket (FIN actif).
2. Thread-réception de A détecte EOF → A appelle System.exit() (FIN passif).

---

## TP3 – Chat TCP + UDP

| Fichier | Rôle |
|---------|------|
| `ChatServer.java` | Serveur TCP multi-clients, diffusion |
| `ChatClient.java` | Client TCP |
| `UDPServer.java`  | Serveur UDP port 9876 |
| `UDPClient.java`  | Client UDP |

```bash
# Chat TCP
java ChatServer                        # serveur
java ChatClient                        # client (localhost)
java ChatClient 192.168.1.10           # client (IP distante)

# UDP
java UDPServer
java UDPClient [ip_serveur]
```

**Question 3.1a** – Synchronisation :
Les threads serveur partagent une `CopyOnWriteArrayList<PrintWriter>` (thread-safe).
La diffusion (`broadcast`) itère la liste sans verrou supplémentaire.

**Question 3.1c** – Départ d'un client :
Le bloc `finally` du `ClientHandler` retire le `PrintWriter` de la liste et ferme la socket. Les autres clients continuent normalement.

---

## TP4 – InetAddress / PingServer / Proxy

| Fichier | Exercice |
|---------|---------|
| `TP4_1_InetAddressApp.java`      | 1 – Résolution de noms |
| `TP4_2_PingServer.java`          | 2 – Serveur ping (heure locale) |
| `TP4_2a_PingClient.java`         | 2a – Client ping (une machine) |
| `TP4_2b_PingClientMultiple.java` | 2b – Client ping (25 machines en //)|
| `TP4_3_PingServerContinuous.java`| 3 – Serveur envoi continu |
| `TP4_3_PingClientContinuous.java`| 3 – Client arrêt à sa propre initiative |
| `TP4_4_ProxyServer.java`         | 4 – Serveur proxy (port 1026) |
| `TP4_4_ProxyClient.java`         | 4 – Client proxy |

```bash
# Ex1
java TP4_1_InetAddressApp

# Ex2a
java TP4_2_PingServer
java TP4_2a_PingClient

# Ex2b
java TP4_2_PingServer
java TP4_2b_PingClientMultiple

# Ex3
java TP4_3_PingServerContinuous
java TP4_3_PingClientContinuous [ip]

# Ex4 – Proxy  (requiert un PingServer sur les machines cibles)
java TP4_4_ProxyServer
java TP4_4_ProxyClient [ip_proxy]
# Dans le client : CHECK 192.168.1.10
```

**Question 4a** – Raisons de l'architecture proxy :
1. **Sécurité / firewall** : seul le proxy est exposé à l'extérieur.
2. **NAT** : les machines internes n'ont pas d'IP routable publiquement.
3. **Cache** : le proxy peut mémoriser les dernières réponses.
4. **Contrôle centralisé** : journalisation, filtrage, politique d'accès.
5. **Réduction du trafic** : un seul flux sortant pour N clients internes.

**Question 4b** – Protocole :
```
Client → Proxy : CHECK <adresse_ip>
Proxy  → Client: ACTIVE: <ip> → <message_serveur>
                 INACTIVE: <ip>
                 ERROR: <raison>
```

---

## Prérequis

| Outil | Version |
|-------|---------|
| Java  | ≥ 11    |
| g++   | ≥ C++11 |
| Linux/macOS | (sockets POSIX pour TP1) |

> **GitHub** : pensez à pusher ce répertoire sur un dépôt GitHub comme demandé dans le sujet.
