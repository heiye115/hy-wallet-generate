# HY Web3 Wallet Generator

A Java-based multi-chain (BTC, ETH, TRON, Solana) wallet generation and validation tool.
Supports **high-strength random number generation**, **batch generation**, and recovery via **12-word mnemonic phrases (BIP39)**. It also outputs strict validation reports (including Ethereum EIP-55 checksum, address, and private key format checks).

The console interface is **English by default** and also supports **Simplified Chinese (简体中文)** — select your preferred language at startup.

> 中文文档请见 [README_CN.md](README_CN.md)

---

## 1. Introduction

- **Name**: HY Web3 Wallet Generator (hy-wallet-generate)
- **Core Features**:
  - **Multi-Chain Support**: One-click generation of BTC (Legacy/SegWit), ETH, SOL, and TRON addresses and private keys.
  - **Batch Generation**: Supports generating a specified number of wallets in batch, suitable for development testing or large-scale address generation.
  - **Mnemonic Recovery**: Supports importing BIP39 standard 12-word mnemonics to deterministically derive all chain addresses.
  - **Security Validation**: Built-in `Validator` module performs strict checks (regex, checksum, length, etc.) on every generated address and private key to ensure usability.
  - **Multilingual UI**: English by default, with full Simplified Chinese support — one key press at startup.
- **Technical Highlights**:
  - **True Random Source**: Uses `java.security.SecureRandom` under the hood to ensure private key entropy security.
  - **Standard Compliance**:
    - **BTC**: BIP32/BIP44/BIP84 (P2PKH & Bech32)
    - **ETH**: BIP44 (m/44'/60'...) + EIP-55 Mixed-case Checksum
    - **SOL**: SLIP-0010 (Ed25519 Hardened)
    - **TRON**: Keccak-256 + Double SHA256 Checksum
- **Tech Stack**: JDK 21, Maven, bitcoinj, web3j, BouncyCastle

---

## 2. Usage

### 2.1 Prerequisites

1. **JDK 21+**: Ensure `java -version` outputs 21 or higher.
2. **Maven 3.6+**: Ensure `mvn -version` is available.
3. **Build Project**:
   ```bash
   mvn -q -DskipTests package
   ```
   After building, the executable file will be located at `target/hy-wallet-generate.jar`.

### 2.2 Running the Tool

```bash
java -jar target/hy-wallet-generate.jar
```

**Language Selection** (shown at startup, English by default):
```
================ HY Web3 Wallet Generator =================
Please select language:
1. English
2. 中文
Enter your choice (1/2):
```
You can enter the number or the language name (`en`/`english`, `zh`/`中文`).

**Interactive Menu**:
1. **Generate 1 Wallet**: Prints mnemonic, chain addresses/private keys, and the **validation report** directly to the screen.
2. **Batch Generate Wallets**: Input quantity (e.g., 100) to quickly generate in batch. The validation report is skipped in batch mode to keep the output compact.
3. **Generate from Mnemonic**: Input existing 12 mnemonic words (space-separated) to recover corresponding multi-chain addresses.
4. **Derive Wallet at Specific Index**: Input mnemonic and address index (e.g., 1, 2...) to derive child wallets.
5. **Exit**: Quit the program. You may also type the exit word of the current language.

### 2.3 Non-Interactive Mode (Developers / Automation)

Passing arguments skips the interactive menu. Run `--help` for the full reference:

```bash
java -jar target/hy-wallet-generate.jar --help
java -jar target/hy-wallet-generate.jar --version
```

Generate one tradable ETH address:

```bash
java -jar target/hy-wallet-generate.jar generate --chains eth --format json
```

Export 10 BTC/ETH wallets to CSV:

```bash
java -jar target/hy-wallet-generate.jar generate --count 10 --chains btc,eth --format csv --output wallets.csv
```

Derive an index from an existing mnemonic:

```bash
java -jar target/hy-wallet-generate.jar derive --chains sol --index 1 --mnemonic-file mnemonic.txt
```

Common options:

| Option | Description |
| :--- | :--- |
| `--lang en\|zh` | Output language; English by default |
| `--count <positive integer>` | Wallet count for generate; default 1 |
| `--chains all\|btc\|btc-legacy\|btc-segwit\|eth\|sol\|tron` | Select chains; `btc` expands to Legacy and SegWit |
| `--format text\|json\|csv` | Output format; default is `text` |
| `--output <file>` | Write to file; stdout when omitted |
| `--mask` | Redact mnemonic and private keys |
| `--mnemonic "<12 words>"` | Mnemonic for derive |
| `--mnemonic-file <file>` | Read a mnemonic from a UTF-8 file |
| `--index <non-negative integer>` | Address index for derive; default 0 |

Security notes:

- The tool does not access the network; use an offline machine for real assets.
- Non-interactive generation prints a real-private-key warning to stderr before output.
- `--output` never overwrites an existing file; on POSIX filesystems it is restricted to owner read/write.
- Terminal history, screenshots, logs, the `--mnemonic` command-line argument, and output files can expose secrets. Prefer `--mnemonic-file` and `--mask` in scripts.

### 2.4 Mnemonic Input Rules

When using options 3 and 4, the mnemonic is **strictly validated** before derivation:

- Exactly **12 English words**. Interactive mode requires single spaces; non-interactive mode normalizes extra whitespace first.
- Every word must be in the **BIP39 English wordlist** (case-insensitive input is accepted).
- The **checksum** (last word) must be correct.

Invalid input is rejected with an error message — this prevents importing damaged mnemonics that would derive wrong addresses.

### 2.5 Private Key Formats

| Chain | Address Format | Private Key Format | Notes |
| :--- | :--- | :--- | :--- |
| **BTC** | Legacy (1...) <br> SegWit (bc1...) | WIF (Wallet Import Format) | Standard format, supported by most wallets for import |
| **ETH** | Starts with 0x, 40 chars | Hex (Starts with 0x, 64 chars) | Standard private key format |
| **TRON** | Starts with T, Base58 | Hex (Starts with 0x, 64 chars) | Compatible with TronLink import |
| **SOL** | Base58 | Base58 (64 bytes: 32 priv + 32 pub) | Compatible with Phantom/Solflare import |

### 2.6 Example Output

```
$ java -jar target/hy-wallet-generate.jar
================ HY Web3 Wallet Generator =================
Please select language:
1. English
2. 中文
Enter your choice (1/2): 1
Selected: English

================ HY Web3 Wallet Generator =================
Please select a function:
1. Generate 1 wallet
2. Batch generate wallets (enter quantity)
3. Generate wallet from mnemonic (enter 12 English words)
4. Derive wallet at specified index (enter mnemonic and index)
5. Exit
Enter your choice (1/2/3/4/5): 1
================================================================================
 🌟 Wallet No: 1
--------------------------------------------------------------------------------
 [Mnemonic]
 skull drastic bright siege sketch favorite suggest average omit evolve secret wagon
--------------------------------------------------------------------------------
 [Chain]              | [Address] & [Private Key]
--------------------------------------------------------------------------------
 BTC (Legacy)         | Addr: 16CR4AA5eKkemrb9tqEU8LV2pmP7TrAirq
                      | Priv: L3JySxCPiVDR68gpbWgo5xd731uA1JHi2U4rvRZJR9f7ujaaj1cj
--------------------------------------------------------------------------------
 BTC (SegWit)         | Addr: bc1qy5yum92el7xh97tjkd4zen4n36saezwpm3twmw
                      | Priv: L2VUm8HkqYLHovdxnjusPgJvRAPB1EKVKRZZDcxvjuLziG3DGPYx
--------------------------------------------------------------------------------
 ETH (EVM)            | Addr: 0xD9F6182297dd423Cc37f0a16Cf525d23b3736859
                      | Priv: 0x8e6549a71e834e3715684e627c51ad9cd95024a7be9c8dff835ff6525fd95d3c
--------------------------------------------------------------------------------
 SOL (Solana)         | Addr: E3ZKJvYX14nf6uu9qy3FqSPnzmBtwcd2YS5Ck1ioB64e
                      | Priv: 51tvp9gtbmuoKiA8YeyyxjGpDiKTB654cRHq5szg1x9o4jo39Ah3yGyHKSAixLx7UPMhXvcjm2zW59PUmZuYShcr
--------------------------------------------------------------------------------
 TRON (TRC20)         | Addr: TRq5H6bx3tqSBxaYAoGeWuunDqmrCCZtQ6
                      | Priv: 0x15aca4c36a3d349076451ba377078d3d75880717366811d561d03d00ade6f1bc
--------------------------------------------------------------------------------
================================================================================

 [Validation Report]
--------------------------------------------------------------------------------
---- Validation Report ----
[Mnemonic] Count=12 : PASS
[BTC Legacy] Address format check: PASS
[BTC Legacy] Address parse: PASS
[BTC Legacy] WIF check: PASS
[BTC SegWit] Address format check: PASS
[BTC SegWit] Address parse: PASS
[BTC SegWit] WIF check: PASS
[ETH] EIP-55 checksum address: PASS
[ETH] Address regex check: PASS
[ETH] Private key format (0x+64 lowercase hex): PASS
[SOL] Address regex check (Base58): PASS
[SOL] Private key Base58 length (64 bytes): PASS
[TRON] Address regex check (Base58): PASS
[TRON] Private key format (0x+64 lowercase hex): PASS
================================================================================
```

> ⚠️ The wallet above is a demo generated for this documentation. **Never deposit funds to it.**

---

## 3. Project Structure

```
hy-wallet-generate
├── pom.xml
└── src/main/java/com/hy/wallet
    ├── Main.java                      # Entry point: language selection + interactive menu
    ├── core/
    │   └── WalletGenerator.java       # Core: entropy, BIP39 mnemonic, BIP32 seed, multi-chain generation
    ├── model/
    │   └── WalletInfo.java            # Wallet data model
    ├── services/                      # Per-chain address / private key derivation
    │   ├── BTCService.java            # BTC Legacy (m/44') & SegWit (m/84')
    │   ├── ETHService.java            # ETH (m/44'/60') + EIP-55
    │   ├── SolanaService.java         # SOL (SLIP-0010 Ed25519)
    │   └── TronService.java           # TRON (m/44'/195') + Base58Check
    ├── utils/                         # Crypto / format utilities
    │   ├── CryptoUtils.java           # SecureRandom instance
    │   ├── Slip10Ed25519.java         # SLIP-0010 hardened derivation
    │   ├── EthChecksum.java           # EIP-55 checksum address
    │   └── ValidationUtils.java       # Regex format validation
    ├── validation/
    │   └── Validator.java             # Strict validation + report generation
    └── i18n/                          # Multilingual UI messages
        ├── Language.java              # Language enum (English / Chinese)
        └── Messages.java              # Message table (key -> {zh, en})
```

---

## 4. Security & Notices (IMPORTANT)

### 4.1 Security Best Practices
- **⚠️ Offline Execution**: When generating wallets for real assets, please ensure you run this tool on an **offline** device.
- **⚠️ Mnemonic Storage**: The mnemonic phrase controls assets on all chains. Please write it down on paper and store it physically. **NEVER screenshot or copy it to an online device.**
- **Entropy Security**: This tool uses the operating system's strong random source (`/dev/random` or equivalent), ensuring unpredictability at the algorithmic level.

### 4.2 Validation Report
After generating a wallet (in single mode), the program automatically runs the `Validator` module and outputs the following checks:
- `[Mnemonic]`: Checks that the mnemonic contains exactly 12 words.
- `[ETH]`: Checks compliance with the EIP-55 mixed-case checksum standard, address regex, and private key format.
- `[BTC]`: Validates the address format and WIF private key, plus strict address parsing.
- `[SOL/TRON]`: Validates Base58 encoding and private key format/length.

---

## 5. FAQ

- **Q: How do I switch the interface language?**
  - A: The language is chosen at startup. Restart the program and select `1. English` or `2. 中文`. You may also type the language name (`en`, `english`, `zh`, `中文`, `chinese`).
- **Q: Why do generated ETH addresses have mixed case?**
  - A: This is the EIP-55 standard, used to prevent address input errors. Addresses generated by this tool carry the checksum by default.
- **Q: Why is the validation report only shown in single-wallet mode?**
  - A: To keep batch output compact, the report is skipped in batch mode. To inspect a specific wallet, regenerate it from the same mnemonic using option 3 or 4.
- **Q: Why is my mnemonic input rejected?**
  - A: The mnemonic must be exactly 12 BIP39 English words separated by single spaces, and must pass wordlist and checksum validation. Check for extra spaces, typos, or a wrong word count.
- **Q: Failed to import Solana private key into wallet?**
  - A: This tool outputs the 64-byte (Secret Key + Public Key) Base58 encoded format, which is the Solana standard. If import fails, please check for extra spaces.
- **Q: Can I run this on Java 8?**
  - A: **No**. The project uses features from Java 21 (such as `record` and new `switch` syntax) and must be run with JDK 21+.

---

## 6. Disclaimer

This tool is for technical research and development testing purposes only. Users are responsible for safeguarding their private keys. The developer is not liable for any asset loss caused by private key loss or leakage.
