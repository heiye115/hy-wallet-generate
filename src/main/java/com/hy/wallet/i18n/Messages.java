package com.hy.wallet.i18n;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * UI message table (multilingual).
 * Each key maps to {Simplified Chinese, English} messages, used only for UI display
 * and prompts. It takes no part in wallet generation/validation business logic.
 */
public final class Messages {

    /** Message table: key -> {Chinese, English} */
    private static final Map<String, String[]> TABLE = new LinkedHashMap<>();

    // ==================== Common / Main menu ====================

    /** Program banner */
    public static final String BANNER = entry("banner",
            "================= HY Web3 钱包生成工具 =================",
            "================ HY Web3 Wallet Generator =================");

    /** Language selection confirmation */
    public static final String LANG_SELECTED = entry("lang.selected",
            "已选择：中文",
            "Selected: English");

    /** Function menu title */
    public static final String MENU_TITLE = entry("menu.title",
            "请选择功能：",
            "Please select a function:");

    /** Menu option 1: generate a single wallet */
    public static final String MENU_OPT1 = entry("menu.opt1",
            "1. 生成1个钱包",
            "1. Generate 1 wallet");

    /** Menu option 2: batch generate wallets */
    public static final String MENU_OPT2 = entry("menu.opt2",
            "2. 批量生成钱包（需输入生成数量）",
            "2. Batch generate wallets (enter quantity)");

    /** Menu option 3: generate wallet from mnemonic */
    public static final String MENU_OPT3 = entry("menu.opt3",
            "3. 通过助记词生成钱包（输入12个英文单词）",
            "3. Generate wallet from mnemonic (enter 12 English words)");

    /** Menu option 4: derive wallet at a specified index */
    public static final String MENU_OPT4 = entry("menu.opt4",
            "4. 派生指定索引的钱包（输入助记词和索引号）",
            "4. Derive wallet at specified index (enter mnemonic and index)");

    /** Menu option 5: exit */
    public static final String MENU_OPT5 = entry("menu.opt5",
            "5. 退出",
            "5. Exit");

    /** Menu choice prompt */
    public static final String MENU_PROMPT = entry("menu.prompt",
            "请输入选项(1/2/3/4/5): ",
            "Enter your choice (1/2/3/4/5): ");

    /** Invalid menu option */
    public static final String ERR_INVALID_OPTION = entry("err.invalidOption",
            "输入无效，请重新选择",
            "Invalid input, please try again");

    /** Generic error message prefix */
    public static final String ERR_GENERIC = entry("err.generic",
            "发生错误: ",
            "Error occurred: ");

    /** Exit message */
    public static final String MSG_EXIT = entry("msg.exit",
            "程序已退出。",
            "Program exited.");

    // ==================== Batch generation quantity ====================

    /** Quantity input prompt */
    public static final String PROMPT_COUNT = entry("prompt.count",
            "请输入生成数量(正整数): ",
            "Enter quantity (positive integer): ");

    /** Quantity must be a positive integer */
    public static final String ERR_COUNT_NOT_POSITIVE = entry("err.countNotPositive",
            "数量必须为正整数！",
            "Quantity must be a positive integer!");

    /** Invalid quantity format */
    public static final String ERR_COUNT_INVALID = entry("err.countInvalid",
            "输入无效，请输入正整数！",
            "Invalid input, please enter a positive integer!");

    // ==================== Mnemonic input ====================

    /** Mnemonic input prompt */
    public static final String PROMPT_MNEMONIC = entry("prompt.mnemonic",
            "请输入12个英文助记词（单词之间使用单个空格分隔）:",
            "Enter 12 English mnemonic words (separated by single spaces):");

    /** Mnemonic format error */
    public static final String ERR_MNEMONIC_FORMAT = entry("err.mnemonicFormat",
            "输入格式错误：必须为12个英文单词，且使用单个空格分隔。",
            "Format error: must be 12 English words separated by single spaces.");

    /** Mnemonic length error */
    public static final String ERR_MNEMONIC_LENGTH = entry("err.mnemonicLength",
            "助记词长度错误：",
            "Mnemonic length error: ");

    /** Mnemonic contains non-BIP39 words */
    public static final String ERR_MNEMONIC_WORD = entry("err.mnemonicWord",
            "存在非BIP39标准英文单词：",
            "Contains non-BIP39 English word(s): ");

    /** Mnemonic checksum verification failed */
    public static final String ERR_MNEMONIC_CHECKSUM = entry("err.mnemonicChecksum",
            "助记词校验失败（checksum错误）：",
            "Mnemonic checksum failed: ");

    /** Other mnemonic verification exceptions */
    public static final String ERR_MNEMONIC_UNKNOWN = entry("err.mnemonicUnknown",
            "助记词校验异常：",
            "Mnemonic verification exception: ");

    // ==================== Index input ====================

    /** Index input prompt */
    public static final String PROMPT_INDEX = entry("prompt.index",
            "请输入地址索引号(非负整数): ",
            "Enter address index (non-negative integer): ");

    /** Index must be a non-negative integer */
    public static final String ERR_INDEX_NEGATIVE = entry("err.indexNegative",
            "索引号必须为非负整数！",
            "Index must be a non-negative integer!");

    /** Invalid index format */
    public static final String ERR_INDEX_INVALID = entry("err.indexInvalid",
            "索引号格式错误！",
            "Index format error!");

    // ==================== Wallet output ====================

    /** Wallet sequence number line (printf format, contains %d placeholder) */
    public static final String WALLET_NO = entry("wallet.no",
            " 🌟 钱包序号: %d",
            " 🌟 Wallet No: %d");

    /** Mnemonic section title */
    public static final String WALLET_MNEMONIC = entry("wallet.mnemonic",
            " [助记词]",
            " [Mnemonic]");

    /** Address table header */
    public static final String WALLET_HEADER = entry("wallet.header",
            " [链]                 | [地址] & [私钥]",
            " [Chain]              | [Address] & [Private Key]");

    /** Address label */
    public static final String WALLET_ADDR = entry("wallet.addr",
            "地址: ",
            "Addr: ");

    /** Private key label */
    public static final String WALLET_PRIV = entry("wallet.priv",
            "私钥: ",
            "Priv: ");

    /** Validation report title */
    public static final String WALLET_REPORT_TITLE = entry("wallet.reportTitle",
            " [验证报告]",
            " [Validation Report]");

    /** Validation error prompt */
    public static final String WALLET_REPORT_ERROR = entry("wallet.reportError",
            "[验证] 发生错误: ",
            "[Validation] Error: ");

    // ==================== Validation report content ====================

    /** Validation report header */
    public static final String REPORT_TITLE = entry("report.title",
            "---- 验证报告 ----",
            "---- Validation Report ----");

    /** Mnemonic word count check line */
    public static final String REPORT_MNEMONIC = entry("report.mnemonic",
            "[助记词] 数量=12 : ",
            "[Mnemonic] Count=12 : ");

    /** Validation passed */
    public static final String REPORT_PASS = entry("report.pass",
            "通过",
            "PASS");

    /** Validation failed */
    public static final String REPORT_FAIL = entry("report.fail",
            "不通过",
            "FAIL");

    /** BTC Legacy address format check */
    public static final String REPORT_BTC_LEGACY_FORMAT = entry("report.btcLegacyFormat",
            "[BTC Legacy] 地址格式校验: ",
            "[BTC Legacy] Address format check: ");

    /** BTC Legacy address parsing */
    public static final String REPORT_BTC_LEGACY_PARSE = entry("report.btcLegacyParse",
            "[BTC Legacy] 地址解析: ",
            "[BTC Legacy] Address parse: ");

    /** BTC Legacy WIF check */
    public static final String REPORT_BTC_LEGACY_WIF = entry("report.btcLegacyWif",
            "[BTC Legacy] 私钥WIF校验: ",
            "[BTC Legacy] WIF check: ");

    /** BTC SegWit address format check */
    public static final String REPORT_BTC_SEGWIT_FORMAT = entry("report.btcSegwitFormat",
            "[BTC SegWit] 地址格式校验: ",
            "[BTC SegWit] Address format check: ");

    /** BTC SegWit address parsing */
    public static final String REPORT_BTC_SEGWIT_PARSE = entry("report.btcSegwitParse",
            "[BTC SegWit] 地址解析: ",
            "[BTC SegWit] Address parse: ");

    /** BTC SegWit WIF check */
    public static final String REPORT_BTC_SEGWIT_WIF = entry("report.btcSegwitWif",
            "[BTC SegWit] 私钥WIF校验: ",
            "[BTC SegWit] WIF check: ");

    /** ETH EIP-55 checksum check */
    public static final String REPORT_ETH_EIP55 = entry("report.ethEip55",
            "[ETH] EIP-55校验和地址: ",
            "[ETH] EIP-55 checksum address: ");

    /** ETH address regex check */
    public static final String REPORT_ETH_REGEX = entry("report.ethRegex",
            "[ETH] 地址正则校验: ",
            "[ETH] Address regex check: ");

    /** ETH private key format check */
    public static final String REPORT_ETH_PRIV = entry("report.ethPriv",
            "[ETH] 私钥格式(0x+64位小写hex): ",
            "[ETH] Private key format (0x+64 lowercase hex): ");

    /** SOL address regex check */
    public static final String REPORT_SOL_ADDR = entry("report.solAddr",
            "[SOL] 地址正则校验(Base58): ",
            "[SOL] Address regex check (Base58): ");

    /** SOL private key length check */
    public static final String REPORT_SOL_PRIV = entry("report.solPriv",
            "[SOL] 私钥Base58长度(64字节): ",
            "[SOL] Private key Base58 length (64 bytes): ");

    /** TRON address regex check */
    public static final String REPORT_TRON_ADDR = entry("report.tronAddr",
            "[TRON] 地址正则校验(Base58): ",
            "[TRON] Address regex check (Base58): ");

    /** TRON private key format check */
    public static final String REPORT_TRON_PRIV = entry("report.tronPriv",
            "[TRON] 私钥格式(0x+64位小写hex): ",
            "[TRON] Private key format (0x+64 lowercase hex): ");

    // ==================== Business exception messages ====================

    /** Failed to generate wallet */
    public static final String ERR_GEN_FAILED = entry("err.genFailed",
            "生成钱包失败: ",
            "Failed to generate wallet: ");

    /** Failed to generate wallet from mnemonic */
    public static final String ERR_GEN_MNEMONIC_FAILED = entry("err.genMnemonicFailed",
            "基于助记词生成钱包失败: ",
            "Failed to generate wallet from mnemonic: ");

    /** SHA-256 computation failed */
    public static final String ERR_TRON_SHA256 = entry("err.tronSha256",
            "SHA-256计算失败",
            "SHA-256 computation failed");

    // ==================== Non-interactive CLI ====================

    /** Real-key warning printed before non-interactive generation */
    public static final String CLI_RISK_WARNING = entry("cli.riskWarning",
            "安全警告：即将生成真实可用的钱包私钥。请保持离线使用，不要截图、粘贴或上传；确认已安全备份助记词后再用于真实资产。",
            "Security warning: real usable private keys are about to be generated. Use offline; do not screenshot, paste, or upload them. Back up the mnemonic safely before using for real assets.");

    /** Non-interactive completion summary */
    public static final String CLI_OUTPUT_WRITTEN = entry("cli.outputWritten",
            "已生成 %d 个钱包（%d 个地址）。输出文件：%s",
            "Generated %d wallet(s) (%d address(es)). Output file: %s");

    /** Output file already exists */
    public static final String CLI_ERR_OUTPUT_EXISTS = entry("cli.err.outputExists",
            "输出文件已存在，为避免覆盖密钥数据，请更换文件名：",
            "Output file already exists. Choose another file name to avoid overwriting key data: ");

    /** Mnemonic argument is required for derive */
    public static final String CLI_ERR_MNEMONIC_REQUIRED = entry("cli.err.mnemonicRequired",
            "derive 命令必须提供 --mnemonic 或 --mnemonic-file",
            "The derive command requires --mnemonic or --mnemonic-file");

    /** Unknown CLI command */
    public static final String CLI_ERR_UNKNOWN_COMMAND = entry("cli.err.unknownCommand",
            "未知命令或缺少命令，可用命令：generate、derive；使用 --help 查看说明",
            "Unknown or missing command. Available commands: generate, derive; use --help for usage");

    /** Unknown option */
    public static final String CLI_ERR_UNKNOWN_OPTION = entry("cli.err.unknownOption",
            "未知参数：",
            "Unknown option: ");

    /** Option value is missing */
    public static final String CLI_ERR_MISSING_VALUE = entry("cli.err.missingValue",
            "参数缺少值：",
            "Missing value for option: ");

    /** Invalid language */
    public static final String CLI_ERR_LANGUAGE = entry("cli.err.language",
            "语言无效，只支持 en 或 zh：",
            "Invalid language, only en or zh is supported: ");

    /** Invalid output format */
    public static final String CLI_ERR_OUTPUT_FORMAT = entry("cli.err.outputFormat",
            "输出格式无效，只支持 text、json 或 csv：",
            "Invalid format, only text, json, or csv is supported: ");

    /** Invalid chain list */
    public static final String CLI_ERR_CHAINS = entry("cli.err.chains",
            "链参数无效，支持 all、btc、btc-legacy、btc-segwit、eth、sol、tron：",
            "Invalid chains; supported values are all, btc, btc-legacy, btc-segwit, eth, sol, tron: ");

    /** Invalid count */
    public static final String CLI_ERR_COUNT = entry("cli.err.count",
            "数量必须是正整数：",
            "Count must be a positive integer: ");

    /** Invalid index */
    public static final String CLI_ERR_INDEX = entry("cli.err.index",
            "索引必须是大于或等于 0 的整数：",
            "Index must be an integer greater than or equal to 0: ");

    /** Mnemonic file cannot be read */
    public static final String CLI_ERR_MNEMONIC_FILE = entry("cli.err.mnemonicFile",
            "无法读取助记词文件：",
            "Cannot read mnemonic file: ");

    private Messages() {
    }

    /**
     * Register a message pair and return the key (keeps key constant declaration
     * and message definition in the same place).
     * @param key message key
     * @param zh  Simplified Chinese message
     * @param en  English message
     * @return the message key
     */
    private static String entry(String key, String zh, String en) {
        TABLE.put(key, new String[]{zh, en});
        return key;
    }

    /**
     * Get the message in the specified language.
     * @param key message key (a constant in the Messages class)
     * @param lang target language
     * @return the message text; returns the key itself for unknown keys, for easier debugging
     */
    public static String get(String key, Language lang) {
        String[] pair = TABLE.get(key);
        if (pair == null) {
            return key;
        }
        return pair[lang.ordinal()];
    }
}
