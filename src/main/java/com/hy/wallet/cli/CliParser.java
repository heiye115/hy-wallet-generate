package com.hy.wallet.cli;

import com.hy.wallet.i18n.Language;
import com.hy.wallet.i18n.Messages;
import com.hy.wallet.model.Chain;

import java.nio.file.Path;
import java.util.Locale;
import java.util.Set;

/** Parses and validates non-interactive command-line arguments. */
final class CliParser {
    private CliParser() {
    }

    static CliOptions parse(String[] args) {
        Language language = Language.EN;
        for (int i = 0; i < args.length; i++) {
            if ("--lang".equals(args[i])) {
                language = parseLanguage(requireValue(args, i, "--lang", language), language);
            }
        }

        CliCommand command = null;
        int count = 1;
        Set<Chain> chains = null;
        OutputFormat format = OutputFormat.TEXT;
        java.nio.file.Path output = null;
        boolean mask = false;
        String mnemonic = null;
        java.nio.file.Path mnemonicFile = null;
        int index = 0;

        for (int i = 0; i < args.length; i++) {
            String arg = args[i];
            switch (arg) {
                case "--help", "-h" -> command = CliCommand.HELP;
                case "--version", "-v", "-V" -> command = CliCommand.VERSION;
                case "--lang" -> {
                    // The value was pre-parsed so --help after --lang can still be rendered.
                    i++;
                }
                case "--count" -> {
                    count = parseCount(requireValue(args, i, "--count", language), language);
                    i++;
                }
                case "--chains" -> {
                    chains = parseChains(requireValue(args, i, "--chains", language), language);
                    i++;
                }
                case "--format" -> {
                    format = parseFormat(requireValue(args, i, "--format", language), language);
                    i++;
                }
                case "--output" -> {
                    output = Path.of(requireValue(args, i, "--output", language));
                    i++;
                }
                case "--mask" -> mask = true;
                case "--mnemonic" -> {
                    mnemonic = normalizeMnemonic(requireValue(args, i, "--mnemonic", language));
                    i++;
                }
                case "--mnemonic-file" -> {
                    mnemonicFile = Path.of(requireValue(args, i, "--mnemonic-file", language));
                    i++;
                }
                case "--index" -> {
                    index = parseIndex(requireValue(args, i, "--index", language), language);
                    i++;
                }
                default -> {
                    if (arg.startsWith("--")) {
                        throw usage(Messages.get(Messages.CLI_ERR_UNKNOWN_OPTION, language) + arg, language);
                    }
                    if (command != null) {
                        throw usage(Messages.get(Messages.CLI_ERR_UNKNOWN_COMMAND, language), language);
                    }
                    command = parseCommand(arg, language);
                }
            }
        }

        if (command == null) {
            throw usage(Messages.get(Messages.CLI_ERR_UNKNOWN_COMMAND, language), language);
        }
        return new CliOptions(command, language, count, chains, format, output, mask, mnemonic, mnemonicFile, index);
    }

    private static String requireValue(String[] args, int index, String option, Language language) {
        if (index + 1 >= args.length) {
            throw usage(Messages.get(Messages.CLI_ERR_MISSING_VALUE, language) + option, language);
        }
        return args[index + 1];
    }

    private static CliCommand parseCommand(String value, Language language) {
        try {
            return CliCommand.valueOf(value.toUpperCase(Locale.ROOT).replace('-', '_'));
        } catch (IllegalArgumentException e) {
            throw usage(Messages.get(Messages.CLI_ERR_UNKNOWN_COMMAND, language), language);
        }
    }

    private static Language parseLanguage(String value, Language language) {
        return switch (value.trim().toLowerCase(Locale.ROOT)) {
            case "en", "english" -> Language.EN;
            case "zh", "zh-cn", "chinese", "中文" -> Language.ZH_CN;
            default -> throw usage(Messages.get(Messages.CLI_ERR_LANGUAGE, language) + value, language);
        };
    }

    private static int parseCount(String value, Language language) {
        try {
            int count = Integer.parseInt(value.trim());
            if (count <= 0) {
                throw new NumberFormatException(value);
            }
            return count;
        } catch (NumberFormatException e) {
            throw usage(Messages.get(Messages.CLI_ERR_COUNT, language) + value, language);
        }
    }

    private static int parseIndex(String value, Language language) {
        try {
            int parsed = Integer.parseInt(value.trim());
            if (parsed < 0) {
                throw new NumberFormatException(value);
            }
            return parsed;
        } catch (NumberFormatException e) {
            throw usage(Messages.get(Messages.CLI_ERR_INDEX, language) + value, language);
        }
    }

    private static Set<Chain> parseChains(String value, Language language) {
        try {
            return Chain.parse(value);
        } catch (IllegalArgumentException e) {
            throw usage(Messages.get(Messages.CLI_ERR_CHAINS, language) + e.getMessage(), language);
        }
    }

    private static OutputFormat parseFormat(String value, Language language) {
        try {
            return OutputFormat.valueOf(value.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw usage(Messages.get(Messages.CLI_ERR_OUTPUT_FORMAT, language) + value, language);
        }
    }

    private static String normalizeMnemonic(String value) {
        return value.trim().toLowerCase(Locale.ROOT).replaceAll("\\s+", " ");
    }

    private static CliUsageException usage(String message, Language language) {
        // A space helps separate an appended invalid value from the message.
        return new CliUsageException(message + (Language.ZH_CN == language ? "。" : "."));
    }
}
