package com.hy.wallet.cli;

import com.hy.wallet.i18n.Language;
import com.hy.wallet.i18n.Messages;
import com.hy.wallet.model.Chain;
import com.hy.wallet.model.WalletInfo;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.nio.file.attribute.PosixFilePermission;
import java.nio.file.attribute.PosixFilePermissions;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/** Renders wallet results as terminal text, JSON, or CSV. */
final class WalletOutputWriter {
    private static final String SECRET_PLACEHOLDER = "************";

    private WalletOutputWriter() {
    }

    static void write(List<GeneratedWallet> wallets, CliOptions options) throws IOException {
        String content = switch (options.format()) {
            case TEXT -> renderText(wallets, options);
            case JSON -> renderJson(wallets, options);
            case CSV -> renderCsv(wallets, options);
        };

        Path output = options.output();
        if (output == null) {
            System.out.print(content);
            return;
        }

        Path parent = output.toAbsolutePath().getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        try {
            Files.writeString(output, content, StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE);
            restrictFilePermissions(output);
        } catch (FileAlreadyExistsException e) {
            throw new IOException(Messages.get(Messages.CLI_ERR_OUTPUT_EXISTS, options.language()) + output);
        }
    }

    static int accountCount(List<GeneratedWallet> wallets, CliOptions options) {
        return wallets.size() * Chain.resolve(options.chains()).size();
    }

    static String outputWrittenSummary(List<GeneratedWallet> wallets, CliOptions options) {
        return Messages.get(Messages.CLI_OUTPUT_WRITTEN, options.language())
                .formatted(wallets.size(), accountCount(wallets, options), options.output());
    }

    private static String renderText(List<GeneratedWallet> wallets, CliOptions options) {
        Language lang = options.language();
        boolean chinese = lang == Language.ZH_CN;
        String mnemonicLabel = chinese ? "助记词" : "Mnemonic";
        String addressLabel = Messages.get(Messages.WALLET_ADDR, lang);
        String privateKeyLabel = Messages.get(Messages.WALLET_PRIV, lang);
        StringBuilder out = new StringBuilder();
        String border = "=".repeat(72);
        String rowBorder = "-".repeat(72);

        for (GeneratedWallet generated : wallets) {
            WalletInfo wallet = generated.wallet();
            out.append(border).append(System.lineSeparator());
            out.append(chinese
                    ? "钱包 #%d | 地址索引 %d%n".formatted(generated.sequence(), generated.addressIndex())
                    : "Wallet #%d | Address index %d%n".formatted(generated.sequence(), generated.addressIndex()));
            out.append(rowBorder).append(System.lineSeparator());
            out.append(mnemonicLabel).append(": ")
                    .append(options.mask() ? maskedMnemonic(wallet.getMnemonic()) : String.join(" ", wallet.getMnemonic()))
                    .append(System.lineSeparator());
            out.append(rowBorder).append(System.lineSeparator());

            for (WalletAccount account : accounts(wallet, generated.addressIndex(), options.chains())) {
                out.append("%-14s | %s%s%n".formatted(account.chain().displayName(), addressLabel, account.address()));
                out.append("%-14s | %s%s%n".formatted("", privateKeyLabel,
                        options.mask() ? maskSecret(account.privateKey()) : account.privateKey()));
                out.append("                | ").append(account.derivationPath()).append(System.lineSeparator());
                out.append(rowBorder).append(System.lineSeparator());
            }
        }
        return out.toString();
    }

    private static String renderJson(List<GeneratedWallet> wallets, CliOptions options) {
        StringBuilder out = new StringBuilder();
        out.append("{").append(System.lineSeparator());
        out.append("  \"tool\": \"hy-wallet-generate\",").append(System.lineSeparator());
        out.append("  \"version\": \"").append(jsonEscape(AppVersion.get())).append("\",").append(System.lineSeparator());
        out.append("  \"offline\": true,").append(System.lineSeparator());
        out.append("  \"generatedAtUtc\": \"").append(Instant.now().toString()).append("\",").append(System.lineSeparator());
        out.append("  \"masked\": ").append(options.mask()).append(",").append(System.lineSeparator());
        out.append("  \"walletCount\": ").append(wallets.size()).append(",").append(System.lineSeparator());
        out.append("  \"wallets\": [");
        for (int i = 0; i < wallets.size(); i++) {
            GeneratedWallet generated = wallets.get(i);
            WalletInfo wallet = generated.wallet();
            out.append(System.lineSeparator()).append("    {").append(System.lineSeparator());
            out.append("      \"sequence\": ").append(generated.sequence()).append(",").append(System.lineSeparator());
            out.append("      \"addressIndex\": ").append(generated.addressIndex()).append(",").append(System.lineSeparator());
            out.append("      \"mnemonic\": \"").append(jsonEscape(options.mask()
                    ? maskedMnemonic(wallet.getMnemonic())
                    : String.join(" ", wallet.getMnemonic()))).append("\",").append(System.lineSeparator());
            out.append("      \"accounts\": [");

            List<WalletAccount> accounts = accounts(wallet, generated.addressIndex(), options.chains());
            for (int j = 0; j < accounts.size(); j++) {
                WalletAccount account = accounts.get(j);
                out.append(System.lineSeparator()).append("        {").append(System.lineSeparator());
                out.append("          \"chain\": \"").append(jsonEscape(account.chain().id())).append("\",")
                        .append(System.lineSeparator());
                out.append("          \"display\": \"").append(jsonEscape(account.chain().displayName())).append("\",")
                        .append(System.lineSeparator());
                out.append("          \"derivationPath\": \"").append(jsonEscape(account.derivationPath())).append("\",")
                        .append(System.lineSeparator());
                out.append("          \"address\": \"").append(jsonEscape(account.address())).append("\",")
                        .append(System.lineSeparator());
                out.append("          \"privateKey\": \"").append(jsonEscape(options.mask()
                        ? maskSecret(account.privateKey())
                        : account.privateKey())).append("\"").append(System.lineSeparator());
                out.append("        }");
                if (j + 1 < accounts.size()) {
                    out.append(",");
                }
            }
            if (!accounts.isEmpty()) {
                out.append(System.lineSeparator()).append("      ");
            }
            out.append("]").append(System.lineSeparator()).append("    }");
            if (i + 1 < wallets.size()) {
                out.append(",");
            }
        }
        if (!wallets.isEmpty()) {
            out.append(System.lineSeparator()).append("  ");
        }
        out.append("]").append(System.lineSeparator()).append("}").append(System.lineSeparator());

        return out.toString();
    }

    private static String renderCsv(List<GeneratedWallet> wallets, CliOptions options) {
        StringBuilder out = new StringBuilder();
        out.append("wallet_sequence,address_index,chain,derivation_path,address,private_key,mnemonic,masked")
                .append(System.lineSeparator());
        for (GeneratedWallet generated : wallets) {
            String mnemonic = options.mask()
                    ? maskedMnemonic(generated.wallet().getMnemonic())
                    : String.join(" ", generated.wallet().getMnemonic());
            for (WalletAccount account : accounts(generated.wallet(), generated.addressIndex(), options.chains())) {
                out.append(csvEscape(Integer.toString(generated.sequence()))).append(',')
                        .append(csvEscape(Integer.toString(generated.addressIndex()))).append(',')
                        .append(csvEscape(account.chain().id())).append(',')
                        .append(csvEscape(account.derivationPath())).append(',')
                        .append(csvEscape(account.address())).append(',')
                        .append(csvEscape(options.mask() ? maskSecret(account.privateKey()) : account.privateKey()))
                        .append(',')
                        .append(csvEscape(mnemonic)).append(',')
                        .append(csvEscape(Boolean.toString(options.mask())))
                        .append(System.lineSeparator());
            }
        }
        return out.toString();
    }

    private static List<WalletAccount> accounts(WalletInfo wallet, int index, Set<Chain> chains) {
        List<WalletAccount> accounts = new ArrayList<>();
        for (Chain chain : Chain.resolve(chains)) {
            String address = chain.address(wallet);
            String privateKey = chain.privateKey(wallet);
            if (address == null || privateKey == null) {
                continue;
            }
            accounts.add(new WalletAccount(chain, address, privateKey, chain.derivationPath(index)));
        }
        return accounts;
    }

    private static String maskedMnemonic(List<String> mnemonic) {
        if (mnemonic == null || mnemonic.size() < 4) {
            return SECRET_PLACEHOLDER;
        }
        return mnemonic.get(0) + " " + mnemonic.get(1) + " ... " + mnemonic.get(mnemonic.size() - 1);
    }

    private static String maskSecret(String secret) {
        if (secret == null || secret.isBlank()) {
            return "";
        }
        if (secret.length() <= 12) {
            return SECRET_PLACEHOLDER;
        }
        return secret.substring(0, 4) + "..." + secret.substring(secret.length() - 4);
    }

    private static void restrictFilePermissions(Path path) throws IOException {
        try {
            Set<PosixFilePermission> ownerReadWrite = PosixFilePermissions.fromString("rw-------");
            Files.setPosixFilePermissions(path, ownerReadWrite);
        } catch (UnsupportedOperationException | IOException ignored) {
            // Non-POSIX filesystems rely on their platform default permissions.
        }
    }

    private static String jsonEscape(String value) {
        if (value == null) {
            return "";
        }
        StringBuilder escaped = new StringBuilder();
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            switch (c) {
                case '"' -> escaped.append("\\\"");
                case '\\' -> escaped.append("\\\\");
                case '\b' -> escaped.append("\\b");
                case '\f' -> escaped.append("\\f");
                case '\n' -> escaped.append("\\n");
                case '\r' -> escaped.append("\\r");
                case '\t' -> escaped.append("\\t");
                default -> {
                    if (c < 0x20) {
                        escaped.append("\\u%04x".formatted((int) c));
                    } else {
                        escaped.append(c);
                    }
                }
            }
        }
        return escaped.toString();
    }

    private static String csvEscape(String value) {
        if (value == null) {
            return "";
        }
        if (value.contains(",") || value.contains("\"") || value.contains("\n") || value.contains("\r")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}
