package com.hy.wallet.model;

import java.util.EnumSet;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;

/**
 * Wallet chains supported by the generation and output layers.
 */
public enum Chain {
    BTC_LEGACY("btc-legacy", "BTC (Legacy)"),
    BTC_SEGWIT("btc-segwit", "BTC (SegWit)"),
    ETH("eth", "ETH (EVM)"),
    SOL("sol", "SOL (Solana)"),
    TRON("tron", "TRON (TRC20)");

    private final String id;
    private final String displayName;

    Chain(String id, String displayName) {
        this.id = id;
        this.displayName = displayName;
    }

    public String id() {
        return id;
    }

    public String displayName() {
        return displayName;
    }

    public String derivationPath(int index) {
        return switch (this) {
            case BTC_LEGACY -> "m/44'/0'/0'/0/" + index;
            case BTC_SEGWIT -> "m/84'/0'/0'/0/" + index;
            case ETH -> "m/44'/60'/0'/0/" + index;
            case SOL -> "m/44'/501'/" + index + "'/0'";
            case TRON -> "m/44'/195'/0'/0/" + index;
        };
    }

    public String address(WalletInfo wallet) {
        return switch (this) {
            case BTC_LEGACY -> wallet.getBtcLegacyAddress();
            case BTC_SEGWIT -> wallet.getBtcSegwitAddress();
            case ETH -> wallet.getEthAddress();
            case SOL -> wallet.getSolAddress();
            case TRON -> wallet.getTronAddress();
        };
    }

    public String privateKey(WalletInfo wallet) {
        return switch (this) {
            case BTC_LEGACY -> wallet.getBtcLegacyWif();
            case BTC_SEGWIT -> wallet.getBtcSegwitWif();
            case ETH -> wallet.getEthPrivateHex();
            case SOL -> wallet.getSolPrivate();
            case TRON -> wallet.getTronPrivateHex();
        };
    }

    /**
     * Parse a user-supplied chain list. The BTC alias expands to both supported
     * address formats, while ALL expands to every supported chain.
     * @param value comma-separated chain names
     * @return selected chains in declaration order
     */
    public static Set<Chain> parse(String value) {
        Set<Chain> chains = new LinkedHashSet<>();
        for (String raw : value.split(",")) {
            String token = raw.trim().toLowerCase(Locale.ROOT).replace('_', '-');
            if (token.isEmpty()) {
                continue;
            }
            switch (token) {
                case "all" -> chains.addAll(all());
                case "btc", "bitcoin" -> {
                    chains.add(BTC_LEGACY);
                    chains.add(BTC_SEGWIT);
                }
                case "btc-legacy", "legacy", "p2pkh" -> chains.add(BTC_LEGACY);
                case "btc-segwit", "segwit", "p2wpkh" -> chains.add(BTC_SEGWIT);
                case "eth", "evm", "ethereum" -> chains.add(ETH);
                case "sol", "solana" -> chains.add(SOL);
                case "tron", "trx" -> chains.add(TRON);
                default -> throw new IllegalArgumentException(token);
            }
        }
        if (chains.isEmpty()) {
            throw new IllegalArgumentException(value);
        }
        return chains;
    }

    public static Set<Chain> all() {
        return EnumSet.allOf(Chain.class);
    }

    public static Set<Chain> resolve(Set<Chain> chains) {
        return chains == null || chains.isEmpty() ? all() : chains;
    }
}
