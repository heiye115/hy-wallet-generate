# HY Web3 钱包生成工具

一个基于 Java 的多链（BTC, ETH, TRON, Solana）钱包生成与校验工具。
支持**高强度随机数生成**、**批量生成**、以及通过 **12 个英文助记词（BIP39）** 恢复生成，并输出严格的验证报告（包含以太坊 EIP-55 校验、地址与私钥格式检查等）。

控制台界面**默认英文**，同时完整支持**简体中文**——启动时一键切换。

> English documentation: [README.md](README.md)

---

## 1. 工具介绍

- **名称**：HY Web3 钱包生成工具（hy-wallet-generate）
- **核心功能**：
  - **多链支持**：一键生成 BTC (Legacy/SegWit), ETH, SOL, TRON 地址与私钥。
  - **批量生成**：支持指定数量批量生成，适合开发测试或大规模地址生成。
  - **助记词恢复**：支持导入 BIP39 标准的 12 词助记词，确定性地派生所有链地址。
  - **安全验证**：内置 `Validator` 模块，对生成的每一个地址和私钥进行正则、校验和（Checksum）、长度等严格检查，确保可用性。
  - **多语言界面**：默认英文，完整支持简体中文，启动时一键选择。
- **技术亮点**：
  - **真随机源**：底层使用 `java.security.SecureRandom`，确保私钥熵值安全。
  - **标准兼容**：
    - **BTC**: BIP32/BIP44/BIP84 (P2PKH & Bech32)
    - **ETH**: BIP44 (m/44'/60'...) + EIP-55 混合大小写校验和
    - **SOL**: SLIP-0010 (Ed25519 硬化派生)
    - **TRON**: Keccak-256 + 双重 SHA256 校验
- **技术栈**：JDK 21, Maven, bitcoinj, BouncyCastle

---

## 2. 使用方式

### 2.1 环境准备

1. **JDK 21+**：确保 `java -version` 输出 21 或更高版本。
2. **Maven 3.6+**：确保 `mvn -version` 可用。
3. **构建项目**：
   ```bash
   mvn -q -DskipTests package
   ```
   构建完成后，可执行文件位于 `target/hy-wallet-generate.jar`。

### 2.2 运行工具

```bash
java -jar target/hy-wallet-generate.jar
```

**语言选择**（启动时显示，默认英文）：
```
================ HY Web3 Wallet Generator =================
Please select language:
1. English
2. 中文
Enter your choice (1/2):
```
可输入数字，也可输入语言名（`en`/`english`、`zh`/`中文`）。

**交互式菜单**：
1. **生成 1 个钱包**：屏幕直接打印助记词、各链地址/私钥及**验证报告**。
2. **批量生成钱包**：输入数量（如 100），快速批量生成。为控制输出量，批量模式不打印验证报告。
3. **通过助记词生成**：输入已有的 12 个助记词（空格分隔），恢复对应的多链地址。
4. **派生指定索引的钱包**：输入助记词和地址索引（如 1、2...），生成该助记词下的子钱包。
5. **退出**：退出程序，也可输入当前语言的退出词。

### 2.3 非交互模式（开发者/自动化）

带参数启动时会跳过交互菜单。可用 `--help` 查看完整参数：

```bash
java -jar target/hy-wallet-generate.jar --help
java -jar target/hy-wallet-generate.jar --version
```

快速生成一个可用于真实交易的 ETH 地址：

```bash
java -jar target/hy-wallet-generate.jar generate --lang zh --chains eth --format json
```

批量生成 BTC/ETH 地址并导出 CSV：

```bash
java -jar target/hy-wallet-generate.jar generate --lang zh --count 10 --chains btc,eth --format csv --output wallets.csv
```

从已有助记词派生指定索引：

```bash
java -jar target/hy-wallet-generate.jar derive --lang zh --chains sol --index 1 --mnemonic-file mnemonic.txt
```

常用参数：

| 参数 | 说明 |
| :--- | :--- |
| `--lang en\|zh` | 输出语言，默认英文 |
| `--count <正整数>` | 生成钱包数量，默认 1 |
| `--chains all\|btc\|btc-legacy\|btc-segwit\|eth\|sol\|tron` | 选择链；`btc` 展开 Legacy 和 SegWit |
| `--format text\|json\|csv` | 输出格式，默认 `text` |
| `--output <文件路径>` | 写入文件；不指定则输出到 stdout |
| `--mask` | 脱敏助记词和私钥 |
| `--mnemonic "<12 个单词>"` | derive 使用的助记词 |
| `--mnemonic-file <文件路径>` | 从 UTF-8 文件读取助记词 |
| `--index <非负整数>` | derive 的地址索引，默认 0 |

安全说明：

- 本工具不联网；请在离线环境处理真实资产。
- 非交互模式开始前会在 stderr 输出真实私钥风险警告。
- `--output` 文件不支持覆盖；POSIX 文件系统会设置为仅当前用户可读写。
- 终端历史、截图、日志、`--mnemonic` 命令行参数和输出文件都可能泄露敏感数据；脚本中优先使用 `--mnemonic-file` 和 `--mask`。

### 2.4 助记词输入规则

使用选项 3、4 时，助记词在派生前会进行**严格校验**：

- 必须**恰好 12 个英文单词**。交互模式使用单个空格分隔；非交互模式会先归一化多余空白。
- 每个单词必须属于 **BIP39 英文词表**（输入不区分大小写）。
- **校验和**（最后一个单词）必须正确。

不合法的输入会被拒绝并提示错误——避免导入损坏的助记词而派生出错误的地址。

### 2.5 私钥格式说明

| 链 | 地址格式 | 私钥格式 | 备注 |
| :--- | :--- | :--- | :--- |
| **BTC** | Legacy (1...) <br> SegWit (bc1...) | WIF (Wallet Import Format) | 标准格式，大多数钱包支持导入 |
| **ETH** | 0x开头, 40字符 | Hex (0x开头, 64字符) | 标准私钥格式 |
| **TRON** | T开头, Base58 | Hex (0x开头, 64字符) | 兼容 TronLink 导入 |
| **SOL** | Base58 | Base58 (64字节: 32私钥+32公钥) | 兼容 Phantom/Solflare 导入 |

### 2.6 示例输出（中文界面）

```
$ java -jar target/hy-wallet-generate.jar
================ HY Web3 Wallet Generator =================
Please select language:
1. English
2. 中文
Enter your choice (1/2): 2
已选择：中文

================= HY Web3 钱包生成工具 =================
请选择功能：
1. 生成1个钱包
2. 批量生成钱包（需输入生成数量）
3. 通过助记词生成钱包（输入12个英文单词）
4. 派生指定索引的钱包（输入助记词和索引号）
5. 退出
请输入选项(1/2/3/4/5): 1
================================================================================
 🌟 钱包序号: 1
--------------------------------------------------------------------------------
 [助记词]
 skull drastic bright siege sketch favorite suggest average omit evolve secret wagon
--------------------------------------------------------------------------------
 [链]                 | [地址] & [私钥]
--------------------------------------------------------------------------------
 BTC (Legacy)         | 地址: 16CR4AA5eKkemrb9tqEU8LV2pmP7TrAirq
                      | 私钥: L3JySxCPiVDR68gpbWgo5xd731uA1JHi2U4rvRZJR9f7ujaaj1cj
--------------------------------------------------------------------------------
 BTC (SegWit)         | 地址: bc1qy5yum92el7xh97tjkd4zen4n36saezwpm3twmw
                      | 私钥: L2VUm8HkqYLHovdxnjusPgJvRAPB1EKVKRZZDcxvjuLziG3DGPYx
--------------------------------------------------------------------------------
 ETH (EVM)            | 地址: 0xD9F6182297dd423Cc37f0a16Cf525d23b3736859
                      | 私钥: 0x8e6549a71e834e3715684e627c51ad9cd95024a7be9c8dff835ff6525fd95d3c
--------------------------------------------------------------------------------
 SOL (Solana)         | 地址: E3ZKJvYX14nf6uu9qy3FqSPnzmBtwcd2YS5Ck1ioB64e
                      | 私钥: 51tvp9gtbmuoKiA8YeyyxjGpDiKTB654cRHq5szg1x9o4jo39Ah3yGyHKSAixLx7UPMhXvcjm2zW59PUmZuYShcr
--------------------------------------------------------------------------------
 TRON (TRC20)         | 地址: TRq5H6bx3tqSBxaYAoGeWuunDqmrCCZtQ6
                      | 私钥: 0x15aca4c36a3d349076451ba377078d3d75880717366811d561d03d00ade6f1bc
--------------------------------------------------------------------------------
================================================================================

 [验证报告]
--------------------------------------------------------------------------------
---- 验证报告 ----
[助记词] 数量=12 : 通过
[BTC Legacy] 地址格式校验: 通过
[BTC Legacy] 地址解析: 通过
[BTC Legacy] 私钥WIF校验: 通过
[BTC SegWit] 地址格式校验: 通过
[BTC SegWit] 地址解析: 通过
[BTC SegWit] 私钥WIF校验: 通过
[ETH] EIP-55校验和地址: 通过
[ETH] 地址正则校验: 通过
[ETH] 私钥格式(0x+64位小写hex): 通过
[SOL] 地址正则校验(Base58): 通过
[SOL] 私钥Base58长度(64字节): 通过
[TRON] 地址正则校验(Base58): 通过
[TRON] 私钥格式(0x+64位小写hex): 通过
================================================================================
```

> ⚠️ 以上钱包为本文档演示生成，**切勿向其地址充值资产**。

---

## 3. 项目结构

```
hy-wallet-generate
├── pom.xml
└── src/main/java/com/hy/wallet
    ├── Main.java                      # 入口：语言选择 + 交互式菜单
    ├── core/
    │   └── WalletGenerator.java       # 核心：熵生成、BIP39助记词、BIP32种子、多链生成
    ├── model/
    │   └── WalletInfo.java            # 钱包数据模型
    ├── services/                      # 各链地址/私钥派生
    │   ├── BTCService.java            # BTC Legacy (m/44') 与 SegWit (m/84')
    │   ├── ETHService.java            # ETH (m/44'/60') + EIP-55
    │   ├── SolanaService.java         # SOL (SLIP-0010 Ed25519)
    │   └── TronService.java           # TRON (m/44'/195') + Base58Check
    ├── utils/                         # 加密/格式工具
    │   ├── CryptoUtils.java           # SecureRandom 实例
    │   ├── Slip10Ed25519.java         # SLIP-0010 硬化派生
    │   ├── EthChecksum.java           # EIP-55 校验和地址
    │   └── ValidationUtils.java       # 正则格式校验
    ├── validation/
    │   └── Validator.java             # 严格校验 + 报告生成
    └── i18n/                          # 多语言界面文案
        ├── Language.java              # 语言枚举（英文/中文）
        └── Messages.java              # 文案表（key -> {中文, English}）
```

---

## 4. 安全与注意事项（重要）

### 4.1 安全最佳实践
- **⚠️ 离线运行**：为真实资产生成钱包时，请务必在**离线**设备上运行本工具。
- **⚠️ 助记词保管**：助记词掌控所有链上的资产，请抄写在纸上并物理保管。**切勿截图或复制到联网设备。**
- **熵值安全**：本工具使用操作系统的强随机源（`/dev/random` 或等价实现），在算法层面保证不可预测性。

### 4.2 验证报告
生成单个钱包后，程序自动运行 `Validator` 模块并输出以下检查：
- `[助记词]`：检查助记词数量是否为 12。
- `[ETH]`：检查 EIP-55 混合大小写校验和标准、地址正则、私钥格式。
- `[BTC]`：检查地址格式与 WIF 私钥，并进行严格地址解析。
- `[SOL/TRON]`：检查 Base58 编码与私钥格式/长度。

---

## 5. 常见问题（FAQ）

- **Q: 如何切换界面语言？**
  - A: 语言在启动时选择，重启程序后选择 `1. English` 或 `2. 中文` 即可。也可直接输入语言名（`en`、`english`、`zh`、`中文`、`chinese`）。
- **Q: 为什么生成的 ETH 地址是大小写混合的？**
  - A: 这是 EIP-55 标准，用于防止地址输入错误。本工具生成的地址默认携带校验和。
- **Q: 为什么验证报告只在生成单个钱包时显示？**
  - A: 为控制批量输出量，批量模式不打印报告。如需查看某个钱包的报告，可用选项 3 或 4 用同一助记词重新生成。
- **Q: 为什么我的助记词输入被拒绝？**
  - A: 助记词必须恰好为 12 个 BIP39 英文单词、以单个空格分隔，并通过词表与校验和校验。请检查是否存在多余空格、拼写错误或单词数量不对。
- **Q: Solana 私钥导入钱包失败？**
  - A: 本工具输出的是 64 字节（32 私钥 + 32 公钥）Base58 编码格式，即 Solana 标准格式。如导入失败，请检查是否混入了多余空格。
- **Q: 能否在 Java 8 上运行？**
  - A: **不能**。项目使用了 Java 21 特性（如 `record`、新版 `switch` 语法），必须使用 JDK 21+ 运行。

---

## 6. 免责声明

本工具仅供技术研究与开发测试使用。用户需自行妥善保管私钥，因私钥丢失或泄露造成的任何资产损失，开发者不承担责任。
