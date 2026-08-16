# Deep Packet Inspection System

A Java-based **offline network packet analyzer and Deep Packet Inspection (DPI) engine** that reads classic PCAP files, parses Ethernet/IPv4/TCP/UDP traffic, reconstructs network flows, and classifies application traffic using TLS SNI, HTTP Host, DNS queries, and port-based heuristics.

> **Scope:** This project analyzes packet captures offline. It does not perform live packet capture.

---

## ✨ Highlights

- 📦 Reads standard `.pcap` capture files without native `libpcap` dependencies
- 🔎 Parses Ethernet and IPv4 packet headers
- 🌐 Extracts TCP/UDP endpoints and payload information
- 🔗 Tracks flows using a **Five-Tuple**: source IP, destination IP, source port, destination port, and protocol
- 🧠 Performs application classification using:
  - TLS ClientHello / SNI
  - HTTP `Host` headers
  - DNS query names
  - Well-known port heuristics
- 📊 Maintains connection statistics such as packet and byte counts
- 🧩 Uses a modular Java/Maven project structure
- 💻 Runs on systems with Java 11 or newer

---

## 🏗️ Architecture

```text
                       PCAP File
                          │
                          ▼
                  ┌───────────────┐
                  │  PcapReader  │
                  └───────┬───────┘
                          │ RawPacket
                          ▼
                  ┌───────────────┐
                  │ PacketParser │
                  └───────┬───────┘
                          │ ParsedPacket
                          ▼
                  ┌───────────────┐
                  │   DpiEngine  │
                  └───────┬───────┘
                          │
              ┌───────────┼───────────┐
              ▼           ▼           ▼
          TLS SNI     HTTP Host    DNS Query
              │           │           │
              └───────────┼───────────┘
                          ▼
                  ┌───────────────┐
                  │ AppType / DPI │
                  │ Classification│
                  └───────┬───────┘
                          ▼
                  ConnectionTracker
                          │
                          ▼
                    Flow Summary
```

---

## 📁 Project Structure

```text
Deep-Packet-Inspection-System/
├── pom.xml
├── README.md
├── .gitignore
│
└── src/
    └── main/
        └── java/
            └── com/
                └── packetanalyzer/
                    ├── Main.java
                    │
                    ├── model/
                    │   ├── AppType.java
                    │   ├── Connection.java
                    │   ├── FiveTuple.java
                    │   ├── ParsedPacket.java
                    │   └── RawPacket.java
                    │
                    ├── reader/
                    │   └── PcapReader.java
                    │
                    ├── parser/
                    │   └── PacketParser.java
                    │
                    └── dpi/
                        ├── ConnectionTracker.java
                        ├── DpiEngine.java
                        └── SNIExtractor.java
```

Generated build files such as `target/`, compiled `.class` files, and JAR artifacts are intentionally excluded from Git.

---

## 🛠️ Tech Stack

| Technology           | Usage                        |
| -------------------- | ---------------------------- |
| **Java 11+**         | Core implementation          |
| **Maven**            | Project/build management     |
| **Java NIO**         | Binary packet/header parsing |
| **Java Collections** | Flow tracking and statistics |
| **PCAP**             | Offline packet-capture input |

No third-party Java runtime libraries are required by the application.

---

## 🔍 How DPI Classification Works

The analyzer uses a layered approach rather than relying only on port numbers.

### 1. TLS SNI

For TCP traffic that looks like a TLS ClientHello, the analyzer attempts to extract the Server Name Indication (SNI).

Example:

```text
SNI: www.youtube.com
→ Application: YouTube
```

### 2. HTTP Host

For HTTP requests, the analyzer checks the `Host` header.

```text
Host: github.com
→ Application: GitHub
```

### 3. DNS Queries

DNS query names can be used to identify the requested domain.

```text
Query: api.whatsapp.com
→ Application: DNS
```

### 4. Port Heuristics

When application-layer information is unavailable, common ports provide a fallback classification.

| Port | Classification     |
| ---: | ------------------ |
|   53 | DNS                |
|   80 | HTTP               |
|  443 | HTTPS              |
|  853 | TLS / DNS-over-TLS |

---

## 🌐 Supported Traffic / Application Signatures

The current `AppType` classifier includes signatures for commonly encountered services including:

- Google
- YouTube
- Facebook / Meta
- Instagram
- WhatsApp
- Twitter / X
- Netflix
- Amazon / AWS
- Microsoft
- Apple
- Telegram
- TikTok
- Spotify
- Zoom
- Discord
- GitHub
- Cloudflare
- Generic HTTP / HTTPS / TLS / DNS

These are **heuristic classifications**, not guaranteed identification. Encrypted traffic, protocol changes, missing SNI, packet fragmentation, or unsupported protocols can prevent accurate classification.

### Example policy action

The current `DpiEngine` also demonstrates a simple policy layer: once a flow has been classified as **YouTube** or **Facebook**, the tracker can mark that connection as `DROP`. This is included as an example of how DPI results can feed a policy decision; it is not a production-grade network firewall.

---

## ⚙️ Requirements

- **Java 11 or newer**
- **Apache Maven 3.8+** recommended
- A classic `.pcap` capture file for analysis

Check your environment:

```bash
java -version
mvn -version
```

---

## 🚀 Getting Started

### 1. Clone the repository

Replace the placeholder with your own GitHub repository URL:

```bash
git clone https://github.com/Hritikmune02/Deep_Packet_Inspection_System.git
cd Deep-Packet-Inspection-System
```

### 2. Build the project

```bash
mvn clean package
```

The executable JAR will be generated under:

```text
target/deep-packet-inspection-system-1.0.0.jar
```

### 3. Run the analyzer

```bash
java -jar target/deep-packet-inspection-system-1.0.0.jar path/to/capture.pcap
```

### 4. Limit the number of packets displayed

```bash
java -jar target/deep-packet-inspection-system-1.0.0.jar path/to/capture.pcap 20
```

### 5. Enable DPI and flow tracking

```bash
java -jar target/deep-packet-inspection-system-1.0.0.jar path/to/capture.pcap 0 --dpi
```

`0` means no packet-count limit.

---

## 📋 Example Output

```text
====================================
     Packet Analyzer v1.0 (Java)
====================================

--- Reading packets ---

========== Packet #1 ==========

[Ethernet]
  Source MAC:      xx:xx:xx:xx:xx:xx
  Destination MAC: xx:xx:xx:xx:xx:xx
  EtherType:       0x0800 (IPv4)

[IPv4]
  Source IP:       192.168.x.x
  Destination IP:  142.x.x.x
  Protocol:        TCP
  TTL:             64

[TCP]
  Source Port:     52xxx
  Destination Port: 443

  [DPI] Action: FORWARD

====================================
Summary:
  Total packets read:  1
  Parse errors:        0
====================================
```

Actual output depends on the supplied PCAP capture.

---

## 🧩 Core Components

### `PcapReader`

Reads classic PCAP global and packet headers, handles byte order, and exposes packet records to the parser.

### `PacketParser`

Parses Ethernet, IPv4, TCP, and UDP headers and exposes normalized packet information to the rest of the application.

### `FiveTuple`

Provides a flow identifier based on:

```text
Source IP
Destination IP
Source Port
Destination Port
Protocol
```

It also supports reverse-flow lookup for bidirectional connections.

### `ConnectionTracker`

Maintains active connections and records packet/byte counters, classification state, timestamps, and connection lifecycle information.

### `SNIExtractor`

Contains lightweight extraction logic for TLS SNI, HTTP Host headers, and DNS query names.

### `DpiEngine`

Combines packet parsing, flow tracking, application signatures, and port heuristics to classify traffic.

### `Main`

Provides the command-line interface and prints packet-level and DPI summaries.

---

## 🔐 Security & Privacy

Packet captures can contain sensitive information such as:

- IP addresses
- MAC addresses
- DNS queries
- Hostnames
- Application metadata
- Potentially unencrypted payload data

For this reason, **real PCAP captures and generated analysis reports are excluded from Git by default** through `.gitignore`.

If a sample capture is required for demonstration, use a sanitized or intentionally public training capture rather than uploading personal network traffic.

---

## ⚠️ Current Limitations

- Focused on classic PCAP rather than PCAPNG
- IPv4 parsing is supported; IPv6 is not currently parsed by the main parser
- Offline analysis only
- DPI uses heuristic/signature-based identification
- Fragmented application-layer data may not be fully reconstructed before inspection
- Encrypted traffic may expose limited metadata depending on protocol/version
- This is an analysis tool, not a production network enforcement gateway

---

## 🔮 Future Improvements

- [ ] IPv6 packet parsing
- [ ] PCAPNG support
- [ ] TCP stream reassembly
- [ ] Fragment-aware DPI
- [ ] More application signatures
- [ ] JSON/CSV reporting
- [ ] Interactive CLI options
- [ ] GUI-based traffic visualization
- [ ] Live capture support through a dedicated capture layer
- [ ] Automated unit and integration tests

---

## 🧪 Development Notes

The repository intentionally keeps **source code as the source of truth**. Generated JAR files and Maven `target/` output are not committed.

To perform a clean local build:

```bash
mvn clean package
```

To clean generated files:

```bash
mvn clean
```

---

## 📌 Repository Hygiene

Before committing changes, check:

```bash
git status
git diff --check
```

Then commit the source:

```bash
git add .
git commit -m "Initial commit: deep packet inspection system"
git push -u origin main
```

---

## 📄 License / Provenance

The supplied source archive did not contain a license file. Before publishing this code publicly or representing it as original work, verify the licensing/permission status of the source you obtained it from and preserve any required attribution.

If you have permission to redistribute or have independently rewritten the implementation, add the appropriate `LICENSE` file to this repository.
