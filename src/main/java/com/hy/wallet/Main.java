package com.hy.wallet;

import com.hy.wallet.core.WalletGenerator;
import com.hy.wallet.i18n.Language;
import com.hy.wallet.i18n.Messages;
import com.hy.wallet.model.WalletInfo;
import com.hy.wallet.cli.CliRunner;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Scanner;

/**
 * Main entry class.
 * Provides a console interactive menu supporting single or batch wallet generation,
 * and prints wallets with the specified output template.
 * On startup, the user first selects the interface language (English/Chinese),
 * then enters the function menu.
 */
public class Main {
    private static final Logger log = LoggerFactory.getLogger(Main.class);

    /**
     * Application entry point.
     * Run with: java -jar hy-wallet-generate.jar
     * Startup flow:
     * 1) Select interface language (1. English / 2. Chinese)
     * 2) Enter the function menu:
     *    1) Generate 1 wallet
     *    2) Batch generate wallets (enter quantity)
     *    3) Generate wallet from mnemonic
     *    4) Derive wallet at specified index
     *    5) Exit
     *
     * @param args non-interactive CLI arguments; when empty, the interactive menu starts
     */
    public static void main(String[] args) {
        if (args.length > 0) {
            int exitCode = CliRunner.run(args);
            if (exitCode != 0) {
                System.exit(exitCode);
            }
            return;
        }

        Scanner scanner = new Scanner(System.in);

        Language lang = selectLanguage(scanner);
        System.out.println(Messages.get(Messages.LANG_SELECTED, lang));
        System.out.println(); // blank line for readability

        WalletGenerator generator = new WalletGenerator();
        runMainMenu(scanner, generator, lang);
    }

    /**
     * Language selection screen (defaults to English display for global users).
     * @param scanner input stream
     * @return selected language
     */
    private static Language selectLanguage(Scanner scanner) {
        while (true) {
            System.out.println("================ HY Web3 Wallet Generator =================");
            System.out.println("Please select language:");
            System.out.println("1. English");
            System.out.println("2. 中文");
            System.out.print("Enter your choice (1/2): ");

            String option = scanner.nextLine().trim();
            switch (option.toLowerCase()) {
                case "1", "en", "english" -> {
                    return Language.EN;
                }
                case "2", "zh", "中文", "chinese" -> {
                    return Language.ZH_CN;
                }
                default -> System.err.println("Invalid input, please try again.");
            }
        }
    }

    /**
     * Main function menu loop (text shown in the selected language).
     * @param scanner input stream
     * @param generator wallet generator
     * @param lang interface language
     */
    private static void runMainMenu(Scanner scanner, WalletGenerator generator, Language lang) {
        while (true) {
            try {
                System.out.println(Messages.get(Messages.BANNER, lang));
                System.out.println(Messages.get(Messages.MENU_TITLE, lang));
                System.out.println(Messages.get(Messages.MENU_OPT1, lang));
                System.out.println(Messages.get(Messages.MENU_OPT2, lang));
                System.out.println(Messages.get(Messages.MENU_OPT3, lang));
                System.out.println(Messages.get(Messages.MENU_OPT4, lang));
                System.out.println(Messages.get(Messages.MENU_OPT5, lang));
                System.out.print(Messages.get(Messages.MENU_PROMPT, lang));

                String option = scanner.nextLine().trim();
                // accept the number or the exit word of the selected language
                String exitWord = lang == Language.ZH_CN ? "退出" : "exit";
                if (option.equals("5") || option.equalsIgnoreCase(exitWord)) {
                    System.out.println(Messages.get(Messages.MSG_EXIT, lang));
                    return;
                }
                switch (option) {
                    case "1" -> {
                        WalletInfo wallet = generator.generateOne(lang);
                        printWallet(wallet, 1, true, lang);
                    }
                    case "2" -> {
                        System.out.print(Messages.get(Messages.PROMPT_COUNT, lang));
                        String countStr = scanner.nextLine().trim();
                        try {
                            int count = Integer.parseInt(countStr);
                            if (count <= 0) {
                                System.err.println(Messages.get(Messages.ERR_COUNT_NOT_POSITIVE, lang));
                                break;
                            }
                            List<WalletInfo> wallets = generator.generateBatch(count, lang);
                            for (int i = 0; i < wallets.size(); i++) {
                                printWallet(wallets.get(i), i + 1, false, lang);
                            }
                        } catch (NumberFormatException e) {
                            System.err.println(Messages.get(Messages.ERR_COUNT_INVALID, lang));
                        }
                    }
                    case "3" -> {
                        System.out.println(Messages.get(Messages.PROMPT_MNEMONIC, lang));
                        String line = scanner.nextLine().trim();
                        List<String> mnemonic = parseAndValidateMnemonic(line, lang);
                        if (mnemonic == null) break;
                        WalletInfo wallet = generator.generateFromMnemonic(mnemonic, lang);
                        printWallet(wallet, 1, true, lang);
                    }
                    case "4" -> {
                        System.out.println(Messages.get(Messages.PROMPT_MNEMONIC, lang));
                        String line = scanner.nextLine().trim();
                        List<String> mnemonic = parseAndValidateMnemonic(line, lang);
                        if (mnemonic == null) break;

                        System.out.print(Messages.get(Messages.PROMPT_INDEX, lang));
                        String indexStr = scanner.nextLine().trim();
                        try {
                            int index = Integer.parseInt(indexStr);
                            if (index < 0) {
                                System.err.println(Messages.get(Messages.ERR_INDEX_NEGATIVE, lang));
                                break;
                            }
                            WalletInfo wallet = generator.generateFromMnemonic(mnemonic, index, lang);
                            printWallet(wallet, 1, true, lang);
                        } catch (NumberFormatException e) {
                            System.err.println(Messages.get(Messages.ERR_INDEX_INVALID, lang));
                        }
                    }
                    default -> System.err.println(Messages.get(Messages.ERR_INVALID_OPTION, lang));
                }
                System.out.println(); // blank line for readability
            } catch (Exception e) {
                log.error("Unexpected error occurred", e);
                System.err.println(Messages.get(Messages.ERR_GENERIC, lang) + e.getMessage());
            }
        }
    }

    /**
     * Parse and validate the mnemonic phrase.
     * @param line input line
     * @param lang interface language
     * @return mnemonic word list, or null if validation fails
     */
    private static List<String> parseAndValidateMnemonic(String line, Language lang) {
        // check for exactly 12 words separated by single spaces
        if (!line.matches("(?i)^[a-z]+( [a-z]+){11}$")) {
            System.err.println(Messages.get(Messages.ERR_MNEMONIC_FORMAT, lang));
            return null;
        }
        String[] parts = line.split(" ");
        List<String> mnemonic = new java.util.ArrayList<>();
        for (String p : parts)
            mnemonic.add(p.toLowerCase());
        // strict BIP39 validation via bitcoinj (wordlist and checksum)
        try {
            org.bitcoinj.crypto.MnemonicCode.INSTANCE.check(mnemonic);
            return mnemonic;
        } catch (org.bitcoinj.crypto.MnemonicException.MnemonicLengthException e) {
            System.err.println(Messages.get(Messages.ERR_MNEMONIC_LENGTH, lang) + e.getMessage());
        } catch (org.bitcoinj.crypto.MnemonicException.MnemonicWordException e) {
            System.err.println(Messages.get(Messages.ERR_MNEMONIC_WORD, lang) + e.getMessage());
        } catch (org.bitcoinj.crypto.MnemonicException.MnemonicChecksumException e) {
            System.err.println(Messages.get(Messages.ERR_MNEMONIC_CHECKSUM, lang) + e.getMessage());
        } catch (Exception e) {
            System.err.println(Messages.get(Messages.ERR_MNEMONIC_UNKNOWN, lang) + e.getMessage());
        }
        return null;
    }

    /**
     * Print a single wallet's information with the specified output template.
     *
     * @param wallet           wallet information object
     * @param index            sequence number, starting from 1
     * @param enableValidation whether to show the validation report
     * @param lang             interface language
     */
    private static void printWallet(WalletInfo wallet, int index, boolean enableValidation, Language lang) {
        String border = "=".repeat(80);
        String subBorder = "-".repeat(80);

        System.out.println(border);
        System.out.printf(Messages.get(Messages.WALLET_NO, lang) + "%n", index);
        System.out.println(subBorder);

        // mnemonic section
        System.out.println(Messages.get(Messages.WALLET_MNEMONIC, lang));
        System.out.println(" " + String.join(" ", wallet.getMnemonic()));
        System.out.println(subBorder);

        // address and private key section
        System.out.println(Messages.get(Messages.WALLET_HEADER, lang));
        System.out.println(subBorder);

        printRow("BTC (Legacy)", wallet.getBtcLegacyAddress(), wallet.getBtcLegacyWif(), lang);
        printRow("BTC (SegWit)", wallet.getBtcSegwitAddress(), wallet.getBtcSegwitWif(), lang);
        printRow("ETH (EVM)", wallet.getEthAddress(), wallet.getEthPrivateHex(), lang);
        printRow("SOL (Solana)", wallet.getSolAddress(), wallet.getSolPrivate(), lang);
        printRow("TRON (TRC20)", wallet.getTronAddress(), wallet.getTronPrivateHex(), lang);

        System.out.println(border);

        // append the strict validation report
        if (enableValidation) {
            try {
                String report = com.hy.wallet.validation.Validator.validateWallet(wallet, lang);
                System.out.println("\n" + Messages.get(Messages.WALLET_REPORT_TITLE, lang));
                System.out.println(subBorder);
                System.out.println(report);
                System.out.println(border);
            } catch (Exception e) {
                System.out.println(Messages.get(Messages.WALLET_REPORT_ERROR, lang) + e.getMessage());
            }
        }
    }

    /**
     * Print the address and private key rows of a single chain.
     * @param chain chain name (technical term, identical in both languages)
     * @param address address
     * @param privateKey private key
     * @param lang interface language
     */
    private static void printRow(String chain, String address, String privateKey, Language lang) {
        String addrLabel = Messages.get(Messages.WALLET_ADDR, lang);
        String privLabel = Messages.get(Messages.WALLET_PRIV, lang);
        System.out.printf(" %-20s | %s%s%n", chain, addrLabel, address);
        System.out.printf(" %-20s | %s%s%n", "", privLabel, privateKey);
        System.out.println("-".repeat(80)); // separator between rows
    }
}
