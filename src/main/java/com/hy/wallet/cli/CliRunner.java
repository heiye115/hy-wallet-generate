package com.hy.wallet.cli;

import com.hy.wallet.core.MnemonicParser;
import com.hy.wallet.core.WalletGenerator;
import com.hy.wallet.i18n.Language;
import com.hy.wallet.i18n.Messages;
import com.hy.wallet.model.WalletInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

/** Executes non-interactive commands and separates stdout output from stderr warnings. */
public final class CliRunner {
    private static final Logger log = LoggerFactory.getLogger(CliRunner.class);

    private CliRunner() {
    }

    public static int run(String[] args) {
        try {
            execute(CliParser.parse(args));
            return 0;
        } catch (CliUsageException e) {
            System.err.println(e.getMessage());
            return 2;
        } catch (IllegalArgumentException e) {
            System.err.println(e.getMessage());
            return 2;
        } catch (Exception e) {
            log.error("CLI execution failed", e);
            System.err.println(Messages.get(Messages.ERR_GENERIC, Language.EN) + e.getMessage());
            return 1;
        }
    }

    private static void execute(CliOptions options) throws IOException {
        if (options.command() == CliCommand.HELP) {
            System.out.println(help(options.language()));
            return;
        }
        if (options.command() == CliCommand.VERSION) {
            System.out.println("hy-wallet-generate " + AppVersion.get());
            return;
        }

        requireOutputAvailable(options);
        List<String> mnemonic = options.command() == CliCommand.DERIVE
                ? readMnemonic(options)
                : (List<String>) null;

        WalletGenerator generator = new WalletGenerator();
        List<GeneratedWallet> wallets = new ArrayList<>();
        if (options.command() == CliCommand.GENERATE) {
            List<WalletInfo> generated = generator.generateBatch(options.count(), options.language(), options.chains());
            for (int i = 0; i < generated.size(); i++) {
                wallets.add(new GeneratedWallet(i + 1, 0, generated.get(i)));
            }
        } else {
            WalletInfo restored = generator.generateFromMnemonic(
                    mnemonic, options.index(), options.language(), options.chains());
            wallets.add(new GeneratedWallet(1, options.index(), restored));
        }

        System.err.println(Messages.get(Messages.CLI_RISK_WARNING, options.language()));
        WalletOutputWriter.write(wallets, options);
        if (options.output() != null) {
            System.err.println(WalletOutputWriter.outputWrittenSummary(wallets, options));
        }
    }

    private static void requireOutputAvailable(CliOptions options) throws IOException {
        if (options.output() != null && Files.exists(options.output())) {
            throw new CliUsageException(
                    Messages.get(Messages.CLI_ERR_OUTPUT_EXISTS, options.language()) + options.output());
        }
    }

    private static List<String> readMnemonic(CliOptions options) throws IOException {
        String value = options.mnemonic();
        if (options.mnemonicFile() != null) {
            try {
                value = Files.readString(options.mnemonicFile());
            } catch (IOException e) {
                throw new CliUsageException(
                        Messages.get(Messages.CLI_ERR_MNEMONIC_FILE, options.language()) + options.mnemonicFile());
            }
        }
        if (value == null || value.isBlank()) {
            throw new CliUsageException(Messages.get(Messages.CLI_ERR_MNEMONIC_REQUIRED, options.language()));
        }
        return MnemonicParser.parse(value, options.language());
    }

    private static String help(Language lang) {
        if (lang == Language.ZH_CN) {
            return """
                    HY Web3 钱包生成工具 - 非交互模式

                    用法:
                      java -jar hy-wallet-generate.jar generate [选项]
                      java -jar hy-wallet-generate.jar derive --mnemonic "12 个助记词" [选项]
                      java -jar hy-wallet-generate.jar --help
                      java -jar hy-wallet-generate.jar --version

                    generate:
                      使用安全随机数生成新钱包。--count 控制数量，默认 1。

                    derive:
                      从已有 BIP39 英文助记词确定性派生钱包。默认 index=0。

                    常用选项:
                      --lang en|zh                  输出语言，默认 en
                      --count <正整数>             generate 的钱包数量
                      --chains <列表>              all,btc,btc-legacy,btc-segwit,eth,sol,tron
                      --format text|json|csv      输出格式，默认 text
                      --output <文件路径>         写入文件；不指定则输出到 stdout
                      --mask                       脱敏助记词和私钥
                      --mnemonic "<12 个单词>"     derive 的助记词
                      --mnemonic-file <文件路径>  从 UTF-8 文件读取助记词
                      --index <非负整数>          derive 的地址索引
                      -h, --help                   显示帮助
                      -v, --version                显示版本

                    示例:
                      java -jar hy-wallet-generate.jar generate --chains eth --format json
                      java -jar hy-wallet-generate.jar generate --count 10 --chains btc,eth --format csv --output wallets.csv
                      java -jar hy-wallet-generate.jar derive --chains sol --index 1 --mnemonic-file mnemonic.txt

                    安全提示: 本工具不联网。终端历史、屏幕截图、日志和输出文件都可能泄露私钥。默认输出文件权限为仅当前用户可读写。
                    """;
        }
        return """
                HY Web3 Wallet Generator - non-interactive mode

                Usage:
                  java -jar hy-wallet-generate.jar generate [options]
                  java -jar hy-wallet-generate.jar derive --mnemonic "12 words" [options]
                  java -jar hy-wallet-generate.jar --help
                  java -jar hy-wallet-generate.jar --version

                generate:
                  Generate new wallets from SecureRandom. --count controls quantity; default is 1.

                derive:
                  Derive wallets deterministically from an existing BIP39 English mnemonic. Default index is 0.

                Common options:
                  --lang en|zh                  Output language; default is en
                  --count <positive integer>   Wallet count for generate
                  --chains <list>              all,btc,btc-legacy,btc-segwit,eth,sol,tron
                  --format text|json|csv      Output format; default is text
                  --output <file>             Write to file; stdout when omitted
                  --mask                       Redact mnemonic and private keys
                  --mnemonic "<12 words>"      Mnemonic for derive
                  --mnemonic-file <file>      Read mnemonic from a UTF-8 file
                  --index <non-negative int>  Address index for derive
                  -h, --help                   Show help
                  -v, --version                Show version

                Examples:
                  java -jar hy-wallet-generate.jar generate --chains eth --format json
                  java -jar hy-wallet-generate.jar generate --count 10 --chains btc,eth --format csv --output wallets.csv
                  java -jar hy-wallet-generate.jar derive --chains sol --index 1 --mnemonic-file mnemonic.txt

                Security: this tool does not access the network. Terminal history, screenshots, logs, and output files may expose private keys. Output files receive owner-only permissions when supported.
                """;
    }
}
